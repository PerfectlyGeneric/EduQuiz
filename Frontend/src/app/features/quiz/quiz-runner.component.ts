import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  AnswerSubmissionResponse,
  QuestionView,
} from '../../core/models/quiz-flow.models';
import { QuizFlowService } from '../../core/services/quiz-flow.service';

@Component({
  selector: 'app-quiz-runner',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="stack">
      <div class="row-between">
        <div>
          <a [routerLink]="['/courses', courseId(), 'quizes', quizId()]">
            &larr; Quiz overview
          </a>
          <h1 style="margin: 0.35rem 0 0;">
            Question {{ numQuestion() }}
            @if (question(); as q) {
              <span class="muted" style="font-weight: 400;">of {{ q.totalQuestions }}</span>
            }
          </h1>
          <p class="muted" style="margin: 0.25rem 0 0;">
            Steps 4–5:
            <code>
              GET / POST /api/courses/{{ courseId() }}/quizes/{{ quizId() }}/questions/{{
                numQuestion()
              }}
            </code>
          </p>
        </div>

        @if (question(); as q) {
          <span class="badge">{{ q.points }} pts</span>
        }
      </div>

      @if (question(); as q) {
        <div class="row">
          @for (idx of questionNumbers(); track idx) {
            <a
              class="btn"
              [class.btn-primary]="idx === numQuestion()"
              [routerLink]="['/courses', courseId(), 'quizes', quizId(), 'questions', idx]"
            >
              Q{{ idx }}
            </a>
          }
        </div>
      }

      @if (loading()) {
        <div class="card">Loading question...</div>
      } @else if (error()) {
        <div class="alert alert-error">{{ error() }}</div>
      } @else if (question(); as q) {
        <article class="card stack">
          <p style="margin: 0; font-size: 1.1rem; font-weight: 500;">{{ q.text }}</p>

          @if (q.type === 'SINGLE_CHOICE' && q.options?.length) {
            <div class="stack" style="gap: 0.5rem;">
              @for (opt of q.options; track opt) {
                <label class="card row" style="padding: 0.65rem 0.85rem; cursor: pointer;">
                  <input
                    type="radio"
                    name="answerOption"
                    [value]="opt"
                    [ngModel]="answer()"
                    (ngModelChange)="answer.set($event)"
                  />
                  <span>{{ opt }}</span>
                </label>
              }
            </div>
          } @else {
            <input
              class="input"
              type="text"
              placeholder="Type your answer..."
              [ngModel]="answer()"
              (ngModelChange)="answer.set($event)"
              (keyup.enter)="submitCurrentAnswer()"
            />
          }

          <div class="row-between">
            <button
              class="btn btn-primary"
              type="button"
              [disabled]="submitting() || !answer().trim()"
              (click)="submitCurrentAnswer()"
            >
              {{ submitting() ? 'Submitting...' : 'Submit answer' }}
            </button>

            <div class="row">
              @if (numQuestion() > 1) {
                <a
                  class="btn"
                  [routerLink]="[
                    '/courses',
                    courseId(),
                    'quizes',
                    quizId(),
                    'questions',
                    numQuestion() - 1,
                  ]"
                >
                  Previous
                </a>
              }
              @if (numQuestion() < q.totalQuestions) {
                <a
                  class="btn"
                  [routerLink]="[
                    '/courses',
                    courseId(),
                    'quizes',
                    quizId(),
                    'questions',
                    numQuestion() + 1,
                  ]"
                >
                  Next
                </a>
              } @else {
                <button
                  class="btn btn-primary"
                  type="button"
                  [disabled]="finalizing()"
                  (click)="finalize()"
                >
                  {{ finalizing() ? 'Finalizing...' : 'Finalize quiz' }}
                </button>
              }
            </div>
          </div>

          @if (submissionFeedback(); as res) {
            <div
              class="alert"
              [class.alert-ok]="res.correct"
              [class.alert-warn]="!res.correct"
            >
              <strong>{{ res.correct ? 'Correct!' : 'Feedback:' }}</strong>
              {{ res.message }}
              @if (res.correct) {
                <span> (+{{ res.pointsAwarded }} pts)</span>
              }
            </div>
          }
        </article>

        @if (numQuestion() < q.totalQuestions) {
          <div class="row" style="justify-content: flex-end;">
            <button
              class="btn"
              type="button"
              [disabled]="finalizing()"
              (click)="finalize()"
            >
              {{ finalizing() ? 'Finalizing...' : 'Finish & finalize early' }}
            </button>
          </div>
        }
      }
    </div>
  `,
})
export class QuizRunnerComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly api = inject(QuizFlowService);

  protected readonly courseId = signal(0);
  protected readonly quizId = signal(0);
  protected readonly numQuestion = signal(1);

  protected readonly question = signal<QuestionView | null>(null);
  protected readonly answer = signal('');
  protected readonly submissionFeedback = signal<AnswerSubmissionResponse | null>(null);

  protected readonly loading = signal(true);
  protected readonly submitting = signal(false);
  protected readonly finalizing = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly questionNumbers = computed(() => {
    const total = this.question()?.totalQuestions ?? 0;
    return Array.from({ length: total }, (_, i) => i + 1);
  });

  constructor() {
    this.route.paramMap.pipe(takeUntilDestroyed()).subscribe((params) => {
      const courseId = Number(params.get('courseId'));
      const quizId = Number(params.get('quizId'));
      const numQuestion = Number(params.get('numQuestion'));

      this.courseId.set(courseId);
      this.quizId.set(quizId);
      this.numQuestion.set(numQuestion);
      this.loadQuestion(courseId, quizId, numQuestion);
    });
  }

  private loadQuestion(courseId: number, quizId: number, numQuestion: number): void {
    this.loading.set(true);
    this.error.set(null);
    this.submissionFeedback.set(null);

    this.api.getQuestion(courseId, quizId, numQuestion).subscribe({
      next: (q) => {
        this.question.set(q);
        this.answer.set(q.previousAnswer ?? '');
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message ?? 'Failed to load question.');
        this.loading.set(false);
      },
    });
  }

  protected submitCurrentAnswer(): void {
    const trimmed = this.answer().trim();
    if (!trimmed || this.submitting()) {
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    this.api
      .submitAnswer(this.courseId(), this.quizId(), this.numQuestion(), trimmed)
      .subscribe({
        next: (res) => {
          this.submissionFeedback.set(res);
          this.submitting.set(false);
        },
        error: (err) => {
          this.error.set(err?.error?.message ?? 'Failed to submit answer.');
          this.submitting.set(false);
        },
      });
  }

  protected finalize(): void {
    if (this.finalizing()) {
      return;
    }

    this.finalizing.set(true);
    this.error.set(null);

    this.api.finalizeQuiz(this.courseId(), this.quizId()).subscribe({
      next: (result) => {
        this.finalizing.set(false);
        this.router.navigate(
          ['/courses', this.courseId(), 'quizes', this.quizId(), 'results'],
          { state: { result } },
        );
      },
      error: (err) => {
        this.error.set(err?.error?.message ?? 'Failed to finalize quiz.');
        this.finalizing.set(false);
      },
    });
  }
}
