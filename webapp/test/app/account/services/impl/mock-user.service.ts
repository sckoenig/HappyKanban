import {
  AVATAR_COLORS,
  DEFAULT_AVATAR_GENERATOR,
  PasswordDTO,
  UserService
} from "../../../../../src/app/account/services/api/user.service";
import {BehaviorSubject, Observable, Subject} from "rxjs";
import {Account} from "../../../../../src/app/account/entity/account";
import {ServerException} from "../../../../../src/app/general/exception/server-exception";

export let MOCK_USERS = [
  new Account(1,
    "user@test.com",
    "last",
    "first",
    DEFAULT_AVATAR_GENERATOR
  )
]


export class MockUserService extends UserService {
  override updateProfileImageBasedOnName(userName: string, surname: string): string {
    return DEFAULT_AVATAR_GENERATOR
      + "background=" + AVATAR_COLORS[0].background
      + "&&color=" + AVATAR_COLORS[0].text
      + "&&name=" + ((userName || surname) ? userName.trim() + "+" + surname.trim() : "")
  }

  private _currentUser = new BehaviorSubject<Account | undefined>(undefined)

  constructor(loggedInAsUser: Account | undefined) {
    super();
    MOCK_USERS.length = 1
    if (loggedInAsUser) {
      this._currentUser.next(loggedInAsUser)
    }
  }


  private _errors = new Subject<ServerException>()

  get currentUser(): Observable<Account | undefined> {
    return this._currentUser.asObservable();
  }

  get errors(): Observable<ServerException> {
    return this._errors.asObservable();
  }

  login(email: string, password: string, onSuccess?: () => void): void {
    this._currentUser.next(MOCK_USERS[MOCK_USERS.length - 1])
  }

  logout(): Promise<void> {
    return Promise.resolve(undefined).then(() => {
      this._currentUser.next(undefined)
    })
  }

  register(email: string, password: string, name: string, lastName: string, profileImage: string, onSuccess?: () => void): void {
    let newID = MOCK_USERS[MOCK_USERS.length - 1].id!! + 1
    let newAccount = new Account(newID, email, lastName, name, profileImage)
    MOCK_USERS.push(newAccount)
    this._currentUser.next(newAccount)
    Promise.resolve(undefined).then(() => {
      onSuccess && onSuccess()
    })
  }

  updateInfo(updatedAccount: Account): Promise<void> {
    this._currentUser.next(updatedAccount)
    return Promise.resolve()
  }

  updatePassword(password: PasswordDTO): Promise<void> {
    return Promise.resolve();
  }

  deleteAccount(account: Account): Promise<boolean> {
    return Promise.resolve(true);
  }

  resetPassword(email: string, key: string, password: string): Promise<void> {
    return Promise.resolve(undefined);
  }

  requestResetPassword(email: string): void {

  }

}

export const MOCK_USER_SERVICE_PROVIDER =
  () => {
    MOCK_USERS = [
      new Account(1,
        "user@test.com",
        "last",
        "first",
        "picture"
      )
    ]
    return {
      provide: UserService,
      useValue: new MockUserService(undefined)
    }
  }

export const MOCK_USER_SERVICE_LOGGED_IN_PROVIDER =
  () => {
    MOCK_USERS = [
      new Account(1,
        "user@test.com",
        "last",
        "first",
        "picture"
      )
    ]
    return {
      provide: UserService,
      useValue: new MockUserService(MOCK_USERS[0])
    }
  }
