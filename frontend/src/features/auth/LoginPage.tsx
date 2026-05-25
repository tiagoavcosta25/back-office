import LockOutlinedIcon from '@mui/icons-material/LockOutlined';
import { zodResolver } from '@hookform/resolvers/zod';
import { Alert, Box, Button, Paper, Stack, TextField, Typography } from '@mui/material';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Navigate, useNavigate } from '@tanstack/react-router';
import { useForm } from 'react-hook-form';
import { ApiError } from '../../api/http';
import { authQueryKeys, login } from './auth.api';
import { isUnauthorized, useCurrentSession } from './auth.hooks';
import { loginSchema, type LoginFormValues } from './auth.schemas';

export function LoginPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const currentSession = useCurrentSession();

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      email: '',
      password: '',
    },
  });

  const loginMutation = useMutation({
    mutationFn: login,
    onSuccess: async (session) => {
      queryClient.setQueryData(authQueryKeys.currentSession, session);
      await navigate({ to: '/users', search: { page: 0, size: 20 } });
    },
  });

  if (currentSession.data) {
    return <Navigate to="/users" search={{ page: 0, size: 20 }} />;
  }

  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'grid',
        placeItems: 'center',
        px: 2,
        py: 4,
        background: 'linear-gradient(135deg, #eef3f1 0%, #f7f8f4 52%, #edf2f7 100%)',
      }}
    >
      <Paper variant="outlined" sx={{ width: '100%', maxWidth: 420, p: { xs: 3, sm: 4 } }}>
        <Stack spacing={3}>
          <Stack spacing={1}>
            <Box
              sx={{
                width: 42,
                height: 42,
                display: 'grid',
                placeItems: 'center',
                borderRadius: 1,
                bgcolor: 'primary.main',
                color: 'primary.contrastText',
              }}
            >
              <LockOutlinedIcon />
            </Box>
            <Typography variant="h4">Sign in</Typography>
            <Typography color="text.secondary">Access the back office.</Typography>
          </Stack>

          {loginMutation.error ? <Alert severity="error">{loginErrorMessage(loginMutation.error)}</Alert> : null}

          <Box component="form" noValidate onSubmit={handleSubmit((values) => loginMutation.mutate(values))}>
            <Stack spacing={2}>
              <TextField
                label="Email"
                type="email"
                autoComplete="email"
                autoFocus
                error={Boolean(errors.email)}
                helperText={errors.email?.message}
                {...register('email')}
              />
              <TextField
                label="Password"
                type="password"
                autoComplete="current-password"
                error={Boolean(errors.password)}
                helperText={errors.password?.message}
                {...register('password')}
              />
              <Button type="submit" variant="contained" size="large" disabled={loginMutation.isPending}>
                Sign in
              </Button>
            </Stack>
          </Box>
        </Stack>
      </Paper>
    </Box>
  );
}

function loginErrorMessage(error: unknown) {
  if (isUnauthorized(error)) {
    return 'Invalid credentials';
  }

  if (error instanceof ApiError || error instanceof Error) {
    return error.message;
  }

  return 'Unable to sign in';
}
