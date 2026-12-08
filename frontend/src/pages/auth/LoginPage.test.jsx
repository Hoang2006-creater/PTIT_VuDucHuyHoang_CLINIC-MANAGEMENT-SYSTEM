import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { LoginPage } from './LoginPage';
import { authService } from '../../services/authService';
import { useAuthStore } from '../../store/authStore';

vi.mock('../../services/authService', () => ({
  authService: {
    login: vi.fn(),
  },
}));

describe('LoginPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    useAuthStore.getState().clearSession();
  });

  it('shows validation errors when submitting empty form', async () => {
    const user = userEvent.setup();
    render(
      <MemoryRouter initialEntries={['/login']}>
        <LoginPage />
      </MemoryRouter>
    );

    await user.click(screen.getByRole('button', { name: /đăng nhập/i }));

    expect(await screen.findByText('Vui lòng nhập email')).toBeInTheDocument();
    expect(screen.getByText('Vui lòng nhập mật khẩu')).toBeInTheDocument();
    expect(authService.login).not.toHaveBeenCalled();
  });

  it('logs in successfully, stores access token in memory, and redirects to dashboard', async () => {
    const user = userEvent.setup();
    authService.login.mockResolvedValueOnce({
      success: true,
      data: {
        accessToken: 'jwt-memory-token',
        user: {
          id: 1,
          email: 'patient@cliniccare.vn',
          fullName: 'Nguyen Van An',
          roles: ['ROLE_PATIENT'],
        },
      },
    });

    render(
      <MemoryRouter initialEntries={['/login']}>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/patient/dashboard" element={<div>Patient Dashboard Page</div>} />
        </Routes>
      </MemoryRouter>
    );

    await user.type(screen.getByLabelText(/email/i), 'patient@cliniccare.vn');
    await user.type(screen.getByLabelText(/mật khẩu/i), 'StrongPass123');
    await user.click(screen.getByRole('button', { name: /đăng nhập/i }));

    await waitFor(() => {
      expect(screen.getByText('Patient Dashboard Page')).toBeInTheDocument();
    });

    const state = useAuthStore.getState();
    expect(state.isAuthenticated).toBe(true);
    expect(state.accessToken).toBe('jwt-memory-token');
    expect(window.localStorage.getItem('refreshToken')).toBeNull();
  });

  it('displays backend error message when credentials are invalid', async () => {
    const user = userEvent.setup();
    authService.login.mockRejectedValueOnce({
      response: {
        status: 401,
        data: {
          success: false,
          code: 'INVALID_CREDENTIALS',
          message: 'Invalid email or password',
        },
      },
    });

    render(
      <MemoryRouter initialEntries={['/login']}>
        <LoginPage />
      </MemoryRouter>
    );

    await user.type(screen.getByLabelText(/email/i), 'wrong@cliniccare.vn');
    await user.type(screen.getByLabelText(/mật khẩu/i), 'WrongPass123');
    await user.click(screen.getByRole('button', { name: /đăng nhập/i }));

    expect(await screen.findByText('Invalid email or password')).toBeInTheDocument();
  });
});
