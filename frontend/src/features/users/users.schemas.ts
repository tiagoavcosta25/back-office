import { z } from 'zod';
import type { CreateUserRequest, UpdateUserRequest } from './users.types';

const baseUserSchema = z.object({
  name: z.string().trim().min(1, 'Name is required').max(255, 'Name is too long'),
  email: z.string().trim().min(1, 'Email is required').email('Enter a valid email').max(255, 'Email is too long'),
});

export const createUserSchema: z.ZodType<CreateUserRequest> = baseUserSchema.extend({
  userType: z.enum(['ADMIN', 'CLIENT']),
  password: z.string().min(8, 'Password must have at least 8 characters').max(255, 'Password is too long'),
});

export const updateUserSchema: z.ZodType<UpdateUserRequest> = baseUserSchema;

export type CreateUserFormValues = CreateUserRequest;
export type UpdateUserFormValues = UpdateUserRequest;
