import { useQuery } from '@tanstack/react-query';
import { ApiError } from '../../api/http';
import { authQueryKeys, getCurrentSession } from './auth.api';

export function useCurrentSession() {
  return useQuery({
    queryKey: authQueryKeys.currentSession,
    queryFn: ({ signal }) => getCurrentSession(signal),
    retry: false,
  });
}

export function useCurrentUserRole() {
  const currentSession = useCurrentSession();

  return currentSession.data?.user.role;
}

export function useCanMutate() {
  return useCurrentUserRole() === 'ADMIN';
}

export function isUnauthorized(error: unknown) {
  return error instanceof ApiError && error.status === 401;
}
