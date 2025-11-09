import {MoodRange} from "../../../../../src/app/mood/entity/mood-range";
import {MoodData, MoodService, DATE_FORMAT_FROM_SERVER} from "../../../../../src/app/mood/services/api/mood.service";
import * as moment from "moment";
import * as _ from "lodash";
import {Comment} from "src/app/mood/entity/comment";
import {UserService} from "../../../../../src/app/account/services/api/user.service";
import {MOCK_USER_SERVICE_LOGGED_IN_PROVIDER} from "../../../account/services/impl/mock-user.service";


export const MOCK_MOOD_DATA: {
  [boardID: number]: {
    days: { date: string, value: number, count: number }[],
    comments: { date: string, text: string }[]
  }
} = {
  3: {
    days: [
      {date: "2020-05-22", value: 8, count: 1},
      {date: "2020-05-23", value: 9, count: 1},
      {date: "2020-05-24", value: 7, count: 1},
      {date: "2020-05-25", value: 7, count: 1},
      {date: "2020-05-26", value: 2, count: 1},
      {date: "2020-05-28", value: 3, count: 1},
      {date: "2020-05-29", value: 9, count: 1},
      {date: "2020-05-30", value: 7, count: 1}
    ],
    comments: [
      {
        date: "2020-22-04",
        text: "1: At vero eos et accusam et justo duo dolores et ea rebum"
      },
      {
        date: "2020-22-04",
        text: "2: Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam" +
          " nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam" +
          " voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd " +
          "gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum dolor " +
          "sit amet, consetetur sadipscing elitr"
      },
      {
        date: "2020-23-04",
        text: "3: Lorem ipsum dolor sit amet"
      },
      {
        date: "2020-23-04",
        text: "4: Stet clita kasd gubergren, no sea takimata" +
          "sanctus est Lorem ipsum dolor sit amet."
      },
      {
        date: "2020-24-04",
        text: "5: At vero eos et accusam et justo duo dolores et ea rebum"
      },
      {
        date: "2020-25-04",
        text: "6: ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor" +
          "invidunt ut labore et dolore magna aliquyam " +
          "erat, sed diam voluptua. At vero eos et " +
          "accusam et justo duo dolores et ea rebum. " +
          "Stet clita kasd gubergren, no sea takimata " +
          "sanctus est Lorem ipsum dolor sit amet."
      },
      {
        date: "2020-27-04",
        text: "7: Lorem ipsum dolor sit amet, consetetur " +
          "sadipscing elitr, sed diam nonumy eirmod " +
          "tempor invidunt ut labore et dolore magna " +
          "aliquyam erat, sed diam voluptua. At vero " +
          "eos et accusam et justo duo dolores et ea " +
          "rebum."
      },
      {
        date: "2020-28-04",
        text: "8: Stet clita kasd gubergren, no sea takimata" +
          "sanctus est Lorem ipsum dolor sit amet."
      }]
  }
}
export type VotedOnDaysMockData = {[boardId: number]:{ [userID: number]: string }}
export class MockMoodService extends MoodService {
  private userID?: number;

  constructor(
    private userService: UserService,
    private votedOnDays: VotedOnDaysMockData
  ) {
    super()
    userService.currentUser.subscribe(user => {
      if (user) {
        this.userID = user.id!
      } else {
        this.userID = undefined
      }
    });
  }

  getMoodData(boardID: number, startDate: moment.Moment, endDate: moment.Moment): Promise<MoodRange> {
    if (!MOCK_MOOD_DATA[boardID]) {
      return Promise.resolve(new MoodRange(0, 0, 0, [], []))
    }
    let days: { date: string, value: number }[] = MOCK_MOOD_DATA[boardID].days
      .filter(day => moment(day.date, DATE_FORMAT_FROM_SERVER)
        .isBetween(startDate, endDate, "day", '[]'))
    let comments: Comment[] = MOCK_MOOD_DATA[boardID].comments
      .filter(comment => moment(comment.date, DATE_FORMAT_FROM_SERVER)
        .isBetween(startDate, endDate, "day", '[]'))
    return Promise.resolve(new MoodRange(
        days.length,//stub impl
      Math.round((_.sumBy(days, (day) => day.value) / days.length || 0) * 10) / 10,
      Math.round((((days[days.length - 1]?.value / days[0]?.value) || 1 ) - 1) * 100),
        comments,
        days,
      )
    )
  }

  canVote(boardID: number): Promise<boolean> {
    return Promise.resolve(!this.votedOnDays[boardID]|| !this.votedOnDays[boardID][this.userID!] ||
      moment(new Date()).isAfter(moment(this.votedOnDays[boardID][this.userID!]).add(1, "days"))
    );
  }

  sendMoodData(moodData: MoodData): void {
    if (!MOCK_MOOD_DATA[moodData.boardId]) {
      MOCK_MOOD_DATA[moodData.boardId] = {
        days: [],
        comments: []
      }
    }
    let mood = _.find(MOCK_MOOD_DATA[moodData.boardId].days, (day) => {
      return moment(day.date, DATE_FORMAT_FROM_SERVER).isSame(new Date(), "day")
    })
    if (mood) {
      mood.value = (mood.value * mood.count + moodData.voting) / (++mood.count)
    } else {
      MOCK_MOOD_DATA[moodData.boardId].days.push({
        date: moment(new Date()).format(DATE_FORMAT_FROM_SERVER),
        value: moodData.voting,
        count: 1
      })
    }
    MOCK_MOOD_DATA[moodData.boardId].comments.push({
      date: moment(new Date()).format(DATE_FORMAT_FROM_SERVER),
      text: moodData.comment
    })
    if(!this.votedOnDays[moodData.boardId]) {
      this.votedOnDays[moodData.boardId] = {}
    }
    this.votedOnDays[moodData.boardId][this.userID!] = moment(new Date()).format(DATE_FORMAT_FROM_SERVER)
  }
}

export const MOCK_MOOD_SERVICE_PROVIDER = (votedOnDays: VotedOnDaysMockData) => {
  return {
    provide: MoodService,
    useValue: new MockMoodService(MOCK_USER_SERVICE_LOGGED_IN_PROVIDER().useValue, votedOnDays)
  }
}
