import {LabelService} from "../../../../../src/app/boards/services/api/label.service";
import {BehaviorSubject, Observable} from "rxjs";
import { Label } from "src/app/boards/entity/label";
import * as _ from "lodash";

export class MockLabelService extends LabelService {
  labels:{[board:number]:Label[]} = {}
  constructor(labels: {[board:number]:Label[]}) {
    super();
    this.labels = labels
  }

  boardId?:number = undefined
  lastId = 0;

  subject:BehaviorSubject<Label[]> = new BehaviorSubject<Label[]>([]);

  createNewLabel(name: string, color: string): void {
    if (!this.boardId) {
      throw new Error("Subscription not started")
    }
    this.labels[this.boardId].push(new Label(++this.lastId, name, color, this.boardId))
    this.subject.next(_.cloneDeep(this.labels[this.boardId]))
  }

  deleteLabel(label: Label): void {
    if (!this.boardId) {
      throw new Error("Subscription not started")
    }
    this.labels[this.boardId] = this.labels[this.boardId].filter(it => it.labelId !== label.labelId)
    this.subject.next(_.cloneDeep(this.labels[this.boardId]))
  }

  endSubscription(): void {
    this.boardId = undefined;
    this.subject.next([])
  }

  startSubscription(boardId: number): void {
    this.boardId = boardId;
    this.subject.next(_.cloneDeep(this.labels[this.boardId]))
  }

  updateLabel(label: Label): void {
    if (!this.boardId) {
      throw new Error("Subscription not started")
    }
    this.labels[this.boardId] = this.labels[this.boardId].map(it => it.labelId === label.labelId ? label : it)
    this.subject.next(_.cloneDeep(this.labels[this.boardId]))
  }

  get labels$(): Observable<Label[]> {
    return this.subject.asObservable();
  }
}
export const MOCK_LABEL_SERVICE_PROVIDER = (labels: {[board:number]:Label[]}) => {
  return {
    provide: LabelService, useValue: new MockLabelService(labels)
  }
}
