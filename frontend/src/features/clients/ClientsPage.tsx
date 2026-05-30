import AddIcon from '@mui/icons-material/Add';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import VisibilityOutlinedIcon from '@mui/icons-material/VisibilityOutlined';
import { Alert, Box, Button, IconButton, Paper, Stack, Tooltip, Typography } from '@mui/material';
import { DataGrid, type GridColDef, type GridPaginationModel, type GridSortModel } from '@mui/x-data-grid';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useNavigate, useSearch } from '@tanstack/react-router';
import { useState } from 'react';
import { ConfirmDialog } from '../../components/feedback/ConfirmDialog';
import { useCanMutate } from '../auth/auth.hooks';
import { formatDateTime } from '../users/users.format';
import { deleteClient, listClients, clientsQueryKeys } from './clients.api';
import type { ClientResponse, ClientSort, ListClientsParams } from './clients.types';

const defaultPage = 0;
const defaultSize = 20;

type ClientsSearch = {
  page: number;
  size: number;
  sort?: string;
};

export function clientsSearchSchema(search: Record<string, unknown>): ClientsSearch {
  return {
    page: parseNumber(search.page, defaultPage),
    size: parseNumber(search.size, defaultSize),
    sort: typeof search.sort === 'string' ? search.sort : undefined,
  };
}

export function ClientsPage() {
  const search = useSearch({ strict: false }) as ClientsSearch;
  const navigate = useNavigate({ from: '/clients' });
  const queryClient = useQueryClient();
  const canMutate = useCanMutate();
  const [clientToDelete, setClientToDelete] = useState<ClientResponse | null>(null);
  const params = searchToParams(search);

  const clientsQuery = useQuery({
    queryKey: clientsQueryKeys.list(params),
    queryFn: ({ signal }) => listClients(params, signal),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteClient,
    onSuccess: async () => {
      setClientToDelete(null);
      await queryClient.invalidateQueries({ queryKey: clientsQueryKeys.all });
    },
  });

  const columns: GridColDef<ClientResponse>[] = [
    { field: 'name', headerName: 'Name', flex: 1, minWidth: 180 },
    { field: 'email', headerName: 'Email', flex: 1.2, minWidth: 220 },
    {
      field: 'createdAt',
      headerName: 'Created',
      width: 180,
      valueFormatter: (value) => formatDateTime(value as string | null),
    },
    {
      field: 'updatedAt',
      headerName: 'Updated',
      width: 180,
      valueFormatter: (value) => formatDateTime(value as string | null),
    },
    {
      field: 'actions',
      headerName: '',
      sortable: false,
      filterable: false,
      width: 144,
      align: 'right',
      renderCell: ({ row }) => (
        <Stack direction="row" spacing={0.5} justifyContent="flex-end" sx={{ width: '100%' }}>
          <Tooltip title="View">
            <IconButton aria-label={`View ${row.name}`} size="small" onClick={() => void navigate({ to: '/clients/$clientId', params: { clientId: row.id } })}>
              <VisibilityOutlinedIcon fontSize="small" />
            </IconButton>
          </Tooltip>
          {canMutate ? (
            <>
              <Tooltip title="Edit">
                <IconButton aria-label={`Edit ${row.name}`} size="small" onClick={() => void navigate({ to: '/clients/$clientId/edit', params: { clientId: row.id } })}>
                  <EditOutlinedIcon fontSize="small" />
                </IconButton>
              </Tooltip>
              <Tooltip title="Delete">
                <IconButton aria-label={`Delete ${row.name}`} size="small" color="error" onClick={() => setClientToDelete(row)}>
                  <DeleteOutlineIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            </>
          ) : null}
        </Stack>
      ),
    },
  ];

  return (
    <Box>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" gap={2} sx={{ mb: 2 }}>
        <Box>
          <Typography variant="h4">Clients</Typography>
          <Typography color="text.secondary">Manage business clients.</Typography>
        </Box>
        {canMutate ? (
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => void navigate({ to: '/clients/new' })}>
            New client
          </Button>
        ) : null}
      </Stack>

      {clientsQuery.isError ? (
        <Alert severity="error" sx={{ mb: 2 }}>
          {clientsQuery.error.message}
        </Alert>
      ) : null}

      <Paper variant="outlined" sx={{ height: 620, width: '100%' }}>
        <DataGrid
          rows={clientsQuery.data?.content ?? []}
          columns={columns}
          rowCount={clientsQuery.data?.totalElements ?? 0}
          loading={clientsQuery.isLoading}
          paginationMode="server"
          sortingMode="server"
          paginationModel={{ page: params.page, pageSize: params.size }}
          pageSizeOptions={[10, 20, 50, 100]}
          sortModel={params.sort ? [{ field: params.sort.field, sort: params.sort.direction }] : []}
          onPaginationModelChange={(model) => void updatePagination(navigate, search, model)}
          onSortModelChange={(model) => void updateSort(navigate, search, model)}
          disableRowSelectionOnClick
          sx={{ border: 0 }}
        />
      </Paper>

      <ConfirmDialog
        open={Boolean(clientToDelete)}
        title="Delete client"
        description={`Delete ${clientToDelete?.name ?? 'this client'}? This action cannot be undone.`}
        confirmLabel="Delete"
        loading={deleteMutation.isPending}
        onClose={() => setClientToDelete(null)}
        onConfirm={() => {
          if (clientToDelete) {
            deleteMutation.mutate(clientToDelete.id);
          }
        }}
      />
    </Box>
  );
}

function searchToParams(search: ClientsSearch): ListClientsParams {
  return {
    page: search.page,
    size: search.size,
    sort: parseSort(search.sort),
  };
}

function parseSort(value?: string): ClientSort | undefined {
  if (!value) {
    return undefined;
  }

  const [field, direction] = value.split(',');

  if (!field || (direction !== 'asc' && direction !== 'desc')) {
    return undefined;
  }

  return { field, direction };
}

function parseNumber(value: unknown, fallback: number) {
  const parsed = Number(value);
  return Number.isInteger(parsed) && parsed >= 0 ? parsed : fallback;
}

function updatePagination(
  navigate: ReturnType<typeof useNavigate>,
  search: ClientsSearch,
  model: GridPaginationModel,
) {
  return navigate({
    to: '/clients',
    search: {
      ...search,
      page: model.page,
      size: model.pageSize,
    },
  });
}

function updateSort(navigate: ReturnType<typeof useNavigate>, search: ClientsSearch, model: GridSortModel) {
  const firstSort = model[0];

  return navigate({
    to: '/clients',
    search: {
      ...search,
      page: 0,
      sort: firstSort?.sort ? `${firstSort.field},${firstSort.sort}` : undefined,
    },
  });
}
