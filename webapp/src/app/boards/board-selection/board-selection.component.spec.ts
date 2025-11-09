import {ComponentFixture, fakeAsync, TestBed, tick} from '@angular/core/testing';

import {BoardSelectionComponent} from './board-selection.component';
import {
  WebSocketServiceMock
} from "../../../../test/app/general/services/impl/mock-web-socket.service";
import {BOARD_SERVICE_PROVIDER} from "../../app.module";
import {MatDialog} from "@angular/material/dialog";
import {Board} from "../entity/board";
import {WebSocketService} from "../../general/services/api/web-socket-service";
import {
  MOCK_USERS,
  MOCK_USER_SERVICE_LOGGED_IN_PROVIDER
} from "../../../../test/app/account/services/impl/mock-user.service";
import {By} from "@angular/platform-browser";
import {BoardComponent} from "../board/board.component";
import {RouterTestingModule} from "@angular/router/testing";
import {MatSnackBar} from "@angular/material/snack-bar";


describe('BoardSelectionComponent', () => {
  let component: BoardSelectionComponent;
  let fixture: ComponentFixture<BoardSelectionComponent>
  const TEST_BOARDS: Board[] = [{title: "First", id: 1}, {title: "Second", id: 2}]

  beforeEach(async () => {
    let matDialogService: jasmine.SpyObj<MatDialog>;
    matDialogService = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    await TestBed.configureTestingModule({
      imports: [RouterTestingModule],
      declarations: [BoardSelectionComponent, BoardComponent],
      providers: [
        {
          provide: MatSnackBar, useValue: {}
        },
        {provide: MatDialog, useValue: matDialogService},
        {
          provide: WebSocketService,
          useValue: new WebSocketServiceMock({
            "/app/boards/getAll": {
              responseDest: "/topic/privateForUser/" + MOCK_USERS[0].id + "/boards/all",
              data: () => {
                return TEST_BOARDS
              },
              action: () => {
              }
            }
          }, {})
        },
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER(),
        BOARD_SERVICE_PROVIDER
      ]
    })
      .compileComponents()
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(BoardSelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges()
  });

  it('should create', () => {
    expect(component).toBeTruthy()
  });

  it('should render boards', fakeAsync(async () => {
    await fixture.whenRenderingDone()
    tick(10)
    let debugElements = fixture.debugElement.queryAll(By.css('.cardComponent'));
    expect(debugElements).toHaveSize(TEST_BOARDS.length)
    let titles = debugElements
      .map(board => {
        return board.query(By.css('.boardTitle')).nativeElement.innerText
      })
    for (let board of TEST_BOARDS) {
      expect(titles).toContain(board.title)
    }
  }))
});
