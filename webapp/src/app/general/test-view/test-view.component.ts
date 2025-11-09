import { Component, OnInit } from '@angular/core';
import {MatDialog} from "@angular/material/dialog";
import {ViewMoodComponent} from "../../mood/view-mood/view-mood.component";

@Component({
  selector: 'app-test-view',
  templateUrl: './test-view.component.html',
  styleUrls: ['./test-view.component.scss']
})
export class TestViewComponent implements OnInit {

  constructor(private dialog: MatDialog) { }

  ngOnInit(): void {
    this.dialog.open(ViewMoodComponent)
  }

}
