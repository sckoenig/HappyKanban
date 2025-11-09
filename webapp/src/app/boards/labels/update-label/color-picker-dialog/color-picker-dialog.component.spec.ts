import { ComponentFixture, TestBed } from '@angular/core/testing';

import {ColorPickerDialogComponent, ColorPickerDialogData} from './color-picker-dialog.component';
import {Color, ColorPickerModule} from "@iplab/ngx-color-picker";
import {MAT_DIALOG_DATA} from "@angular/material/dialog";
import {LABEL_SERVICE_PROVIDER} from "../../../../app.module";
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../../../test/app/general/services/impl/mock-web-socket.service";

describe('ColorPickerDialogComponent', () => {
  let component: ColorPickerDialogComponent;
  let fixture: ComponentFixture<ColorPickerDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ ColorPickerDialogComponent ],
      imports: [ColorPickerModule],
      providers :[
        LABEL_SERVICE_PROVIDER,
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        {provide: MAT_DIALOG_DATA, useValue: {
          in: Color.from("#000000"),
            out: {color: ""}
          } as ColorPickerDialogData}
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ColorPickerDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
