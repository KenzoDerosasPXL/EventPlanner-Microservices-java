import {Component, Input, inject, OnInit} from '@angular/core';
import { CommonModule } from '@angular/common';
import { RegistrationService } from '../../../core/services/registration.service';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  standalone: true,
  selector: 'app-event-registration',
  imports: [CommonModule],
  templateUrl: './event-registration.component.html',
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
