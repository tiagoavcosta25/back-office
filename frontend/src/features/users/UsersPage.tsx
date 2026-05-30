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
import { deleteUser, listUsers, usersQueryKeys } from './users.api';
import { formatDateTime } from './users.format';
import type { ListUsersParams, UserResponse, UserSort } from './users.types';

const defaultPage = 0;
const defaultSize = 20;

type UsersSearch = {
  page: number;
  size: number;
  sort?: string;
};

export function usersSearchSchema(search: Record<string, unknown>): UsersSearch {
  return {
    page: parseNumber(search.page, defaultPage),
    size: parseNumber(search.size, defaultSize),
    sort: typeof search.sort === 'string' ? search.sort : undefined,
  };
}

export function UsersPage() {
  const search = useSearch({ strict: false }) as UsersSearch;
  const navigate = useNavigate({ from: '/users' });
  const queryClient = useQueryClient();
  const canMutate = useCanMutate();
  const [userToDelete, setUserToDelete] = useState<UserResponse | null>(null);
  const params = searchToParams(search);

  const usersQuery = useQuery({
    queryKey: usersQueryKeys.list(params),
    queryFn: ({ signal }) => listUsers(params, signal),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteUser,
    onSuccess: async () => {
      setUserToDelete(null);
      await queryClient.invalidateQueries({ queryKey: usersQueryKeys.all });
    },
  });

  const columns: GridColDef<UserResponse>[] = [
    { field: 'name', headerName: 'Name', flex: 1, minWidth: 180 },
    { field: 'email', headerName: 'Email', flex: 1.2, minWidth: 220 },
    { field: 'role', headerName: 'Role', width: 130 },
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
            <IconButton aria-label={`View ${row.name}`} size="small" onClick={() => void navigate({ to: '/users/$userId', params: { userId: row.id } })}>
              <VisibilityOutlinedIcon fontSize="small" />
            </IconButton>
          </Tooltip>
          {canMutate ? (
            <>
              <Tooltip title="Edit">
                <IconButton aria-label={`Edit ${row.name}`} size="small" onClick={() => void navigate({ to: '/users/$userId/edit', params: { userId: row.id } })}>
                  <EditOutlinedIcon fontSize="small" />
                </IconButton>
              </Tooltip>
              <Tooltip title="Delete">
                <IconButton aria-label={`Delete ${row.name}`} size="small" color="error" onClick={() => setUserToDelete(row)}>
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
          <Typography variant="h4">Users</Typography>
          <Typography color="text.secondary">Manage back office user accounts.</Typography>
        </Box>
        {canMutate ? (
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => void navigate({ to: '/users/new' })}>
            New user
          </Button>
        ) : null}
      </Stack>

      {usersQuery.isError ? (
        <Alert severity="error" sx={{ mb: 2 }}>
          {usersQuery.error.message}
        </Alert>
      ) : null}

      <Paper variant="outlined" sx={{ height: 620, width: '100%' }}>
        <DataGrid
          rows={usersQuery.data?.content ?? []}
          columns={columns}
          rowCount={usersQuery.data?.totalElements ?? 0}
          loading={usersQuery.isLoading}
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
        open={Boolean(userToDelete)}
        title="Delete user"
        description={`Delete ${userToDelete?.name ?? 'this user'}? This action cannot be undone.`}
        confirmLabel="Delete"
        loading={deleteMutation.isPending}
        onClose={() => setUserToDelete(null)}
        onConfirm={() => {
          if (userToDelete) {
            deleteMutation.mutate(userToDelete.id);
          }
        }}
      />
    </Box>
  );
}

function searchToParams(search: UsersSearch): ListUsersParams {
  return {
    page: search.page,
    size: search.size,
    sort: parseSort(search.sort),
  };
}

function parseSort(value?: string): UserSort | undefined {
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
  search: UsersSearch,
  model: GridPaginationModel,
) {
  return navigate({
    to: '/users',
    search: {
      ...search,
      page: model.page,
      size: model.pageSize,
    },
  });
}

function updateSort(navigate: ReturnType<typeof useNavigate>, search: UsersSearch, model: GridSortModel) {
  const firstSort = model[0];

  return navigate({
    to: '/users',
    search: {
      ...search,
      page: 0,
      sort: firstSort?.sort ? `${firstSort.field},${firstSort.sort}` : undefined,
    },
  });
}
