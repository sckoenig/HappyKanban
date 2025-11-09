import { TestBed } from '@angular/core/testing';

import { CardServiceImpl } from './card.service-impl';
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../../test/app/general/services/impl/mock-web-socket.service";

describe('CardService', () => {
  let service: CardServiceImpl;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
      ]
    });
    service = TestBed.inject(CardServiceImpl);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
