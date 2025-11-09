
export class Card {
  id: number
  title: string
  description: string
  column:number
  created: string
  updated: string
  assignee: number|null
  priority: number
  cost: number
  assignedLabels: number[]

  constructor(
    id: number,
    title: string,
    description: string,
    created: string,
    updated: string,
    assignee: number|null,
    column:number,
    priority:number,
    cost:number,
    assignedLabels: number[]
  ) {
    this.id = id
    this.title = title
    this.description = description
    this.created = created
    this.updated = updated
    this.assignee = assignee
    this.column = column
    this.priority = priority
    this.cost = cost
    this.assignedLabels = assignedLabels
  }
  static fromObject(object: any): Card {
    return new Card(
      object.id,
      object.title,
      object.description,
      object.created,
      object.updated,
      object.assignee,
      object.column,
      object.priority,
      object.cost,
      object.assignedLabels
    );
  }
}
