import { zodResolver } from '@hookform/resolvers/zod';
import { Alert, Box, Button, MenuItem, Stack, TextField } from '@mui/material';
import { Controller, useForm } from 'react-hook-form';
import { createUserSchema, type CreateUserFormValues, type UpdateUserFormValues, updateUserSchema } from './users.schemas';
import type { UserResponse } from './users.types';

type UserFormProps =
  | {
      mode: 'create';
      loading?: boolean;
      error?: string;
      onSubmit: (values: CreateUserFormValues) => void;
    }
  | {
      mode: 'edit';
      user: UserResponse;
      loading?: boolean;
      error?: string;
      onSubmit: (values: UpdateUserFormValues) => void;
    };

export function UserForm(props: UserFormProps) {
  if (props.mode === 'create') {
    return <CreateUserForm {...props} />;
  }

  return <EditUserForm {...props} />;
}

function CreateUserForm({ loading = false, error, onSubmit }: Extract<UserFormProps, { mode: 'create' }>) {
  const {
    control,
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<CreateUserFormValues>({
    resolver: zodResolver(createUserSchema),
    defaultValues: {
      role: 'READ_ONLY',
      name: '',
      email: '',
      password: '',
    },
  });

  return (
    <Box component="form" onSubmit={handleSubmit(onSubmit)} noValidate>
      <Stack spacing={2}>
        {error ? <Alert severity="error">{error}</Alert> : null}
        <Controller
          name="role"
          control={control}
          render={({ field }) => (
            <TextField select label="Role" error={Boolean(errors.role)} helperText={errors.role?.message} {...field}>
              <MenuItem value="ADMIN">Admin</MenuItem>
              <MenuItem value="READ_ONLY">Read only</MenuItem>
            </TextField>
          )}
        />
        <TextField label="Name" error={Boolean(errors.name)} helperText={errors.name?.message} {...register('name')} />
        <TextField label="Email" type="email" error={Boolean(errors.email)} helperText={errors.email?.message} {...register('email')} />
        <TextField label="Password" type="password" error={Boolean(errors.password)} helperText={errors.password?.message} {...register('password')} />
        <Button type="submit" variant="contained" disabled={loading}>
          Create user
        </Button>
      </Stack>
    </Box>
  );
}

function EditUserForm({ user, loading = false, error, onSubmit }: Extract<UserFormProps, { mode: 'edit' }>) {
  const {
    control,
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<UpdateUserFormValues>({
    resolver: zodResolver(updateUserSchema),
    defaultValues: {
      role: user.role,
      name: user.name,
      email: user.email,
    },
  });

  return (
    <Box component="form" onSubmit={handleSubmit(onSubmit)} noValidate>
      <Stack spacing={2}>
        {error ? <Alert severity="error">{error}</Alert> : null}
        <Controller
          name="role"
          control={control}
          render={({ field }) => (
            <TextField select label="Role" error={Boolean(errors.role)} helperText={errors.role?.message} {...field}>
              <MenuItem value="ADMIN">Admin</MenuItem>
              <MenuItem value="READ_ONLY">Read only</MenuItem>
            </TextField>
          )}
        />
        <TextField label="Name" error={Boolean(errors.name)} helperText={errors.name?.message} {...register('name')} />
        <TextField label="Email" type="email" error={Boolean(errors.email)} helperText={errors.email?.message} {...register('email')} />
        <Button type="submit" variant="contained" disabled={loading}>
          Save changes
        </Button>
      </Stack>
    </Box>
  );
}
