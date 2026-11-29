import { apiRequest } from './http';
import type { AttachmentDTO } from './fileService';

export interface AssignmentStudentResponseDTO {
  id: string;
  studyPlanTitle: string;
  availableAt: string; // YYYY-MM-DD
  dueDate: string;
  percentage: number;
  completed?: boolean;
  grade?: number | null;
}

export interface QuestionDTO {
  id: string;
  statement: string;
  points: number;
}

export interface ContentDTO {
  id: string;
  title: string;
  content: string;
  orderIndex: number;
  question?: QuestionDTO | null;
  attachments?: AttachmentDTO[];
}

export interface DayDTO {
  id: string;
  number: number;
  title: string;
  description: string;
  contents: ContentDTO[];
}

export interface TeacherDTO {
  id: string;
  username: string;
  email: string;
}

export interface StudyPlanResponseDTO {
  id: string;
  title: string;
  description: string;
  studyPlanStatus: string;
  createdAt: string;
  updatedAt: string;
  teacher: TeacherDTO;
  days: DayDTO[];
}

export interface ContentProgressDTO {
  contentId: string;
  completed: boolean;
  completedAt: string | null;
  answer: string | null;
  correct: boolean | null;
  pointsEarned: number;
}

export interface AssignmentProgressDTO {
  assignmentStudentId: string;
  percentage: number;
  completed: boolean;
  completedAt: string | null;
  totalContents: number;
  completedContents: number;
  points: number;
  contents: ContentProgressDTO[];
}

export interface AnswerResultDTO {
  correct: boolean;
  correctAnswer: string;
  explanation: string | null;
  pointsEarned: number;
  progress: AssignmentProgressDTO;
}

export interface OpenedStudyPlanResponseDTO {
  studyPlanResponseDTO: StudyPlanResponseDTO;
  progress: AssignmentProgressDTO;
  availableAt: string;
  dueDate: string;
}

export function fetchStudentAssignments(): Promise<AssignmentStudentResponseDTO[]> {
  return apiRequest<AssignmentStudentResponseDTO[]>('/student-assignment/get-my-assignment', {
    errorMessage: 'Não foi possível carregar suas tarefas.',
  });
}

export function fetchOpenedStudentAssignment(studyAssignmentId: string): Promise<OpenedStudyPlanResponseDTO> {
  return apiRequest<OpenedStudyPlanResponseDTO>(`/assignment/open/${studyAssignmentId}`, {
    errorMessage: 'Não foi possível carregar os detalhes desta tarefa.',
  });
}

export function setContentCompleted(assignmentId: string, contentId: string, completed: boolean): Promise<AssignmentProgressDTO> {
  return apiRequest<AssignmentProgressDTO>(`/student-assignment/${assignmentId}/contents/${contentId}/complete`, {
    method: completed ? 'POST' : 'DELETE',
    errorMessage: 'Não foi possível atualizar o progresso.',
  });
}

export function answerContentQuestion(assignmentId: string, contentId: string, answer: string): Promise<AnswerResultDTO> {
  return apiRequest<AnswerResultDTO>(`/student-assignment/${assignmentId}/contents/${contentId}/answer`, {
    method: 'POST',
    body: { answer },
    errorMessage: 'Não foi possível enviar a resposta.',
  });
}
