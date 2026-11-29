import { apiRequest } from './http';
import type { AttachmentDTO } from './fileService';

export type ActivityCategory = 'GRAMMAR' | 'VOCABULARY' | 'SKILLS';
export type ActivityAudience = 'KIDS' | 'TEENS' | 'ADULTS' | 'ALL';
export type ActivityStatus = 'DRAFT' | 'PUBLISHED';
export type ActivityType =
  | 'EXPLANATION' | 'VIDEO' | 'WRITING_EXERCISE' | 'WORDWALL_GAME'
  | 'NOTEBOOK_EXERCISE' | 'QUIZ' | 'KNOWLEDGE_TEST';
export type QuestionType = 'MULTIPLE_CHOICE' | 'TRUE_FALSE' | 'SHORT_ANSWER';
export type SubmissionStatus = 'SUBMITTED' | 'GRADED';

export const CATEGORY_LABELS: Record<ActivityCategory, string> = {
  GRAMMAR: 'Gramática',
  VOCABULARY: 'Vocabulário',
  SKILLS: 'Skills',
};

export const AUDIENCE_LABELS: Record<ActivityAudience, string> = {
  KIDS: 'Kids',
  TEENS: 'Teens',
  ADULTS: 'Adultos',
  ALL: 'Todos',
};

/** Ordem das seções dentro de cada pasta. */
export const ACTIVITY_TYPES: ActivityType[] = [
  'EXPLANATION', 'VIDEO', 'WRITING_EXERCISE', 'WORDWALL_GAME', 'NOTEBOOK_EXERCISE', 'QUIZ', 'KNOWLEDGE_TEST',
];

export const TYPE_LABELS: Record<ActivityType, string> = {
  EXPLANATION: 'Explicação',
  VIDEO: 'Vídeo curto',
  WRITING_EXERCISE: 'Exercício online (escrita)',
  WORDWALL_GAME: 'Jogo do Wordwall',
  NOTEBOOK_EXERCISE: 'Exercício no caderno',
  QUIZ: 'Quiz',
  KNOWLEDGE_TEST: 'Teste de conhecimento',
};

export const QUESTION_TYPE_LABELS: Record<QuestionType, string> = {
  MULTIPLE_CHOICE: 'Múltipla escolha',
  TRUE_FALSE: 'Verdadeiro ou falso',
  SHORT_ANSWER: 'Resposta curta',
};

export interface ActivityQuestionDTO {
  id: string;
  statement: string;
  questionType: QuestionType;
  options: string[];
  correctAnswer: string | null;
  explanation: string | null;
  points: number;
  orderIndex: number;
}

export interface SubmissionSummaryDTO {
  id: string;
  status: SubmissionStatus;
  score: number | null;
  maxScore: number;
  submittedAt: string;
}

export interface ActivityDTO {
  id: string;
  topicId: string;
  topicTitle: string;
  category: ActivityCategory;
  type: ActivityType;
  title: string;
  instructions: string | null;
  content: string | null;
  externalUrl: string | null;
  embedUrl: string | null;
  points: number;
  maxScore: number;
  availableAt: string | null;
  dueDate: string | null;
  weeklyReview: boolean;
  status: ActivityStatus;
  orderIndex: number;
  locked: boolean;
  closed: boolean;
  attachments: AttachmentDTO[];
  questions: ActivityQuestionDTO[];
  mySubmission: SubmissionSummaryDTO | null;
  createdAt: string;
  updatedAt: string | null;
}

export interface TopicDTO {
  id: string;
  category: ActivityCategory;
  title: string;
  description: string | null;
  audience: ActivityAudience;
  teacherUsername: string;
  activityCount: number;
  countByType: Partial<Record<ActivityType, number>>;
  updatedAt: string | null;
  activities: ActivityDTO[] | null;
}

export interface TopicRequest {
  category: ActivityCategory;
  title: string;
  description?: string;
  audience: ActivityAudience;
}

export interface ActivityRequest {
  type: ActivityType;
  title: string;
  instructions?: string;
  content?: string;
  externalUrl?: string;
  points?: number;
  availableAt?: string | null;
  dueDate?: string | null;
  weeklyReview?: boolean;
  status?: ActivityStatus;
  orderIndex?: number;
}

export interface QuestionRequest {
  statement: string;
  questionType: QuestionType;
  options?: string[];
  correctAnswer: string;
  explanation?: string;
  points: number;
  orderIndex?: number;
}

