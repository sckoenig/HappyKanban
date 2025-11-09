package com.happykanbangroup.happykanban.userdata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.LabelNotFoundException;
import com.happykanbangroup.happykanban.general.facade.api.AbstractFacade;
import com.happykanbangroup.happykanban.userdata.common.api.exception.BoardAccessNotfoundException;
import com.happykanbangroup.happykanban.userdata.dto.BoardStateDTO;
import com.happykanbangroup.happykanban.userdata.facade.api.BoardStateFacade;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardStateUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import javax.security.auth.login.AccountNotFoundException;

@Controller
public class BoardStateFacadeImpl extends AbstractFacade implements BoardStateFacade {

    private final BoardStateUseCase boardStateUseCase;

    @Autowired
    public BoardStateFacadeImpl(SimpMessagingTemplate messaging, BoardStateUseCase boardStateUseCase) {
        super(messaging);
        this.boardStateUseCase = boardStateUseCase;
    }

    @Override
    @MessageMapping("/boardState/get")
    @SendToUser("/queue/boardState/current")
    public BoardStateDTO sendBoardState(@Payload long boardId, @Header("simpUser") UsernamePasswordAuthenticationToken token) {
        long userId = (Long) token.getPrincipal();
        return boardStateUseCase.findBoardState(boardId, userId);
    }

    @Override
    @MessageMapping("/boardState/{boardId}/update")
    @SendToUser("/queue/boardState/updated")
    public boolean updateBoardState(@DestinationVariable("boardId") long boardId,
                                    @Payload BoardStateDTO boardStateDTO,
                                    @Header("simpUser") UsernamePasswordAuthenticationToken token)
            throws ColumnNotFoundException, LabelNotFoundException, AccountNotFoundException {
        long userId = (Long) token.getPrincipal();
        boardStateUseCase.updateBoardState(boardStateDTO, boardId, userId);
        return true;
    }

}
