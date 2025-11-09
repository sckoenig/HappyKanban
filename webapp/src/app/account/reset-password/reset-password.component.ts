import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from "@angular/router";
import {first} from "rxjs/operators";
import {FormControl, FormGroup, Validators} from "@angular/forms";
import {equalValueValidator} from "../create-account/equalValidator";
import {UserService} from "../services/api/user.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {getLocalization} from "../../localization";

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.scss']
})
export class ResetPasswordComponent implements OnInit {

  email: string = ""
  key: string = ""
  local = getLocalization()

  userPassword = new FormControl("", [
    Validators.required,
    Validators.minLength(6),
    Validators.maxLength(150),
    Validators.pattern(/.*[a-z].*/),
    Validators.pattern(/.*[A-Z].*/),
    Validators.pattern(/.*[0-9].*/)
  ])

  repeatPassword = new FormControl("", [equalValueValidator(this.userPassword)])

  formGroup = new FormGroup({
    userPassword: this.userPassword,
    repeatPassword: this.repeatPassword
  })

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private userService: UserService,
    private snackbar: MatSnackBar
  ) {
    route.params.pipe(first()).subscribe((params) => {
      this.email = params.email
      this.key = params.key
    })
  }

  resetPassword() {
    this.userService.resetPassword(this.email, this.key, this.userPassword.value).then(() => {
      this.snackbar.open("Password changed", this.local.close, {duration: 2000})
      this.router.navigate(["/login"],{state:{data:{mail:this.email}}})
    }, (error) => {
      this.snackbar.open(error,  this.local.close, {duration: 2000})
    })
  }

  ngOnInit(): void {
  }

}