export interface SubmissionAnswerResult {
  questionId: string;
  statement: string;
  answer: string | null;
  correct: boolean;
  pointsEarned: number;
  correctAnswer: string | null;
  explanation: string | null;
}

export interface SubmissionDTO {
  id: string;
  activityId: string;
  activityTitle: string;
  activityType: ActivityType;
  studentId: string;
  studentUsername: string;
  studentName: string;
  answerText: string | null;
  status: SubmissionStatus;
  score: number | null;
  maxScore: number;
  feedback: string | null;
  submittedAt: string;
  gradedAt: string | null;
  attachments: AttachmentDTO[];
  answers: SubmissionAnswerResult[];
}

export interface WeeklyReviewDTO {
  weekStart: string;
  weekEnd: string;
  totalPoints: number;
  earnedPoints: number;
  pending: number;
  activities: ActivityDTO[];
}

export interface TeacherWeeklyActivityDTO {
  activity: ActivityDTO;
  submissions: number;
}

export interface PointsDTO {
  studentId: string;
  username: string;
  firstName: string;
  lastName: string | null;
  totalPoints: number;
  activityPoints: number;
  weeklyReviewPoints: number;
  assignmentPoints: number;
  gradedActivities: number;
  streak: number;
  rank: number;
}

const T = '/teacher/activities';
const S = '/student/activities';

// ---------- Professor ----------
export const teacherActivities = {
  listTopics: (category?: ActivityCategory) =>
    apiRequest<TopicDTO[]>(`${T}/topics${category ? `?category=${category}` : ''}`, { errorMessage: 'Não foi possível carregar as pastas.' }),
  getTopic: (id: string) => apiRequest<TopicDTO>(`${T}/topics/${id}`, { errorMessage: 'Não foi possível carregar a pasta.' }),
  createTopic: (body: TopicRequest) => apiRequest<TopicDTO>(`${T}/topics`, { method: 'POST', body, errorMessage: 'Não foi possível criar a pasta.' }),
  updateTopic: (id: string, body: TopicRequest) => apiRequest<TopicDTO>(`${T}/topics/${id}`, { method: 'PUT', body, errorMessage: 'Não foi possível salvar a pasta.' }),
  deleteTopic: (id: string) => apiRequest(`${T}/topics/${id}`, { method: 'DELETE', errorMessage: 'Não foi possível excluir a pasta.' }),
  createActivity: (topicId: string, body: ActivityRequest) =>
    apiRequest<ActivityDTO>(`${T}/topics/${topicId}/activities`, { method: 'POST', body, errorMessage: 'Não foi possível criar a atividade.' }),
  getActivity: (id: string) => apiRequest<ActivityDTO>(`${T}/${id}`, { errorMessage: 'Não foi possível carregar a atividade.' }),
  updateActivity: (id: string, body: ActivityRequest) =>
    apiRequest<ActivityDTO>(`${T}/${id}`, { method: 'PUT', body, errorMessage: 'Não foi possível salvar a atividade.' }),
  deleteActivity: (id: string) => apiRequest(`${T}/${id}`, { method: 'DELETE', errorMessage: 'Não foi possível excluir a atividade.' }),
  addQuestion: (activityId: string, body: QuestionRequest) =>
    apiRequest<ActivityQuestionDTO>(`${T}/${activityId}/questions`, { method: 'POST', body, errorMessage: 'Não foi possível salvar a questão.' }),
  updateQuestion: (id: string, body: QuestionRequest) =>
    apiRequest<ActivityQuestionDTO>(`${T}/questions/${id}`, { method: 'PUT', body, errorMessage: 'Não foi possível salvar a questão.' }),
  deleteQuestion: (id: string) => apiRequest(`${T}/questions/${id}`, { method: 'DELETE', errorMessage: 'Não foi possível remover a questão.' }),
  submissions: (activityId: string) =>
    apiRequest<SubmissionDTO[]>(`${T}/${activityId}/submissions`, { errorMessage: 'Não foi possível carregar as entregas.' }),
  grade: (submissionId: string, score: number, feedback?: string) =>
    apiRequest<SubmissionDTO>(`${T}/submissions/${submissionId}/grade`, { method: 'PUT', body: { score, feedback }, errorMessage: 'Não foi possível salvar a nota.' }),
  weekly: (date?: string) =>
    apiRequest<TeacherWeeklyActivityDTO[]>(`${T}/weekly${date ? `?date=${date}` : ''}`, { errorMessage: 'Não foi possível carregar a revisão semanal.' }),
  ranking: () => apiRequest<PointsDTO[]>(`${T}/ranking`, { errorMessage: 'Não foi possível carregar o ranking.' }),
  createExamples: () => apiRequest<TopicDTO[]>(`${T}/examples`, { method: 'POST', errorMessage: 'Não foi possível criar os exemplos.' }),
  uploadPath: (activityId: string) => `${T}/${activityId}/files`,
};

