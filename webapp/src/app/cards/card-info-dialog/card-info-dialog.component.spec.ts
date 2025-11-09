import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CardInfoDialogComponent } from './card-info-dialog.component';
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {
  MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE
} from "../../../../test/app/account/services/impl/mock-board-access.service";
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../test/app/general/services/impl/mock-web-socket.service";
import {By} from "@angular/platform-browser";
import {Color} from "@iplab/ngx-color-picker";
import {Label} from "../../boards/entity/label";
import {MOCK_LABEL_SERVICE_PROVIDER} from "../../../../test/app/boards/services/impl/mock-label.service";
import {LabelService} from "../../boards/services/api/label.service";
import {MatChipsModule} from "@angular/material/chips";
import {Card} from "../enitity/card";

const BOARD_ID = 2;
const EXISTING_LABELS =[
  new Label(1, 'label', '#a61d1d', BOARD_ID),
  new Label(3, 'new', '#7cb9a2', BOARD_ID),
]
const EXISTING_LABEL = new Label(1, 'label', '#a61d1d', BOARD_ID);
describe('CardInfoDialogComponent', () => {
  let component: CardInfoDialogComponent;
  let fixture: ComponentFixture<CardInfoDialogComponent>;
  let labelService: LabelService

  beforeEach(async () => {
    let matDialogService: jasmine.SpyObj<MatDialog>;
    matDialogService = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    await TestBed.configureTestingModule({
      declarations: [ CardInfoDialogComponent ],
      imports: [MatChipsModule],
      providers: [
        {provide: MatDialog, useValue: matDialogService},
        {provide: MatDialogRef, useValue: {}},
        {
          provide: MAT_DIALOG_DATA,
          useValue: new Card(2,"Card","Description",Date.now().toString(), Date.now().toString(),
            null, 0,0,0, [EXISTING_LABELS[0].labelId])
        },
        MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE,
        MOCK_LABEL_SERVICE_PROVIDER({[BOARD_ID]: [EXISTING_LABEL,]}),
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
      ]
    })
    .compileComponents();
    labelService = TestBed.inject(LabelService)
    labelService.startSubscription(BOARD_ID)
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CardInfoDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    labelService.endSubscription()
  })

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('shows label', async (done) => {
    setTimeout(() => {
      fixture.detectChanges()
      const label = fixture.debugElement.query(By.css("mat-chip"))
      expect(label).toBeTruthy()
      expect(Color.from(label.nativeElement.style.backgroundColor).toHexString().toLowerCase())
        .toBe(EXISTING_LABEL.color.toLowerCase())
      done()
    }, 50)
  })
});
