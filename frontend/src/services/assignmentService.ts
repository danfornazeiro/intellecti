import { apiRequest } from './http';

export interface AssignmentRequest {
  studyPlanId: string;
  /** dd/MM/yyyy */
  availableAt: string;
  /** dd/MM/yyyy */
  dueDate: string;
  students: string[];
}

export interface AssignmentResponse {
  id: string;
  studyPlanTitle: string;
  availableAt: string;
  dueDate: string;
  studentsId: string[];
  studyPlanId?: string;
  status?: string;
}

export interface StudentResponse {
  id: string;
  firstName?: string;
  lastName?: string;
  username?: string;
  email?: string;
  streak?: number;
}

export function createAssignment(payload: AssignmentRequest): Promise<string> {
  return apiRequest<string>('/assignment/create', {
    method: 'POST',
    body: payload,
    errorMessage: 'Não foi possível criar a atribuição.',
  });
}

export function fetchAllStudents(): Promise<StudentResponse[]> {
  return apiRequest<StudentResponse[]>('/student/get-all', {
    errorMessage: 'Não foi possível carregar os estudantes.',
  });
}

export function fetchAssignments(): Promise<AssignmentResponse[]> {
  return apiRequest<AssignmentResponse[]>('/assignment/get-all', {
    errorMessage: 'Não foi possível carregar as atribuições.',
  });
}
