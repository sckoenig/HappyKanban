package com.happykanbangroup.happykanban.userdata.logic.api;

import com.happykanbangroup.happykanban.userdata.common.api.exception.InvalidPasswordResetRequestException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.common.api.exception.UserAlreadyExistException;

import javax.mail.MessagingException;

import java.util.Optional;

/**
 * UseCase to manage the accounts of the users who have access to the service.
 */
public interface ManageAccountUseCase {
    /**
     * Register a new user. The new user than can log in with mail and password
     *
     * @param account The information for the new account
     * @return The created account
     * @throws UserAlreadyExistException if there is already a user with the same email address
     */
    Account registerNewUserAccount(Account account) throws UserAlreadyExistException;

    /**
     * Updates an Account with the given data.
     *
     * @param updatedAccount the Account with updated data.
     * @return the updated Account
     * @throws UserAlreadyExistException if there already is an Account with the given Email
     */
    Account updateAccount(Account updatedAccount) throws UserAlreadyExistException;

    /**
     * Changes the password of a User.
     *
     * @param accountID   the user's Account ID.
     * @param oldPassword the User's old password, must match the saved password.
     * @param newPassword the User's new password.
     */
    boolean updatePassword(Long accountID, String oldPassword, String newPassword);

    /**
     * Deletes the given Account.
     *
     * @param account the Account
     */
    void deleteAccount(Account account);

    /**
     * Checks whether there is an {@link Account} for given email
     *
     * @param email the email of the possible existing account
     * @return true if there is an {@link Account} for given email, otherwise false
     */
    boolean userExists(String email);

    /**
     * Fetches the {@link Account} for given email
     *
     * @param email the email of the account owner
     * @return an optional that contains the account if one exists
     */
    Optional<Account> getUserByEmail(String email);

    /**
     * Fetches the {@link Account} for given id
     *
     * @param id the user's id.
     * @return an optional that contains the account if one exists
     */
    Optional<Account> getUserById(Long id);

    /**
     * Sends a mail to the given email to let the user reset the password of the account linked to the email
     *
     * @param email the email to send the request to
     */
    void sendResetPasswordMail(String email) throws MessagingException;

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
    boolean overridePassword(String email, String resetRequestKey, String newPassword)
            throws InvalidPasswordResetRequestException, MessagingException;
}
