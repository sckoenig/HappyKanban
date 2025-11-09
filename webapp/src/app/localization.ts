let english: Localization = {
  delete: "delete",
  cannotBeUndone: "This action cannot be undone.",
  deleteBoard_title: "Are you sure you want to delete this board?",
  deleteColumn_title: "Are you sure you want to delete this column?",
  deleteLabel_title: "Are you sure you want to delete this Label?",
  deleteColumn_content: "All cards in this column will be deleted and cannot be restored.",
  deleteAccount_Title: "Are you sure you want to delete your Account?",
  deleteAccount_Content: "You are about to permanently delete your account.",
  save: "Save",
  createNewBoard_Title: "Create a new board",
  cancel: "cancel",
  Name: "Name",
  enterName: "Enter a name ...",
  createNewColumn_Title: "Create a new column",
  deleteCard_content: "A delete card cannot be restored.",
  deleteCard_title: "Are you sure you want to delete this card?",
  enterEmail: "Enter E-mail address ...",
  enterLabelName: "Enter label name ...",
  invite: "invite",
  inviteMemberTitle: "Invite a new member",
  createLabelTitle: "Create a new label",
  editLabelTitle: "Update label",
  email: "E-mail",
  labelName: "Name",
  admin: "Admin",
  viewer: "Viewer",
  writer: "Writer",
  remove: "remove",
  removeUserQuestion: "Are you sure you want to remove this member?",
  failedToSaveFilter: "Failed to save the changed filter",
  deleteLabel_content: "The label will be removed from all cards.",
  send: "send",
  mailSent: "A mail has been sent.",
  close: "close",
  failedToSaveSorting: "Failed to save the changed sorting",
}

export type Localization = {
  save: string
  createNewBoard_Title: string
  deleteBoard_title: string
  deleteColumn_title: string
  deleteLabel_title: string
  deleteColumn_content: string
  deleteCard_title: string
  deleteCard_content: string
  deleteAccount_Title: string
  deleteAccount_Content: string
  cannotBeUndone: string
  delete: string
  cancel: string
  Name: string
  enterName: string
  createNewColumn_Title: string
  enterEmail: string
  enterLabelName: string
  inviteMemberTitle: string
  createLabelTitle: string
  invite: string
  email: string
  labelName: string
  viewer:string
  writer:string
  admin:string
  remove:string
  editLabelTitle: string
  deleteLabel_content: string
  removeUserQuestion:string
  send: string
  mailSent: string
  close: string
  failedToSaveFilter:string
  failedToSaveSorting:string
}

export function getLocalization() {
  return english;
}
