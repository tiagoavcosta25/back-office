import { createRootRoute, createRoute, createRouter, Navigate, Outlet } from '@tanstack/react-router';
import { AppLayout } from '../components/layout/AppLayout';
import { PlaceholderPage } from '../components/layout/PlaceholderPage';
import { DashboardPage } from '../features/dashboard/DashboardPage';
import { UserDetailsPage } from '../features/users/UserDetailsPage';
import { UserFormPage } from '../features/users/UserFormPage';
import { UsersPage, usersSearchSchema } from '../features/users/UsersPage';

const rootRoute = createRootRoute({
  component: () => (
    <AppLayout>
      <Outlet />
    </AppLayout>
  ),
});

const indexRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/',
  component: () => <Navigate to="/users" />,
});

const dashboardRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/dashboard',
  component: DashboardPage,
});

const loginRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/login',
  component: () => <PlaceholderPage title="Login" />,
});

const productsRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/products',
  component: () => <PlaceholderPage title="Products" />,
});

const ordersRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/orders',
  component: () => <PlaceholderPage title="Orders" />,
});

const licensesRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/licenses',
  component: () => <PlaceholderPage title="Licenses" />,
});

const usersRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/users',
  validateSearch: usersSearchSchema,
  component: UsersPage,
});

const newUserRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/users/new',
  component: () => <UserFormPage mode="create" />,
});

const userDetailsRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/users/$userId',
  component: UserDetailsPage,
});

const editUserRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/users/$userId/edit',
  component: () => <UserFormPage mode="edit" />,
});

const routeTree = rootRoute.addChildren([
  indexRoute,
  loginRoute,
  dashboardRoute,
  productsRoute,
  ordersRoute,
  licensesRoute,
  usersRoute,
  newUserRoute,
  userDetailsRoute,
  editUserRoute,
]);

export const router = createRouter({ routeTree });

declare module '@tanstack/react-router' {
  interface Register {
    router: typeof router;
  }
}
