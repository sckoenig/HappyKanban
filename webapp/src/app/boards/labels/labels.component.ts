import {Component, OnDestroy, OnInit} from '@angular/core';
import {MatDialog, MatDialogRef} from "@angular/material/dialog";
import {UserService} from "../../account/services/api/user.service";
import {Subscription} from "rxjs";
import {Account} from "../../account/entity/account";
import {LabelService} from "../services/api/label.service";


import {Label} from "../entity/label";
import {CreateOrUpdateLabelDialogData, UpdateLabelComponent} from "./update-label/update-label.component";
import {YesNoDialogComponent, YesNoDialogData} from "../../general/yes-no-dialog/yes-no-dialog.component";
import {getLocalization, Localization} from "../../localization";

@Component({
  selector: 'app-labels',
  templateUrl: './labels.component.html',
  styleUrls: ['./labels.component.scss']
})
export class LabelsComponent implements OnInit, OnDestroy {

  private currentUserSubscription?: Subscription
  local: Localization = getLocalization()



  constructor(
    public dialogRef: MatDialogRef<LabelsComponent>,
    public labelService: LabelService,
    private dialog: MatDialog,
    private userService: UserService
  ) {
  }

  currentUser?: Account

  ngOnInit(): void {
    this.currentUserSubscription = this.userService.currentUser.subscribe(user =>
      this.currentUser = user
    )
  }

  createNewLabel() {
    let out:CreateOrUpdateLabelDialogData = {
      isEdit: false,
      in: {label: undefined}, out:{color:""}
    }
    this.dialog.open(UpdateLabelComponent,
      {
        data: out
      }).afterClosed()
      .subscribe(result => {
        if (result) {
          this.labelService.createNewLabel(result, out.out.color)
        }
      })
  }

  editLabel(label: Label) {
    let out:CreateOrUpdateLabelDialogData = {
      isEdit: true,
      in: {label: label}, out:{color:""}
    }
    let dialogRef = this.dialog.open(UpdateLabelComponent, {
      data: out
    })
    dialogRef.afterClosed().subscribe(newName => {
      if (newName != undefined) {
        label.name = newName
        label.color = out.out.color
        this.labelService.updateLabel(label);
      }
    })
  }

  deleteLabel(label: Label){
    let deleteDialog = this.dialog.open(YesNoDialogComponent,{
      data: {
        title: this.local.deleteLabel_title,
        content: this.local.deleteLabel_content,
        no: this.local.cancel,
        yes: this.local.delete
      } as YesNoDialogData
    })
    deleteDialog.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.labelService.deleteLabel(label)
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
