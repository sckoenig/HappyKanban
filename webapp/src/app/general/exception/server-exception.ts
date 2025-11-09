/**
 * Class that holds exceptions received from the server
 */
export class ServerException {
  /**
   * The Message of the exception
   */
  message: string
  /**
   * The full exception class name
   */
  exceptionClass: string
  /**
   * The name of the exception without package name
   */
  exceptionName: string

  constructor(message: string, exceptionClass: string) {
    this.message = message
    this.exceptionClass = exceptionClass
    this.exceptionName = exceptionClass.split(".").pop()!!
  }

  static fromJSON(json: any): ServerException {
    let object = JSON.parse(json)
    return new ServerException(object.message, object.exceptionClass)
  }
}
