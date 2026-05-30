import { z } from 'zod';
import type { CreateUserRequest, UpdateUserRequest } from './users.types';

const baseUserSchema = z.object({
  name: z.string().trim().min(1, 'Name is required').max(255, 'Name is too long'),
  email: z.string().trim().min(1, 'Email is required').email('Enter a valid email').max(255, 'Email is too long'),
});

export const createUserSchema = baseUserSchema.extend({
  role: z.enum(['ADMIN', 'READ_ONLY']),
  password: z.string().min(8, 'Password must have at least 8 characters').max(255, 'Password is too long'),
}) satisfies z.ZodType<CreateUserRequest>;

export const updateUserSchema = baseUserSchema.extend({
  role: z.enum(['ADMIN', 'READ_ONLY']),
}) satisfies z.ZodType<UpdateUserRequest>;

export type CreateUserFormValues = z.infer<typeof createUserSchema>;
export type UpdateUserFormValues = z.infer<typeof updateUserSchema>;
