import { ComponentFixture, TestBed } from '@angular/core/testing';

import {LeaveBoardDialogComponent, LeaveBoardDialogData} from './leave-board-dialog.component';
import {
  MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE
} from "../../../../test/app/account/services/impl/mock-board-access.service";
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {MOCK_USERS} from "../../../../test/app/account/services/impl/mock-user.service";

describe('LeaveBoardDialogComponent', () => {
  let component: LeaveBoardDialogComponent;
  let fixture: ComponentFixture<LeaveBoardDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ LeaveBoardDialogComponent ],
      providers: [
        MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE,
        {provide: MAT_DIALOG_DATA, useValue: {userId:MOCK_USERS[0].id, boardID:1 } as LeaveBoardDialogData},
        {provide: MatDialogRef, useValue: {}},
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(LeaveBoardDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
