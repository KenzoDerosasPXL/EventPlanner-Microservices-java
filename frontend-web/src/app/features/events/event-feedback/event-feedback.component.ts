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
  templateUrl: './event-feedback.component.html',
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
