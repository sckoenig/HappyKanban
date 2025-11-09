import {ComponentFixture, TestBed} from '@angular/core/testing';

import {CreateOrUpdateLabelDialogData, UpdateLabelComponent} from './update-label.component';
import {LABEL_SERVICE_PROVIDER} from "../../../app.module";
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {MatDialogMock} from "../../../../../test/app/general/dialog-mock";
import {Label} from "../../entity/label";
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../../test/app/general/services/impl/mock-web-socket.service";

describe('UpdateLabelComponent', () => {
  let component: UpdateLabelComponent;
  let fixture: ComponentFixture<UpdateLabelComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [UpdateLabelComponent],
      providers: [
        {provide: MatDialogRef, useValue: {}},
        LABEL_SERVICE_PROVIDER,
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        {
          provide: MatDialog,
          useClass: MatDialogMock
        },
        {provide: MAT_DIALOG_DATA, useValue: {
            isEdit: false,
            out: { color: "" },
            in: { label: new Label(1,"","red",1) }
          } as CreateOrUpdateLabelDialogData},
      ]
    })
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UpdateLabelComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
