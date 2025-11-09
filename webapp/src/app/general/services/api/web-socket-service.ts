import {IMessage, StompHeaders, StompSubscription} from "@stomp/stompjs";
import {Observable} from "rxjs";
import {ServerException} from "../../exception/server-exception";

export abstract class WebSocketService {
  /**
   * @Returns whether there is a current websocket connection
   */
  public abstract isConnected(): boolean


  public abstract enableErrorLogging(): void

  public abstract disableErrorLogging(): void

  /**
   * Whether there is a current user authenticated websocket connection
   */
  public abstract isAuthenticated(): boolean

  /**
   * Start a new webSocket connection to the server.
   * Pass the email and password to start a user authenticated connection.
   * If there is already a connection, the old one gets deactivated and a new gets established.
   * @param headers the header to start the connection with
   * @param onConnected a callback that gets called if the connection got established.
   * If it is an authenticated connection, the callback gets called with the userID
   * @example
   *   connect({
   *       email: email,
   *       password: password
   *   }
   * @see UserService#login
   * @see UserService#register
   */
  public abstract connect(headers: StompHeaders, onConnected: ((userId: number | undefined) => void) | null): void

  /**
   * Observable of all errors send to the destination <code>"/user/queue/error"</code>
   */
  public abstract errors: Observable<ServerException>

  /**
   * Subscribes to a specific destination of the type "/app/**"
   * @param dest the destination to listen to inside of the "/app/**" destination
   * @param next function that gets called for each IMessage containing a (new) value
   * that got send to the given destination.
   * @returns the {@link StompSubscription} for the created subscription
   */
  public abstract subscribeAppDest<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined

  /**
   * Subscribes to a specific destination of the type "/topic/**"
   * @param dest the destination to listen to inside of the "/topic/**" destination
   * @param next function that gets called for each IMessage containing a (new) value
   * that got send to the given destination.
   * @returns the {@link StompSubscription} for the created subscription
   */
  public abstract subscribeTopicDest<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined

  /**
   * Subscribes to a specific destination of the type "/user/**" which is for user individual responses
   * like error messages
   * @param dest the destination to listen to inside of the /"user/**" destination
   * @param next function that gets called for each IMessage containing a (new) value
   * that got send to the given destination.
   * @returns the {@link StompSubscription} for the created subscription
   */
  public abstract subscribeUserDest<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined

  /**
   * Unsubscribes the destination of a specific {@link StompSubscription}
   * @param id the if of the {@link StompSubscription}
   */
  public abstract unsubscribe<T>(id: string): void

  /**
   * Sends a message to the server via the current websocket connection
   * @param dest the destination to send the message to without "/app/"
   * @param data the payload of the message that gets converted to a json string
   */
  public abstract send(dest: string, data: any): void

  /**
   * Disconnect the current websocket connection from the server
   */
  public abstract disconnect(): Promise<void>

  /**
   * Sends a message and waits for and handle its response
   * @param sendDestination the destination to send the message to
   * @param payload the data to be sent
   * @param userDestination the user destination to expect the answer from within /"user/**"
   * (do not pass the "/user(/)"
   * @param errorType if truthy, an error with this {@link ServerException.exceptionName} causes the promise to be rejected
   * @param handleResponse callback to handle the response.
   * Call <code>resolve</code> with the extracted and converted data or call <code>reject</code> with an error
   */
  abstract sendAndHandle<T>(
    sendDestination: string,
    payload: any,
    userDestination: string,
    errorType: string | undefined,
    handleResponse: (data: string|undefined, resolve: (data: T) => void, reject: (error: any) => void) => void
  ): Promise<T>;
}

export const COLUMN_LOCK_COULD_NOT_BE_ACQUIRED_EXCEPTION = "ColumnLockCouldNotBeAcquiredException"

export const ACCESS_DENIED_EXCEPTION = "AccessDeniedException"
