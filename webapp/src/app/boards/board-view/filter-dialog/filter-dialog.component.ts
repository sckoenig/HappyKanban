import {Component, ElementRef, Inject, OnDestroy, ViewChild} from '@angular/core';
import {FormControl, FormGroup} from "@angular/forms";
import {BehaviorSubject, Observable, Subject, Subscription} from "rxjs";
import {map, startWith} from "rxjs/operators";
import {COMMA, ENTER} from "@angular/cdk/keycodes";
import {MatChipInputEvent} from "@angular/material/chips";
import {MatAutocompleteSelectedEvent} from "@angular/material/autocomplete";
import * as _ from "lodash";
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {Filter} from "../../../account/entity/BoardState";
import {BoardAccessService} from "../../../account/services/api/board-access.service";
import {Account} from "../../../account/entity/account";
import {LabelService} from "../../services/api/label.service";
import {Label} from "../../entity/label";

/**
 * Component to change the card filter.
 * This component neither loads nor updates the filers.
 *
 */
@Component({
  selector: 'app-filter-dialog',
  templateUrl: './filter-dialog.component.html',
  styleUrls: ['./filter-dialog.component.scss']
})
export class FilterDialogComponent implements OnDestroy {

  separatorKeysCodes: number[] = [ENTER, COMMA];
  keywordController: FormControl


  autoCompleteLabels: Observable<Label[]>
  labelsInputController = new FormControl("")
  selectedLabelsController: FormControl = new FormControl([])
  autoCompleteLabelsSubject: Subject<Label[]>
  labelInputChangeSubscription: Subscription
  @ViewChild("labelFilterInput") labelFilterInput?: ElementRef<HTMLInputElement>

  allMembers: Account[] = []
  autoCompleteAssigneeList: Observable<Account[]>
  selectedAssigneeController: FormControl = new FormControl([])
  assigneeInputController = new FormControl("")
  autoCompleteAssigneeSubject: Subject<Account[]>
  assigneeInputChangeSubscription: Subscription
  @ViewChild("assigneeFilterInput") assigneeFilterInput?: ElementRef<HTMLInputElement>

  formGroup: FormGroup
  memberSubscription: Subscription

  labelSubscription: Subscription

  allLabels: Label[] = []
  labelsInited = false
  assigneeInited = false

  constructor(
    private dialogRef: MatDialogRef<FilterDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: FilterDialogData,
    private boardAccessService: BoardAccessService,
    private labelService: LabelService
  ) {
    this.keywordController = new FormControl(data.state.titleFilter)
    this.labelSubscription = this.labelService.labels$.subscribe(labels => {
      this.allLabels = labels
      if (!this.labelsInited) {
        this.labelsInited = true
        this.selectedLabelsController = new FormControl(this.allLabels
          .filter(label => data.state.visibleLabelsFilter.includes(label.labelId)))
      } else {
        this.selectedLabelsController.setValue(this.allLabels
          .filter(label => _.some(this.selectedLabelsController.value, it => it.labelId == label.labelId)))
      }
    })

    this.autoCompleteLabelsSubject = new BehaviorSubject(this._filterLabelsForAutocomplete(""))
    this.autoCompleteLabels = this.autoCompleteLabelsSubject.asObservable()
    this.labelInputChangeSubscription = this.labelsInputController.valueChanges.pipe(startWith(""),
      map(newLabel => this._filterLabelsForAutocomplete(newLabel))).subscribe((labels) => {
      this.autoCompleteLabelsSubject.next(labels)
    })

    this.autoCompleteAssigneeSubject = new BehaviorSubject(this._filterAssigneeForAutocomplete(""))
    this.autoCompleteAssigneeList = this.autoCompleteAssigneeSubject.asObservable()
    this.assigneeInputChangeSubscription = this.assigneeInputController.valueChanges.pipe(startWith(""),
      map(newAssignee => this._filterAssigneeForAutocomplete(newAssignee))).subscribe((assignees) => {
      this.autoCompleteAssigneeSubject.next(assignees)
    })

    this.formGroup = new FormGroup(({
      keyword: this.keywordController,
      labelsInput: this.labelsInputController,
      selectedLabels: this.selectedLabelsController
    }))

    this.memberSubscription = this.boardAccessService.members$.subscribe(next => {
        this.allMembers = next.filter(member => member.role != "VIEWER").map(member => member.account)
        if (!this.assigneeInited) {
          this.assigneeInited = true
          this.selectedAssigneeController = new FormControl(data.state.assigneeFilter
            .map(it => it == null ? -1 : this.allMembers.find(account => account.id == it)))
        }
        let containsUnassigned = this.selectedAssigneeController.value.includes(-1)
        this.selectedAssigneeController.setValue(this.allMembers
          .filter(it => _.some(this.selectedAssigneeController.value, member => member.id == it.id)))
        if (containsUnassigned) {
          this.selectedAssigneeController.setValue(this.selectedAssigneeController.value.concat(-1))
        }
        this.autoCompleteAssigneeSubject.next(this._filterAssigneeForAutocomplete(this.assigneeInputController.value))
      }
    )
  }

