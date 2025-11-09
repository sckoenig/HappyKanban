import {ComponentFixture, TestBed} from '@angular/core/testing';

import {CardComponent} from './card.component';
import {MatDialog} from "@angular/material/dialog";
import {Card} from "../enitity/card";
import {MatSnackBar} from "@angular/material/snack-bar";
import {CARD_SERVICE_PROVIDER} from "../../app.module";
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../test/app/general/services/impl/mock-web-socket.service";
import {BoardAccessService} from "../../account/services/api/board-access.service";
import {
  MEMBER_OF_BOARDS,
  MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE
} from "../../../../test/app/account/services/impl/mock-board-access.service";
import {By} from "@angular/platform-browser";
import {MOCK_LABEL_SERVICE_PROVIDER} from "../../../../test/app/boards/services/impl/mock-label.service";
import {Label} from "../../boards/entity/label";
import {MatChipsModule} from "@angular/material/chips";
import {LabelService} from "../../boards/services/api/label.service";
import {Color} from "@iplab/ngx-color-picker";


const BOARD_ID = 2;
const EXISTING_LABEL = new Label(1, 'label', '#a61d1d', BOARD_ID);
describe('CardComponent', () => {
  let component: CardComponent;
  let componentWithAssignee: CardComponent;
  let fixture: ComponentFixture<CardComponent>;
  let fixtureWithAssignee: ComponentFixture<CardComponent>;
  let boardAccessService: BoardAccessService
  let labelService: LabelService

  beforeEach(async () => {
    let matDialogService: jasmine.SpyObj<MatDialog>;
    matDialogService = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    await TestBed.configureTestingModule({
      declarations: [CardComponent],
      imports: [MatChipsModule],
      providers: [
        MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE,
        {provide: MatDialog, useValue: matDialogService},
        {provide: MatSnackBar, useValue: {}},
        CARD_SERVICE_PROVIDER,
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        MOCK_LABEL_SERVICE_PROVIDER({[BOARD_ID]: [EXISTING_LABEL]})
      ]
    })
      .compileComponents();
    labelService = TestBed.inject(LabelService)
    labelService.startSubscription(BOARD_ID)
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CardComponent);
    fixtureWithAssignee = TestBed.createComponent(CardComponent);
    component = fixture.componentInstance;
    componentWithAssignee = fixtureWithAssignee.componentInstance;
    boardAccessService = TestBed.inject(BoardAccessService)
    boardAccessService.startSubscription(BOARD_ID)
    component.data = new Card(1, "", "", new Date().toTimeString(),
      new Date().toTimeString(), null, 1, 0, 0, [EXISTING_LABEL.labelId])
    componentWithAssignee.data = new Card(2, "", "", new Date().toTimeString(), new Date().toTimeString(),
      MEMBER_OF_BOARDS[BOARD_ID][1].account.id!!, 1, 0, 0, [])
    fixtureWithAssignee.detectChanges();
    fixture.detectChanges();
  });

  afterEach(() => {
    boardAccessService.endSubscription()
    labelService.endSubscription()
  })

  it('should create', () => {
    expect(component).toBeTruthy();
    expect(componentWithAssignee).toBeTruthy();
  });

  it('shows profile picture', async (done) => {
    fixtureWithAssignee.whenStable().then(() => {
      const assigneeImage = fixtureWithAssignee.debugElement.query(By.css(".userImg"))
      expect(assigneeImage).toBeTruthy()
      expect(assigneeImage.nativeElement.src).toBe(MEMBER_OF_BOARDS[BOARD_ID][1].account.profilePicture)
      done()
    })
  })

  it('shows label', async (done) => {
    fixture.whenStable().then(() => {
      fixture.detectChanges()
      const label = fixture.debugElement.query(By.css("mat-chip"))
      expect(label).toBeTruthy()
      expect(Color.from(label.nativeElement.style.backgroundColor).toHexString().toLowerCase())
        .toBe(EXISTING_LABEL.color.toLowerCase())
      done()
    })
  })
});
