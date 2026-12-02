import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { QuizOverview } from '../../core/models/quiz-flow.models';
import { QuizFlowService } from '../../core/services/quiz-flow.service';

@Component({
  selector: 'app-quiz-overview',
  imports: [RouterLink],
  template: `
    <div class="stack">
      <div>
        <a [routerLink]="['/courses', courseId()]">&larr; Back to course</a>
        <h1 style="margin: 0.35rem 0 0;">Quiz Overview</h1>
        <p class="muted" style="margin: 0.25rem 0 0;">
          Step 3: <code>GET /api/courses/{{ courseId() }}/quizes/{{ quizId() }}</code>
        </p>
      </div>

      @if (loading()) {
        <div class="card">Loading quiz details...</div>
      } @else if (error()) {
        <div class="alert alert-error">{{ error() }}</div>
      } @else if (overview(); as quiz) {
        <article class="card stack">
          <div class="row-between">
            <h2 style="margin: 0;">{{ quiz.title }}</h2>
            <span class="badge badge-ok">{{ quiz.totalPoints }} pts total</span>
          </div>

          @if (quiz.instructions) {
            <p style="margin: 0;">{{ quiz.instructions }}</p>
          }

          <div class="row">
            <span class="badge">{{ quiz.totalQuestions }} questions</span>
            @if (quiz.timeLimitMin) {
              <span class="badge">Time limit: {{ quiz.timeLimitMin }} min</span>
            }
          </div>

          <div>
            <h3 style="margin: 0 0 0.5rem; font-size: 0.95rem;">Points per question</h3>
            <div class="row">
              @for (pts of quiz.questionPoints; track $index) {
                <span class="badge">Q{{ $index + 1 }}: {{ pts }} pts</span>
              }
            </div>
          </div>

          <div class="row" style="margin-top: 0.5rem;">
            <a
              class="btn btn-primary"
              [routerLink]="['/courses', courseId(), 'quizes', quizId(), 'questions', 1]"
            >
              Start quiz
            </a>
          </div>
        </article>
      }
    </div>
  `,
})
export class QuizOverviewComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(QuizFlowService);

  protected readonly courseId = signal(0);
  protected readonly quizId = signal(0);
  protected readonly overview = signal<QuizOverview | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    const courseId = Number(this.route.snapshot.paramMap.get('courseId'));
    const quizId = Number(this.route.snapshot.paramMap.get('quizId'));
    this.courseId.set(courseId);
    this.quizId.set(quizId);

    this.api.getQuizOverview(courseId, quizId).subscribe({
      next: (data) => {
        this.overview.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message ?? 'Failed to load quiz details.');
        this.loading.set(false);
      },
    });
  }
}
