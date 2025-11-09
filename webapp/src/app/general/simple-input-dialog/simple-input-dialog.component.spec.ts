import {ComponentFixture, TestBed} from '@angular/core/testing';

import {SimpleInputDialogComponent} from './simple-input-dialog.component';
import {MAT_DIALOG_DATA} from "@angular/material/dialog";

describe('SimpleInputDialogComponent', () => {
  let component: SimpleInputDialogComponent;
  let fixture: ComponentFixture<SimpleInputDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [SimpleInputDialogComponent],
      providers: [
        {
          provide: MAT_DIALOG_DATA, useValue: {
            value: "",
            maxLength: 255
          }
        },
      ]
    })
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(SimpleInputDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
