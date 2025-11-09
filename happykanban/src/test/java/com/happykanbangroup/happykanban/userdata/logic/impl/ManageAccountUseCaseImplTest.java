package com.happykanbangroup.happykanban.userdata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.userdata.common.api.exception.InvalidPasswordResetRequestException;
import com.happykanbangroup.happykanban.userdata.common.api.exception.UserAlreadyExistException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.PasswordResetRequest;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.PasswordResetRequestRepository;
import com.happykanbangroup.happykanban.userdata.logic.api.ManageAccountUseCase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.MailSendException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

class ManageAccountUseCaseImplTest extends BaseTest {

    @Autowired
    private ManageAccountUseCase manageAccountUseCase;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PasswordResetRequestRepository passwordResetRequestRepository;

    private static final String EXISTING_USER_PW = "Password1";
    private static final String EXISTING_USER_EMAIL = "test@example.com";
    private Account existingUser;
    private Account userToUpdate;
    private static final String OLD_EMAIL = "updateme@example.com";

    private static final String NOT_EXISTING_EMAIL = "noone@example.com";
    private static final String PROFILE_PICTURE = "https://ui-avatars.com/api/?background=90768C&&color=FFFFFF&&name=%s+%s";

    @BeforeEach
    void setUp() {
        existingUser = new Account(EXISTING_USER_EMAIL, null,
                "Name", passwordEncoder.encode(EXISTING_USER_PW), "http://img");
        accountRepository.save(existingUser);

        String name = "SomeName";

        userToUpdate = new Account(OLD_EMAIL, null,
                name, passwordEncoder.encode(EXISTING_USER_PW), String.format(PROFILE_PICTURE, name, ""));
        accountRepository.save(userToUpdate);
    }

