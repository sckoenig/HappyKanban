import {ComponentFixture, TestBed} from '@angular/core/testing';

import {LabelsComponent} from './labels.component';
import {MatDialog, MatDialogRef} from "@angular/material/dialog";
import {LABEL_SERVICE_PROVIDER} from "../../app.module";
import {MatDialogMock} from "../../../../test/app/general/dialog-mock";
import {MOCK_USER_SERVICE_LOGGED_IN_PROVIDER} from "../../../../test/app/account/services/impl/mock-user.service";
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../test/app/general/services/impl/mock-web-socket.service";

describe('LabelsComponent', () => {
  let component: LabelsComponent;
  let fixture: ComponentFixture<LabelsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [LabelsComponent],
      providers: [
        {provide: MatDialogRef, useValue: {}},
        LABEL_SERVICE_PROVIDER,
        {
          provide: MatDialog,
          useClass: MatDialogMock
        },
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER(),
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
      ]
    })
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(LabelsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
