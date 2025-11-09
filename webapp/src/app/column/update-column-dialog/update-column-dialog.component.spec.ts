import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UpdateColumnDialogComponent } from './update-column-dialog.component';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../test/app/general/services/impl/mock-web-socket.service";
import {MOCK_USER_SERVICE_LOGGED_IN_PROVIDER} from "../../../../test/app/account/services/impl/mock-user.service";
import {COLUMN_SERVICE_PROVIDER} from "../../app.module";
import { MatSnackBar } from '@angular/material/snack-bar';

describe('UpdateColumnDialogComponent', () => {
  let component: UpdateColumnDialogComponent;
  let fixture: ComponentFixture<UpdateColumnDialogComponent>;

  beforeEach(async () => {
    let matDialogService: jasmine.SpyObj<MatDialog>;
    matDialogService = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    await TestBed.configureTestingModule({
      declarations: [ UpdateColumnDialogComponent ],
      providers: [
        {provide: MatDialog, useValue: matDialogService},
        {provide: MatDialogRef, useValue: {}},
        {provide: MAT_DIALOG_DATA, useValue: {}},
        {provide: MatSnackBar, useValue: {}},
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER(),
        COLUMN_SERVICE_PROVIDER
      ]
    })
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UpdateColumnDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
