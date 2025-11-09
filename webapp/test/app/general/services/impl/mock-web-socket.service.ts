import {WebSocketService} from "../../../../../src/app/general/services/api/web-socket-service";
import {Observable, Subject} from "rxjs";
import {ServerException} from "../../../../../src/app/general/exception/server-exception";
import {IMessage, StompHeaders, StompSubscription} from "@stomp/stompjs";

export const FALLBACK_USER_ID = 1

export class WebSocketServiceMock implements WebSocketService {

  constructor(
    private messageMappings: {
      [dest: string]: {
        responseDest: string, data: (database: any) => any , action: (database: any, data: any) => void | undefined
      }
    },
    private superscriptionMappings: { [dest: string]: (database: any) => any },
    private database:any = {}
  ) {
  }


  private _isConnected = false;

  private authenticated = false;

  /**
   * Backing BehaviorSubject for {@link errors}
   * @private
   */
  private _errors = new Subject<ServerException>()

  errors: Observable<ServerException> = this._errors.asObservable()

  connect(headers: StompHeaders, onConnected: ((userId: number | undefined) => void) | null): void {
    this.authenticated = !!headers?.email && !!headers.password;
    this._isConnected = true;
    let userID = FALLBACK_USER_ID
    if (this.authenticated && this.database?.accounts != undefined) {
      userID = this.database?.accounts[headers?.email]?.id
    }
    onConnected && onConnected(userID)
  }

  disconnect(): Promise<void> {
    this.authenticated = false;
    this._isConnected = false;
    return Promise.resolve(undefined);
  }

  isAuthenticated(): boolean {
    return this.isConnected() && this.authenticated;
  }

  isConnected(): boolean {
    return this._isConnected;
  }

  send(dest: string, data: any): void {
    if (dest.startsWith("/")) {
      dest = dest.substring(1)
    }
    let finalDest = "/app/"+dest
    if (this.messageMappings.hasOwnProperty(finalDest)) {
      let response = this.messageMappings[finalDest].data
      let action = this.messageMappings[finalDest].action
      let responseDest = this.messageMappings[finalDest].responseDest
      if (!!action) {
        action(this.database, data)
      }
      if (responseDest) {
        this.destinations[responseDest]?.next(this.createMessageWithBody(response(this.database)))
      }
    }
  }

  private destinations: { [dest: string]: Subject<any> } = {}

  subscribeAppDest<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined {
    if (dest.startsWith("/")) {
      dest = dest.substring(1)
    }
    return this.subscribe("/app/"+ dest, next)
  }
  subscribeUserDest<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined {
    if (dest.startsWith("/")) {
      dest = dest.substring(1)
    }
    return this.subscribe("/user/"+ dest, next)
  }
  subscribeTopicDest<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined {
    if (dest.startsWith("/")) {
      dest = dest.substring(1)
    }
    return this.subscribe("/topic/"+ dest, next)
  }

  private subscribe<T>(dest: string, next: (message: IMessage) => void): StompSubscription | undefined {
    if (!this.destinations[dest]) {
      this.destinations[dest] = new Subject()
    }
    let result = this.destinations[dest].subscribe(next)

    if (this.superscriptionMappings.hasOwnProperty(dest)) {
      this.destinations[dest]?.next(this.createMessageWithBody(this.superscriptionMappings[dest](this.database)))
    }

    // @ts-ignore
    result.id = dest
    // @ts-ignore
    return result
  }

  unsubscribe<T>(id: string): void {
    this.destinations[id].unsubscribe()
  }

  private createMessageWithBody(message: string | any): IMessage {
    let body = JSON.stringify(message);
    return {
      nack: () => {
      },
      body: body,
      binaryBody: this.text2Binary(body),
      headers: {},
      ack: () => {
      },
      isBinaryBody: false,
      command: ""
    }
  }

  // noinspection JSMethodCanBeStatic
  private text2Binary(text: string): Uint8Array {
    let enc = new TextEncoder()
    return enc.encode(text);
  }

  disableErrorLogging(): void {
  }

  enableErrorLogging(): void {
  }

  sendAndHandle<T>(sendDestination: string, payload: any, userDestination: string, errorType: string | undefined, handleResponse: (data: string | undefined, resolve: (data: T) => void, reject: (error: any) => void) => void): Promise<T> {
    return new Promise<T>((resolve, error) => {
      let subscription = this.subscribeUserDest(userDestination, (next)=>{
        this.unsubscribe(subscription!.id)
        handleResponse(next.body, resolve, error)
      })
      this.send(sendDestination, payload)
    })
  }
}

export const EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER =
  {
    provide: WebSocketService,
    useValue: new WebSocketServiceMock({},
      {})
  }
