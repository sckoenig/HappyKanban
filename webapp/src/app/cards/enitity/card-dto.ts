
export type CardDto = {
  title: string
  description: string
  columnId: number
  cardId: number|null
  assignee: number|null
  cost:number
  priority:number
  labels: number[]
}
