import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { Feedback } from '../../shared/models/feedback.model';

@Injectable({
  providedIn: 'root',
})
export class FeedbackService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/feedback/api/feedback`;

  getFeedbackForEvent(eventId: number): Observable<Feedback[]> {
    return this.http.get<Feedback[]>(`${this.baseUrl}/event/${eventId}`);
  }

  addFeedback(eventId: number, author: string, comment: string): Observable<Feedback> {
    return this.http.post<Feedback>(this.baseUrl, {
      eventId,
      author,
      comment,
    });
  }
}
