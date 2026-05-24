import { Paper, Typography } from '@mui/material';

type PlaceholderPageProps = {
  title: string;
};

export function PlaceholderPage({ title }: PlaceholderPageProps) {
  return (
    <>
      <Typography variant="h4" sx={{ mb: 2 }}>
        {title}
      </Typography>
      <Paper variant="outlined" sx={{ p: 3 }}>
        <Typography color="text.secondary">This area is planned for a later phase.</Typography>
      </Paper>
    </>
  );
}
