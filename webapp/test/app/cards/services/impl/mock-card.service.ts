import { Card } from "src/app/cards/enitity/card";
import { CardDto } from "src/app/cards/enitity/card-dto";
import {CardService} from "src/app/cards/services/api/card.service";
import {Column} from "../../../../../src/app/column/entity/column";
import {BehaviorSubject, Observable, Subject} from "rxjs";
import {Board} from "../../../../../src/app/boards/entity/board";
import * as _ from "lodash";
import { Filter } from "src/app/account/entity/BoardState";

export class MockCardService extends CardService {
  constructor(cards:MockCardServiceData) {
    super();
    this.cards = cards;
  }
  private lastId = 0
  private readonly cards:MockCardServiceData = {}
  createCard(card: CardDto): void {
    if (!this.cards[card.columnId]) {
      this.cards[card.columnId] = [];
    }
    this.cards[card.columnId]
      .push(new Card(this.lastId++, card.title, card.description, Date.now().toString(),
        Date.now().toString(), card.assignee, card.columnId, card.priority, card.cost, []));
    this.subjects[card.columnId]?.next(_.cloneDeep(this.cards[card.columnId]));
  }
  lockedCards: {[cardId: number]: boolean} = {}

  deleteCard(card: Card): void {
    this.cards[card.column]
      .splice(this.cards[card.column].findIndex(c => c.id === card.id), 1);
    this.subjects[card.column]?.next(_.cloneDeep(this.cards[card.column]));
  }

  getObservableOfCards(column: Column, board: Board): Observable<Card[]> {
    this.subjects[column.id] = new BehaviorSubject<Card[]>(this.cards[column.id]);
    return this.subjects[column.id].asObservable();
  }

  lockCard(card: Card): Promise<boolean> {
    return new Promise((resolve=>{
      let locked = this.lockedCards[card.id]
      if (!locked) {
        this.lockedCards[card.id] = true;
      }
      resolve(locked);
    }))
  }

  move(card: Card, target: Column): void {
    this.cards[card.column]
      .splice(this.cards[card.column].findIndex(c => c.id === card.id), 1);
    this.cards[target.id]
      .push(card);
    card.column = target.id;
    this.subjects[card.column]?.next(_.cloneDeep(this.cards[card.column]));
    this.subjects[target.id]?.next(_.cloneDeep(this.cards[target.id]));
  }

  unlockCard(card: Card): void {
    this.lockedCards[card.id] = false;
  }

  updateCard(card: Card, column: number): void {
    this.cards[card.column][this.cards[card.column].findIndex(c => c.id === card.id)] = card;
    this.subjects[card.column]?.next(_.cloneDeep(this.cards[card.column]));
  }

  private subjects:Subject<Card[]>[] = [];

  override setFilterAndSorting(filter: Filter): void {
    console.warn("MockCardService.setFilter not implemented")
  }

  override sortCards(cards: Card[]): Card[] {
    console.warn("MockCardService.sortCards is not fully implemented")
    cards.sort((a, b) => {
      return b.id - a.id;
    })
    return cards
  }
}
export type MockCardServiceData = {[col: number]: Card[]};

export const MOCK_CARD_SERVICE_PROVIDER = (card: MockCardServiceData) => {
  return {
    provide: CardService, useValue: new MockCardService(card)
  }
}
