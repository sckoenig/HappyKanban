import {AfterViewInit, Component, ElementRef, Inject, OnDestroy, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {Card} from "../enitity/card";
import {getLocalization, Localization} from "../../localization";
import {YesNoDialogComponent, YesNoDialogData} from "../../general/yes-no-dialog/yes-no-dialog.component";
import {CardService} from "../services/api/card.service";
import {CardDto} from "../enitity/card-dto";
import {FormControl, FormGroup, Validators} from "@angular/forms";
import {Account} from "../../account/entity/account";
import {BoardAccessService} from "../../account/services/api/board-access.service";
import {Observable, Subscription} from "rxjs";
import {map} from "rxjs/operators";
import {Label} from "../../boards/entity/label";
import {LabelService} from "../../boards/services/api/label.service";
import * as _ from "lodash";

@Component({
  selector: 'app-create-or-update-card-dialog',
  templateUrl: './create-or-update-card-dialog.component.html',
  styleUrls: ['./create-or-update-card-dialog.component.scss']
})
export class CreateOrUpdateCardDialogComponent implements OnInit, AfterViewInit, OnDestroy {

  local: Localization = getLocalization()
  title: string
  description: string

  allowSave: boolean = false

  private readonly columnID?: number

  cardDetailsForm:FormGroup

  titleController:FormControl
  descriptionController:FormControl
  chosenMember:FormControl
  chosenLabels:FormControl
  costController:FormControl
  priorityController:FormControl
  labelSubscription: Subscription

  card?: Card


  assignable:Observable<Account[]>
  labelable:Label[] = []
  labelById: {[labelId: number]: Label} = {}

  constructor(
    private elem: ElementRef,
    private dialogRef: MatDialogRef<CreateOrUpdateCardDialogComponent>,
    private dialog: MatDialog,
    public boardAccessService: BoardAccessService,
    public labelService: LabelService,
    @Inject(MAT_DIALOG_DATA) public data: Card | number | undefined,
    private cardService: CardService
  ) {
    if (typeof data == 'number') {
      this.columnID = data;
    } else {
      this.card = data
    }
    this.title = this.card?.title ?? ""
    this.description = this.card?.description ?? ""
    let assignee = this.card?.assignee ?? -1
    let labels = this.card?.assignedLabels ?? null
    let cost = this.card?.cost ?? 0
    let priority = this.card?.priority ?? 0
    this.titleController = new FormControl(this.title,[Validators.required,Validators.maxLength(255)])
    this.descriptionController = new FormControl(this.description,[Validators.maxLength(15000)])
    this.chosenMember =  new FormControl(assignee)
    this.chosenLabels = new FormControl(labels)
    this.priorityController =  new FormControl(priority)
    this.costController =  new FormControl(cost)
    this.cardDetailsForm = new FormGroup( {
      title: this.titleController,
      description: this.descriptionController,
      chosenMember: this.chosenMember,
      cost: this.costController,
      priority: this.priorityController,
      chosenLabels: this.chosenLabels
    })
    this.assignable = this.boardAccessService.members$
      .pipe(map(members => members.
        filter(member=>member.role != "VIEWER")
        .map(member=>member.account)))
    this.labelSubscription = labelService.labels$.subscribe(labels => {
      this.labelable = labels
      // @ts-ignore
      this.labelById = {}
      for (let label of labels){
        this.labelById[label.labelId]=label
      }
      this.chosenLabels.setValue(_.intersection(this.chosenLabels.value,labels.map(label => label.labelId)))
    })
  }

  validateValues() {
    this.allowSave = this.title.length != 0
  }

  ngOnInit(): void {
  }

  delete() {
    this.dialogRef.close("keepLocked")
    let deleteDialog = this.dialog.open(YesNoDialogComponent, {
      data: {
        title: this.local.deleteCard_title,
        content: this.local.deleteCard_content,
        no: this.local.cancel,
        yes: this.local.delete
      } as YesNoDialogData
    })
    deleteDialog.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.cardService.deleteCard(this.card!!)
      } else{
        this.cardService.unlockCard(this.card!)
      }
    })
  }

  save(): void{
    let returnValue;
    if (this.card) {
      this.card.title = this.titleController?.value
      this.card.description = this.descriptionController?.value
      this.card.assignee = this.chosenMember.value >= 0 ? this.chosenMember.value : null
      this.card.priority = this.priorityController?.value
      this.card.cost = this.costController?.value
      this.card.assignedLabels = this.chosenLabels.value
      returnValue = this.card
    } else {
      returnValue = {
        title: this.titleController?.value,
        description: this.descriptionController?.value,
        cardId: null,
        columnId: this.columnID,
        assignee:  this.chosenMember.value >= 0 ? this.chosenMember.value : null,
        priority: this.priorityController?.value,
        cost: this.costController?.value,
        labels: this.chosenLabels.value
      } as CardDto
    }
    this.dialogRef.close(returnValue)
  }

  ngAfterViewInit(): void {
    // workaround to bypass the view encapsulation of the mat-form-field
    this.elem.nativeElement.querySelector('.titleInput .mat-form-field-flex')
      .style.background = "unset"
  }

  onCatRemoved(label: string) {
    const labels = this.chosenLabels.value as string[];
    this.removeFirst(labels, label);
    this.chosenLabels.setValue(labels); // To trigger change detection
  }
  private removeFirst(array: string[], toRemove: string): void {

    const index = array.indexOf(toRemove);
    if (index !== -1) {
      array.splice(index, 1);
    }
  }

  ngOnDestroy(): void {
    this.labelSubscription.unsubscribe()
  }


}
