import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AbstractControl, FormControl, FormGroup, Validators} from "@angular/forms";
import {equalValueValidator} from "./equalValidator";
import {ActivatedRoute, Router} from "@angular/router";
import {QUERY_PARAM_RETURN_TO, UserService} from "../services/api/user.service";
import {WebSocketService} from "../../general/services/api/web-socket-service";
import {Subscription} from "rxjs";
import imageCompression from "../browser-image-compression/browser-image-compression";


@Component({
  selector: 'app-create-account',
  templateUrl: './create-account.component.html',
  styleUrls: ['./create-account.component.scss']
})
export class CreateAccountComponent implements OnInit, OnDestroy {
  /**
   * The url to navigate after the account was created and the user is log in
   * @private
   */
  returnTo = "";

  /**
   * Whether the last register try resulted in a UserAlreadyExistException
   */
  userAlreadyExists: boolean = false;

  /**
   * Subscription of {@link UserService.errors}
   * @private
   */
  private errorSubscription?: Subscription

  constructor(
    private router: Router,
    private activatedRoute: ActivatedRoute,
    private userService: UserService,
    private webSocketService: WebSocketService
  ) {
  }

  @ViewChild("fileInput")
  fileInput?: ElementRef<HTMLInputElement>

  removeProfileImage() {
    this.profileImage64 = ""
    this.updateProfileImageBasedOnName()
  }

  /**
   * @default a transparent image
   */
  profileImage: string = ""

  profileImage64: string = ""


  /**
   * Object used as queryParamMap while navigating to /register
   */
  queryParamReturnToObject = {}

  ngOnInit(): void {
    this.webSocketService.disableErrorLogging()
    if (this.activatedRoute.snapshot.queryParamMap.has(QUERY_PARAM_RETURN_TO)) {
      this.returnTo = this.activatedRoute.snapshot.queryParamMap.get(QUERY_PARAM_RETURN_TO)!!;
      this.queryParamReturnToObject = {[QUERY_PARAM_RETURN_TO]: this.returnTo}
    }
    this.errorSubscription = this.userService.errors.subscribe((exception) => {
      if (exception!!.exceptionName == "UserAlreadyExistException") {
        this.userAlreadyExists = true
      } else {
        console.error(exception?.exceptionClass, exception?.message)
      }
    })
    this.userName?.statusChanges.subscribe(() => {
      this.updateProfileImageBasedOnName()
    })
    this.userSurname?.statusChanges.subscribe(() => {
      this.updateProfileImageBasedOnName()
    })
    this.profileImage = this.userService.updateProfileImageBasedOnName("","")
  }

  private updateProfileImageBasedOnName() {
    if (!this.profileImage64) {
      this.profileImage = this.userService.updateProfileImageBasedOnName(this.userName?.value || "",
          this.userSurname?.value?.trim() || "")
    }
  }


  userPassword = new FormControl("", [
    Validators.required,
    Validators.minLength(6),
    Validators.maxLength(150),
    Validators.pattern(/.*[a-z].*/),
    Validators.pattern(/.*[A-Z].*/),
    Validators.pattern(/.*[0-9].*/)
  ]);

  registerFormGroup = new FormGroup({
    email: new FormControl(this.router.getCurrentNavigation()?.extras?.state?.data?.mail ?? "",
      [Validators.email, Validators.required, Validators.maxLength(255)]),
    surname: new FormControl("",[Validators.maxLength(255)]),
    name: new FormControl("", [Validators.required, Validators.maxLength(255)]),
    password: this.userPassword,
    repeatPassword: new FormControl("", [
      Validators.required,
      equalValueValidator(this.userPassword)
    ])
  });

  get userName(): AbstractControl | null {
    return this.registerFormGroup.get('name');
  }

  get userSurname(): AbstractControl | null {
    return this.registerFormGroup.get('surname');
  }

  get userEmail(): AbstractControl | null {
    return this.registerFormGroup.get('email');
  }

  get repeatPassword(): AbstractControl | null {
    return this.registerFormGroup.get('repeatPassword');
  }

  onRegisterRequest(): void {
    if (this.registerFormGroup.valid) {
      this.userAlreadyExists = false;
      this.userService.register(
        this.userEmail?.value!!.toLowerCase(),
        this.userPassword.value!!,
        this.userName?.value!!,
        this.userSurname?.value!!,
        this.profileImage64 || this.profileImage,
        this.router.navigateByUrl.bind(this.router, this.returnTo, {replaceUrl: true})
      )
    }
  }

  handleImageUpload(event: any): void{
    let fr = new FileReader(); // write your own logic
    fr.onload = () => {
      this.profileImage64 = fr.result as string || "";
      if (this.profileImage64) {
        this.profileImage = this.profileImage64
      } else {
        this.updateProfileImageBasedOnName()
      }
      this.fileInput!!.nativeElement.value = ""
    }

    let imageFile = event.target.files[0];
    console.log('originalFile instanceof Blob', imageFile instanceof Blob); // true
    console.log(`originalFile size ${imageFile.size / 1024 / 1024} MB`);

    let options = {
      maxSizeMB: 20,
      maxWidthOrHeight: 1920,
      useWebWorker: true
    }
    imageCompression(imageFile, options)
      .then(function (compressedFile) {
        console.log('compressedFile instanceof Blob', compressedFile instanceof Blob); // true
        console.log(`compressedFile size ${compressedFile.size / 1024 / 1024} MB`); // smaller than maxSizeMB

        if (event?.target?.files[0]) {
          fr.readAsDataURL(compressedFile);
        }
      })
      .catch(function (error) {
        console.log(error.message);
      });
  }

  ngOnDestroy(): void {
    this.errorSubscription?.unsubscribe()
    this.webSocketService.enableErrorLogging()
  }
}
