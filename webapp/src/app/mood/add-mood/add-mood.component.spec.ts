import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddMoodComponent } from './add-mood.component';
import {HarnessLoader} from "@angular/cdk/testing";
import {TestbedHarnessEnvironment} from "@angular/cdk/testing/testbed";
import {By} from "@angular/platform-browser";
import {MatButtonHarness} from "@angular/material/button/testing";
import {MatButtonModule} from "@angular/material/button";

describe('AddMoodComponent', () => {
  let component: AddMoodComponent;
  let fixture: ComponentFixture<AddMoodComponent>;
  let loader: HarnessLoader;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ AddMoodComponent ],
      imports: [MatButtonModule],
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddMoodComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    loader = TestbedHarnessEnvironment.loader(fixture);
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('cannot select one mood at the same time', ()=>{
    const moodSpans = fixture.debugElement.queryAll(By.css('.ratingCircle'))

    moodSpans[0].nativeElement.click()
    fixture.detectChanges()
    expect(moodSpans[0].nativeElement.getAttribute("aria-selected")).toBe('true');
    expect(component.selectedMood).toBe(1)
    moodSpans[5].nativeElement.click()
    fixture.detectChanges()
    expect(moodSpans[0].nativeElement.getAttribute("aria-selected")).toBe('false');
    expect(moodSpans[5].nativeElement.getAttribute("aria-selected")).toBe('true');
    expect(component.selectedMood).toBe(6)
  })

  it('can only vote if mood is selected',async () =>{
    const voteButton = await loader.getHarness(MatButtonHarness.with({text:"save"}))
    const moodSpans = fixture.debugElement.queryAll(By.css('.ratingCircle'))
    expect(await voteButton.isDisabled()).toBeTrue()
    moodSpans[0].nativeElement.click()
    expect(await voteButton.isDisabled()).toBeFalse()
  })
});
