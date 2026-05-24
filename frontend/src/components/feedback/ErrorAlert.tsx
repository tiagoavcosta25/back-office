import { Alert } from '@mui/material';

type ErrorAlertProps = {
  error: unknown;
};

export function ErrorAlert({ error }: ErrorAlertProps) {
  const message = error instanceof Error ? error.message : 'Something went wrong';

  return <Alert severity="error">{message}</Alert>;
}
