package com.happykanbangroup.happykanban.carddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.CardLock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface CardLockRepository extends JpaRepository<CardLock, Long> {

    Optional<CardLock> findCardLockByCardId(Card cardId);

    @Transactional
    void deleteAllBySessionId(String sessionId);
}
