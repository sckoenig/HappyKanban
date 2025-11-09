/**
 * Represents a User of the application.
 */
export class Account {
  id: number | null
  email: string
  surname: string
  name: string
  /**
   * The url to the image
   */
  profilePicture: string

  constructor(
    id: number | null,
    email: string,
    surname: string,
    name: string,
    profilePicture: string
  ) {
    this.id = id
    this.email = email
    this.surname = surname
    this.name = name
    this.profilePicture = profilePicture
  }

  static fromJSON(json: string): Account {
    return this.fromObject(JSON.parse(json))
  }

  static fromObject(object: any): Account {
    return new Account(
      object.id,
      object.email,
      object.surname,
      object.name,
      object.profilePicture
    );
  }
}

export type AccountWithPassword = Account & {password: string}
