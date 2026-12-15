import { TestBed } from '@angular/core/testing';
import { ComparisonSelectionService } from './comparison-selection.service';

describe('ComparisonSelectionService', () => {
  let service: ComparisonSelectionService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ComparisonSelectionService);
  });

  it('keeps distinct selections in the order chosen and caps them at three', () => {
    service.toggle('ecoles', 8);
    service.toggle('ecoles', 3);
    service.toggle('ecoles', 11);
    service.toggle('ecoles', 5);

    expect(service.ids('ecoles')).toEqual([8, 3, 11]);
    expect(service.isFull('ecoles')).toBeTrue();
  });

  it('allows removing an item and selecting it again', () => {
    service.set('filieres', [2, 4, 6]);
    service.toggle('filieres', 4);
    service.toggle('filieres', 4);

    expect(service.ids('filieres')).toEqual([2, 6, 4]);
  });
});
