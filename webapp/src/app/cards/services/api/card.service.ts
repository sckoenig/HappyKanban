import {Column} from "src/app/column/entity/column";
import {Card} from "../../enitity/card";
import {Observable} from "rxjs";
import {Board} from "../../../boards/entity/board";
import {CardDto} from "../../enitity/card-dto";
import {Filter, Sorting} from "../../../account/entity/BoardState";

export abstract class CardService {
  /**
   * Creates a new card in given column
   * @param card the information of the new card
   */
  abstract createCard(card: CardDto): void

  /**
   * Removes the given card
   * @param card the card to be removed
   */
  abstract deleteCard(card: Card): void

  /**
   * Updates the given card
   * @param card the card to be updated
   * @param column the id of the column the card is in.
   * The column shouldn't be the change. For that
   * use {@link move}
   */
  abstract updateCard(card: Card, column: number): void

  /**
   * Moves a card to a different column.
   * To avoid visual artefacts, this change should also
   * be made in the view logic manually
   * @param card the card to be moved
   * @param target the column to move the card to
   */
  abstract move(card: Card, target: Column): void

  /**
   * Subscribes to a destination of Cards located in given column
   * @param column the column to get the cards for
   * @param board the board the column is in
   * @returns a observable for all the cars in one column filtered by the current filter.
   * @see setFilterAndSorting
   */
  abstract getObservableOfCards(column: Column, board:Board): Observable<Card[]>

  abstract lockCard(card: Card): Promise<boolean>

  abstract unlockCard(card: Card): void

  /**
   * Sets the filter and sorting to be used in the observable returned in getObservableOfCards.
   * Triggers an update of the value of the observable.
   * This method does not send the filter or sorting to the backend but only changes the currently used ones.
   * @param filterAndSorting the filter and sorting to be applied
   */
  abstract setFilterAndSorting(filterAndSorting: Filter & Sorting): void;

  /**
   * Sorts given cards by the currently set {@link Sorting}.
   * This methode sorts the cards in place.
   * @param cards the cards to be sorted
   * @returns the sorted cards / the same array as given
   */
  abstract sortCards(cards: Card[]): Card[];
}

export const TIME_FORMAT_FROM_SERVER = "YYYY-MM-DD mm:ss";
