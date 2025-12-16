import { Component, inject } from '@angular/core';
import { EventService } from '../../../core/services/event.service';
import { Event } from '../../../shared/models/event.model';
import { AsyncPipe, DatePipe} from '@angular/common';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

@Component({
  standalone: true,
  selector: 'app-event-list',
  imports: [AsyncPipe, DatePipe, RouterLink],
  template: `
    <div class="max-w-5xl mx-auto py-8 px-4">
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-3xl font-bold text-slate-800">Events</h2>
        <a
          routerLink="/events/new"
          class="inline-flex items-center rounded-md bg-indigo-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-indigo-500 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-indigo-600 focus-visible:ring-offset-2"
        >
          + New event
        </a>
      </div>

      @if (events$ | async; as events) {
        @if (events.length === 0) {
          <div
            class="rounded-lg border border-dashed border-slate-300 bg-white p-6 text-center"
          >
            <p class="text-slate-500">No events found.</p>
          </div>
        } @else {
          <div class="grid gap-4 md:grid-cols-2">
            @for (event of events; track event.id) {
              <a
                [routerLink]="['/events', event.id]"
                class="block rounded-lg border border-slate-200 bg-white p-4 shadow-sm hover:border-indigo-400 hover:shadow-md transition"
              >
                <div class="flex items-start justify-between gap-2 mb-2">
                  <h3 class="text-lg font-semibold text-slate-800">
                    {{ event.title }}
                  </h3>
                  @if (event.cancelled) {
                    <span
                      class="inline-flex items-center rounded-full bg-red-100 px-2 py-0.5 text-xs font-medium text-red-700"
                    >
                      Cancelled
                    </span>
                  }
                </div>
                <p class="text-sm text-slate-500 mb-2">
                  {{ event.date | date: 'short' }} · {{ event.location }}
                </p>
                <p class="text-sm text-slate-600 line-clamp-2">
                  {{ event.description }}
                </p>
              </a>
            }
          </div>
        }
      } @else {
        <div class="flex items-center justify-center py-16">
          <p class="text-slate-500">Loading events...</p>
        </div>
      }
    </div>
  `,
})
export class EventListComponent {
  private readonly eventService = inject(EventService);

  events$: Observable<Event[]> = this.eventService.getEvents();
}
