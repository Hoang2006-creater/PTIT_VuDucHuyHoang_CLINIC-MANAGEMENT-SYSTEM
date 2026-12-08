import { Link } from 'react-router-dom';
import { ClipboardList } from 'lucide-react';
import { useAuthStore } from '../../store/authStore';
import { ROUTES } from '../../constants/routes';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function ReceptionistDashboardPage() {
  const user = useAuthStore((state) => state.user);

  return (
    <div className="space-y-6">
      <div className="rounded-2xl border border-slate-200 bg-white p-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="text-2xl font-bold text-ink">
              Bảng điều khiển Lễ tân – {user?.fullName || 'Lễ tân'}
            </h1>
            <p className="mt-1 text-sm text-slate-600">
              Email: <span className="font-medium text-ink">{user?.email}</span>
            </p>
          </div>
          <StatusBadge label="Cổng Lễ tân – Base Project" variant="info" />
        </div>
        <p className="mt-4 rounded-xl bg-slate-50 p-3.5 text-xs text-slate-600">
          Các chức năng tiếp nhận bệnh nhân tại quầy, xác nhận lịch khám và lập hóa đơn thanh toán
          đang được phát triển ở giai đoạn tiếp theo.
        </p>
      </div>

      <Link
        to={ROUTES.RECEPTIONIST_APPOINTMENTS}
        className="group block rounded-2xl border border-slate-200 bg-white p-6 transition-colors hover:border-primary"
      >
        <div className="flex items-center justify-between">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-primary-50 text-primary">
            <ClipboardList className="h-5 w-5" aria-hidden="true" />
          </div>
          <StatusBadge label="Đang phát triển" variant="neutral" />
        </div>
        <h2 className="mt-4 text-base font-semibold text-ink group-hover:text-primary">
          Quản lý lịch hẹn phòng khám
        </h2>
        <p className="mt-1.5 text-sm text-slate-600">
          Xác nhận check-in, điều phối lịch hẹn và hỗ trợ đặt lịch trực tiếp cho bệnh nhân.
        </p>
      </Link>
    </div>
  );
}
