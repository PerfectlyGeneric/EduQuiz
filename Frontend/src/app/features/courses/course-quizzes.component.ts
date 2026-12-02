import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { QuizSummary } from '../../core/models/quiz-flow.models';
import { QuizFlowService } from '../../core/services/quiz-flow.service';

@Component({
  selector: 'app-course-quizzes',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="stack">
      <div class="row-between">
        <div>
          <a routerLink="/courses">&larr; Back to courses</a>
          <h1 style="margin: 0.35rem 0 0;">Course #{{ courseId() }} — Quizzes</h1>
          <p class="muted" style="margin: 0.25rem 0 0;">
            Step 2: <code>GET /api/courses/{{ courseId() }}/</code>
          </p>
        </div>
        <span class="badge">{{ filteredQuizzes().length }} quizzes</span>
      </div>

      <input
        class="input"
        type="search"
        placeholder="Search quizzes..."
        [ngModel]="search()"
        (ngModelChange)="search.set($event)"
      />

      @if (loading()) {
        <div class="card">Loading quizzes...</div>
      } @else if (error()) {
        <div class="alert alert-error">{{ error() }}</div>
      } @else if (filteredQuizzes().length === 0) {
        <div class="card muted">No quizzes available for this course.</div>
      } @else {
        <div class="stack">
          @for (quiz of filteredQuizzes(); track quiz.id) {
            <article class="card row-between">
              <div style="flex: 1 1 320px;">
                <div class="row" style="margin-bottom: 0.35rem;">
                  <h2 style="margin: 0; font-size: 1.1rem;">{{ quiz.title }}</h2>
                  <span
                    class="badge"
                    [class.badge-ok]="quiz.available"
                    [class.badge-warn]="!quiz.available"
                  >
                    {{ quiz.available ? 'Available' : 'Unavailable' }}
                  </span>
                </div>
                @if (quiz.instructions) {
                  <p class="muted" style="margin: 0;">{{ quiz.instructions }}</p>
                }
              </div>

              @if (quiz.available) {
                <a
                  class="btn btn-primary"
                  [routerLink]="['/courses', courseId(), 'quizes', quiz.id]"
                >
                  View quiz
                </a>
              } @else {
                <button class="btn" type="button" disabled>Not published</button>
              }
            </article>
          }
        </div>
      }
    </div>
  `,
})
export class CourseQuizzesComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(QuizFlowService);

  protected readonly courseId = signal(0);
  protected readonly quizzes = signal<QuizSummary[]>([]);
  protected readonly search = signal('');
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  protected readonly filteredQuizzes = computed(() => {
    const query = this.search().trim().toLowerCase();
    if (!query) {
      return this.quizzes();
    }
    return this.quizzes().filter(
      (q) =>
        q.title.toLowerCase().includes(query) ||
        (q.instructions ?? '').toLowerCase().includes(query),
    );
  });

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('courseId'));
    this.courseId.set(id);

    this.api.getCourseQuizzes(id).subscribe({
      next: (data) => {
        this.quizzes.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message ?? 'Failed to load course quizzes.');
        this.loading.set(false);
      },
    });
  }
}
