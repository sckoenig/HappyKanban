package com.happykanbangroup.happykanban.carddata.facade.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.boarddata.facade.api.ColumnFacade;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.boarddata.logic.api.ColumnManagementUseCase;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardLockNotAcquiredException;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.CardLock;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardLockRepository;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.carddata.dto.CardDTO;
import com.happykanbangroup.happykanban.carddata.facade.api.CardManagementFacade;
import com.happykanbangroup.happykanban.carddata.logic.api.LockUseCase;
import com.happykanbangroup.happykanban.carddata.CardWithIds;
import com.happykanbangroup.happykanban.carddata.logic.api.CardManagementUseCase;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

import static java.lang.Thread.sleep;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.VIEWER;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.WRITER;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

class CardManagementFacadeImplTest extends AbstractWebsocketSetup {

  @Autowired
  private PasswordEncoder passwordEncoder;
  private StompSession session;
  private WebSocketStompClient clientWebsocket;

  @Autowired
  AccountRepository accountRepository;
  @Autowired
  BoardAccessRepository boardAccessRepository;
  @Autowired
  CardRepository cardRepository;
  @Autowired
  ColumnRepository columnRepository;
  @Autowired
  BoardRepository boardRepository;
  @Autowired
  CardLockRepository cardLockRepository;

  @Autowired
  BoardManagementUseCase boardManagementUseCase;
  @Autowired
  ColumnManagementUseCase columnManagementUseCase;
  @Autowired
  LockUseCase cardLockUseCase;

  @Autowired
  CardManagementUseCase cardManagementUseCase;

  @Autowired
  ColumnFacade columnFacade;

  Account otherUserAccessBoard1;
  Board board1;
  Board board2;
  Column columnBoard1_1;
  Column columnBoard1_2;
  Column columnBoard2_1;

  Card card1ColumnBoard1_1_1;
  Card card2ColumnBoard1_1_2;
  Card card3ColumnBoard1_2_1;
  Card card4ColumnBoard2_1_1;

  BlockingQueue<List<CardWithIds>> results;

  @BeforeEach
  void setUp() throws BoardNotFoundException {
    //Setup SessionUser
    clientWebsocket = setupLoggedInWebsocket(passwordEncoder, accountRepository);

    board1 = boardManagementUseCase.createBoard("Session_Board1", getSessionAccount().getId());
    board2 = boardManagementUseCase.createBoard("Session_Board2", getSessionAccount().getId());
    columnBoard1_1 = columnManagementUseCase.createColumn("COLUMN_1", board1.getId());
    columnBoard1_2 = columnManagementUseCase.createColumn("COLUMN_2", board1.getId());
    columnBoard2_1 = columnManagementUseCase.createColumn("COLUMN_1", board2.getId());

    card1ColumnBoard1_1_1 = cardRepository.save(new Card("Card1", "Card1_desc", LocalDateTime.now(), LocalDateTime.now(), 0, 0, null, columnBoard1_1, null));
    card2ColumnBoard1_1_2 = cardRepository.save(new Card("Card2", "Card2_desc", LocalDateTime.now(), LocalDateTime.now(), 0, 0, null, columnBoard1_1, null));

    card3ColumnBoard1_2_1 = cardRepository.save(new Card("Card3", "Card3_desc", LocalDateTime.now(), LocalDateTime.now(), 0, 0, null, columnBoard1_2, null));

    card4ColumnBoard2_1_1 =  cardRepository.save(new Card("Card4", "Card4_desc", LocalDateTime.now(), LocalDateTime.now(), 0, 0, null, columnBoard2_1, null));

    //Setup otherUser, has Access to Board1, but not Board2
    otherUserAccessBoard1 = new Account("otheruserwihaccess@example.de", "First",
            "Name", passwordEncoder.encode("Password!1"), "http://img");
    accountRepository.save(otherUserAccessBoard1);

    BoardAccess boardAccess = new BoardAccess(otherUserAccessBoard1, board1, WRITER, null);
    boardAccessRepository.save(boardAccess);
  }

