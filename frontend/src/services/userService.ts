import { apiRequest } from './http';

export interface StudentResponseGetAllDTO {
  id: string;
  username: string;
  streak: number;
  email: string;
  /** Datas no formato "YYYY-MM-DD". */
  loggedDays?: string[];
  firstName?: string;
  lastName?: string;
  lastLoginDate?: string | null;
}

export interface TeacherResponseGetMeDTO {
  id: string;
  username: string;
  email: string;
}

export function fetchStudentMe(): Promise<StudentResponseGetAllDTO> {
  return apiRequest<StudentResponseGetAllDTO>('/me/student', {
    errorMessage: 'Falha ao carregar perfil do estudante.',
  });
}

export function fetchTeacherMe(): Promise<TeacherResponseGetMeDTO> {
  return apiRequest<TeacherResponseGetMeDTO>('/me/teacher', {
    errorMessage: 'Falha ao carregar perfil do professor.',
  });
}
