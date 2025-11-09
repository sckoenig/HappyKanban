import { Component, OnInit } from '@angular/core';
import {environment} from "../../environments/environment";

@Component({
  selector: 'app-app-footer',
  templateUrl: './app-footer.component.html',
  styleUrls: ['./app-footer.component.scss']
})
export class AppFooterComponent implements OnInit {

  ppLink = environment.websiteUrl+"privacy-policy"
  legalNoticeLink = environment.websiteUrl+"legal-notice"
  attributionsLink = environment.websiteUrl+"attributions"
  constructor() { }

  ngOnInit(): void {
  }

}
