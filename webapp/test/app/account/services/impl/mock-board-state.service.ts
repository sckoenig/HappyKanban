import {BoardStateService} from "../../../../../src/app/account/services/api/board-state.service";
import {BoardState} from "../../../../../src/app/account/entity/BoardState";

export class MockBoardStateService extends BoardStateService {
  states:{[board:number]:BoardState} = {}

  getBoardState(boardId: number): Promise<BoardState> {
    return Promise.resolve(this.states[boardId] || {
      collapsedColumns: [],
      sortingType: "UPDATED",
      sortingDirection: "DESCENDING",
      titleFilter: "",
      visibleLabelFilters: []
    });
  }

  updateBoardState(boardId: number, boardState: BoardState): Promise<boolean> {
    this.states[boardId] = boardState;
    return Promise.resolve(true);
  }
}

export const MOCK_BOARD_STATE_SERVICE_PROVIDER = {
  provide: BoardStateService,
  useValue: new MockBoardStateService()
}
