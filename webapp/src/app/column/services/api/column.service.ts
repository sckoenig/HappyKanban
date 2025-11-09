import { Column } from "../../entity/column";
import {Observable} from "rxjs";

/**
 * Service to manage the columns of the current board. Make sure to always call
 * {@link startSubscription} if a board is opened, and  {@link endSubscription} if a board gets closed
 */
export abstract class ColumnService{
  /**
   * Creates a new column in the current board
   * @param title the title of the column
   */
  abstract createColumn(title: string):void

  /**
   * Updates a column
   * @param updatedColumn the updated column
   */
  abstract updateColumn(updatedColumn: Column):void

  /**
   * Removes a column from the current board
   * @param column the column to be deleted
   */
  abstract deleteColumn(column: Column):Promise<void>

  /**
   * Observable of the {@link Column}s of the current board
   */
  abstract get columns$():Observable<Column[]>

  /**
   * Moves a column to a different location / index.
   * To avoid visual artefacts, this change should also
   * be made in the view logic manually
   * @param column the column to be moved
   * @param target the new position to locate the column
   */
  abstract moveColumn(column: Column, target: number): void

  /**
   * Starts a subscription to the destination for the board of given id
   * and sets the current board for the other methods of this service
   * @param boardId
   */
  abstract startSubscription(boardId:number):void

  /**
   * Ends the current subscription and clears the value of {@link columns$}
   */
  abstract endSubscription():void
}
