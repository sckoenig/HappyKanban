package com.happykanbangroup.happykanban.userdata.facade.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import com.happykanbangroup.happykanban.userdata.common.api.exception.BoardNeedsAdminException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.dto.MemberDTO;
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
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.*;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class BoardAccessFacadeImplTest extends AbstractWebsocketSetup {
    private WebSocketStompClient webSocketStompClient;
    private WebSocketStompClient webSocketStompClient2;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountRepository accountRepository;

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
    StompHeaders connectionHeader;
    StompHeaders connectionHeader2;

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
        access2 = boardAccessRepository.save(new BoardAccess(account3, board1, VIEWER, null));
    }

    StompFrameHandler getFrameHandlerForMemberDTO(BlockingQueue<List<MemberDTO>> queue) {
        return new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return List.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                ObjectMapper mapper = new ObjectMapper();
                @SuppressWarnings("unchecked")
                List<MemberDTO> data = ((List<LinkedHashMap<String, Object>>) payload).stream().map(memberDTO ->
                        mapper.convertValue(memberDTO, MemberDTO.class)
                ).toList();
                queue.add(data);
            }
        };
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
        if (session2 != null) {
            session2.disconnect();
            session2 = null;
        }
        boardAccessRepository.deleteAll();
        accountRepository.deleteAll();
        boardRepository.deleteAll();
    }

    @Test
    void inviteUser() throws InterruptedException, ExecutionException, TimeoutException {
        BlockingQueue<List<Board>> blockingQueueBoards = new ArrayBlockingQueue<>(1);
        BlockingQueue<List<MemberDTO>> blockingQueueMemberDTOs = new ArrayBlockingQueue<>(1);
        session2 = webSocketStompClient2
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader2, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe(String.format("/topic/privateForUser/%s/boards/all", account2.getId()), getFrameHandlerForBoardSubscription(blockingQueueBoards));
                            }
                        }).get(1, SECONDS);

        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe(String.format("/topic/privateForBoard/%s/members/all", board1.getId()), getFrameHandlerForMemberDTO(blockingQueueMemberDTOs));
                                session.send(String.format("/app/members/%s/invite/%s", board1.getId(), account2.getEmail()), VIEWER);
                            }
                        }).get(1, SECONDS);

        List<Board> boardList = blockingQueueBoards.poll(1, SECONDS);
        List<MemberDTO> memberDTOList = blockingQueueMemberDTOs.poll(1, SECONDS);
        assertThat(boardList).isNotNull().isNotEmpty();
        assertThat(memberDTOList).isNotNull().isNotEmpty();
        assertThat(memberDTOList).isNotNull();
        assertEquals(board1, boardList.get(0));
        assertEquals(3, memberDTOList.size());
    }

    @Test
    void getMembersOfBoard() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<List<MemberDTO>> blockingQueueMemberDTOs = new ArrayBlockingQueue<>(1);

        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe(String.format("/topic/privateForBoard/%s/members/all", board1.getId()), getFrameHandlerForMemberDTO(blockingQueueMemberDTOs));
                                session.send(String.format("/app/members/%s/get", board1.getId()), "");
                            }
                        }).get(1, SECONDS);

        List<MemberDTO> memberDTOS = blockingQueueMemberDTOs.poll(1, SECONDS);
        assertThat(memberDTOS).isNotNull().isNotEmpty();
        assertEquals(2, memberDTOS.size());
    }

    @Test
    void changeRoleOfUser() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<List<MemberDTO>> blockingQueueMemberDTOs = new ArrayBlockingQueue<>(1);

        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe(String.format("/topic/privateForBoard/%s/members/all", board1.getId()), getFrameHandlerForMemberDTO(blockingQueueMemberDTOs));
                                session.send(String.format("/app/members/%s/changeRole/%s", board1.getId(), account3.getId()), WRITER);
                            }
                        }).get(1, SECONDS);

        List<MemberDTO> memberDTOS = blockingQueueMemberDTOs.poll(1, SECONDS);
        assertThat(memberDTOS).isNotNull().isNotEmpty();
        assertEquals(2, memberDTOS.size());
        assertTrue(memberDTOS
                .stream()
                .anyMatch(memberDTO -> memberDTO.getRole().equals(WRITER) && memberDTO.getAccount().getId().equals(account3.getId())));
    }

    @Test
    void removeUserFromBoard() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<List<MemberDTO>> blockingQueueMemberDTOs = new ArrayBlockingQueue<>(1);

        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe(String.format("/topic/privateForBoard/%s/members/all", board1.getId()), getFrameHandlerForMemberDTO(blockingQueueMemberDTOs));
                                session.send(String.format("/app/members/%s/remove", board1.getId()), account3.getId());
                            }
                        }).get(1, SECONDS);

        List<MemberDTO> memberDTOS = blockingQueueMemberDTOs.poll(1, SECONDS);
        assertThat(memberDTOS).isNotNull().isNotEmpty();
        assertEquals(1, memberDTOS.size());
    }

    @Test
    void leaveBoard() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<List<MemberDTO>> blockingQueueMemberDTOs = new ArrayBlockingQueue<>(1);

        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe(String.format("/topic/privateForBoard/%s/members/all", board1.getId()), getFrameHandlerForMemberDTO(blockingQueueMemberDTOs));
                                session.send(String.format("/app/members/%s/leave", board1.getId()), account3.getId());
                            }
                        }).get(1, SECONDS);

        List<MemberDTO> memberDTOS = blockingQueueMemberDTOs.poll(1, SECONDS);
        assertThat(memberDTOS).isNotNull().isNotEmpty();
        assertEquals(1, memberDTOS.size());
        assertEquals(memberDTOS.get(0).getAccount().getId(), account3.getId());
        assertEquals(memberDTOS.get(0).getRole(), ADMIN);
    }

    @Test
    void shouldLeaveBoardThrowExceptionIfAdminLeavesAndNoNewAdmin() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<ExceptionDto> blockingQueueExceptionDTOs = new ArrayBlockingQueue<>(1);

        session = webSocketStompClient
                .connect(getConnectionUrl(port),
                        getHandshakeHeaders(), connectionHeader, new StompSessionHandlerAdapter() {
                            @Override
                            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                                session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(blockingQueueExceptionDTOs));
                                session.send(String.format("/app/members/%s/leave", board1.getId()), "");
                            }
                        }).get(1, SECONDS);

        ExceptionDto exceptionDto = blockingQueueExceptionDTOs.poll(1, SECONDS);
        assertNotNull(exceptionDto);
        assertEquals(BoardNeedsAdminException.class.getName(), exceptionDto.getExceptionClass());
    }
}