import { Link } from 'react-router-dom';
import { ShieldOff, ArrowLeft } from 'lucide-react';
import { ROUTES } from '../../constants/routes';
import { Button } from '../../components/ui/Button';

export function ForbiddenPage() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-surface px-4">
      <div className="max-w-md rounded-2xl border border-slate-200 bg-white p-8 text-center shadow-sm">
        <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-full bg-red-50 text-danger">
          <ShieldOff className="h-7 w-7" aria-hidden="true" />
        </div>
        <p className="text-sm font-semibold text-danger">403 Forbidden</p>
        <h1 className="mt-1 text-2xl font-bold text-ink">Không có quyền truy cập</h1>
        <p className="mt-2 text-sm text-slate-600">
          Tài khoản hiện tại không có vai trò phù hợp để truy cập trang này.
        </p>
        <div className="mt-6 flex justify-center gap-3">
          <Link to={ROUTES.HOME}>
            <Button variant="primary">
              <ArrowLeft className="h-4 w-4" aria-hidden="true" />
              Về trang chủ
            </Button>
          </Link>
        </div>
      </div>
    </div>
  );
}
