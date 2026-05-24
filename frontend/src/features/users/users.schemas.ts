import { z } from 'zod';

const baseUserSchema = z.object({
  name: z.string().trim().min(1, 'Name is required').max(255, 'Name is too long'),
  email: z.string().trim().min(1, 'Email is required').email('Enter a valid email').max(255, 'Email is too long'),
});

export const createUserSchema = baseUserSchema.extend({
  userType: z.enum(['ADMIN', 'CLIENT']),
  password: z.string().min(8, 'Password must have at least 8 characters').max(255, 'Password is too long'),
});

export const updateUserSchema = baseUserSchema;

export type CreateUserFormValues = z.infer<typeof createUserSchema>;
export type UpdateUserFormValues = z.infer<typeof updateUserSchema>;
