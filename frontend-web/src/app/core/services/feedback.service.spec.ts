import { TestBed } from '@angular/core/testing';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import {
  provideHttpClient,
  withInterceptorsFromDi,
} from '@angular/common/http';
import { FeedbackService } from './feedback.service';
import { environment } from '../../../environments/environment';
import { Feedback } from '../../shared/models/feedback.model';

describe('FeedbackService', () => {
  let service: FeedbackService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiBaseUrl}/feedback/api/feedback`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        FeedbackService,
        provideHttpClient(withInterceptorsFromDi()),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(FeedbackService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should get feedback for an event', () => {
    const mockFeedback: Feedback[] = [
      {
        id: 1,
        eventId: 10,
        author: 'Alice',
        comment: 'Great event!',
        createdAt: '2027-01-01T10:00:00Z',
      },
      {
        id: 2,
        eventId: 10,
        author: 'Bob',
        comment: 'Very informative.',
        createdAt: '2027-01-02T12:30:00Z',
      },
    ];

    service.getFeedbackForEvent(10).subscribe(feedback => {
      expect(feedback.length).toBe(2);
      expect(feedback[0].author).toBe('Alice');
      expect(feedback[1].comment).toBe('Very informative.');
    });

    const req = httpMock.expectOne(`${baseUrl}/event/10`);
    expect(req.request.method).toBe('GET');
    req.flush(mockFeedback);
  });

  it('should add feedback', () => {
    const payload = {
      eventId: 10,
      author: 'Charlie',
      comment: 'Loved it!',
    };

    const returned: Feedback = {
      id: 99,
      createdAt: '2027-01-01T10:00:00Z',
      ...payload,
    };

    service.addFeedback(payload.eventId, payload.author, payload.comment)
      .subscribe(feedback => {
        expect(feedback).toEqual(returned);
      });

    const req = httpMock.expectOne(baseUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(payload);
    req.flush(returned);
  });
});
