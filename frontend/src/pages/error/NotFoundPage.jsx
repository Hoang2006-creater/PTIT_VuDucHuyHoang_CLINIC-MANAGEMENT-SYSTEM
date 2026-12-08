import { Link } from 'react-router-dom';
import { FileQuestion, ArrowLeft } from 'lucide-react';
import { ROUTES } from '../../constants/routes';
import { Button } from '../../components/ui/Button';

export function NotFoundPage() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-surface px-4">
      <div className="max-w-md rounded-2xl border border-slate-200 bg-white p-8 text-center shadow-sm">
        <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-full bg-primary-50 text-primary">
          <FileQuestion className="h-7 w-7" aria-hidden="true" />
        </div>
        <p className="text-sm font-semibold text-primary">404 Not Found</p>
        <h1 className="mt-1 text-2xl font-bold text-ink">Không tìm thấy trang</h1>
        <p className="mt-2 text-sm text-slate-600">
          Đường dẫn bạn truy cập không tồn tại hoặc đã được thay đổi.
        </p>
        <div className="mt-6 flex justify-center">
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
