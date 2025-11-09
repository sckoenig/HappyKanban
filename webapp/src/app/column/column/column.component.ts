import {
  Component,
  EventEmitter,
  Input,
  NgZone,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges
} from '@angular/core';
import {Column} from "../entity/column";
import {Required} from "../../general/decorator/requiredDecorator";
import {CardService} from 'src/app/cards/services/api/card.service';
import {Card} from "../../cards/enitity/card";
import {MatDialog} from "@angular/material/dialog";
import {
  CreateOrUpdateCardDialogComponent
} from "../../cards/create-or-update-card-dialog/create-or-update-card-dialog.component";
import {CardDto} from "../../cards/enitity/card-dto";
import {Board} from 'src/app/boards/entity/board';
import {CdkDrag, CdkDragDrop} from '@angular/cdk/drag-drop';
import {Subscription} from "rxjs";
import {BoardAccessService} from "../../account/services/api/board-access.service";

@Component({
  selector: 'app-column',
  templateUrl: './column.component.html',
  styleUrls: ['./column.component.scss']
})
export class ColumnComponent implements OnInit, OnDestroy, OnChanges {

  @Required @Input("data") data!: Column
  @Required @Input("board") board!: Board
  @Output("edit") edit = new EventEmitter<Column>();
  @Output("toggleCollapsed") toggleCollapsed = new EventEmitter<Column>()
  @Input("collapsed") collapsed = false

  useDisplayNone = false

  /**
   * Whether the collapse animation is in progress
   */
  inToggleCollapseAnimation = false

  constructor(
    private cardService: CardService,
    private dialog: MatDialog,
    public boardAccessService: BoardAccessService,
    private zone: NgZone
  ) {
  }

  cards: Card[] = []

  dropTarget: Card[] = []

  cardSubscription?: Subscription

  ngOnInit(): void {
    (this.dropTarget as any).ownerColumnComponent = this
    this.cardSubscription = this.cardService.getObservableOfCards(this.data, this.board).subscribe(cards => {
      this.cards = cards;
    })
    this.inToggleCollapseAnimation = false
    this.useDisplayNone = this.collapsed
  }


  ngOnChanges(changes: SimpleChanges): void {
    if (changes['collapsed']) {
      this.inToggleCollapseAnimation = true;
      setTimeout(() => {
        this.zone.run(() => this.useDisplayNone = this.collapsed)

      }, 500)
      setTimeout(() => {
        this.zone.run(() => this.inToggleCollapseAnimation = false)
      }, 1000)
    }
  }

  editRequest() {
    this.edit.emit(this.data)
  }

  collapseRequest() {
    if (!this.inToggleCollapseAnimation) {
      this.toggleCollapsed.emit(this.data)
    }
  }

  addCard() {
    this.dialog.open(CreateOrUpdateCardDialogComponent, {
      data: this.data.id, autoFocus: false
    }).afterClosed().subscribe((result: CardDto | undefined) => {
      if (result) {
        this.cardService.createCard(result)
      }
    })
  }

  ngOnDestroy(): void {
    this.cardSubscription?.unsubscribe()
  }

  noReturnPredicate() {
    return false;
  }

  moveCardsPredicate() {
    return this.boardAccessService.canMoveCards();
  }

  anotherCol(item: CdkDrag<Card>) {
    return !this.cards.includes(item.data)
  }

  /**
   * Moves a card to a new position resulting from a drag and drop
   * @param event
   */
  moveCard(event: CdkDragDrop<Card[]>) {
    let card = (event.previousContainer.data[event.previousIndex] as Card)
    let targetColumnComponent = (event.container.data as any).ownerColumnComponent as ColumnComponent
    event.previousContainer.data.splice(event.previousIndex, 1)
    targetColumnComponent.cards.push(card)
    this.cardService.sortCards(targetColumnComponent.cards)
    this.cardService.move(card, targetColumnComponent.data)
  }

  trackCards(index: number, card: Card) {
    return card?.id
  }
}
