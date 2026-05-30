import { beforeEach, describe, expect, it, vi } from 'vitest';
import { createClient, deleteClient, listClients, updateClient } from './clients.api';

describe('clients api', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('requests paginated clients with server-side sorting', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ content: [], number: 1, size: 20, totalElements: 0, totalPages: 0 }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    );

    await listClients({ page: 1, size: 20, sort: { field: 'name', direction: 'asc' } });

    expect(fetchMock).toHaveBeenCalledWith('/api/clients?page=1&size=20&sort=name%2Casc', expect.objectContaining({ method: 'GET' }));
  });

  it('posts create client payloads', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ id: '1', name: 'ACME', email: 'billing@acme.test' }), {
        status: 201,
        headers: { 'Content-Type': 'application/json' },
      }),
    );

    await createClient({
      name: 'ACME',
      email: 'billing@acme.test',
    });

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/clients',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({
          name: 'ACME',
          email: 'billing@acme.test',
        }),
      }),
    );
  });

  it('puts update client payloads', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ id: '1', name: 'ACME Updated', email: 'accounts@acme.test' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    );

    await updateClient('1', {
      name: 'ACME Updated',
      email: 'accounts@acme.test',
    });

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/clients/1',
      expect.objectContaining({
        method: 'PUT',
        body: JSON.stringify({
          name: 'ACME Updated',
          email: 'accounts@acme.test',
        }),
      }),
    );
  });

  it('handles delete client 204 responses', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 204 }));

    await expect(deleteClient('1')).resolves.toBeUndefined();
    expect(fetchMock).toHaveBeenCalledWith('/api/clients/1', expect.objectContaining({ method: 'DELETE' }));
  });
});
