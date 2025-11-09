import {TestBed} from '@angular/core/testing';

import {BoardAccessServiceImpl} from './board-access.service-impl';
import {MOCK_USER_SERVICE_LOGGED_IN_PROVIDER} from "../../../../../test/app/account/services/impl/mock-user.service";
import {WebSocketServiceMock} from "../../../../../test/app/general/services/impl/mock-web-socket.service";
import {WebSocketService} from "../../../general/services/api/web-socket-service";
import {MEMBER_OF_BOARDS} from "../../../../../test/app/account/services/impl/mock-board-access.service";
import * as _ from "lodash";
import {first} from "rxjs/operators";

const BOARD_ID = 1

describe('MemberServiceImplService', () => {
  let service: BoardAccessServiceImpl;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER(),
        {
          provide: WebSocketService,
          useValue: new WebSocketServiceMock({
              ["/app/members/" + BOARD_ID + "/get"]: {
                data: (database) => database.members[BOARD_ID],
                action: () => {
                },
                responseDest: "/topic/privateForBoard/" + BOARD_ID + "/members/all"
              }
            },
            {},
            {
              members: {[BOARD_ID]: _.cloneDeep(MEMBER_OF_BOARDS[BOARD_ID])}
            })
        }
      ]
    });
    service = TestBed.inject(BoardAccessServiceImpl);
    service.startSubscription(BOARD_ID)
  });

  afterEach(() => {
    service.endSubscription()
  })

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('own role is correct', (done) => {
    // the first member in [MEMBER_OF_BOARDS] is always the default user of
    // MOCK_USER_SERVICE_LOGGED_IN_PROVIDER
    setTimeout(()=>{
      expect(service.ownRole.role).toBe(MEMBER_OF_BOARDS[BOARD_ID][0].role)
      service.ownRole$.pipe(first()).subscribe(role => {
          expect(role).toBe(MEMBER_OF_BOARDS[BOARD_ID][0].role)
          done()
        }
      )
    }, 100)
  })
});
