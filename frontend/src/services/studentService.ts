import { apiRequest } from './http';

export interface StudentRequest {
  firstName: string;
  lastName: string;
  username: string;
  email: string;
  password: string;
}

export interface StudentResponse {
  id: string;
  firstName: string;
  lastName: string;
  username: string;
  email: string;
  streak?: number;
  loggedDays?: string[];
  lastLoginDate?: string | null;
}

export async function registerStudent(studentData: StudentRequest): Promise<void> {
  await apiRequest('/auth/register/student', {
    method: 'POST',
    body: studentData,
    errorMessage: 'Não foi possível concluir o cadastro. Tente novamente.',
    skipAuthRedirect: true,
  });
}

/** Professor: lista todos os alunos com o streak. */
export function getAllStudent(): Promise<StudentResponse[]> {
  return apiRequest<StudentResponse[]>('/student/get-all', {
    errorMessage: 'Não foi possível carregar os alunos.',
  });
}
