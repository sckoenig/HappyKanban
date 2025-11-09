import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ColumnComponent } from './column.component';
import {BOARD_SERVICE_PROVIDER} from "../../app.module";
import { EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER } from 'test/app/general/services/impl/mock-web-socket.service';
import {MOCK_USER_SERVICE_LOGGED_IN_PROVIDER} from "../../../../test/app/account/services/impl/mock-user.service";
import {Column} from "../entity/column";
import {MatDialog} from "@angular/material/dialog";
import {
  MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE
} from "../../../../test/app/account/services/impl/mock-board-access.service";
import { MOCK_CARD_SERVICE_PROVIDER } from 'test/app/cards/services/impl/mock-card.service';
import {Card} from "../../cards/enitity/card";
import {By} from "@angular/platform-browser";
import * as _ from "lodash";

describe('ColumnComponent', () => {
  let component: ColumnComponent;
  let fixture: ComponentFixture<ColumnComponent>;
  const COLUMN_ID = 1;

  beforeEach(async () => {
    let matDialogService: jasmine.SpyObj<MatDialog>;
    matDialogService = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    await TestBed.configureTestingModule({
      declarations: [ ColumnComponent ],
      providers:[
        BOARD_SERVICE_PROVIDER,
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER(),
        MOCK_CARD_SERVICE_PROVIDER({[COLUMN_ID]: [
          new Card(2,"Test Card","Test Card",
            Date.now().toString(),Date.now().toString(),null, COLUMN_ID, 0,0, []),
          ]}),
        {provide: MatDialog, useValue: matDialogService},
        MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ColumnComponent);
    component = fixture.componentInstance;
    component.data = new Column(COLUMN_ID,"", 0)
    component.board = {
      title: "",
      id: 1
    }
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('if collapsed, cards should not be visible', () => {
    component.collapsed = true
    fixture.detectChanges()
    let width = Number(_.trim(window.getComputedStyle(fixture.debugElement
      .query(By.css('.controlRow')).nativeElement).getPropertyValue("width"), "px"))
    expect(width).toBeLessThan(50)
  })
});
