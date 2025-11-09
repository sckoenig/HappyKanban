package com.happykanbangroup.happykanban.boarddata.facade.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnLockCouldNotBeAcquiredException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.boarddata.dto.ColumnDTO;
import com.happykanbangroup.happykanban.boarddata.facade.api.ColumnFacade;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.boarddata.logic.api.ColumnManagementUseCase;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.CardLock;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardLockRepository;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

public class ColumnFacadeImplTest extends AbstractWebsocketSetup {

    @Autowired
    private PasswordEncoder passwordEncoder;
    private StompSession session;
    private WebSocketStompClient clientWebsocket;

    @Autowired
    AccountRepository accountRepository;
    @Autowired
    BoardAccessRepository boardAccessRepository;
    @Autowired
    ColumnRepository columnRepository;
    @Autowired
    BoardRepository boardRepository;
    @Autowired
    CardRepository cardRepository;
    @Autowired
    CardLockRepository cardLockRepository;

    @Autowired
    BoardManagementUseCase boardManagementUseCase;
    @Autowired
    ColumnManagementUseCase columnManagementUseCase;
    @Autowired
    ColumnFacade columnFacade;

    Account otherUser;
    Board boardFromOtherUser;
    Board boardFromSessionAccount1;
    Board boardFromSessionAccount2;
    Column columnBoardOtherUser;
    Column columnBoard1_1;
    Column columnBoard1_2;
    BlockingQueue<List<Column>> results;

    Card card1;
    Card card2;
    Card card3;

    @BeforeEach
    void setUp() throws BoardNotFoundException {
        //Setup SessionUser
        clientWebsocket = setupLoggedInWebsocket(passwordEncoder, accountRepository);
        boardFromSessionAccount1 = boardManagementUseCase.createBoard("Session_Board1", getSessionAccount().getId());
        boardFromSessionAccount2 = boardManagementUseCase.createBoard("Session_Board2", getSessionAccount().getId());
        columnBoard1_1 = columnManagementUseCase.createColumn("COLUMN_1", boardFromSessionAccount1.getId());
        columnBoard1_2 = columnManagementUseCase.createColumn("COLUMN_2", boardFromSessionAccount1.getId());

        //Setup otherUser
        otherUser = new Account("test@abc.de", null, "Other_User", "properPassword!!1", "pciture");
        accountRepository.save(otherUser);

        boardFromOtherUser = boardManagementUseCase.createBoard("Other_User_Board", otherUser.getId());
        columnBoardOtherUser = columnManagementUseCase.createColumn("COLUMN_OtherUser", boardFromOtherUser.getId());

        LocalDateTime fixedCreatedDate = LocalDateTime.of(2015, 10, 10, 10, 12);
        card1 = cardRepository.save(new Card("card1", "card1",fixedCreatedDate, fixedCreatedDate ,
                0,0, null, columnBoard1_1, new HashSet<>()));
        card2 = cardRepository.save(new Card("card2", "card2",fixedCreatedDate, fixedCreatedDate ,
                0, 0, null, columnBoard1_1, new HashSet<>()));
        card3 = cardRepository.save(new Card("card3", "card3",fixedCreatedDate, fixedCreatedDate ,
                0, 0, null, columnBoard1_1, new HashSet<>()));

    }

    @AfterEach
    public void tearDown() {
        if (session != null) {
            session.disconnect();
            session = null;
        }
        cardLockRepository.deleteAll();
        cardRepository.deleteAll();
        boardAccessRepository.deleteAll();
        columnRepository.deleteAll();
        boardRepository.deleteAll();
        accountRepository.deleteAll();
    }

