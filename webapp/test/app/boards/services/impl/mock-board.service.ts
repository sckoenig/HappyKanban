import {BoardService} from "../../../../../src/app/boards/services/api/board.service";
import {BehaviorSubject, Observable} from "rxjs";
import {Board} from "src/app/boards/entity/board";
import * as _ from "lodash";

export class MockBoardService extends BoardService {

  private _boards: BehaviorSubject<Board[]>

  constructor(boards: Board[]) {
    super()
    this._boards = new BehaviorSubject<Board[]>(boards)
  }

  get boards$(): Observable<Board[]> {
    return this._boards.asObservable();
  }

  createNewBoard(title: string): void {
    let list = _.cloneDeep(this._boards.value)
    const newBoard: Board = {
      id: this._boards.value[this._boards.value.length - 1].id + 1,
      title: title
    }
    list.push(newBoard)
    this._boards.next(list)
  }

  deleteBoard(board: Board): void {
    let list = _.cloneDeep(this._boards.value)
    _.remove(list,(it) => _.isEqual(board,it))
    this._boards.next(list)
  }

  updateBoard(board: Board): void {
    let list = _.cloneDeep(this._boards.value)
    let index = list.findIndex(it=> it.id == board.id)
    list[index] = board
    this._boards.next(list)
  }

}
