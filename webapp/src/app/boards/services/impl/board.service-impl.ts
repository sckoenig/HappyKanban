import {Injectable} from '@angular/core';
import {WebSocketService} from "../../../general/services/api/web-socket-service";
import {BehaviorSubject, Observable} from "rxjs";
import {Board} from "../../entity/board";
import {UserService} from 'src/app/account/services/api/user.service';
import {filter, first, map} from "rxjs/operators";
import {BoardService} from "../api/board.service";
import {StompSubscription} from "@stomp/stompjs";

@Injectable({
  providedIn: 'root'
})
export class BoardServiceImpl extends BoardService {

  private boardStompSubscription?: StompSubscription

  constructor(
    private webSocketService: WebSocketService,
    private userService: UserService
  ) {
    super()
    userService.currentUser.pipe(first()).subscribe((user) => {
      if (!user && this.boardStompSubscription) {
        this.webSocketService.unsubscribe(this.boardStompSubscription.id)
        this.boardStompSubscription = undefined
      } else if (user && !this.boardStompSubscription) {
        this.boardStompSubscription = webSocketService
          .subscribeTopicDest("privateForUser/" + user!!.id + "/boards/all", (message) => {
            this._boards.next(JSON.parse(message.body))
          })
        webSocketService.send("boards/getAll", {})
      }
    })
  }

  /**
   * Backing-field for {@link boards$}
   * @private
   */
  private _boards = new BehaviorSubject<Board[] | undefined>(undefined)

  override get boards$(): Observable<Board[]> {
    return this._boards.pipe(filter(list => list != undefined), map(it => it as Board[]))
  }

  override createNewBoard(title: string) {
    this.webSocketService.send("boards/create", title)
  }

  override updateBoard(board: Board) {
    this.webSocketService.send("boards/update", board)
  }

  override deleteBoard(board: Board) {
    this.webSocketService.send("boards/delete", board.id)
  }
}
