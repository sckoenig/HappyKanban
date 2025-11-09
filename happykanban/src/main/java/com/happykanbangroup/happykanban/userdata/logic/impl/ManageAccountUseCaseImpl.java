package com.happykanbangroup.happykanban.userdata.logic.impl;

import com.happykanbangroup.happykanban.general.logic.api.MailSender;
import com.happykanbangroup.happykanban.userdata.common.api.exception.InvalidPasswordResetRequestException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.PasswordResetRequest;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.PasswordResetRequestRepository;
import com.happykanbangroup.happykanban.userdata.logic.api.ManageAccountUseCase;
import com.happykanbangroup.happykanban.userdata.common.api.exception.UserAlreadyExistException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.security.SecureRandom;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collector;
import java.util.stream.IntStream;

@Service
public class ManageAccountUseCaseImpl implements ManageAccountUseCase {

    private final MailSender mailSender;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetRequestRepository passwordResetRequestRepository;

    @Autowired
    public ManageAccountUseCaseImpl(MailSender mailSender, AccountRepository accountRepository, PasswordEncoder passwordEncoder, PasswordResetRequestRepository passwordResetRequestRepository) {
        this.mailSender = mailSender;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordResetRequestRepository = passwordResetRequestRepository;
    }

    /**
     * Character list for reset password requests
     */
    private static final String ALPHA_NUMERIC_STRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
            + "0123456789"
            + "abcdefghijklmnopqrstuvxyz";

    /**
     * The count of characters for the reset password key
     */
    private static final int RESET_PASSWORD_KEY_LENGTH = 40;

    @Override
    public Account registerNewUserAccount(Account account) throws UserAlreadyExistException {
        if (userExists(account.getEmail())) {
            throw new UserAlreadyExistException();
        }
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        return accountRepository.save(account);
    }

    @Override
    public Account updateAccount(Account updatedAccount) throws UserAlreadyExistException {
        Account accountToUpdate = getAccount(updatedAccount);

        if (!updatedAccount.getEmail().equals(accountToUpdate.getEmail()) && userExists(updatedAccount.getEmail())) {
            throw new UserAlreadyExistException();
        }

        updatedAccount.setPassword(accountToUpdate.getPassword());
        updateProfilePictureOnNameChange(updatedAccount);

        return accountRepository.save(updatedAccount);
    }

    @Override
    public boolean updatePassword(Long accountID, String oldPassword, String newPassword) {
        Optional<Account> savedAccount = accountRepository.findAccountById(accountID);

        if (savedAccount.isEmpty() || passwordsDontMatch(oldPassword, savedAccount.get().getPassword())) {
            return false;
        }

        savedAccount.get().setPassword(passwordEncoder.encode(newPassword));
        accountRepository.save(savedAccount.get()); // not necessary?
        return true;
    }

    private void updateProfilePictureOnNameChange(Account updatedAccount) {
        String profilePicture = updatedAccount.getProfilePicture();

        if (profilePicture.contains("https://ui-avatars.com/api/")) {
            String name = updatedAccount.getName();
            String surname = updatedAccount.getSurname() != null ? updatedAccount.getSurname() : "";

            profilePicture = profilePicture.substring(0, profilePicture.lastIndexOf("=")) + String.format("=%s+%s", name, surname);
            updatedAccount.setProfilePicture(profilePicture);
        }
    }

    @Override
    public void deleteAccount(Account account) {
        Account accountToDelete = getAccount(account);
        accountRepository.delete(accountToDelete);
    }

    private Account getAccount(Account account) {
        Optional<Account> savedAccount = accountRepository.findAccountById(account.getId());

        if (savedAccount.isEmpty() || passwordsDontMatch(account.getPassword(), savedAccount.get().getPassword())) {
            throw new AccessDeniedException("Information incorrect for updated Account");
        }
        return savedAccount.get();
    }

    private boolean passwordsDontMatch(String password, String savedPassword) {
        return !passwordEncoder.matches(password, savedPassword);
    }

    @Override
    public boolean userExists(String email) {
        return accountRepository.findAccountByEmail(email).isPresent();
    }

    @Override
    public Optional<Account> getUserByEmail(String email) {
        return accountRepository.findAccountByEmail(email);
    }

    @Override
    public Optional<Account> getUserById(Long id) {
        return accountRepository.findAccountById(id);
    }

    @Value("${app.webUrl}")
    private String webUrl;

