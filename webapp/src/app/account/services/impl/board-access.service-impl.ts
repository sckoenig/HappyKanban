import {Injectable} from '@angular/core';
import {BoardAccessService} from "../api/board-access.service";
import {BehaviorSubject, Observable} from "rxjs";
import {Account} from "../../entity/account";
import {WebSocketService} from "../../../general/services/api/web-socket-service";
import {StompSubscription} from "@stomp/stompjs";
import {Member, Role} from "../../entity/member";
import {UserService} from "../api/user.service";
import * as _ from "lodash";

@Injectable({
  providedIn: 'root'
})
export class BoardAccessServiceImpl extends BoardAccessService {

  constructor(
    private webSocketService: WebSocketService,
    private userService: UserService
  ) {
    super()
    userService.currentUser.subscribe(user => {
      this.currentUser = user
      this.updateOwnRole()
    })
  }

  private updateOwnRole() {
    if (this.currentUser) {
      let member = _.find(this.members.value, member => member.account.id === this.currentUser?.id)
      if (member) {
        this._ownRole$.next(member.role)
      } else {
        // return lowest possible role
        this._ownRole$.next("VIEWER")
      }
    } else {
      // return lowest possible role
      this._ownRole$.next("VIEWER")
    }
    this._ownRole.role = this._ownRole$.value
  }


  override canMoveColumns(){
    return this._ownRole.role == "ADMIN";
  }

  override canMoveCards(){
    return this._ownRole.role != "VIEWER";
  }

  private currentUser?: Account

  /**
   * Backing-field for {@link ownRole$}
   * @private
   */
  private _ownRole$ = new BehaviorSubject<Role>("VIEWER")

  /**
   * Backing-field for {@link ownRole}
   * @private
   */
  private _ownRole: { role: Role } = {role: "VIEWER"}

  /**
   * The id of the board this service is currently configured to
   * @private
   */
  private boardId?: number

  /**
   * The socket subscription for the current observable source
   * @private
   */
  private memberStompSubscription?: StompSubscription

  override endSubscription(): void {
    if (this.memberStompSubscription) {
      this.members.next([])
      this.webSocketService.unsubscribe(this.memberStompSubscription.id)
      this.memberStompSubscription = undefined
    }
  }

  override inviteMember(email: string, role: Role): void {
    this.webSocketService.send("members/" + this.boardId + "/invite/" + email, `"${role}"`)
  }


  /**
   * Backing-field for {@link members$}
   * @private
   */
  private members = new BehaviorSubject<Member[]>([])

  override get members$(): Observable<Member[]> {
    return this.members.asObservable();
  }

  override startSubscription(boardId: number): void {
    this.boardId = boardId
    this.memberStompSubscription = this.webSocketService
      .subscribeTopicDest("privateForBoard/" + this.boardId + "/members/all", (members) => {
        this.members.next(JSON.parse(members.body).map((member: any) => Member.fromObject(member)))
        this.updateOwnRole()
      })
    this.webSocketService.send("members/" + this.boardId + "/get", boardId);
  }

  override changeRole(member: Account, newRole: Role): void {
    this.webSocketService.send("members/" + this.boardId + "/changeRole/" + member.id, `"${newRole}"`)
  }

  override removeFromBoard(member: Account): void {
    this.webSocketService.send("members/" + this.boardId + "/remove", member.id)
  }

  override get ownRole$(): Observable<Role> {
    return this._ownRole$.asObservable();
  }

  override get ownRole(): { role: Role } {
    return this._ownRole
  }

  override leave(newAdmin: number|null): void {
    this.webSocketService.send("members/"+ this.boardId +"/leave", newAdmin == null ? "" : newAdmin )
  }
}
