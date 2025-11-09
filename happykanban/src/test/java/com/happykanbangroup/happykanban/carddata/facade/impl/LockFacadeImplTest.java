package com.happykanbangroup.happykanban.carddata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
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
import com.happykanbangroup.happykanban.carddata.dto.LockDTO;
import com.happykanbangroup.happykanban.carddata.logic.api.CardManagementUseCase;
import com.happykanbangroup.happykanban.carddata.logic.api.LockUseCase;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

public class LockFacadeImplTest extends AbstractWebsocketSetup {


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
    LockUseCase lockUseCase;

    @Autowired
    CardManagementUseCase cardManagementUseCase;

    @Autowired
    ColumnFacade columnFacade;

    Board board;
    Column column1;
    Column column2;

    Card card1Column1;
    Card card2Column1;
    Card card1Column2;

    BlockingQueue<LockDTO> results;
    LocalDateTime fixedCreatedDate;

    @BeforeEach
    void setUp() throws BoardNotFoundException {

        fixedCreatedDate = LocalDateTime.of(2015, 10, 10, 10, 12);

        clientWebsocket = setupLoggedInWebsocket(passwordEncoder, accountRepository);
        board = boardManagementUseCase.createBoard("Session_Board1", getSessionAccount().getId());
        column1 = columnManagementUseCase.createColumn("COLUMN_1", board.getId());
        column2 = columnManagementUseCase.createColumn("COLUMN_2", board.getId());


        card1Column1 = new Card("card1 in column 1", "card1_desc", fixedCreatedDate, fixedCreatedDate,
                0,0, null, column1, new HashSet<>());
        card2Column1 = new Card("card2 in column 1", "card2_desc", fixedCreatedDate, fixedCreatedDate,
                0,0, null, column1, new HashSet<>());
        card1Column2 = new Card("card1 in column 2", "card3_desc", fixedCreatedDate, fixedCreatedDate,
                0,0, null, column2, new HashSet<>());

        cardRepository.save(card1Column1);
        cardRepository.save(card2Column1);
        cardRepository.save(card1Column2);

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

    StompFrameHandler getFrameHandlerForSubscription(BlockingQueue<LockDTO> queue) {
        return new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return LockDTO.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                LockDTO data = (LockDTO) payload;
                queue.add(data);
            }
        };
    }

    @Test
    void lockCard_Success() throws ExecutionException, InterruptedException, TimeoutException {

        Long cardToBeLocked = card1Column1.getId();

        results = new ArrayBlockingQueue<>(1);
        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/lockstatus", getFrameHandlerForSubscription(results));
                session.send("/app/lock", cardToBeLocked);
            }
        }).get(5, SECONDS);

        LockDTO lock = results.poll(5, SECONDS);
        System.out.println(lock);
        assertThat(lock).isNotNull();
        assertThat(lock.getCardID()).isEqualTo(cardToBeLocked);
        assertThat(lock.isSuccessful()).isTrue();
    }

    @Test
    void lockCard_fail() throws ExecutionException, InterruptedException, TimeoutException {

        cardLockRepository.save(new CardLock(card1Column1, "sessionIDFromOtherUser"));

        Long cardToBeLocked = card1Column1.getId();

        results = new ArrayBlockingQueue<>(1);
        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/lockstatus", getFrameHandlerForSubscription(results));
                session.send("/app/lock", cardToBeLocked);
            }
        }).get(5, SECONDS);

        LockDTO lock = results.poll(5, SECONDS);
        assertThat(lock).isNotNull();
        assertThat(lock.getCardID()).isEqualTo(cardToBeLocked);
        assertThat(lock.isSuccessful()).isFalse();
    }

    @Test
    void unlockCard_success() throws InterruptedException, ExecutionException, TimeoutException {

        Long cardToBeUnlocked = card1Column1.getId();

        results = new ArrayBlockingQueue<>(1);
        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {

                session.send("/app/lock", cardToBeUnlocked);
                session.subscribe("/user/queue/lockstatus", getFrameHandlerForSubscription(results));
                session.send("/app/unlock", cardToBeUnlocked);
            }
        }).get(5, SECONDS);

        LockDTO lock = results.poll(5, SECONDS);
        assertThat(lock).isNotNull();
        assertThat(lock.getCardID()).isEqualTo(cardToBeUnlocked);
        assertThat(lock.isSuccessful()).isTrue();

    }

    @Test
    void unlockCard_fail() throws InterruptedException, ExecutionException, TimeoutException {

        Long cardToBeUnlocked = card1Column1.getId();
        cardLockRepository.save(new CardLock(card1Column1, "sessionIDFromOtherUser")); //another user holds the lock

        BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);
        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {session.send("/app/lockCard", cardToBeUnlocked);
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                session.send("/app/unlock", cardToBeUnlocked);
            }
        }).get(5, SECONDS);

        ExceptionDto exc = result.poll(5, SECONDS);
        assertThat(exc).isNotNull();
        assertThat(exc.getExceptionClass()).isEqualTo(CardLockNotAcquiredException.class.getName());
        assertThat(cardLockRepository.findAll()).hasSize(1);
    }


}
