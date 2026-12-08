import { Link } from 'react-router-dom';
import { Bot, Calendar, FileText, ShieldCheck } from 'lucide-react';
import { useAuthStore } from '../../store/authStore';
import { ROUTES } from '../../constants/routes';
import { StatusBadge } from '../../components/ui/StatusBadge';

const PATIENT_MODULES = [
  {
    to: ROUTES.PATIENT_APPOINTMENTS,
    icon: Calendar,
    title: 'Lịch khám của tôi',
    description: 'Đặt lịch mới, xem trạng thái và quản lý lịch hẹn phòng khám.',
  },
  {
    to: ROUTES.PATIENT_MEDICAL_RECORDS,
    icon: FileText,
    title: 'Hồ sơ bệnh án',
    description: 'Tra cứu kết quả thăm khám và đơn thuốc đã được bác sĩ xác nhận.',
  },
  {
    to: ROUTES.PATIENT_AI_ASSISTANT,
    icon: Bot,
    title: 'Trợ lý AI triệu chứng',
    description: 'Mô tả triệu chứng để nhận gợi ý chuyên khoa tham khảo trước khi đặt lịch.',
  },
];

export function PatientDashboardPage() {
  const user = useAuthStore((state) => state.user);

  return (
    <div className="space-y-6">
      <div className="rounded-2xl border border-slate-200 bg-white p-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="text-2xl font-bold text-ink">
              Xin chào, {user?.fullName || 'Bệnh nhân'}
            </h1>
            <p className="mt-1 text-sm text-slate-600">
              Email tài khoản: <span className="font-medium text-ink">{user?.email}</span>
            </p>
          </div>
          <StatusBadge label="Cổng Bệnh nhân – Base Project" variant="info" />
        </div>
        <div className="mt-4 flex items-start gap-2.5 rounded-xl bg-secondary-50 p-3.5 text-xs text-slate-700">
          <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-secondary" aria-hidden="true" />
          <span>
            Các chức năng đặt lịch khám, hồ sơ bệnh án và trợ lý AI đang được phát triển ở giai
            đoạn tiếp theo. Không hiển thị số liệu y tế giả lập.
          </span>
        </div>
      </div>

      <div className="grid gap-5 md:grid-cols-3">
        {PATIENT_MODULES.map((mod) => {
          const Icon = mod.icon;
          return (
            <Link
              key={mod.to}
              to={mod.to}
              className="group rounded-2xl border border-slate-200 bg-white p-5 transition-colors hover:border-primary"
            >
              <div className="flex items-center justify-between">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-primary-50 text-primary">
                  <Icon className="h-5 w-5" aria-hidden="true" />
                </div>
                <StatusBadge label="Đang phát triển" variant="neutral" />
              </div>
              <h2 className="mt-4 text-base font-semibold text-ink group-hover:text-primary">
                {mod.title}
              </h2>
              <p className="mt-1.5 text-sm text-slate-600">{mod.description}</p>
            </Link>
          );
        })}
      </div>
    </div>
  );
}
