import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import { Alert, Box, Button, Chip, Divider, Paper, Skeleton, Stack, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate, useParams } from '@tanstack/react-router';
import type { ReactNode } from 'react';
import { useState } from 'react';
import { ConfirmDialog } from '../../components/feedback/ConfirmDialog';
import { useCanMutate } from '../auth/auth.hooks';
import { deleteUser, getUser, usersQueryKeys } from './users.api';
import { formatDateTime } from './users.format';

export function UserDetailsPage() {
  const { userId } = useParams({ strict: false }) as { userId: string };
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const canMutate = useCanMutate();
  const [deleteOpen, setDeleteOpen] = useState(false);

  const userQuery = useQuery({
    queryKey: usersQueryKeys.detail(userId),
    queryFn: ({ signal }) => getUser(userId, signal),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteUser,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: usersQueryKeys.all });
      void navigate({ to: '/users', search: { page: 0, size: 20 } });
    },
  });

  if (userQuery.isLoading) {
    return <Skeleton variant="rectangular" height={320} sx={{ borderRadius: 1 }} />;
  }

  if (userQuery.isError) {
    return <Alert severity="error">{userQuery.error.message}</Alert>;
  }

  const user = userQuery.data;

  if (!user) {
    return <Alert severity="error">User not found</Alert>;
  }

  return (
    <Box>
      <Button startIcon={<ArrowBackIcon />} onClick={() => void navigate({ to: '/users', search: { page: 0, size: 20 } })} sx={{ mb: 2 }}>
        Back to users
      </Button>

      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" gap={2} sx={{ mb: 2 }}>
        <Box>
          <Typography variant="h4">{user.name}</Typography>
          <Typography color="text.secondary">{user.email}</Typography>
        </Box>
        {canMutate ? (
          <Stack direction="row" spacing={1}>
            <Button variant="outlined" startIcon={<EditOutlinedIcon />} onClick={() => void navigate({ to: '/users/$userId/edit', params: { userId } })}>
              Edit
            </Button>
            <Button color="error" variant="outlined" startIcon={<DeleteOutlineIcon />} onClick={() => setDeleteOpen(true)}>
              Delete
            </Button>
          </Stack>
        ) : null}
      </Stack>

      <Paper variant="outlined" sx={{ p: 3, maxWidth: 760 }}>
        <Stack spacing={2}>
          <DetailRow label="Role" value={<Chip label={user.role} size="small" />} />
          <Divider />
          <DetailRow label="Created" value={formatDateTime(user.createdAt)} />
          <Divider />
          <DetailRow label="Updated" value={formatDateTime(user.updatedAt)} />
        </Stack>
      </Paper>

      <ConfirmDialog
        open={deleteOpen}
        title="Delete user"
        description={`Delete ${user.name}? This action cannot be undone.`}
        confirmLabel="Delete"
        loading={deleteMutation.isPending}
        onClose={() => setDeleteOpen(false)}
        onConfirm={() => deleteMutation.mutate(user.id)}
      />
    </Box>
  );
}

type DetailRowProps = {
  label: string;
  value: ReactNode;
};

function DetailRow({ label, value }: DetailRowProps) {
  return (
    <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" gap={1}>
      <Typography color="text.secondary">{label}</Typography>
      <Box sx={{ fontWeight: 700 }}>{value}</Box>
    </Stack>
  );
}
