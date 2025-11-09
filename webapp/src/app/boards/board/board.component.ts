import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {Board} from "../entity/board";

@Component({
  selector: 'app-board',
  templateUrl: './board.component.html',
  styleUrls: ['./board.component.scss']
})
export class BoardComponent implements OnInit {

  @Input("board") board!: Board

  hoverBut = false;

  @Output() openRequest = new EventEmitter();

  @Output() leaveRequest = new EventEmitter();

  ngOnInit(): void {
    if (!this.board){
      throw new Error("Board must be set");
    }
  }

  sendOpenRequest(): void {
    this.openRequest.emit(this.board)
  }

  sendLeaveRequest(event:Event): void {
    event.stopPropagation();
    this.leaveRequest.emit(this.board)
  }

}
