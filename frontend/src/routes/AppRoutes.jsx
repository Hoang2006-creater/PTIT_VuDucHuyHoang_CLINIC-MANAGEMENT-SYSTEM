import { Navigate, Route, Routes } from 'react-router-dom';
import { ROUTES } from '../constants/routes';
import { ROLES } from '../constants/roles';
import { PublicLayout } from '../layouts/PublicLayout';
import { PatientLayout } from '../layouts/PatientLayout';
import { DoctorLayout } from '../layouts/DoctorLayout';
import { ReceptionistLayout } from '../layouts/ReceptionistLayout';
import { AdminLayout } from '../layouts/AdminLayout';
import { ProtectedRoute } from '../components/common/ProtectedRoute';
import { RoleBasedRoute } from '../components/common/RoleBasedRoute';
import { PlaceholderPage } from '../components/common/PlaceholderPage';
import { HomePage } from '../pages/public/HomePage';
import { AboutPage } from '../pages/public/AboutPage';
import { LoginPage } from '../pages/auth/LoginPage';
import { RegisterPage } from '../pages/auth/RegisterPage';
import { PatientDashboardPage } from '../pages/patient/PatientDashboardPage';
import { DoctorDashboardPage } from '../pages/doctor/DoctorDashboardPage';
import { ReceptionistDashboardPage } from '../pages/receptionist/ReceptionistDashboardPage';
import { AdminDashboardPage } from '../pages/admin/AdminDashboardPage';
import { ForbiddenPage } from '../pages/error/ForbiddenPage';
import { NotFoundPage } from '../pages/error/NotFoundPage';

export function AppRoutes() {
  return (
    <Routes>
      {/* Public & Authentication Routes */}
      <Route element={<PublicLayout />}>
        <Route path={ROUTES.HOME} element={<HomePage />} />
        <Route path={ROUTES.ABOUT} element={<AboutPage />} />
        <Route path={ROUTES.LOGIN} element={<LoginPage />} />
        <Route path={ROUTES.REGISTER} element={<RegisterPage />} />
      </Route>

      {/* Patient Routes */}
      <Route element={<ProtectedRoute />}>
        <Route element={<RoleBasedRoute allowedRoles={[ROLES.PATIENT]} />}>
          <Route element={<PatientLayout />}>
            <Route path={ROUTES.PATIENT_DASHBOARD} element={<PatientDashboardPage />} />
            <Route
              path={ROUTES.PATIENT_APPOINTMENTS}
              element={
                <PlaceholderPage
                  title="Lịch khám của tôi"
                  description="Đặt lịch khám trực tuyến và theo dõi trạng thái lịch hẹn."
                  phase="Phase 2 – Appointment Booking"
                />
              }
            />
            <Route
              path={ROUTES.PATIENT_MEDICAL_RECORDS}
              element={
                <PlaceholderPage
                  title="Hồ sơ bệnh án"
                  description="Xem lịch sử khám bệnh và đơn thuốc đã được bác sĩ xác nhận."
                  phase="Phase 3 – Medical Record & Prescription"
                />
              }
            />
            <Route
              path={ROUTES.PATIENT_AI_ASSISTANT}
              element={
                <PlaceholderPage
                  title="Trợ lý AI triệu chứng"
                  description="Hỗ trợ sàng lọc triệu chứng tham khảo và gợi ý chuyên khoa phù hợp."
                  phase="Phase 4 – AI Diagnosis Assistant"
                />
              }
            />
          </Route>
        </Route>

        {/* Doctor Routes */}
        <Route element={<RoleBasedRoute allowedRoles={[ROLES.DOCTOR]} />}>
          <Route element={<DoctorLayout />}>
            <Route path={ROUTES.DOCTOR_DASHBOARD} element={<DoctorDashboardPage />} />
            <Route
              path={ROUTES.DOCTOR_APPOINTMENTS}
              element={
                <PlaceholderPage
                  title="Danh sách lịch khám bác sĩ"
                  description="Theo dõi bệnh nhân theo khung giờ và ghi nhận hồ sơ khám."
                  phase="Phase 2 – Appointment & Clinical Workflow"
                />
              }
            />
            <Route
              path={ROUTES.DOCTOR_SCHEDULE}
              element={
                <PlaceholderPage
                  title="Lịch làm việc bác sĩ"
                  description="Cấu hình khung giờ khám theo múi giờ Asia/Ho_Chi_Minh."
                  phase="Phase 2 – Doctor Schedule Management"
                />
              }
            />
          </Route>
        </Route>

        {/* Receptionist Routes */}
        <Route element={<RoleBasedRoute allowedRoles={[ROLES.RECEPTIONIST]} />}>
          <Route element={<ReceptionistLayout />}>
            <Route path={ROUTES.RECEPTIONIST_DASHBOARD} element={<ReceptionistDashboardPage />} />
            <Route
              path={ROUTES.RECEPTIONIST_APPOINTMENTS}
              element={
                <PlaceholderPage
                  title="Quản lý lịch hẹn phòng khám"
                  description="Tiếp nhận bệnh nhân, check-in và hỗ trợ đặt lịch tại quầy."
                  phase="Phase 2 – Reception & Appointment Operations"
                />
              }
            />
          </Route>
        </Route>

        {/* Admin Routes */}
        <Route element={<RoleBasedRoute allowedRoles={[ROLES.ADMIN]} />}>
          <Route element={<AdminLayout />}>
            <Route path={ROUTES.ADMIN_DASHBOARD} element={<AdminDashboardPage />} />
            <Route
              path={ROUTES.ADMIN_USERS}
              element={
                <PlaceholderPage
                  title="Quản lý người dùng"
                  description="Quản lý tài khoản nhân sự và phân quyền hệ thống."
                  phase="Phase 2 – User Management"
                />
              }
            />
            <Route
              path={ROUTES.ADMIN_DOCTORS}
              element={
                <PlaceholderPage
                  title="Quản lý bác sĩ"
                  description="Quản lý hồ sơ bác sĩ và chuyên khoa phụ trách."
                  phase="Phase 2 – Doctor Management"
                />
              }
            />
            <Route
              path={ROUTES.ADMIN_PATIENTS}
              element={
                <PlaceholderPage
                  title="Quản lý bệnh nhân"
                  description="Tra cứu và quản lý thông tin hành chính bệnh nhân."
                  phase="Phase 2 – Patient Management"
                />
              }
            />
            <Route
              path={ROUTES.ADMIN_SPECIALTIES}
              element={
                <PlaceholderPage
                  title="Quản lý chuyên khoa"
                  description="Thiết lập danh mục chuyên khoa và dịch vụ khám."
                  phase="Phase 2 – Specialty Management"
                />
              }
            />
            <Route
              path={ROUTES.ADMIN_REPORTS}
              element={
                <PlaceholderPage
                  title="Báo cáo & Thống kê"
                  description="Báo cáo vận hành và doanh thu từ dữ liệu thực của phòng khám."
                  phase="Phase 5 – Dashboard & Reporting"
                />
              }
            />
          </Route>
        </Route>
      </Route>

      {/* Error Routes */}
      <Route path={ROUTES.FORBIDDEN} element={<ForbiddenPage />} />
      <Route path={ROUTES.NOT_FOUND} element={<NotFoundPage />} />
      <Route path="*" element={<Navigate to={ROUTES.NOT_FOUND} replace />} />
    </Routes>
  );
}
