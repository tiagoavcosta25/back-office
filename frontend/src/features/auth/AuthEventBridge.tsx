import { useEffect } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { AUTH_UNAUTHORIZED_EVENT } from '../../api/http';
import { clientsQueryKeys } from '../clients/clients.api';
import { usersQueryKeys } from '../users/users.api';
import { authQueryKeys } from './auth.api';

export function AuthEventBridge() {
  const queryClient = useQueryClient();

  useEffect(() => {
    function handleUnauthorized() {
      queryClient.setQueryData(authQueryKeys.currentSession, null);
      queryClient.removeQueries({ queryKey: clientsQueryKeys.all });
      queryClient.removeQueries({ queryKey: usersQueryKeys.all });
    }

    window.addEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized);

    return () => {
      window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized);
    };
  }, [queryClient]);

  return null;
}
