package com.happykanbangroup.happykanban.userdata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import com.happykanbangroup.happykanban.userdata.common.api.exception.BoardAccessNotfoundException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardState;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardStateRepository;
import com.happykanbangroup.happykanban.userdata.dto.BoardStateDTO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.util.Collections;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.VIEWER;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection.ASCENDING;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection.DESCENDING;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType.CREATED;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType.UPDATED;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

public class BoardStateFacadeImplTest extends AbstractWebsocketSetup {
    private WebSocketStompClient webSocketStompClient;
    private WebSocketStompClient webSocketStompClient2;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountRepository accountRepository;


    @Autowired
    private BoardStateRepository boardStateRepository;

    @Autowired
    private BoardAccessRepository boardAccessRepository;

    @Autowired
    private BoardRepository boardRepository;

    private StompSession session;
    private StompSession session2;
    private Account account1;
    private BoardAccess access1;
    private BoardAccess access2;
    private Board board1;

    private Account account2;
    private Account account3;
    private Board board2;

    private Board board3;
    StompHeaders connectionHeader;
    StompHeaders connectionHeader2;

    private BoardStateDTO updatedBoardStateDTO;

    @BeforeEach
    public void setup() {

        String account2Password = "password";
        webSocketStompClient = setupLoggedInWebsocket(passwordEncoder, accountRepository);
        connectionHeader = getConnectionHeader();
        account1 = getSessionAccount();

        account2 = accountRepository.save(new Account("account2@example.com", "Surname",
                "Name", passwordEncoder.encode(account2Password), "picture"));
        webSocketStompClient2 = createClientForExistingAccount(account2.getEmail(), account2Password);
        connectionHeader2 = getConnectionHeader();

        board1 = boardRepository.save(new Board("own"));
        access1 = boardAccessRepository.save(new BoardAccess(account1, board1, ADMIN, null));
        account3 = accountRepository.save(new Account("account3@example.com", "Surname",
                "Name", "password", "picture"));
        board2 = boardRepository.save(new Board("own"));
        board3 = boardRepository.save(new Board("own3"));
        access2 = boardAccessRepository.save(new BoardAccess(account3, board1, VIEWER, null));

        boardAccessRepository.save(new BoardAccess(account1, board2, VIEWER, null));

        BoardState boardState1 = new BoardState(access1, Collections.emptySet(), Collections.emptySet(), "BoardState1Filter",
                true,
                SortingType.CREATED, SortingDirection.ASCENDING, Collections.emptySet());
        updatedBoardStateDTO = new BoardStateDTO(Collections.emptySet(), Collections.emptySet(),
                "UpdateFilter", SortingType.PRIORITY, DESCENDING, Collections.emptySet());
        boardStateRepository.save(boardState1);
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
        boardStateRepository.deleteAll();
        boardAccessRepository.deleteAll();
        accountRepository.deleteAll();
        boardRepository.deleteAll();
    }

    @Test
    void shouldSendBoardState() throws InterruptedException, ExecutionException, TimeoutException {
        BlockingQueue<BoardStateDTO> blockingBoardStateDTO = new ArrayBlockingQueue<>(1);

        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe("/user/queue/boardState/current",
                                        getSimpleFrameHandlerForSubscription(BoardStateDTO.class, blockingBoardStateDTO));
                                session.send("/app/boardState/get", board1.getId());
                            }
                        }).get(1, SECONDS);

        BoardStateDTO boardStateDTOS = blockingBoardStateDTO.poll(1, SECONDS);
        assertThat(boardStateDTOS).isNotNull();
        Assertions.assertEquals("BoardState1Filter", boardStateDTOS.getTitleFilter());
        assertThat(boardStateDTOS.getAssigneeFilter()).contains((Long) null);
        Assertions.assertEquals(CREATED, boardStateDTOS.getSortingType());
        Assertions.assertEquals(ASCENDING, boardStateDTOS.getSortingDirection());
    }

    @Test
    void shouldSendDefaultBoardState() throws InterruptedException, ExecutionException, TimeoutException {
        BlockingQueue<BoardStateDTO> blockingBoardStateDTO = new ArrayBlockingQueue<>(1);

        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe("/user/queue/boardState/current",
                                        getSimpleFrameHandlerForSubscription(BoardStateDTO.class, blockingBoardStateDTO));
                                session.send("/app/boardState/get", board2.getId());
                            }
                        }).get(1, SECONDS);

        BoardStateDTO boardStateDTOS = blockingBoardStateDTO.poll(1, SECONDS);
        assertThat(boardStateDTOS).isNotNull();
        Assertions.assertEquals("", boardStateDTOS.getTitleFilter());
        Assertions.assertEquals(UPDATED, boardStateDTOS.getSortingType());
        Assertions.assertEquals(DESCENDING, boardStateDTOS.getSortingDirection());
    }

    @Test
    void shouldUpdate() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<Boolean> blockingBoolean = new ArrayBlockingQueue<>(1);
        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe("/user/queue/boardState/updated",
                                        getSimpleFrameHandlerForSubscription(Boolean.class, blockingBoolean));
                                session.send(String.format("/app/boardState/%d/update", board1.getId()), updatedBoardStateDTO);
                            }
                        }).get(1, SECONDS);


        Boolean isUpdated = blockingBoolean.poll(1, SECONDS);
        assertThat(isUpdated).isNotNull().isTrue();
    }


    @Test
    void shouldNotUpdateButThrow() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<Boolean> blockingBoolean = new ArrayBlockingQueue<>(1);
        BlockingQueue<ExceptionDto> blockingQueueForError = new ArrayBlockingQueue<>(1);
        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe("/user/queue/boardState/updated",
                                        getSimpleFrameHandlerForSubscription(Boolean.class, blockingBoolean));
                                session.subscribe("/user/queue/error",
                                        getFrameHandlerForErrorSubscription(blockingQueueForError));
                                session.send(String.format("/app/boardState/%d/update", board3.getId()), updatedBoardStateDTO);
                            }
                        }).get(1, SECONDS);


        Boolean isUpdated = blockingBoolean.poll(1, SECONDS);
        ExceptionDto error = blockingQueueForError.poll(1, SECONDS);
        assertThat(isUpdated).isNull();
        assertThat(error).isNotNull();
        assertThat(error.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());
    }


}
