import { beforeEach, describe, expect, it, vi } from 'vitest';
import { getCurrentSession, login, logout } from './auth.api';

describe('auth api', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('posts login payloads with credentials included', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ id: 'session-1', ttl: 120, createdAt: '2026-05-25T10:00:00' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    );

    await login({ email: 'alice@example.com', password: 'secret123' });

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/login',
      expect.objectContaining({
        method: 'POST',
        credentials: 'include',
        body: JSON.stringify({ email: 'alice@example.com', password: 'secret123' }),
      }),
    );
  });

  it('gets the current cookie-backed session', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ id: 'session-1', ttl: 120, createdAt: '2026-05-25T10:00:00' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    );

    await getCurrentSession();

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/session/current',
      expect.objectContaining({
        method: 'GET',
        credentials: 'include',
      }),
    );
  });

  it('deletes the current cookie-backed session', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(null, { status: 204 }));

    await expect(logout()).resolves.toBeUndefined();

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/session/current',
      expect.objectContaining({
        method: 'DELETE',
        credentials: 'include',
      }),
    );
  });
});
