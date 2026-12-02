import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import {
  AnswerSubmissionResponse,
  Course,
  QuestionView,
  QuizFinalizeResponse,
  QuizOverview,
  QuizSummary,
} from '../models/quiz-flow.models';

@Injectable({ providedIn: 'root' })
export class QuizFlowService {
  private readonly http = inject(HttpClient);
  private readonly base = API_CONFIG.baseUrl;

  getCourses(): Observable<Course[]> {
    return this.http.get<Course[]>(`${this.base}/api/courses`);
  }

  getCourseQuizzes(courseId: number): Observable<QuizSummary[]> {
    return this.http.get<QuizSummary[]>(`${this.base}/api/courses/${courseId}/`);
  }

  getQuizOverview(courseId: number, quizId: number): Observable<QuizOverview> {
    return this.http.get<QuizOverview>(
      `${this.base}/api/courses/${courseId}/quizes/${quizId}`,
    );
  }

  getQuestion(
    courseId: number,
    quizId: number,
    numQuestion: number,
  ): Observable<QuestionView> {
    return this.http.get<QuestionView>(
      `${this.base}/api/courses/${courseId}/quizes/${quizId}/questions/${numQuestion}`,
    );
  }

  submitAnswer(
    courseId: number,
    quizId: number,
    numQuestion: number,
    answer: string,
  ): Observable<AnswerSubmissionResponse> {
    return this.http.post<AnswerSubmissionResponse>(
      `${this.base}/api/courses/${courseId}/quizes/${quizId}/questions/${numQuestion}`,
      { answer },
    );
  }

  finalizeQuiz(courseId: number, quizId: number): Observable<QuizFinalizeResponse> {
    return this.http.post<QuizFinalizeResponse>(
      `${this.base}/api/courses/${courseId}/quizes/${quizId}/finalize`,
      {},
    );
  }
}
