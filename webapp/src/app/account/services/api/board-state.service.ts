import {BoardState} from "../../entity/BoardState";

export abstract class BoardStateService {

  /**
   * Fetches the current {@link BoardState} for the board of given id
   * @param boardId the id of the board to get the board state for
   * @Returns a promise with the current {@link BoardState}
   */
  abstract getBoardState(boardId: number): Promise<BoardState>;

  abstract updateBoardState(boardId: number, boardState: BoardState): Promise<boolean>
}
