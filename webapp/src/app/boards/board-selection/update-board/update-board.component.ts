import {Component, Inject, OnInit} from '@angular/core';
import {MatDialog, MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {YesNoDialogComponent, YesNoDialogData} from "../../../general/yes-no-dialog/yes-no-dialog.component";
import {getLocalization, Localization} from "../../../localization";
import {Board} from "../../entity/board";
import {BoardService} from "../../services/api/board.service";

@Component({
  selector: 'app-update-board',
  templateUrl: './update-board.component.html',
  styleUrls: ['./update-board.component.scss']
})
export class UpdateBoardComponent implements OnInit {

  local: Localization = getLocalization()

  title: string

  allowTitle = true;

  constructor(
    public dialogRef: MatDialogRef<UpdateBoardComponent>,
    @Inject(MAT_DIALOG_DATA) public board: Board,
    private dialog: MatDialog,
    private boardService: BoardService
  ) {
    this.title = board.title
  }

  ngOnInit(): void {

  }

  validateValue() {
    this.allowTitle = this.title.trim().length > 0 && this.title.trim().length <= 255
  }

  delete() {
    this.dialogRef.close()
    let deleteDialog = this.dialog.open(YesNoDialogComponent, {
      data: {
        title: this.local.deleteBoard_title,
        content: this.local.cannotBeUndone,
        no: this.local.cancel,
        yes: this.local.delete
      } as YesNoDialogData
    })
    deleteDialog.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.boardService.deleteBoard(this.board)
      }
    })
  }
}
