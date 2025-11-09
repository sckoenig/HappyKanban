import {ComponentFixture, fakeAsync, flush, TestBed} from '@angular/core/testing';

import {BoardMembersComponent} from './board-members.component';
import {
  MOCK_USER_SERVICE_LOGGED_IN_PROVIDER,
  MOCK_USERS
} from "../../../../test/app/account/services/impl/mock-user.service";
import {
  MEMBER_OF_BOARDS,
  MOCK_BOARD_ACCESS_SERVICE_PROVIDER, MockBoardAccessService
} from "../../../../test/app/account/services/impl/mock-board-access.service";
import {By} from "@angular/platform-browser";
import {UserService} from "../services/api/user.service";
import {BoardAccessService} from "../services/api/board-access.service";
import {MatDialog, MatDialogRef} from "@angular/material/dialog";
import {MatSelectModule} from "@angular/material/select";
import {MatFormFieldModule} from "@angular/material/form-field";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {BrowserAnimationsModule} from "@angular/platform-browser/animations";

const TEST_BOARD_ID = 2;

describe('BoardMembersComponent', () => {
  let component: BoardMembersComponent;
  let fixture: ComponentFixture<BoardMembersComponent>;
  let userService: UserService
  let memberService: BoardAccessService

  beforeEach(async () => {
    let matDialogService: jasmine.SpyObj<MatDialog>;
    matDialogService = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    await TestBed.configureTestingModule({
      declarations: [BoardMembersComponent],
      providers: [
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER(),
        MOCK_BOARD_ACCESS_SERVICE_PROVIDER,
        {provide: MatDialog, useValue: matDialogService},
        {provide: MatDialogRef, useValue: {}},
      ],
      imports: [
        ReactiveFormsModule,
        MatFormFieldModule,
        MatSelectModule,
        FormsModule,
        BrowserAnimationsModule
      ]
    })
      .compileComponents();
    userService = TestBed.inject(UserService)
    memberService = TestBed.inject(BoardAccessService);
    (memberService as MockBoardAccessService).init(userService)
    memberService.startSubscription(TEST_BOARD_ID) // see MEMBER_OF_BOARDS
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(BoardMembersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('can change all but own role', () => {
    expect(memberService.ownRole.role).withContext("config is correct").toBe("ADMIN");
    let foundOwn = false
    let memberRows = fixture.debugElement.queryAll(By.css('tr.memberRole'))
    for (let row of memberRows) {
      let isOwn = row.query(By.css(".mail")).nativeElement.innerText == MOCK_USERS[0].email
      let roleSelect = row.query(By.css('.mat-select'))
      if (isOwn) {
        if (roleSelect) {
          expect(roleSelect.nativeElement).toHaveClass("mat-select-disabled")
        }
        foundOwn = true
      } else {
        expect(roleSelect).toBeTruthy()
        expect(roleSelect.nativeElement).not.toHaveClass("mat-select-disabled")
      }
    }
    expect(foundOwn).toBeTrue()
  });

  it('non admins cannot invite or remove users', fakeAsync(() => {
    MOCK_USERS.push(MEMBER_OF_BOARDS[TEST_BOARD_ID][1].account)
    userService.login(MEMBER_OF_BOARDS[TEST_BOARD_ID][1].account.email, "pw")
    setTimeout( () => {
      expect(memberService.ownRole.role).withContext("config is correct").not.toBe("ADMIN");
      fixture.detectChanges()
      expect(fixture.debugElement.query(By.css('.removeBut'))).toBeFalsy()
      expect(fixture.debugElement.query(By.css('.inviteBut '))).toBeFalsy()
    })
    flush()
  }));

  it('admins can invite or remove users', fakeAsync(() => {
    expect(memberService.ownRole.role).withContext("config is correct").toBe("ADMIN");
    expect(fixture.debugElement.query(By.css('.removeBut'))).toBeTruthy()
    expect(fixture.debugElement.query(By.css('.inviteBut '))).toBeTruthy()
  }));
});
