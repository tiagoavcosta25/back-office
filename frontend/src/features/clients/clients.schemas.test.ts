import { describe, expect, it } from 'vitest';
import { createClientSchema, updateClientSchema } from './clients.schemas';

describe('client schemas', () => {
  it('accepts a valid create payload', () => {
    const result = createClientSchema.safeParse({
      name: 'ACME',
      email: 'billing@acme.test',
    });

    expect(result.success).toBe(true);
  });

  it('rejects invalid create payloads', () => {
    const result = createClientSchema.safeParse({
      name: '',
      email: 'not-an-email',
    });

    expect(result.success).toBe(false);
  });

  it('accepts a valid update payload', () => {
    const result = updateClientSchema.safeParse({
      name: 'ACME Updated',
      email: 'accounts@acme.test',
    });

    expect(result.success).toBe(true);
  });
});
