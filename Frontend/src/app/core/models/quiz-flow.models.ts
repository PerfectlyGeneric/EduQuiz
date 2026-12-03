export interface Course {
  id: number;
  title: string;
  description: string;
}

export interface QuizSummary {
  id: number;
  courseId: number;
  title: string;
  instructions?: string;
  timeLimitMin?: number | null;
  available: boolean;
  createdById: string | null;
}

export interface QuizOverview {
  id: number;
  courseId: number;
  title: string;
  instructions?: string;
  timeLimitMin?: number | null;
  totalQuestions: number;
  totalPoints: number;
  questionPoints: number[];
}

export type QuestionKind = 'TEXT' | 'SINGLE_CHOICE';

export interface QuestionView {
  numQuestion: number;
  totalQuestions: number;
  text: string;
  points: number;
  type: QuestionKind;
  options?: string[];
  previousAnswer?: string | null;
}

export interface SubmitAnswerRequest {
  answer: string;
}

export interface AnswerSubmissionResponse {
  correct: boolean;
  message: string;
  explanation?: string | null;
  pointsAwarded: number;
}

export interface QuestionResultItem {
  numQuestion: number;
  questionText: string;
  studentAnswer: string | null;
  correct: boolean;
  pointsAwarded: number;
  maxPoints: number;
  explanation?: string | null;
}

export interface QuizFinalizeResponse {
  quizId: number;
  courseId: number;
  quizTitle: string;
  finalScore: number;
  maxScore: number;
  answeredCount: number;
  totalQuestions: number;
  questionResults: QuestionResultItem[];
}
