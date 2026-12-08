import { Link, useNavigate } from 'react-router-dom';
import { HeartPulse, LogOut, Menu, User as UserIcon } from 'lucide-react';
import { useAuthStore } from '../../store/authStore';
import { useToastStore } from '../../store/toastStore';
import { authService } from '../../services/authService';
import { ROUTES } from '../../constants/routes';
import { getDefaultDashboardPath, ROLE_LABELS } from '../../constants/roles';
import { Button } from '../ui/Button';

export function Header({ onToggleSidebar, isDashboard = false }) {
  const navigate = useNavigate();
  const { user, isAuthenticated, clearSession } = useAuthStore();
  const addToast = useToastStore((state) => state.addToast);

  const handleLogout = async () => {
    try {
      await authService.logout();
    } catch {
      // Clear local session even if server cookie was already absent
    } finally {
      clearSession();
      addToast({ type: 'success', title: 'Đã đăng xuất', message: 'Phiên làm việc đã kết thúc.' });
      navigate(ROUTES.LOGIN);
    }
  };

  const primaryRoleLabel = user?.roles?.[0] ? ROLE_LABELS[user.roles[0]] || user.roles[0] : '';

  return (
    <header className="sticky top-0 z-30 border-b border-slate-200 bg-white/95 backdrop-blur">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
        <div className="flex items-center gap-3">
          {isDashboard && onToggleSidebar && (
            <button
              type="button"
              onClick={onToggleSidebar}
              aria-label="Mở menu điều hướng"
              className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden"
            >
              <Menu className="h-5 w-5" aria-hidden="true" />
            </button>
          )}
          <Link to={ROUTES.HOME} className="flex items-center gap-2.5 text-ink">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-primary text-white">
              <HeartPulse className="h-5 w-5" aria-hidden="true" />
            </div>
            <div className="leading-tight">
              <span className="block text-base font-bold tracking-tight">ClinicCare AI</span>
              <span className="hidden text-xs text-slate-500 sm:block">
                Đặt lịch & Quản lý phòng khám
              </span>
            </div>
          </Link>
        </div>

        {!isDashboard && (
          <nav aria-label="Điều hướng chính" className="hidden items-center gap-6 md:flex">
            <Link to={ROUTES.HOME} className="text-sm font-medium text-slate-600 hover:text-primary">
              Trang chủ
            </Link>
            <Link to={ROUTES.ABOUT} className="text-sm font-medium text-slate-600 hover:text-primary">
              Giới thiệu phòng khám
            </Link>
          </nav>
        )}

        <div className="flex items-center gap-3">
          {isAuthenticated && user ? (
            <>
              {!isDashboard && (
                <Link to={getDefaultDashboardPath(user.roles)}>
                  <Button variant="outline" size="sm">
                    Bảng điều khiển
                  </Button>
                </Link>
              )}
              <div className="hidden items-center gap-2 rounded-lg border border-slate-200 bg-slate-50 px-3 py-1.5 sm:flex">
                <UserIcon className="h-4 w-4 text-primary" aria-hidden="true" />
                <div className="text-left leading-tight">
                  <p className="text-xs font-semibold text-ink">{user.fullName}</p>
                  <p className="text-[11px] text-slate-500">{primaryRoleLabel}</p>
                </div>
              </div>
              <Button variant="ghost" size="sm" onClick={handleLogout} aria-label="Đăng xuất">
                <LogOut className="h-4 w-4" aria-hidden="true" />
                <span className="hidden sm:inline">Đăng xuất</span>
              </Button>
            </>
          ) : (
            <>
              <Link to={ROUTES.LOGIN}>
                <Button variant="ghost" size="sm">
                  Đăng nhập
                </Button>
              </Link>
              <Link to={ROUTES.REGISTER}>
                <Button variant="primary" size="sm">
                  Đăng ký khám
                </Button>
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
