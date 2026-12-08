import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import {
  BarChart3,
  LayoutDashboard,
  Stethoscope,
  UserCheck,
  Users,
  Layers,
} from 'lucide-react';
import { Header } from '../components/layout/Header';
import { Sidebar } from '../components/layout/Sidebar';
import { ROUTES } from '../constants/routes';

const ADMIN_NAV_ITEMS = [
  { to: ROUTES.ADMIN_DASHBOARD, label: 'Tổng quan quản trị', icon: LayoutDashboard },
  { to: ROUTES.ADMIN_USERS, label: 'Quản lý người dùng', icon: Users },
  { to: ROUTES.ADMIN_DOCTORS, label: 'Quản lý bác sĩ', icon: Stethoscope },
  { to: ROUTES.ADMIN_PATIENTS, label: 'Quản lý bệnh nhân', icon: UserCheck },
  { to: ROUTES.ADMIN_SPECIALTIES, label: 'Chuyên khoa', icon: Layers },
  { to: ROUTES.ADMIN_REPORTS, label: 'Báo cáo & Thống kê', icon: BarChart3 },
];

export function AdminLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="flex min-h-screen flex-col bg-surface">
      <Header isDashboard onToggleSidebar={() => setSidebarOpen(true)} />
      <div className="flex flex-1">
        <Sidebar
          title="Quản trị hệ thống"
          items={ADMIN_NAV_ITEMS}
          isOpen={sidebarOpen}
          onClose={() => setSidebarOpen(false)}
        />
        <main className="flex-1 p-4 sm:p-6 lg:p-8">
          <div className="mx-auto max-w-6xl">
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}
