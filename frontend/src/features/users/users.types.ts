import type { components, operations } from '../../api/client/schema';

export type UserResponse = Required<components['schemas']['UserResponse']>;
export type CreateUserRequest = components['schemas']['CreateUserRequest'];
export type UpdateUserRequest = components['schemas']['UpdateUserRequest'];
export type UserType = UserResponse['userType'];
export type PageUserResponse = Omit<components['schemas']['PageUserResponse'], 'content'> & {
  content?: UserResponse[];
};
export type FindAllUsersQuery = operations['findAll']['parameters']['query']['pageable'];

export type UserSort = {
  field: string;
  direction: 'asc' | 'desc';
};

export type ListUsersParams = Omit<FindAllUsersQuery, 'sort'> & {
  page: NonNullable<FindAllUsersQuery['page']>;
  size: NonNullable<FindAllUsersQuery['size']>;
  sort?: UserSort;
};
