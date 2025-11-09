import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateOrUpdateCardDialogComponent } from './create-or-update-card-dialog.component';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {CARD_SERVICE_PROVIDER, LABEL_SERVICE_PROVIDER} from "../../app.module";
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../test/app/general/services/impl/mock-web-socket.service";
import {
  MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE
} from "../../../../test/app/account/services/impl/mock-board-access.service";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {MatInputModule} from "@angular/material/input";
import {MatFormFieldModule} from "@angular/material/form-field";
import {BrowserAnimationsModule} from "@angular/platform-browser/animations";
import {MatSelectModule} from "@angular/material/select";

describe('CreateOrUpdateCardDialogComponent', () => {
  let component: CreateOrUpdateCardDialogComponent;
  let fixture: ComponentFixture<CreateOrUpdateCardDialogComponent>;

  beforeEach(async () => {
    let matDialogService: jasmine.SpyObj<MatDialog>;
    matDialogService = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    await TestBed.configureTestingModule({
      declarations: [ CreateOrUpdateCardDialogComponent ],
      providers: [
        {provide: MatDialog, useValue: matDialogService},
        {provide: MatDialogRef, useValue: {}},
        {provide: MAT_DIALOG_DATA, useValue: 1},
        MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE,
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        LABEL_SERVICE_PROVIDER,
        CARD_SERVICE_PROVIDER,
      ],
      imports:[
        ReactiveFormsModule,
        MatInputModule,
        MatFormFieldModule,
        BrowserAnimationsModule,
        FormsModule,
        MatSelectModule
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CreateOrUpdateCardDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
