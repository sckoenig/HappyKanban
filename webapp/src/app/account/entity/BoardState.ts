export type BoardState = {
  /**
   * The ids of the collapsed columns
   */
  collapsedColumns:number[]

} & Filter & Sorting

export type SortingType = "CREATED" | "UPDATED" | "TITLE" | "PRIORITY" | "COST"

export type SortingDirection = "ASCENDING" | "DESCENDING"

export type Filter = {
  /**
   * Text that have to be a part of the card's title in order for the card to be visible
   */
  titleFilter: string,
  /**
   * The ids of the labels that should make a card listed in a column.
   * If empty, all cards are shown
   */
  visibleLabelsFilter:number[],
  /**
   * Ids of the accounts that should make a card visible if one of the account is assigned to it.
   * A value of -1 in the array means show unassigned.
   * If empty, there is no filter for assignee
   */
  assigneeFilter:(number|null)[]
}

export type Sorting = {
  /**
   * what to sort by
   */
  sortingType:SortingType

  /**
   * The sorting direction
   */
  sortingDirection:SortingDirection
}
