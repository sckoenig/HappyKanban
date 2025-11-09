import {ComponentFixture, TestBed} from '@angular/core/testing';

import {CreateAccountComponent} from './create-account.component';
import {RouterTestingModule} from '@angular/router/testing';
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../test/app/general/services/impl/mock-web-socket.service";
import {USER_SERVICE_PROVIDER} from "../../app.module";

describe('CreateAccountComponent', () => {
  let component: CreateAccountComponent;
  let fixture: ComponentFixture<CreateAccountComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RouterTestingModule],
      providers: [
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        USER_SERVICE_PROVIDER
      ],
      declarations: [CreateAccountComponent]
    })
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CreateAccountComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
