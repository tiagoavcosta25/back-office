import { env } from '../config/env';
import type { components } from './client/schema';

type RequestOptions = {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE';
  body?: unknown;
  signal?: AbortSignal;
};

export const AUTH_UNAUTHORIZED_EVENT = 'backoffice:unauthorized';

export class ApiError extends Error {
  readonly status: number;
  readonly body?: components['schemas']['ApiError'];

  constructor(status: number, message: string, body?: components['schemas']['ApiError']) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.body = body;
  }
}

export async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const response = await fetch(`${env.apiBaseUrl}${path}`, {
    method: options.method ?? 'GET',
    headers: options.body ? { 'Content-Type': 'application/json' } : undefined,
    body: options.body ? JSON.stringify(options.body) : undefined,
    credentials: 'include',
    signal: options.signal,
  });

  if (!response.ok) {
    if (response.status === 401) {
      window.dispatchEvent(new Event(AUTH_UNAUTHORIZED_EVENT));
    }

    throw await readApiError(response);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

async function readApiError(response: Response): Promise<ApiError> {
  const fallback = `Request failed with status ${response.status}`;

  try {
    const body = (await response.json()) as components['schemas']['ApiError'];
    return new ApiError(response.status, body.message ?? body.error ?? fallback, body);
  } catch {
    return new ApiError(response.status, fallback);
  }
}
