import {Component, Inject, Input, OnInit, Optional} from '@angular/core';
import {MAT_DIALOG_DATA} from "@angular/material/dialog";

const MAIL_REGEXP = "(?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])"

@Component({
  selector: 'app-simple-input-dialog',
  templateUrl: './simple-input-dialog.component.html',
  styleUrls: ['./simple-input-dialog.component.scss']
})
export class SimpleInputDialogComponent implements OnInit {

  mailRegexp:RegExp
  allowValue = false;
  public data:SimpleInputDialogData = {value: ""} as SimpleInputDialogData
  @Input("data") passedData?:SimpleInputDialogData
  constructor(
    @Optional() @Inject(MAT_DIALOG_DATA) private injectedData?: SimpleInputDialogData,
  ) {
    this.mailRegexp = new RegExp(MAIL_REGEXP)
  }

  ngOnInit(): void {
    this.data =  this.passedData || this.injectedData || {value: ""} as SimpleInputDialogData
    if (!this.data.validValue){
      this.data.validValue = "any"
    }
    this.validateValue()
  }


  validateValue() {
    switch (this.data.validValue){
      case "any":
        this.allowValue = true
        break
      case "notEmpty":
        this.allowValue = this.data.value.length != 0
        break
      case "notBlank":
        this.allowValue = this.data.value.trim().length != 0
        break
      case "email":
        this.allowValue = this.mailRegexp.test(this.data.value.toLowerCase())
        break
      default:
        this.allowValue = true
        break
    }
    if (this.data.value.length > this.data.maxLength){
      this.allowValue = false
    }
  }

}

export type SimpleInputDialogData={
  value: string
  title: string
  content?: string
  action: string
  label: string
  placeholder: string
  maxLength: number
  validValue:"any"|"notEmpty"|"notBlank" | undefined | "email"
}
