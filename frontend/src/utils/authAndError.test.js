import { describe, it, expect, beforeEach } from 'vitest';
import { useAuthStore } from '../store/authStore';
import { extractApiError } from '../utils/errorUtils';
import { ROLES } from '../constants/roles';

describe('authStore & errorUtils', () => {
  beforeEach(() => {
    useAuthStore.getState().clearSession();
    window.localStorage.clear();
  });

  it('manages authentication state in memory without persisting tokens to localStorage', () => {
    const store = useAuthStore.getState();
    expect(store.isAuthenticated).toBe(false);

    store.setSession({
      accessToken: 'in-memory-jwt',
      user: { id: 7, email: 'doc@clinic.vn', roles: [ROLES.DOCTOR] },
    });

    const updated = useAuthStore.getState();
    expect(updated.isAuthenticated).toBe(true);
    expect(updated.accessToken).toBe('in-memory-jwt');
    expect(updated.hasRole(ROLES.DOCTOR)).toBe(true);
    expect(updated.hasRole(ROLES.ADMIN)).toBe(false);
    expect(updated.hasAnyRole([ROLES.ADMIN, ROLES.DOCTOR])).toBe(true);
    expect(window.localStorage.length).toBe(0);

    updated.clearSession();
    expect(useAuthStore.getState().isAuthenticated).toBe(false);
    expect(useAuthStore.getState().accessToken).toBeNull();
  });

  it('extracts structured backend API errors and network errors cleanly', () => {
    const backendError = extractApiError({
      response: {
        status: 403,
        data: {
          success: false,
          code: 'FORBIDDEN',
          message: 'Access denied',
          errors: {},
        },
      },
    });
    expect(backendError.status).toBe(403);
    expect(backendError.code).toBe('FORBIDDEN');
    expect(backendError.message).toBe('Access denied');

    const networkError = extractApiError({ code: 'ERR_NETWORK' });
    expect(networkError.code).toBe('NETWORK_ERROR');
    expect(networkError.status).toBe(0);
  });
});
