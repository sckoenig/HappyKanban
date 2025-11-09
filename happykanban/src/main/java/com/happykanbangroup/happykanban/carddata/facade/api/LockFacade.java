package com.happykanbangroup.happykanban.carddata.facade.api;

import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotFoundException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.CardLock;
import com.happykanbangroup.happykanban.carddata.dto.LockDTO;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

public interface LockFacade {

    /**
     * Attempts to lock a {@link Card} for the user.
     *
     * @param sessionID user's sessionID
     * @param cardID    ID of the card that is to be locked
     * @return a {@link LockDTO} with information on success of locking
     */
    LockDTO lockCardForUser(UsernamePasswordAuthenticationToken token, String sessionID, Long cardID) throws CardNotFoundException;

    /**
     * Attempts to release the lock of a {@link Card}.
     *
     * @param sessionID sessionID of the user that attempt to release the lock
     * @param cardID    ID of the card that is to be unlocked
     */
    void unlockCard(UsernamePasswordAuthenticationToken token, String sessionID, Long cardID) throws
            CardNotFoundException, CardLockNotFoundException, CardLockNotAcquiredException;

    /**
     * Deletes all {@link CardLock} entities of a user in case of disconnect.
     *
     * @param event Disconnect Event.
     */
    void onDisconnectEvent(SessionDisconnectEvent event);


}
