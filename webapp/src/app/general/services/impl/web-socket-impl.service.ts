import {Injectable} from '@angular/core';
import {Client, IMessage, StompSubscription, StompHeaders} from '@stomp/stompjs';
import * as SockJS from 'sockjs-client';
import {environment} from "../../../../environments/environment";
import {IFrame} from "@stomp/stompjs/src/i-frame";
import {Observable, Subject, Subscription} from "rxjs";
import {ServerException} from "../../exception/server-exception";
import {WebSocketService} from "../api/web-socket-service";
import * as _ from "lodash";

/**
 * Service to communicate with the server.
 */
@Injectable({
  providedIn: 'root'
})
export class WebSocketServiceImpl implements WebSocketService {

  constructor() {
  }

  /**
   * @Returns whether there is a current websocket connection
   */
  isConnected(): boolean {
    return this.stompClient?.connected == true;
  }

  /**
   * backingField for {@link logErrors}
   */
  private _logErrors: boolean = false
  /**
   * If true, errors gets logged
   */
  get logErrors(): boolean {
    return this._logErrors
  }

  /**
   * Whether there is a current user authenticated websocket connection
   */
  isAuthenticated(): boolean {
    return this.isConnected() && this.authenticated;
  }

  /**
   * The internal websocket CompatClient
   * @private
   */
  private stompClient: Client | null = null;
  /** Whether the last connection was started with the try to login*/
  private authenticated = false;

  connect(headers: StompHeaders = {}, onConnected: ((userId: number | undefined) => void) | null = null): void {
    if (this.stompClient) {
      try {
        this.disconnect().then(() => {
          this.connect(headers, onConnected)
          return
        })
      } catch (e) {
        //ignore
      }
    }
    this.stompClient = new Client();
    this.stompClient.webSocketFactory = (): any => {
      return new SockJS(environment.webServerUrl);
    }
    this.stompClient.logRawCommunication = environment.logRawCommunication;
    if (!environment.logRawCommunication) {
      this.stompClient.debug = () => {
      }
    } else {
      this.stompClient.debug = (log) => {
        console.log(log)
      }
    }
    let originalOnStompError = this.stompClient.onStompError
    this.stompClient.onStompError = (receipt: IFrame) => {
      originalOnStompError(receipt);
      let message = receipt.headers.message
      let startIndex = message.indexOf("org.springframework.")
      let exception = "Unknown"
      let messageStart;
      if (startIndex != -1) {
        let endIndex = message.indexOf("\\", startIndex)
        messageStart = endIndex + 3
        if (endIndex == -1) {
          endIndex = message.indexOf(":", startIndex)
          messageStart = endIndex + 2
        }
        if (endIndex == -1) {
          endIndex = message.length
          messageStart = endIndex
        }
        exception = message.substring(startIndex, endIndex)
        message = message.substring(messageStart)
      }
      let serverException = new ServerException(message, exception);
      if (this.logErrors) {
        console.error(serverException)
      }
      this._errors.next(serverException)
    }
    this.authenticated = !!headers?.email;
    this.stompClient.connectHeaders = headers
    this.stompClient.onConnect = (frame: any) => {
      let censoredFrame = _.clone(frame)
      let userID = censoredFrame.headers["user-name"]
      delete censoredFrame.headers["user-name"]
      console.log('Connected: ' + censoredFrame);
      this.subscribeUserDest("queue/error", (error: IMessage) => {
        let serverException = ServerException.fromJSON(error.body)
        if (this.logErrors) {
          console.error(serverException)
        }
        this._errors.next(serverException)
      })
      onConnected && onConnected(userID)
    }
    this.stompClient.activate()
  }

  /**
   * Backing BehaviorSubject for {@link errors}
   * @private
   */
  private _errors = new Subject<ServerException>()

  errors: Observable<ServerException> = this._errors.asObservable()

  subscribeAppDest<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined {
    if (dest.startsWith("/")) {
      dest = dest.substring(1)
    }
    return this.stompClient?.subscribe("/app/" + dest, next)
  }

  subscribeUserDest<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined {
    if (dest.startsWith("/")) {
      dest = dest.substring(1)
    }
    return this.stompClient?.subscribe("/user/" + dest, next)
  }

  subscribeTopicDest<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined {
    if (dest.startsWith("/")) {
      dest = dest.substring(1)
    }
    return this.stompClient?.subscribe("/topic/" + dest, next)
  }

  unsubscribe<T>(id: string): void {
    this.stompClient?.unsubscribe(id);
  }

  send(dest: string, data: any) {
    if (dest.startsWith("/")) {
      dest = dest.substring(1)
    }
    this.stompClient?.publish(
      {
        destination: "/app/" + dest,
        headers: {},
        body: typeof data === 'string' ? data : JSON.stringify(data)
      })
  }

  disconnect(): Promise<void> {
    if (this.stompClient != null) {
      this.stompClient.connectHeaders = {}
      return this.stompClient.deactivate().then(() => {
        this.stompClient = null
        console.log('Disconnected!');
      });
    } else {
      return Promise.resolve()
    }
  }

  disableErrorLogging(): void {
    this._logErrors = false
  }

  enableErrorLogging(): void {
    this._logErrors = true
  }

  sendAndHandle<T>(
    sendDestination:string,
    payload:string,
    userDestination:string,
    errorType:string|undefined,
    handleResponse: (data: string|undefined, resolve: (data: T) => void, reject: (error: any) => void) => void
  ):Promise<T>{
    return new Promise<T>((resolve, error) => {
      let timeout: number | undefined = undefined;
      let errorSubscription:Subscription|undefined;
      let subscription = this.subscribeUserDest(userDestination, message => {
        this.unsubscribe(subscription!.id)
        errorSubscription?.unsubscribe()
        if (timeout) {
          clearTimeout(timeout)
          handleResponse(message.body, resolve, error)
        }
      })
      if (errorType) {
        errorSubscription = this.errors.subscribe((serverError)=>{
          if (serverError.exceptionName == errorType){
            this.unsubscribe(subscription!.id)
            errorSubscription?.unsubscribe()
            clearTimeout(timeout)
            error(errorType)
          }
        })
      }
      timeout = setTimeout(() => {
        timeout = undefined;
        this.unsubscribe(subscription!.id)
        errorSubscription?.unsubscribe()
        error("timeout")
      }, 2000)
      this.send(sendDestination, payload)
    })
  }
}
