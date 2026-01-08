import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { EventFeedbackComponent } from './event-feedback.component';
import { FeedbackService } from '../../../core/services/feedback.service';
import { AuthService } from '../../../core/auth/auth.service';
import { Feedback } from '../../../shared/models/feedback.model';

describe('EventFeedbackComponent', () => {
  let mockFeedbackService: jasmine.SpyObj<FeedbackService>;
  let mockAuthService: jasmine.SpyObj<AuthService>;

  const mockFeedback: Feedback[] = [
    {
      id: 1,
      eventId: 10,
      author: 'Alice',
      comment: 'Great event!',
      createdAt: '2026-01-01T10:00:00Z',
    },
    {
      id: 2,
      eventId: 10,
      author: 'Bob',
      comment: 'Very informative.',
      createdAt: '2026-01-02T10:00:00Z',
    },
  ];

  beforeEach(async () => {
    mockFeedbackService = jasmine.createSpyObj<FeedbackService>(
      'FeedbackService',
      ['getFeedbackForEvent', 'addFeedback']
    );

    mockAuthService = jasmine.createSpyObj<AuthService>('AuthService', ['user']);

    mockFeedbackService.getFeedbackForEvent.and.returnValue(of(mockFeedback));

    await TestBed.configureTestingModule({
      imports: [EventFeedbackComponent],
      providers: [
        { provide: FeedbackService, useValue: mockFeedbackService },
        { provide: AuthService, useValue: mockAuthService },
      ],
    }).compileComponents();
  });

  it('should create', () => {
    const fixture = TestBed.createComponent(EventFeedbackComponent);
    fixture.componentInstance.eventId = 10;
    fixture.detectChanges();

    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should render feedback list when showList is true', () => {
    const fixture = TestBed.createComponent(EventFeedbackComponent);
    fixture.componentInstance.eventId = 10;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Great event!');
    expect(compiled.textContent).toContain('Very informative.');
  });

  it('should show message when feedback list is empty', () => {
    mockFeedbackService.getFeedbackForEvent.and.returnValue(of([]));

    const fixture = TestBed.createComponent(EventFeedbackComponent);
    fixture.componentInstance.eventId = 10;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('No feedback yet for this event.');
  });

  it('should NOT render feedback list when showList is false', () => {
    const fixture = TestBed.createComponent(EventFeedbackComponent);
    fixture.componentInstance.eventId = 10;
    fixture.componentInstance.showList = false;
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).not.toContain('Great event!');
  });

  it('should add feedback when user is logged in and comment is valid', () => {
    mockAuthService.user.and.returnValue({ username: 'Charlie' } as any);

    mockFeedbackService.addFeedback.and.returnValue(
      of({
        id: 3,
        eventId: 10,
        author: 'Charlie',
        comment: 'Loved it!',
        createdAt: '2026-01-03T10:00:00Z',
      })
    );

    const fixture = TestBed.createComponent(EventFeedbackComponent);
    const component = fixture.componentInstance;

    component.eventId = 10;
    component.canAdd = true;
    fixture.detectChanges();

    component.newFeedbackComment = 'Loved it!';
    component.onAddFeedback();

    expect(mockFeedbackService.addFeedback).toHaveBeenCalledWith(
      10,
      'Charlie',
      'Loved it!'
    );
    expect(component.feedbackError).toBe('');
  });

  it('should show error when user is not logged in', () => {
    mockAuthService.user.and.returnValue(null);

    const fixture = TestBed.createComponent(EventFeedbackComponent);
    const component = fixture.componentInstance;

    component.eventId = 10;
    component.canAdd = true;
    fixture.detectChanges();

    component.newFeedbackComment = 'Test comment';
    component.onAddFeedback();

    expect(component.feedbackError).toBe('You must be logged in.');
    expect(mockFeedbackService.addFeedback).not.toHaveBeenCalled();
  });

  it('should show error when comment is empty', () => {
    mockAuthService.user.and.returnValue({ username: 'Alice' } as any);

    const fixture = TestBed.createComponent(EventFeedbackComponent);
    const component = fixture.componentInstance;

    component.eventId = 10;
    component.canAdd = true;
    fixture.detectChanges();

    component.newFeedbackComment = '   ';
    component.onAddFeedback();

    expect(component.feedbackError).toBe('Please enter a comment.');
    expect(mockFeedbackService.addFeedback).not.toHaveBeenCalled();
  });

  it('should show error when addFeedback fails', () => {
    mockAuthService.user.and.returnValue({ username: 'Alice' } as any);

    mockFeedbackService.addFeedback.and.returnValue(
      throwError(() => new Error('Server error'))
    );

    const fixture = TestBed.createComponent(EventFeedbackComponent);
    const component = fixture.componentInstance;

    component.eventId = 10;
    component.canAdd = true;
    fixture.detectChanges();

    component.newFeedbackComment = 'Test comment';
    component.onAddFeedback();

    expect(component.feedbackError).toBe('Failed to submit feedback.');
  });

  it('should not show feedback form if event date is in the future', () => {
    const fixture = TestBed.createComponent(EventFeedbackComponent);
    const component = fixture.componentInstance;

    component.canAdd = true;
    component.isCancelled = false;
    // Zet datum op morgen
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    component.eventDate = tomorrow.toISOString();

    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(component.canUserProvideFeedback).toBeFalse();
    expect(compiled.textContent).toContain('You can share your experience after the event has taken place');
    expect(compiled.querySelector('textarea')).toBeNull();
  });
});
