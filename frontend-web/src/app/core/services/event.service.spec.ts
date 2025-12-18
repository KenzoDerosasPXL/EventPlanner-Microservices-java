import { TestBed } from '@angular/core/testing';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import {
  provideHttpClient,
  withInterceptorsFromDi,
} from '@angular/common/http';
import { EventService } from './event.service';
import { environment } from '../../../environments/environment';
import { Event } from '../../shared/models/event.model';

describe('EventService', () => {
  let service: EventService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiBaseUrl}/event/api/events`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        EventService,
        provideHttpClient(withInterceptorsFromDi()),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(EventService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should get events and sort them by date ascending', () => {
    const mockEvents: Event[] = [
      {
        id: 2,
        title: 'Later Event',
        description: '',
        date: '2025-12-31T10:00:00Z',
        location: 'Room B',
        capacity: 10,
        organizer: 'Org',
        cancelled: false,
      },
      {
        id: 1,
        title: 'Earlier Event',
        description: '',
        date: '2025-01-01T10:00:00Z',
        location: 'Room A',
        capacity: 5,
        organizer: 'Org',
        cancelled: false,
      },
    ];

    service.getEvents().subscribe(events => {
      expect(events.length).toBe(2);
      expect(events[0].id).toBe(1);
      expect(events[1].id).toBe(2);
    });

    const req = httpMock.expectOne(baseUrl);
    expect(req.request.method).toBe('GET');
    req.flush(mockEvents);
  });

  it('should get event by id', () => {
    const mockEvent: Event = {
      id: 1,
      title: 'Test Event',
      description: '',
      date: '2025-01-01T10:00:00Z',
      location: 'Room A',
      capacity: 5,
      organizer: 'Org',
      cancelled: false,
    };

    service.getEventById(1).subscribe(event => {
      expect(event).toEqual(mockEvent);
    });

    const req = httpMock.expectOne(`${baseUrl}/1`);
    expect(req.request.method).toBe('GET');
    req.flush(mockEvent);
  });

  it('should create event', () => {
    const payload: Omit<Event, 'id' | 'cancelled'> = {
      title: 'New Event',
      description: '',
      date: '2025-01-01T10:00:00Z',
      location: 'Room A',
      capacity: 5,
      organizer: 'Org',
    };

    const returned: Event = {
      id: 99,
      ...payload,
      cancelled: false,
    };

    service.createEvent(payload).subscribe(event => {
      expect(event.id).toBe(99);
      expect(event.title).toBe('New Event');
    });

    const req = httpMock.expectOne(baseUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(payload);
    req.flush(returned);
  });

  it('should update event', () => {
    const payload: Partial<Event> = { title: 'Updated Title' };
    const returned: Event = {
      id: 1,
      title: 'Updated Title',
      description: '',
      date: '2025-01-01T10:00:00Z',
      location: 'Room A',
      capacity: 5,
      organizer: 'Org',
      cancelled: false,
    };

    service.updateEvent(1, payload).subscribe(event => {
      expect(event.title).toBe('Updated Title');
    });

    const req = httpMock.expectOne(`${baseUrl}/1`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(payload);
    req.flush(returned);
  });

  it('should cancel event', () => {
    service.cancelEvent(1).subscribe(response => {
      expect(response).toBeNull(); // body flushed as null
    });

    const req = httpMock.expectOne(`${baseUrl}/1/cancel`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({});
    req.flush(null);
  });
});
