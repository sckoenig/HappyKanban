import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ResetPasswordComponent } from './reset-password.component';
import {ActivatedRoute} from "@angular/router";
import {BehaviorSubject} from "rxjs";
import {MatSnackBar} from "@angular/material/snack-bar";
import {RouterTestingModule} from "@angular/router/testing";
import {MOCK_USER_SERVICE_PROVIDER} from "../../../../test/app/account/services/impl/mock-user.service";

describe('ResetPasswordComponent', () => {
  let component: ResetPasswordComponent;
  let fixture: ComponentFixture<ResetPasswordComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ ResetPasswordComponent ],
      imports: [RouterTestingModule.withRoutes([])],
      providers:[
        MOCK_USER_SERVICE_PROVIDER(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: new BehaviorSubject({}),
          }
        },
        {
          provide: MatSnackBar, useValue: {}
        }
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ResetPasswordComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
