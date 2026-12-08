import { describe, it, expect, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { ProtectedRoute } from './ProtectedRoute';
import { RoleBasedRoute } from './RoleBasedRoute';
import { useAuthStore } from '../../store/authStore';
import { ROLES } from '../../constants/roles';

describe('ProtectedRoute & RoleBasedRoute', () => {
  beforeEach(() => {
    useAuthStore.getState().clearSession();
  });

  it('redirects unauthenticated users from ProtectedRoute to /login', () => {
    render(
      <MemoryRouter initialEntries={['/patient/dashboard']}>
        <Routes>
          <Route path="/login" element={<div>Login Page</div>} />
          <Route element={<ProtectedRoute />}>
            <Route path="/patient/dashboard" element={<div>Protected Patient Area</div>} />
          </Route>
        </Routes>
      </MemoryRouter>
    );

    expect(screen.getByText('Login Page')).toBeInTheDocument();
  });

  it('allows authenticated user through ProtectedRoute', () => {
    useAuthStore.getState().setSession({
      accessToken: 'valid-token',
      user: { id: 1, email: 'p@clinic.vn', roles: [ROLES.PATIENT] },
    });

    render(
      <MemoryRouter initialEntries={['/patient/dashboard']}>
        <Routes>
          <Route element={<ProtectedRoute />}>
            <Route path="/patient/dashboard" element={<div>Protected Patient Area</div>} />
          </Route>
        </Routes>
      </MemoryRouter>
    );

    expect(screen.getByText('Protected Patient Area')).toBeInTheDocument();
  });

  it('redirects user with insufficient role from RoleBasedRoute to /403', () => {
    useAuthStore.getState().setSession({
      accessToken: 'valid-token',
      user: { id: 1, email: 'p@clinic.vn', roles: [ROLES.PATIENT] },
    });

    render(
      <MemoryRouter initialEntries={['/admin/dashboard']}>
        <Routes>
          <Route path="/403" element={<div>403 Forbidden View</div>} />
          <Route element={<RoleBasedRoute allowedRoles={[ROLES.ADMIN]} />}>
            <Route path="/admin/dashboard" element={<div>Admin Dashboard</div>} />
          </Route>
        </Routes>
      </MemoryRouter>
    );

    expect(screen.getByText('403 Forbidden View')).toBeInTheDocument();
  });

  it('allows user with matching role through RoleBasedRoute', () => {
    useAuthStore.getState().setSession({
      accessToken: 'admin-token',
      user: { id: 2, email: 'admin@clinic.vn', roles: [ROLES.ADMIN] },
    });

    render(
      <MemoryRouter initialEntries={['/admin/dashboard']}>
        <Routes>
          <Route element={<RoleBasedRoute allowedRoles={[ROLES.ADMIN]} />}>
            <Route path="/admin/dashboard" element={<div>Admin Dashboard</div>} />
          </Route>
        </Routes>
      </MemoryRouter>
    );

    expect(screen.getByText('Admin Dashboard')).toBeInTheDocument();
  });
});
