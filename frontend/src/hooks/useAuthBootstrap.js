import { useEffect, useRef } from 'react';
import { authService } from '../services/authService';
import { useAuthStore } from '../store/authStore';

/**
 * Restores authenticated session on initial app load via HttpOnly refresh cookie.
 * Uses a ref guard to avoid duplicate calls under React StrictMode.
 */
export function useAuthBootstrap() {
  const initializedRef = useRef(false);
  const { setSession, clearSession, setInitializing } = useAuthStore();

  useEffect(() => {
    if (initializedRef.current) return;
    initializedRef.current = true;

    let isMounted = true;

    async function restoreSession() {
      setInitializing(true);
      try {
        const res = await authService.refresh();
        const data = res?.data;
        if (isMounted && data?.accessToken && data?.user) {
          setSession({ accessToken: data.accessToken, user: data.user });
        } else if (isMounted) {
          clearSession();
        }
      } catch {
        if (isMounted) {
          clearSession();
        }
      }
    }

    restoreSession();

    return () => {
      isMounted = false;
    };
  }, [setSession, clearSession, setInitializing]);
}
