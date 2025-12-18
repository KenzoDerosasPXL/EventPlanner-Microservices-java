import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import {Observable} from 'rxjs';
import { Registration } from '../../shared/models/registration.model';

@Injectable({
  providedIn: 'root',
})
export class RegistrationService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/registration/api/registrations`;

  createRegistration(payload: {
    eventId: number;
    firstName: string;
    lastName: string;
    email: string;
  }): Observable<Registration> {
    return this.http.post<Registration>(this.baseUrl, payload);
  }

  cancelRegistration(id: number): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/${id}/cancel`, {});
  }

  getAvailableSeats(eventId: number): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/events/${eventId}/available-seats`);
  }

  // optional convenience methods:
  getAll(): Observable<Registration[]> {
    return this.http.get<Registration[]>(this.baseUrl);
  }

  getById(id: number): Observable<Registration> {
    return this.http.get<Registration>(`${this.baseUrl}/${id}`);
  }

  checkRegistered(
    eventId: number,
    email: string
  ): Observable<{ registered: boolean; registrationId: number | null }> {
    return this.http.get<{ registered: boolean; registrationId: number | null }>(
      `${this.baseUrl}/events/${eventId}/registration-status`,
      { params: { email } }
    );
  }
}
