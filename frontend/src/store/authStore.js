import { create } from 'zustand';

/**
 * Auth store keeping accessToken strictly in memory (never localStorage or sessionStorage).
 * Session restoration on page reload is handled via HttpOnly refresh token cookie.
 */
export const useAuthStore = create((set, get) => ({
  accessToken: null,
  user: null,
  isAuthenticated: false,
  isInitializing: true,

  setSession: ({ accessToken, user }) =>
    set({
      accessToken: accessToken || null,
      user: user || null,
      isAuthenticated: Boolean(accessToken && user),
      isInitializing: false,
    }),

  setUser: (user) =>
    set((state) => ({
      user,
      isAuthenticated: Boolean(state.accessToken && user),
    })),

  setInitializing: (isInitializing) => set({ isInitializing }),

  clearSession: () =>
    set({
      accessToken: null,
      user: null,
      isAuthenticated: false,
      isInitializing: false,
    }),

  hasRole: (role) => {
    const roles = get().user?.roles || [];
    return roles.includes(role);
  },

  hasAnyRole: (allowedRoles = []) => {
    const roles = get().user?.roles || [];
    return allowedRoles.some((role) => roles.includes(role));
  },
}));
