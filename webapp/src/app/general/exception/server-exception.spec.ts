import { ServerException } from './server-exception';

describe('ServerException', () => {
  let exception = new ServerException("","com.test.example.exampleException")
  it('should create an instance', () => {
    expect(exception).toBeTruthy();
  });
  it('Should separate exception name', () => {
    expect(exception.exceptionName).toBe("exampleException");
    expect(exception.exceptionClass).toBe("com.test.example.exampleException")
  });
});
