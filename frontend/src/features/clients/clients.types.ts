export type ClientResponse = {
  id: string;
  name: string;
  email: string;
  createdAt?: string;
  updatedAt?: string;
};

export type CreateClientRequest = {
  name: string;
  email: string;
};

export type UpdateClientRequest = CreateClientRequest;

export type PageClientResponse = {
  totalPages?: number;
  totalElements?: number;
  first?: boolean;
  last?: boolean;
  size?: number;
  content?: ClientResponse[];
  number?: number;
  numberOfElements?: number;
  empty?: boolean;
};

export type ClientSort = {
  field: string;
  direction: 'asc' | 'desc';
};

export type ListClientsParams = {
  page: number;
  size: number;
  sort?: ClientSort;
};
