package com.happykanbangroup.happykanban.carddata.facade.impl;

import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotFoundException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.facade.api.LockFacade;
import com.happykanbangroup.happykanban.carddata.dto.LockDTO;
import com.happykanbangroup.happykanban.carddata.logic.api.LockUseCase;
import com.happykanbangroup.happykanban.carddata.logic.api.CardManagementUseCase;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.general.facade.api.AbstractFacade;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.WRITER;

@Controller
public class LockFacadeImpl extends AbstractFacade implements LockFacade {


    private final LockUseCase cardLockUseCase;
    private final CardManagementUseCase cardManagementUseCase;
    private final BoardAccessUseCase boardAccessUseCase;

    @Autowired
    public LockFacadeImpl(SimpMessagingTemplate messaging, LockUseCase cardLockUseCase, CardManagementUseCase cardManagementUseCase, BoardAccessUseCase boardAccessUseCase) {
        super(messaging);
        this.cardLockUseCase = cardLockUseCase;
        this.cardManagementUseCase = cardManagementUseCase;
        this.boardAccessUseCase = boardAccessUseCase;
    }

    @Override
    @MessageMapping("/lock")
    @SendToUser("/queue/lockstatus")
    public LockDTO lockCardForUser(@Header("simpUser") UsernamePasswordAuthenticationToken token,
                                   @Header("simpSessionId") String sessionID, Long cardID) throws CardNotFoundException {
        validateCardAccess(token, cardID, WRITER);

        boolean success = cardLockUseCase.acquireLock(sessionID, cardID);
        return new LockDTO(cardID, success);
    }

    @Override
    @MessageMapping("/unlock")
    public void unlockCard(@Header("simpUser") UsernamePasswordAuthenticationToken token,
                           @Header("simpSessionId") String sessionID, Long cardID) throws CardNotFoundException, CardLockNotFoundException, CardLockNotAcquiredException {
        validateCardAccess(token, cardID, WRITER);
        cardLockUseCase.releaseLock(sessionID, cardID);

    }

    public void validateCardAccess(UsernamePasswordAuthenticationToken token, Long cardID, Role role) throws CardNotFoundException {
        Long userId = (Long) token.getPrincipal();
        Long boardId = cardManagementUseCase.findBoardIdForCardId(cardID);
        boardAccessUseCase.validateAccess(userId, boardId, role);
    }

    @Override
    @EventListener
    public void onDisconnectEvent(SessionDisconnectEvent event) {
        cardLockUseCase.deleteLocksForSessionId(event.getSessionId());
    }


}
