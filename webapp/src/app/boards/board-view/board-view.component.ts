import {Component, OnDestroy, OnInit} from '@angular/core';
import {UserService} from "../../account/services/api/user.service";
import {BoardService} from "../services/api/board.service";
import {Account} from "../../account/entity/account";
import {ActivatedRoute} from "@angular/router";
import {Board} from "../entity/board";
import {first, tap} from "rxjs/operators";
import {Observable, Subscription} from "rxjs";
import * as _ from "lodash";
import {Location} from "@angular/common";
import {Column} from "../../column/entity/column";
import {ColumnService} from "../../column/services/api/column.service";
import {MatDialog} from "@angular/material/dialog";
import {moveItemInArray, CdkDragDrop} from '@angular/cdk/drag-drop';
import {
  SimpleInputDialogComponent,
  SimpleInputDialogData
} from "../../general/simple-input-dialog/simple-input-dialog.component";
import {getLocalization, Localization} from "../../localization";
import {UpdateColumnDialogComponent} from "../../column/update-column-dialog/update-column-dialog.component";
import {ViewMoodComponent, viewMoodData} from "../../mood/view-mood/view-mood.component";
import {MoodService} from "../../mood/services/api/mood.service";
import {AddMoodComponent, givenMood} from "../../mood/add-mood/add-mood.component";
import {InfoDialogComponent, InfoDialogData} from "../../general/info-dialog/info-dialog.component";
import {BoardAccessService} from "../../account/services/api/board-access.service";
import {BoardMembersComponent} from "../../account/board-members/board-members.component";
import {UpdateBoardComponent} from "../board-selection/update-board/update-board.component";
import {BoardStateService} from 'src/app/account/services/api/board-state.service';
import {BoardState, Filter, SortingDirection, SortingType} from "../../account/entity/BoardState";
import {LabelsComponent} from "../labels/labels.component";
import {LabelService} from "../services/api/label.service";
import {FilterDialogComponent, FilterDialogData} from "./filter-dialog/filter-dialog.component";
import {CardService} from "../../cards/services/api/card.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-board-view',
  templateUrl: './board-view.component.html',
  styleUrls: ['./board-view.component.scss']
})
export class BoardViewComponent implements OnInit, OnDestroy {

  local: Localization = getLocalization()

  currentUser?: Account

  boardId?: number

  board?: Board

  boardSubscription?: Subscription

  accountSubscription?: Subscription

  columns?: Observable<Column[]>

  columnsList?: Column[]

  currentBoardState?: BoardState

  collapsedColumns: { [id: number]: boolean } = {}

  constructor(
    private userService: UserService,
    public boardService: BoardService,
    private location: Location,
    private route: ActivatedRoute,
    public dialog: MatDialog,
    private moodService: MoodService,
    private columnService: ColumnService,
    public boardAccessService: BoardAccessService,
    private boardStateService: BoardStateService,
    private labelService: LabelService,
    private cardService: CardService,
    private snackbar: MatSnackBar
  ) {
    route.params.pipe(first()).subscribe((params) => {
      this.boardId = _.parseInt(params.id)
      if (!this.boardId) {
        location.back();
        return
      }
      this.columns = columnService.columns$.pipe(tap(columns => columns
        .sort((a, b) => a.position - b.position)))
      this.boardSubscription = boardService.boards$.subscribe((boards) => {
        this.board = _.find(boards, board => board.id == this.boardId)
        if (!this.board) {
          console.warn("No access to board " + this.boardId)
          location.back();
          return
        } else {
          this.boardStateService.getBoardState(this.boardId!)
            .then(state => {
              this.currentBoardState = state
              this.collapsedColumns = {}
              cardService.setFilterAndSorting(state)
              for (let columnId of state.collapsedColumns) {
                this.collapsedColumns[columnId] = true
              }
            })
          columnService.startSubscription(this.boardId!!)
          boardAccessService.startSubscription(this.boardId!!)
          labelService.startSubscription(this.boardId!)
          this.columns = columnService.columns$.pipe(tap(columns => columns
            .sort((a, b) => a.position - b.position)))
          this.columns.subscribe((list) => {
            this.columnsList = list
          })
        }
      })
    })
    this.accountSubscription = userService.currentUser.subscribe((user) => {
      this.currentUser = user;
    })
  }

  dropColumn(event: CdkDragDrop<Column[]>) {
    this.columnService.moveColumn(this.columnsList!![event.previousIndex], event.currentIndex);
    moveItemInArray(this.columnsList!!, event.previousIndex, event.currentIndex);
  }

  ngOnDestroy(): void {
    this.boardSubscription?.unsubscribe()
    this.boardAccessService.endSubscription()
    this.accountSubscription?.unsubscribe()
    this.columnService.endSubscription()
    this.labelService.endSubscription()
  }

