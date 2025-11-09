package com.happykanbangroup.happykanban.userdata.facade.api;

import com.happykanbangroup.happykanban.userdata.common.api.exception.InvalidPasswordResetRequestException;
import com.happykanbangroup.happykanban.userdata.common.api.exception.UserAlreadyExistException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dto.PasswordDTO;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import javax.mail.MessagingException;
import javax.security.auth.login.AccountNotFoundException;
import javax.validation.Valid;

public interface ManageAccountFacade {

    String ACCOUNT_SUBSCRIPTION_TEMPLATE = "/topic/privateForUser/%s/account";

    /**
     * Finds the {@link Account} for given id.
     * Only allowed to be called by the account owner
     *
     * @param userId the id of the account owner
     * @throws AccountNotFoundException if the account does not exist
     */
    void getUserById(Long userId, UsernamePasswordAuthenticationToken token) throws AccountNotFoundException;

    /**
     * Register a new account
     *
     * @param account the account with not hashed password
     * @return the id of the registered account
     * @throws UserAlreadyExistException if an account with the same email already exists
     */
    Long registerNewUserAccount(@Valid Account account) throws UserAlreadyExistException;

    /**
     * Update an existing account
     *
     * @param updatedAccount the Account with updated data.
     */
    Account updateAccount(Account updatedAccount, UsernamePasswordAuthenticationToken token) throws UserAlreadyExistException;

    /**
     * Update the password of an existing account.
     *
     * @param password password information, containing the old password and new.
     */
    Boolean updatePassword(PasswordDTO password, UsernamePasswordAuthenticationToken token);

    /**
     * Deletes the given Account
     *
     * @param account the Account.
     */
    boolean deleteAccount(Account account, UsernamePasswordAuthenticationToken token);

    /**
     * Reacts to claim by the user that he/she forgot the password.
     * The default implementation sends a mail to the user with a link to open a
     * window in which the user can enter a new password.
     *
     * @param email the email address of the account
     */
    void forgotPassword(String email);

    /**
     * Resets the password of the account linked to the email if there exists a
     * {@link com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.PasswordResetRequest}
     * with given email and key
     *
     * @param email           the email of the account to reset the password of
     * @param resetRequestKey the key to verify the request
     * @param newPassword     the new password
     * @throws InvalidPasswordResetRequestException if there is no PasswordResetRequest for the email or the keys does
     *                                              not match
     * @throws IllegalStateException                if not account for the email exists no longer exists
     */
    boolean resetPassword(String email, String resetRequestKey, String newPassword) throws InvalidPasswordResetRequestException, MessagingException;
}
