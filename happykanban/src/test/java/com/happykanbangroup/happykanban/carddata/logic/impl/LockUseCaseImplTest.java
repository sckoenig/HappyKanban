package com.happykanbangroup.happykanban.carddata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotFoundException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.CardLock;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardLockRepository;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.carddata.logic.api.LockUseCase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

public class LockUseCaseImplTest extends BaseTest {

    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private ColumnRepository columnRepository;
    @Autowired
    private BoardRepository boardRepository;
    @Autowired
    private LockUseCase lockUseCase;
    @Autowired
    private CardLockRepository cardLockRepository;

    private Board board1;
    private Column column1Board1;
    private Column column2Board1;
    private Card card1;
    private Card card2;
    private Card card3;

    String user1SessionID;
    String user2SessionID;

    private LocalDateTime fixedCreatedDate;

    @BeforeAll
    public void setUpAll() {

        user1SessionID = "1abc";
        user2SessionID = "2def";

        board1 = new Board("board1");
        boardRepository.save(board1);

        column2Board1 = new Column("column2Board1", 2, board1);
        columnRepository.save(column2Board1);

        fixedCreatedDate = LocalDateTime.of(2015, 10, 10, 10, 12);
    }

    @BeforeEach
    public void setUp() {
        column1Board1 = new Column("column1Board1", 1, board1);
        columnRepository.save(column1Board1);

        card1 = new Card("card1", "card description 1", fixedCreatedDate, fixedCreatedDate,
                0, 0, null, column1Board1, new HashSet<>());
        cardRepository.save(card1);
        card2 = new Card("card2", "card description 2", fixedCreatedDate, fixedCreatedDate,
                0, 0, null, column1Board1, new HashSet<>());
        cardRepository.save(card2);
        card3 = new Card("card3", "card description 3", fixedCreatedDate, fixedCreatedDate,
                0, 0, null, column2Board1, new HashSet<>());
        cardRepository.save(card3);
    }


    @Test
    public void acquireLock_Success() throws CardNotFoundException {
        Long cardID = card1.getId();

        boolean shouldBeTrue = lockUseCase.acquireLock(user1SessionID, cardID);
        assertThat(shouldBeTrue).isTrue();

    }

    @Test
    public void acquireLock_Fail() throws CardNotFoundException {
        Long cardID = card1.getId();

        boolean shouldBeTrue = lockUseCase.acquireLock(user1SessionID, cardID);
        boolean shouldBeFalse = lockUseCase.acquireLock(user2SessionID, cardID);

        Optional<CardLock> lock = cardLockRepository.findCardLockByCardId(card1);
        List<CardLock> locks = cardLockRepository.findAll();

        assertThat(shouldBeTrue).isTrue();
        assertThat(shouldBeFalse).isFalse();
        assertThat(lock.orElse(null)).isNotNull();
        assertThat(locks).hasSize(1);


    }

    @Test
    public void releaseLock_success() throws CardNotFoundException, CardLockNotAcquiredException, CardLockNotFoundException {
        Long cardID = card1.getId();

        lockUseCase.acquireLock(user1SessionID, cardID);
        Optional<CardLock> lock = cardLockRepository.findCardLockByCardId(card1);
        assertThat(lock.orElse(null)).isNotNull();

        lockUseCase.releaseLock(user1SessionID, cardID);
        lock = cardLockRepository.findCardLockByCardId(card1);
        List<CardLock> locks = cardLockRepository.findAll();

        assertThat(lock.orElse(null)).isNull();
        assertThat(locks).hasSize(0);
    }


    @Test
    public void releaseLock_fail() throws CardNotFoundException {
        Long cardID = card1.getId();
        lockUseCase.acquireLock(user1SessionID, cardID);

        assertThatExceptionOfType(CardLockNotAcquiredException.class).isThrownBy(()->  lockUseCase.releaseLock(user2SessionID, cardID));

        Optional<CardLock> lock = cardLockRepository.findCardLockByCardId(card1);
        List<CardLock> locks = cardLockRepository.findAll();
        assertThat(lock.orElse(null)).isNotNull();
        assertThat(locks).hasSize(1);
    }

    @Test
    public void getLockOnColumn_success() throws ColumnNotFoundException, CardNotFoundException {
        Long columnID = column1Board1.getId();

        lockUseCase.acquireLockForAllCardsInColumn(user1SessionID, columnID);

        List<CardLock> locks = cardLockRepository.findAll();
        List<Long> cardIds = locks.stream().map(e -> e.getCardId().getId()).toList();

        assertThat(locks).hasSize(2);
        assertThat(cardIds).containsExactly(card1.getId(), card2.getId());
    }

    @Test
    public void getLockOnColumn_fail() throws CardNotFoundException {
        Long cardID = card2.getId();
        lockUseCase.acquireLock(user1SessionID, cardID);

        Long columnID = column1Board1.getId();

        //failed Transactions throw new RuntimeException
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(()-> lockUseCase.acquireLockForAllCardsInColumn(user1SessionID, columnID));

        List<CardLock> locks = cardLockRepository.findAll();
        assertThat(locks).hasSize(1);
    }


    @Test
    void deleteLocksForSessionId_success() {

        cardLockRepository.save(new CardLock(card1, "sessionIDUser"));
        cardLockRepository.save(new CardLock(card2, "sessionIDUser"));
        cardLockRepository.save(new CardLock(card3, "sessionIDFromOtherUser"));

        List<CardLock> allLocks = cardLockRepository.findAll();
        assertThat(allLocks).hasSize(3);

        lockUseCase.deleteLocksForSessionId("sessionIDUser");
        allLocks = cardLockRepository.findAll();
        assertThat(allLocks).hasSize(1);

    }




    @AfterEach
    public void tearDown(){
        cardLockRepository.deleteAll();
        cardRepository.deleteAll();
    }

    @AfterAll
    public void tearDownAll(){
        cardRepository.deleteAll();
        columnRepository.deleteAll();
        boardRepository.deleteAll();
    }

}
