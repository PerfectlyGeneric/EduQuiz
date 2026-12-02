import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { QuizFinalizeResponse } from '../../core/models/quiz-flow.models';

@Component({
  selector: 'app-quiz-results',
  imports: [RouterLink],
  template: `
    <div class="stack">
      <div>
        <a [routerLink]="['/courses', courseId()]">&larr; Back to course</a>
        <h1 style="margin: 0.35rem 0 0;">Quiz Results</h1>
        <p class="muted" style="margin: 0.25rem 0 0;">
          Step 6: <code>POST /api/courses/{{ courseId() }}/quizes/{{ quizId() }}/finalize</code>
        </p>
      </div>

      @if (result(); as res) {
        <article class="card stack">
          <div class="row-between">
            <h2 style="margin: 0;">{{ res.quizTitle }}</h2>
            <span class="badge badge-ok" style="font-size: 1rem;">
              Score: {{ res.finalScore }} / {{ res.maxScore }}
            </span>
          </div>

          <p class="muted" style="margin: 0;">
            Answered {{ res.answeredCount }} of {{ res.totalQuestions }} questions.
          </p>

          <div class="stack" style="gap: 0.75rem;">
            @for (item of res.questionResults; track item.numQuestion) {
              <div
                class="alert"
                [class.alert-ok]="item.correct"
                [class.alert-warn]="!item.correct"
              >
                <div class="row-between">
                  <strong>Q{{ item.numQuestion }}: {{ item.questionText }}</strong>
                  <span>{{ item.pointsAwarded }} / {{ item.maxPoints }} pts</span>
                </div>
                <div style="margin-top: 0.35rem;">
                  Your answer:
                  <strong>{{ item.studentAnswer || '(unanswered)' }}</strong>
                </div>
                @if (!item.correct && item.explanation) {
                  <div style="margin-top: 0.25rem;">Explanation: {{ item.explanation }}</div>
                }
              </div>
            }
          </div>

          <div class="row">
            <a
              class="btn btn-primary"
              [routerLink]="['/courses', courseId(), 'quizes', quizId()]"
            >
              Retake quiz
            </a>
            <a class="btn" routerLink="/courses">All courses</a>
          </div>
        </article>
      } @else {
        <div class="card stack">
          <p class="muted" style="margin: 0;">
            No finalized quiz result found in the current session.
          </p>
          <div>
            <a
              class="btn btn-primary"
              [routerLink]="['/courses', courseId(), 'quizes', quizId()]"
            >
              Go to quiz overview
            </a>
          </div>
        </div>
      }
    </div>
  `,
})
export class QuizResultsComponent {
  private readonly route = inject(ActivatedRoute);

  protected readonly courseId = signal(
    Number(this.route.snapshot.paramMap.get('courseId')),
  );
  protected readonly quizId = signal(Number(this.route.snapshot.paramMap.get('quizId')));
  protected readonly result = signal<QuizFinalizeResponse | null>(
    (history.state?.result as QuizFinalizeResponse | undefined) ?? null,
  );
}
