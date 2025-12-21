import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { EventCreateComponent } from './event-create.component';
import { EventService } from '../../../core/services/event.service';
import { Event } from '../../../shared/models/event.model';
import { Router } from '@angular/router';
import { provideRouter } from '@angular/router';

describe('EventCreateComponent', () => {
  let mockEventService: jasmine.SpyObj<EventService>;
  let router: Router;

  const createdEvent: Event = {
    id: 1,
    title: 'New Event',
    description: 'Some description',
    date: '2025-01-01T10:00:00.000Z',
    location: 'Room A',
    capacity: 10,
    organizer: 'Org',
    cancelled: false,
  };

  beforeEach(async () => {
    mockEventService = jasmine.createSpyObj<EventService>(
      'EventService',
      ['createEvent']
    );
    mockEventService.createEvent.and.returnValue(of(createdEvent));

    await TestBed.configureTestingModule({
      imports: [EventCreateComponent],
      providers: [
        { provide: EventService, useValue: mockEventService },
        provideRouter([]),
      ],
    }).compileComponents();

    router = TestBed.inject(Router);
    spyOn(router, 'navigate');
  });

  it('should create', () => {
    const fixture = TestBed.createComponent(EventCreateComponent);
    const comp = fixture.componentInstance;
    expect(comp).toBeTruthy();
  });

  it('should have an invalid form initially', () => {
    const fixture = TestBed.createComponent(EventCreateComponent);
    const comp = fixture.componentInstance;
    fixture.detectChanges();

    expect(comp.form.invalid).toBeTrue();
  });

  it('should not submit when form is invalid (missing required fields)', () => {
    const fixture = TestBed.createComponent(EventCreateComponent);
    const comp = fixture.componentInstance;
    fixture.detectChanges();

    // Leave form mostly empty; required fields missing
    comp.form.patchValue({
      title: '',
      description: '',
      date: '',
      location: '',
      capacity: 0,
      organizer: '',
    });

    comp.onSubmit();

    expect(comp.form.invalid).toBeTrue();
    expect(mockEventService.createEvent).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('should submit valid event and navigate on success', () => {
    const fixture = TestBed.createComponent(EventCreateComponent);
    const comp = fixture.componentInstance;
    fixture.detectChanges();

    const localDateTime = '2025-03-15T14:30'; // datetime-local format

    comp.form.patchValue({
      title: 'New Event',
      description: 'Some description',
      date: localDateTime,
      location: 'Room A',
      capacity: 10,
      organizer: 'Org',
    });

    expect(comp.form.valid).toBeTrue();

    comp.onSubmit();

    const expectedIsoDate = new Date(localDateTime).toISOString();

    expect(mockEventService.createEvent).toHaveBeenCalledTimes(1);
    expect(mockEventService.createEvent).toHaveBeenCalledWith(
      jasmine.objectContaining({
        title: 'New Event',
        description: 'Some description',
        location: 'Room A',
        capacity: 10,
        organizer: 'Org',
        date: expectedIsoDate,
      })
    );

    expect(router.navigate).toHaveBeenCalledWith(['/events']);
  });
});
