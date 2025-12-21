import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { EventListComponent } from './event-list.component';
import { EventService } from '../../../core/services/event.service';
import { Event } from '../../../shared/models/event.model';
import { provideRouter } from '@angular/router';

describe('EventListComponent', () => {
  let mockEventService: jasmine.SpyObj<EventService>;

  const mockEvents: Event[] = [
    {
      id: 1,
      title: 'Event One',
      description: 'First event',
      date: '2026-01-01T10:00:00Z',
      location: 'Room A',
      capacity: 10,
      organizer: 'Org',
      cancelled: false,
    },
    {
      id: 2,
      title: 'Event Two',
      description: 'Second event',
      date: '2026-02-01T10:00:00Z',
      location: 'Room B',
      capacity: 20,
      organizer: 'Org',
      cancelled: true,
    },
  ];

  beforeEach(async () => {
    mockEventService = jasmine.createSpyObj<EventService>('EventService', ['getEvents']);
    mockEventService.getEvents.and.returnValue(of(mockEvents));

    await TestBed.configureTestingModule({
      imports: [
        EventListComponent,   // standalone component under test
      ],
      providers: [
        { provide: EventService, useValue: mockEventService },
        provideRouter([]),   // modern router testing setup
      ],
    }).compileComponents();
  });

  it('should create', () => {
    const fixture = TestBed.createComponent(EventListComponent);
    const comp = fixture.componentInstance;
    expect(comp).toBeTruthy();
  });

  it('should render a list of events', () => {
    const fixture = TestBed.createComponent(EventListComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const titles = compiled.querySelectorAll('h3');
    expect(titles.length).toBe(2);

    expect(compiled.textContent).toContain('Event One');
    expect(compiled.textContent).toContain('Event Two');
  });
});
