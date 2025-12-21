import { Component, inject } from '@angular/core';
import {
  FormBuilder,
  Validators,
  ReactiveFormsModule,
  AbstractControl,
  ValidationErrors,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { EventService } from '../../../core/services/event.service';
import { CommonModule } from '@angular/common';

function futureDateValidator(control: AbstractControl): ValidationErrors | null {
  const value = control.value;
  if (!value) {
    return null; // handled by required validator
  }

  const entered = new Date(value);
  const now = new Date();

  // if entered date is in the past or equal to now, mark as invalid
  if (isNaN(entered.getTime()) || entered.getTime() <= now.getTime()) {
    return { futureDate: true };
  }

  return null;
}

@Component({
  standalone: true,
  selector: 'app-event-create',
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './event-create.component.html',
})
export class EventCreateComponent {
  private readonly fb = inject(FormBuilder);
  private readonly eventService = inject(EventService);
  private readonly router = inject(Router);

  form = this.fb.nonNullable.group({
    title: ['', Validators.required],
    description: [''],
    date: ['', [Validators.required, futureDateValidator]],
    location: ['', Validators.required],
    capacity: [0, [Validators.required, Validators.min(1)]],
    organizer: ['', Validators.required],
  });

  onSubmit(): void {
    if (this.form.invalid) return;

    const value = this.form.getRawValue();
    const payload = {
      ...value,
      date: new Date(value.date).toISOString(),
    };

    this.eventService.createEvent(payload).subscribe({
      next: () => this.router.navigate(['/events']),
    });
  }
}
