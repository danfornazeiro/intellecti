import { API_BASE_URL } from './api';
import { LOCAL_STORAGE_KEYS } from '../constants/auth';

/** Erro padronizado da API (corpo: { status, error, message, path, fields }). */
export class ApiError extends Error {
  status: number;
  fields?: Record<string, string>;

  constructor(status: number, message: string, fields?: Record<string, string>) {
    super(message);
    this.status = status;
    this.fields = fields;
  }
}

export function getToken(): string | null {
  const raw = localStorage.getItem(LOCAL_STORAGE_KEYS.TOKEN);
  if (!raw || raw === 'undefined' || raw === 'null') return null;
  return raw.replace(/^"(.*)"$/, '$1');
}

export function authHeaders(extra: Record<string, string> = {}): Record<string, string> {
  const token = getToken();
  return token ? { ...extra, Authorization: `Bearer ${token}` } : extra;
}

function clearSessionAndRedirect() {
  localStorage.removeItem(LOCAL_STORAGE_KEYS.TOKEN);
  localStorage.removeItem(LOCAL_STORAGE_KEYS.USERNAME);
  localStorage.removeItem(LOCAL_STORAGE_KEYS.ROLE);
  if (!window.location.pathname.startsWith('/login')) {
    window.location.assign('/login');
  }
}

async function parseError(response: Response, fallback: string): Promise<ApiError> {
  const text = await response.text().catch(() => '');
  try {
    const body = JSON.parse(text);
    return new ApiError(response.status, body.message || fallback, body.fields ?? undefined);
  } catch {
    return new ApiError(response.status, text || fallback);
  }
}

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';
  body?: unknown;
  formData?: FormData;
  /** Mensagem usada quando a API não devolve uma. */
  errorMessage?: string;
  /** Rotas públicas (login/cadastro) não devem redirecionar em 401. */
  skipAuthRedirect?: boolean;
}

/** Faz a chamada à API com token, JSON e tratamento de erro padronizados. */
export async function apiRequest<T = void>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = 'GET', body, formData, errorMessage = 'Não foi possível completar a operação.', skipAuthRedirect } = options;

  const headers = authHeaders(body !== undefined ? { 'Content-Type': 'application/json' } : {});
  const response = await fetch(`${API_BASE_URL}${path}`, {
    method,
    headers,
    body: formData ?? (body !== undefined ? JSON.stringify(body) : undefined),
  });

  if (!response.ok) {
    if (response.status === 401 && !skipAuthRedirect) {
      clearSessionAndRedirect();
    }
    throw await parseError(response, errorMessage);
  }

  if (response.status === 204) return undefined as T;
  const text = await response.text();
  if (!text) return undefined as T;
  try {
    return JSON.parse(text) as T;
  } catch {
    return text.replace(/^"(.*)"$/, '$1') as T;
  }
}

/** Baixa um arquivo autenticado e devolve um object URL (para <img>, <a download>, etc.). */
export async function fetchBlobUrl(path: string): Promise<string> {
  const response = await fetch(`${API_BASE_URL}${path}`, { headers: authHeaders() });
  if (!response.ok) {
    throw await parseError(response, 'Não foi possível baixar o arquivo.');
  }
  return URL.createObjectURL(await response.blob());
}
