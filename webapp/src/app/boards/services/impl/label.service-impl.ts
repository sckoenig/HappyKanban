import {Injectable} from '@angular/core';
import {LabelService} from "../api/label.service";
import {BehaviorSubject, Observable} from "rxjs";
import {WebSocketService} from 'src/app/general/services/api/web-socket-service';
import {Label} from "../../entity/label";
import {labelDto} from "../../entity/label-dto";
import {StompSubscription} from "@stomp/stompjs";



@Injectable({
  providedIn: 'root'
})
export class LabelServiceImpl extends LabelService {

  constructor(
    private webSocketService: WebSocketService,
  ) {
    super()
  }

  /**
   * The id of the board this service is currently configured to
   * @private
   */
  private boardId?: number
  /**
   * Backing-field for {@link members$}
   * @private
   */
  private labels = new BehaviorSubject<Label[]>([])
  /**
   * The socket subscription for the current observable source
   * @private
   */
  private labelStompSubscription?: StompSubscription

  override startSubscription(boardId: number): void {
    this.boardId = boardId
    this.labelStompSubscription = this.webSocketService
      .subscribeTopicDest("privateForBoard/" + this.boardId + "/labels/all", (labels) => {
        this.labels.next(JSON.parse(labels.body).map((label: any) => Label.fromObject(label)))

      })
    this.webSocketService.send("labels/getAll", boardId);
  }

  override endSubscription(): void {
    if (this.labelStompSubscription) {
      this.labels.next([])
      this.webSocketService.unsubscribe(this.labelStompSubscription.id)
      this.labelStompSubscription = undefined
    }
  }

  override get labels$(): Observable<Label[]> {
    return this.labels.asObservable();
  }

  override createNewLabel(name: string, color: string): void {
    this.webSocketService.send("labels/create", {
      labelId: null,
      name: name,
      color: color,
      boardId: this.boardId,
    } as labelDto)
  }
  override updateLabel(label: Label) {
    this.webSocketService.send("labels/update", label)
  }


  override deleteLabel(label: Label): void {
    this.webSocketService.send("labels/delete", label.labelId)
  }
}
