import {ComponentFixture, TestBed} from '@angular/core/testing';

import { UpdateBoardComponent } from './update-board.component';
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../../test/app/general/services/impl/mock-web-socket.service";
import {BOARD_SERVICE_PROVIDER} from "../../../app.module";
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {
  MOCK_USER_SERVICE_LOGGED_IN_PROVIDER
} from "../../../../../test/app/account/services/impl/mock-user.service";

describe('UpdateBoardComponent', () => {
  let component: UpdateBoardComponent;
  let fixture: ComponentFixture<UpdateBoardComponent>;

  beforeEach(async () => {
    let matDialogService: jasmine.SpyObj<MatDialog>;
    matDialogService = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    await TestBed.configureTestingModule({
      declarations: [ UpdateBoardComponent ],
      providers: [
        {provide: MatDialog, useValue: matDialogService},
        {provide: MatDialogRef, useValue: {}},
        {provide: MAT_DIALOG_DATA, useValue: {}},
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER(),
        BOARD_SERVICE_PROVIDER
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UpdateBoardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
