import {Component, OnInit} from '@angular/core';
import {getLocalization} from "../../localization";
import {ActivatedRoute, Router} from "@angular/router";
import {QUERY_PARAM_RETURN_TO, UserService} from "../services/api/user.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {Subscription} from "rxjs";
import {FormControl, Validators} from "@angular/forms";

@Component({
  selector: 'app-forgot-password',
  templateUrl: './forgot-password.component.html',
  styleUrls: ['./forgot-password.component.scss']
})
export class ForgotPasswordComponent implements OnInit {

  private local = getLocalization()

  constructor(
    private router: Router,
    private activatedRoute: ActivatedRoute,
    private userService: UserService,
    private snackbar: MatSnackBar
  ) {
    this.emailControl = new FormControl(this.router.getCurrentNavigation()?.extras?.state?.data?.mail ?? "",
      [
        Validators.email,
        Validators.required
      ])
  }

  /**
   * Subscription of {@link UserService.errors}
   * @private
   */
  private errorSubscription?: Subscription


  ngOnInit(): void {
  }

  emailControl: FormControl;

  sendMail() {
    this.userService.requestResetPassword(this.emailControl.value)
    this.snackbar.open(this.local.mailSent, this.local.close, {duration: 3000})
    this.emailControl.reset()
  }

  ngOnDestroy(): void {
    this.errorSubscription?.unsubscribe()
  }

}
