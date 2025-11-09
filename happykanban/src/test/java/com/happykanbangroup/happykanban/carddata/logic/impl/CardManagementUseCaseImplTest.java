package com.happykanbangroup.happykanban.carddata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.carddata.dto.CardDTO;
import com.happykanbangroup.happykanban.carddata.logic.api.CardManagementUseCase;
import com.happykanbangroup.happykanban.carddata.logic.api.LockUseCase;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.userdata.common.api.exception.UserAlreadyExistException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import com.happykanbangroup.happykanban.userdata.logic.api.ManageAccountUseCase;
import org.assertj.core.data.TemporalUnitOffset;
import org.assertj.core.data.TemporalUnitWithinOffset;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.*;

class CardManagementUseCaseImplTest extends BaseTest {

    @Autowired
    private CardManagementUseCase cardManagementUseCase;
    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private ColumnRepository columnRepository;
    @Autowired
    private BoardRepository boardRepository;
    @Autowired
    private ManageAccountUseCase manageAccountUseCase;
    @Autowired
    private LockUseCase lockUseCase;
    @Autowired
    private BoardAccessUseCase boardAccessUseCase;


    private final static TemporalUnitOffset ALLOWED_TIME_DIFF =
            new TemporalUnitWithinOffset(1, ChronoUnit.SECONDS);

    private Board board1;
    private Column column1Board1;
    private Column column2Board1;
    private Card cardForUpdate;
    private LocalDateTime fixedCreatedDate;
    private Account user1;
    private String lockId;

    @BeforeAll
    public void setUpAll() throws UserAlreadyExistException {
        lockId = "abc";
        board1 = new Board("board1");
        boardRepository.save(board1);

        column2Board1 = new Column("column2Board1", 2, board1);
        columnRepository.save(column2Board1);
        user1 = manageAccountUseCase.registerNewUserAccount(
                new Account("test@example.com", "last name", "firstname", "password!!1", "filepath"));

        fixedCreatedDate = LocalDateTime.of(2015, 10, 10, 10, 12);
        boardAccessUseCase.grantAccess(board1, user1.getId(), Role.ADMIN);
    }

    @BeforeEach
    public void setUp(){
        column1Board1 = new Column("column1Board1", 1, board1);
        columnRepository.save(column1Board1);

        cardForUpdate = new Card("card1", "card description 1", fixedCreatedDate, fixedCreatedDate, 0,0,null, column1Board1, new HashSet<>());
        cardRepository.save(cardForUpdate);
    }

    @Test
    void createCard_Success() throws ColumnNotFoundException {

        String title = "card2";
        String description = "card description 2";

        Card card1 = cardManagementUseCase.createCard(new CardDTO(title, description, 0, 0, column1Board1.getId(), null, user1.getId(), null));
        Card loadedCard = cardRepository.findById(card1.getId()).orElseThrow(NoSuchElementException::new);

        assertThat(card1).isEqualTo(loadedCard);
        assertThat(card1.getCreated()).isCloseTo(LocalDateTime.now(),ALLOWED_TIME_DIFF);
        assertThat(cardRepository.findCardsByColumnId(column1Board1.getId())).contains(card1);
        assertThat(loadedCard.getAssignee()).isEqualTo(user1);
    }

    @Test
    void updateCard_Success() throws CardNotFoundException, CardLockNotAcquiredException {
        cardForUpdate.setTitle("card11");
        String newTitle = "card11";

        CardDTO cardDto = new CardDTO(newTitle, cardForUpdate.getDescription(),
                0, 0, column1Board1.getId(), cardForUpdate.getId(), user1.getId(), new HashSet<>());
        lockUseCase.acquireLock(lockId, cardForUpdate.getId());
        Card loadedCard = cardManagementUseCase.updateCard(cardDto, lockId);

        assertThat(loadedCard.getTitle()).isEqualTo(newTitle);
        assertThat(loadedCard.getDescription()).isEqualTo(cardForUpdate.getDescription());
        assertThat(loadedCard.getAssignee()).isEqualTo(user1);
        assertThat(loadedCard.getUpdated()).isCloseTo(LocalDateTime.now(), ALLOWED_TIME_DIFF);
    }

