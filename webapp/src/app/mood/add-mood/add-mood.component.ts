import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'app-add-mood',
  templateUrl: './add-mood.component.html',
  styleUrls: ['./add-mood.component.scss']
})
export class AddMoodComponent implements OnInit {

  constructor() { }
  ratings: number[] = [1,2,3,4,5,6,7,8,9,10]
  selectedMood?: number
  comment: string = ""

  selectMood(mood: number): void{
    this.selectedMood = mood
  }

  ngOnInit(): void {
  }

}
export type givenMood={mood: number, comment: string}
