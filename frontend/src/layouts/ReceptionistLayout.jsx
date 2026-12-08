import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import { ClipboardList, LayoutDashboard } from 'lucide-react';
import { Header } from '../components/layout/Header';
import { Sidebar } from '../components/layout/Sidebar';
import { ROUTES } from '../constants/routes';

const RECEPTIONIST_NAV_ITEMS = [
  { to: ROUTES.RECEPTIONIST_DASHBOARD, label: 'Tổng quan lễ tân', icon: LayoutDashboard },
  { to: ROUTES.RECEPTIONIST_APPOINTMENTS, label: 'Quản lý lịch hẹn', icon: ClipboardList },
];

export function ReceptionistLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="flex min-h-screen flex-col bg-surface">
      <Header isDashboard onToggleSidebar={() => setSidebarOpen(true)} />
      <div className="flex flex-1">
        <Sidebar
          title="Cổng Lễ tân"
          items={RECEPTIONIST_NAV_ITEMS}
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
