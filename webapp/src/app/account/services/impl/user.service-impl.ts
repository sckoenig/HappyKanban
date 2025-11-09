import {Injectable} from '@angular/core';
import {ACCESS_DENIED_EXCEPTION, WebSocketService} from "../../../general/services/api/web-socket-service";
import {BehaviorSubject, Observable} from "rxjs";
import {Account} from "../../entity/account";
import {StompSubscription} from "@stomp/stompjs";
import {AVATAR_COLORS, DEFAULT_AVATAR_GENERATOR, PasswordDTO, UserService} from "../api/user.service";

@Injectable({
  providedIn: 'root'
})
export class UserServiceImpl extends UserService {

  constructor(private webSocketService: WebSocketService) {
    super();
    this.colorSetIndex= Math.floor(Math.random() * (AVATAR_COLORS.length))
  }

  /**
   * Backing-field for {@link currentUser}
   * @private
   */
  private _currentUser = new BehaviorSubject<Account | undefined>(undefined)
  override get currentUser(): Observable<Account | undefined> {
    return this._currentUser.asObservable()

  }
  colorSetIndex = 0

  private userSubscription?: StompSubscription

  public override login(email: string, password: string, onSuccess?: () => void) {
    this.webSocketService.connect({
      email: email.trim(),
      password: password
    }, (userID) => {
      this.userSubscription = this.webSocketService.subscribeTopicDest("privateForUser/" + userID + "/account",
        (accountMessage) => {
          if (accountMessage) {
            let newAccount = Account.fromJSON(accountMessage.body)
            let initialSet = !this._currentUser.value
            this._currentUser.next(newAccount)
            if (initialSet) {
              console.log("Login successful")
              onSuccess && onSuccess()
            }
          }
        })
      this.webSocketService.send("/user/get/" + userID, "")
    })
  }

  public override logout(): Promise<void> {
    this.colorSetIndex= Math.floor(Math.random() * (AVATAR_COLORS.length))
    this.userSubscription?.unsubscribe()
    this._currentUser.next(undefined)
    return this.webSocketService.disconnect()
  }

  public override register(
    email: string,
    password: string,
    name: string,
    lastName: string,
    profileImage: string,
    onSuccess?: () => void
  ) {
    if (this.webSocketService.isConnected()) {
      this.registerAccount(email, password, name, lastName, profileImage)
    } else {
      this.webSocketService.connect({}, () => {
        this.webSocketService.subscribeUserDest("queue/registered", (success) => {
          if (success) {
            //reconnect with created account
            this.webSocketService.disconnect().then(() => {
              this.login(email, password, onSuccess)
            })
          }
        })
        this.registerAccount(email, password, name, lastName, profileImage)
      })
    }
  }

  override get errors() {
    return this.webSocketService.errors
  }


  /**
   * Sends a register request
   * @param email the entered email
   * @param password the entered password
   * @param name the entered name
   * @param lastName the entered lastname
   * @param profileImage64 the in base64 encoded profile image or null to use default
   * @private
   */
  private registerAccount(email: string,
                          password: string,
                          name: string,
                          lastName: string,
                          profileImage64: string
  ) {
    this.webSocketService.send("register", {
      id: null,
      email: email.trim(),
      name: name.trim(),
      password: password,
      surname: lastName.trim(),
      profilePicture: profileImage64
    } as Account)
  }

  override updatePassword(password: PasswordDTO): Promise<void> {
    return this.webSocketService.sendAndHandle<void>(
      "/updatePassword",
      password,
      "/queue/updatedPassword",
      undefined,
      (data, resolve, error) => {
        if (data === 'true') {
          resolve()
        } else {
          error(ACCESS_DENIED_EXCEPTION)
        }
      }
    )
  };

  override deleteAccount(account: Account): Promise<boolean> {

    return this.webSocketService.sendAndHandle<boolean>(
      "/deleteAccount",
      account,
      "/queue/deletedAccount",
      ACCESS_DENIED_EXCEPTION,
      (data, resolve, error) => {
        if (data && data !== 'null') {
          resolve(data === 'true')
        } else {
          error(ACCESS_DENIED_EXCEPTION)
        }
      }
    )
  };

  override updateInfo(updatedAccount: Account) {
    return this.webSocketService.sendAndHandle<void>(
      "/updateAccount",
      updatedAccount,
      "/queue/updatedAccount",
      ACCESS_DENIED_EXCEPTION,
      (data, resolve, error) => {
        if (data && data !== 'null') {
          resolve(undefined)
        } else {
          error("Failed to change the user information")
        }
      }
    )
  };

  override requestResetPassword(email: string): void {
    this.webSocketService.enableErrorLogging()
    if (this.webSocketService.isConnected()) {
      this.webSocketService.send("forgotPassword", email)
    } else {
      this.webSocketService.connect({}, () => {
        this.webSocketService.send("forgotPassword", email)
        // noinspection JSIgnoredPromiseFromCall
        this.webSocketService.disconnect()
      })
    }
  }

  override resetPassword(email: string, key: string, password: string): Promise<void> {
    this.webSocketService.enableErrorLogging()
    if (this.webSocketService.isConnected()) {
      return this.finalResetPassword(email, key, password)
    } else {
      return new Promise<void>((resolve, error) => {
        this.webSocketService.connect({}, () => {
          this.finalResetPassword(email, key, password).then(()=> {
            // noinspection JSIgnoredPromiseFromCall
            this.webSocketService.disconnect()
            resolve()
          }, () => {
            // noinspection JSIgnoredPromiseFromCall
            this.webSocketService.disconnect()
            error("Failed to change the password")
          })
        })
      })
    }
  }
  private finalResetPassword(email: string, key: string, password: string): Promise<void> {
    return this.webSocketService.sendAndHandle(
      "resetPassword/" + email + "/" + key,
      password,
      "queue/passwordBeenReset",
      "InvalidPasswordResetRequestException",
      (data, resolve, error) => {
        if (data === 'true') {
          resolve(undefined)
        } else {
          error(undefined)
        }
      })
  }

  override updateProfileImageBasedOnName(userName: string, surname: string): string {
    return DEFAULT_AVATAR_GENERATOR
      + "background=" + AVATAR_COLORS[this.colorSetIndex].background
      + "&&color=" + AVATAR_COLORS[this.colorSetIndex].text
      + "&&name=" + ((userName || surname) ? userName.trim() + "+" + surname.trim() : "")
  }
}


