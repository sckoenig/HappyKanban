import {Comment} from "./comment";

/**
 * A class holding all mood information for a specific time range
 */
export class MoodRange {
  /**
   * An array containing the days and the associated average value
   */
  days: { date:string, value:number }[]
  /**
   * The number of votes during this range
   */
  voteCount: number

  /**
   * The average during this range (average of days / days)
   */
  average: number

  /**
   * The comments that were submitted during this time period
   */
  comments: Comment[]

  /**
   * The change of the mood course during this range
   */
  moodCourse: number

  public constructor(
    voteCount: number,
    average: number,
    moodCourse: number,
    comments: Comment[],
    days: { date:string, value:number }[]
  ) {
    this.days = days
    this.voteCount = voteCount
    this.moodCourse = moodCourse
    this.average = average
    this.comments = comments
  }

  static fromJSON(obj: any): MoodRange {
    return new MoodRange(
      obj.voteCount,
      obj.average,
      obj.moodCourse,
      obj.comments,
      obj.days
    )
  }

}
