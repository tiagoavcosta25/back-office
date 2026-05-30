export type UserRole = 'ADMIN' | 'READ_ONLY';

export type UserResponse = {
  id: string;
  role: UserRole;
  name: string;
  email: string;
  createdAt?: string;
  updatedAt?: string;
};

export type CreateUserRequest = {
  role: UserRole;
  name: string;
  email: string;
  password: string;
};

export type UpdateUserRequest = {
  role: UserRole;
  name: string;
  email: string;
};

export type PageUserResponse = {
  totalPages?: number;
  totalElements?: number;
  first?: boolean;
  last?: boolean;
  size?: number;
  content?: UserResponse[];
  number?: number;
  numberOfElements?: number;
  empty?: boolean;
};

export type UserSort = {
  field: string;
  direction: 'asc' | 'desc';
};

export type ListUsersParams = {
  page: number;
  size: number;
  sort?: UserSort;
};
