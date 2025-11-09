package com.happykanbangroup.happykanban.carddata.logic.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dto.CardDTO;

import java.util.List;

public interface CardManagementUseCase {

    /**
     * Creates a Card from a CardDTO and sets the created-Date and updated-Date to current date.
     *
     * @param card cardDTO from which a card is creates
     * @return the card
     * @throws ColumnNotFoundException if the Column the Card should be created in does not exist
     */
    Card createCard(CardDTO card) throws ColumnNotFoundException;

    /**
     * Updates the given Card.
     *
     * @param card       CardDTO to be updated
     * @param cardLockId ID of the Lock holder for this card
     * @return the updated Card
     * @throws CardNotFoundException        if no Card with the given ID exists
     * @throws CardLockNotAcquiredException if the Card is already locked
     */
    Card updateCard(CardDTO card, String cardLockId) throws CardNotFoundException, CardLockNotAcquiredException;

    /**
     * Deletes the Card with the given id.
     *
     * @param id         id of the Card
     * @param cardLockId the id of the cardLock holder
     */
    void deleteCard(Long id, String cardLockId) throws CardNotFoundException, CardLockNotAcquiredException;

    /**
     * Deletes all Cards that belong to a board.
     *
     * @param boardId the board's ID.
     */
    void deleteAllCardsForBoard(Long boardId);

    /**
     * Moves a card from its column to another column and sets the card's updated-Date to current Date.
     *
     * @param cardId   ID of the card
     * @param columnId ID of the new column
     * @throws CardNotFoundException   if card doesn't exist
     * @throws ColumnNotFoundException if column doesn't exist
     */
    void moveCardToColumn(Long cardId, Long columnId) throws CardNotFoundException, ColumnNotFoundException;

    /**
     * Returns all cards for a column.
     *
     * @param columnId ID of the column
     * @return List of all cards found for the column
     * @throws ColumnNotFoundException if column doesn't exist
     */
    List<Card> findCardsForColumn(Long columnId) throws ColumnNotFoundException;

    /**
     * Finds the ID of the board a card belongs to.
     *
     * @param cardId ID of the card
     * @return ID of the board
     * @throws CardNotFoundException if card doesn't exist
     */
    Long findBoardIdForCardId(Long cardId) throws CardNotFoundException;

    /**
     * Finds the ID of the column a card belongs to.
     *
     * @param cardId ID of the card
     * @return ID of the column
     * @throws CardNotFoundException if card doesn't exist
     */
    Long findColumnIdForCardId(Long cardId) throws CardNotFoundException;

    /**
     * For all cards assigned to the given account, the assignee is set to null.
     * E.g. for when a user is deleted or removed from a board.
     *
     * @param accountID the assignee's ID.
     */
    List<Long> removeAssigneeFromCards(Long accountID);

}