    @Override
    public void sendResetPasswordMail(String email) throws MessagingException {
        Random rand = new SecureRandom();
        Optional<Account> account = accountRepository.findAccountByEmail(email);
        if (account.isPresent()) {
            String resetRequestKey = IntStream.range(0, RESET_PASSWORD_KEY_LENGTH)
                    .mapToObj(i -> ALPHA_NUMERIC_STRING.charAt(rand.nextInt(0, ALPHA_NUMERIC_STRING.length())))
                    .collect(Collector.of(
                            StringBuilder::new,
                            StringBuilder::append,
                            StringBuilder::append,
                            StringBuilder::toString));

            passwordResetRequestRepository.save(new PasswordResetRequest(email, resetRequestKey));
            mailSender.send(email, "Reset password request", String.format("""
                    <html>
                    <style>
                    footer {
                      margin-top: 26px;
                      display:flex;
                      justify-content: center;
                      column-gap: 3%%;
                      width: 100%%;
                      a{
                        align-items: center;
                      }
                    }
                    .styledLink{
                      margin-left: 5px;
                      margin-right: 20px;
                      font-size: medium;
                      text-align: center;
                      text-decoration: none;
                      color: $textColor;
                    }
                    img{
                      width: 242px;
                      height: 50px;
                    }
                    </style>
                    <body>
                    <img width="242" src="%sassets/Logo_Happy_Kanban_green.png"></br>
                    <h1>Do you want to reset your Happy Kanban password for the account with the email address %s?</h1>
                    <p>If you submitted a password reset request for your Happy Kanban account, please click the following link.
                    </br>
                    If this request is not from you, ignore this email</p>
                    <a href="%sresetPassword/%s/%s">Change password</a>
                    </br>
                    </br>
                    <footer>
                      <a href="%s/legal-notice" target="_blank" rel="nofollow" class="styledLink">Legal Notice</a>
                      <span>&nbsp;&nbsp;&nbsp;&nbsp;</span>
                      <a href="%s/privacy-policy" target="_blank" rel="nofollow" class="styledLink">Privacy Policy</a>
                    </footer>
                    </body>
                    </html>
                    """, webUrl, email, webUrl, email, resetRequestKey, webUrl, webUrl), true);
        }
    }

    @Override
    public boolean overridePassword(String email, String resetRequestKey, String newPassword)
            throws InvalidPasswordResetRequestException, MessagingException {
        Optional<PasswordResetRequest> resetRequest = passwordResetRequestRepository.findById(email);

        if (resetRequest.isEmpty() || !resetRequest.get().getVerificationKey().equals(resetRequestKey)) {
            throw new InvalidPasswordResetRequestException();
        }

        Optional<Account> savedAccount = accountRepository.findAccountByEmail(email);

        if (savedAccount.isEmpty()) {
            throw new IllegalStateException("The account does not exist anymore");
        }

        savedAccount.get().setPassword(passwordEncoder.encode(newPassword));
        accountRepository.save(savedAccount.get());
        passwordResetRequestRepository.delete(resetRequest.get());
        mailSender.send(email, "Your password has been changed", String.format("""
                <html>
                <style>
                footer {
                  margin-top: 26px;
                  display:flex;
                  justify-content: center;
                  column-gap: 3%%;
                  width: 100%%;
                  a{
                    align-items: center;
                  }
                }
                .styledLink{
                  margin-left: 5px;
                  margin-right: 20px;
                  font-size: medium;
                  text-align: center;
                  text-decoration: none;
                  color: $textColor;
                }
                img{
                  width: 242px;
                  height: 50px;
                }
                </style>
                <body>
                <img width="242" src="%sassets/Logo_Happy_Kanban_green.png"></br>
                <h1>Your account password has changed</h1>
                <p>Your Happy Kanban password for the account with the email address %s has been changed.
                </br>
                If you did not request a password change, you should try to change the password
                 and probably also the mail password immediately.</p>
                </br>
                </br>
                <footer>
                  <a href="%s/legal-notice" target="_blank" rel="nofollow" class="styledLink">Legal Notice</a>
                  <span>&nbsp;&nbsp;&nbsp;&nbsp;</span>
                  <a href="%s/privacy-policy" target="_blank" rel="nofollow" class="styledLink">Privacy Policy</a>
                </footer>
                </body>
                </html>
                """, webUrl, email, webUrl, webUrl), true);
        return true;
    }
}

