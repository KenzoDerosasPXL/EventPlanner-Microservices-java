import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Observable, map } from 'rxjs';
import { Event } from '../../shared/models/event.model';

@Injectable({
  providedIn: 'root',
})
export class EventService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/event/api/events`;

  getEvents(): Observable<Event[]> {
    return this.http.get<Event[]>(this.baseUrl).pipe(
      map(events =>
        events.sort(
          (a, b) =>
            new Date(a.date).getTime() - new Date(b.date).getTime()
        )
      )
    );
  }

  getEventById(id: number): Observable<Event> {
    return this.http.get<Event>(`${this.baseUrl}/${id}`);
  }

  createEvent(payload: Omit<Event, 'id' | 'cancelled'>): Observable<Event> {
    return this.http.post<Event>(this.baseUrl, payload);
  }

  updateEvent(id: number, payload: Partial<Event>): Observable<Event> {
    return this.http.put<Event>(`${this.baseUrl}/${id}`, payload);
  }

  cancelEvent(id: number): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/${id}/cancel`, {});
  }
}
