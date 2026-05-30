import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { Alert, Box, Button, Paper, Skeleton, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate, useParams } from '@tanstack/react-router';
import { ApiError } from '../../api/http';
import { useCanMutate } from '../auth/auth.hooks';
import { createUser, getUser, updateUser, usersQueryKeys } from './users.api';
import { UserForm } from './UserForm';
import type { CreateUserFormValues, UpdateUserFormValues } from './users.schemas';

type UserFormPageProps = {
  mode: 'create' | 'edit';
};

export function UserFormPage({ mode }: UserFormPageProps) {
  const params = useParams({ strict: false }) as { userId?: string };
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const canMutate = useCanMutate();
  const userId = params.userId;

  const userQuery = useQuery({
    queryKey: usersQueryKeys.detail(userId ?? ''),
    queryFn: ({ signal }) => getUser(userId ?? '', signal),
    enabled: mode === 'edit' && Boolean(userId),
  });

  const createMutation = useMutation({
    mutationFn: createUser,
    onSuccess: async (user) => {
      await queryClient.invalidateQueries({ queryKey: usersQueryKeys.all });
      void navigate({ to: '/users/$userId', params: { userId: user.id } });
    },
  });

  const updateMutation = useMutation({
    mutationFn: (values: UpdateUserFormValues) => updateUser(userId ?? '', values),
    onSuccess: async (user) => {
      await queryClient.invalidateQueries({ queryKey: usersQueryKeys.all });
      void navigate({ to: '/users/$userId', params: { userId: user.id } });
    },
  });

  const title = mode === 'create' ? 'New user' : 'Edit user';

  if (mode === 'edit' && !userId) {
    return <Alert severity="error">User id is required</Alert>;
  }

  if (!canMutate) {
    return <Alert severity="warning">You do not have permission to modify users.</Alert>;
  }

  return (
    <Box>
      <Button startIcon={<ArrowBackIcon />} onClick={() => void navigate({ to: '/users', search: { page: 0, size: 20 } })} sx={{ mb: 2 }}>
        Back to users
      </Button>
      <Typography variant="h4" sx={{ mb: 2 }}>
        {title}
      </Typography>

      <Paper variant="outlined" sx={{ p: 3, maxWidth: 620 }}>
        {mode === 'create' ? (
          <UserForm
            mode="create"
            loading={createMutation.isPending}
            error={mutationError(createMutation.error)}
            onSubmit={(values: CreateUserFormValues) => createMutation.mutate(values)}
          />
        ) : null}

        {mode === 'edit' && userQuery.isLoading ? <Skeleton variant="rectangular" height={220} /> : null}
        {mode === 'edit' && userQuery.isError ? <Alert severity="error">{userQuery.error.message}</Alert> : null}
        {mode === 'edit' && userQuery.data ? (
          <UserForm
            mode="edit"
            user={userQuery.data}
            loading={updateMutation.isPending}
            error={mutationError(updateMutation.error)}
            onSubmit={(values: UpdateUserFormValues) => updateMutation.mutate(values)}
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
