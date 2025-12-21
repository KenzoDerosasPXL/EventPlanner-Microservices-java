import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { EventEditComponent } from './event-edit.component';
import { EventService } from '../../../core/services/event.service';
import { ActivatedRoute, Router } from '@angular/router';
import { Event } from '../../../shared/models/event.model';
import { convertToParamMap, provideRouter } from '@angular/router';

describe('EventEditComponent', () => {
  let mockEventService: jasmine.SpyObj<EventService>;
  let router: Router;

  const mockEvent: Event = {
    id: 1,
    title: 'Test Event',
    description: 'Test description',
    date: '2026-01-01T10:00:00Z',
    location: 'Room A',
    capacity: 10,
    organizer: 'Org',
    cancelled: false,
  };

  beforeEach(async () => {
    mockEventService = jasmine.createSpyObj<EventService>(
      'EventService',
      ['getEventById', 'updateEvent']
    );

    mockEventService.getEventById.and.returnValue(of(mockEvent));
    mockEventService.updateEvent.and.returnValue(of(mockEvent));

    await TestBed.configureTestingModule({
      imports: [EventEditComponent],
      providers: [
        { provide: EventService, useValue: mockEventService },
        provideRouter([]), // ✅ FIX
        {
          provide: ActivatedRoute,
          useValue: {
            paramMap: of(convertToParamMap({ id: '1' })),
          },
        },
      ],
    }).compileComponents();

    router = TestBed.inject(Router);
    spyOn(router, 'navigate');
  });

  it('should create', () => {
    const fixture = TestBed.createComponent(EventEditComponent);
    fixture.detectChanges();

    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should load event and populate the form', () => {
    const fixture = TestBed.createComponent(EventEditComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component.form.value.title).toBe('Test Event');
    expect(component.form.value.location).toBe('Room A');
    expect(component.form.value.capacity).toBe(10);
  });

  it('should not submit when form is invalid', () => {
    const fixture = TestBed.createComponent(EventEditComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.form.patchValue({ title: '' }); // invalid
    component.onSubmit();

    expect(mockEventService.updateEvent).not.toHaveBeenCalled();
  });

  it('should submit updated event and navigate on success', () => {
    const fixture = TestBed.createComponent(EventEditComponent);
    const component = fixture.componentInstance;
    fixture.detectChanges();

    component.form.patchValue({
      title: 'Updated title',
      description: 'Updated desc',
      date: '2026-02-01T12:00',
      location: 'Room B',
      capacity: 20,
      organizer: 'New Org',
    });

    component.onSubmit();

    const expectedIsoDate = new Date('2026-02-01T12:00').toISOString();

    expect(mockEventService.updateEvent).toHaveBeenCalledWith(
      1,
      jasmine.objectContaining({
        title: 'Updated title',
        location: 'Room B',
        capacity: 20,
        date: expectedIsoDate,
      })
    );

    expect(router.navigate).toHaveBeenCalledWith(['/events', 1]);
  });
});
