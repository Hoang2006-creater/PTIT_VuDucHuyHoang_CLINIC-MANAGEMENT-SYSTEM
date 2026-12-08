import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { RegisterPage } from './RegisterPage';
import { authService } from '../../services/authService';

vi.mock('../../services/authService', () => ({
  authService: {
    register: vi.fn(),
  },
}));

describe('RegisterPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('validates required fields and password confirmation mismatch', async () => {
    const user = userEvent.setup();
    render(
      <MemoryRouter initialEntries={['/register']}>
        <RegisterPage />
      </MemoryRouter>
    );

    await user.type(screen.getByLabelText(/họ và tên/i), 'Nguyen Van An');
    await user.type(screen.getByLabelText(/email/i), 'an@example.com');
    await user.type(screen.getByLabelText(/^mật khẩu/i), 'StrongPass123');
    await user.type(screen.getByLabelText(/xác nhận mật khẩu/i), 'DifferentPass123');
    await user.click(screen.getByRole('button', { name: /tạo tài khoản/i }));

    expect(await screen.findByText('Mật khẩu xác nhận không khớp')).toBeInTheDocument();
    expect(authService.register).not.toHaveBeenCalled();
  });

  it('submits valid patient registration and navigates to login', async () => {
    const user = userEvent.setup();
    authService.register.mockResolvedValueOnce({
      success: true,
      data: { id: 10, email: 'an@example.com', roles: ['ROLE_PATIENT'] },
    });

    render(
      <MemoryRouter initialEntries={['/register']}>
        <Routes>
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/login" element={<div>Login Destination</div>} />
        </Routes>
      </MemoryRouter>
    );

    await user.type(screen.getByLabelText(/họ và tên/i), 'Nguyen Van An');
    await user.type(screen.getByLabelText(/email/i), 'an@example.com');
    await user.type(screen.getByLabelText(/số điện thoại/i), '0901234567');
    await user.type(screen.getByLabelText(/^mật khẩu/i), 'StrongPass123');
    await user.type(screen.getByLabelText(/xác nhận mật khẩu/i), 'StrongPass123');
    await user.click(screen.getByRole('button', { name: /tạo tài khoản/i }));

    await waitFor(() => {
      expect(screen.getByText('Login Destination')).toBeInTheDocument();
    });
    expect(authService.register).toHaveBeenCalledWith({
      fullName: 'Nguyen Van An',
      email: 'an@example.com',
      phoneNumber: '0901234567',
      password: 'StrongPass123',
    });
  });

  it('shows backend conflict error when email already exists', async () => {
    const user = userEvent.setup();
    authService.register.mockRejectedValueOnce({
      response: {
        status: 409,
        data: {
          success: false,
          code: 'EMAIL_ALREADY_EXISTS',
          message: 'Email is already registered',
        },
      },
    });

    render(
      <MemoryRouter initialEntries={['/register']}>
        <RegisterPage />
      </MemoryRouter>
    );

    await user.type(screen.getByLabelText(/họ và tên/i), 'Nguyen Van An');
    await user.type(screen.getByLabelText(/email/i), 'existing@example.com');
    await user.type(screen.getByLabelText(/^mật khẩu/i), 'StrongPass123');
    await user.type(screen.getByLabelText(/xác nhận mật khẩu/i), 'StrongPass123');
    await user.click(screen.getByRole('button', { name: /tạo tài khoản/i }));

    expect(await screen.findByText('Email is already registered')).toBeInTheDocument();
  });
});