    StompFrameHandler getFrameHandlerForSubscription(BlockingQueue<List<Column>> queue) {
        return new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return List.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                ObjectMapper mapper = new ObjectMapper();
                @SuppressWarnings("unchecked")
                List<Column> data = ((List<LinkedHashMap<String, Object>>) payload).stream().map(column ->
                        mapper.convertValue(column, Column.class)
                ).toList();
                queue.add(data);
            }
        };
    }


    @Test
    void getAllColumnsForBoard_On_Subscribe_Success() throws ExecutionException, InterruptedException, TimeoutException {
        results = new ArrayBlockingQueue<>(1);
        Long boardId = boardFromSessionAccount1.getId();

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe(String.format(ColumnFacade.ALL_COLUMNS_SUBSCRIPTION_TEMPLATE, boardId), getFrameHandlerForSubscription(results));
                session.send("/app/columns/getAll", boardId);
            }
        }).get(20, SECONDS);

        List<Column> allColumnsFromBoard1 = results.poll(5, SECONDS);
        assertThat(allColumnsFromBoard1).isNotNull();
        assertThat(allColumnsFromBoard1).hasSize(2);
        assertThat(allColumnsFromBoard1).containsExactly(columnBoard1_1, columnBoard1_2);


    }

    @Test
    void createColumn_Success() throws ExecutionException, InterruptedException, TimeoutException {
        results = new ArrayBlockingQueue<>(1);
        Long boardId = boardFromSessionAccount1.getId();

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe(String.format(ColumnFacade.ALL_COLUMNS_SUBSCRIPTION_TEMPLATE, boardId), getFrameHandlerForSubscription(results));
                ColumnDTO column = new ColumnDTO(boardId, null, "NEW_COLUMN");
                session.send("/app/columns/create", column);
            }
        }).get(5, SECONDS);


        List<Column> allColumnsFromBoard1 = results.poll(5, SECONDS);
        assertThat(allColumnsFromBoard1).isNotNull();
        assertThat(allColumnsFromBoard1).hasSize(3);
        assertThat(allColumnsFromBoard1.get(2).getTitle()).isEqualTo("NEW_COLUMN");
        assertThat(allColumnsFromBoard1.get(2).getPosition()).isEqualTo(2);
    }

    @Test
    void deleteColumn_Success() throws ExecutionException, InterruptedException, TimeoutException {

        results = new ArrayBlockingQueue<>(1);
        Long boardId = boardFromSessionAccount1.getId();

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe(String.format(ColumnFacade.ALL_COLUMNS_SUBSCRIPTION_TEMPLATE, boardId), getFrameHandlerForSubscription(results));
                ColumnDTO column = new ColumnDTO(boardId, columnBoard1_1.getId(), null);
                session.send("/app/columns/delete", column);
            }
        }).get(5, SECONDS);

        List<Column> allColumnsFromBoard1 = results.poll(5, SECONDS);
        assertThat(allColumnsFromBoard1).isNotNull();
        assertThat(allColumnsFromBoard1).hasSize(1);
        assertThat(allColumnsFromBoard1.get(0).getTitle()).isEqualTo("COLUMN_2");
        assertThat(allColumnsFromBoard1.get(0).getPosition()).isEqualTo(0);
        assertThat(cardRepository.findAll()).isEmpty();
        assertThat(cardLockRepository.findAll()).isEmpty();
    }

    @Test
    void deleteColumn_Fail() throws ExecutionException, InterruptedException, TimeoutException {

        cardLockRepository.save(new CardLock(card1, "sessionIDFromOtherUser")); // one card in column is locked

        BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);
        Long boardId = boardFromSessionAccount1.getId();

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                ColumnDTO column = new ColumnDTO(boardId, columnBoard1_1.getId(), null);
                session.send("/app/columns/delete", column);
            }
        }).get(5, SECONDS);

        ExceptionDto exception = result.poll(5, SECONDS);
        assertThat(exception).isNotNull();
        assertThat(exception.getExceptionClass()).isEqualTo(ColumnLockCouldNotBeAcquiredException.class.getName());
        assertThat(cardRepository.findAll()).hasSize(3);
        assertThat(cardLockRepository.findAll()).hasSize(1);
    }

    @Test
    void updateColumn_Success() throws ExecutionException, InterruptedException, TimeoutException {

        results = new ArrayBlockingQueue<>(1);
        Long boardId = boardFromSessionAccount1.getId();
        String newTitle = "NEW_TITLE";

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe(String.format(ColumnFacade.ALL_COLUMNS_SUBSCRIPTION_TEMPLATE, boardId), getFrameHandlerForSubscription(results));
                ColumnDTO column = new ColumnDTO(boardId, columnBoard1_1.getId(), newTitle);
                session.send("/app/columns/update", column);
            }
        }).get(5, SECONDS);

        List<Column> allColumnsFromBoard1 = results.poll(5, SECONDS);
        assertThat(allColumnsFromBoard1).isNotNull();
        assertThat(allColumnsFromBoard1).hasSize(2);
        assertThat(allColumnsFromBoard1.get(0).getTitle()).isEqualTo(newTitle);
    }

    @Test
    void moveColumn_Success() throws ExecutionException, InterruptedException, TimeoutException {
        results = new ArrayBlockingQueue<>(1);
        Long boardId = boardFromSessionAccount1.getId();
        Long columnInd = columnBoard1_1.getId();

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe(String.format(ColumnFacade.ALL_COLUMNS_SUBSCRIPTION_TEMPLATE, boardId),
                        getFrameHandlerForSubscription(results));
                ColumnDTO column = new ColumnDTO(boardId, columnInd, columnBoard1_1.getTitle());
                session.send("/app/columns/move/1", column);
            }
        }).get(5, SECONDS);
        List<Column> allColumnsFromBoard1 = results.poll(5, SECONDS);
        assertThat(allColumnsFromBoard1).isNotNull();
        assertThat(allColumnsFromBoard1).hasSize(2);
        allColumnsFromBoard1= allColumnsFromBoard1.stream()
                .sorted(Comparator.comparing(Column::getTitle)).toList();
        assertThat(allColumnsFromBoard1.get(0).getPosition()).isEqualTo(1);
        assertThat(allColumnsFromBoard1.get(1).getPosition()).isEqualTo(0);
    }

    @Test
    void errorsGetSent() throws ExecutionException, InterruptedException, TimeoutException {
        System.out.println("== TEST ==");
        BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);
        Long boardId = boardFromSessionAccount1.getId();
        Long notExistingBoardId = Long.MAX_VALUE - 42;

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                ColumnDTO column = new ColumnDTO(boardId, notExistingBoardId, columnBoard1_1.getTitle());
                session.send("/app/columns/delete", column);
            }
        }).get(5, SECONDS);
        ExceptionDto exceptionDto = result.poll(5, SECONDS);
        assertThat(exceptionDto).isNotNull();
        assertThat(exceptionDto.getExceptionClass()).isEqualTo(ColumnNotFoundException.class.getName());
    }
}
