import { z } from 'zod';
import type { LoginRequest } from './auth.types';

export const loginSchema: z.ZodType<LoginRequest> = z.object({
  email: z.string().trim().min(1, 'Email is required').email('Enter a valid email').max(255, 'Email is too long'),
  password: z.string().min(8, 'Password must have at least 8 characters').max(255, 'Password is too long'),
});

export type LoginFormValues = LoginRequest;
