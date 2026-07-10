import { TestBed } from '@angular/core/testing';
import { ReactionService } from './reaction';

describe('ReactionService', () => {
  let service: ReactionService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ReactionService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
