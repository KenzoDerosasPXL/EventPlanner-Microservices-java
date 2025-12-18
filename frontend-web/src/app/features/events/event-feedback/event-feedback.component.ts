import {Component, Input, inject, OnInit} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FeedbackService } from '../../../core/services/feedback.service';
import { AuthService } from '../../../core/auth/auth.service';
import { Feedback } from '../../../shared/models/feedback.model';

@Component({
  standalone: true,
  selector: 'app-event-feedback',
  imports: [CommonModule, FormsModule],
  template: `
    <div class="mt-4 border-t border-slate-200 pt-4">
      <h3 class="text-sm font-semibold text-slate-800 mb-3">
        Feedback
      </h3>

      <!-- List of feedback (visible only when showList = true) -->
      @if (showList) {
        @if (feedbackList.length === 0) {
          <p class="text-sm text-slate-500">
            No feedback yet for this event.
          </p>
        } @else {
          <ul class="space-y-3 mb-4">
            @for (fb of feedbackList; track fb.id) {
              <li class="rounded-lg border border-slate-200 bg-slate-50 px-3 py-2">
                <p class="text-xs text-slate-500 mb-1">
                  {{ fb.author }}
                </p>
                <p class="text-sm text-slate-800">
                  {{ fb.comment }}
                </p>
              </li>
            }
          </ul>
        }
      }

      <!-- Add feedback form (visible only when canAdd = true) -->
      @if (canAdd) {
        <div class="space-y-2">
          <label
            for="feedbackComment"
            class="block text-xs font-medium text-slate-700"
          >
            Add your feedback
          </label>
          <textarea
            id="feedbackComment"
            rows="3"
            [(ngModel)]="newFeedbackComment"
            class="block w-full rounded-md border-slate-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 text-sm"
            placeholder="Share your experience..."
          ></textarea>
          @if (feedbackError) {
            <p class="text-xs text-red-600">{{ feedbackError }}</p>
          }
          <button
            type="button"
            (click)="onAddFeedback()"
            class="inline-flex items-center rounded-md bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white shadow-sm hover:bg-indigo-500"
          >
            Submit feedback
          </button>
        </div>
      }
    </div>
  `,
})
export class EventFeedbackComponent implements OnInit {
  @Input({ required: true }) eventId!: number;
  @Input() showList = true;
  @Input() canAdd = false;

  private readonly feedbackService = inject(FeedbackService);
  private readonly auth = inject(AuthService);

  feedbackList: Feedback[] = [];
  newFeedbackComment = '';
  feedbackError = '';

  ngOnInit(): void {
    this.loadFeedback();
  }

  private loadFeedback(): void {
    this.feedbackService.getFeedbackForEvent(this.eventId).subscribe(list => {
      this.feedbackList = list;
    });
  }

  onAddFeedback(): void {
    this.feedbackError = '';
    const user = this.auth.user();
    if (!user) {
      this.feedbackError = 'You must be logged in.';
      return;
    }
    if (!this.newFeedbackComment.trim()) {
      this.feedbackError = 'Please enter a comment.';
      return;
    }

    this.feedbackService
      .addFeedback(this.eventId, user.username, this.newFeedbackComment.trim())
      .subscribe({
        next: () => {
          this.newFeedbackComment = '';
          this.loadFeedback();
        },
        error: () => {
          this.feedbackError = 'Failed to submit feedback.';
        },
      });
  }
}
