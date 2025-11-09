import {Injectable} from '@angular/core';
import {CardService, TIME_FORMAT_FROM_SERVER} from "../api/card.service";
import {Observable, Observer, combineLatest, BehaviorSubject} from "rxjs";
import {Card} from "../../enitity/card";
import {Column} from 'src/app/column/entity/column';
import {WebSocketService} from 'src/app/general/services/api/web-socket-service';
import {CardDto} from "../../enitity/card-dto";
import {Board} from "../../../boards/entity/board";
import {map, share} from "rxjs/operators";
import * as _ from "lodash";
import {Filter, Sorting} from "../../../account/entity/BoardState";
import * as moment from "moment";

@Injectable({
  providedIn: 'root'
})
export class CardServiceImpl extends CardService {
  constructor(
    private webSocketService: WebSocketService
  ) {
    super();
  }

  override createCard(card: CardDto): void {
    this.webSocketService.send("cards/create",
      card
    )
  }

  override deleteCard(card: Card): void {
    this.webSocketService.send("cards/delete", card.id)
  }

  override move(card: Card, target: Column): void {
    this.webSocketService.send("cards/move", CardServiceImpl.createCardDT(card, target.id))
  }

  override updateCard(card: Card, column: number): void {
    this.webSocketService.send("cards/update", CardServiceImpl.createCardDT(card, column))
  }

  override getObservableOfCards(column: Column, board: Board): Observable<Card[]> {
    const coldObservable = new Observable((cards: Observer<Card[]>) => {

      let stompSubscription = this.webSocketService
        .subscribeTopicDest("privateForBoard/" + board.id + "/column/" + column.id,
          (cardsMessage) => {
            cards.next(JSON.parse(cardsMessage.body).map((card: any) => Card.fromObject(card)))
          })
      this.webSocketService.send("cards/getAll", column.id)

      return () => {
        stompSubscription?.unsubscribe()
      }
    })
    //create hot observable
    const hot = coldObservable.pipe(share())
    //return combined
    return combineLatest([hot, this.filterAndSorting$]).pipe(map(([cards, filter]) => {
      return this.sortCards(cards.filter(card =>
        card.title.includes(filter.titleFilter) &&
        (filter.assigneeFilter.length == 0 || filter.assigneeFilter.includes(card.assignee)) &&
        (filter.visibleLabelsFilter.length == 0 ||
          // @ts-ignore
          _.some(filter.visibleLabelsFilter, id => card.assignedLabels.includes(id)))
      ))
    }))
  }

  override lockCard(lockedCard: Card): Promise<boolean> {
    return new Promise<boolean>(resolve => {
      let cardLockStompSubscription = this.webSocketService.subscribeUserDest("/queue/lockstatus", message => {
        const lock = JSON.parse(message.body) as LockDTO
        if (lock.cardID == lockedCard.id) {
          this.webSocketService.unsubscribe(cardLockStompSubscription!.id)
          resolve(lock.successful)
        }
      })
      this.webSocketService.send("/lock", lockedCard.id)
    })
  }

  override unlockCard(lockedCard: Card): void {
    this.webSocketService.send("/unlock", lockedCard.id)
  }

  private boardStateSubject = new BehaviorSubject(DEFAULT_BOARD_STATE)
  private filterAndSorting$ = this.boardStateSubject.asObservable()

  override setFilterAndSorting(filter: Filter & Sorting): void {
    this.boardStateSubject.next(filter)
  }

  private static createCardDT(card: Card, columnId: number): CardDto {
    return {
      columnId: columnId,
      title: card.title,
      cardId: card.id,
      description: card.description,
      assignee: card.assignee,
      cost: card.cost,
      priority: card.priority,
      labels: card.assignedLabels
    } as CardDto
  }

  override sortCards(cards: Card[]): Card[] {
    let sorting = this.boardStateSubject.getValue()
    cards.sort((a, b) => {
      let diff;
      switch (sorting.sortingType) {
        case "CREATED":
          diff = moment(a.created, TIME_FORMAT_FROM_SERVER).diff(moment(b.created, TIME_FORMAT_FROM_SERVER))
          if (diff == 0) { //newer cards have higher ids
            diff = b.id - a.id
          }
          break
        case "UPDATED":
          diff = moment(a.updated, TIME_FORMAT_FROM_SERVER).diff(moment(b.updated, TIME_FORMAT_FROM_SERVER))
          break
        case "PRIORITY":
          diff = a.priority - b.priority
          break
        case "COST":
          diff = a.cost - b.cost
          break
        case "TITLE":
          diff = a.title.localeCompare(b.title)
          break
      }
      if (diff == 0) { //force a strict order to be completely independent of the order returned by the server
        // this is needed to avoid visual artefacts on moves
        return b.id - a.id //show newer cards first (newer cards have higher ids)
      }
      return diff * (sorting.sortingDirection == "ASCENDING" ? 1 : -1)
    })
    return cards
  }
}

type LockDTO = {
  cardID: number
  successful: boolean
}

const DEFAULT_BOARD_STATE: Filter & Sorting = {
  titleFilter: "",
  visibleLabelsFilter: [],
  assigneeFilter: [],
  sortingType: "UPDATED",
  sortingDirection: "DESCENDING"
}
