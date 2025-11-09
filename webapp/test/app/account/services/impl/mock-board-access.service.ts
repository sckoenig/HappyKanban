import {BoardAccessService} from "../../../../../src/app/account/services/api/board-access.service";
import {BehaviorSubject, Observable, of} from "rxjs";
import {Account} from "../../../../../src/app/account/entity/account";
import * as _ from "lodash";
import {Member, Role} from "../../../../../src/app/account/entity/member";
import {MOCK_USER_SERVICE_LOGGED_IN_PROVIDER, MOCK_USERS} from "./mock-user.service";
import {DEFAULT_AVATAR_GENERATOR, UserService} from "../../../../../src/app/account/services/api/user.service";

export const MEMBER_OF_BOARDS: { [id: number]: Member[] } = {
  1: [
    new Member(
      MOCK_USERS[0],
      "WRITER"),
    new Member(
      new Account(2, "test1@mail.com", "Surname", "First", DEFAULT_AVATAR_GENERATOR),
      "ADMIN")
  ],
  2: [
    new Member(
      MOCK_USERS[0],
      "ADMIN"),
    new Member(
      new Account(3, "test2@mail.com", "Surname", "First",
        DEFAULT_AVATAR_GENERATOR+"background=CDBDA5&&color=FFFFFF&&name=First+Surname"),
      "VIEWER"),
    new Member(
      new Account(5, "test3@mail.com", "Surname", "First", DEFAULT_AVATAR_GENERATOR),
      "WRITER"),
    new Member(
      new Account(7, "test4@mail.com", "Surname", "First", DEFAULT_AVATAR_GENERATOR),
      "WRITER"),
    new Member(
      new Account(8, "test5@mail.com", "Surname", "First", DEFAULT_AVATAR_GENERATOR),
      "ADMIN"),
    new Member(
      new Account(6, "test6@mail.com", "Surname", "First", DEFAULT_AVATAR_GENERATOR),
      "WRITER"),
  ],
  3: [
    new Member(
      MOCK_USERS[0],
      "ADMIN"),
    new Member(
      new Account(2, "test1@mail.com", "Surname", "First", DEFAULT_AVATAR_GENERATOR),
      "ADMIN")
  ],
}

export class MockBoardAccessService extends BoardAccessService {
  private currentUser?: Account

  constructor(userService?: UserService) {
    super();
    userService?.currentUser.subscribe(user => this.currentUser = user)
  }

  public init(userService: UserService) {
    userService.currentUser.subscribe(user => this.currentUser = user)
  }

  private currentUserList: Member[] = []
  private members = new BehaviorSubject<Member[]>([])

  override endSubscription(): void {
    this.members.next([])
  }

  override inviteMember(email: string, role: Role): void {
    this.currentUserList.push(new Member(new Account(_.random(9, 110000, false),
      email, "First", "Second", DEFAULT_AVATAR_GENERATOR), role))
    this.members.next(_.cloneDeep(this.currentUserList))
  }

  override get members$(): Observable<Member[]> {
    return this.members.asObservable();
  }

  override startSubscription(boardId: number): void {
    this.currentUserList = _.cloneDeep(MEMBER_OF_BOARDS[boardId])
    this.members.next(_.cloneDeep(this.currentUserList))
  }

  override changeRole(member: Account, newRole: Role): void {
    _.find(this.currentUserList, it => it.account.id == member.id)!!.role = newRole
    this.members.next(_.cloneDeep(this.currentUserList))
  }

  override removeFromBoard(member: Account): void {
    _.remove(this.currentUserList, it => it.account.id == member.id)
    this.members.next(_.cloneDeep(this.currentUserList))
  }

  override get ownRole$(): Observable<Role> {
    return of(this.currentUserList[0].role);
  }

  get ownRole(): { role: Role; } {
    return {
      role: _.find(this.currentUserList,
        user => user.account.id == this.currentUser?.id)?.role ?? "VIEWER"
    }
  }

  override leave(newAdmin:number | null): void {
    _.remove(this.currentUserList, it => it.account.id == this.currentUser!.id)
    if(newAdmin != null){
      this.currentUserList.find(member => member.account.id == newAdmin)!.role = "ADMIN"
    }
    this.members.next(_.cloneDeep(this.currentUserList))
  }

  canMoveCards(): boolean {
    return this.ownRole.role != "VIEWER"
  }

  canMoveColumns(): boolean {
    return this.ownRole.role == "ADMIN"
  }
}

export const MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE = {
  provide: BoardAccessService,
  useValue: new MockBoardAccessService(MOCK_USER_SERVICE_LOGGED_IN_PROVIDER().useValue)
}

export const MOCK_BOARD_ACCESS_SERVICE_PROVIDER = {
  provide: BoardAccessService,
  useValue: new MockBoardAccessService()
}
