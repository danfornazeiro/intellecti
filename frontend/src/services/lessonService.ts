import { apiRequest } from './http';
import type { AttachmentDTO } from './fileService';

export interface StudyPlanRequest {
  title: string;
  description: string;
  studyPlanStatus: string;
}

export interface StudyPlanResponse {
  id: string;
  title?: string;
  description?: string;
  studyPlanStatus?: string;
  createdAt?: string;
  updatedAt?: string;
  days?: Array<{
    id: string;
    number?: number;
    title?: string;
    description?: string;
    contents?: Array<{
      id: string;
      title?: string;
      content?: string;
      orderIndex?: number;
      question?: {
        id: string;
        statement?: string;
        correctAnswer?: string | null;
        explanation?: string | null;
        points?: number;
      } | null;
      attachments?: AttachmentDTO[];
    }>;
  }>;
}

export interface DayRequest {
  number: number;
  title: string;
  description: string;
}

export interface ContentRequest {
  title: string;
  content: string;
  orderIndex: number;
}

export function createStudyPlan(payload: StudyPlanRequest): Promise<string> {
  return apiRequest<string>('/lessons/createStudyPlan', {
    method: 'POST',
    body: payload,
    errorMessage: 'Não foi possível criar o plano de estudo.',
  });
}

export function addDayToStudyPlan(studyPlanId: string, payload: DayRequest): Promise<string> {
  return apiRequest<string>(`/lessons/study-plan/${studyPlanId}/add-day`, {
    method: 'POST',
    body: payload,
    errorMessage: 'Não foi possível criar o dia do plano.',
  });
}

export function addContentToDay(dayId: string, payload: ContentRequest): Promise<string> {
  return apiRequest<string>(`/lessons/study-plan/${dayId}/add-content`, {
    method: 'POST',
    body: payload,
    errorMessage: 'Não foi possível adicionar conteúdo ao dia.',
  });
}

/** Planos do professor logado. */
export function fetchStudyPlans(): Promise<StudyPlanResponse[]> {
  return apiRequest<StudyPlanResponse[]>('/lessons/get-my-lessons', {
    errorMessage: 'Não foi possível carregar os planos de estudo.',
  });
}

export function fetchStudyPlanById(studyPlanId: string): Promise<StudyPlanResponse> {
  return apiRequest<StudyPlanResponse>(`/lessons/get-study-plans-by-id/${studyPlanId}`, {
    errorMessage: 'Não foi possível carregar o plano de estudo.',
  });
}

export async function countMyStudyPlans(): Promise<number> {
  return Number(await apiRequest<number>('/lessons/count-my-lessons', {
    errorMessage: 'Não foi possível contar os planos de estudo.',
  }));
}

export function publishStudyPlan(studyPlanId: string): Promise<string> {
  return apiRequest<string>(`/lessons/study-plan/${studyPlanId}/publish`, {
    method: 'PATCH',
    errorMessage: 'Não foi possível publicar o plano.',
  });
}

export async function deleteStudyPlan(studyPlanId: string): Promise<void> {
  await apiRequest(`/lessons/delete/${studyPlanId}`, {
    method: 'DELETE',
    errorMessage: 'Não foi possível excluir o plano.',
  });
}

export interface QuestionPayload {
  statement: string;
  correctAnswer: string;
  explanation?: string;
  points: number;
}

export interface QuestionResponse extends QuestionPayload {
  id: string;
}

export function updateStudyPlan(studyPlanId: string, payload: StudyPlanRequest): Promise<StudyPlanResponse> {
  return apiRequest<StudyPlanResponse>(`/lessons/study-plan/${studyPlanId}`, {
    method: 'PUT',
    body: payload,
    errorMessage: 'Não foi possível salvar o plano.',
  });
}

export async function updateDay(dayId: string, payload: DayRequest): Promise<void> {
  await apiRequest(`/lessons/day/${dayId}`, { method: 'PUT', body: payload, errorMessage: 'Não foi possível salvar o dia.' });
}

export async function deleteDay(dayId: string): Promise<void> {
  await apiRequest(`/lessons/day/${dayId}`, { method: 'DELETE', errorMessage: 'Não foi possível remover o dia.' });
}

export async function updateContent(contentId: string, payload: ContentRequest): Promise<void> {
  await apiRequest(`/lessons/content/${contentId}`, { method: 'PUT', body: payload, errorMessage: 'Não foi possível salvar o conteúdo.' });
}

export async function deleteContent(contentId: string): Promise<void> {
  await apiRequest(`/lessons/content/${contentId}`, { method: 'DELETE', errorMessage: 'Não foi possível remover o conteúdo.' });
}

export function saveQuestion(contentId: string, payload: QuestionPayload): Promise<QuestionResponse> {
  return apiRequest<QuestionResponse>(`/lessons/content/${contentId}/question`, {
    method: 'PUT',
    body: payload,
    errorMessage: 'Não foi possível salvar a questão.',
  });
}

export async function deleteQuestion(contentId: string): Promise<void> {
  await apiRequest(`/lessons/content/${contentId}/question`, { method: 'DELETE', errorMessage: 'Não foi possível remover a questão.' });
}
