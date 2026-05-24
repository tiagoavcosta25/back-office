import MenuIcon from '@mui/icons-material/Menu';
import { AppBar, Box, IconButton, Toolbar, Typography } from '@mui/material';
import { useRouterState } from '@tanstack/react-router';

type TopBarProps = {
  sidebarWidth: number;
};

const titleByPath = [
  { path: '/login', title: 'Login' },
  { path: '/dashboard', title: 'Dashboard' },
  { path: '/users/new', title: 'New user' },
  { path: '/users', title: 'Users' },
  { path: '/products', title: 'Products' },
  { path: '/orders', title: 'Orders' },
  { path: '/licenses', title: 'Licenses' },
] as const;

export function TopBar({ sidebarWidth }: TopBarProps) {
  const pathname = useRouterState({ select: (state) => state.location.pathname });
  const title = titleByPath.find((item) => pathname === item.path || pathname.startsWith(`${item.path}/`))?.title ?? 'Back Office';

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
          Admin
        </Box>
      </Toolbar>
    </AppBar>
  );
}
