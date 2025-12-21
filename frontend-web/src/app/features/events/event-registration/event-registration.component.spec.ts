import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { EventRegistrationComponent } from './event-registration.component';
import { RegistrationService } from '../../../core/services/registration.service';
import { AuthService } from '../../../core/auth/auth.service';
import { Registration } from '../../../shared/models/registration.model';

describe('EventRegistrationComponent', () => {
  let mockRegistrationService: jasmine.SpyObj<RegistrationService>;
  let mockAuthService: jasmine.SpyObj<AuthService>;

  const eventId = 1;

  const mockRegistration: Registration = {
    id: 42,
    eventId,
    firstName: 'alice',
    lastName: 'User',
    email: 'alice@example.com',
    registeredAt: '2026-01-01T10:00:00Z',
    canceled: false,
  };

  beforeEach(async () => {
    mockRegistrationService = jasmine.createSpyObj<RegistrationService>(
      'RegistrationService',
      ['getAvailableSeats', 'checkRegistered', 'createRegistration', 'cancelRegistration']
    );
    mockAuthService = jasmine.createSpyObj<AuthService>(
      'AuthService',
      ['user']
    );

    // Default mocks
    mockRegistrationService.getAvailableSeats.and.returnValue(of(10));
    mockRegistrationService.checkRegistered.and.returnValue(
      of({ registered: false, registrationId: null })
    );
    mockRegistrationService.createRegistration.and.returnValue(of(mockRegistration));
    mockRegistrationService.cancelRegistration.and.returnValue(of(void 0));

    mockAuthService.user.and.returnValue({ username: 'alice', role: 'MEDEWERKER' });

    await TestBed.configureTestingModule({
      imports: [EventRegistrationComponent],
      providers: [
        { provide: RegistrationService, useValue: mockRegistrationService },
        { provide: AuthService, useValue: mockAuthService },
      ],
    }).compileComponents();
  });

  it('should create and load seats + registration status on init', () => {
    const fixture = TestBed.createComponent(EventRegistrationComponent);
    const comp = fixture.componentInstance;
    comp.eventId = eventId;

    fixture.detectChanges(); // triggers ngOnInit

    expect(comp).toBeTruthy();
    expect(mockRegistrationService.getAvailableSeats).toHaveBeenCalledWith(eventId);
    expect(mockRegistrationService.checkRegistered).toHaveBeenCalledWith(
      eventId,
      'alice@example.com'
    );
    expect(comp.availableSeats).toBe(10);
    expect(comp.registered).toBeFalse();
  });

  it('should register user and update state on onRegister', () => {
    const fixture = TestBed.createComponent(EventRegistrationComponent);
    const comp = fixture.componentInstance;
    comp.eventId = eventId;

    fixture.detectChanges(); // ngOnInit

    comp.onRegister();

    expect(mockRegistrationService.createRegistration).toHaveBeenCalledWith({
      eventId,
      firstName: 'alice',
      lastName: 'User',
      email: 'alice@example.com',
    });

    expect(comp['lastRegistrationId']).toBe(42);
    expect(comp.registered).toBeTrue();
    expect(mockRegistrationService.getAvailableSeats).toHaveBeenCalledTimes(2); // init + after register
  });

  it('should not register when user or email is missing', () => {
    mockAuthService.user.and.returnValue(null);

    const fixture = TestBed.createComponent(EventRegistrationComponent);
    const comp = fixture.componentInstance;
    comp.eventId = eventId;

    fixture.detectChanges(); // ngOnInit

    comp.onRegister();

    expect(mockRegistrationService.createRegistration).not.toHaveBeenCalled();
  });

  it('should cancel registration when lastRegistrationId is set', () => {
    // For this test, pretend backend says the user is registered with id 42
    mockRegistrationService.checkRegistered.and.returnValue(
      of({ registered: true, registrationId: 42 })
    );

    const fixture = TestBed.createComponent(EventRegistrationComponent);
    const comp = fixture.componentInstance;
    comp.eventId = eventId;

    fixture.detectChanges(); // ngOnInit -> loadAvailableSeats + checkRegistrationStatus

    expect(comp['lastRegistrationId']).toBe(42);
    expect(comp.registered).toBeTrue();

    comp.onCancelRegistration();

    expect(mockRegistrationService.cancelRegistration).toHaveBeenCalledWith(42);
  });

  it('should handle cancel when lastRegistrationId is null (fallback)', () => {
    const fixture = TestBed.createComponent(EventRegistrationComponent);
    const comp = fixture.componentInstance;
    comp.eventId = eventId;

    comp['lastRegistrationId'] = null;
    comp.registered = true;

    fixture.detectChanges();

    comp.onCancelRegistration();

    expect(mockRegistrationService.cancelRegistration).not.toHaveBeenCalled();
    expect(comp.registered).toBeFalse();
    expect(mockRegistrationService.getAvailableSeats).toHaveBeenCalled();
    expect(mockRegistrationService.checkRegistered).toHaveBeenCalled();
  });
});
