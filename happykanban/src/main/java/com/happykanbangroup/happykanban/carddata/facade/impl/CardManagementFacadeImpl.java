package com.happykanbangroup.happykanban.carddata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.logic.api.ColumnManagementUseCase;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dto.CardDTO;
import com.happykanbangroup.happykanban.carddata.facade.api.CardManagementFacade;
import com.happykanbangroup.happykanban.carddata.logic.api.CardManagementUseCase;
import com.happykanbangroup.happykanban.general.facade.api.AbstractFacade;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.util.List;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.WRITER;


@Controller
public class CardManagementFacadeImpl extends AbstractFacade implements CardManagementFacade {

    private final CardManagementUseCase cardManagementUseCase;

    private final BoardAccessUseCase boardAccessUseCase;

    private final ColumnManagementUseCase columnManagementUseCase;

    @Autowired
    public CardManagementFacadeImpl(SimpMessagingTemplate messaging, CardManagementUseCase cardManagementUseCase, BoardAccessUseCase boardAccessUseCase, ColumnManagementUseCase columnManagementUseCase) {
        super(messaging);
        this.cardManagementUseCase = cardManagementUseCase;
        this.boardAccessUseCase = boardAccessUseCase;
        this.columnManagementUseCase = columnManagementUseCase;
    }

    @Override
    @MessageMapping("/cards/getAll")
    public void findCardsForColumn(Long columnId, @Header("simpUser") UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException {
        Long userId = (Long) token.getPrincipal();
        Long boardId = columnManagementUseCase.getBoardIdForColumnId(columnId);
        boardAccessUseCase.validateAccess(userId, boardId);

        notifyUpdateCardsInColumn(boardId, columnId);
    }

    @Override
    @MessageMapping("/cards/create")
    public void createCard(CardDTO card, @Header("simpUser") UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException {
        Long userId = (Long) token.getPrincipal();
        Long columnId = card.getColumnId();
        Long boardId = columnManagementUseCase.getBoardIdForColumnId(columnId);
        boardAccessUseCase.validateAccess(userId, boardId, WRITER);

        cardManagementUseCase.createCard(card);

        notifyUpdateCardsInColumn(boardId, columnId);
    }

    @Override
    @MessageMapping("/cards/delete")
    public void deleteCard(Long cardId, @Header("simpSessionId") String sessionID, @Header("simpUser") UsernamePasswordAuthenticationToken token)
            throws CardNotFoundException, CardLockNotAcquiredException {

        Long userId = (Long) token.getPrincipal();
        Long boardId = cardManagementUseCase.findBoardIdForCardId(cardId);
        boardAccessUseCase.validateAccess(userId, boardId, WRITER);
        Long columnId = cardManagementUseCase.findColumnIdForCardId(cardId);

        cardManagementUseCase.deleteCard(cardId, sessionID);

        notifyUpdateCardsInColumn(boardId, columnId);
    }

    @Override
    public void deleteAllCardsForBoard(Long boardId){
        cardManagementUseCase.deleteAllCardsForBoard(boardId);
    }

    @Override
    @MessageMapping("/cards/update")
    public void updateCard(CardDTO card, @Header("simpSessionId") String sessionID, @Header("simpUser") UsernamePasswordAuthenticationToken token)
            throws CardNotFoundException, CardLockNotAcquiredException {

        Long userId = (Long) token.getPrincipal();
        Long boardId = cardManagementUseCase.findBoardIdForCardId(card.getCardId());
        boardAccessUseCase.validateAccess(userId, boardId, WRITER);

        Card updatedCard = cardManagementUseCase.updateCard(card, sessionID);
        notifyUpdateCardsInColumn(boardId, updatedCard.getColumn().getId());
    }

    @Override
    @MessageMapping("/cards/move")
    public void moveCardToColumn(CardDTO card, @Header("simpUser") UsernamePasswordAuthenticationToken token)
            throws ColumnNotFoundException, CardNotFoundException {

        Long newColumnId = card.getColumnId();
        Long cardId = card.getCardId();
        Long oldColumnId = cardManagementUseCase.findColumnIdForCardId(cardId);
        Long userId = (Long) token.getPrincipal();
        Long boardId = cardManagementUseCase.findBoardIdForCardId(cardId);
        boardAccessUseCase.validateAccess(userId, boardId, WRITER);

        cardManagementUseCase.moveCardToColumn(cardId, newColumnId);

        notifyUpdateCardsInColumn(boardId, oldColumnId);
        notifyUpdateCardsInColumn(boardId, newColumnId);
    }

    @Override
    public void notifyUpdateCardsInColumn(Long boardId, Long columnId)  {
        try {
            List<Card> cards = cardManagementUseCase.findCardsForColumn(columnId);
            simpMessagingTemplate.convertAndSend(String.format(COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId, columnId), cards);
        } catch (ColumnNotFoundException c){
            // don't send for invalid column
        }
    }

    @Override
    public void removeAssigneeFromCardsAndNotify(Long accountID, Long boardId) {
        List<Long> changedColumns = cardManagementUseCase.removeAssigneeFromCards(accountID);
        for (Long id : changedColumns){
            notifyUpdateCardsInColumn(boardId, id);
        }
    }
}
