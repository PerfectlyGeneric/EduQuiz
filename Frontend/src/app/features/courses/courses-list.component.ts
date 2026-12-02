import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Course } from '../../core/models/quiz-flow.models';
import { QuizFlowService } from '../../core/services/quiz-flow.service';

@Component({
  selector: 'app-courses-list',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="stack">
      <div class="row-between">
        <div>
          <h1 style="margin: 0;">Courses</h1>
          <p class="muted" style="margin: 0.25rem 0 0;">
            Step 1: <code>GET /api/courses</code>
          </p>
        </div>
        <span class="badge">{{ filteredCourses().length }} courses</span>
      </div>

      <input
        class="input"
        type="search"
        placeholder="Search courses..."
        [ngModel]="search()"
        (ngModelChange)="search.set($event)"
      />

      @if (loading()) {
        <div class="card">Loading courses...</div>
      } @else if (error()) {
        <div class="alert alert-error">{{ error() }}</div>
      } @else if (filteredCourses().length === 0) {
        <div class="card muted">No matching courses found.</div>
      } @else {
        <div class="grid">
          @for (course of filteredCourses(); track course.id) {
            <article class="card stack" style="justify-content: space-between;">
              <div>
                <h2 style="margin: 0 0 0.4rem; font-size: 1.15rem;">
                  {{ course.title }}
                </h2>
                <p class="muted" style="margin: 0;">{{ course.description }}</p>
              </div>
              <div>
                <a class="btn btn-primary" [routerLink]="['/courses', course.id]">
                  Open course
                </a>
              </div>
            </article>
          }
        </div>
      }
    </div>
  `,
})
export class CoursesListComponent implements OnInit {
  private readonly api = inject(QuizFlowService);

  protected readonly courses = signal<Course[]>([]);
  protected readonly search = signal('');
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  protected readonly filteredCourses = computed(() => {
    const query = this.search().trim().toLowerCase();
    if (!query) {
      return this.courses();
    }
    return this.courses().filter(
      (c) =>
        c.title.toLowerCase().includes(query) ||
        c.description.toLowerCase().includes(query),
    );
  });

  ngOnInit(): void {
    this.api.getCourses().subscribe({
      next: (data) => {
        this.courses.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message ?? 'Failed to load courses.');
        this.loading.set(false);
      },
    });
  }
}
