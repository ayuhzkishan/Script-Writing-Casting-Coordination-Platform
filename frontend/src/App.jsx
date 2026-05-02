import React, { useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Provider } from 'react-redux';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { store } from './store';
import { ProtectedRoute } from './components/ProtectedRoute';
import { useWebSocket } from './hooks/useWebSocket';
import NotificationToast from './components/NotificationToast';
import { useDispatch } from 'react-redux';
import { useAuth } from './hooks/useAuth';

// Pages
import LoginPage from './features/auth/pages/LoginPage';
import RegisterPage from './features/auth/pages/RegisterPage';
import PasswordResetPage from './features/auth/pages/PasswordResetPage';
import DashboardPage from './features/dashboard/pages/DashboardPage';
import ScriptsPage from './features/scripts/pages/ScriptsPage';
import ScriptDetailPage from './features/scripts/pages/ScriptDetailPage';
import ScriptEditorPage from './features/scripts/pages/ScriptEditorPage';
import RolesPage from './features/roles/pages/RolesPage';
import RoleDetailPage from './features/roles/pages/RoleDetailPage';
import RoleManagementPage from './features/roles/pages/RoleManagementPage';
import ApplicationsPage from './features/applications/pages/ApplicationsPage';
import ActorProfilePage from './features/actor/pages/ActorProfilePage';
import NotificationsPage from './features/notifications/pages/NotificationsPage';
import AdminPage from './features/admin/pages/AdminPage';
import UnauthorizedPage from './components/UnauthorizedPage';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: { staleTime: 30000, retry: 1 },
  },
});

function AppContent() {
  const { isAuthenticated } = useAuth();
  useWebSocket();

  return (
    <BrowserRouter>
      <NotificationToast />

      <Routes>
        {/* Public routes */}
        <Route path="/login" element={!isAuthenticated ? <LoginPage /> : <Navigate to="/dashboard" />} />
        <Route path="/register" element={!isAuthenticated ? <RegisterPage /> : <Navigate to="/dashboard" />} />
        <Route path="/auth/reset-password" element={<PasswordResetPage />} />
        <Route path="/unauthorized" element={<UnauthorizedPage />} />
        <Route path="/roles" element={<RolesPage />} />
        <Route path="/roles/:roleId" element={<RoleDetailPage />} />

        {/* Authenticated routes */}
        <Route path="/dashboard" element={
          <ProtectedRoute><DashboardPage /></ProtectedRoute>
        } />
        <Route path="/scripts" element={
          <ProtectedRoute allowedRoles={['WRITER', 'DIRECTOR', 'ADMIN', 'PRODUCER']}>
            <ScriptsPage />
          </ProtectedRoute>
        } />
        <Route path="/scripts/new" element={
          <ProtectedRoute allowedRoles={['WRITER', 'DIRECTOR', 'ADMIN']}>
            <ScriptEditorPage />
          </ProtectedRoute>
        } />
        <Route path="/scripts/:scriptId" element={
          <ProtectedRoute><ScriptDetailPage /></ProtectedRoute>
        } />
        <Route path="/scripts/:scriptId/edit" element={
          <ProtectedRoute allowedRoles={['WRITER', 'DIRECTOR', 'ADMIN']}>
            <ScriptEditorPage />
          </ProtectedRoute>
        } />
        <Route path="/applications" element={
          <ProtectedRoute><ApplicationsPage /></ProtectedRoute>
        } />
        <Route path="/profile" element={
          <ProtectedRoute allowedRoles={['ACTOR']}>
            <ActorProfilePage />
          </ProtectedRoute>
        } />
        <Route path="/notifications" element={
          <ProtectedRoute><NotificationsPage /></ProtectedRoute>
        } />
        <Route path="/roles/manage" element={
          <ProtectedRoute allowedRoles={['DIRECTOR', 'CASTING_COORDINATOR', 'ADMIN']}>
            <RoleManagementPage />
          </ProtectedRoute>
        } />
        <Route path="/admin" element={
          <ProtectedRoute allowedRoles={['ADMIN']}>
            <AdminPage />
          </ProtectedRoute>
        } />

        <Route path="/" element={<Navigate to={isAuthenticated ? '/dashboard' : '/login'} />} />
        <Route path="*" element={<Navigate to="/" />} />
      </Routes>
    </BrowserRouter>
  );
}

export default function App() {
  return (
    <Provider store={store}>
      <QueryClientProvider client={queryClient}>
        <AppContent />
      </QueryClientProvider>
    </Provider>
  );
}
