import {Component, OnDestroy, OnInit} from '@angular/core';
import {Account} from "../../account/entity/account";
import {UserService} from "../../account/services/api/user.service";
import {BoardService} from "../services/api/board.service";
import {Board} from "../entity/board";
import {MatDialog} from "@angular/material/dialog";
import {
  SimpleInputDialogComponent,
  SimpleInputDialogData
} from "../../general/simple-input-dialog/simple-input-dialog.component";
import {getLocalization, Localization} from "../../localization";
import {FormControl} from "@angular/forms";
import {Router} from "@angular/router";
import {Subscription} from "rxjs";
import {LeaveBoardDialogComponent, LeaveBoardDialogData} from "../leave-board-dialog/leave-board-dialog.component";

@Component({
  selector: 'app-board-selection',
  templateUrl: './board-selection.component.html',
  styleUrls: ['./board-selection.component.scss']
})
export class BoardSelectionComponent implements OnInit, OnDestroy {

  local: Localization = getLocalization()

  userSubscription?: Subscription

  constructor(
    private userService: UserService,
    public boardService: BoardService,
    private dialog: MatDialog,
    private router: Router
  ) {
    this.userSubscription = userService.currentUser.subscribe((user) => {
      this.currentUser = user;
    })
  }

  ngOnDestroy(): void {
    if (this.userSubscription) {
      this.userSubscription.unsubscribe()
    }
  }

  currentUser?: Account

  ngOnInit(): void {

  }

  createNewBoard() {
    let dialogRef = this.dialog.open(SimpleInputDialogComponent, {
      data: {
        action: this.local.save,
        value: "",
        label: this.local.Name,
        placeholder: this.local.enterName,
        title: this.local.createNewBoard_Title,
        validValue: "notBlank",
        maxLength: 255
      } as SimpleInputDialogData
    })
    dialogRef.afterClosed().subscribe(title => {
        if (title != undefined) {
          this.boardService.createNewBoard(title)
        }
      }
    )
  }

  leaveBoard(board: Board) {
    this.dialog.open(LeaveBoardDialogComponent, {
      data: {
        boardID: board.id,
        userId: this.currentUser?.id
      } as LeaveBoardDialogData
    })
  }

  openBoard(board: Board) {
    this.router.navigate(['board', board.id])
      .catch((err) => {
        console.error(err)
      })
  }

  public noWhitespaceValidator(control: FormControl) {
    const isWhitespace = (control.value || '').trim().length === 0;
    const isValid = !isWhitespace;
    return isValid ? null : {'whitespace': true};
  }
}
