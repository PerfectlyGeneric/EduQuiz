import { Routes } from '@angular/router';
import { CourseQuizzesComponent } from './features/courses/course-quizzes.component';
import { CoursesListComponent } from './features/courses/courses-list.component';
import { QuizOverviewComponent } from './features/quiz/quiz-overview.component';
import { QuizResultsComponent } from './features/quiz/quiz-results.component';
import { QuizRunnerComponent } from './features/quiz/quiz-runner.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'courses' },
  { path: 'courses', component: CoursesListComponent },
  { path: 'courses/:courseId', component: CourseQuizzesComponent },
  { path: 'courses/:courseId/quizes/:quizId', component: QuizOverviewComponent },
  {
    path: 'courses/:courseId/quizes/:quizId/questions/:numQuestion',
    component: QuizRunnerComponent,
  },
  { path: 'courses/:courseId/quizes/:quizId/results', component: QuizResultsComponent },
  { path: '**', redirectTo: 'courses' },
];
