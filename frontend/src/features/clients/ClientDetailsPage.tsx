import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import { Alert, Box, Button, Divider, Paper, Skeleton, Stack, Typography } from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate, useParams } from '@tanstack/react-router';
import type { ReactNode } from 'react';
import { useState } from 'react';
import { ConfirmDialog } from '../../components/feedback/ConfirmDialog';
import { useCanMutate } from '../auth/auth.hooks';
import { formatDateTime } from '../users/users.format';
import { deleteClient, getClient, clientsQueryKeys } from './clients.api';

export function ClientDetailsPage() {
  const { clientId } = useParams({ strict: false }) as { clientId: string };
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const canMutate = useCanMutate();
  const [deleteOpen, setDeleteOpen] = useState(false);

  const clientQuery = useQuery({
    queryKey: clientsQueryKeys.detail(clientId),
    queryFn: ({ signal }) => getClient(clientId, signal),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteClient,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: clientsQueryKeys.all });
      void navigate({ to: '/clients', search: { page: 0, size: 20 } });
    },
  });

  if (clientQuery.isLoading) {
    return <Skeleton variant="rectangular" height={280} sx={{ borderRadius: 1 }} />;
  }

  if (clientQuery.isError) {
    return <Alert severity="error">{clientQuery.error.message}</Alert>;
  }

  const client = clientQuery.data;

  if (!client) {
    return <Alert severity="error">Client not found</Alert>;
  }

  return (
    <Box>
      <Button startIcon={<ArrowBackIcon />} onClick={() => void navigate({ to: '/clients', search: { page: 0, size: 20 } })} sx={{ mb: 2 }}>
        Back to clients
      </Button>

      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" gap={2} sx={{ mb: 2 }}>
        <Box>
          <Typography variant="h4">{client.name}</Typography>
          <Typography color="text.secondary">{client.email}</Typography>
        </Box>
        {canMutate ? (
          <Stack direction="row" spacing={1}>
            <Button variant="outlined" startIcon={<EditOutlinedIcon />} onClick={() => void navigate({ to: '/clients/$clientId/edit', params: { clientId } })}>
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
          <DetailRow label="Created" value={formatDateTime(client.createdAt)} />
          <Divider />
          <DetailRow label="Updated" value={formatDateTime(client.updatedAt)} />
        </Stack>
      </Paper>

      <ConfirmDialog
        open={deleteOpen}
        title="Delete client"
        description={`Delete ${client.name}? This action cannot be undone.`}
        confirmLabel="Delete"
        loading={deleteMutation.isPending}
        onClose={() => setDeleteOpen(false)}
        onConfirm={() => deleteMutation.mutate(client.id)}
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
