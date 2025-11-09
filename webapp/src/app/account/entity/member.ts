import {Account} from "./account";
import {getLocalization} from "../../localization";

/**
 * counterpart of com.happykanbangroup.happykanban.userdata.dto.MemberDTO
 */
export class Member {
  account: Account
  role: Role

  constructor(account: Account, role: Role) {
    this.account = account;
    this.role = role;
  }

  static fromObject(obj: any): Member {
    return new Member(
      Account.fromObject(obj.account),
      obj.role
    )
  }
}


let local = getLocalization()
export type Role = "VIEWER" | "WRITER" | "ADMIN"

export const ROLE_VALUES: { role: Role, text: string }[] = [
  {
    role: "VIEWER",
    text: local.viewer
  },
  {
    role: "WRITER",
    text: local.writer
  },
  {
    role: "ADMIN",
    text: local.admin
  }
]

export const ROLE_VALUE_TEXTS: { [role: string]: string } = {
  "VIEWER": local.viewer,
  "WRITER": local.writer,
  "ADMIN": local.admin
}