  addLabelByName(event: MatChipInputEvent): void {
    const name = (event.value || '').trim();
    const label = this.notListedLabels.find(it => it.name.toLowerCase() == name.toLowerCase())
    this.addLabel(label)
  }

  addAssigneeByName(event: MatChipInputEvent): void {
    const name = (event.value || '').trim();
    if (name == "unassigned") {
      this.addAssignee(-1)
    } else {
      const assignee = this.notListedNonViewerMember
        .find(it => `${it.name} ${it.surname}`.toLowerCase() == name.toLowerCase())
      this.addAssignee(assignee)
    }
  }

  addLabel(label: Label | undefined): void {
    if (label) {
      this.selectedLabelsController.setValue(this.selectedLabelsController.value.concat(label))
    }
    this.labelFilterInput!.nativeElement.value = ""
    this.labelsInputController.setValue("");
    this.autoCompleteLabelsSubject.next(this.notListedLabels)
  }

  addAssignee(assignee: Account | -1 | undefined): void {
    if (assignee) {
      this.selectedAssigneeController.setValue(this.selectedAssigneeController.value.concat(assignee))
    }
    this.assigneeFilterInput!.nativeElement.value = ""
    this.assigneeInputController.setValue("");
    this.autoCompleteAssigneeSubject.next(this.notListedNonViewerMember)
  }

  labelFromAutoCompleteSelected(event: MatAutocompleteSelectedEvent): void {
    this.addLabel(event.option.value)
  }

  assigneeFromAutoCompleteSelected(event: MatAutocompleteSelectedEvent): void {
    this.addAssignee(event.option.value)
  }

  removeLabelChip(label: Label) {
    this.selectedLabelsController.setValue(this.selectedLabelsController.value.filter((it: Label) => it.labelId != label.labelId))
    this.autoCompleteLabelsSubject.next(this._filterLabelsForAutocomplete(this.labelsInputController.value))
  }

  removeAssigneeChip(assignee: Account | -1) {
    this.selectedAssigneeController.setValue(this.selectedAssigneeController.value.filter((it: Account | -1) => it != assignee))
    this.autoCompleteAssigneeSubject.next(this._filterAssigneeForAutocomplete(this.assigneeInputController.value))
  }

  private get notListedLabels() {
    return this.allLabels.filter(label => !this.selectedLabelsController.value.includes(label))
  }

  private get notListedNonViewerMember() {
    return this.allMembers.filter(member => !this.selectedAssigneeController.value.includes(member))
  }

  private _filterLabelsForAutocomplete(value: string | Label): Label[] {
    if (!_.isString(value)) {
      return []
    }
    return this.notListedLabels.filter(label => label.name.toLowerCase().includes(value.toLowerCase()))
  }

  private _filterAssigneeForAutocomplete(value: string | Account): Account[] {
    if (!_.isString(value)) {
      return []
    }
    return this.notListedNonViewerMember.filter(member => `${member.name} ${member.surname}`.toLowerCase().includes(value.toLowerCase()))
  }

  filter() {
    let containsUnassigned = this.selectedAssigneeController.value.includes(-1)
    let assignee =  this.selectedAssigneeController.value.map((it: Account | -1) => it == -1 ? null : it.id)
      //only return still existing members
      .filter((userId: number) => this.allMembers.find(member => member?.id == userId))
    if (containsUnassigned) {
      assignee.push(null)
    }
    this.dialogRef.close({
      assigneeFilter: assignee,
      titleFilter: this.keywordController.value,
      visibleLabelsFilter: this.selectedLabelsController.value.map((it: Label) => it.labelId)
        //only return still existing labels
        .filter((labelId: number) => this.allLabels.find(label => label.labelId == labelId))
    } as Filter)
  }

  ngOnDestroy(): void {
    this.memberSubscription.unsubscribe()
  }
}

export type FilterDialogData = {
  state: Filter,
  boardId: number,
}
