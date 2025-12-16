import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { EventService } from '../../../core/services/event.service';
import { Event } from '../../../shared/models/event.model';
import {switchMap} from 'rxjs';

@Component({
  standalone: true,
  selector: 'app-event-edit',
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="max-w-3xl mx-auto py-8 px-4">
      <a
        routerLink="/events"
        class="inline-flex items-center text-sm text-slate-600 hover:text-indigo-600 mb-4"
      >
        ← Back to events
      </a>

      <h2 class="text-2xl font-bold text-slate-900 mb-6">Edit event</h2>

      <form
        [formGroup]="form"
        (ngSubmit)="onSubmit()"
        class="space-y-6 rounded-xl border border-slate-200 bg-white p-6 shadow-sm"
      >
        <div class="grid gap-4 sm:grid-cols-2">
          <div class="sm:col-span-2">
            <label
              for="title"
              class="block text-sm font-medium text-slate-700 mb-1"
            >
              Title
            </label>
            <input
              id="title"
              type="text"
              formControlName="title"
              class="block w-full rounded-md border-slate-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm"
            />
          </div>

          <div class="sm:col-span-2">
            <label
              for="description"
              class="block text-sm font-medium text-slate-700 mb-1"
            >
              Description
            </label>
            <textarea
              id="description"
              rows="4"
              formControlName="description"
              class="block w-full rounded-md border-slate-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm"
            ></textarea>
          </div>

          <div>
            <label
              for="date"
              class="block text-sm font-medium text-slate-700 mb-1"
            >
              Date & time
            </label>
            <input
              id="date"
              type="datetime-local"
              formControlName="date"
              class="block w-full rounded-md border-slate-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm"
            />
          </div>

          <div>
            <label
              for="location"
              class="block text-sm font-medium text-slate-700 mb-1"
            >
              Location
            </label>
            <input
              id="location"
              type="text"
              formControlName="location"
              class="block w-full rounded-md border-slate-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm"
            />
          </div>

          <div>
            <label
              for="capacity"
              class="block text-sm font-medium text-slate-700 mb-1"
            >
              Capacity
            </label>
            <input
              id="capacity"
              type="number"
              min="1"
              formControlName="capacity"
              class="block w-full rounded-md border-slate-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm"
            />
          </div>

          <div>
            <label
              for="organizer"
              class="block text-sm font-medium text-slate-700 mb-1"
            >
              Organizer
            </label>
            <input
              id="organizer"
              type="text"
              formControlName="organizer"
              class="block w-full rounded-md border-slate-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm"
            />
          </div>
        </div>

        <div class="flex items-center justify-end gap-3">
          <button
            type="button"
            routerLink="/events"
            class="inline-flex items-center rounded-md border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Cancel
          </button>
          <button
            type="submit"
            [disabled]="form.invalid || form.pending"
            class="inline-flex items-center rounded-md bg-indigo-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-indigo-500 disabled:cursor-not-allowed disabled:opacity-60"
          >
            Save changes
          </button>
        </div>
      </form>
    </div>
  `,
})
export class EventEditComponent {
  private readonly fb = inject(FormBuilder);
  private readonly eventService = inject(EventService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  private eventId = 0;

  form = this.fb.nonNullable.group({
    title: ['', Validators.required],
    description: [''],
    date: ['', Validators.required],
    location: ['', Validators.required],
    capacity: [0, [Validators.required, Validators.min(1)]],
    organizer: ['', Validators.required],
  });

  constructor() {
    this.route.paramMap
      .pipe(
        switchMap(params => {
          this.eventId = Number(params.get('id'));
          return this.eventService.getEventById(this.eventId);
        })
      )
      .subscribe(event => {
        this.form.setValue({
          title: event.title,
          description: event.description,
          date: this.toLocalDateTimeInput(event.date),
          location: event.location,
          capacity: event.capacity,
          organizer: event.organizer,
        });
      });
  }

  private toLocalDateTimeInput(iso: string): string {
    const d = new Date(iso);
    const pad = (n: number) => n.toString().padStart(2, '0');
    const yyyy = d.getFullYear();
    const MM = pad(d.getMonth() + 1);
    const dd = pad(d.getDate());
    const hh = pad(d.getHours());
    const mm = pad(d.getMinutes());
    return `${yyyy}-${MM}-${dd}T${hh}:${mm}`;
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    const value = this.form.getRawValue();

    const payload: Partial<Event> = {
      ...value,
      date: new Date(value.date).toISOString(),
    };

    this.eventService.updateEvent(this.eventId, payload).subscribe({
      next: () => this.router.navigate(['/events', this.eventId]),
    });
  }
}
