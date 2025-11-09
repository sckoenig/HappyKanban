import {Observable} from "rxjs";
import {Account} from "../../entity/account";
import {Member, Role} from "../../entity/member";

/**
 * Service to manage the members of a board
 */
export abstract class BoardAccessService {
  /**
   * Observable of the members of the current board
   * @see startSubscription
   * @see endSubscription
   */
  abstract get members$(): Observable<Member[]>

  /**
   * The role of the user in the current board
   * @see startSubscription
   * @see endSubscription
   */
  abstract get ownRole$(): Observable<Role>

  /**
   * An object containing the current role for the current role.
   * The role gets updated for every new value of {@link ownRole$}
   * @see startSubscription
   * @see endSubscription
   */
  abstract get ownRole(): { role: Role }

  /**
   * Starts a subscription to the destination for the members of the board of given id
   * and sets the current board for the other methods of this service
   * @param boardId
   * @see endSubscription
   */
  abstract startSubscription(boardId: number): void

  /**
   * Ends the current subscription and clears the value of {@link members$}
   */
  abstract endSubscription(): void

  /**
   * Grants a new user access to the current board
   * @param email the email of the user to be invited
   * @param role the role the new member should have
   * @see startSubscription
   * @see endSubscription
   */
  abstract inviteMember(email: string, role: Role): void;

  /**
   * Changes the role of given account to given role
   * @param member the account to change the role of
   * @param newRole the new role
   * @see startSubscription
   * @see endSubscription
   */
  abstract changeRole(member: Account, newRole: Role): void;

  /**
   * Determines if a user is allowed to move columns on a board.
   */
  abstract canMoveColumns():boolean;

  /**
   * Determines if a user is allowed to move cards on a board.
   */
  abstract canMoveCards():boolean;

  /**
   * Revokes an account's access to the current board
   * @param member the account to be removed
   * @see startSubscription
   * @see endSubscription
   */
  abstract removeFromBoard(member: Account): void;

  /**
   * Leaves the current board / removes access for the current user from the current board
   * @param newAdmin the if of the account of the member that gets admin
   * @see startSubscription
   * @see endSubscription
   * @see UserService
   */
  abstract leave(newAdmin: number|null): void;
}
