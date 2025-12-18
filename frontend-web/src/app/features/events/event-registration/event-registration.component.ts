import {Component, Input, inject, OnInit} from '@angular/core';
import { CommonModule } from '@angular/common';
import { RegistrationService } from '../../../core/services/registration.service';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  standalone: true,
  selector: 'app-event-registration',
  imports: [CommonModule],
  template: `
    <div class="mt-2 border-t border-slate-200 pt-4">
      <h3 class="text-sm font-semibold text-slate-800 mb-2">
        Registration
      </h3>

      @if (availableSeats === null) {
        <p class="text-sm text-slate-500">Loading seats...</p>
      } @else if (availableSeats === 0) {
        <p class="text-sm text-red-600">
          No seats available for this event.
        </p>
      } @else if (!registered) {
        <p class="text-sm text-slate-600 mb-3">
          Seats available:
          <span class="font-semibold">{{ availableSeats }}</span>
        </p>
        <button
          type="button"
          (click)="onRegister()"
          class="inline-flex items-center rounded-md bg-emerald-600 px-4 py-2 text-xs font-semibold text-white shadow-sm hover:bg-emerald-500"
        >
          Register for this event
        </button>
      } @else {
        <p class="text-sm text-emerald-700 mb-3">
          You are registered for this event.
        </p>
        <button
          type="button"
          (click)="onCancelRegistration()"
          class="inline-flex items-center rounded-md bg-red-600 px-4 py-2 text-xs font-semibold text-white shadow-sm hover:bg-red-500"
        >
          Cancel my registration
        </button>
      }
    </div>
  `,
})
export class EventRegistrationComponent implements OnInit {
  @Input({ required: true }) eventId!: number;

  private readonly registrationService = inject(RegistrationService);
  readonly auth = inject(AuthService);

  availableSeats: number | null = null;
  registered = false;
  private lastRegistrationId: number | null = null;

  ngOnInit(): void {
    this.loadAvailableSeats();
    this.checkRegistrationStatus();
  }

  private getCurrentUserEmail(): string | null {
    const user = this.auth.user();
    if (!user) return null;
    return `${user.username}@example.com`;
  }

  private loadAvailableSeats(): void {
    this.availableSeats = null;
    this.registrationService
      .getAvailableSeats(this.eventId)
      .subscribe(seats => (this.availableSeats = seats));
  }

  private checkRegistrationStatus(): void {
    const email = this.getCurrentUserEmail();
    if (!email) return;

    this.registrationService
      .checkRegistered(this.eventId, email)
      .subscribe(status => {
        this.registered = status.registered;
        this.lastRegistrationId = status.registrationId;
      });
  }

  onRegister(): void {
    const user = this.auth.user();
    const email = this.getCurrentUserEmail();
    if (!user || !email) return;

    this.registrationService
      .createRegistration({
        eventId: this.eventId,
        firstName: user.username,
        lastName: 'User',
        email,
      })
      .subscribe(reg => {
        this.lastRegistrationId = reg.id;
        this.registered = true;
        this.loadAvailableSeats();
      });
  }

  onCancelRegistration(): void {
    if (this.lastRegistrationId == null) {
      this.registered = false;
      this.loadAvailableSeats();
      this.checkRegistrationStatus();
      return;
    }

    this.registrationService
      .cancelRegistration(this.lastRegistrationId)
      .subscribe(() => {
        this.registered = false;
        this.lastRegistrationId = null;
        this.loadAvailableSeats();
        this.checkRegistrationStatus();
      });
  }
}
