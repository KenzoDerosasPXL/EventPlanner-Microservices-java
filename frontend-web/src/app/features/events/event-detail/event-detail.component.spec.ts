import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { EventDetailComponent } from './event-detail.component';
import { EventService } from '../../../core/services/event.service';
import { Event } from '../../../shared/models/event.model';
import {
  ActivatedRoute,
  Router,
  convertToParamMap,
  provideRouter,
} from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { RegistrationService } from '../../../core/services/registration.service';
import { FeedbackService } from '../../../core/services/feedback.service';

describe('EventDetailComponent', () => {
  let mockEventService: jasmine.SpyObj<EventService>;
  let mockAuthService: jasmine.SpyObj<AuthService>;
  let mockRegistrationService: jasmine.SpyObj<RegistrationService>;
  let mockFeedbackService: jasmine.SpyObj<FeedbackService>;
  let router: Router;

  const mockEvent: Event = {
    id: 1,
    title: 'Test Event',
    description: 'Test description',
    date: '2025-01-01T10:00:00Z',
    location: 'Room A',
    capacity: 10,
    organizer: 'Org',
    cancelled: false,
  };

  beforeEach(async () => {
    mockEventService = jasmine.createSpyObj<EventService>(
      'EventService',
      ['getEventById', 'cancelEvent']
    );
    mockEventService.getEventById.and.returnValue(of(mockEvent));
    mockEventService.cancelEvent.and.returnValue(of(void 0));

    mockAuthService = jasmine.createSpyObj<AuthService>(
      'AuthService',
      ['role', 'user', 'isLoggedIn']
    );
    // default: organizer logged in
    mockAuthService.role.and.returnValue('ORGANISATOR');
    mockAuthService.user.and.returnValue({ username: 'orgUser', role: 'ORGANISATOR' });
    mockAuthService.isLoggedIn.and.returnValue(true);

    // Child components' services: only need to avoid runtime errors
    mockRegistrationService = jasmine.createSpyObj<RegistrationService>(
      'RegistrationService',
      ['getAvailableSeats', 'checkRegistered', 'createRegistration', 'cancelRegistration']
    );
    mockRegistrationService.getAvailableSeats.and.returnValue(of(5));
    mockRegistrationService.checkRegistered.and.returnValue(
      of({ registered: false, registrationId: null })
    );
    mockRegistrationService.createRegistration.and.returnValue(of(null as any));
    mockRegistrationService.cancelRegistration.and.returnValue(of(void 0));

    mockFeedbackService = jasmine.createSpyObj<FeedbackService>(
      'FeedbackService',
      ['getFeedbackForEvent', 'addFeedback']
    );
    mockFeedbackService.getFeedbackForEvent.and.returnValue(of([]));
    mockFeedbackService.addFeedback.and.returnValue(of(null as any));

    await TestBed.configureTestingModule({
      imports: [EventDetailComponent],
      providers: [
        { provide: EventService, useValue: mockEventService },
        { provide: AuthService, useValue: mockAuthService },
        { provide: RegistrationService, useValue: mockRegistrationService },
        { provide: FeedbackService, useValue: mockFeedbackService },
        provideRouter([]),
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
    const fixture = TestBed.createComponent(EventDetailComponent);
    const comp = fixture.componentInstance;
    expect(comp).toBeTruthy();
  });

  it('should load event and display its data', () => {
    const fixture = TestBed.createComponent(EventDetailComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.textContent).toContain('Test Event');
    expect(compiled.textContent).toContain('Org');
    expect(compiled.textContent).toContain('Room A');
    // date pipe output can vary by locale; just ensure something is rendered
    expect(mockEventService.getEventById).toHaveBeenCalledWith(1);
  });

  it('should navigate to edit page when onEdit is called', () => {
    const fixture = TestBed.createComponent(EventDetailComponent);
    const comp = fixture.componentInstance;
    fixture.detectChanges();

    comp.onEdit(1);

    expect(router.navigate).toHaveBeenCalledWith(['/events', 1, 'edit']);
  });

  it('should cancel event and reload details when confirmed', () => {
    const fixture = TestBed.createComponent(EventDetailComponent);
    const comp = fixture.componentInstance;
    fixture.detectChanges();

    spyOn(window, 'confirm').and.returnValue(true);

    comp.onCancelEvent(1);

    expect(window.confirm).toHaveBeenCalled();
    expect(mockEventService.cancelEvent).toHaveBeenCalledWith(1);
    expect(mockEventService.getEventById).toHaveBeenCalledTimes(2); // initial + reload
  });

  it('should not cancel event when user declines confirmation', () => {
    const fixture = TestBed.createComponent(EventDetailComponent);
    const comp = fixture.componentInstance;
    fixture.detectChanges();

    spyOn(window, 'confirm').and.returnValue(false);

    comp.onCancelEvent(1);

    expect(mockEventService.cancelEvent).not.toHaveBeenCalled();
  });
});
