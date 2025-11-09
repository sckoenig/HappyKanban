package com.happykanbangroup.happykanban.boarddata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.MalformedColorException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.LabelRepository;
import com.happykanbangroup.happykanban.boarddata.dto.LabelDTO;
import com.happykanbangroup.happykanban.boarddata.facade.api.*;
import com.happykanbangroup.happykanban.carddata.dto.CardDTO;
import com.happykanbangroup.happykanban.carddata.CardWithIds;
import com.happykanbangroup.happykanban.carddata.facade.api.CardManagementFacade;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Color;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static com.happykanbangroup.happykanban.boarddata.facade.api.BoardFacade.BOARD_SUBSCRIPTION_DESTINATION_TEMPLATE;
import static com.happykanbangroup.happykanban.boarddata.facade.api.LabelFacade.LABEL_SUBSCRIPTION_DESTINATION_TEMPLATE;
import static com.happykanbangroup.happykanban.carddata.facade.api.CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE;
import static java.lang.Thread.sleep;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

public class LabelFacadeImplTest extends AbstractWebsocketSetup {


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
    BoardManagementUseCase boardManagementUseCase;
    @Autowired
    LabelRepository labelRepository;
    @Autowired
    CardRepository cardRepository;

    @Autowired
    LabelFacade labelFacade;
    @Autowired
    BoardFacade boardFacade;

    Account sessionUser;
    Board board;
    Column column;
    Card card1;
    Card card2;
    Label label1;
    Label label2;
    Label label3;

    LocalDateTime fixedDate;

    BlockingQueue<List<Label>> results;

    @BeforeEach
    void setUp() throws MalformedColorException {

        results = new ArrayBlockingQueue<>(1);

        clientWebsocket = setupLoggedInWebsocket(passwordEncoder, accountRepository);
        sessionUser = getSessionAccount();

        fixedDate = LocalDateTime.of(2015, 10, 10, 10, 12);

        board = boardManagementUseCase.createBoard("BOARD", sessionUser.getId());

        column = columnRepository.save(new Column("SomeColumn", 0, board));

        label1 = labelRepository.save(new Label("Label1", new Color("#303030"), board));
        label2 = labelRepository.save(new Label("Label2", new Color("#405060"), board));
        label3 = labelRepository.save(new Label("Label3", new Color("#808080"), board));

        card1 = cardRepository.save(new Card("card1", "description_card1", fixedDate, fixedDate, 0, 0,
                null, column, new HashSet<>(List.of(label1, label3))));
        card2 = cardRepository.save(new Card("card2", "description_card2", fixedDate, fixedDate, 0, 0,
                null, column, new HashSet<>(List.of(label2, label3))));
    }
    @AfterEach
    public void tearDown() {
        if (session != null) {
            session.disconnect();
            session = null;
        }
        cardRepository.deleteAll();
        labelRepository.deleteAll();
        boardAccessRepository.deleteAll();
        columnRepository.deleteAll();
        boardRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void getAllLabelsForBoard_On_Subscribe_Success() throws ExecutionException, InterruptedException, TimeoutException {
        Long boardId = board.getId();
        List<Label> l = labelRepository.findAll();
        System.out.println(l);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {

                session.subscribe(String.format(LABEL_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId), getSimpleFrameHandlerForListSubscription(Label.class, results));
                session.send("/app/labels/getAll", boardId);

            }
        }).get(5, SECONDS);

