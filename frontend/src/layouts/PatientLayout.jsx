import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import { Calendar, FileText, LayoutDashboard, Bot } from 'lucide-react';
import { Header } from '../components/layout/Header';
import { Sidebar } from '../components/layout/Sidebar';
import { ROUTES } from '../constants/routes';

const PATIENT_NAV_ITEMS = [
  { to: ROUTES.PATIENT_DASHBOARD, label: 'Tổng quan', icon: LayoutDashboard },
  { to: ROUTES.PATIENT_APPOINTMENTS, label: 'Lịch khám của tôi', icon: Calendar },
  { to: ROUTES.PATIENT_MEDICAL_RECORDS, label: 'Hồ sơ bệnh án', icon: FileText },
  { to: ROUTES.PATIENT_AI_ASSISTANT, label: 'Trợ lý AI triệu chứng', icon: Bot },
];

export function PatientLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="flex min-h-screen flex-col bg-surface">
      <Header isDashboard onToggleSidebar={() => setSidebarOpen(true)} />
      <div className="flex flex-1">
        <Sidebar
          title="Cổng Bệnh nhân"
          items={PATIENT_NAV_ITEMS}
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
