import {ComponentFixture, TestBed} from '@angular/core/testing';

import {ChangePasswordDialogComponent, ChangePasswordDialogData} from './change-password-dialog.component';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {MOCK_USERS} from "../../../../test/app/account/services/impl/mock-user.service";

describe('ChangePasswordDialogComponent', () => {
  let component: ChangePasswordDialogComponent;
  let fixture: ComponentFixture<ChangePasswordDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ChangePasswordDialogComponent],
      providers: [
        {
          provide: MAT_DIALOG_DATA, useValue: {
            userId: MOCK_USERS[0].id,
            passwordWasWrong: false
          } as ChangePasswordDialogData
        },
        {provide: MatDialogRef, useValue: {}},
      ]
    })
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ChangePasswordDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
