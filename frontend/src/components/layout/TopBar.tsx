import MenuIcon from '@mui/icons-material/Menu';
import LogoutOutlinedIcon from '@mui/icons-material/LogoutOutlined';
import { AppBar, Box, IconButton, Toolbar, Typography } from '@mui/material';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate, useRouterState } from '@tanstack/react-router';
import { authQueryKeys, logout } from '../../features/auth/auth.api';
import { useCurrentSession } from '../../features/auth/auth.hooks';

type TopBarProps = {
  sidebarWidth: number;
};

const titleByPath = [
  { path: '/login', title: 'Login' },
  { path: '/dashboard', title: 'Dashboard' },
  { path: '/clients/new', title: 'New client' },
  { path: '/clients', title: 'Clients' },
  { path: '/users/new', title: 'New user' },
  { path: '/users', title: 'Users' },
  { path: '/products', title: 'Products' },
  { path: '/orders', title: 'Orders' },
  { path: '/licenses', title: 'Licenses' },
] as const;

export function TopBar({ sidebarWidth }: TopBarProps) {
  const pathname = useRouterState({ select: (state) => state.location.pathname });
  const title = titleByPath.find((item) => pathname === item.path || pathname.startsWith(`${item.path}/`))?.title ?? 'Back Office';
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const currentSession = useCurrentSession();
  const logoutMutation = useMutation({
    mutationFn: logout,
    onSettled: async () => {
      queryClient.removeQueries({ queryKey: authQueryKeys.currentSession });
      await navigate({ to: '/login' });
    },
  });

  return (
    <AppBar
      position="fixed"
      color="inherit"
      elevation={0}
      sx={{
        ml: { md: `${sidebarWidth}px` },
        width: { md: `calc(100% - ${sidebarWidth}px)` },
        borderBottom: '1px solid #d7dde3',
      }}
    >
      <Toolbar sx={{ gap: 2 }}>
        <IconButton edge="start" sx={{ display: { md: 'none' } }} aria-label="Open navigation">
          <MenuIcon />
        </IconButton>
        <Typography variant="h6" sx={{ fontWeight: 800, flexGrow: 1 }}>
          {title}
        </Typography>
        <Box sx={{ display: { xs: 'none', sm: 'block' }, color: 'text.secondary', fontSize: 14 }}>
          {currentSession.data?.user.name ?? ''}
        </Box>
        <IconButton
          aria-label="Sign out"
          disabled={logoutMutation.isPending}
          onClick={() => logoutMutation.mutate()}
        >
          <LogoutOutlinedIcon />
        </IconButton>
      </Toolbar>
    </AppBar>
  );
}
