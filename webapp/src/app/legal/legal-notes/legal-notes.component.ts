import { Component, OnInit } from '@angular/core';
import {isChrome} from "../../app.module";

@Component({
  selector: 'app-legal-notes',
  templateUrl: './legal-notes.component.html',
  styleUrls: ['./legal-notes.component.scss']
})
export class LegalNotesComponent implements OnInit {

  isChrome = isChrome
  constructor() { }

  ngOnInit(): void {
    console.log(isChrome)
  }

}
