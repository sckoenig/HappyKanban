import {Component, Inject, OnInit} from '@angular/core';
import {AbstractControl, FormControl, FormGroup, Validators} from "@angular/forms";
import {PasswordDTO} from "../services/api/user.service";
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {equalValueValidator} from "../create-account/equalValidator";
import {initialAsFalse} from "../validators/initiallAsFalseValidator";

@Component({
  selector: 'app-change-password-dialog',
  templateUrl: './change-password-dialog.component.html',
  styleUrls: ['./change-password-dialog.component.scss']
})
export class ChangePasswordDialogComponent implements OnInit {

  constructor(
    private dialogRef: MatDialogRef<ChangePasswordDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data:ChangePasswordDialogData
  ) {}

  ngOnInit(): void {
    this.oldPassword.updateValueAndValidity()
  }

  userPassword = new FormControl("", [
    Validators.required,
    Validators.minLength(6),
    Validators.maxLength(150),
    Validators.pattern(/.*[a-z].*/),
    Validators.pattern(/.*[A-Z].*/),
    Validators.pattern(/.*[0-9].*/)
  ]);

  formGroup = new FormGroup({
    userPassword: this.userPassword,
    repeatPassword: new FormControl("",[equalValueValidator(this.userPassword)]),
    oldPassword: new FormControl("",[Validators.required, initialAsFalse(this.data.passwordWasWrong)])
  })

  get repeatPassword(): AbstractControl {
    return this.formGroup.get('repeatPassword')!!;
  }
  get oldPassword(): AbstractControl {
    return this.formGroup.get('oldPassword')!!;
  }

  update(){
    this.dialogRef.close({
      newPassword: this.userPassword.value,
      oldPassword: this.oldPassword.value,
      accountID: this.data.userId
    }as PasswordDTO )
  }
}

export type ChangePasswordDialogData = {
  userId:number,
  passwordWasWrong:boolean
}
