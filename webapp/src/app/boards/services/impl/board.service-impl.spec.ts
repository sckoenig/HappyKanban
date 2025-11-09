import { TestBed } from '@angular/core/testing';

import {BoardServiceImpl} from './board.service-impl';
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
} from "../../../../../test/app/general/services/impl/mock-web-socket.service";
import {MOCK_USER_SERVICE_LOGGED_IN_PROVIDER} from "../../../../../test/app/account/services/impl/mock-user.service";

describe('BoardService', () => {
  let service: BoardServiceImpl;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER,
        MOCK_USER_SERVICE_LOGGED_IN_PROVIDER()
      ]
    });
    service = TestBed.inject(BoardServiceImpl);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
