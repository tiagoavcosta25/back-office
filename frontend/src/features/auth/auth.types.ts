export type LoginRequest = {
  email: string;
  password: string;
};

export type SessionResponse = {
  id: string;
  ttl: number;
  createdAt: string;
};