    @Test
    void updateCard_FAIL_NoCardFoundException(){
        CardDTO nonExistentCard = new CardDTO("", "", 0,0,0L, -1L, null, null);
        assertThatExceptionOfType(CardNotFoundException.class).isThrownBy(()-> cardManagementUseCase.updateCard(nonExistentCard, "abc")).
                withMessageContaining(CardNotFoundException.NOT_FOUND_EXCEPTION_MESSAGE);
    }

    @Test
    void moveCardToColumn_Success() throws ColumnNotFoundException, CardNotFoundException {

        Long cardId = cardForUpdate.getId();
        Long columnId = column2Board1.getId();

        cardManagementUseCase.moveCardToColumn(cardId, columnId);

        Card loadedCard = cardRepository.findById(cardId).orElseThrow(CardNotFoundException::new);

        assertThat(loadedCard.getColumn()).isEqualTo(column2Board1);
        assertThat(loadedCard.getUpdated()).isCloseTo(LocalDateTime.now(), ALLOWED_TIME_DIFF);
    }

    @Test
    void moveCardToColumn_FAIL_ColumnNotFound() {
        Long cardId = cardForUpdate.getId();
        Long columnId = 0L;

        assertThatExceptionOfType(ColumnNotFoundException.class).isThrownBy(() -> cardManagementUseCase.moveCardToColumn(cardId, columnId));

    }

    @Test
    void deleteCard_Success() throws CardNotFoundException, CardLockNotAcquiredException {

        Long columnId = column1Board1.getId();
        Long cardId = cardForUpdate.getId();

        lockUseCase.acquireLock(lockId, cardId);

        cardManagementUseCase.deleteCard(cardId, lockId);
        assertThat(cardRepository.findById(cardId)).isEmpty();
        assertThat(cardRepository.findCardsByColumnId(columnId)).doesNotContain(cardForUpdate);

    }

    @Test
    void deleteCard_FAIL_NoCardFoundException() throws CardNotFoundException {

        cardForUpdate.setId(0L);
        assertThatExceptionOfType(CardNotFoundException.class).isThrownBy(()-> cardManagementUseCase.
                deleteCard(cardForUpdate.getId(), lockId)).withMessageContaining(CardNotFoundException.NOT_FOUND_EXCEPTION_MESSAGE);

    }

    @Test
    void findCardsForColumn_Success() throws ColumnNotFoundException{

        List<Card> foundCards = cardManagementUseCase.findCardsForColumn(column1Board1.getId());
        assertEquals(foundCards.size(), 1);
        assertThat(foundCards).contains(cardForUpdate);

    }

    @Test
    void findCardsForColumn_FAIL_ColumnNotFoundException() {

        column1Board1.setId(0L);
        assertThatExceptionOfType(ColumnNotFoundException.class).isThrownBy(()-> cardManagementUseCase.
                findCardsForColumn(cardForUpdate.getColumn().getId()));
    }


    @Test
    void removeAssigneeFromCards_Success() throws UserAlreadyExistException {

        Account user2 = manageAccountUseCase.registerNewUserAccount(
                new Account("test2@example.com", "last name", "firstname", "password!!1", "filepath"));

        Card card1 = new Card("Card1", "Card Descr1", fixedCreatedDate, fixedCreatedDate,0,0, user1, column1Board1, new HashSet<>());
        Card card2 = new Card("Card2", "Card Descr2", fixedCreatedDate, fixedCreatedDate,0,0, user1, column1Board1, new HashSet<>());
        Card card3 = new Card("Card2", "Card Descr3", fixedCreatedDate, fixedCreatedDate,0,0, user2, column1Board1, new HashSet<>());
        cardRepository.save(card1);
        cardRepository.save(card2);
        cardRepository.save(card3);

        cardManagementUseCase.removeAssigneeFromCards(user1.getId());

        List<Card> shouldBeEmpty = cardRepository.findCardsByAssigneeId(user1.getId());
        List<Account> assignees = cardRepository.findCardsByColumnId(column1Board1.getId()).stream().map(Card::getAssignee).toList();
        assertThat(shouldBeEmpty).isEmpty();
        assertThat(assignees).hasSize(4);
    }

    @AfterEach
    public void tearDown(){
        cardRepository.deleteAll();
    }

    @AfterAll
    public void tearDownAll(){
        cardRepository.deleteAll();
        columnRepository.deleteAll();
        boardRepository.deleteAll();
    }
}