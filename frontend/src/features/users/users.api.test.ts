import { beforeEach, describe, expect, it, vi } from 'vitest';
import { createUser, deleteUser, listUsers, updateUser } from './users.api';

describe('users api', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('requests paginated users with server-side sorting', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ content: [], number: 1, size: 20, totalElements: 0, totalPages: 0 }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    );

    await listUsers({ page: 1, size: 20, sort: { field: 'name', direction: 'asc' } });

    expect(fetchMock).toHaveBeenCalledWith('/api/users?page=1&size=20&sort=name%2Casc', expect.objectContaining({ method: 'GET' }));
  });

  it('posts create user payloads', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ id: '1', role: 'ADMIN', name: 'Alice', email: 'alice@example.com' }), {
        status: 201,
        headers: { 'Content-Type': 'application/json' },
      }),
    );

    await createUser({
      role: 'ADMIN',
      name: 'Alice',
      email: 'alice@example.com',
      password: 'secret123',
    });

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/users',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({
          role: 'ADMIN',
          name: 'Alice',
          email: 'alice@example.com',
          password: 'secret123',
        }),
      }),
    );
  });

  it('puts update user payloads', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ id: '1', role: 'READ_ONLY', name: 'Alice Updated', email: 'alice.updated@example.com' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    );

    await updateUser('1', {
      role: 'READ_ONLY',
      name: 'Alice Updated',
      email: 'alice.updated@example.com',
    });

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/users/1',
      expect.objectContaining({
        method: 'PUT',
        body: JSON.stringify({
          role: 'READ_ONLY',
          name: 'Alice Updated',
          email: 'alice.updated@example.com',
        }),
      }),
    );
  });

  it('handles delete user 204 responses', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 204 }));

    await expect(deleteUser('1')).resolves.toBeUndefined();
    expect(fetchMock).toHaveBeenCalledWith('/api/users/1', expect.objectContaining({ method: 'DELETE' }));
  });
});
