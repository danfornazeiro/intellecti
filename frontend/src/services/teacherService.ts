import { apiRequest } from './http';

export interface TeacherRequest {
  username: string;
  email: string;
  password: string;
}

export async function registerTeacher(teacherData: TeacherRequest): Promise<void> {
  await apiRequest('/auth/register/teacher', {
    method: 'POST',
    body: teacherData,
    errorMessage: 'Não foi possível concluir o cadastro. Tente novamente.',
    skipAuthRedirect: true,
  });
}
