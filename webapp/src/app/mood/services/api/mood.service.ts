import {MoodRange} from "../../entity/mood-range";
import {Moment} from "moment";

/**
 * The date format used by the server
 */
export const DATE_FORMAT_FROM_SERVER = "YYYY-MM-DD"

/**
 * Service to add and get mood data
 */
export abstract class MoodService {
  /**
   * Requests the mood data for a given time period
   * @param boardID
   * @param startDate the first day to get the data for
   * @param endDate the inclusive last day to get the data for
   * @return a promise with the {@link MoodRange} describing the requested time period.
   * If there is no data for this period, every numeric value is 0
   */
  abstract getMoodData(boardID: number, startDate: Moment, endDate: Moment): Promise<MoodRange>

  /**
   * Add/send a mood vote
   * @param moodData
   */
  abstract sendMoodData(moodData: MoodData): void

  /**
   * Checks whether the currently logged-in user can submit a mood vote/rating
   * @param boardID
   */
  abstract canVote(boardID: number): Promise<boolean>

}

 export type MoodData = {
  voting: number,
  comment: string,
   boardId: number,
 };
