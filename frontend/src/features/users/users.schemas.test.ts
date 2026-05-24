import { describe, expect, it } from 'vitest';
import { createUserSchema, updateUserSchema } from './users.schemas';

describe('user schemas', () => {
  it('accepts a valid create payload', () => {
    const result = createUserSchema.safeParse({
      userType: 'ADMIN',
      name: 'Alice',
      email: 'alice@example.com',
      password: 'secret123',
    });

    expect(result.success).toBe(true);
  });

  it('rejects invalid create payloads', () => {
    const result = createUserSchema.safeParse({
      userType: 'CLIENT',
      name: '',
      email: 'not-an-email',
      password: 'short',
    });

    expect(result.success).toBe(false);
  });

  it('does not require password or phone number for updates', () => {
    const result = updateUserSchema.safeParse({
      name: 'Alice Updated',
      email: 'alice.updated@example.com',
    });

    expect(result.success).toBe(true);
  });
});
