import { createTheme } from '@mui/material/styles';

export const theme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: '#1f6f5b',
      dark: '#14513f',
    },
    secondary: {
      main: '#b86f17',
    },
    background: {
      default: '#f3f5f7',
      paper: '#ffffff',
    },
    error: {
      main: '#b42318',
    },
  },
  shape: {
    borderRadius: 6,
  },
  typography: {
    fontFamily: '"Aptos", "Segoe UI", sans-serif',
    h4: {
      fontSize: '1.65rem',
      fontWeight: 700,
      letterSpacing: 0,
    },
    h5: {
      fontSize: '1.2rem',
      fontWeight: 700,
      letterSpacing: 0,
    },
    button: {
      letterSpacing: 0,
      textTransform: 'none',
      fontWeight: 700,
    },
  },
  components: {
    MuiButton: {
      defaultProps: {
        disableElevation: true,
      },
    },
    MuiPaper: {
      styleOverrides: {
        root: {
          backgroundImage: 'none',
        },
      },
    },
  },
});
