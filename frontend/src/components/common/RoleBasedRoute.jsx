import { Navigate, Outlet } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';
import { ROUTES } from '../../constants/routes';
import { LoadingSpinner } from '../ui/LoadingSpinner';

export function RoleBasedRoute({ allowedRoles = [], children }) {
  const { isAuthenticated, isInitializing, hasAnyRole } = useAuthStore();

  if (isInitializing) {
    return <LoadingSpinner fullScreen label="Đang kiểm tra quyền truy cập..." />;
  }

  if (!isAuthenticated) {
    return <Navigate to={ROUTES.LOGIN} replace />;
  }

  if (allowedRoles.length > 0 && !hasAnyRole(allowedRoles)) {
    return <Navigate to={ROUTES.FORBIDDEN} replace />;
  }

  return children || <Outlet />;
}
