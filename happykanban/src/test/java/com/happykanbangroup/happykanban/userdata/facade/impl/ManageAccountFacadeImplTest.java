package com.happykanbangroup.happykanban.userdata.facade.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.general.facade.api.AbstractWebsocketSetup;
import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import com.happykanbangroup.happykanban.userdata.common.api.exception.UserAlreadyExistException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.PasswordResetRequest;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.PasswordResetRequestRepository;
import com.happykanbangroup.happykanban.userdata.dto.MemberDTO;
import com.happykanbangroup.happykanban.userdata.dto.PasswordDTO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

class ManageAccountFacadeImplTest extends AbstractWebsocketSetup {

    private WebSocketStompClient webSocketStompClient;
    private WebSocketStompClient webSocketStompClient2;
    StompHeaders connectionHeader;
    StompHeaders connectionHeader2;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private BoardRepository boardRepository;
    @Autowired
    private BoardAccessRepository boardAccessRepository;


    @Autowired
    PasswordResetRequestRepository passwordResetRequestRepository;

    private StompSession session;
    private StompSession session2;
    private Account sessionAccount;
    private Account otherUser;

    private static final String EMAIL_OTHER_USER = "other@example.com";

    private final String RAW_PASSWORD = getPassword();
    private final String NEW_PASSWORD = "NEW_PASSWORD";

    @BeforeEach
    public void setup() {
        webSocketStompClient = setupLoggedInWebsocket(passwordEncoder, accountRepository);
        connectionHeader = getConnectionHeader();
        sessionAccount = getSessionAccount();

        otherUser = accountRepository.save(new Account(EMAIL_OTHER_USER, "First",
                "Name", passwordEncoder.encode("password"), "picture"));

        webSocketStompClient2 = createClientForExistingAccount(otherUser.getEmail(), "password");
        connectionHeader2 = getConnectionHeader();

    }


