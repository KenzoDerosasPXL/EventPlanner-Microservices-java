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
  templateUrl: './event-edit.component.html',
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
