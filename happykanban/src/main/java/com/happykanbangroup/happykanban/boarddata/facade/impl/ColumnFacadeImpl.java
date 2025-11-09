package com.happykanbangroup.happykanban.boarddata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnLockCouldNotBeAcquiredException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.IllegalPositionException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dto.ColumnDTO;
import com.happykanbangroup.happykanban.boarddata.facade.api.ColumnFacade;
import com.happykanbangroup.happykanban.boarddata.logic.api.ColumnManagementUseCase;
import com.happykanbangroup.happykanban.general.facade.api.AbstractFacade;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.util.List;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;

@Controller
public class ColumnFacadeImpl extends AbstractFacade implements ColumnFacade {


    private final ColumnManagementUseCase columnManagementUseCase;
    private final BoardAccessUseCase boardAccessUseCase;

    @Autowired
    public ColumnFacadeImpl(SimpMessagingTemplate simpMessagingTemplate, ColumnManagementUseCase columnManagementUseCase, BoardAccessUseCase boardAccessUseCase) {
        super(simpMessagingTemplate);
        this.columnManagementUseCase = columnManagementUseCase;
        this.boardAccessUseCase = boardAccessUseCase;
    }

    @Override
    @MessageMapping("/columns/create")
    public void createColumn(ColumnDTO column, @Header("simpUser") UsernamePasswordAuthenticationToken token) throws BoardNotFoundException {
        Long boardId = column.getBoardId();
        Long userId = (Long) token.getPrincipal();
        boardAccessUseCase.validateAccess(userId, boardId, ADMIN);
        columnManagementUseCase.createColumn(column.getTitle(), boardId);

        notifyColumnsUpdate(boardId);
    }

    @Override
    @MessageMapping("/columns/update")
    public void updateColumn(ColumnDTO column, @Header("simpUser") UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException, BoardNotFoundException {
        Long boardId = column.getBoardId();
        Long userId = (Long) token.getPrincipal();
        boardAccessUseCase.validateAccess(userId, boardId, ADMIN);

        columnManagementUseCase.updateColumn(column.getColumnId(), column.getTitle());

        notifyColumnsUpdate(boardId);
    }

    @Override
    @MessageMapping("/columns/delete")
    public void deleteColumn(ColumnDTO column, @Header("simpSessionId") String sessionID, @Header("simpUser") UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException, BoardNotFoundException, ColumnLockCouldNotBeAcquiredException {
        Long boardId = column.getBoardId();
        Long userId = (Long) token.getPrincipal();
        boardAccessUseCase.validateAccess(userId, boardId, ADMIN);

        columnManagementUseCase.deleteColumn(column.getColumnId(), sessionID);
        notifyColumnsUpdate(boardId);
    }

    @Override
    @MessageMapping("/columns/getAll")
    public void getAllColumnsForBoard(Long boardId, @Header("simpUser") UsernamePasswordAuthenticationToken token) throws BoardNotFoundException {
        Long userId = (Long) token.getPrincipal();
        boardAccessUseCase.validateAccess(userId, boardId);
        notifyColumnsUpdate(boardId);
    }

    @Override
    @MessageMapping("/columns/move/{newPosition}")
    public void moveColumn(ColumnDTO column, @DestinationVariable("newPosition") int newPosition,
                           UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException, IllegalPositionException {
        Long userId = (Long) token.getPrincipal();
        Long boardId = column.getBoardId();
        boardAccessUseCase.validateAccess(userId, boardId, ADMIN);
        List<Column> columns = columnManagementUseCase
                .changePositionOfColumn(column.getColumnId(), column.getBoardId(), newPosition);
        notifyColumnsUpdate(column.getBoardId(), columns);
    }

    private void notifyColumnsUpdate(Long boardId) throws BoardNotFoundException {
        List<Column> columnsFromBoard = columnManagementUseCase.findColumnsForBoard(boardId);
        notifyColumnsUpdate(boardId, columnsFromBoard);
    }

    private void notifyColumnsUpdate(Long boardId, List<Column> columnsFromBoard) {
        simpMessagingTemplate.convertAndSend(String.format("/topic/privateForBoard/%s/columns/all", boardId), columnsFromBoard);
    }

}
