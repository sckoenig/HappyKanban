import { TestBed } from '@angular/core/testing';

import { ColumnServiceImpl } from './column.service-impl';
import {
  EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
} from "../../../../../test/app/general/services/impl/mock-web-socket.service";

describe('ColumnService', () => {
  let service: ColumnServiceImpl;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        EMPTY_MOCK_WEB_SOCKET_SERVICE_PROVIDER
      ]
    });
    service = TestBed.inject(ColumnServiceImpl);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
