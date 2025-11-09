import {fakeAsync, TestBed, tick} from '@angular/core/testing';

import {UserServiceImpl} from './user.service-impl';
import {WebSocketService} from "../../../general/services/api/web-socket-service";
import {WebSocketServiceMock} from "../../../../../test/app/general/services/impl/mock-web-socket.service";

describe('UserService', () => {
  let service: UserServiceImpl;
  let webSocketService: WebSocketService

  const TEST_USER = {
    id:1,
    email: "test@example.com",
    surname: "Last",
    name: "First",
    password: "pw",
    profilePicture: ""
  }

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: WebSocketService,
          useValue: new WebSocketServiceMock({
              "/app/register": {
                data: () => {
                  return 1
                },
                responseDest: "/user/queue/registered",
                action: (database, data) => {
                  delete data.password
                  data.id = Object.keys(database.accounts).length + 1
                  database.accounts = {
                    [TEST_USER.email]: data
                  }
                }
              },
              ["/app/user/get/" + TEST_USER.id]:{
                data:(database)=>{return database.accounts[TEST_USER.email]},
                action:()=>{},
                responseDest:"/topic/privateForUser/"+TEST_USER.id+"/account"
              }
            },{}, {accounts:{}})
        }
      ]
    });
    service = TestBed.inject(UserServiceImpl);
    webSocketService = TestBed.inject(WebSocketService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('register should login', fakeAsync(() => {
    service.register(TEST_USER.email, TEST_USER.password, TEST_USER.name, TEST_USER.surname, TEST_USER.profilePicture)
    let currentUser: any = undefined
    service.currentUser.subscribe((user) => {
      currentUser = user
    })
    tick(500)
    expect(webSocketService.isAuthenticated()).toBeTruthy()
    expect(currentUser).toBeDefined()
    expect(currentUser.email).toBe(TEST_USER.email)
  }))
});
