import {Injectable} from '@angular/core';
import {ColumnService} from "../api/column.service";
import {BehaviorSubject, Observable, Subscription} from "rxjs";
import {Column} from "../../entity/column";
import {columnDto} from "../../entity/column-dto";
import {
  COLUMN_LOCK_COULD_NOT_BE_ACQUIRED_EXCEPTION,
  WebSocketService
} from 'src/app/general/services/api/web-socket-service';
import {StompSubscription} from "@stomp/stompjs";

@Injectable({
  providedIn: 'root'
})
export class ColumnServiceImpl extends ColumnService {
  private _column$ = new BehaviorSubject<Column[]>([]);
  private columnStompSubscription?: StompSubscription

  constructor(
    private webSocketService: WebSocketService
  ) {
    super()
  }

  private boardId?: number

  override endSubscription(): void {
    if (!this.columnStompSubscription) {
      console.warn("There was no column subscription")
      return
    }
    this._column$.next([])
    this.webSocketService.unsubscribe(this.columnStompSubscription.id)
    this.columnStompSubscription = undefined
  }

  override startSubscription(boardId: number): void {
    this.boardId = boardId
    this.columnStompSubscription = this.webSocketService
      .subscribeTopicDest("privateForBoard/" + this.boardId + "/columns/all", (columns) => {
        this._column$.next(JSON.parse(columns.body).map((column: any) => Column.fromObject(column)))
      })
    this.webSocketService.send("columns/getAll", boardId);
  }

  override get columns$(): Observable<Column[]> {
    return this._column$.asObservable();
  }

  override createColumn(title: string): void {
    this.webSocketService.send("columns/create", {
      columnId: null,
      title: title,
      boardId: this.boardId
    } as columnDto)
  }

  override async deleteColumn(column: Column) {
    return new Promise<void>((resolve, error) => {
      let timeout: number | undefined = undefined;
      let errorSubscription: Subscription | undefined;
      errorSubscription = this.webSocketService.errors.subscribe((serverError) => {
        if (serverError.exceptionName == COLUMN_LOCK_COULD_NOT_BE_ACQUIRED_EXCEPTION) {
          errorSubscription?.unsubscribe()
          clearTimeout(timeout)
          error(COLUMN_LOCK_COULD_NOT_BE_ACQUIRED_EXCEPTION)
        }
      })
      timeout = setTimeout(() => {
        timeout = undefined;
        errorSubscription?.unsubscribe()
        resolve()
      }, 1000)
      this.webSocketService.send("columns/delete", {
        columnId: column.id,
        title: column.title,
        boardId: this.boardId
      } as columnDto)
    })
  };

  override updateColumn(updatedColumn: Column): void {
    this.webSocketService.send("columns/update", {
      columnId: updatedColumn.id,
      title: updatedColumn.title,
      boardId: this.boardId
    } as columnDto)
  }

  override moveColumn(column: Column, target: number): void {
    this.webSocketService.send("/columns/move/" + target, {
      columnId: column.id,
      title: column.title,
      boardId: this.boardId
    } as columnDto)
  }


}
