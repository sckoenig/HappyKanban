import { Injectable } from '@angular/core';
import {WebSocketService} from 'src/app/general/services/api/web-socket-service';
import {BoardStateService} from "../api/board-state.service";
import {BoardState} from "../../entity/BoardState";

@Injectable({
  providedIn: 'root'
})
export class BoardStateServiceImpl extends BoardStateService{

  constructor(
    private webSocketService: WebSocketService
  ) {
    super()
  }

  getBoardState(boardId: number): Promise<BoardState> {
    return this.webSocketService.sendAndHandle(
      "boardState/get",
      boardId,
      "queue/boardState/current",
      "BoardAccessNotfoundException",
      (data, resolve, error) =>{
        if (data && data !== "null") {
          resolve(JSON.parse(data) as BoardState)
        } else {
          error("Failed to fetch the board state")
        }
      }
    )
  }

  updateBoardState(boardId: number, boardState: BoardState): Promise<boolean> {
    return this.webSocketService.sendAndHandle(
      "boardState/"+boardId+"/update",
      boardState,
      "queue/boardState/updated",
      "BoardAccessNotfoundException",
      (data, resolve, error) =>{
        if (data && data !== "null") {
          resolve(true)
        } else {
          error("Failed to save the board state")
        }
      }
    )
  }
}
