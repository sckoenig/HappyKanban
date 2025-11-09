import { TestBed } from '@angular/core/testing';

import { BoardStateServiceImpl } from './board-state.service-impl';
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../../test/app/general/services/impl/mock-web-socket.service";

describe('BoardStateService', () => {
  let service: BoardStateServiceImpl;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers:[
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
      ]
    });
    service = TestBed.inject(BoardStateServiceImpl);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
