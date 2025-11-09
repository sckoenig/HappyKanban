import {ComponentFixture, fakeAsync, TestBed} from '@angular/core/testing';

import {BoardViewComponent} from './board-view.component';
import {RouterTestingModule} from "@angular/router/testing";
import {
  MOCK_USER_SERVICE_LOGGED_IN_PROVIDER, MOCK_USERS
} from "../../../../test/app/account/services/impl/mock-user.service";
import {BoardService} from "../services/api/board.service";
import {MockBoardService} from "../../../../test/app/boards/services/impl/mock-board.service";
import {ActivatedRoute, Router} from "@angular/router";
import {By} from "@angular/platform-browser";
import {
  WebSocketServiceMock
} from "../../../../test/app/general/services/impl/mock-web-socket.service";
import {BehaviorSubject} from "rxjs";
import {NavBarComponent} from "../../general/nav-bar/nav-bar.component";
import {CARD_SERVICE_PROVIDER, COLUMN_SERVICE_PROVIDER, LABEL_SERVICE_PROVIDER} from "../../app.module";
import {WebSocketService} from "../../general/services/api/web-socket-service";
import {Column} from "../../column/entity/column";
import {ColumnComponent} from "../../column/column/column.component";
import {BoardComponent} from "../board/board.component";
import {MatDialog} from "@angular/material/dialog";
import {MOCK_MOOD_SERVICE_PROVIDER} from "../../../../test/app/mood/services/impl/mock-mood.service";
import {AddMoodComponent} from "../../mood/add-mood/add-mood.component";
import {MoodService} from "../../mood/services/api/mood.service";
import {InfoDialogComponent} from "../../general/info-dialog/info-dialog.component";
import {
  MOCK_BOARD_ACCESS_SERVICE_PROVIDER,
  MockBoardAccessService
} from "../../../../test/app/account/services/impl/mock-board-access.service";
import {BoardAccessService} from "../../account/services/api/board-access.service";
import {UserService} from "../../account/services/api/user.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {MatDialogMock} from "../../../../test/app/general/dialog-mock";
import {MOCK_BOARD_STATE_SERVICE_PROVIDER} from "../../../../test/app/account/services/impl/mock-board-state.service";
import {BoardStateService} from "../../account/services/api/board-state.service";
import {BoardState} from "../../account/entity/BoardState";

const BOARD_NAME = "TestBoard"
const BOARD_ID = 1

describe('BoardViewComponent', () => {
  let component: BoardViewComponent;
  let fixture: ComponentFixture<BoardViewComponent>
  let router: Router
  let moodService: MoodService
  let matDialog:MatDialog
  let boardStateService: BoardStateService


  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [
        BoardViewComponent,
        ColumnComponent,
        NavBarComponent,
        BoardComponent
      ],
      imports: [RouterTestingModule.withRoutes([
        {path: "", pathMatch: "full", redirectTo: "board/" + BOARD_ID},
        {path: "board/:id", component: BoardViewComponent}
      ])],
      providers: [
        LABEL_SERVICE_PROVIDER,
        {
          provide: MatSnackBar, useValue: {}
        },
        {
          provide: MatDialog,
          useClass: MatDialogMock
        },
        {
          provide: ActivatedRoute,
          useValue: {
            params: new BehaviorSubject({id: BOARD_ID}),
          }
        },
        {
          provide: WebSocketService,
          useValue: new WebSocketServiceMock({
            "/app/columns/getAll": {
              responseDest: "/topic/privateForBoard/" + MOCK_USERS[0].id + "/columns/all",
              data: () => {
                return [
                  new Column(1, "Col1", 1),
                  new Column(2, "Col2", 0),
                  new Column(3, "Col3", 2),
                ]
              },
              action: () => {
              }
            }
          }, {})
        },
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER(),
        {
          provide: BoardService,
          useValue: new MockBoardService([{id: BOARD_ID, title: BOARD_NAME}])
        },
        COLUMN_SERVICE_PROVIDER,
        CARD_SERVICE_PROVIDER,
        MOCK_MOOD_SERVICE_PROVIDER({}),
        MOCK_BOARD_ACCESS_SERVICE_PROVIDER,
        MOCK_BOARD_STATE_SERVICE_PROVIDER
      ]
    })
      .compileComponents();
    router = TestBed.inject(Router);
    (TestBed.inject(BoardAccessService) as MockBoardAccessService)
      .init(TestBed.inject(UserService))
    router.initialNavigation()
    matDialog = TestBed.inject(MatDialog)
    moodService = TestBed.inject(MoodService)
    boardStateService = TestBed.inject(BoardStateService)
    await boardStateService.updateBoardState(BOARD_ID, {
      visibleLabelsFilter: [],
      collapsedColumns: [2],
      titleFilter: "",
      assigneeFilter: [],
      sortingDirection: "ASCENDING",
      sortingType: "TITLE"
    } as BoardState)
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(BoardViewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('title should show the name of the board', fakeAsync(async() => {
    await fixture.whenRenderingDone()
    let title = fixture.debugElement.query(By.css('.centerTitle'));
    expect(title?.nativeElement).toBeTruthy()
    expect(title.nativeElement.innerText).toBe(BOARD_NAME);
  }));

  it('column should be shown and in the right order', fakeAsync (async () => {
    await fixture.whenRenderingDone()
    let titlesSpans = fixture.debugElement.queryAll(By.css('app-column'));
    titlesSpans = titlesSpans.map(it => it.query(By.css(".title")))
    expect(titlesSpans).toHaveSize(3)
    let map: { [string: string]: number } = {};
    for (let title of titlesSpans) {
      map[title.nativeElement.innerText] = title.nativeElement.getBoundingClientRect().x
    }
    expect(map["Col2"]).toBeLessThan(map["Col1"])
    expect(map["Col1"]).toBeLessThan(map["Col3"])
  }))

  it('user can vote once peer day', async (done) => {
    const popup = fixture.debugElement.query(By.css("#moodPopup"))
    const button = popup.queryAll(By.css("div")).find(div => div.nativeElement.innerText === 'Document mood')
    expect(button).toBeTruthy()
    spyOn(matDialog, 'open')
      .and.callThrough()
    button!.nativeElement.click()
    setTimeout(() => {
      expect(component.dialog.open).toHaveBeenCalledWith(AddMoodComponent,  Object({ autoFocus: false }))
      expect(component.dialog.open).not.toHaveBeenCalledWith(InfoDialogComponent,jasmine.anything())
      moodService.sendMoodData({
        voting: 10,
        boardId: BOARD_ID,
        comment: ""
      })
      setTimeout(() => {
        expect(button).toBeTruthy()
        button!.nativeElement.click()
        setTimeout(() => {
          expect(component.dialog.open).toHaveBeenCalledWith(InfoDialogComponent,jasmine.anything())
          expect(component.dialog.open).toHaveBeenCalledTimes(2)
          done()
        })
      })
    })
  })

  it('collapsed columns are collapsed',async (done)=> {
    setTimeout(() => {
      fixture.detectChanges()
      const columns = fixture.debugElement.queryAll(By.css('app-column'));
      expect(columns).toHaveSize(3)
      const collapsedComponents = columns.map(it => it.componentInstance as ColumnComponent).filter(it => it.collapsed)
      expect(collapsedComponents).toHaveSize(1)
      done()
    }, 100)
  })
});
