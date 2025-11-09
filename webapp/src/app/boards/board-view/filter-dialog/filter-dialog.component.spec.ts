import { ComponentFixture, TestBed } from '@angular/core/testing';

import {FilterDialogComponent, FilterDialogData} from './filter-dialog.component';
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";
import {LABEL_SERVICE_PROVIDER} from "../../../app.module";
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../../test/app/general/services/impl/mock-web-socket.service";
import {
  MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE
} from "../../../../../test/app/account/services/impl/mock-board-access.service";
import {MatAutocompleteModule} from "@angular/material/autocomplete";

const BOARD_ID = 1
describe('FilterDialogComponent', () => {
  let component: FilterDialogComponent;
  let fixture: ComponentFixture<FilterDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ FilterDialogComponent ],
      imports: [MatAutocompleteModule],
      providers: [
        {provide: MatDialogRef, useValue: {}},
        {provide: MAT_DIALOG_DATA, useValue: {
          state: {
            visibleLabelsFilter: [],
            titleFilter: "",
            assigneeFilter: [],
          },
          boardId: BOARD_ID} as FilterDialogData},
        LABEL_SERVICE_PROVIDER,
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        MOCK_BOARD_ACCESS_SERVICE_PROVIDER_WITH_OWN_USER_SERVICE
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FilterDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
