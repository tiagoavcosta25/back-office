import { describe, expect, it } from 'vitest';
import { createUserSchema, updateUserSchema } from './users.schemas';

describe('user schemas', () => {
  it('accepts a valid create payload', () => {
    const result = createUserSchema.safeParse({
      role: 'ADMIN',
      name: 'Alice',
      email: 'alice@example.com',
      password: 'secret123',
    });

    expect(result.success).toBe(true);
  });

  it('rejects invalid create payloads', () => {
    const result = createUserSchema.safeParse({
      role: 'CLIENT',
      name: '',
      email: 'not-an-email',
      password: 'short',
    });

    expect(result.success).toBe(false);
  });

  it('does not require password for updates', () => {
    const result = updateUserSchema.safeParse({
      role: 'READ_ONLY',
      name: 'Alice Updated',
      email: 'alice.updated@example.com',
    });

    expect(result.success).toBe(true);
  });
});
