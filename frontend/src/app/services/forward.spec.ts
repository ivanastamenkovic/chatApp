import { TestBed } from '@angular/core/testing';

import { Forward } from './forward';

describe('Forward', () => {
  let service: Forward;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Forward);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
