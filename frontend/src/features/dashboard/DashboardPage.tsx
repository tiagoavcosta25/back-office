import { Box, Paper, Typography } from '@mui/material';

export function DashboardPage() {
  return (
    <Box>
      <Typography variant="h4" sx={{ mb: 2 }}>
        Dashboard
      </Typography>
      <Paper variant="outlined" sx={{ p: 3 }}>
        <Typography color="text.secondary">Dashboard metrics will be added after the core user workflows.</Typography>
      </Paper>
    </Box>
  );
}
