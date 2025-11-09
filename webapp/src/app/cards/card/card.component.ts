import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {Required} from "../../general/decorator/requiredDecorator";
import {Card} from "../enitity/card";
import {MatDialog, MatDialogRef} from "@angular/material/dialog";
import {CardInfoDialogComponent} from "../card-info-dialog/card-info-dialog.component";
import {Account} from "../../account/entity/account";
import {BoardAccessService} from "../../account/services/api/board-access.service";
import {Subscription} from "rxjs";
import {Member} from 'src/app/account/entity/member';
import {MatSnackBar} from "@angular/material/snack-bar";
import {CardService} from "../services/api/card.service";
import {
  CreateOrUpdateCardDialogComponent
} from "../create-or-update-card-dialog/create-or-update-card-dialog.component";
import {LabelService} from "../../boards/services/api/label.service";
import {Label} from "../../boards/entity/label";


@Component({
  selector: 'app-card',
  templateUrl: './card.component.html',
  styleUrls: ['./card.component.scss']
})
export class CardComponent implements OnInit, OnDestroy, OnChanges {
  assignedAccount?: Account
  memberSubscription?: Subscription
  labelFromId?: {[labelId: number]: Label} = undefined
  labelSubscription: Subscription

  constructor(
    private dialog: MatDialog,
    private cardService: CardService,
    private snackbar: MatSnackBar,
    private boardAccessService: BoardAccessService,
    private labelService: LabelService
  ) {
    this.labelSubscription = labelService.labels$.subscribe(labels => {
      this.labelFromId = {}
      for (let label of labels){
        this.labelFromId[label.labelId]=label
      }
    })
  }

  private members: Member[] = []
  @Required @Input("data") data!:Card

  ngOnInit(): void {
    if (this.data) {
      this.memberSubscription = this.boardAccessService.members$.subscribe(members => {
          this.members = members
          this.updateAssignedAccount()
        }
      )
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['data']) {
      this.updateAssignedAccount()
      if(this.openDialog){
        this.openDialog.componentInstance.data = this.data
        this.openDialog.componentInstance.updateData()
      }
    }
  }

  private updateAssignedAccount() {
    this.assignedAccount = this.members.find(member => member.account.id == this.data.assignee)?.account
  }

  private openDialog?:MatDialogRef<CardInfoDialogComponent>;

  openInfo() {
    this.openDialog = this.dialog.open(CardInfoDialogComponent, {
      data: this.data, autoFocus:false
    })
    this.openDialog.afterClosed().subscribe(async (editRequest) => {
      this.openDialog = undefined
      if (editRequest) {
        if (await this.cardService.lockCard(this.data)) {
           this.editCard(editRequest)
        } else {
           this.snackbar.open("Card can't be edited at the moment", "close", {duration: 2000});
        }
      }
    })
  }


  /**
   * Pass the reference and do not use this.data to also work if the card was moved
   * @param card
   */
  editCard(card: Card) {
    this.dialog.open(CreateOrUpdateCardDialogComponent, {
      data: card
    }).afterClosed().subscribe((result: Card | undefined | "keepLocked") => {
      if(result != "keepLocked"){
        if (result) {
          this.cardService.updateCard(result, card.column)
        }
        this.cardService.unlockCard(card)
      }
    })
  }


  ngOnDestroy(): void {
    this.memberSubscription?.unsubscribe()
    this.labelSubscription.unsubscribe()
  }

}
