package com.happykanbangroup.happykanban.carddata.logic.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.boarddata.logic.api.ColumnManagementUseCase;
import com.happykanbangroup.happykanban.boarddata.logic.api.LabelManagementUseCase;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.carddata.dto.CardDTO;
import com.happykanbangroup.happykanban.carddata.logic.api.CardManagementUseCase;
import com.happykanbangroup.happykanban.carddata.logic.api.LockUseCase;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.WRITER;

@Service
public class CardManagementUseCaseImpl implements CardManagementUseCase {


    private final CardRepository cardRepository;
    private final ColumnManagementUseCase columnManagementUseCase;
    private final LabelManagementUseCase labelUseCase;
    private final LockUseCase lockUseCase;
    private final BoardAccessUseCase boardAccessUseCase;

    @Autowired
    public CardManagementUseCaseImpl(CardRepository cardRepository, ColumnManagementUseCase columnManagementUseCase, LabelManagementUseCase labelUseCase, LockUseCase lockUseCase, BoardAccessUseCase boardAccessUseCase) {
        this.cardRepository = cardRepository;
        this.columnManagementUseCase = columnManagementUseCase;
        this.labelUseCase = labelUseCase;
        this.lockUseCase = lockUseCase;
        this.boardAccessUseCase = boardAccessUseCase;
    }

    /**
     * Checks if the assignee has access to the board and returns the assignee, if true.
     */
    private Account getAssignee(Long boardID, Long assigneeID){
        if (assigneeID == null) return null;
        return boardAccessUseCase.validateAccess(assigneeID,boardID, WRITER).getUser();
    }

    public Card createCard(CardDTO card) throws ColumnNotFoundException {

        String title = card.getTitle();
        Assert.notNull(title, "Title can't be null");
        Assert.hasText(title, "Title must contain at least one character");

        Column column = columnManagementUseCase.getColumnById(card.getColumnId());
        long boardId = column.getBoard().getId();
        Account assignee = getAssignee(boardId, card.getAssignee());
        Set<Label> labels = labelUseCase.getLabelsByIds(card.getLabels());
        LocalDateTime date = LocalDateTime.now();

        return cardRepository.save(new Card(title, card.getDescription(), date, date, card.getPriority(), card.getCost(), assignee, column, labels));
    }

    @Override
    public Card updateCard(CardDTO cardDto, String cardLockId) throws CardNotFoundException, CardLockNotAcquiredException {

        long cardId = cardDto.getCardId();
        Card card = cardRepository.findById(cardId).orElseThrow(CardNotFoundException::new);
        lockUseCase.validateLockOwnership(cardLockId,cardId);
        Long boardId = findBoardIdForCardId(cardId);
        Account assignee = getAssignee(boardId, cardDto.getAssignee());
        Set<Label> labels = labelUseCase.getLabelsByIds(cardDto.getLabels());

        card.setDescription(cardDto.getDescription());
        card.setTitle(cardDto.getTitle());
        card.setAssignee(assignee);
        card.setPriority(cardDto.getPriority());
        card.setCost(cardDto.getCost());
        card.setAssignedLabels(labels);

        card.setUpdated(LocalDateTime.now());

        return cardRepository.save(card);
    }

    @Override
    public void deleteCard(Long cardId, String cardLockId) throws CardNotFoundException, CardLockNotAcquiredException {
        lockUseCase.validateLockOwnership(cardLockId,cardId);

        Card cardToDelete = cardRepository.findById(cardId).orElseThrow(CardNotFoundException::new);
        cardRepository.delete(cardToDelete);
    }

    @Override
    public void deleteAllCardsForBoard(Long boardId){
        cardRepository.deleteAllCardsByBoardId(boardId);
    }

    @Override
    public void moveCardToColumn(Long cardId, Long columnId) throws CardNotFoundException, ColumnNotFoundException {
        Card card = cardRepository.findById(cardId).orElseThrow(CardNotFoundException::new);
        Column column = columnManagementUseCase.getColumnById(columnId);

        card.setColumn(column);
        card.setUpdated(LocalDateTime.now());

        cardRepository.save(card);
    }

    @Override
    public List<Card> findCardsForColumn(Long columnId) throws ColumnNotFoundException {
        columnManagementUseCase.getColumnById(columnId); //check if column exists
        List<Card> cards =  cardRepository.findCardsByColumnId(columnId);
        cards.sort((a, b) -> -a.getUpdated().compareTo(b.getUpdated()));
        return cards;
    }

    public Long findBoardIdForCardId(Long cardId) throws CardNotFoundException {
        Card card = cardRepository.findById(cardId).orElseThrow(CardNotFoundException::new);
        return card.getColumn().getBoard().getId();
    }

    public Long findColumnIdForCardId(Long cardId) throws CardNotFoundException {
        Card card = cardRepository.findById(cardId).orElseThrow(CardNotFoundException::new);
        return card.getColumn().getId();
    }

    public List<Long> removeAssigneeFromCards(Long accountID) {
        List<Long> columnIds = new ArrayList<>();
        List<Card> cardsAssigned = cardRepository.findCardsByAssigneeId(accountID);

        for (Card card : cardsAssigned) {
            card.setAssignee(null);
            columnIds.add(card.getColumn().getId());
            cardRepository.save(card);
        }
        return columnIds;
    }
}
