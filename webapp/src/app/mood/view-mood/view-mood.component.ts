import {AfterViewInit, Component, ElementRef, Inject, OnInit} from '@angular/core';
import {EChartsOption} from "echarts";
import * as moment from "moment";
import {Moment} from "moment";
import {MoodRange} from "../entity/mood-range";
import {MoodService, DATE_FORMAT_FROM_SERVER} from "../services/api/mood.service";
import {MAT_DIALOG_DATA} from "@angular/material/dialog";

const ROW_GAP = 3;
const ROW_HEIGHT = 2;
export const DATE_FORMAT_FOR_GRAPH_No_YEAR = "MM/DD"
export const DATE_FORMAT_FOR_GRAPH_WITH_YEAR = "DD/MM/YYYY"
import {isChrome} from "../../app.module";

@Component({
  selector: 'app-view-mood',
  templateUrl: './view-mood.component.html',
  styleUrls: ['./view-mood.component.scss']
})
export class ViewMoodComponent implements OnInit,AfterViewInit {

  /**
   * The options to define the visual of the graph
   */
  graphOptions?: EChartsOption
  voteCount?: number
  average?: number
  moodCourse?: number

  isChrome = isChrome

  /**
   * Change the span element of a comment in the grid to match the height of the content
   * @param item the div element that wraps a comment-content
   */
  resizeGridItem(item: HTMLDivElement) {
    setTimeout(()=>{
      let rowSpan = Math.ceil((item.querySelector('.commentContent')!
        .getBoundingClientRect().height + ROW_GAP) / (ROW_HEIGHT + ROW_GAP)) + 4 //add 4 for gap
      item.style.gridRowEnd = "span " + rowSpan
    },100)
  }

  /**
   * The first day for the mood range / period to be shown
   */
  startDate: Moment = moment(Date.now()).subtract(6, "days") // - 6 to get with today the last 7 days

  /**
   * The last day for the mood range / period to be shown
   */
  endDate: Moment = moment(Date.now())

  constructor(
    private elem: ElementRef,
    private moodService: MoodService,
    @Inject(MAT_DIALOG_DATA) private boardID: viewMoodData,
  ) {
    //init has to be excluded to callable in the tests
    // noinspection JSIgnoredPromiseFromCall
    this.init()
  }

  /**
   * Triggers a load of the and rendering process of the graph
   */
  init(): Promise<any> {
    let start = this.startDate.startOf("day")
    let end = this.endDate.startOf("day")
    return this.moodService.getMoodData(this.boardID, start, end)
      .then(data =>
        this.updateGraph(data, start, end)
      )
  }

  /**
   * The data to be shown
   */
  data?: MoodRange & { moodChangeDirection?: "increase" | "decrease" | "no change" }

  /**
   * Whether the comments are visible
   */
  showComments: boolean = false

  /**
   * Triggers a fetch and update of the data / visual if {@link startDate} and {@link endDate} are set.
   * Call this function, if the {@link startDate} or {@link endDate} changed
   */
  dateChanged(): Promise<any> {
    if (this.startDate && this.endDate) {
      let start = this.startDate.startOf("day")
      let end = this.endDate.startOf("day")
      return this.moodService.getMoodData(this.boardID, this.startDate, this.endDate)
        .then(data => {
          return this.updateGraph(data, start, end)
        })
    } else {
      return Promise.resolve()
    }
  }

  /**
   * Updates the graph, table and comments with given data
   * @param data the data to be shown
   * @param startDate the first day of the xAxis for the graph
   * @param endDate  the last day of the xAxis for the graph
   */
  updateGraph(data: MoodRange, startDate: Moment, endDate: Moment) {
    this.graphOptions = {
      grid: {
        top: 10,
        left: 20,
        right: 20,
        bottom: 20
      },
      series: {
        type: "line",
        cursor: "default",
        data: data.days.map(
          day => [moment(day.date, DATE_FORMAT_FROM_SERVER).toISOString(), day.value]),
        smooth: 0.4,
        color: "#aab582",
        areaStyle: {
          color: "rgba(170,181,130,0.3)"
        },
      },
      dataset: {
        source: {}
      },
      yAxis: {
        type: 'value',
        splitLine: {
          lineStyle: {
            color: 'lightgrey'
          }
        }
      },
      xAxis: {
        min: startDate.toISOString(),
        max: endDate.toISOString(),
        type: "time",
        axisLabel: {
          formatter: (a: number) => {
            return moment(a).format(DATE_FORMAT_FOR_GRAPH_No_YEAR)
          }
        },
        axisTick: {
          show: false
        }
      },
      tooltip: {
        trigger: 'item',
        axisPointer: {
          type: 'line'
        }
      }
    }
    for (let comment of data.comments){
      comment.date = moment(comment.date,DATE_FORMAT_FROM_SERVER).format(DATE_FORMAT_FOR_GRAPH_WITH_YEAR)
    }
    this.data = data
    if (this.data.moodCourse > 0) {
      this.data.moodChangeDirection = "increase"
    } else if (this.data.moodCourse < 0) {
      this.data.moodChangeDirection = "decrease"
    } else {
      this.data.moodChangeDirection = "no change"
    }
    // resize the comments after the comments got drawn
    setTimeout(() => {
      let commentElements = this.elem.nativeElement.querySelectorAll('.comment')
      for (let commentElement of commentElements) {
        this.resizeGridItem(commentElement)
      }
    })
  }

  ngOnInit(): void {

  }

  ngAfterViewInit(): void {
    // workaround to bypass the view encapsulation of the mat-form-field
    this.elem.nativeElement.querySelector('.dateInput .mat-form-field-flex')
      .style.background = "unset"
  }
}

export type viewMoodData = number
