import { apiRequest } from './http';

export interface AssignmentStudentResponseDTO {
  id: string;
  studyPlanTitle: string;
  availableAt: string; // YYYY-MM-DD
  dueDate: string;
  percentage: number;
}

export interface ContentDTO {
  id: string;
  title: string;
  content: string;
  orderIndex: number;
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

export interface OpenedStudyPlanResponseDTO {
  studyPlanResponseDTO: StudyPlanResponseDTO;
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