        List<Label> allLabelsFromBoard = results.poll(5, SECONDS);
        assertThat(allLabelsFromBoard).isNotNull();
        assertThat(allLabelsFromBoard).hasSize(3);
        assertThat(allLabelsFromBoard).containsExactly(label1, label2, label3);

    }

    @Test
    void createLabel_Success() throws ExecutionException, InterruptedException, TimeoutException {
        Long boardId = board.getId();

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {

                session.subscribe(String.format(LABEL_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId), getSimpleFrameHandlerForListSubscription(Label.class, results));
                LabelDTO newLabel = new LabelDTO(null, "newLabel", "#000000", boardId);
                session.send("/app/labels/create", newLabel);

            }
        }).get(5, SECONDS);

        List<Label> allLabelsForBoard = results.poll(5, SECONDS);
        assertThat(allLabelsForBoard).isNotNull();
        assertThat(allLabelsForBoard).hasSize(4);
        assertThat(allLabelsForBoard.stream().map(Label::getName)).containsExactlyInAnyOrder("Label1", "Label2", "Label3", "newLabel");
    }

    @Test
    void updateLabel_Success() throws ExecutionException, InterruptedException, TimeoutException {
        Long boardId = board.getId();
        String newLabelName = "NEW_NAME";

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {

                session.subscribe(String.format(LABEL_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId), getSimpleFrameHandlerForListSubscription(Label.class, results));
                LabelDTO updatedLabel = new LabelDTO(label1.getId(), newLabelName, label1.getColor().getHexCode(), boardId);
                session.send("/app/labels/update", updatedLabel);

            }
        }).get(5, SECONDS);

        List<Label> allLabelsForBoard = results.poll(5, SECONDS);
        assertThat(allLabelsForBoard).isNotNull();
        assertThat(allLabelsForBoard).hasSize(3);
        assertThat(allLabelsForBoard.stream().map(Label::getName)).containsExactlyInAnyOrder("Label3", "Label2", newLabelName);
    }

    @Test
    void deleteLabel_Success() throws ExecutionException, InterruptedException, TimeoutException {
        Long boardId = board.getId();
        Long deleteLabelId = label3.getId();
        Long columnId = column.getId();
        BlockingQueue<List<Card>> cardResults = new ArrayBlockingQueue<>(1);
        BlockingQueue<List<Card>> shouldBeEmpty = new ArrayBlockingQueue<>(1);

        Column secondColumn = columnRepository.save(new Column("AnotherColumn", 1, board));
        cardRepository.save(new Card("card3", "description_card3", fixedDate, fixedDate, 0, 0,
                null, secondColumn, new HashSet<>(List.of(label1, label2))));

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe(String.format(LABEL_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId), getSimpleFrameHandlerForListSubscription(Label.class, results));
                session.subscribe(String.format(COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId, columnId), getSimpleFrameHandlerForListSubscription(Card.class, cardResults));
                session.subscribe(String.format(COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId, secondColumn.getId()), getSimpleFrameHandlerForListSubscription(Card.class, shouldBeEmpty));

                session.send("/app/labels/delete", deleteLabelId);
            }
        }).get(5, SECONDS);

        List<Label> allLabelsForBoard = results.poll(5, SECONDS);
        assertThat(allLabelsForBoard).hasSize(2);
        assertThat(allLabelsForBoard).containsExactlyInAnyOrder(label1, label2);

        List<Card> allCardsForColumn = cardResults.poll(5, SECONDS);
        assertThat(allCardsForColumn).isNotNull();
        assertThat(allCardsForColumn).containsExactlyInAnyOrder(card1, card2);

        List<Card> allCardsForSecondColumn = shouldBeEmpty.poll(1, SECONDS);
        assertThat(allCardsForSecondColumn).isNull();

    }

    @Test
    void deleteBoardWithLabels() throws InterruptedException, ExecutionException, TimeoutException {

        BlockingQueue<List<Board>> blockingQueue = new ArrayBlockingQueue<>(1);
        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe(String.format(BOARD_SUBSCRIPTION_DESTINATION_TEMPLATE,
                                        getSessionAccount().getId()), getSimpleFrameHandlerForListSubscription(Board.class, blockingQueue));
                                session.send("/app/boards/delete", board.getId());
                            }
                        }).get(1, SECONDS);
        List<Board> boardList = blockingQueue.poll(1, SECONDS);
        assertThat(boardList).isNotNull();
        assertThat(boardList).hasSize(0);
        assertThat(boardRepository.findById(board.getId())).isNotPresent();
        assertThat(labelRepository.findLabelsByBoardId(board.getId())).isEmpty();
    }

    @Test
    void updateCardWithLabels() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<List<CardWithIds>> cardResults = new ArrayBlockingQueue<>(1);

        Long boardId = board.getId();
        Long columnId = card1.getColumn().getId();

        Set<Long> newLabels = new HashSet<>(List.of(label1.getId(), label2.getId()));
        CardDTO updateCard = new CardDTO(card1.getTitle(), card1.getDescription(),
                2, 30, card1.getColumn().getId(), card1.getId(),
                null, newLabels);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId, columnId),
                        getSimpleFrameHandlerForListSubscription(CardWithIds.class, cardResults));

                session.send("/app/lock", card1.getId()); //obtaining lock for card

                try {
                    sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                session.send("/app/cards/update", updateCard);
            }
        }).get(5, SECONDS);

        List<CardWithIds> allCardsForColumn = cardResults.poll(5, SECONDS);
        assertThat(allCardsForColumn).isNotNull().hasSize(2);
        assertThat(allCardsForColumn.stream().filter(e -> e.getId().equals(card1.getId())).
                map(CardWithIds::getAssignedLabels)).containsExactlyInAnyOrder(newLabels);

        Optional<Card> loadedCard1 = cardRepository.findById(card1.getId());
        assertThat(loadedCard1).isPresent();
        assertThat(loadedCard1.get().getAssignedLabels()).containsExactlyInAnyOrder(label1, label2);
    }

    @Test
    void deleteCardWithLabels() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<List<CardWithIds>> cardResults = new ArrayBlockingQueue<>(1);

        Long boardId = board.getId();
        Long columnId = card1.getColumn().getId();

        Long deleteCardId = card2.getId();

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe(String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId, columnId),
                        getSimpleFrameHandlerForListSubscription(CardWithIds.class, cardResults));

                session.send("/app/lock", deleteCardId); //obtaining lock for card

                try {
                    sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                session.send("/app/cards/delete", deleteCardId);
            }
        }).get(5, SECONDS);

        List<CardWithIds> allCardsForColumn = cardResults.poll(5, SECONDS);
        System.out.println(allCardsForColumn);
        assertThat(allCardsForColumn).isNotNull();
        assertThat(allCardsForColumn.get(0).getAssignedLabels()).containsExactly(label1.getId(), label3.getId());
    }

    @Test
    void errorsGetSent() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<ExceptionDto> excResult = new ArrayBlockingQueue<>(1);
        Long boardId = board.getId();
        String malformedColor = "#1100111";
        LabelDTO malformedLabel = new LabelDTO(null, "label", malformedColor, boardId);

        session = clientWebsocket.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(excResult));

                session.send("/app/labels/update", malformedLabel);
            }
        }).get(5, SECONDS);
        ExceptionDto exceptionDto = excResult.poll(5, SECONDS);
        assertThat(exceptionDto).isNotNull();
        assertThat(exceptionDto.getExceptionClass()).isEqualTo(MalformedColorException.class.getName());
    }



}
