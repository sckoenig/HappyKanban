import {Component, Inject, OnDestroy, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Card} from "../enitity/card";
import {Account} from "../../account/entity/account";
import {Subscription} from "rxjs";
import {Member} from 'src/app/account/entity/member';
import {BoardAccessService} from "../../account/services/api/board-access.service";
import {Label} from "../../boards/entity/label";
import {LabelService} from "../../boards/services/api/label.service";

@Component({
  selector: 'app-card-info-dialog',
  templateUrl: './card-info-dialog.component.html',
  styleUrls: ['./card-info-dialog.component.scss']
})
export class CardInfoDialogComponent implements OnInit, OnDestroy {

  assignedAccount?: Account
  memberSubscription?: Subscription
  propertySubscription?: Subscription
  members: Member[] = []
  labelFromId: {[labelId: number]: Label} = {}
  labelSubscription: Subscription

  constructor(
    public boardAccessService: BoardAccessService,
    public dialogRef: MatDialogRef<CardInfoDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: Card,
    private labelService: LabelService
  ) {
    if (this.data) {
      this.memberSubscription = this.boardAccessService.members$.subscribe(members => {
          this.members = members
          this.updateData()
        }
      )
    }
    this.labelSubscription = labelService.labels$.subscribe(labels => {
      // @ts-ignore
      this.labelFromId = {}
      for (let label of labels){
        this.labelFromId[label.labelId]=label
      }
    })
  }

  updateData(){
    this.assignedAccount = this.members.find(member => member.account.id == this.data.assignee)?.account
  }

  ngOnDestroy(): void {
    this.memberSubscription?.unsubscribe()
    this.propertySubscription?.unsubscribe()
    this.labelSubscription.unsubscribe()
  }

  ngOnInit(): void {
  }

  edit() {
    this.dialogRef.close(this.data)
  }

  close() {
    this.dialogRef.close(false)
  }
}
