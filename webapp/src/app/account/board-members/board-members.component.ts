import {Component, OnDestroy, OnInit} from '@angular/core';
import {BoardAccessService} from "../services/api/board-access.service";
import {Subscription} from "rxjs";
import {MatDialog, MatDialogRef} from "@angular/material/dialog";
import {InviteDialogComponent, InviteDialogOut} from "../invite-dialog/invite-dialog.component";
import {Member, Role, ROLE_VALUE_TEXTS, ROLE_VALUES} from "../entity/member";
import {getLocalization} from "../../localization";
import {UserService} from '../services/api/user.service';
import {Account} from "../entity/account";
import {YesNoDialogComponent, YesNoDialogData} from "../../general/yes-no-dialog/yes-no-dialog.component";

@Component({
  selector: 'app-board-members',
  templateUrl: './board-members.component.html',
  styleUrls: ['./board-members.component.scss']
})
export class BoardMembersComponent implements OnInit, OnDestroy {

  private local = getLocalization()
  private currentUserSubscription?: Subscription

  roleValues = ROLE_VALUES

  roleValuesText = ROLE_VALUE_TEXTS

  constructor(
    public dialogRef: MatDialogRef<BoardMembersComponent>,
    public memberService: BoardAccessService,
    private dialog: MatDialog,
    private userService: UserService
  ) {
  }

  /**
   * The logged-in account
   */
  currentUser?: Account

  ngOnInit(): void {
    this.currentUserSubscription = this.userService.currentUser.subscribe(user =>
      this.currentUser = user
    )
  }

  changeRole(role: Role, member: Member) {
    this.memberService.changeRole(member.account, role)
  }

  remove(member: Member) {
    this.dialog.open(YesNoDialogComponent, {
      data: {
        yes: this.local.remove,
        no: this.local.cancel,
        content: undefined,
        title: this.local.removeUserQuestion
      } as YesNoDialogData
    }).afterClosed().subscribe((response) => {
      if (response) {
        this.memberService.removeFromBoard(member.account)
      }
    })
  }

  invite() {
    let out:InviteDialogOut = {
      role: "WRITER"
    }
    this.dialog.open(InviteDialogComponent,
      {
        data: out
      }).afterClosed()
      .subscribe(result => {
        if (result) {
          this.memberService.inviteMember(result, out.role)
        }
      })
  }

  ngOnDestroy(): void {
    this.currentUserSubscription?.unsubscribe()
  }

  close() {
    this.dialogRef.close(false)
  }
}
