package com.happykanbangroup.happykanban.boarddata.facade.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.*;

import static com.happykanbangroup.happykanban.boarddata.facade.api.BoardFacade.BOARD_SUBSCRIPTION_DESTINATION_TEMPLATE;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;


class BoardFacadeImplTest extends AbstractWebsocketSetup {

  private WebSocketStompClient webSocketStompClient;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private AccountRepository accountRepository;

  @Autowired
  private BoardAccessRepository boardAccessRepository;

  @Autowired
  private BoardRepository boardRepository;

  @Autowired
  private BoardManagementUseCase boardManagementUseCase;

  private StompSession session;

  private Board existingBoard;

  private Board existingBoardNotOwnedByUser;

  private Account otherAccount;

  @BeforeEach
  public void setup() {
    webSocketStompClient = setupLoggedInWebsocket(passwordEncoder, accountRepository);
    existingBoard = boardManagementUseCase.createBoard("Test", getSessionAccount().getId());
    otherAccount = accountRepository.save(new Account("other@mail.de", "First",
            "Name", "password", "http://img"));
    existingBoardNotOwnedByUser = boardManagementUseCase.createBoard("Other",
            otherAccount.getId());
  }

  StompFrameHandler getFrameHandlerForBoardSubscription(BlockingQueue<List<Board>> queue) {
    return new StompFrameHandler() {
      @Override
      public Type getPayloadType(StompHeaders headers) {
        return List.class;
      }

      @Override
      public void handleFrame(StompHeaders headers, Object payload) {
        ObjectMapper mapper = new ObjectMapper();
        @SuppressWarnings("unchecked")
        List<Board> data = ((List<LinkedHashMap<String, Object>>) payload).stream().map(board ->
                mapper.convertValue(board, Board.class)
        ).toList();
        queue.add(data);
      }
    };
  }

  @AfterEach
  public void tearDown() {
    if (session != null) {
      session.disconnect();
      session = null;
    }
    boardAccessRepository.deleteAll();
    accountRepository.deleteAll();
    boardRepository.deleteAll();
  }

  @Test
  void createBoard() throws InterruptedException, ExecutionException, TimeoutException {
    BlockingQueue<List<Board>> blockingQueue = new ArrayBlockingQueue<>(1);
    String boardName = "TestBoard";
    session = webSocketStompClient
            .connect(getConnectionUrl(port),
                    getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
                      @Override
                      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe(String.format(BOARD_SUBSCRIPTION_DESTINATION_TEMPLATE,
                                getSessionAccount().getId()), getFrameHandlerForBoardSubscription(blockingQueue));
                        session.send("/app/boards/create", boardName);
                      }
                    }).get(1, SECONDS);
    List<Board> boardList = blockingQueue.poll(1, SECONDS);
    assertThat(boardList).isNotNull();
    assertThat(boardList).hasSize(2);
    List<String> boardNames = boardList.stream().map(Board::getTitle).toList();
    assertThat(boardNames).containsExactlyInAnyOrder(existingBoard.getTitle(), boardName);
  }

  @Test
  void getBoardsForUser() throws ExecutionException, InterruptedException, TimeoutException {
    BlockingQueue<List<Board>> blockingQueue = new ArrayBlockingQueue<>(1);
    session = webSocketStompClient
            .connect(getConnectionUrl(port),
                    getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
                      @Override
                      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe(String.format(BOARD_SUBSCRIPTION_DESTINATION_TEMPLATE,
                                getSessionAccount().getId()), getFrameHandlerForBoardSubscription(blockingQueue));
                        session.send("/app/boards/getAll", "");
                      }
                    }).get(1, SECONDS);
    List<Board> boardList = blockingQueue.poll(1, SECONDS);
    assertThat(boardList).isNotNull();
    assertThat(boardList).hasSize(1);
    assertThat(boardList.get(0)).isEqualTo(existingBoard);
  }

  @Test
  void deleteBoard() throws ExecutionException, InterruptedException, TimeoutException {
    BlockingQueue<List<Board>> blockingQueue = new ArrayBlockingQueue<>(1);
    session = webSocketStompClient
            .connect(getConnectionUrl(port),
                    getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
                      @Override
                      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe(String.format(BOARD_SUBSCRIPTION_DESTINATION_TEMPLATE,
                                getSessionAccount().getId()), getFrameHandlerForBoardSubscription(blockingQueue));
                        session.send("/app/boards/delete", existingBoard.getId());
                      }
                    }).get(1, SECONDS);
    List<Board> boardList = blockingQueue.poll(1, SECONDS);
    assertThat(boardList).isNotNull();
    assertThat(boardList).hasSize(0);
    assertThat(boardRepository.findById(existingBoardNotOwnedByUser.getId())).isPresent();
    assertThat(boardRepository.findById(existingBoard.getId())).isNotPresent();
  }

  @Test
  void updateBoard() throws ExecutionException, InterruptedException, TimeoutException {
    String newName = "new";
    Board board = new Board(newName);
    board.setId(existingBoard.getId());
    BlockingQueue<List<Board>> blockingQueue = new ArrayBlockingQueue<>(1);
    session = webSocketStompClient
            .connect(getConnectionUrl(port),
                    getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
                      @Override
                      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe(String.format(BOARD_SUBSCRIPTION_DESTINATION_TEMPLATE,
                                getSessionAccount().getId()), getFrameHandlerForBoardSubscription(blockingQueue));
                        session.send("/app/boards/update", board);
                      }
                    }).get(1, SECONDS);

    List<Board> boardList = blockingQueue.poll(1, SECONDS);
    assertThat(boardList).isNotNull();
    assertThat(boardList).hasSize(1);
    assertThat(boardList.get(0).getTitle()).isEqualTo(newName);
  }
}