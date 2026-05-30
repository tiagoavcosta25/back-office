export type LoginRequest = {
  email: string;
  password: string;
};

export type UserRole = 'ADMIN' | 'READ_ONLY';

export type SessionResponse = {
  id: string;
  ttl: number;
  createdAt: string;
  user: {
    id: string;
    name: string;
    email: string;
    role: UserRole;
  };
};
