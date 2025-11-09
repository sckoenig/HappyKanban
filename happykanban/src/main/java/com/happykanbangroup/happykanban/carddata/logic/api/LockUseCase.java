package com.happykanbangroup.happykanban.carddata.logic.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotFoundException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.CardLock;

/**
 * Use Case for locking a card to update it. If a user holds a card's lock,
 * no other user can update or delete that card.
 * If the user disconnects for whatever reason, his locks will be deleted.
 */
public interface LockUseCase {

    /**
     * Attempts to acquire a {@link CardLock} for a specific card.
     *
     * @param sessionID the user's sessionID
     * @param cardID    ID of the card that is to be locked
     * @return true, if a lock could be acquired, false otherwise
     * @throws CardNotFoundException if the card doesn't exist
     */
    boolean acquireLock(String sessionID, Long cardID) throws CardNotFoundException;

    /**
     * Attempts to release a {@link CardLock} for a specific card.
     *
     * @param sessionID the user's sessionID, user must hold the card's lock
     * @param cardID    ID of the card that is to be unlocked
     * @throws CardLockNotFoundException    if there is no Lock for this card.
     * @throws CardLockNotAcquiredException if the user does not own the lock for this card.
     * @throws CardNotFoundException        if the card doesn't exist
     */
    void releaseLock(String sessionID, Long cardID) throws CardLockNotFoundException, CardNotFoundException, CardLockNotAcquiredException;


    /**
     * Checks whether the given ID has a lock for the Card with the given ID.
     *
     * @param sessionID ID of the lock holder
     * @param cardID ID of the Card the lock is for
     * @throws CardNotFoundException when no Card with the given ID exists
     * @throws CardLockNotAcquiredException when the Card is already locked
     */
    void validateLockOwnership(String sessionID, Long cardID) throws CardNotFoundException, CardLockNotAcquiredException;

    /**
     * Checks whether a user is the owner of a {@link CardLock}.
     *
     * @param sessionId the user's session ID
     * @param cardID    the card's ID
     * @return true, if the User owns the lock, false otherwise
     * @throws CardLockNotFoundException if there is no Lock for this card.
     * @throws CardNotFoundException     if the card doesn't exist
     */
    boolean doesUserOwnLockForCard(String sessionId, Long cardID) throws CardLockNotFoundException, CardNotFoundException;

    /**
     * Attempts to acquire a lock for every {@link Card} in a column.
     *
     * @param sessionId the user's Session ID
     * @param columnID  the column's ID
     * @throws ColumnNotFoundException if the column does not exist
     * @throws CardNotFoundException   if a card does not exist
     */
    void acquireLockForAllCardsInColumn(String sessionId, Long columnID) throws ColumnNotFoundException, CardNotFoundException;

    /**
     * Deletes all locks that are held by a user.
     *
     * @param sessionID the user's Session ID
     */
    void deleteLocksForSessionId(String sessionID);
}
