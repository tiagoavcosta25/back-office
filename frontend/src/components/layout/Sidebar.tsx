import DashboardOutlinedIcon from '@mui/icons-material/DashboardOutlined';
import BusinessOutlinedIcon from '@mui/icons-material/BusinessOutlined';
import KeyOutlinedIcon from '@mui/icons-material/KeyOutlined';
import PeopleAltOutlinedIcon from '@mui/icons-material/PeopleAltOutlined';
import ReceiptLongOutlinedIcon from '@mui/icons-material/ReceiptLongOutlined';
import Inventory2OutlinedIcon from '@mui/icons-material/Inventory2Outlined';
import { Box, Divider, Drawer, List, ListItemButton, ListItemIcon, ListItemText, Typography } from '@mui/material';
import { useNavigate, useRouterState } from '@tanstack/react-router';

type SidebarProps = {
  width: number;
};

const navigationItems = [
  { label: 'Dashboard', to: '/dashboard', icon: <DashboardOutlinedIcon /> },
  { label: 'Users', to: '/users', icon: <PeopleAltOutlinedIcon /> },
  { label: 'Clients', to: '/clients', icon: <BusinessOutlinedIcon /> },
  { label: 'Products', to: '/products', icon: <Inventory2OutlinedIcon /> },
  { label: 'Orders', to: '/orders', icon: <ReceiptLongOutlinedIcon /> },
  { label: 'Licenses', to: '/licenses', icon: <KeyOutlinedIcon /> },
] as const;

export function Sidebar({ width }: SidebarProps) {
  const pathname = useRouterState({ select: (state) => state.location.pathname });
  const navigate = useNavigate();

  return (
    <Drawer
      variant="permanent"
      sx={{
        width,
        flexShrink: 0,
        display: { xs: 'none', md: 'block' },
        '& .MuiDrawer-paper': {
          width,
          borderRight: '1px solid #d7dde3',
          boxSizing: 'border-box',
        },
      }}
    >
      <Box sx={{ px: 3, py: 2.25 }}>
        <Typography variant="h6" sx={{ fontWeight: 800, lineHeight: 1.2 }}>
          Back Office
        </Typography>
        <Typography variant="body2" color="text.secondary">
          Operations
        </Typography>
      </Box>
      <Divider />
      <List sx={{ px: 1.5, py: 2 }}>
        {navigationItems.map((item) => {
          const selected = pathname === item.to || pathname.startsWith(`${item.to}/`);

          return (
            <ListItemButton
              key={item.to}
              selected={selected}
              onClick={() => void navigate({ to: item.to })}
              sx={{ borderRadius: 1, mb: 0.5 }}
            >
              <ListItemIcon sx={{ minWidth: 38 }}>{item.icon}</ListItemIcon>
              <ListItemText primary={item.label} />
            </ListItemButton>
          );
        })}
      </List>
    </Drawer>
  );
}
