import {Component, OnDestroy, OnInit} from '@angular/core';
import {AbstractControl, FormControl, FormGroup, Validators} from "@angular/forms";
import {ActivatedRoute, Router} from "@angular/router";
import {QUERY_PARAM_RETURN_TO, UserService} from "../services/api/user.service";
import {Subscription} from "rxjs";
import {WebSocketService} from "../../general/services/api/web-socket-service";

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent implements OnInit, OnDestroy {
  private returnTo = "";

  wrongCredentials: boolean = false

  constructor(
    private router: Router,
    private activatedRoute: ActivatedRoute,
    private userService: UserService,
    private webSocketService: WebSocketService
  ) {

  }

  /**
   * Subscription of {@link UserService.errors}
   * @private
   */
  private errorSubscription?: Subscription

  /**
   * Object used as queryParamMap while navigating to /register
   */
  queryParamReturnToObject = {}

  ngOnInit(): void {
    this.webSocketService.disableErrorLogging()
    if (this.activatedRoute.snapshot.queryParamMap.has(QUERY_PARAM_RETURN_TO)) {
      this.returnTo = this.activatedRoute.snapshot.queryParamMap.get(QUERY_PARAM_RETURN_TO)!!
      this.queryParamReturnToObject = {[QUERY_PARAM_RETURN_TO]: this.returnTo}
    }
    this.errorSubscription = this.userService.errors.subscribe((exception) => {
      if (exception!!.exceptionName == "BadCredentialsException") {
        this.wrongCredentials = true
      } else {
        console.error(exception?.exceptionClass, exception?.message)
      }
    })
  }

  loginGroup = new FormGroup({
    email: new FormControl(this.router.getCurrentNavigation()?.extras?.state?.data?.mail ?? "",
      [
        Validators.email,
        Validators.required
      ]
    ),
    password: new FormControl("", [
        Validators.required
      ]
    )
  })

  get userEmail(): AbstractControl {
    return this.loginGroup.get('email')!!;
  }

  get userPassword(): AbstractControl {
    return this.loginGroup.get('password')!!;
  }

  onLoginRequest(): void {
    if (this.loginGroup.valid) {
      this.wrongCredentials = false
      this.userService.login(
        this.userEmail.value.toLowerCase(),
        this.userPassword.value,
        this.router.navigateByUrl.bind(this.router, this.returnTo, {replaceUrl: true})
      )
    }
  }

  ngOnDestroy(): void {
    this.errorSubscription?.unsubscribe()
    this.webSocketService.enableErrorLogging()
  }
}