  ngOnInit(): void {
  }

  moveColumnPredicate() {
    return this.boardAccessService.canMoveColumns();
  }

  createColumn() {
    this.dialog.open(SimpleInputDialogComponent, {
      data: {
        validValue: "notEmpty",
        value: "",
        label: this.local.Name,
        placeholder: this.local.enterName,
        title: this.local.createNewColumn_Title,
        action: this.local.save,
        maxLength: 255
      } as SimpleInputDialogData
    }).afterClosed().subscribe((title) => {
      if (title != undefined) {
        this.columnService.createColumn(title)
      }
    })
  }

  editColumn(column: Column) {
    let dialogRef = this.dialog.open(UpdateColumnDialogComponent, {
      data: column
    })
    dialogRef.afterClosed().subscribe(newTitle => {
      if (newTitle != undefined) {
        column.title = newTitle
        this.columnService.updateColumn(column);
      }
    })
  }

  toggleCollapsed(column: Column) {
    if (!this.currentBoardState) return
    this.collapsedColumns[column.id] = !this.collapsedColumns[column.id]
    this.currentBoardState!.collapsedColumns = Object.keys(this.collapsedColumns)
      .filter(key => this.collapsedColumns[key as any]).map(it => Number(it))
    this.boardStateService.updateBoardState(this.boardId!!, this.currentBoardState!)
  }

  editBoard(board: Board) {
    let dialogRef = this.dialog.open(UpdateBoardComponent, {
      data: board
    })
    dialogRef.afterClosed().subscribe(newTitle => {
      if (newTitle != undefined) {
        board.title = newTitle
        this.boardService.updateBoard(board);
      }
    })
  }

  openMoodBoard() {
    this.dialog.open(ViewMoodComponent, {data: this.boardId as viewMoodData})
  }

  async voteMood() {
    if (await this.moodService.canVote(this.boardId!)) {
      this.dialog.open(AddMoodComponent, {autoFocus: false}).afterClosed().subscribe((vote: givenMood | undefined) => {
        if (vote) {
          this.moodService.sendMoodData({
            voting: vote.mood,
            comment: vote.comment,
            boardId: this.boardId!
          })
        }
      })
    } else {
      this.dialog.open(InfoDialogComponent, {
        data: {
          title: "Document your mood today",
          value: "Thank you for your vote! You can vote again tomorrow."
        } as InfoDialogData
      })

      console.log()
    }
  }

  trackColumns(index: number, column: Column) {
    return column?.id
  }

  openMemberDialog() {
    this.dialog.open(BoardMembersComponent, {
      autoFocus: false
    });
  }

  openLabelDialog() {
    this.dialog.open(LabelsComponent, {
      autoFocus: false
    })
  }

  showFilter() {
    this.dialog.open(FilterDialogComponent, {
      position: {
        top: "50px",
        right: "150px"
      },
      data: {
        boardId: this.boardId,
        state: this.currentBoardState || {assigneeFilter: [], titleFilter: "", visibleLabelsFilter: []}
      } as FilterDialogData
    }).afterClosed().subscribe((newFilter: Filter | undefined) => {
      if (newFilter) {
        this.applyBoardStateChange(newFilter, this.local.failedToSaveFilter)
      }
    })
  }

  private applyBoardStateChange(change: Filter | { sortingType: SortingType } | { sortingDirection: SortingDirection },
                                errorMessage: string) {
    this.currentBoardState = _.mergeWith(this.currentBoardState!, change, (obj: any, src: any) => {
      if (_.isArray(src)) {
        return src
      }
      return undefined
    })
    this.cardService.setFilterAndSorting(this.currentBoardState)
    this.boardStateService.updateBoardState(this.boardId!, this.currentBoardState!)
      .then(() => {
      }, () => this.snackbar.open(errorMessage, "close", {duration: 3000}))
  }

  applySortingType(sorting: SortingType) {
    this.applyBoardStateChange({sortingType: sorting}, this.local.failedToSaveSorting)
  }

  sortingTypeValues: { value: SortingType, viewValue: string }[] = [
    {value: "CREATED", viewValue: "created"},
    {value: "UPDATED", viewValue: "updated"},
    {value: "TITLE", viewValue: "title"},
    {value: "PRIORITY", viewValue: "priority"},
    {value: "COST", viewValue: "cost"},
  ]

  toggleSortingDirection() {
    this.currentBoardState!.sortingDirection = this.currentBoardState!.sortingDirection == "ASCENDING" ?
      "DESCENDING" : "ASCENDING"
    this.applyBoardStateChange(this.currentBoardState!, this.local.failedToSaveSorting)
  }
}
