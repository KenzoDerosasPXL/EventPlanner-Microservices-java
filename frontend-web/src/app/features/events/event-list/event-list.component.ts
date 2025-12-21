import { Component, inject } from '@angular/core';
import { EventService } from '../../../core/services/event.service';
import { Event } from '../../../shared/models/event.model';
import { AsyncPipe, DatePipe} from '@angular/common';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import {AuthService} from '../../../core/auth/auth.service';

@Component({
  standalone: true,
  selector: 'app-event-list',
  imports: [AsyncPipe, DatePipe, RouterLink],
  templateUrl: './event-list.component.html',
})
export class EventListComponent {
  private readonly eventService = inject(EventService);
  readonly auth = inject(AuthService);

  events$: Observable<Event[]> = this.eventService.getEvents();
}
