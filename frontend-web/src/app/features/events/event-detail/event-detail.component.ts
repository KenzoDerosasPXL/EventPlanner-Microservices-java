import { Component, inject } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { EventService } from '../../../core/services/event.service';
import { Event } from '../../../shared/models/event.model';
import { AsyncPipe } from '@angular/common';
import { Observable, switchMap } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { EventRegistrationComponent } from '../event-registration/event-registration.component';
import { EventFeedbackComponent } from '../event-feedback/event-feedback.component';

@Component({
  standalone: true,
  selector: 'app-event-detail',
  imports: [
    CommonModule,
    AsyncPipe,
    DatePipe,
    RouterLink,
    EventRegistrationComponent,
    EventFeedbackComponent,
  ],
  templateUrl: './event-detail.component.html',
})
export class EventDetailComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly eventService = inject(EventService);
  readonly auth = inject(AuthService);

  event$: Observable<Event> = this.route.paramMap.pipe(
    switchMap(params => {
      const id = Number(params.get('id'));
      return this.eventService.getEventById(id);
    })
  );

  onEdit(id: number): void {
    this.router.navigate(['/events', id, 'edit']);
  }

  onCancelEvent(id: number): void {
    if (!confirm('Are you sure you want to cancel this event?')) return;

    this.eventService.cancelEvent(id).subscribe({
      next: () => {
        // reload detail after cancel to show updated state
        this.event$ = this.eventService.getEventById(id);
      },
    });
  }
}
