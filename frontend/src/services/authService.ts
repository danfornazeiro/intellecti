import { apiRequest } from './http';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  username: string;
  token: string;
  role?: string;
}

export function loginUser(credentials: LoginRequest): Promise<LoginResponse> {
  return apiRequest<LoginResponse>('/auth/login', {
    method: 'POST',
    body: credentials,
    errorMessage: 'Usuário ou senha incorretos.',
    skipAuthRedirect: true,
  });
}
