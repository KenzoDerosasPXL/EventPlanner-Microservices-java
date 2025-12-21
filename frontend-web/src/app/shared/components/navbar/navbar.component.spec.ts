import { TestBed } from '@angular/core/testing';
import { NavbarComponent } from './navbar.component';
import { AuthService } from '../../../core/auth/auth.service';
import { provideRouter } from '@angular/router';
import { Router } from '@angular/router';

describe('NavbarComponent', () => {
  let mockAuthService: jasmine.SpyObj<AuthService>;
  let router: Router;

  beforeEach(async () => {
    mockAuthService = jasmine.createSpyObj<AuthService>(
      'AuthService',
      ['logout', 'user', 'role', 'isLoggedIn']
    );

    // Default: logged out
    mockAuthService.isLoggedIn.and.returnValue(false);
    mockAuthService.user.and.returnValue(null);
    mockAuthService.role.and.returnValue(null);

    await TestBed.configureTestingModule({
      imports: [NavbarComponent],
      providers: [
        { provide: AuthService, useValue: mockAuthService },
        provideRouter([]),
      ],
    }).compileComponents();

    router = TestBed.inject(Router);
    spyOn(router, 'navigate');
  });

  it('should create', () => {
    const fixture = TestBed.createComponent(NavbarComponent);
    const comp = fixture.componentInstance;
    expect(comp).toBeTruthy();
  });

  it('should show Login link when user is logged out', () => {
    mockAuthService.isLoggedIn.and.returnValue(false);

    const fixture = TestBed.createComponent(NavbarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Login');
    expect(compiled.textContent).not.toContain('Logout');
  });

  it('should show username, role and Logout button when user is logged in', () => {
    mockAuthService.isLoggedIn.and.returnValue(true);
    mockAuthService.user.and.returnValue({ username: 'alice', role: 'MEDEWERKER' });
    mockAuthService.role.and.returnValue('MEDEWERKER');

    const fixture = TestBed.createComponent(NavbarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Logged in as');
    expect(compiled.textContent).toContain('alice');
    expect(compiled.textContent).toContain('MEDEWERKER');
    expect(compiled.textContent).toContain('Logout');
    expect(compiled.textContent).not.toContain('Login');
  });

  it('should show "New Event" link only for ORGANISATOR', () => {
    // First as MEDEWERKER: no "New Event"
    mockAuthService.isLoggedIn.and.returnValue(true);
    mockAuthService.role.and.returnValue('MEDEWERKER');

    let fixture = TestBed.createComponent(NavbarComponent);
    fixture.detectChanges();
    let compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.textContent).not.toContain('New Event');

    // Then as ORGANISATOR: "New Event" visible
    mockAuthService.role.and.returnValue('ORGANISATOR');

    fixture = TestBed.createComponent(NavbarComponent);
    fixture.detectChanges();
    compiled = fixture.nativeElement as HTMLElement;

    expect(compiled.textContent).toContain('New Event');
  });

  it('should logout and navigate to /login when Logout is clicked', () => {
    mockAuthService.isLoggedIn.and.returnValue(true);
    mockAuthService.user.and.returnValue({ username: 'alice', role: 'MEDEWERKER' });
    mockAuthService.role.and.returnValue('MEDEWERKER');

    const fixture = TestBed.createComponent(NavbarComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const logoutButton = compiled.querySelector('button');

    expect(logoutButton).withContext('Logout button should exist').not.toBeNull();

    logoutButton!.dispatchEvent(new Event('click'));
    fixture.detectChanges();

    expect(mockAuthService.logout).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });
});