    @AfterEach
    void tearDown() {
        passwordResetRequestRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void registerNewUserAccount_userExists() {
        Account newUser = new Account(
                existingUser.getEmail(),
                "Test",
                "Last",
                "Password2",
                ""
        );

        assertThrows(UserAlreadyExistException.class,
                () -> manageAccountUseCase.registerNewUserAccount(newUser));
    }

    @Test
    void registerNewUserAccount_userAddedWithDefaultAvatar() throws UserAlreadyExistException {
        String email = "test@example.web";
        String password = "Password1";
        Account newUser = new Account(
                email,
                "Test",
                "Last",
                password,
                "http://none.png"
        );

        assertThat(accountRepository.findAccountByEmail(email)).isEmpty();
        manageAccountUseCase.registerNewUserAccount(newUser);

        Optional<Account> account = accountRepository.findAccountByEmail(email);
        assertThat(account).isPresent();
        assertThat(account.get().getPassword())
                .describedAs("Password not saved as cleartext")
                .isNotEqualTo(password);
    }

    @Test
    void userExists() {
        assertThat(manageAccountUseCase.userExists(existingUser.getEmail())).isTrue();
    }

    @Test
    void getUserByEmail() {
        assertThat(manageAccountUseCase.getUserByEmail(existingUser.getEmail())).isPresent()
                .get().extracting(Account::getEmail).isEqualTo(existingUser.getEmail());
    }

    @Test
    void updateAccount_success() throws UserAlreadyExistException, AccessDeniedException {

        Long userId = userToUpdate.getId();
        String oldName = userToUpdate.getName();
        String newSurename = "NowHasASurename";
        String newEmail = "newemail@example.com";

        userToUpdate.setEmail(newEmail);
        userToUpdate.setSurname(newSurename);
        userToUpdate.setPassword(EXISTING_USER_PW);

        manageAccountUseCase.updateAccount(userToUpdate);

        assertThat(manageAccountUseCase.getUserByEmail(OLD_EMAIL)).isEmpty();
        assertThat(manageAccountUseCase.getUserByEmail(newEmail)).isPresent();

        Optional<Account> loadedAccount = accountRepository.findAccountById(userId);
        assertThat(loadedAccount).isPresent();
        assertThat(loadedAccount.get().getSurname()).isEqualTo(newSurename);
        assertThat(loadedAccount.get().getName()).isEqualTo(oldName);
        assertThat(loadedAccount.get().getProfilePicture()).isEqualTo(String.format(PROFILE_PICTURE, oldName, newSurename));
    }

    @Test
    void updateAccountWithProfilePicture() throws UserAlreadyExistException {
        String oldPicture = "OLDPICTURE";
        String newPicture = "SOMEIMAGE";
        Long userId = userToUpdate.getId();
        userToUpdate.setProfilePicture(oldPicture);
        userToUpdate = accountRepository.save(userToUpdate);

        userToUpdate.setPassword(EXISTING_USER_PW);
        userToUpdate.setProfilePicture(newPicture);
        manageAccountUseCase.updateAccount(userToUpdate);

        Optional<Account> loadedAccount = accountRepository.findAccountById(userId);
        assertThat(loadedAccount).isPresent();
        assertThat(loadedAccount.get().getProfilePicture()).isEqualTo(newPicture);
    }

    @Test
    void updateAccountProfilePictureDoesntChangeIfNameNotChanged() throws UserAlreadyExistException {
        Long userId = userToUpdate.getId();
        String oldName = userToUpdate.getName();
        String newEmail = "newemail@example.com";

        userToUpdate.setEmail(newEmail);
        userToUpdate.setPassword(EXISTING_USER_PW);

        manageAccountUseCase.updateAccount(userToUpdate);

        assertThat(manageAccountUseCase.getUserByEmail(OLD_EMAIL)).isEmpty();
        assertThat(manageAccountUseCase.getUserByEmail(newEmail)).isPresent();

        Optional<Account> loadedAccount = accountRepository.findAccountById(userId);
        assertThat(loadedAccount).isPresent();

        assertThat(loadedAccount.get().getProfilePicture()).isEqualTo(String.format(PROFILE_PICTURE, oldName, ""));
    }

    @Test
    void updateAccount_AccessDenied() {
        userToUpdate.setPassword("wrongPassword");
        assertThatExceptionOfType(AccessDeniedException.class).isThrownBy(() -> manageAccountUseCase.updateAccount(userToUpdate));
    }

    @Test
    void updateAccount_UserAlreadyExists() {
        userToUpdate.setPassword(EXISTING_USER_PW);
        assertThatNoException().isThrownBy(() -> manageAccountUseCase.updateAccount(userToUpdate));

        userToUpdate.setPassword(EXISTING_USER_PW);
        userToUpdate.setEmail(EXISTING_USER_EMAIL);
        assertThatExceptionOfType(UserAlreadyExistException.class).isThrownBy(() -> manageAccountUseCase.updateAccount(userToUpdate));
    }

    @Test
    void deleteAccount() {
        userToUpdate.setPassword(EXISTING_USER_PW);

        manageAccountUseCase.deleteAccount(userToUpdate);

        Optional<Account> shouldBeNull = accountRepository.findAccountById(userToUpdate.getId());
        assertThat(shouldBeNull).isEmpty();
    }

    @Test
    void deleteAccount_AccessDenied() {
        userToUpdate.setPassword("wrongPassword");
        assertThatExceptionOfType(AccessDeniedException.class).isThrownBy(() -> manageAccountUseCase.deleteAccount(userToUpdate));
    }

    @Test
    void updatePassword_success() {

        Long userId = userToUpdate.getId();
        String newPassword = "NEW_PASSWORD1";

        boolean shouldBeTrue = manageAccountUseCase.updatePassword(userId, EXISTING_USER_PW, newPassword);
        assertThat(shouldBeTrue).isTrue();

        Optional<Account> loadedAccount = accountRepository.findById(userId);
        assertThat(loadedAccount).isPresent();
        assertThat(passwordEncoder.matches("NEW_PASSWORD1", loadedAccount.get().getPassword())).isTrue();
    }

    @Test
    void updatePassword_fail() {
        Long userId = userToUpdate.getId();
        String oldPassword = "WRONG_PASSWORD";
        String newPassword = "NEW_PASSWORD1";

        boolean shouldBeFalse = manageAccountUseCase.updatePassword(userId, oldPassword, newPassword);
        assertThat(shouldBeFalse).isFalse();

        Optional<Account> loadedAccount = accountRepository.findById(userId);
        assertThat(loadedAccount).isPresent();
        assertThat(passwordEncoder.matches("NEW_PASSWORD1", loadedAccount.get().getPassword())).isFalse();
    }

    @Test
    void sendResetPasswordMail_mailSend() {
        Assertions.assertDoesNotThrow(() -> manageAccountUseCase.sendResetPasswordMail(existingUser.getEmail()));
        assertThat(passwordResetRequestRepository.existsById(existingUser.getEmail())).isTrue();
    }

    @Test
    void sendResetPasswordMail_doesNotSendIfNoAccountForEmail() {
        Assertions.assertDoesNotThrow(() -> manageAccountUseCase.sendResetPasswordMail(NOT_EXISTING_EMAIL));
        assertThat(passwordResetRequestRepository.existsById(existingUser.getEmail())).isFalse();
    }

    @Test
    void overridePassword_failsIfNoRequestExists() {
        assertThatExceptionOfType(InvalidPasswordResetRequestException.class).isThrownBy(() ->
                manageAccountUseCase.overridePassword(existingUser.getEmail(), "key", "newPassword")
        );
    }

    @Test
    void overridePassword_failsIfKeyIsWrong() {
        Assertions.assertDoesNotThrow(() -> manageAccountUseCase.sendResetPasswordMail(existingUser.getEmail()));

        assertThatExceptionOfType(InvalidPasswordResetRequestException.class).isThrownBy(() ->
                manageAccountUseCase.overridePassword(existingUser.getEmail(), "key", "newPassword")
        );
        assertThat(passwordResetRequestRepository.existsById(existingUser.getEmail())).isTrue();
    }

    @Test
    void canResetWithCreatedKey() {
        String newPassword = "NewPassword1";
        Assertions.assertDoesNotThrow(() -> manageAccountUseCase.sendResetPasswordMail(existingUser.getEmail()));

        Optional<PasswordResetRequest> request = passwordResetRequestRepository.findById(existingUser.getEmail());
        String oldPassword = existingUser.getPassword();
        assertThat(request).isPresent();
        //sendResetPasswordMail throws a MailSendException if the confirmation mail would be sent and the mail address does not exist
        Assertions.assertDoesNotThrow(() ->
                manageAccountUseCase.overridePassword(existingUser.getEmail(),
                        request.get().getVerificationKey(), newPassword)
        );
        Optional<Account> changed = accountRepository.findAccountByEmail(existingUser.getEmail());
        assertThat(changed).isPresent();
        assertThat(changed.get().getPassword()).isNotEqualTo(oldPassword);
        assertTrue(passwordEncoder.matches(newPassword, changed.get().getPassword()));
    }


    @Test
    void newRequestOverridesOldRequest() {
        Assertions.assertDoesNotThrow(() -> manageAccountUseCase.sendResetPasswordMail(existingUser.getEmail()));

        Optional<PasswordResetRequest> firstKey = passwordResetRequestRepository
                .findById(existingUser.getEmail());

        //next request
        Assertions.assertDoesNotThrow(() ->
                manageAccountUseCase.sendResetPasswordMail(existingUser.getEmail())
        );
        Optional<PasswordResetRequest> secondKey = passwordResetRequestRepository
                .findById(existingUser.getEmail());


        assertThat(secondKey).isPresent();
        assertThat(firstKey).isPresent();
        assertThat(secondKey.get().getVerificationKey()).isNotEqualTo(firstKey.get().getVerificationKey());

        String newPassword = "NewPassword1";
        Assertions.assertThrows(InvalidPasswordResetRequestException.class, () ->
                manageAccountUseCase.overridePassword(existingUser.getEmail(),
                        firstKey.get().getVerificationKey(), newPassword)
        );

        Assertions.assertDoesNotThrow(() ->
                manageAccountUseCase.overridePassword(existingUser.getEmail(),
                        secondKey.get().getVerificationKey(), newPassword)
        );
    }

    @Test
    void canUseResetCodeOnlyOnce() {
        String newPassword = "NewPassword1";
        Assertions.assertDoesNotThrow(() -> manageAccountUseCase.sendResetPasswordMail(existingUser.getEmail()));

        Optional<PasswordResetRequest> key = passwordResetRequestRepository
                .findById(existingUser.getEmail());
        assertThat(key).isPresent();
        Assertions.assertDoesNotThrow(() ->
                manageAccountUseCase.overridePassword(existingUser.getEmail(),
                        key.get().getVerificationKey(), newPassword)
        );
        Assertions.assertThrows(InvalidPasswordResetRequestException.class, () ->
                manageAccountUseCase.overridePassword(existingUser.getEmail(),
                        key.get().getVerificationKey(), "newPassword2")
        );
        Optional<Account> changed = accountRepository.findAccountByEmail(existingUser.getEmail());
        assertThat(changed).isPresent();
        assertTrue(passwordEncoder.matches(newPassword, changed.get().getPassword()));
    }
}