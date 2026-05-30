import { createRootRoute, createRoute, createRouter, Navigate, Outlet } from '@tanstack/react-router';
import { Alert, Box, CircularProgress } from '@mui/material';
import { AppLayout } from '../components/layout/AppLayout';
import { PlaceholderPage } from '../components/layout/PlaceholderPage';
import { LoginPage } from '../features/auth/LoginPage';
import { isUnauthorized, useCurrentSession } from '../features/auth/auth.hooks';
import { ClientDetailsPage } from '../features/clients/ClientDetailsPage';
import { ClientFormPage } from '../features/clients/ClientFormPage';
import { ClientsPage, clientsSearchSchema } from '../features/clients/ClientsPage';
import { DashboardPage } from '../features/dashboard/DashboardPage';
import { UserDetailsPage } from '../features/users/UserDetailsPage';
import { UserFormPage } from '../features/users/UserFormPage';
import { UsersPage, usersSearchSchema } from '../features/users/UsersPage';

const rootRoute = createRootRoute({
  component: () => <Outlet />,
});

const authenticatedRoute = createRoute({
  getParentRoute: () => rootRoute,
  id: 'authenticated',
  component: AuthenticatedLayout,
});

const indexRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/',
  component: () => <Navigate to="/users" search={{ page: 0, size: 20 }} />,
});

const dashboardRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/dashboard',
  component: DashboardPage,
});

const loginRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/login',
  component: LoginPage,
});

const productsRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/products',
  component: () => <PlaceholderPage title="Products" />,
});

const ordersRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/orders',
  component: () => <PlaceholderPage title="Orders" />,
});

const licensesRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/licenses',
  component: () => <PlaceholderPage title="Licenses" />,
});

const usersRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/users',
  validateSearch: usersSearchSchema,
  component: UsersPage,
});

const clientsRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/clients',
  validateSearch: clientsSearchSchema,
  component: ClientsPage,
});

const newClientRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/clients/new',
  component: () => <ClientFormPage mode="create" />,
});

const clientDetailsRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/clients/$clientId',
  component: ClientDetailsPage,
});

const editClientRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/clients/$clientId/edit',
  component: () => <ClientFormPage mode="edit" />,
});

const newUserRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/users/new',
  component: () => <UserFormPage mode="create" />,
});

const userDetailsRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/users/$userId',
  component: UserDetailsPage,
});

const editUserRoute = createRoute({
  getParentRoute: () => authenticatedRoute,
  path: '/users/$userId/edit',
  component: () => <UserFormPage mode="edit" />,
});

const routeTree = rootRoute.addChildren([
  loginRoute,
  authenticatedRoute.addChildren([
    indexRoute,
    dashboardRoute,
    productsRoute,
    ordersRoute,
    licensesRoute,
    usersRoute,
    newUserRoute,
    userDetailsRoute,
    editUserRoute,
    clientsRoute,
    newClientRoute,
    clientDetailsRoute,
    editClientRoute,
  ]),
]);

export const router = createRouter({ routeTree });

declare module '@tanstack/react-router' {
  interface Register {
    router: typeof router;
  }
}

function AuthenticatedLayout() {
  const currentSession = useCurrentSession();

  if (currentSession.isLoading) {
    return (
      <Box sx={{ minHeight: '100vh', display: 'grid', placeItems: 'center' }}>
        <CircularProgress aria-label="Loading session" />
      </Box>
    );
  }

  if (currentSession.isError) {
    if (isUnauthorized(currentSession.error)) {
      return <Navigate to="/login" />;
    }

    return (
      <AppLayout>
        <Alert severity="error">{currentSession.error.message}</Alert>
      </AppLayout>
    );
  }

  if (!currentSession.data) {
    return <Navigate to="/login" />;
  }

  return (
    <AppLayout>
      <Outlet />
    </AppLayout>
  );
}
