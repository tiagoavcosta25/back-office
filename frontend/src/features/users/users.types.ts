import type { components } from '../../api/client/schema';

export type UserResponse = components['schemas']['UserResponse'];
export type CreateUserRequest = components['schemas']['CreateUserRequest'];
export type UpdateUserRequest = components['schemas']['UpdateUserRequest'];
export type UserType = UserResponse['userType'];
export type PageUserResponse = components['schemas']['PageUserResponse'];

export type UserSort = {
  field: string;
  direction: 'asc' | 'desc';
};

export type ListUsersParams = {
  page: number;
  size: number;
  sort?: UserSort;
};
