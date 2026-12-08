import { Link } from 'react-router-dom';
import { CalendarCheck, Clock, Stethoscope } from 'lucide-react';
import { useAuthStore } from '../../store/authStore';
import { ROUTES } from '../../constants/routes';
import { StatusBadge } from '../../components/ui/StatusBadge';

export function DoctorDashboardPage() {
  const user = useAuthStore((state) => state.user);

  return (
    <div className="space-y-6">
      <div className="rounded-2xl border border-slate-200 bg-white p-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="text-2xl font-bold text-ink">
              Bảng điều khiển Bác sĩ – {user?.fullName || 'Bác sĩ'}
            </h1>
            <p className="mt-1 text-sm text-slate-600">
              Email công vụ: <span className="font-medium text-ink">{user?.email}</span>
            </p>
          </div>
          <StatusBadge label="Cổng Bác sĩ – Base Project" variant="info" />
        </div>
        <p className="mt-4 rounded-xl bg-slate-50 p-3.5 text-xs text-slate-600">
          Chức năng quản lý lịch làm việc, danh sách bệnh nhân khám và hồ sơ bệnh án đang được phát
          triển theo lộ trình giai đoạn tiếp theo.
        </p>
      </div>

      <div className="grid gap-5 md:grid-cols-2">
        <Link
          to={ROUTES.DOCTOR_APPOINTMENTS}
          className="group rounded-2xl border border-slate-200 bg-white p-6 transition-colors hover:border-primary"
        >
          <div className="flex items-center justify-between">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-primary-50 text-primary">
              <CalendarCheck className="h-5 w-5" aria-hidden="true" />
            </div>
            <StatusBadge label="Đang phát triển" variant="neutral" />
          </div>
          <h2 className="mt-4 text-base font-semibold text-ink group-hover:text-primary">
            Danh sách lịch khám
          </h2>
          <p className="mt-1.5 text-sm text-slate-600">
            Tiếp nhận bệnh nhân, xem tóm tắt triệu chứng tham khảo và cập nhật kết quả thăm khám.
          </p>
        </Link>

        <Link
          to={ROUTES.DOCTOR_SCHEDULE}
          className="group rounded-2xl border border-slate-200 bg-white p-6 transition-colors hover:border-primary"
        >
          <div className="flex items-center justify-between">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-secondary-50 text-secondary">
              <Clock className="h-5 w-5" aria-hidden="true" />
            </div>
            <StatusBadge label="Đang phát triển" variant="neutral" />
          </div>
          <h2 className="mt-4 text-base font-semibold text-ink group-hover:text-primary">
            Lịch làm việc bác sĩ
          </h2>
          <p className="mt-1.5 text-sm text-slate-600">
            Thiết lập khung giờ khám theo múi giờ Asia/Ho_Chi_Minh và quản lý lịch nghỉ.
          </p>
        </Link>
      </div>

      <div className="flex items-center gap-3 rounded-xl border border-slate-200 bg-white p-4 text-sm text-slate-600">
        <Stethoscope className="h-5 w-5 text-secondary" aria-hidden="true" />
        <span>
          Bác sĩ luôn là người đưa ra chẩn đoán chính thức và quyết định đơn thuốc cuối cùng.
        </span>
      </div>
    </div>
  );
}
