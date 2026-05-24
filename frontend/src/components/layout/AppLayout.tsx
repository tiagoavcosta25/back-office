import { Box, Toolbar } from '@mui/material';
import type { ReactNode } from 'react';
import { Sidebar } from './Sidebar';
import { TopBar } from './TopBar';

const sidebarWidth = 248;

type AppLayoutProps = {
  children: ReactNode;
};

export function AppLayout({ children }: AppLayoutProps) {
  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <TopBar sidebarWidth={sidebarWidth} />
      <Sidebar width={sidebarWidth} />
      <Box
        component="main"
        sx={{
          flexGrow: 1,
          minWidth: 0,
          px: { xs: 2, md: 3 },
          py: 3,
        }}
      >
        <Toolbar />
        {children}
      </Box>
    </Box>
  );
}
