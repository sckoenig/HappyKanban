package com.happykanbangroup.happykanban.boarddata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Mood;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.MoodRepository;
import com.happykanbangroup.happykanban.boarddata.dto.MoodDTO;
import com.happykanbangroup.happykanban.boarddata.dto.MoodRangeDTO;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoodManagementFacadeImplTest extends AbstractWebsocketSetup {

    private WebSocketStompClient webSocketStompClient;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private BoardAccessRepository boardAccessRepository;

    @Autowired
    private MoodRepository moodRepository;
    @Autowired
    private BoardRepository boardRepository;

    private StompSession session;

    Board savedBoard1;
    Mood savedMood;
    LocalDate localDate;
    List<String> comments;
    Account savedUser;
    private static final String MOOD_SUBSCRIPTION_DESTINATION_TEMPLATE= "/user/queue/mood/%s/%s";
    Mood mood2;

    @BeforeEach
    public void setup() {
        webSocketStompClient = setupLoggedInWebsocket(passwordEncoder, accountRepository);
        savedBoard1 = boardRepository.save(new Board("board1"));
        Account user = getSessionAccount();
        savedUser = accountRepository.save(user);
        boardAccessRepository.save(new BoardAccess(user, savedBoard1, Role.ADMIN, null));
        localDate = LocalDate.now();

        comments = new ArrayList<>(List.of("Comment 1", "Comment 2"));
        Mood mood = new Mood(localDate, 8, 7.00, comments, savedBoard1);
        savedMood = moodRepository.save(mood);
        mood2 = new Mood(LocalDate.parse("2020-01-01"), 8, 7.00, comments, savedBoard1);
        moodRepository.save(mood2);
    }

    StompFrameHandler getFrameHandlerForMoodSubscription(BlockingQueue<MoodRangeDTO> queue) {
        return new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return MoodRangeDTO.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                MoodRangeDTO data = (MoodRangeDTO) payload;
                queue.add(data);
            }
        };
    }

    StompFrameHandler getFrameHandlerForMoodSubscriptionBoolean(BlockingQueue<Boolean> queue) {
        return new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Boolean.class;
            }
            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                @SuppressWarnings("unchecked")
                Boolean data = (Boolean) payload;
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
        moodRepository.deleteAll();
        boardAccessRepository.deleteAll();
        boardRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void addMood() throws InterruptedException, ExecutionException, TimeoutException {
        BlockingQueue<List<MoodDTO>> blockingQueue = new ArrayBlockingQueue<>(1);
        MoodDTO mood = new MoodDTO(7, "gut", savedBoard1.getId());
        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.send("/app/mood/add", mood);
                            }
                        }).get(1, SECONDS);
        List<MoodDTO> moodDTOList = blockingQueue.poll(1, SECONDS);
        assertThat(moodDTOList).isNull();
        Optional<Mood> moodOptional = moodRepository.findByDateEqualsAndBoard_IdEquals(localDate, savedBoard1.getId());
        assertTrue(moodOptional.isPresent());
        assertEquals(3, moodOptional.get().getComments().size());
        assertEquals(7, moodOptional.get().getAverage());
        assertEquals(9, moodOptional.get().getVoteCount());
    }

    @Test
    void getAverageMood() throws InterruptedException, ExecutionException, TimeoutException {
        BlockingQueue<MoodRangeDTO> blockingQueue = new ArrayBlockingQueue<>(1);
        String boardID = savedBoard1.getId().toString();
        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe(String.format(MOOD_SUBSCRIPTION_DESTINATION_TEMPLATE,
                                        boardID, "moodData"), getFrameHandlerForMoodSubscription(blockingQueue));
                                session.send("/app/mood/" + boardID + "/get/" + "2020-01-01" + "/" + "2020-01-01", "");
                            }
                        }).get(100, SECONDS);
        MoodRangeDTO moodDTOList = blockingQueue.poll(100, SECONDS);
        assertThat(moodDTOList).isNotNull();
        assertThat(moodDTOList.getComments().stream().map(MoodRangeDTO.Comment::getText))
                .containsExactlyElementsOf(savedMood.getComments());
    }


    @Test
    void canSubmitMod() throws InterruptedException, ExecutionException, TimeoutException {
        BlockingQueue<Boolean> blockingQueue = new ArrayBlockingQueue<>(1);
        String boardID = savedBoard1.getId().toString();
        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), getConnectionHeader(), new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe(String.format(MOOD_SUBSCRIPTION_DESTINATION_TEMPLATE,
                                        boardID, "canVote"), getFrameHandlerForMoodSubscriptionBoolean(blockingQueue));
                                session.send("/app/mood/" + boardID + "/canVote", ""); //frontend
                            }
                        }).get(1, SECONDS);
        Boolean aBoolean = blockingQueue.poll(1, SECONDS); //backend frontend geschickt.
        assertThat(aBoolean).isNotNull();
        assertTrue(aBoolean);
    }


}