import { Component, OnInit } from '@angular/core';
import {isChrome} from "../../app.module";

@Component({
  selector: 'app-privacy-policy',
  templateUrl: './privacy-policy.component.html',
  styleUrls: ['./privacy-policy.component.scss']
})
export class PrivacyPolicyComponent implements OnInit {
  isChrome = isChrome
  constructor() { }

  ngOnInit(): void {
  }

}
