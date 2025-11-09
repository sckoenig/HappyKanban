package com.happykanbangroup.happykanban.carddata.dataaccess.api.entity;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.MalformedColorException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.LabelRepository;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.carddata.CardWithIds;
import com.happykanbangroup.happykanban.carddata.facade.api.CardManagementFacade;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Color;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;


public class CardEntityTest extends AbstractWebsocketSetup {


  @Autowired
  private PasswordEncoder passwordEncoder;
  @Autowired
  private AccountRepository accountRepository;
  @Autowired
  private CardRepository cardRepository;
  @Autowired
  private LabelRepository labelRepository;
  @Autowired
  private BoardRepository boardRepository;
  @Autowired
  private ColumnRepository columnRepository;
  @Autowired
  private BoardAccessRepository boardAccessRepository;
  private Board board1;
  private Card card1;
  private Label label1;
  private Label label2;
  private Column col1;
  private Account account;
  private WebSocketStompClient client;
  private BlockingQueue<List<CardWithIds>> results;


  @BeforeEach
  void setup() throws MalformedColorException {
    board1 = boardRepository.save(new Board("Name"));
    client = setupLoggedInWebsocket(passwordEncoder, accountRepository);
    account = getSessionAccount();
    boardAccessRepository.save(new BoardAccess(account, board1, Role.ADMIN, null));
    col1 = columnRepository.save(new Column("Test", 0, board1));
    label1 = labelRepository.save(new Label("Blue", new Color("#4287f5"), board1));
    label2 = labelRepository.save(new Label("Red", new Color("#f54242"), board1));
    card1 = cardRepository.save(new Card("Test", "", LocalDateTime.now(),
            LocalDateTime.now(), 1, 2, null, col1, Set.of(label1, label2)));
  }

  @AfterEach
  void tearDown(){
    cardRepository.deleteAll();
    labelRepository.deleteAll();
    columnRepository.deleteAll();
    boardAccessRepository.deleteAll();
    boardRepository.deleteAll();
    accountRepository.deleteAll();
  }

  @Test
  void loadsFullListOfLabelsButSendIDsTest() throws ExecutionException, InterruptedException, TimeoutException {
    List<Card> card = cardRepository.findCardsByColumnId(col1.getId());
    Assertions.assertDoesNotThrow(() -> {
      assertThat(card.get(0).getAssignedLabels()).containsExactlyInAnyOrder(label1, label2);
    });
    results = new ArrayBlockingQueue<>(1);
    client.connect(getConnectionUrl(port), getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
      @Override
      public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe(
                String.format(CardManagementFacade.COLUMN_SUBSCRIPTION_DESTINATION_TEMPLATE, board1.getId(), col1.getId()),
                getSimpleFrameHandlerForListSubscription(CardWithIds.class, results));
        session.send("/app/cards/getAll", col1.getId());
      }
    }).get(5, SECONDS);
    List<CardWithIds> result = results.poll(5, SECONDS);
    assertThat(result).isNotNull().hasSize(1);
    assertThat(result.get(0).getAssignedLabels()).containsExactlyInAnyOrder(label1.getId(), label2.getId());
  }
}
