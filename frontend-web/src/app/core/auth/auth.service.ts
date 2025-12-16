import { Injectable, signal, computed } from '@angular/core';
import { AuthUser, UserRole } from '../../shared/models/auth.model';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly STORAGE_KEY = 'eventplanner_auth';

  private readonly _user = signal<AuthUser | null>(this.loadFromStorage());

  readonly user = computed(() => this._user());
  readonly isLoggedIn = computed(() => this._user() !== null);
  readonly role = computed<UserRole | null>(() => this._user()?.role ?? null);

  login(username: string, role: UserRole): void {
    const user: AuthUser = { username, role };
    this._user.set(user);
    this.saveToStorage(user);
  }

  logout(): void {
    this._user.set(null);
    localStorage.removeItem(this.STORAGE_KEY);
  }

  private loadFromStorage(): AuthUser | null {
    const raw = localStorage.getItem(this.STORAGE_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as AuthUser;
    } catch {
      return null;
    }
  }

  private saveToStorage(user: AuthUser): void {
    localStorage.setItem(this.STORAGE_KEY, JSON.stringify(user));
  }
}
