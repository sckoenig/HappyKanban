import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ForgotPasswordComponent } from './forgot-password.component';
import {MatSnackBar} from "@angular/material/snack-bar";
import {MOCK_USER_SERVICE_PROVIDER} from "../../../../test/app/account/services/impl/mock-user.service";
import {RouterTestingModule} from "@angular/router/testing";
import {ActivatedRoute} from "@angular/router";
import {BehaviorSubject} from "rxjs";

describe('ForgotPasswordComponent', () => {
  let component: ForgotPasswordComponent;
  let fixture: ComponentFixture<ForgotPasswordComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ ForgotPasswordComponent ],
      imports: [RouterTestingModule.withRoutes([])],
      providers:[
        {
          provide: ActivatedRoute,
          useValue: {
            params: new BehaviorSubject({}),
          }
        },
        MOCK_USER_SERVICE_PROVIDER(),
        {
          provide: MatSnackBar, useValue: {}
        }
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ForgotPasswordComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
