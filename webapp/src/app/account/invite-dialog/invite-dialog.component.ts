import {Component, Inject, OnInit} from '@angular/core';
import {SimpleInputDialogData} from "../../general/simple-input-dialog/simple-input-dialog.component";
import {getLocalization, Localization} from "../../localization";
import {Role, ROLE_VALUES} from "../entity/member";
import {MAT_DIALOG_DATA} from "@angular/material/dialog";

@Component({
  selector: 'app-invite-dialog',
  templateUrl: './invite-dialog.component.html',
  styleUrls: ['./invite-dialog.component.scss']
})
export class InviteDialogComponent implements OnInit {
  local: Localization = getLocalization()
  data:SimpleInputDialogData
  constructor(@Inject(MAT_DIALOG_DATA) public out: InviteDialogOut,) {
    this.data =  {
      value: "",
      label: this.local.email,
      title: this.local.inviteMemberTitle,
      validValue: "email",
      maxLength: 255,
      action: this.local.invite,
      placeholder: this.local.enterEmail
    }
  }

  roleValues = ROLE_VALUES

  ngOnInit(): void {
  }

}

export type InviteDialogOut = {
  role: Role
}
