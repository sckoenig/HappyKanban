package com.happykanbangroup.happykanban.carddata.logic.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotFoundException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardLockRepository;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.CardLock;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.carddata.logic.api.LockUseCase;
import com.happykanbangroup.happykanban.carddata.logic.api.CardManagementUseCase;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class LockUseCaseImpl implements LockUseCase {

    private final CardLockRepository lockRepository;
    private final CardRepository cardRepository;
    private final CardManagementUseCase cardManagementUseCase;

    @Autowired
    public LockUseCaseImpl(CardLockRepository lockRepository, CardRepository cardRepository, @Lazy CardManagementUseCase cardManagementUseCase) {
        this.lockRepository = lockRepository;
        this.cardRepository = cardRepository;
        this.cardManagementUseCase = cardManagementUseCase;
    }


    public void validateLockOwnership(String sessionID, Long cardID) throws CardNotFoundException, CardLockNotAcquiredException {
        if (!doesUserOwnLockForCard(sessionID, cardID)) throw new CardLockNotAcquiredException();
    }

    @Override
    public boolean acquireLock(String sessionId, Long cardId) throws CardNotFoundException {
        Card card = cardRepository.findById(cardId).orElseThrow(CardNotFoundException::new);

        try {
            lockRepository.save(new CardLock(card, sessionId));
            return true;
        } catch (RuntimeException e) { //Transactions throw RuntimeException
            return false;
        }
    }

    @Override
    public void releaseLock(String sessionId, Long cardId) throws CardLockNotFoundException, CardNotFoundException, CardLockNotAcquiredException {

        if (!doesUserOwnLockForCard(sessionId, cardId)) throw new CardLockNotAcquiredException();
        Card card = cardRepository.findById(cardId).orElseThrow(CardNotFoundException::new);
        CardLock lock = lockRepository.findCardLockByCardId(card).orElseThrow(CardLockNotFoundException::new);

        lockRepository.delete(lock);

    }

    @Override
    public boolean doesUserOwnLockForCard(String sessionId, Long cardID) throws CardNotFoundException {
        Card card = cardRepository.findById(cardID).orElseThrow(CardNotFoundException::new);
        Optional<CardLock> lock = lockRepository.findCardLockByCardId(card);
        return lock.isPresent() && lock.get().getSessionId().equals(sessionId);
    }

    @Override
    @Transactional
    public void deleteLocksForSessionId(String sessionID) {
        lockRepository.deleteAllBySessionId(sessionID);
    }

    @Override
    @Transactional
    public void acquireLockForAllCardsInColumn(String sessionId, Long columnID) throws ColumnNotFoundException, CardNotFoundException {

        List<Card> cards = cardManagementUseCase.findCardsForColumn(columnID);

        for (Card card : cards) {
            acquireLock(sessionId, card.getId());
        }

    }

}
