import {TestBed} from "@angular/core/testing";
import {LoggedInGuard} from "./loggedin.guard";
import {RouterTestingModule} from "@angular/router/testing";
import {WebSocketService} from "../../general/services/api/web-socket-service";
import {WebSocketServiceMock} from "../../../../test/app/general/services/impl/mock-web-socket.service";
import {Router, Routes} from "@angular/router";
import {LoginComponent} from "../login/login.component";
import {LoggedOutGuard} from "./logged-out.guard";
import {CreateAccountComponent} from "../create-account/create-account.component";
import {environment} from "../../../environments/environment";
import {AppFooterComponent} from "../../app-footer/app-footer.component";
import {UserService} from "../services/api/user.service";
import {USER_SERVICE_PROVIDER} from "../../app.module";

const routes: Routes = [
  {path: "", component: AppFooterComponent, canActivate: [LoggedInGuard]},
  {path: "login", component: LoginComponent, canActivate: [LoggedOutGuard]},
  {path: "register", component: CreateAccountComponent, canActivate: [LoggedOutGuard]},
  {path: "**", redirectTo: environment.defaultRoute}
];

const TEST_USER = {
  id:1,
  email: "test@example.com",
  surname: "Last",
  name: "First",
  password: "pw",
  profilePicture: ""
}

describe('LoggedInGuard', () => {
  let guard: LoggedInGuard;
  let userService: UserService
  let router: Router
  let webSocketService: WebSocketService
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RouterTestingModule.withRoutes(routes)],
      providers: [
        {
          provide: WebSocketService,
          useValue: new WebSocketServiceMock({
              ["/app/user/get/" + TEST_USER.id]:{
                data:()=>{
                  return TEST_USER
                },
                action:()=>{},
                responseDest:"/topic/privateForUser/"+TEST_USER.id+"/account"
              }
            },{}
          )
        },
        USER_SERVICE_PROVIDER
      ]
    });
    guard = TestBed.inject(LoggedInGuard);
    userService = TestBed.inject(UserService);
    router = TestBed.inject(Router)
    webSocketService = TestBed.inject(WebSocketService);
  });

  afterEach(() => {
    userService.logout()
  })

  it('should be created', () => {
    expect(guard).toBeTruthy();
  });

  it('should be allowed if logged in', (done) => {
    userService.login(TEST_USER.email, "Password1", () => {
      router.navigate([""]).then((success) => {
        expect(webSocketService.isAuthenticated()).toBeTrue()
        expect(success).toBeTrue()
        done();
      })
    })
  });

  it('should not be allowed if logged out', (done) => {
    expect(webSocketService.isAuthenticated()).toBeFalse()
    router.navigate([""]).then((success) => {
      expect(success).toBeFalse()
      done();
    })
  });
});
