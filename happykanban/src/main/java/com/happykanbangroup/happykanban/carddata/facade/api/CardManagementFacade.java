package com.happykanbangroup.happykanban.carddata.facade.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.dto.CardDTO;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;


public interface CardManagementFacade {

    String COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE = "/topic/privateForBoard/%s/column/%s";

    /**
     * Finds all Cards in Column of the given id.
     *
     * @param columnId id of the column
     * @throws ColumnNotFoundException if Column doesn't exist
     */
    void findCardsForColumn(Long columnId, UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException;

    /**
     * Creates a Card with the given card information in the given Column.
     *
     * @param card card that is created
     * @throws ColumnNotFoundException if Column doesn't exist
     */
    void createCard(CardDTO card, UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException;

    /**
     * Deletes the Card with the given id from the Column.
     *
     * @param id id of the Card
     * @throws CardNotFoundException        if Card doesn't exist
     * @throws CardLockNotAcquiredException if Card is currently locked by another user
     */
    void deleteCard(Long id, String sessionID, UsernamePasswordAuthenticationToken token) throws CardNotFoundException, CardLockNotAcquiredException;

    /**
     * Deletes all Cards from a Board.
     *
     * @param boardId the Board's id.
     */
    void deleteAllCardsForBoard(Long boardId);

    /**
     * Updates the given Card in the Column and sets its updated-date to current date.
     *
     * @param card the new data of the card
     * @throws CardNotFoundException        if Card doesn't exist
     * @throws CardLockNotAcquiredException if another user is currently locking the Card
     */
    void updateCard(CardDTO card, String sessionID, UsernamePasswordAuthenticationToken token) throws CardNotFoundException, CardLockNotAcquiredException;

    /**
     * Moves a Card to another Column
     *
     * @param card card to be moved
     * @throws ColumnNotFoundException if Column doesn't exist
     * @throws CardNotFoundException   if Card doesn't exist
     */
    void moveCardToColumn(CardDTO card, UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException, CardNotFoundException;

    /**
     * Fetches Cards for a Column and sends them to the column subscription destination.
     *
     * @param boardId  the column's boardId
     * @param columnId the column's id.
     */
    void notifyUpdateCardsInColumn(Long boardId, Long columnId);

    /**
     * For all cards assigned to the given account, the assignee is set to null.
     * E.g. for when a user is deleted or removed from a board.
     *
     * @param accountID the user's id
     * @param boardId   the board's id
     * @throws ColumnNotFoundException if column of a card does not exist.
     */
    void removeAssigneeFromCardsAndNotify(Long accountID, Long boardId) throws ColumnNotFoundException;
}