  @AfterEach
  public void tearDown() {
    if (session != null) {
      session.disconnect();
      session = null;
    }
    boardAccessRepository.deleteAll();
    cardRepository.deleteAll();
    columnRepository.deleteAll();
    boardRepository.deleteAll();
    accountRepository.deleteAll();
    cardLockRepository.deleteAll();
  }

  StompFrameHandler getFrameHandlerForSubscription(BlockingQueue<List<CardWithIds>> queue) {
    return new StompFrameHandler() {
      @Override
      public Type getPayloadType(StompHeaders headers) {
        return List.class;
      }

      @Override
      public void handleFrame(StompHeaders headers, Object payload) {
        ObjectMapper mapper = JsonMapper.builder().addModule(new JavaTimeModule()).build(); // LocalDate not supported by default
        @SuppressWarnings("unchecked")
        List<CardWithIds> data = ((List<LinkedHashMap<String, Object>>) payload).stream().map(card ->
                mapper.convertValue(card, CardWithIds.class)
        ).toList();
        queue.add(data);
      }
    };
  }

  @Test
  void findCardsForColumn_On_Subscribe_Success() throws ExecutionException, InterruptedException, TimeoutException {

    results = new ArrayBlockingQueue<>(1);
    Long columnId = columnBoard1_1.getId();
    Long boardId = columnBoard1_1.getBoard().getId();

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE,
                boardId, columnId), getFrameHandlerForSubscription(results));
        session.send("/app/cards/getAll", columnId);
      }
    }).get(5, SECONDS);

    List<CardWithIds> allCardsForColumn = results.poll(5, SECONDS);
    assertThat(allCardsForColumn).isNotNull();
    assertThat(allCardsForColumn).hasSize(2);
    assertThat(allCardsForColumn.stream().map(CardWithIds::getId))
            .containsExactlyInAnyOrder(card1ColumnBoard1_1_1.getId(), card2ColumnBoard1_1_2.getId());
  }

  @Test
  void createCard_Success() throws ExecutionException, InterruptedException, TimeoutException {
    results = new ArrayBlockingQueue<>(1);
    Long columnId = columnBoard1_1.getId();
    Long boardId = columnBoard1_1.getBoard().getId();
    String newCardTitle = "NEWCARD";
    Long assigneeId = otherUserAccessBoard1.getId();

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE,
                boardId, columnId), getFrameHandlerForSubscription(results));
        CardDTO newCard = new CardDTO(newCardTitle, "This is a new card", 0, 0, columnId,
                null, assigneeId, null);
        session.send("/app/cards/create", newCard);
      }
    }).get(5, SECONDS);

    List<CardWithIds> allCardsForColumn = results.poll(5, SECONDS);
    assertThat(allCardsForColumn).isNotNull();
    assertThat(allCardsForColumn).hasSize(3);
    List<String> cardTitles = allCardsForColumn.stream().map(CardWithIds::getTitle).toList();
    assertThat(cardTitles).containsExactlyInAnyOrder(newCardTitle, card1ColumnBoard1_1_1.getTitle(),
            card2ColumnBoard1_1_2.getTitle());
    List<Long> cardAssignees = allCardsForColumn.stream().map(CardWithIds::getAssignee).toList();
    assertThat(cardAssignees).containsExactlyInAnyOrder(null, null, otherUserAccessBoard1.getId());
  }
  @Test
  void createCard_AssigneeNull_Success() throws ExecutionException, InterruptedException, TimeoutException {
    results = new ArrayBlockingQueue<>(1);
    Long columnId = columnBoard1_1.getId();
    Long boardId = columnBoard1_1.getBoard().getId();
    String newCardTitle = "NEWCARD";

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE,
                boardId, columnId), getFrameHandlerForSubscription(results));
        CardDTO newCard = new CardDTO(newCardTitle, "This is a new card", 0, 0, columnId, null, null, new HashSet<>());
        session.send("/app/cards/create", newCard);
      }
    }).get(5, SECONDS);

    List<CardWithIds> allCardsForColumn = results.poll(5, SECONDS);
    assertThat(allCardsForColumn).isNotNull();
    assertThat(allCardsForColumn).hasSize(3);
    List<String> cardTitles = allCardsForColumn.stream().map(CardWithIds::getTitle).toList();
    assertThat(cardTitles).containsExactlyInAnyOrder(newCardTitle, card1ColumnBoard1_1_1.getTitle(),
            card2ColumnBoard1_1_2.getTitle());
    List<Long> cardAssignees = allCardsForColumn.stream().map(CardWithIds::getAssignee).toList();
    assertThat(cardAssignees).containsExactlyInAnyOrder(null, null, null);
  }

  @Test
  void createCard_AssigneeRoleTooLow_Fail() throws ExecutionException, InterruptedException, TimeoutException, ColumnNotFoundException {

    Optional<BoardAccess> boardAccess = boardAccessRepository.findByUser_IdAndBoard_Id(otherUserAccessBoard1.getId(), board1.getId());
    boardAccess.ifPresent(e -> {e.setRole(VIEWER); boardAccessRepository.save(boardAccess.get());});

    BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);
    Long columnId = columnBoard1_1.getId();
    String newCardTitle = "NEWCARD";

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));

        CardDTO newCard = new CardDTO(newCardTitle, "This is a new card", 0, 0, columnId, null, otherUserAccessBoard1.getId(), new HashSet<>());
        session.send("/app/cards/create", newCard);
      }
    }).get(5, SECONDS);

    ExceptionDto exc = result.poll(5, SECONDS);
    assertThat(exc).isNotNull();
    assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

    List<Card> allCardsForColumn = cardManagementUseCase.findCardsForColumn(columnId);
    assertThat(allCardsForColumn).hasSize(2);
    List<String> cardTitles = allCardsForColumn.stream().map(Card::getTitle).toList();
    assertThat(cardTitles).containsExactlyInAnyOrder(card1ColumnBoard1_1_1.getTitle(),
            card2ColumnBoard1_1_2.getTitle());
    List<Account> cardAssignees = allCardsForColumn.stream().map(Card::getAssignee).toList();
    assertThat(cardAssignees).containsExactlyInAnyOrder(null, null);
  }

  @Test
  void deleteCard_Success() throws ExecutionException, InterruptedException, TimeoutException {
    results = new ArrayBlockingQueue<>(2);
    Long columnId = columnBoard1_1.getId();
    Long boardId = columnBoard1_1.getBoard().getId();
    Long cardId = card1ColumnBoard1_1_1.getId();

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE,
                boardId, columnId), getFrameHandlerForSubscription(results));

        session.send("/app/lock", cardId); //obtaining lock for card

        try {
          sleep(1000);
        } catch (InterruptedException e) {
          e.printStackTrace();
        }

        session.send("/app/cards/delete", cardId);
      }
    }).get(5, SECONDS);


    List<CardWithIds> allCardsForColumn = results.poll(5, SECONDS);
    assertThat(allCardsForColumn).isNotNull();
    assertThat(allCardsForColumn).hasSize(1);
    List<String> cardTitles = allCardsForColumn.stream().map(CardWithIds::getTitle).toList();
    assertThat(cardTitles).containsExactly(card2ColumnBoard1_1_2.getTitle());

  }

  @Test
  void deleteCard_Fail() throws ExecutionException, InterruptedException, TimeoutException {

    cardLockRepository.save(new CardLock(card1ColumnBoard1_1_1, "SessionIdOtherUser"));

    BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);
    Long cardId = card1ColumnBoard1_1_1.getId();

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
        session.send("/app/cards/delete", cardId);
      }
    }).get(5, SECONDS);


    ExceptionDto exception = result.poll(5, SECONDS);
    assertThat(exception).isNotNull();
    assertThat(exception.getExceptionClass()).isEqualTo(CardLockNotAcquiredException.class.getName());
    assertThat(cardRepository.findAll()).hasSize(4);
    assertThat(cardLockRepository.findAll()).hasSize(1);

  }

  @Test
  void updateCard_Success() throws ExecutionException, InterruptedException, TimeoutException {

    results = new ArrayBlockingQueue<>(1);
    Long columnId = columnBoard1_1.getId();
    Long boardId = columnBoard1_1.getBoard().getId();
    String newTitle = "NEW TITLE";
    Long assigneeID = otherUserAccessBoard1.getId();

    CardDTO cardDTO = new CardDTO(
            newTitle,
            card1ColumnBoard1_1_1.getDescription(), 0, 0,
            card1ColumnBoard1_1_1.getColumn().getId(),
            card1ColumnBoard1_1_1.getId(),
            assigneeID,
            new HashSet<>()
    );

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE,
                boardId, columnId), getFrameHandlerForSubscription(results));

        session.send("/app/lock", card1ColumnBoard1_1_1.getId()); //obtaining lock for card

        try {
          sleep(1000);
        } catch (InterruptedException e) {
          e.printStackTrace();
        }

        session.send("/app/cards/update", cardDTO);
      }
    }).get(5, SECONDS);

    List<CardWithIds> allCardsForColumn = results.poll(5, SECONDS);
    assertThat(allCardsForColumn).isNotNull();
    assertThat(allCardsForColumn).hasSize(2);
    List<String> cardTitles = allCardsForColumn.stream().map(CardWithIds::getTitle).toList();
    assertThat(cardTitles).containsExactlyInAnyOrder(newTitle, card2ColumnBoard1_1_2.getTitle());
    List<Long> cardAssignees = allCardsForColumn.stream().map(CardWithIds::getAssignee).toList();
    assertThat(cardAssignees).containsExactlyInAnyOrder(null, otherUserAccessBoard1.getId());

  }

  @Test
  void updateCard_AssigneeNull() throws ExecutionException, InterruptedException, TimeoutException {

    results = new ArrayBlockingQueue<>(1);
    Long columnId = columnBoard1_1.getId();
    Long boardId = columnBoard1_1.getBoard().getId();
    String newTitle = "NEW TITLE";

    CardDTO cardDTO = new CardDTO(
            newTitle,
            card1ColumnBoard1_1_1.getDescription(), 0, 0,
            card1ColumnBoard1_1_1.getColumn().getId(),
            card1ColumnBoard1_1_1.getId(),
            null, new HashSet<>()
    );

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {

        session.send("/app/lock", card1ColumnBoard1_1_1.getId()); //obtaining lock for card

        try {
          sleep(1000);
        } catch (InterruptedException e) {
          e.printStackTrace();
        }
        session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE,
                boardId, columnId), getFrameHandlerForSubscription(results));

        session.send("/app/cards/update", cardDTO);

      }
    }).get(5, SECONDS);

    List<CardWithIds> allCardsForColumn = results.poll(5, SECONDS);
    assertThat(allCardsForColumn).isNotNull();
    assertThat(allCardsForColumn).hasSize(2);
    List<String> cardTitles = allCardsForColumn.stream().map(CardWithIds::getTitle).toList();
    assertThat(cardTitles).containsExactlyInAnyOrder(newTitle, card2ColumnBoard1_1_2.getTitle());
    List<Long> cardAssignees = allCardsForColumn.stream().map(CardWithIds::getAssignee).toList();
    assertThat(cardAssignees).containsExactlyInAnyOrder(null, null);

  }

  @Test
  void assigneeHasNoAccessFailure() throws ExecutionException, InterruptedException, TimeoutException {
    BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);
    Long columnId = columnBoard2_1.getId();
    Long assigneeID = otherUserAccessBoard1.getId();
    CardDTO newCard = new CardDTO("newCard", "This is a new card", 0,0, columnId, null, assigneeID, new HashSet<>());

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));

        session.send("/app/cards/create", newCard);
      }
    }).get(5, SECONDS);

    ExceptionDto exc = result.poll(5, SECONDS);
    assertThat(exc).isNotNull();
    assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());
  }

  @Test
  void assigneeDoesNotExist() throws ExecutionException, InterruptedException, TimeoutException {
    BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);
    Long columnId = columnBoard2_1.getId();
    Long assigneeID = 0L;
    CardDTO newCard = new CardDTO("newCard", "This is a new card", 0,0, columnId, null, assigneeID, new HashSet<>());

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));

        session.send("/app/cards/create", newCard);
      }
    }).get(5, SECONDS);

    ExceptionDto exc = result.poll(5, SECONDS);
    assertThat(exc).isNotNull();
    assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());
  }

  @Test
  void updateCard_Fail() throws ExecutionException, InterruptedException, TimeoutException, ColumnNotFoundException {
    cardLockRepository.save(new CardLock(card1ColumnBoard1_1_1, "SessionIdOtherUser"));

    BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);
    String newTitle = "NEW TITLE";

    CardDTO cardDTO = new CardDTO(
            newTitle,
            card1ColumnBoard1_1_1.getDescription(), 0,0,
            card1ColumnBoard1_1_1.getColumn().getId(),
            card1ColumnBoard1_1_1.getId(),
            null, new HashSet<>()
    );

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
        session.send("/app/cards/update", cardDTO);
      }
    }).get(10, SECONDS);

    ExceptionDto exception = result.poll(5, SECONDS);
    assertThat(exception).isNotNull();
    assertThat(exception.getExceptionClass()).isEqualTo(CardLockNotAcquiredException.class.getName());
    assertThat(cardRepository.findAll()).hasSize(4);
    assertThat(cardLockRepository.findAll()).hasSize(1);

    List<Card> allCardsForColumn = cardManagementUseCase.findCardsForColumn(columnBoard1_1.getId());
    List<String> cardTitles = allCardsForColumn.stream().map(Card::getTitle).toList();
    assertThat(cardTitles).doesNotContain(newTitle);

  }


  @Test
  void moveCard_Success() throws InterruptedException, ExecutionException, TimeoutException {
    results = new ArrayBlockingQueue<>(1);
    BlockingQueue<List<CardWithIds>> resultOld= new ArrayBlockingQueue<>(1);
    Long columnIdOld = columnBoard1_1.getId();
    Long columnIdNew = columnBoard1_2.getId();
    Long boardId = columnBoard1_1.getBoard().getId();
    card1ColumnBoard1_1_1.setColumn(columnBoard1_2);

    session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE,
                boardId, columnIdOld), getFrameHandlerForSubscription(resultOld));
        session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE,
                boardId, columnIdNew), getFrameHandlerForSubscription(results));
        CardDTO card = new CardDTO(null, null, null, null, card1ColumnBoard1_1_1.getColumn().getId(),
                card1ColumnBoard1_1_1.getId(), null, new HashSet<>());
        session.send("/app/cards/move", card);
      }
    }).get(5, SECONDS);

    List<CardWithIds> allCardsForColumnOld = resultOld.poll(5, SECONDS);
    List<CardWithIds> allCardsForColumnNew = results.poll(5, SECONDS);
    assertThat(allCardsForColumnOld).isNotNull();
    assertThat(allCardsForColumnNew).isNotNull();
    assertThat(allCardsForColumnOld).hasSize(1);
    assertThat(allCardsForColumnNew).hasSize(2);
    assertThat(allCardsForColumnNew.stream().map(CardWithIds::getId).toList()).containsExactlyInAnyOrder(card1ColumnBoard1_1_1.getId(),
            card3ColumnBoard1_2_1.getId());
    assertThat(allCardsForColumnOld.stream().map(CardWithIds::getId).toList()).containsExactlyInAnyOrder(card2ColumnBoard1_1_2.getId());
  }


}