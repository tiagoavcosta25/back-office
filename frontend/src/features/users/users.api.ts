import { request } from '../../api/http';
import type { CreateUserRequest, ListUsersParams, PageUserResponse, UpdateUserRequest, UserResponse } from './users.types';

export const usersQueryKeys = {
  all: ['users'] as const,
  list: (params: ListUsersParams) => [...usersQueryKeys.all, 'list', params] as const,
  detail: (id: string) => [...usersQueryKeys.all, 'detail', id] as const,
};

export function listUsers(params: ListUsersParams, signal?: AbortSignal) {
  const searchParams = new URLSearchParams({
    page: String(params.page),
    size: String(params.size),
  });

  if (params.sort) {
    searchParams.set('sort', `${params.sort.field},${params.sort.direction}`);
  }

  return request<PageUserResponse>(`/users?${searchParams.toString()}`, { signal });
}

export function getUser(id: string, signal?: AbortSignal) {
  return request<UserResponse>(`/users/${id}`, { signal });
}

export function createUser(payload: CreateUserRequest) {
  return request<UserResponse>('/users', {
    method: 'POST',
    body: payload,
  });
}

export function updateUser(id: string, payload: UpdateUserRequest) {
  return request<UserResponse>(`/users/${id}`, {
    method: 'PUT',
    body: payload,
  });
}

export function deleteUser(id: string) {
  return request<void>(`/users/${id}`, {
    method: 'DELETE',
  });
}