// ---------- Aluno ----------
export const studentActivities = {
  listTopics: (category?: ActivityCategory) =>
    apiRequest<TopicDTO[]>(`${S}/topics${category ? `?category=${category}` : ''}`, { errorMessage: 'Não foi possível carregar as pastas.' }),
  getTopic: (id: string) => apiRequest<TopicDTO>(`${S}/topics/${id}`, { errorMessage: 'Não foi possível carregar a pasta.' }),
  getActivity: (id: string) => apiRequest<ActivityDTO>(`${S}/${id}`, { errorMessage: 'Não foi possível carregar a atividade.' }),
  mySubmission: (id: string) => apiRequest<SubmissionDTO | undefined>(`${S}/${id}/submission`, { errorMessage: 'Não foi possível carregar sua entrega.' }),
  submit: (id: string, answerText: string, files: File[]) => {
    const formData = new FormData();
    if (answerText) formData.append('answerText', answerText);
    files.forEach((file) => formData.append('files', file));
    return apiRequest<SubmissionDTO>(`${S}/${id}/submission`, { method: 'POST', formData, errorMessage: 'Não foi possível enviar.' });
  },
  submitQuiz: (id: string, answers: { questionId: string; answer: string }[]) =>
    apiRequest<SubmissionDTO>(`${S}/${id}/quiz`, { method: 'POST', body: { answers }, errorMessage: 'Não foi possível enviar as respostas.' }),
  weekly: (date?: string) =>
    apiRequest<WeeklyReviewDTO>(`${S}/weekly${date ? `?date=${date}` : ''}`, { errorMessage: 'Não foi possível carregar a revisão semanal.' }),
  history: () => apiRequest<SubmissionDTO[]>(`${S}/submissions`, { errorMessage: 'Não foi possível carregar seu histórico.' }),
  points: () => apiRequest<PointsDTO>(`${S}/points`, { errorMessage: 'Não foi possível carregar seus pontos.' }),
  ranking: () => apiRequest<PointsDTO[]>(`${S}/ranking`, { errorMessage: 'Não foi possível carregar o ranking.' }),
};

export function formatDate(iso: string | null | undefined): string {
  if (!iso) return '';
  const [y, m, d] = iso.slice(0, 10).split('-').map(Number);
  return new Date(y, m - 1, d).toLocaleDateString('pt-BR', { day: '2-digit', month: 'short' });
}

// ---------- Painel do professor (dados reais) ----------
export interface TeacherOverviewDTO {
  totalStudents: number;
  studyPlans: number;
  publishedStudyPlans: number;
  assignments: number;
  activeAssignments: number;
  activities: number;
  publishedActivities: number;
  submissions: number;
  pendingGrading: number;
  avgAssignmentCompletion: number;
  avgActivityScore: number;
  studentsActiveThisWeek: number;
  weeklySubmissions: { weekStart: string; submissions: number; graded: number }[];
  assignmentProgress: { id: string; title: string; dueDate: string; students: number; avgPercentage: number; completed: number }[];
  hardestActivities: { id: string; title: string; topic: string; avgPercentage: number; attempts: number }[];
  recentSubmissions: {
    id: string; activityId: string; topicId: string; studentName: string; activityTitle: string;
    status: SubmissionStatus; score: number | null; maxScore: number; submittedAt: string;
  }[];
  topStudents: PointsDTO[];
}

export function fetchTeacherOverview(): Promise<TeacherOverviewDTO> {
  return apiRequest<TeacherOverviewDTO>('/teacher/overview', { errorMessage: 'Não foi possível carregar os indicadores.' });
}

export interface StudentDetailDTO {
  student: {
    id: string; username: string; email: string; streak: number; loggedDays: string[];
    firstName: string; lastName: string; lastLoginDate: string | null;
  };
  points: PointsDTO | null;
  assignments: { assignmentStudentId: string; studyPlanTitle: string; dueDate: string; percentage: number; completed: boolean; grade: number | null }[];
  submissions: SubmissionDTO[];
}

export function fetchStudentDetail(studentId: string): Promise<StudentDetailDTO> {
  return apiRequest<StudentDetailDTO>(`/teacher/overview/students/${studentId}`, { errorMessage: 'Não foi possível carregar o aluno.' });
}
