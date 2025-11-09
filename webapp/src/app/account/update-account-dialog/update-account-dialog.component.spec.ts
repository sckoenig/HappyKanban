import { ComponentFixture, TestBed } from '@angular/core/testing';

import {UpdateAccountDialogComponent, UpdateAccountDialogData} from './update-account-dialog.component';
import { MatSnackBar } from '@angular/material/snack-bar';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {
  MOCK_USER_SERVICE_LOGGED_IN_PROVIDER,
  MOCK_USERS
} from "../../../../test/app/account/services/impl/mock-user.service";
describe('UpdateAccountDialogComponent', () => {
  let component: UpdateAccountDialogComponent;
  let fixture: ComponentFixture<UpdateAccountDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ UpdateAccountDialogComponent ],
      providers:[
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER(),
        {provide: MAT_DIALOG_DATA, useValue: {account:MOCK_USERS[0],
            alreadyEnteredWrongPassword: false } as UpdateAccountDialogData},
        {provide: MatDialogRef, useValue: {}},
        {provide: MatDialog, useValue: {}},
        {provide: MatSnackBar, useValue: {}}
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UpdateAccountDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
