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
  template: `
    <div class="max-w-3xl mx-auto py-8 px-4">
      <a
        routerLink="/events"
        class="inline-flex items-center text-sm text-slate-600 hover:text-indigo-600 mb-4"
      >
        ← Back to events
      </a>

      @if (event$ | async; as event) {
        <div class="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          <div class="flex items-start justify-between gap-4 mb-4">
            <div>
              <h2 class="text-2xl font-bold text-slate-900 mb-1">
                {{ event.title }}
              </h2>
              <p class="text-sm text-slate-500">
                Organized by
                <span class="font-medium">{{ event.organizer }}</span>
              </p>
            </div>

            @if (event.cancelled) {
              <span
                class="inline-flex items-center rounded-full bg-red-100 px-3 py-1 text-xs font-semibold text-red-700"
              >
                Cancelled
              </span>
            } @else {
              <span
                class="inline-flex items-center rounded-full bg-emerald-100 px-3 py-1 text-xs font-semibold text-emerald-700"
              >
                Active
              </span>
            }
          </div>

          <dl class="grid gap-4 sm:grid-cols-2 mb-4">
            <div>
              <dt
                class="text-xs font-semibold uppercase tracking-wide text-slate-500"
              >
                Date & time
              </dt>
              <dd class="text-sm text-slate-800">
                {{ event.date | date: 'fullDate' }}<br />
                <span class="text-slate-500">
                  {{ event.date | date: 'shortTime' }}
                </span>
              </dd>
            </div>

            <div>
              <dt
                class="text-xs font-semibold uppercase tracking-wide text-slate-500"
              >
                Location
              </dt>
              <dd class="text-sm text-slate-800">
                {{ event.location }}
              </dd>
            </div>

            <div>
              <dt
                class="text-xs font-semibold uppercase tracking-wide text-slate-500"
              >
                Capacity
              </dt>
              <dd class="text-sm text-slate-800">
                {{ event.capacity }} seats
              </dd>
            </div>
          </dl>

          <div class="mb-4">
            <h3 class="text-sm font-semibold text-slate-800 mb-1">
              Description
            </h3>
            <p class="text-sm text-slate-700 whitespace-pre-line">
              {{ event.description }}
            </p>
          </div>

          <!-- Organizer actions (edit / cancel event) -->
          @if (auth.role() === 'ORGANISATOR' && !event.cancelled) {
            <div class="flex items-center gap-3 mb-4">
              <button
                type="button"
                (click)="onEdit(event.id)"
                class="inline-flex items-center rounded-md bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white shadow-sm hover:bg-indigo-500"
              >
                Edit event
              </button>

              <button
                type="button"
                (click)="onCancelEvent(event.id)"
                class="inline-flex items-center rounded-md bg-red-600 px-3 py-1.5 text-xs font-semibold text-white shadow-sm hover:bg-red-500"
              >
                Cancel event
              </button>
            </div>
          }

          <!-- Registration (separate component, only for MEDEWERKER and active events) -->
          @if (auth.role() === 'MEDEWERKER' && !event.cancelled) {
            <app-event-registration [eventId]="event.id"></app-event-registration>
          }

          <!-- Feedback (US8: only ORGANISATOR can see all feedback) -->
          <!-- Feedback -->
          @if (auth.role() === 'ORGANISATOR') {
            <!-- US8: organiser can see all feedback, no add form -->
            <app-event-feedback
              [eventId]="event.id"
              [showList]="true"
              [canAdd]="false"
            ></app-event-feedback>
          } @else if (auth.role() === 'MEDEWERKER') {
            <!-- US7: medewerker can give feedback, but does not see all feedback -->
            <app-event-feedback
              [eventId]="event.id"
              [showList]="false"
              [canAdd]="true"
            ></app-event-feedback>
          }
        </div>
      } @else {
        <div class="flex items-center justify-center py-16">
          <p class="text-slate-500">Loading event...</p>
        </div>
      }
    </div>
  `,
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
