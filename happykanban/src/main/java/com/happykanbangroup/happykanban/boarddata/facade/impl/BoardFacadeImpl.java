package com.happykanbangroup.happykanban.boarddata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.facade.api.BoardFacade;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.general.facade.api.AbstractFacade;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;


@Controller
public class BoardFacadeImpl extends AbstractFacade implements BoardFacade {

    private final BoardManagementUseCase boardManagementUseCase;
    private final BoardAccessUseCase boardAccessUseCase;

    @Autowired
    public BoardFacadeImpl(BoardManagementUseCase boardManagementUseCase, SimpMessagingTemplate simpMessagingTemplate, BoardAccessUseCase boardAccessUseCase) {
        super(simpMessagingTemplate);
        this.boardManagementUseCase = boardManagementUseCase;
        this.boardAccessUseCase = boardAccessUseCase;
    }

    @Override
    @MessageMapping("/boards/create")
    public Board createBoard(String titel, @Header("simpUser") UsernamePasswordAuthenticationToken token) {
        Long userID = (Long)token.getPrincipal();
        Board board = boardManagementUseCase.createBoard(titel, userID);
        notifyUpdateBoardsForUser(userID);
        return board;
    }

    @Override
    @MessageMapping("/boards/getAll")
    public void getBoardsForUser(@Header("simpUser") UsernamePasswordAuthenticationToken token) {
        Long userID = (Long)token.getPrincipal();
        notifyUpdateBoardsForUser(userID);
    }

    @Override
    @MessageMapping("/boards/delete")
    public void deleteBoard(Long id,
       @Header("simpUser") UsernamePasswordAuthenticationToken token) throws BoardNotFoundException {
        Long userID = (Long)token.getPrincipal();
        boardAccessUseCase.validateAccess(userID, id, ADMIN);
        List<Account> accesses = boardAccessUseCase.getAccountsWhoHaveAccessToBoard(id);
        boardManagementUseCase.deleteBoard(id);
        accesses.forEach(account -> notifyUpdateBoardsForUser(account.getId()));
    }

    @Override
    @MessageMapping("/boards/update")
    public void updateBoard(@Payload Board board, Principal principal) throws BoardNotFoundException {
        Long userID = (Long)((UsernamePasswordAuthenticationToken)principal).getPrincipal();
        boardAccessUseCase.validateAccess(userID, board.getId(), ADMIN);
        boardManagementUseCase.updateBoard(board);
        boardAccessUseCase.getAccountsWhoHaveAccessToBoard(board.getId())
                .forEach(account -> notifyUpdateBoardsForUser(account.getId()));
    }

    @Override
    public void notifyUpdateBoardsForUser(Long userId) {
        List<Board> boards = boardManagementUseCase.getBoardsForUser(userId);
        simpMessagingTemplate.convertAndSend(String.format(BoardFacade.BOARD_SUBSCRIPTION_DESTINATION_TEMPLATE, userId), boards);
    }
}
