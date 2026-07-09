import { TestBed } from '@angular/core/testing';

import { GroupReaction } from './group-reaction';

describe('GroupReaction', () => {
  let service: GroupReaction;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(GroupReaction);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
