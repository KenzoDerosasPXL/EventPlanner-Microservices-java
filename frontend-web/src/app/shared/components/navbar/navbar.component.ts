import { Component, inject } from '@angular/core';
import {Router, RouterLink, RouterLinkActive} from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  template: `
    <nav class="bg-slate-900 text-white shadow-md">
      <div class="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex h-14 items-center justify-between">
          <div class="flex items-center gap-8">
            <a
              routerLink="/events"
              class="text-lg font-semibold tracking-tight hover:text-indigo-300"
            >
              EventPlanner
            </a>

            <div class="hidden sm:flex items-center gap-4 text-sm">
              <a
                routerLink="/events"
                routerLinkActive="!text-white border-b border-indigo-400"
                class="text-slate-300 hover:text-white pb-0.5"
              >
                Events
              </a>

              @if (auth.role() === 'ORGANISATOR') {
                <a
                  routerLink="/events/new"
                  routerLinkActive="!text-white border-b border-indigo-400"
                  class="text-slate-300 hover:text-white pb-0.5"
                >
                  New Event
                </a>
              }
            </div>
          </div>

          <div class="flex items-center gap-3 text-sm">
            @if (auth.isLoggedIn()) {
              <span class="hidden sm:inline text-slate-300">
                Logged in as
                <span class="font-semibold text-white">
                  {{ auth.user()?.username }}
                </span>
                <span
                  class="ml-1 inline-flex items-center rounded-full bg-slate-800 px-2 py-0.5 text-xs font-medium text-slate-200"
                >
                  {{ auth.role() }}
                </span>
              </span>

              <button
                type="button"
                (click)="logout()"
                class="inline-flex items-center rounded-md bg-slate-800 px-3 py-1.5 text-xs font-semibold text-slate-100 hover:bg-slate-700 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-indigo-500"
              >
                Logout
              </button>
            } @else {
              <a
                routerLink="/login"
                routerLinkActive="!bg-indigo-500"
                class="inline-flex items-center rounded-md bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-indigo-500 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-indigo-500"
              >
                Login
              </a>
            }
          </div>
        </div>
      </div>
    </nav>
  `,
})
export class NavbarComponent {
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
