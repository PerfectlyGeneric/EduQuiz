import {
  HttpErrorResponse,
  HttpInterceptorFn,
  HttpResponse,
} from '@angular/common/http';
import { delay, of, throwError } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import {
  AnswerSubmissionResponse,
  Course,
  QuestionKind,
  QuestionResultItem,
  QuestionView,
  QuizFinalizeResponse,
  QuizOverview,
  QuizSummary,
  SubmitAnswerRequest,
} from '../models/quiz-flow.models';
import mockData from './mock-data.json';

interface MockQuestionRecord {
  numQuestion: number;
  type: QuestionKind;
  text: string;
  points: number;
  options?: string[];
  rightAnswer: string;
  explanation: string;
}

interface MockQuizRecord {
  id: number;
  courseId: number;
  title: string;
  instructions: string;
  timeLimitMin: number | null;
  available: boolean;
  createdById?: string | null;
  questions: MockQuestionRecord[];
}

const MOCK_COURSES = mockData.courses as Course[];
const MOCK_QUIZZES = mockData.quizzes as MockQuizRecord[];

interface StoredAnswer {
  answer: string;
  correct: boolean;
  pointsAwarded: number;
  explanation: string | null;
}

// In-memory attempt state keyed by `${courseId}:${quizId}`
const attemptStore = new Map<string, Map<number, StoredAnswer>>();

export function resetMockAttemptStore(): void {
  attemptStore.clear();
}

function attemptKey(courseId: number, quizId: number): string {
  return `${courseId}:${quizId}`;
}

function getQuizOrError(courseId: number, quizId: number): MockQuizRecord | null {
  return MOCK_QUIZZES.find((q) => q.courseId === courseId && q.id === quizId) ?? null;
}

function notFound(url: string, message: string) {
  return throwError(
    () =>
      new HttpErrorResponse({
        status: 404,
        statusText: 'Not Found',
        url,
        error: { message },
      }),
  );
}

function jsonOk<T>(body: T) {
  return of(new HttpResponse({ status: 200, body })).pipe(delay(80));
}

