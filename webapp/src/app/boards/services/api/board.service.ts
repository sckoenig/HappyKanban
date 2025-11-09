import {Observable} from "rxjs";
import {Board} from "../../entity/board";

/**
 * Service to manage the boards of the current user
 */
export abstract class BoardService {
  /**
   * Observable of the user's boards
   */
  abstract get boards$():Observable<Board[]>

  /**
   * Request the creation of a new board from the server
   * @param title the title of the new board
   */
  abstract createNewBoard(title: string): void

  /**
   * Sends a changed board to the server to save the update
   * @param board
   */
  abstract updateBoard(board: Board): void

  /**
   * Request the deletion of the given board from the server
   * @param board the board that should get deleted
   */
  abstract deleteBoard(board: Board): void
}