    StompFrameHandler getFrameHandlerForAccountSubscription(BlockingQueue<Account> queue) {
        return new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Account.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                Account data = (Account) payload;
                queue.add(data);
            }
        };
    }

    StompFrameHandler getFrameHandlerForPasswordUpdateSubscription(BlockingQueue<Boolean> queue) {
        return new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Boolean.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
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
        if (session2 != null) {
            session2.disconnect();
            session2 = null;
        }
        boardAccessRepository.deleteAll();
        boardRepository.deleteAll();
        passwordResetRequestRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void updateAccount_success() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<Account> result = new ArrayBlockingQueue<>(1);

        String oldEmail = sessionAccount.getEmail();
        String newEmail = "newemail@example.com";
        sessionAccount.setEmail(newEmail);
        sessionAccount.setPassword(RAW_PASSWORD);

        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), connectionHeader,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe("/user/queue/updatedAccount", getFrameHandlerForAccountSubscription(result));
                        session.send("/app/updateAccount", sessionAccount);
                    }
                }).get(1, SECONDS);

        Account updatedAccount = result.poll(1, SECONDS);
        assertThat(updatedAccount).isNotNull();
        assertThat(updatedAccount.getId()).isEqualTo(sessionAccount.getId());
        assertThat(updatedAccount.getEmail()).isNotEqualTo(oldEmail);
        assertThat(updatedAccount.getPassword()).isBlank();

        Optional<Account> loadedAccount = accountRepository.findById(sessionAccount.getId());
        assertThat(loadedAccount).isPresent();
        assertThat(passwordEncoder.matches(sessionAccount.getPassword(), loadedAccount.get().getPassword())).isTrue();
        Optional<Account> shouldBeEmpty = accountRepository.findAccountByEmail(oldEmail);
        assertThat(shouldBeEmpty).isEmpty();
    }

    @Test
    void updateAccount_OtherMemberGetUpdatedMemberList() throws ExecutionException, InterruptedException, TimeoutException {

        BlockingQueue<List<MemberDTO>> resultMembers = new ArrayBlockingQueue<>(1);
        BlockingQueue<Account> resultAccount = new ArrayBlockingQueue<>(1);

        Board board1 = boardRepository.save(new Board("own"));
        boardAccessRepository.save(new BoardAccess(otherUser, board1, ADMIN, null));
        boardAccessRepository.save(new BoardAccess(sessionAccount, board1, ADMIN, null));

        String newEmail = "newemail@example.com";
        sessionAccount.setEmail(newEmail);
        sessionAccount.setPassword(RAW_PASSWORD);

        //should get members
        session2 = webSocketStompClient2.connect(getConnectionUrl(port),
                getHandshakeHeaders(), connectionHeader2, new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe(String.format("/topic/privateForBoard/%s/members/all", board1.getId()), getFrameHandlerForMemberDTO(resultMembers));
                    }
                }).get(1, SECONDS);


        //updates Account
        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), connectionHeader,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe("/user/queue/updatedAccount", getFrameHandlerForAccountSubscription(resultAccount));
                        session.send("/app/updateAccount", sessionAccount);
                    }
                }).get(1, SECONDS);

        Account updatedAccount = resultAccount.poll(1, SECONDS);
        List<MemberDTO> members = resultMembers.poll(1, SECONDS);
        assertThat(updatedAccount).isNotNull();
        assertThat(updatedAccount.getId()).isEqualTo(sessionAccount.getId());
        assertThat(updatedAccount.getEmail()).isEqualTo(newEmail);
        assertThat(updatedAccount.getPassword()).isBlank();
        assertThat(members).isNotNull();
        assertThat(members).hasSize(2);
        assertThat(members.stream().map(dto -> dto.getAccount().getEmail()).toList()).containsExactlyInAnyOrder(newEmail, EMAIL_OTHER_USER);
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

    @Test
    void updateAccount_AccessDenied() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);

        String oldEmail = sessionAccount.getEmail();
        String newEmail = "newemail@example.com";
        sessionAccount.setEmail(newEmail);
        sessionAccount.setPassword("WRONG_PASSWORD");

        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), connectionHeader,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                        session.send("/app/updateAccount", sessionAccount);
                    }
                }).get(1, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertThat(exc).isNotNull();
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        //Account data has not changed
        Optional<Account> loadedAccount = accountRepository.findAccountByEmail(oldEmail);
        assertThat(loadedAccount).isPresent();
        assertThat(passwordEncoder.matches(RAW_PASSWORD, loadedAccount.get().getPassword())).isTrue();
    }

    @Test
    void updateAccount_EmailAlreadyInUse() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);

        String oldEmail = sessionAccount.getEmail();
        sessionAccount.setEmail(EMAIL_OTHER_USER);
        sessionAccount.setPassword(RAW_PASSWORD);

        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), connectionHeader,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                        session.send("/app/updateAccount", sessionAccount);
                    }
                }).get(1, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertThat(exc).isNotNull();
        assertThat(exc.getExceptionClass()).isEqualTo(UserAlreadyExistException.class.getName());

        //Account data has not changed
        Optional<Account> loadedAccount = accountRepository.findAccountByEmail(oldEmail);
        assertThat(loadedAccount).isPresent();
        assertThat(passwordEncoder.matches(RAW_PASSWORD, loadedAccount.get().getPassword())).isTrue();
    }

    @Test
    public void updatePassword_success() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<Boolean> result = new ArrayBlockingQueue<>(1);

        sessionAccount.setPassword(NEW_PASSWORD);
        PasswordDTO pwDto = new PasswordDTO(sessionAccount.getId(), RAW_PASSWORD, NEW_PASSWORD);

        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), connectionHeader,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe("/user/queue/updatedPassword", getFrameHandlerForPasswordUpdateSubscription(result));
                        session.send("/app/updatePassword", pwDto);
                    }
                }).get(1, SECONDS);

        Boolean shouldBeTrue = result.poll(1, SECONDS);
        assertThat(shouldBeTrue).isNotNull();
        assertThat(shouldBeTrue).isTrue();

        Optional<Account> loadedAccount = accountRepository.findById(sessionAccount.getId());
        assertThat(loadedAccount).isPresent();
        assertThat(passwordEncoder.matches(NEW_PASSWORD, loadedAccount.get().getPassword())).isTrue();
        assertThat(passwordEncoder.matches(RAW_PASSWORD, loadedAccount.get().getPassword())).isFalse();
    }


    @Test
    public void updatePassword_fail() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<Boolean> result = new ArrayBlockingQueue<>(1);

        sessionAccount.setPassword(NEW_PASSWORD);
        PasswordDTO pwDto = new PasswordDTO(sessionAccount.getId(), "WRONG_OLD_PW", NEW_PASSWORD);

        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), connectionHeader,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe("/user/queue/updatedPassword", getFrameHandlerForPasswordUpdateSubscription(result));
                        session.send("/app/updatePassword", pwDto);
                    }
                }).get(1, SECONDS);

        Boolean shouldBeFalse = result.poll(1, SECONDS);
        assertThat(shouldBeFalse).isNotNull();
        assertThat(shouldBeFalse).isFalse();

        Optional<Account> loadedAccount = accountRepository.findById(sessionAccount.getId());
        assertThat(loadedAccount).isPresent();
        assertThat(passwordEncoder.matches(RAW_PASSWORD, loadedAccount.get().getPassword())).isTrue();
    }

    @Test
    public void deleteAccount_success() throws InterruptedException, ExecutionException, TimeoutException {
        BlockingQueue<Boolean> result = new ArrayBlockingQueue<>(1);

        sessionAccount.setPassword(RAW_PASSWORD);

        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), connectionHeader,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe("/user/queue/deletedAccount", getSimpleFrameHandlerForSubscription(Boolean.class, result));
                        session.send("/app/deleteAccount", sessionAccount);
                    }
                }).get(1, SECONDS);

        Boolean success = result.poll(1, SECONDS);
        assertThat(success).isNotNull();
        assertThat(success).isTrue();

        Optional<Account> shouldBeEmpty = accountRepository.findAccountById(sessionAccount.getId());
        assertThat(shouldBeEmpty).isEmpty();
    }

    @Test
    public void deleteAccount_fail() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<Boolean> result = new ArrayBlockingQueue<>(1);
        Board board1 = boardRepository.save(new Board("own"));
        boardAccessRepository.save(new BoardAccess(sessionAccount, board1, ADMIN, null));

        sessionAccount.setPassword(RAW_PASSWORD);

        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), connectionHeader,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe("/user/queue/deletedAccount", getSimpleFrameHandlerForSubscription(Boolean.class, result));
                        session.send("/app/deleteAccount", sessionAccount);
                    }
                }).get(1, SECONDS);

        Boolean success = result.poll(1, SECONDS);
        assertThat(success).isNotNull();
        assertThat(success).isFalse();

        Optional<Account> shouldBeEmpty = accountRepository.findAccountById(sessionAccount.getId());
        assertThat(shouldBeEmpty).isPresent();
    }

    @Test
    public void deleteAccount_accessDenied() throws InterruptedException, ExecutionException, TimeoutException {

        BlockingQueue<ExceptionDto> result = new ArrayBlockingQueue<>(1);
        sessionAccount.setPassword("WRONG_PASSWORD");

        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), connectionHeader,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        session.subscribe("/user/queue/error", getFrameHandlerForErrorSubscription(result));
                        session.send("/app/deleteAccount", sessionAccount);
                    }
                }).get(1, SECONDS);

        ExceptionDto exc = result.poll(1, SECONDS);
        assertThat(exc).isNotNull();
        assertThat(exc.getExceptionClass()).isEqualTo(AccessDeniedException.class.getName());

        Optional<Account> loadedAccount = accountRepository.findAccountById(sessionAccount.getId());
        assertThat(loadedAccount).isPresent();
    }

    @Test
    public void canResetPasswordViaMail() throws ExecutionException, InterruptedException, TimeoutException {
        // We need to use an existing email address
        accountRepository.save(sessionAccount);
        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), new StompHeaders(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.send("/app/forgotPassword", sessionAccount.getEmail());
            }
        }).get(2, SECONDS);
        Thread.sleep(1000);
        Optional<PasswordResetRequest> request = passwordResetRequestRepository.findById(sessionAccount.getEmail());
        assertThat(request).isPresent();
        String key = request.get().getVerificationKey();
        BlockingQueue<Boolean> response = new ArrayBlockingQueue<>(1);
        String newPassword = "New Password1";
        session2 = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), new StompHeaders(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/passwordBeenReset",
                        getSimpleFrameHandlerForSubscription(Boolean.class, response));
                session.send(String.format("/app/resetPassword/%s/%s", sessionAccount.getEmail(),
                        key), newPassword);
            }
        }).get(2, SECONDS);
        Boolean result = response.poll(1, SECONDS);
        assertThat(result).isNotNull().isTrue();
        Optional<Account> account = accountRepository.findAccountById(sessionAccount.getId());
        assertThat(account).isPresent();
        Assertions.assertTrue(passwordEncoder.matches(newPassword, account.get().getPassword()));
    }

    @Test
    public void resetPasswordWithoutRequest_fail() throws ExecutionException, InterruptedException, TimeoutException {
        BlockingQueue<Boolean> response = new ArrayBlockingQueue<>(1);
        String newPassword = "New Password1";
        session = webSocketStompClient.connect(getConnectionUrl(port), getHandshakeHeaders(), new StompHeaders(), new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                session.subscribe("/user/queue/passwordBeenReset",
                        getSimpleFrameHandlerForSubscription(Boolean.class, response));
                session.send(String.format("/app/resetPassword/%s/%s", sessionAccount.getEmail(),
                        "any"), newPassword);
            }
        }).get(2, SECONDS);
        Boolean result = response.poll(1, SECONDS);
        Assertions.assertTrue(result == null || !result);
        Optional<Account> account = accountRepository.findAccountById(sessionAccount.getId());
        assertThat(account).isPresent();
        Assertions.assertFalse(passwordEncoder.matches(newPassword, account.get().getPassword()));
    }
}