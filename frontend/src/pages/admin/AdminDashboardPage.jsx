import { Link } from 'react-router-dom';
import { BarChart3, Layers, Stethoscope, UserCheck, Users } from 'lucide-react';
import { useAuthStore } from '../../store/authStore';
import { ROUTES } from '../../constants/routes';
import { StatusBadge } from '../../components/ui/StatusBadge';

const ADMIN_MODULES = [
  { to: ROUTES.ADMIN_USERS, icon: Users, title: 'Quản lý người dùng', desc: 'Cấp tài khoản nhân sự và phân vai RBAC.' },
  { to: ROUTES.ADMIN_DOCTORS, icon: Stethoscope, title: 'Quản lý bác sĩ', desc: 'Hồ sơ bác sĩ, chứng chỉ và chuyên khoa.' },
  { to: ROUTES.ADMIN_PATIENTS, icon: UserCheck, title: 'Quản lý bệnh nhân', desc: 'Danh mục hồ sơ bệnh nhân của phòng khám.' },
  { to: ROUTES.ADMIN_SPECIALTIES, icon: Layers, title: 'Quản lý chuyên khoa', desc: 'Danh sách chuyên khoa và dịch vụ khám.' },
  { to: ROUTES.ADMIN_REPORTS, icon: BarChart3, title: 'Báo cáo & Thống kê', desc: 'Báo cáo hoạt động dựa trên dữ liệu thực.' },
];

export function AdminDashboardPage() {
  const user = useAuthStore((state) => state.user);

  return (
    <div className="space-y-6">
      <div className="rounded-2xl border border-slate-200 bg-white p-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h1 className="text-2xl font-bold text-ink">
              Quản trị hệ thống – {user?.fullName || 'Quản trị viên'}
            </h1>
            <p className="mt-1 text-sm text-slate-600">
              Email quản trị: <span className="font-medium text-ink">{user?.email}</span>
            </p>
          </div>
          <StatusBadge label="Cổng Quản trị – Base Project" variant="info" />
        </div>
        <p className="mt-4 rounded-xl bg-slate-50 p-3.5 text-xs text-slate-600">
          Giai đoạn Base Project chỉ hoàn thiện xác thực, phân quyền và cấu trúc nền tảng. Các phân
          hệ quản trị nghiệp vụ dưới đây đang được phát triển.
        </p>
      </div>

      <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        {ADMIN_MODULES.map((mod) => {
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
              <p className="mt-1.5 text-sm text-slate-600">{mod.desc}</p>
            </Link>
          );
        })}
      </div>
    </div>
  );
}
