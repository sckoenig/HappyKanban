import {MoodRange} from './mood-range';

describe('MoodsDto', () => {
  it('should create an instance', () => {
    expect(MoodRange.fromJSON(JSON.parse('{"days":[{"date":"05/22/2020", "value":7}],' +
      '"comments": [{"date":"22/04/2020", "text": "test"}],' +
      '"voteCount": 1,' +
      '"average": 7,' +
      '"moodCourse": 0}'))).toBeTruthy();
  });
});
