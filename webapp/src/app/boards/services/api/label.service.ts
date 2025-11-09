import {Observable} from "rxjs";
import {Label} from "../../entity/label";


/**
 * Service to manage the Labels of the current board
 */
export abstract class LabelService {
  /**
   * Observable of the boards labels
   */
  abstract get labels$():Observable<Label[]>

  /**
   * Starts a subscription to the destination for the members of the board of given id
   * and sets the current board for the other methods of this service
   * @param boardId
   * @see endSubscription
   */
  abstract startSubscription(boardId: number): void

  /**
   * Ends the current subscription and clears the value of {@link labels$}
   */
  abstract endSubscription(): void

  /**
   * Request the creation of a new label from the server
   * @param name the name of the new label
   * @param color the color of the new label
   */
  abstract createNewLabel(name: string,color: string): void

  /**
   * Sends a changed label to the server to save the update
   * @param label
   */
  abstract updateLabel(label: Label): void

  /**
   * Request the deletion of the given label from the server
   * @param label the label that should get deleted
   */
  abstract deleteLabel(label: Label): void
}
