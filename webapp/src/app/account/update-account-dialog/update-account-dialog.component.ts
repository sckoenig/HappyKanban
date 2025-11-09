import {Component, ElementRef, Inject, OnInit, ViewChild} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {Account, AccountWithPassword} from '../entity/account';
import {DEFAULT_AVATAR_GENERATOR, UserService} from "../services/api/user.service";
import {FormControl, FormGroup, Validators} from "@angular/forms";
import {initialAsFalse} from "../validators/initiallAsFalseValidator";
import {YesNoDialogComponent, YesNoDialogData} from "../../general/yes-no-dialog/yes-no-dialog.component";
import {getLocalization, Localization} from "../../localization";
import {ACCESS_DENIED_EXCEPTION} from "../../general/services/api/web-socket-service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {Subscription} from "rxjs";
import imageCompression from "../browser-image-compression/browser-image-compression";

@Component({
  selector: 'app-update-account-dialog',
  templateUrl: './update-account-dialog.component.html',
  styleUrls: ['./update-account-dialog.component.scss']
})
export class UpdateAccountDialogComponent implements OnInit {

  local: Localization = getLocalization()

  userInfoForm: FormGroup

  currentUser?: Account
  accountSubscription?: Subscription

  previewImage: string
  profileImage64: string = ""

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: UpdateAccountDialogData,
    private userService: UserService,
    private dialogRef: MatDialogRef<UpdateAccountDialogComponent>,
    private dialog: MatDialog,
    private snackBar: MatSnackBar) {
    this.previewImage = data.account.profilePicture
    this.accountSubscription = userService.currentUser.subscribe((user) => {
      this.currentUser = user;
    })
    {
      if (!this.data.account.profilePicture.startsWith(DEFAULT_AVATAR_GENERATOR)){
        this.profileImage64 = data.account.profilePicture
      }
      this.userInfoForm = new FormGroup({
        name: new FormControl(this.data.account.name, [Validators.maxLength(255), Validators.required]),
        surname: new FormControl(this.data.account.surname, [Validators.maxLength(255)]),
        email: new FormControl(this.data.account.email, [Validators.maxLength(255), Validators.email,
          Validators.required]),
        password: new FormControl("", [Validators.required, initialAsFalse(this.data.alreadyEnteredWrongPassword)]),
      })
    }
  }
  @ViewChild("fileInput")
  fileInput?: ElementRef<HTMLInputElement>

  ngOnInit(): void {
    this.password.updateValueAndValidity()
  }

  get name(): FormControl {
    return this.userInfoForm?.get("name") as FormControl
  }

  get surname(): FormControl {
    return this.userInfoForm?.get("surname") as FormControl
  }

  get email(): FormControl {
    return this.userInfoForm?.get("email") as FormControl
  }

  get password(): FormControl {
    return this.userInfoForm?.get("password") as FormControl
  }

  update() {
    const object = this.extractAccount();
    this.dialogRef.close();

    this.userService.updateInfo(object).then(() => {
      this.snackBar.open("Information successfully changed", 'close', {
        duration: 3000
      })
    }, (error) => {
      if (error == ACCESS_DENIED_EXCEPTION) {
        this.showUpdateAccountDialog(true)
      } else {
        console.error(error)
      }
    })
  }

  private showUpdateAccountDialog(isReopen: boolean) {
    this.dialog.open(UpdateAccountDialogComponent, {
      data: {
        account: this.currentUser,
        alreadyEnteredWrongPassword: isReopen
      } as UpdateAccountDialogData
      , autoFocus: false
    })
  }

  delete() {
    const account = this.extractAccount();
    this.dialogRef.close();
    let deleteDialog = this.dialog.open(YesNoDialogComponent, {
      data: {
        title: this.local.deleteAccount_Title,
        content: this.local.deleteAccount_Content,
        no: this.local.cancel,
        yes: this.local.delete
      } as YesNoDialogData
    })
    deleteDialog.afterClosed().subscribe(confirmed => {
      if (!confirmed) {
        return;
      }
      this.userService.deleteAccount(account).then((success) => {
        if (!success) {
          this.snackBar.open("Please leave all boards before deleting your account", 'close', {
            duration: 3000
          })
          return;
        }
        this.userService.logout().then(() => {
          window.location.reload();
        })
      }, (error) => {
        if (error == ACCESS_DENIED_EXCEPTION) {
          this.showUpdateAccountDialog(true);
          return;
        }
        console.error(error);
      })
    })
  }

  private extractAccount() {
    const account: AccountWithPassword = {
      name: this.name.value,
      surname: this.surname.value,
      email: this.email.value,
      profilePicture: this.profileImage64 || this.previewImage,
      id: this.data.account.id,
      password: this.password.value
    }
    return account;
  }

  handleImageUpload(event: any): void{
    let fr = new FileReader();

    fr.onload = () => {
      this.profileImage64 = fr.result as string || "";
      this.fileInput!!.nativeElement.value = ""
    }

    let imageFile = event.target.files[0];
    console.log('originalFile instanceof Blob', imageFile instanceof Blob); // true
    console.log(`originalFile size ${imageFile.size / 1024 / 1024} MB`);

    let options = {
      maxSizeMB: 1,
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
  removeProfileImage() {
    this.profileImage64 = ""
    this.previewImage = this.userService.updateProfileImageBasedOnName(this.currentUser?.name || "" ,
        this.currentUser?.surname || "")
  }

}

export type UpdateAccountDialogData = {
  account: Account,
  alreadyEnteredWrongPassword: boolean
}
