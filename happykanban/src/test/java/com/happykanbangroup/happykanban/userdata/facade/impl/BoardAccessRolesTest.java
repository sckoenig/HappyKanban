package com.happykanbangroup.happykanban.userdata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.boarddata.dto.ColumnDTO;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardLockRepository;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.carddata.dto.CardDTO;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.*;
import static java.lang.Thread.sleep;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class BoardAccessRolesTest extends AbstractWebsocketSetup {


    private WebSocketStompClient clientWebsocket;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private BoardAccessRepository boardAccessRepository;
    @Autowired
    private BoardRepository boardRepository;
    @Autowired
    private ColumnRepository columnRepository;
    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private CardLockRepository cardLockRepository;
    @Autowired
    private BoardAccessUseCase boardAccessUseCase;

    private StompSession session;
    private StompSession session2;

    private Board board;
    private Column column;
    private Card card;

    private Account adminAcc; //SessionAccount
    private Account writerAcc;
    private static final String OTHER_PW = "SoME_PW1";
    private Account viewerAcc;
    private static final LocalDateTime FIXED_DATE = LocalDateTime.of(2015, 10, 10, 10, 12);

    private  BlockingQueue<ExceptionDto> result;


    @BeforeEach
    public void setup() {

        clientWebsocket = setupLoggedInWebsocket(passwordEncoder, accountRepository);

        adminAcc = getSessionAccount();
        writerAcc = accountRepository.save(new Account("writer@example.com", "Surname",
                "Name", passwordEncoder.encode(OTHER_PW), "picture"));
        viewerAcc = accountRepository.save(new Account("viewer@example.com", "Surname",
                "Name", passwordEncoder.encode(OTHER_PW), "picture"));

        board = boardRepository.save(new Board("BOARD"));
        boardAccessRepository.save(new BoardAccess(adminAcc, board, ADMIN, null));
        boardAccessRepository.save(new BoardAccess(writerAcc, board, WRITER, null));
        boardAccessRepository.save(new BoardAccess(viewerAcc, board, VIEWER, null));

        column = columnRepository.save(new Column("Column_Test", 0, board));
        card = cardRepository.save(new Card("Card_Test", "", FIXED_DATE, FIXED_DATE, 0, 0, null, column, new HashSet<>()));

        result = new ArrayBlockingQueue<>(1);

    }

    @AfterEach
    public void tearDown() {
        if (session != null) {
            session.disconnect();
            session = null;
        }
        if (session2 != null) {
            session2.disconnect();
            session2 = null;
        }
        boardAccessRepository.deleteAll();
        cardRepository.deleteAll();
        cardLockRepository.deleteAll();
        accountRepository.deleteAll();
        columnRepository.deleteAll();
        boardRepository.deleteAll();
    }

    @Test
    void otherRolesCanNotInvite() throws ExecutionException, InterruptedException, TimeoutException {
        clientWebsocket = createClientForExistingAccount(viewerAcc.getEmail(), OTHER_PW);
        Account inviteMe = accountRepository.save(new Account("inviteme@example.com", "Surname",
                "Name", passwordEncoder.encode(OTHER_PW), "picture"));

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                session.send(String.format("/app/members/%s/invite/%s", board.getId(), inviteMe.getEmail()), VIEWER);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());
        List<Account> boardMember = boardAccessUseCase.getAccountsWhoHaveAccessToBoard(board.getId());
        assertThat(boardMember).doesNotContain(inviteMe);
    }

    @Test
    void otherRolesCanNotChangeRole() throws ExecutionException, InterruptedException, TimeoutException {
        clientWebsocket = createClientForExistingAccount(writerAcc.getEmail(), OTHER_PW);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                session.send(String.format("/app/members/%s/changeRole/%s", board.getId(), viewerAcc.getId()), WRITER);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());
        Optional<BoardAccess> loaded = boardAccessRepository.findByUser_IdAndBoard_Id(viewerAcc.getId(), board.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getRole()).isEqualTo(VIEWER);
    }

    @Test
    void otherRolesCanNotChangeBoard() throws ExecutionException, InterruptedException, TimeoutException {

        clientWebsocket = createClientForExistingAccount(writerAcc.getEmail(), OTHER_PW);
        board.setTitle("NEW_TITLE");

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                session.send("/app/boards/update", board);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        Optional<Board> loaded = boardRepository.findById(board.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getTitle()).isEqualTo("BOARD");

    }

    @Test
    void otherRolesCanNotDeleteBoard() throws InterruptedException, ExecutionException, TimeoutException {

        clientWebsocket = createClientForExistingAccount(writerAcc.getEmail(), OTHER_PW);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                session.send("/app/boards/delete", board.getId());
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());
        Optional<Board> loaded = boardRepository.findById(board.getId());
        assertThat(loaded).isPresent();
    }

    @Test
    void otherRolesCanNotCreateColumn() throws InterruptedException, ExecutionException, TimeoutException {
        clientWebsocket = createClientForExistingAccount(writerAcc.getEmail(), OTHER_PW);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                ColumnDTO column = new ColumnDTO(board.getId(), null, "NEW_COLUMN");
                session.send("/app/columns/create", column);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        List<Column> loaded = columnRepository.findColumnsByBoardIdOrderByPosition(board.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded).hasSize(1);
    }

    @Test
    void otherRolesCanNotChangeColumn() throws ExecutionException, InterruptedException, TimeoutException {

        clientWebsocket = createClientForExistingAccount(writerAcc.getEmail(), OTHER_PW);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                ColumnDTO upColumn = new ColumnDTO(board.getId(), column.getId(), "NEW_TITLE");
                session.send("/app/columns/update", upColumn);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        List<Column> loaded = columnRepository.findColumnsByBoardIdOrderByPosition(board.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded.get(0).getTitle()).isEqualTo("Column_Test");

    }

    @Test
    void otherRolesCanNotMoveColumn() throws ExecutionException, InterruptedException, TimeoutException {

        clientWebsocket = createClientForExistingAccount(writerAcc.getEmail(), OTHER_PW);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                ColumnDTO upColumn = new ColumnDTO(board.getId(), column.getId(), column.getTitle());
                session.send("/app/columns/move/1", upColumn);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        List<Column> loaded = columnRepository.findColumnsByBoardIdOrderByPosition(board.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded.get(0).getPosition()).isEqualTo(0);
    }

    @Test
    void otherRolesCanNotDeleteColumn() throws ExecutionException, InterruptedException, TimeoutException {

        clientWebsocket = createClientForExistingAccount(writerAcc.getEmail(), OTHER_PW);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                ColumnDTO upColumn = new ColumnDTO(board.getId(), column.getId(), column.getTitle());
                session.send("/app/columns/delete", upColumn);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        List<Column> loaded = columnRepository.findColumnsByBoardIdOrderByPosition(board.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded).hasSize(1);

    }

    @Test
    void viewerCanNotCreateCard() throws ExecutionException, InterruptedException, TimeoutException {

        clientWebsocket = createClientForExistingAccount(viewerAcc.getEmail(), OTHER_PW);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                CardDTO newCard = new CardDTO("NEW_CARD", "This is a new card", 0, 0, column.getId(), null, null, null);
                session.send("/app/cards/create", newCard);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        List<Card> loaded = cardRepository.findCardsByColumnId(column.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded).hasSize(1);
    }

    @Test
    void viewerCanNotUpdateCard() throws ExecutionException, InterruptedException, TimeoutException {
        clientWebsocket = createClientForExistingAccount(viewerAcc.getEmail(), OTHER_PW);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));

                session.send("/app/lock", card.getId()); //obtaining lock for card

                try {
                    sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                CardDTO cardDTO = new CardDTO("NEW_TITLE", card.getDescription(), 0, 0, column.getId(), card.getId(), null, null);
                session.send("/app/cards/update", cardDTO);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(5, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        List<Card> loaded = cardRepository.findCardsByColumnId(column.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded.get(0).getTitle()).isEqualTo("Card_Test");
    }

    @Test
    void viewerCanNotDeleteCard() throws ExecutionException, InterruptedException, TimeoutException {

        clientWebsocket = createClientForExistingAccount(viewerAcc.getEmail(), OTHER_PW);
        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                session.send("/app/cards/delete", card.getId());
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        List<Card> loaded = cardRepository.findCardsByColumnId(column.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded).hasSize(1);
    }

    @Test
    void viewerCanNotMoveCard() throws ExecutionException, InterruptedException, TimeoutException {
        clientWebsocket = createClientForExistingAccount(viewerAcc.getEmail(), OTHER_PW);
        Column newColumn = columnRepository.save(new Column("New Column", 1, board));

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));

                CardDTO cardDTO = new CardDTO(null, null, 0, 0, newColumn.getId(),
                        card.getId(), null, null);
                session.send("/app/cards/move", cardDTO);

            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertNotNull(exc);
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        Optional<Card> loaded = cardRepository.findById(card.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getColumn()).isEqualTo(column);
    }

    @Test
    void writerCanDoEverythingOnCard() throws ExecutionException, InterruptedException, TimeoutException {
        Column newColumn = columnRepository.save(new Column("New Column", 1, board));
        clientWebsocket = createClientForExistingAccount(writerAcc.getEmail(), OTHER_PW);
        Card updateMe = cardRepository.save(new Card("new", "", FIXED_DATE, FIXED_DATE, 0, 0, null, column, null));
        Card deleteMe = cardRepository.save(new Card("new", "", FIXED_DATE, FIXED_DATE, 0, 0, null, column, null));

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));

                session.send("/app/lock",  updateMe.getId()); //obtaining lock for card
                session.send("/app/lock",  card.getId()); //obtaining lock for card
                session.send("/app/lock",  deleteMe.getId()); //obtaining lock for card

                try {
                    sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                CardDTO update = new CardDTO("ANOTHER_TITLE", "", 0, 0, column.getId(),
                        updateMe.getId(), null, null);

                CardDTO move = new CardDTO(null, null, 0,0, newColumn.getId(),
                        card.getId(), null, null);

                CardDTO create = new CardDTO("Another_new_card", "", 0, 0, newColumn.getId(),
                        null, null, null);

                session.send("/app/cards/create", create);
                session.send("/app/cards/update", update);
                session.send("/app/cards/move", move);
                session.send("/app/cards/delete", deleteMe.getId());

            }
        }).get(5, SECONDS);
        ExceptionDto exc = result.poll(5, SECONDS);
        assertThat(exc).isNull();

        Optional<Card> loadedUpdate = cardRepository.findById(updateMe.getId());
        assertThat(loadedUpdate).isPresent();
        assertThat(loadedUpdate.get().getTitle()).isEqualTo("ANOTHER_TITLE");

        Optional<Card> loadedMove = cardRepository.findById(card.getId());
        assertThat(loadedMove).isPresent();
        assertThat(loadedMove.get().getColumn()).isEqualTo(newColumn);

        List<Card> cards = cardRepository.findCardsByColumnId(newColumn.getId());
        assertThat(cards).hasSize(2);

        Optional<Card> loadedDelete = cardRepository.findById(deleteMe.getId());
        assertThat(loadedDelete).isEmpty();

    }




}