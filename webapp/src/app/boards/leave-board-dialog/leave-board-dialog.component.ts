import {Component, Inject, OnDestroy, OnInit} from '@angular/core';
import {BoardAccessService} from 'src/app/account/services/api/board-access.service';
import {Member, Role} from "../../account/entity/member";
import {Subscription} from "rxjs";
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Account} from "../../account/entity/account";

/**
 * Dialog to leave a board. This dialog handles the whole process
 */
@Component({
  selector: 'app-leave-board-dialog',
  templateUrl: './leave-board-dialog.component.html',
  styleUrls: ['./leave-board-dialog.component.scss']
})
export class LeaveBoardDialogComponent implements OnInit, OnDestroy {

  constructor(
    private boardAccessService: BoardAccessService,
    private dialogRef: MatDialogRef<LeaveBoardDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: LeaveBoardDialogData,
  ) {

  }

  private memberSubscription?: Subscription
  private roleSubscription?: Subscription
  public otherMembers: Member[] = []
  private ownRole: Role = "VIEWER"
  public lastMember = false
  /**
   * Whether there is no other admin in the board
   */
  public lastAdmin = false
  /**
   * The account that should become the new admin
   */
  public newAdmin?: Account

  ngOnInit(): void {
    this.boardAccessService.startSubscription(this.data.boardID)
    this.memberSubscription = this.boardAccessService.members$.subscribe(members => {
      this.otherMembers = members.filter(member => member.account.id != this.data.userId)
      this.setLastAdmin()
    })
    this.roleSubscription = this.boardAccessService.ownRole$.subscribe(role => {
      this.ownRole = role
      this.setLastAdmin()
    })
  }


  private setLastAdmin() {
    this.lastAdmin = this.ownRole == "ADMIN" && this.otherMembers.filter(member => member.role == "ADMIN").length == 0
    this.lastMember = this.otherMembers.length == 0
  }

  ngOnDestroy(): void {
    this.memberSubscription?.unsubscribe()
    this.memberSubscription = undefined
    this.roleSubscription?.unsubscribe()
    this.roleSubscription = undefined
    this.boardAccessService.endSubscription()
  }

  /**
   * Leaves the board and may change the role of {@link #newAdmin} to admin
   */
  leave() {
    this.boardAccessService.leave(this.newAdmin?.id ?? null)
    this.ngOnDestroy()
    this.dialogRef.close(true)
  }

}

export type LeaveBoardDialogData = {
  boardID: number,
  userId: number
}
