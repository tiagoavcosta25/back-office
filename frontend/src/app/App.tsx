import { CssBaseline, ThemeProvider } from '@mui/material';
import { QueryClientProvider } from '@tanstack/react-query';
import type { ReactNode } from 'react';
import { queryClient } from './queryClient';
import { theme } from '../theme/theme';
import { AuthEventBridge } from '../features/auth/AuthEventBridge';

type AppProps = {
  children: ReactNode;
};

export function App({ children }: AppProps) {
  return (
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={theme}>
        <CssBaseline />
        <AuthEventBridge />
        {children}
      </ThemeProvider>
    </QueryClientProvider>
  );
}
