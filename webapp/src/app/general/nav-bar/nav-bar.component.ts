import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {UserService} from "../../account/services/api/user.service";
import { Location } from '@angular/common'
import {Account} from "../../account/entity/account";
import {Subscription} from "rxjs";
import {MatDialog} from "@angular/material/dialog";
import {
  UpdateAccountDialogComponent, UpdateAccountDialogData
} from 'src/app/account/update-account-dialog/update-account-dialog.component';
import {
  ChangePasswordDialogComponent,
  ChangePasswordDialogData
} from "../../account/change-password-dialog/change-password-dialog.component";
import {ACCESS_DENIED_EXCEPTION} from "../services/api/web-socket-service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-nav-bar',
  templateUrl: './nav-bar.component.html',
  styleUrls: ['./nav-bar.component.scss']
})
export class NavBarComponent implements OnInit, OnDestroy {

  @Input("backButton") backButton: boolean = false

  @Input("navTitle") navTitle: string = ""

  currentUser?: Account
  accountSubscription?: Subscription
  constructor(
    private userService: UserService,
    private location: Location,
    private dialog:MatDialog,
    private snackBar: MatSnackBar
  ) {
    this.accountSubscription= userService.currentUser.subscribe((user) => {
      this.currentUser = user;
    })
  }

  ngOnInit(): void {
  }

  back(){
    this.location.back();
  }

  ngOnDestroy(): void {
    this.accountSubscription?.unsubscribe()
  }

  updateUserInfo(){
    this.showUpdateAccountDialog(false)
  }

  private showUpdateAccountDialog(isReopen:boolean){
    this.dialog.open(UpdateAccountDialogComponent,{
      data: {
        account: this.currentUser,
        alreadyEnteredWrongPassword: isReopen
      } as UpdateAccountDialogData
      , autoFocus: false
    })
  }

  updatePassword(){
    this.showChangePasswordDialog(false)
  }

  private showChangePasswordDialog(isReopen:boolean){
    this.dialog.open(ChangePasswordDialogComponent,{
      data: {
        userId: this.currentUser?.id,
        passwordWasWrong: isReopen
      } as ChangePasswordDialogData
      , autoFocus: false
    }).afterClosed().subscribe(changed =>{
      if (changed) {
        this.userService.updatePassword(changed).then(()=>{
          this.snackBar.open("Password successfully changed", 'close', {
            duration: 3000
          })
        }, (error)=>{
          if(error == ACCESS_DENIED_EXCEPTION){
            this.showChangePasswordDialog(true)
          }else{
            console.error(error)
          }
        })
      }
    })
  }
}
