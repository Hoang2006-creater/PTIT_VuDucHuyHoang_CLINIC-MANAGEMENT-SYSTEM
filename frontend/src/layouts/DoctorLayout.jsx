import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import { CalendarCheck, Clock, LayoutDashboard } from 'lucide-react';
import { Header } from '../components/layout/Header';
import { Sidebar } from '../components/layout/Sidebar';
import { ROUTES } from '../constants/routes';

const DOCTOR_NAV_ITEMS = [
  { to: ROUTES.DOCTOR_DASHBOARD, label: 'Tổng quan bác sĩ', icon: LayoutDashboard },
  { to: ROUTES.DOCTOR_APPOINTMENTS, label: 'Danh sách lịch khám', icon: CalendarCheck },
  { to: ROUTES.DOCTOR_SCHEDULE, label: 'Lịch làm việc', icon: Clock },
];

export function DoctorLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="flex min-h-screen flex-col bg-surface">
      <Header isDashboard onToggleSidebar={() => setSidebarOpen(true)} />
      <div className="flex flex-1">
        <Sidebar
          title="Cổng Bác sĩ"
          items={DOCTOR_NAV_ITEMS}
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
