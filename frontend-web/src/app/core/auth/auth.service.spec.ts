import { AuthService } from './auth.service';
import { UserRole } from '../../shared/models/auth.model';

describe('AuthService', () => {
  let service: AuthService;

  beforeEach(() => {
    // clear localStorage so tests don't influence each other
    localStorage.clear();
    service = new AuthService();
  });

  it('should start logged out', () => {
    expect(service.isLoggedIn()).toBeFalse();
    expect(service.user()).toBeNull();
    expect(service.role()).toBeNull();
  });

  it('should login and expose user + role', () => {
    service.login('alice', 'ORGANISATOR');

    expect(service.isLoggedIn()).toBeTrue();
    expect(service.user()).toEqual({
      username: 'alice',
      role: 'ORGANISATOR' as UserRole,
    });
    expect(service.role()).toBe('ORGANISATOR');
  });

  it('should persist user to localStorage on login', () => {
    service.login('bob', 'MEDEWERKER');

    const stored = localStorage.getItem('eventplanner_auth');
    expect(stored).not.toBeNull();

    const parsed = JSON.parse(stored as string);
    expect(parsed.username).toBe('bob');
    expect(parsed.role).toBe('MEDEWERKER');
  });

  it('should logout and clear user and storage', () => {
    service.login('bob', 'MEDEWERKER');
    service.logout();

    expect(service.isLoggedIn()).toBeFalse();
    expect(service.user()).toBeNull();
    expect(service.role()).toBeNull();
    expect(localStorage.getItem('eventplanner_auth')).toBeNull();
  });
});
