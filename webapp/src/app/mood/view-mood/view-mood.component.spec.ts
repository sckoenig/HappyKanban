import {ComponentFixture, TestBed} from '@angular/core/testing';
import {ViewMoodComponent, viewMoodData} from './view-mood.component';
import {MOCK_MOOD_DATA, MOCK_MOOD_SERVICE_PROVIDER} from "../../../../test/app/mood/services/impl/mock-mood.service";
import {NgxEchartsModule} from "ngx-echarts";
import {By} from "@angular/platform-browser";
import * as moment from "moment";
import {DATE_FORMAT_FROM_SERVER} from '../services/api/mood.service';
import {HarnessLoader} from '@angular/cdk/testing';
import {TestbedHarnessEnvironment} from '@angular/cdk/testing/testbed';
import {MatDateRangeInputHarness} from "@angular/material/datepicker/testing";
import {MatDatepickerModule} from '@angular/material/datepicker';
import {MatMomentDateModule} from "@angular/material-moment-adapter";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {MatInputModule} from "@angular/material/input";
import {MatFormFieldModule} from "@angular/material/form-field";
import {BrowserAnimationsModule} from "@angular/platform-browser/animations";
import {MAT_DIALOG_DATA} from "@angular/material/dialog";


const BOARD_ID = 3;
const MOCKED_TODAY = MOCK_MOOD_DATA[BOARD_ID].days[MOCK_MOOD_DATA[BOARD_ID].days.length - 1].date
describe('ViewMoodComponent', () => {
  let component: ViewMoodComponent
  let fixture: ComponentFixture<ViewMoodComponent>
  let initSpy: jasmine.Spy<() => Promise<any>>
  let loader: HarnessLoader;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ViewMoodComponent],
      providers: [
        MOCK_MOOD_SERVICE_PROVIDER({}),
        {provide: MAT_DIALOG_DATA, useValue: BOARD_ID as viewMoodData},
      ],
      imports: [
        ReactiveFormsModule,
        MatInputModule,
        MatFormFieldModule,
        BrowserAnimationsModule,
        FormsModule,
        MatDatepickerModule,
        MatMomentDateModule,
        NgxEchartsModule.forRoot({
          echarts: () => import('echarts'),
        })
      ]
    })
      .compileComponents();
  });

  beforeEach(() => {
    initSpy = spyOn(ViewMoodComponent.prototype, 'init');
    jasmine.clock().install();
    jasmine.clock().mockDate(new Date(MOCKED_TODAY));
    fixture = TestBed.createComponent(ViewMoodComponent);
    loader = TestbedHarnessEnvironment.loader(fixture);
    component = fixture.componentInstance;
    fixture.detectChanges();

  });

  it('init has been called', () => {
    expect(initSpy).toHaveBeenCalled();
  })

  afterEach(() => {
    jasmine.clock().uninstall();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should showData of last 7 days', async (done) => {
    //enable callThrough and call it again, since we only checked it in test 'init has been called'
    initSpy.and.callThrough()
    component.init().then(() => {
      fixture.detectChanges()
      expect(component.data?.days).toHaveSize(6)
      expect(component.data?.average).toBe(5.8)
      done()
    })
  })

  it('check table values', async (done) => {
    await fixture.whenRenderingDone()
    //enable callThrough and call it again, since we only checked it in test 'init has been called'
    initSpy.and.callThrough()
    component.init().then(() => {
      fixture.detectChanges()
      fixture.whenStable().then(() => {
        let tableContents = fixture.debugElement.queryAll(By.css('td'))
        expect(tableContents).toHaveSize(4)
        expect(tableContents[0].nativeElement.innerText).toBe(component.data?.voteCount.toString())
        expect(tableContents[1].nativeElement.innerText).toBe(component.data?.average.toString())
        expect(tableContents[3].nativeElement.innerText).toBe(component.data?.comments.length.toString())
        done()
      })
    })
  })

  it('day span change works', async () => {
    await fixture.whenRenderingDone()
    //enable callThrough and call it again, since we only checked it in test 'init has been called'
    await initSpy.and.callThrough()
    await component.init()
    fixture.detectChanges()
    await fixture.whenStable()

    //Old value
    let tableContents = fixture.debugElement.queryAll(By.css('td'))
    expect(tableContents[1].nativeElement.innerText).toBe('5.8')

    //change
    let calendar = await loader.getHarness(MatDateRangeInputHarness)
    await calendar.openCalendar()
    let startInput = await calendar.getStartInput()
    await startInput.setValue(
      moment(MOCK_MOOD_DATA[BOARD_ID].days[MOCK_MOOD_DATA[BOARD_ID].days.length - 1].date, DATE_FORMAT_FROM_SERVER)
        .format("MM/DD/YYYY")
    )
    let endInput = await calendar.getEndInput()
    await endInput.setValue(moment(MOCK_MOOD_DATA[BOARD_ID].days[MOCK_MOOD_DATA[BOARD_ID].days.length - 1].date, DATE_FORMAT_FROM_SERVER)
      .format("MM/DD/YYYY")
    )
    fixture.detectChanges()
    await fixture.whenStable()

    tableContents = fixture.debugElement.queryAll(By.css('td'))
    expect(tableContents[1].nativeElement.innerText)
      .toBe(MOCK_MOOD_DATA[BOARD_ID].days[MOCK_MOOD_DATA[BOARD_ID].days.length - 1].value.toString())
  })
});

