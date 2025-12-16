import { Component, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { UserRole } from '../../../shared/models/auth.model';

@Component({
  standalone: true,
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <div class="min-h-[calc(100vh-3.5rem)] flex items-center justify-center bg-slate-100 px-4">
      <div class="w-full max-w-md space-y-6 rounded-xl bg-white p-8 shadow-md border border-slate-200">
        <div class="text-center">
          <h2 class="text-2xl font-bold text-slate-900">Sign in</h2>
        </div>

        <form #loginForm="ngForm" (ngSubmit)="onSubmit(loginForm)" class="space-y-5">
          <!-- Username -->
          <div>
            <label
              for="username"
              class="block text-sm font-medium text-slate-700 mb-1"
            >
              Username
            </label>
            <input
              id="username"
              name="username"
              required
              [(ngModel)]="model.username"
              class="block w-full rounded-md border border-slate-300 px-3 py-2 text-sm shadow-sm focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              placeholder="Username"
            />
          </div>

          <!-- Role -->
          <div>
            <label
              for="role"
              class="block text-sm font-medium text-slate-700 mb-1"
            >
              Role
            </label>
            <select
              id="role"
              name="role"
              required
              [(ngModel)]="model.role"
              class="block w-full rounded-md border border-slate-300 px-3 py-2 text-sm shadow-sm bg-white focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
            >
              <option [ngValue]="null" disabled>Choose role</option>
              @for (role of roles; track role) {
                <option [ngValue]="role">{{ role }}</option>
              }
            </select>
          </div>

          <!-- Submit -->
          <div class="pt-2">
            <button
              type="submit"
              [disabled]="loginForm.invalid"
              class="inline-flex w-full justify-center rounded-md bg-indigo-600 px-4 py-2.5 text-sm font-semibold text-white shadow-sm hover:bg-indigo-500 disabled:opacity-60 disabled:cursor-not-allowed focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-indigo-500"
            >
              Login
            </button>
          </div>
        </form>
      </div>
    </div>
  `,
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  roles: UserRole[] = ['ORGANISATOR', 'MEDEWERKER'];

  model: { username: string; role: UserRole | null } = {
    username: '',
    role: null,
  };

  onSubmit(form: NgForm): void {
    if (form.invalid || !this.model.role) return;
    this.auth.login(this.model.username, this.model.role);
    this.router.navigate(['/events']);
  }
}
