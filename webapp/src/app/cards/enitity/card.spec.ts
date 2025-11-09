import { Card } from './card';

describe('Card', () => {
  it('should create an instance', () => {
    expect(new Card(1, "Title", "",
      new Date().toTimeString(),
      new Date().toTimeString(), null, 0, 0, 0,[])).toBeTruthy();
  });
});
