import { zodResolver } from '@hookform/resolvers/zod';
import { Alert, Box, Button, Stack, TextField } from '@mui/material';
import { useForm } from 'react-hook-form';
import { createClientSchema, type CreateClientFormValues, type UpdateClientFormValues, updateClientSchema } from './clients.schemas';
import type { ClientResponse } from './clients.types';

type ClientFormProps =
  | {
      mode: 'create';
      loading?: boolean;
      error?: string;
      onSubmit: (values: CreateClientFormValues) => void;
    }
  | {
      mode: 'edit';
      client: ClientResponse;
      loading?: boolean;
      error?: string;
      onSubmit: (values: UpdateClientFormValues) => void;
    };

export function ClientForm(props: ClientFormProps) {
  if (props.mode === 'create') {
    return <CreateClientForm {...props} />;
  }

  return <EditClientForm {...props} />;
}

function CreateClientForm({ loading = false, error, onSubmit }: Extract<ClientFormProps, { mode: 'create' }>) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<CreateClientFormValues>({
    resolver: zodResolver(createClientSchema),
    defaultValues: {
      name: '',
      email: '',
    },
  });

  return (
    <Box component="form" onSubmit={handleSubmit(onSubmit)} noValidate>
      <Stack spacing={2}>
        {error ? <Alert severity="error">{error}</Alert> : null}
        <TextField label="Name" error={Boolean(errors.name)} helperText={errors.name?.message} {...register('name')} />
        <TextField label="Email" type="email" error={Boolean(errors.email)} helperText={errors.email?.message} {...register('email')} />
        <Button type="submit" variant="contained" disabled={loading}>
          Create client
        </Button>
      </Stack>
    </Box>
  );
}

function EditClientForm({ client, loading = false, error, onSubmit }: Extract<ClientFormProps, { mode: 'edit' }>) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<UpdateClientFormValues>({
    resolver: zodResolver(updateClientSchema),
    defaultValues: {
      name: client.name,
      email: client.email,
    },
  });

  return (
    <Box component="form" onSubmit={handleSubmit(onSubmit)} noValidate>
      <Stack spacing={2}>
        {error ? <Alert severity="error">{error}</Alert> : null}
        <TextField label="Name" error={Boolean(errors.name)} helperText={errors.name?.message} {...register('name')} />
        <TextField label="Email" type="email" error={Boolean(errors.email)} helperText={errors.email?.message} {...register('email')} />
        <Button type="submit" variant="contained" disabled={loading}>
          Save changes
        </Button>
      </Stack>
    </Box>
  );
}
