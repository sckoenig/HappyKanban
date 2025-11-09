import {ComponentFixture, fakeAsync, TestBed, tick} from '@angular/core/testing';

import { NavBarComponent } from './nav-bar.component';
import {By} from "@angular/platform-browser";
import {
  MOCK_USER_SERVICE_LOGGED_IN_PROVIDER,
  MOCK_USERS
} from "../../../../test/app/account/services/impl/mock-user.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {MatDialog} from "@angular/material/dialog";

describe('NavBarComponent', () => {
  let component: NavBarComponent;
  let fixture: ComponentFixture<NavBarComponent>;

  beforeEach(async () => {
    let matDialogService: jasmine.SpyObj<MatDialog>;
    matDialogService = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    await TestBed.configureTestingModule({
      declarations: [ NavBarComponent ],
      providers: [
        {
          provide: MatSnackBar, useValue: {}
        },
        {provide: MatDialog, useValue: matDialogService},
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER()
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(NavBarComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('shows username', fakeAsync(async () => {
    await fixture.whenRenderingDone()
    tick(10)
    let userName = fixture.debugElement.query(By.css(".userName"))
    expect(userName?.nativeElement).toBeTruthy()
    expect(userName.nativeElement.innerText)
      .toBe(MOCK_USERS[0].name + " " + MOCK_USERS[0].surname)
  }))
});
