import {of} from "rxjs";

export class MatDialogMock {
  public open() {
    return {
      afterClosed: () => of(undefined)
    }
  }
}
