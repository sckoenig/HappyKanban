package com.happykanbangroup.happykanban.general.facade.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.BlockingQueue;


/**
 * Superclass that can be used to set up Websocket Connection to test a facade.
 * Always make sure to also
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class AbstractWebsocketSetup extends BaseTest {

  private static final String EMAIL = "websockettest@test.happykanban.com";
  private static final String PASSWORD = "Password1";
  private static final String WEBSOCKET_URL = "http://localhost:%d/websocket";

    @LocalServerPort
    protected Integer port;

    /**
   * Creates the url of the server
   * @param port the port of the server
   * @return the url used to connect to the server
   * @see LocalServerPort
   */
  public String getConnectionUrl(Integer port){
    return String.format(WEBSOCKET_URL, port);
  }

  private Account existingUser;

  /**
   * @return the account the log in data belongs to
   * of null if {@link #setupLoggedInWebsocket} wasn't called
   */
  public Account getSessionAccount(){
    return existingUser;
  }

  /**
   * @return the password for the account
   */
  public String getPassword(){
    return PASSWORD;
  }

  private StompHeaders connectHeaders;

  /**
   * @return the header needed to log in or null if
   * {@link #setupLoggedInWebsocket} wasn't called
   */
  public StompHeaders getConnectionHeader(){
    return connectHeaders;
  }

  /**
   * @return an instance of the default handshakeHeaders
   */
  public WebSocketHttpHeaders getHandshakeHeaders(){
    return new WebSocketHttpHeaders();
  }

  /**
   * Creates a WebSocketStompClient and an account to log in with.
   * Use {@link #getConnectionHeader()} to get the header with to log in with
   * and {@link #getSessionAccount()} to get the account associated for the login information
   * @param passwordEncoder the encoder for the password used to hash the users password
   * @param accountRepository repository used to save the user
   * @return the created webSocketStompClient that can be used to create a connection
   * @
   */
  public WebSocketStompClient setupLoggedInWebsocket(
          PasswordEncoder passwordEncoder,
          AccountRepository accountRepository
  ){
    existingUser = new Account(EMAIL, "First",
            "Name", passwordEncoder.encode(PASSWORD), "http://img");
    accountRepository.save(existingUser);
    return createClientForExistingAccount(EMAIL, PASSWORD);
  }

  /**
   * Creates a WebSocketStompClient for an existing account.
   * @param email the email of the account
   * @param password the not hashed password of the account
   * @return the created webSocketStompClient that can be used to create a connection
   * @
   */
  public WebSocketStompClient createClientForExistingAccount(String email, String password){
    WebSocketStompClient webSocketStompClient = new WebSocketStompClient(new SockJsClient(
            List.of(new WebSocketTransport(new StandardWebSocketClient()))));
    connectHeaders = new StompHeaders();
    connectHeaders.add("email", email);
    connectHeaders.add("password", password);
    ObjectMapper mapper = JsonMapper.builder().addModule(new JavaTimeModule()).build();
    MappingJackson2MessageConverter jacksonMessageConverter = new MappingJackson2MessageConverter();
    jacksonMessageConverter.setObjectMapper(mapper);
    webSocketStompClient.setMessageConverter(jacksonMessageConverter);
    return webSocketStompClient;
  }

  /**
   * Creates a simple {@link StompFrameHandler} for a ExceptionDto message
   * @param queue the {@link BlockingQueue} to insert the result into
   * @return a StompFrameHandler for error messages
   * @see #getSimpleFrameHandlerForSubscription
   */
  public StompFrameHandler getFrameHandlerForErrorSubscription(BlockingQueue<ExceptionDto> queue) {
    return getSimpleFrameHandlerForSubscription(ExceptionDto.class, queue);
  }

  /**
   * Creates a simple {@link StompFrameHandler} that simple casts the incoming payload to a given type
   * @param type the type of the expected payload
   * @param queue the {@link BlockingQueue} to insert the result to
   * @return a {@link StompFrameHandler} to handle messages of given type
   */
  public <T>StompFrameHandler getSimpleFrameHandlerForSubscription(Type type, BlockingQueue<T> queue){
    return new StompFrameHandler() {
      @Override
      public Type getPayloadType(StompHeaders headers) {
        return type;
      }

      @Override
      public void handleFrame(StompHeaders headers, Object payload) {
        @SuppressWarnings("unchecked")
        T data = (T) payload;
        queue.add(data);
      }
    };
  }

  /**
   * Creates a simple {@link StompFrameHandler} that maps the incoming payload to a list of given type
   * @param type the type of the expected payload elements
   * @param queue the {@link BlockingQueue} to insert the result to
   * @return a {@link StompFrameHandler} to handle messages of a list of given type
   */
  public <T>StompFrameHandler getSimpleFrameHandlerForListSubscription(Class<T> type, BlockingQueue<List<T>> queue) {
    return new StompFrameHandler() {
      @Override
      public Type getPayloadType(StompHeaders headers) {
        return List.class;
      }

      @Override
      public void handleFrame(StompHeaders headers, Object payload) {
        ObjectMapper mapper = JsonMapper.builder().addModule(new JavaTimeModule()).build(); // LocalDate not supported by default
        @SuppressWarnings("unchecked")
        List<T> data = ((List<LinkedHashMap<String, Object>>) payload).stream().map(card ->
                mapper.convertValue(card, type)
        ).toList();
        queue.add(data);
      }
    };
  }
}