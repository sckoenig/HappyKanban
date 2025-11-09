import { Injectable } from '@angular/core';
import {MoodData, MoodService, DATE_FORMAT_FROM_SERVER} from "../api/mood.service";
import {MoodRange} from "../../entity/mood-range";
import {WebSocketService} from "../../../general/services/api/web-socket-service";
import {Moment} from "moment";
import {UserService} from "../../../account/services/api/user.service";

@Injectable({
  providedIn: 'root'
})
export class MoodImplService extends MoodService{

  constructor(
    private webSocketService: WebSocketService,
    private userService: UserService

  ) {
    super()
    userService.currentUser.subscribe(user => {
      if(user){
        this.userID = user.id!
      }
      else{
        this.userID = undefined
      }
    });
  }

  private userID?: number

  getMoodData(boardID:number, startDate: Moment, endDate: Moment): Promise<MoodRange> {
    return new Promise<MoodRange>((resolve, error) => {
      let timeout:number|undefined = undefined;
      let moodDataStompSubscription = this.webSocketService.subscribeUserDest("/queue/mood/"+boardID+"/moodData", message => {
        this.webSocketService.unsubscribe(moodDataStompSubscription!.id)
        if(timeout) {
          clearTimeout(timeout)
          resolve(MoodRange.fromJSON(JSON.parse(message.body)))
        }
      })
      timeout = setTimeout(()=>{
        timeout = undefined;
        this.webSocketService.unsubscribe(moodDataStompSubscription!.id)
        error("timeout")
      }, 2000)
      this.webSocketService.send(`/mood/${boardID}/get/${startDate.format(DATE_FORMAT_FROM_SERVER)}`+
        `/${endDate.format(DATE_FORMAT_FROM_SERVER)}`, {})
    });
  }

  sendMoodData(moodData: MoodData): void {
    this.webSocketService.send("/mood/add",moodData,)
  }

  canVote(boardID: number): Promise<boolean> {
    return new Promise<boolean>((resolve, error) => {
      let timeout:number|undefined = undefined;
      let canVoteStompSubscription = this.webSocketService.subscribeUserDest("/queue/mood/"+boardID+"/canVote", message => {
        this.webSocketService.unsubscribe(canVoteStompSubscription!.id)
        if(timeout){
          clearTimeout(timeout)
          resolve(message.body.toLowerCase() == 'true')
        }
      })
      timeout = setTimeout(()=>{
        timeout = undefined;
        this.webSocketService.unsubscribe(canVoteStompSubscription!.id)
        error("timeout")
      }, 2000)
      this.webSocketService.send("/mood/"+ boardID + "/canVote", {})
    })
   ;
  }


}
