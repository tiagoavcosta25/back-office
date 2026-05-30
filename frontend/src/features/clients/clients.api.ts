import { request } from '../../api/http';
import type { ClientResponse, CreateClientRequest, ListClientsParams, PageClientResponse, UpdateClientRequest } from './clients.types';

export const clientsQueryKeys = {
  all: ['clients'] as const,
  list: (params: ListClientsParams) => [...clientsQueryKeys.all, 'list', params] as const,
  detail: (id: string) => [...clientsQueryKeys.all, 'detail', id] as const,
};

export function listClients(params: ListClientsParams, signal?: AbortSignal) {
  const searchParams = new URLSearchParams({
    page: String(params.page),
    size: String(params.size),
  });

  if (params.sort) {
    searchParams.set('sort', `${params.sort.field},${params.sort.direction}`);
  }

  return request<PageClientResponse>(`/clients?${searchParams.toString()}`, { signal });
}

export function getClient(id: string, signal?: AbortSignal) {
  return request<ClientResponse>(`/clients/${id}`, { signal });
}

export function createClient(payload: CreateClientRequest) {
  return request<ClientResponse>('/clients', {
    method: 'POST',
    body: payload,
  });
}

export function updateClient(id: string, payload: UpdateClientRequest) {
  return request<ClientResponse>(`/clients/${id}`, {
    method: 'PUT',
    body: payload,
  });
}

export function deleteClient(id: string) {
  return request<void>(`/clients/${id}`, {
    method: 'DELETE',
  });
}
