import { z } from 'zod';
import type { CreateClientRequest, UpdateClientRequest } from './clients.types';

export const clientSchema = z.object({
  name: z.string().trim().min(1, 'Name is required').max(255, 'Name is too long'),
  email: z.string().trim().min(1, 'Email is required').email('Enter a valid email').max(255, 'Email is too long'),
});

export const createClientSchema = clientSchema satisfies z.ZodType<CreateClientRequest>;
export const updateClientSchema = clientSchema satisfies z.ZodType<UpdateClientRequest>;

export type CreateClientFormValues = z.infer<typeof createClientSchema>;
export type UpdateClientFormValues = z.infer<typeof updateClientSchema>;
