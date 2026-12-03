import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import {
  mockApiInterceptor,
  resetMockAttemptStore,
} from '../mock/mock-api.interceptor';
import { QuizFlowService } from './quiz-flow.service';

describe('QuizFlowService', () => {
  let service: QuizFlowService;
  const originalToggle = API_CONFIG.useMockBackend;
  const originalBaseUrl = API_CONFIG.baseUrl;

  beforeEach(() => {
    if (API_CONFIG.useMockBackend) {
      resetMockAttemptStore();
    } else if (!API_CONFIG.baseUrl) {
      API_CONFIG.baseUrl = 'http://localhost:8080';
    }

    TestBed.configureTestingModule({
      providers: [provideHttpClient(withInterceptors([mockApiInterceptor]))],
    });
    service = TestBed.inject(QuizFlowService);
  });

  afterEach(() => {
    API_CONFIG.useMockBackend = originalToggle;
    API_CONFIG.baseUrl = originalBaseUrl;
    if (API_CONFIG.useMockBackend) {
      resetMockAttemptStore();
    }
  });

  it('completes the full /docs/data-model.md quiz flow', async () => {
    const courses = await firstValueFrom(service.getCourses());
    expect(courses.length).toBeGreaterThan(0);

    const courseId = courses[0].id;
    const quizzes = await firstValueFrom(service.getCourseQuizzes(courseId));
    expect(quizzes.length).toBeGreaterThan(0);

    const quizId = quizzes[0].id;
    const overview = await firstValueFrom(service.getQuizOverview(courseId, quizId));
    expect(overview.totalQuestions).toBe(3);
    expect(overview.totalPoints).toBe(20);

    const q1 = await firstValueFrom(service.getQuestion(courseId, quizId, 1));
    expect(q1.text).toBeTruthy();

    const wrongRes = await firstValueFrom(
      service.submitAnswer(courseId, quizId, 1, 'GET'),
    );
    expect(wrongRes.correct).toBe(false);
    expect(wrongRes.explanation).toBeTruthy();

    const rightRes = await firstValueFrom(
      service.submitAnswer(courseId, quizId, 1, 'POST'),
    );
    expect(rightRes.correct).toBe(true);
    expect(rightRes.pointsAwarded).toBe(5);

    const q2 = await firstValueFrom(service.getQuestion(courseId, quizId, 2));
    expect(q2.previousAnswer).toBeNull();

    await firstValueFrom(service.submitAnswer(courseId, quizId, 2, 'json'));

    const finalRes = await firstValueFrom(service.finalizeQuiz(courseId, quizId));
    expect(finalRes.finalScore).toBe(10);
    expect(finalRes.maxScore).toBe(20);
    expect(finalRes.answeredCount).toBe(2);
  });
});
