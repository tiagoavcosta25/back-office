import { describe, expect, it } from 'vitest';
import { loginSchema } from './auth.schemas';

describe('loginSchema', () => {
  it('accepts valid credentials and trims email', () => {
    expect(
      loginSchema.parse({
        email: ' alice@example.com ',
        password: 'secret123',
      }),
    ).toEqual({
      email: 'alice@example.com',
      password: 'secret123',
    });
  });

  it('rejects invalid credentials', () => {
    const result = loginSchema.safeParse({
      email: 'not-an-email',
      password: 'short',
    });

    expect(result.success).toBe(false);
  });
});
