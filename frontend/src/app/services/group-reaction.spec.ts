import { TestBed } from '@angular/core/testing';
import { GroupReactionService } from './group-reaction';

describe('GroupReactionService', () => {
  let service: GroupReactionService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(GroupReactionService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
