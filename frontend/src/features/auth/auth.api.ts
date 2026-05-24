import { request } from '../../api/http';
import type { LoginRequest, SessionResponse } from './auth.types';

export const authQueryKeys = {
  currentSession: ['auth', 'current-session'] as const,
};

export function login(payload: LoginRequest) {
  return request<SessionResponse>('/login', {
    method: 'POST',
    body: payload,
  });
}

export function getCurrentSession(signal?: AbortSignal) {
  return request<SessionResponse>('/session/current', { signal });
}

export function logout() {
  return request<void>('/session/current', {
    method: 'DELETE',
  });
}