export const mockApiInterceptor: HttpInterceptorFn = (req, next) => {
  if (!API_CONFIG.useMockBackend) {
    return next(req);
  }

  const cleanPath = req.url.split('?')[0];

  // 1. GET /api/courses
  if (req.method === 'GET' && cleanPath === '/api/courses') {
    return jsonOk(MOCK_COURSES);
  }

  // 2. GET /api/courses/{idCurs}/
  const courseQuizzesMatch = cleanPath.match(/^\/api\/courses\/(\d+)\/?$/);
  if (req.method === 'GET' && courseQuizzesMatch) {
    const courseId = Number(courseQuizzesMatch[1]);
    const courseExists = MOCK_COURSES.some((c) => c.id === courseId);
    if (!courseExists) {
      return notFound(req.url, `Course ${courseId} not found`);
    }

    const quizzes: QuizSummary[] = MOCK_QUIZZES.filter((q) => q.courseId === courseId).map(
      (q) => ({
        id: q.id,
        courseId: q.courseId,
        title: q.title,
        instructions: q.instructions,
        timeLimitMin: q.timeLimitMin,
        available: q.available,
        createdById: q.createdById ?? null,
      }),
    );
    return jsonOk(quizzes);
  }

  // 3. GET /api/courses/{idCurs}/quizes/{quizId}
  const quizOverviewMatch = cleanPath.match(/^\/api\/courses\/(\d+)\/quizes\/(\d+)\/?$/);
  if (req.method === 'GET' && quizOverviewMatch) {
    const courseId = Number(quizOverviewMatch[1]);
    const quizId = Number(quizOverviewMatch[2]);
    const quiz = getQuizOrError(courseId, quizId);
    if (!quiz) {
      return notFound(req.url, `Quiz ${quizId} not found in course ${courseId}`);
    }

    const questionPoints = quiz.questions.map((q) => q.points);
    const totalPoints = questionPoints.reduce((sum, pts) => sum + pts, 0);

    const overview: QuizOverview = {
      id: quiz.id,
      courseId: quiz.courseId,
      title: quiz.title,
      instructions: quiz.instructions,
      timeLimitMin: quiz.timeLimitMin,
      totalQuestions: quiz.questions.length,
      totalPoints,
      questionPoints,
    };
    return jsonOk(overview);
  }

  // 4 & 5. GET or POST /api/courses/{idCurs}/quizes/{quizId}/questions/{numQuestion}
  const questionMatch = cleanPath.match(
    /^\/api\/courses\/(\d+)\/quizes\/(\d+)\/questions\/(\d+)\/?$/,
  );
  if (questionMatch) {
    const courseId = Number(questionMatch[1]);
    const quizId = Number(questionMatch[2]);
    const numQuestion = Number(questionMatch[3]);

    const quiz = getQuizOrError(courseId, quizId);
    if (!quiz) {
      return notFound(req.url, `Quiz ${quizId} not found in course ${courseId}`);
    }

    const question = quiz.questions.find((q) => q.numQuestion === numQuestion);
    if (!question) {
      return notFound(req.url, `Question ${numQuestion} not found in quiz ${quizId}`);
    }

    const key = attemptKey(courseId, quizId);
    const savedMap = attemptStore.get(key);

    if (req.method === 'GET') {
      const view: QuestionView = {
        numQuestion: question.numQuestion,
        totalQuestions: quiz.questions.length,
        text: question.text,
        points: question.points,
        type: question.type,
        options: question.options,
        previousAnswer: savedMap?.get(numQuestion)?.answer ?? null,
      };
      return jsonOk(view);
    }

    if (req.method === 'POST') {
      const payload = (req.body ?? {}) as Partial<SubmitAnswerRequest>;
      const submitted = (payload.answer ?? '').trim();
      const isCorrect =
        submitted.length > 0 &&
        submitted.toLowerCase() === question.rightAnswer.trim().toLowerCase();

      const stored: StoredAnswer = {
        answer: submitted,
        correct: isCorrect,
        pointsAwarded: isCorrect ? question.points : 0,
        explanation: isCorrect ? null : question.explanation,
      };

      if (!savedMap) {
        attemptStore.set(key, new Map([[numQuestion, stored]]));
      } else {
        savedMap.set(numQuestion, stored);
      }

      const response: AnswerSubmissionResponse = {
        correct: isCorrect,
        message: isCorrect ? 'Răspuns corect!' : question.explanation,
        explanation: isCorrect ? null : question.explanation,
        pointsAwarded: stored.pointsAwarded,
      };
      return jsonOk(response);
    }
  }

  // 6. POST /api/courses/{idCurs}/quizes/{quizId}/finalize
  const finalizeMatch = cleanPath.match(
    /^\/api\/courses\/(\d+)\/quizes\/(\d+)\/finalize\/?$/,
  );
  if (req.method === 'POST' && finalizeMatch) {
    const courseId = Number(finalizeMatch[1]);
    const quizId = Number(finalizeMatch[2]);
    const quiz = getQuizOrError(courseId, quizId);
    if (!quiz) {
      return notFound(req.url, `Quiz ${quizId} not found in course ${courseId}`);
    }

    const key = attemptKey(courseId, quizId);
    const savedMap = attemptStore.get(key) ?? new Map<number, StoredAnswer>();

    const questionResults: QuestionResultItem[] = quiz.questions.map((q) => {
      const saved = savedMap.get(q.numQuestion);
      return {
        numQuestion: q.numQuestion,
        questionText: q.text,
        studentAnswer: saved?.answer ?? null,
        correct: saved?.correct ?? false,
        pointsAwarded: saved?.pointsAwarded ?? 0,
        maxPoints: q.points,
        explanation: saved?.correct ? null : q.explanation,
      };
    });

    const finalScore = questionResults.reduce((sum, item) => sum + item.pointsAwarded, 0);
    const maxScore = questionResults.reduce((sum, item) => sum + item.maxPoints, 0);
    const answeredCount = questionResults.filter(
      (item) => item.studentAnswer !== null && item.studentAnswer !== '',
    ).length;

    const result: QuizFinalizeResponse = {
      quizId: quiz.id,
      courseId: quiz.courseId,
      quizTitle: quiz.title,
      finalScore,
      maxScore,
      answeredCount,
      totalQuestions: quiz.questions.length,
      questionResults,
    };

    // Reset attempt after finalizing so re-taking starts clean
    attemptStore.delete(key);

    return jsonOk(result);
  }

  return next(req);
};
