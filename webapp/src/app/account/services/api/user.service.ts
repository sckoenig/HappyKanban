/**
 * Service that holds the current user and controls the login and registration process
 */
import {Observable} from "rxjs";
import {Account} from "../../entity/account";
import {ServerException} from "../../../general/exception/server-exception";

export const DEFAULT_AVATAR_GENERATOR = "https://ui-avatars.com/api/?";

export abstract class UserService {

  /**
   * The currently logged-in user
   */
  abstract get currentUser():Observable<Account|undefined>

  /**
   * Start a user authenticated connection that can be used via the {@link WebSocketService}.
   * Starts a subscription to the current account accessible via {@link currentUser}
   * @param email the email of the user
   * @param password  the password of the user
   * @param onSuccess a callback that gets called after the connection got established successfully
   */
  abstract login(email: string, password: string, onSuccess?: () => void): void

  /**
   * Logout by deactivating the current connection
   * @return the promise of the disconnect
   */
  abstract logout():Promise<void>

  /**
   * Register a new user, and triggers a {@link login} after the user was registered
   * @param email the entered email
   * @param password the entered password
   * @param name the entered name
   * @param lastName the entered lastname
   * @param profileImage an image ulr to be used for the profile image
   * @param onSuccess a callback that gets called if the login was successfully
   */
  abstract register(
    email: string,
    password: string,
    name: string,
    lastName: string,
    profileImage: string,
    onSuccess?: () => void
  ): void

  /**
   * Occurred errors during the login or registration process
   */
  abstract get errors (): Observable<ServerException>


  /**
   * Changes the information of the given account
   * The promise gets rejected if there is an error. The error is
   * {@link ACCESS_DENIED_EXCEPTION} if the password is not correct
   * @param updatedAccount the updated account
   */
  abstract updateInfo(updatedAccount: Account):Promise<void>;

  /**
   * Attempts to delete the given Account.
   * The promise gets rejected if there is an error. The error is
   * {@link ACCESS_DENIED_EXCEPTION} if the password is not correct.
   * @param account the updated account
   */
  abstract deleteAccount(account: Account):Promise<boolean>;

  /**
   * Changes the password of a given account.
   * The promise gets rejected if there is an error. The error is
   * {@link ACCESS_DENIED_EXCEPTION} if the password is not correct
   * @param password the old and new password with the userId
   */
  abstract updatePassword(password: PasswordDTO):Promise<void>;

  /**
   * @param email the email address of the account to request a password reset mail for
   */
  abstract requestResetPassword(email: string): void;

  /**
   * Changes the password of the account with the given email by using a reset key.
   * @param email the email address of the account
   * @param key the reset key received via email
   * @param password the new password
   */
  abstract resetPassword(email: string, key: string, password: string): Promise<void>;

  /**
   * Creates a default image for given name
   * @param userName the first name
   * @param surname the last name
   */
  abstract updateProfileImageBasedOnName(userName: string, surname: string): string
}

/**
 * Query param determining the ulr to navigate to after the login (or registration) process was successfully
 */
export const QUERY_PARAM_RETURN_TO = " returnto"

export type PasswordDTO = {
  accountID: number
  oldPassword: string
  newPassword: string
}

export const AVATAR_COLORS = [
  {background: 'B1A387', text: 'FFFFFF'},
  {background: '9E8C77', text: 'FFFFFF'},
  {background: 'CDBDA5', text: 'FFFFFF'},
  {background: 'C1A178', text: 'FFFFFF'},
  {background: 'E1C190', text: 'FFFFFF'},
  {background: 'A47443', text: 'FFFFFF'},
  {background: 'B78767', text: 'FFFFFF'},
  {background: 'B9A088', text: 'FFFFFF'},
  {background: '896757', text: 'FFFFFF'},
  {background: 'BCA9A9', text: 'FFFFFF'},
  {background: '907676', text: 'FFFFFF'},
  {background: 'B58C8C', text: 'FFFFFF'},
  {background: 'D0A1A1', text: 'FFFFFF'},
  {background: 'DDC0C0', text: 'FFFFFF'},
  {background: 'BCA9B9', text: 'FFFFFF'},
  {background: 'AF9AAC', text: 'FFFFFF'},
  {background: '90768C', text: 'FFFFFF'},
  {background: '6C7787', text: 'FFFFFF'},
  {background: '8590AC', text: 'FFFFFF'},
  {background: '959AB6', text: 'FFFFFF'},
  {background: '6C7D87', text: 'FFFFFF'},
  {background: '94A8B2', text: 'FFFFFF'},
  {background: 'A7B9C2', text: 'FFFFFF'},
  {background: '7E9393', text: 'FFFFFF'},
  {background: 'A2B2AA', text: 'FFFFFF'},
  {background: '6D816E', text: 'FFFFFF'},
  {background: '98A39A', text: 'FFFFFF'},
  {background: '6F8D83', text: 'FFFFFF'},
  {background: '698474', text: 'FFFFFF'},
  {background: '889E81', text: 'FFFFFF'},
  {background: '738474', text: 'FFFFFF'},
  {background: 'BAC7A7', text: 'FFFFFF'},
  {background: 'C3CDAB', text: 'FFFFFF'},
  {background: 'C5CEBC', text: 'FFFFFF'},
  {background: 'B2B696', text: 'FFFFFF'},
  {background: '8D946A', text: 'FFFFFF'},
  {background: '8D946A', text: 'FFFFFF'},
  {background: 'A9AE98', text: 'FFFFFF'},
  {background: '8A8F72', text: 'FFFFFF'},
  {background: '6D7250', text: 'FFFFFF'},
];
