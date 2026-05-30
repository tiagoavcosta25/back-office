import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { Alert, Box, Button, Paper, Skeleton, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate, useParams } from '@tanstack/react-router';
import { ApiError } from '../../api/http';
import { useCanMutate } from '../auth/auth.hooks';
import { createClient, getClient, updateClient, clientsQueryKeys } from './clients.api';
import { ClientForm } from './ClientForm';
import type { CreateClientFormValues, UpdateClientFormValues } from './clients.schemas';

type ClientFormPageProps = {
  mode: 'create' | 'edit';
};

export function ClientFormPage({ mode }: ClientFormPageProps) {
  const params = useParams({ strict: false }) as { clientId?: string };
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const canMutate = useCanMutate();
  const clientId = params.clientId;

  const clientQuery = useQuery({
    queryKey: clientsQueryKeys.detail(clientId ?? ''),
    queryFn: ({ signal }) => getClient(clientId ?? '', signal),
    enabled: mode === 'edit' && Boolean(clientId),
  });

  const createMutation = useMutation({
    mutationFn: createClient,
    onSuccess: async (client) => {
      await queryClient.invalidateQueries({ queryKey: clientsQueryKeys.all });
      void navigate({ to: '/clients/$clientId', params: { clientId: client.id } });
    },
  });

  const updateMutation = useMutation({
    mutationFn: (values: UpdateClientFormValues) => updateClient(clientId ?? '', values),
    onSuccess: async (client) => {
      await queryClient.invalidateQueries({ queryKey: clientsQueryKeys.all });
      void navigate({ to: '/clients/$clientId', params: { clientId: client.id } });
    },
  });

  const title = mode === 'create' ? 'New client' : 'Edit client';

  if (mode === 'edit' && !clientId) {
    return <Alert severity="error">Client id is required</Alert>;
  }

  if (!canMutate) {
    return <Alert severity="warning">You do not have permission to modify clients.</Alert>;
  }

  return (
    <Box>
      <Button startIcon={<ArrowBackIcon />} onClick={() => void navigate({ to: '/clients', search: { page: 0, size: 20 } })} sx={{ mb: 2 }}>
        Back to clients
      </Button>
      <Typography variant="h4" sx={{ mb: 2 }}>
        {title}
      </Typography>

      <Paper variant="outlined" sx={{ p: 3, maxWidth: 620 }}>
        {mode === 'create' ? (
          <ClientForm
            mode="create"
            loading={createMutation.isPending}
            error={mutationError(createMutation.error)}
            onSubmit={(values: CreateClientFormValues) => createMutation.mutate(values)}
          />
        ) : null}

        {mode === 'edit' && clientQuery.isLoading ? <Skeleton variant="rectangular" height={180} /> : null}
        {mode === 'edit' && clientQuery.isError ? <Alert severity="error">{clientQuery.error.message}</Alert> : null}
        {mode === 'edit' && clientQuery.data ? (
          <ClientForm
            mode="edit"
            client={clientQuery.data}
            loading={updateMutation.isPending}
            error={mutationError(updateMutation.error)}
            onSubmit={(values: UpdateClientFormValues) => updateMutation.mutate(values)}
          />
        ) : null}
      </Paper>
    </Box>
  );
}

function mutationError(error: unknown) {
  if (!error) {
    return undefined;
  }

  if (error instanceof ApiError || error instanceof Error) {
    return error.message;
  }

  return 'Something went wrong';
}
