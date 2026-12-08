import { Building2, ShieldAlert, Users, Workflow } from 'lucide-react';

export function AboutPage() {
  return (
    <div className="mx-auto max-w-5xl px-4 py-14 sm:px-6 lg:px-8">
      <div className="max-w-3xl">
        <span className="text-xs font-semibold uppercase tracking-wider text-secondary">
          Giới thiệu phòng khám
        </span>
        <h1 className="mt-2 text-3xl font-bold text-ink">Về hệ thống ClinicCare AI</h1>
        <p className="mt-4 text-base leading-relaxed text-slate-600">
          ClinicCare AI là nền tảng quản lý phòng khám và đặt lịch khám bệnh trực tuyến tích hợp
          trí tuệ nhân tạo hỗ trợ tiếp nhận triệu chứng. Mục tiêu của hệ thống là nâng cao trải
          nghiệm bệnh nhân, tối ưu hóa quy trình vận hành cho bác sĩ và nhân viên lễ tân.
        </p>
      </div>

      <div className="mt-10 grid gap-6 md:grid-cols-2">
        <div className="rounded-2xl border border-slate-200 bg-white p-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-primary-50 text-primary">
            <Building2 className="h-5 w-5" aria-hidden="true" />
          </div>
          <h2 className="mt-4 text-lg font-semibold text-ink">Quy trình vận hành chuẩn hóa</h2>
          <p className="mt-2 text-sm leading-relaxed text-slate-600">
            Liên kết chặt chẽ từ khâu đăng ký tài khoản, đặt lịch theo chuyên khoa, tiếp nhận tại
            quầy lễ tân, khám lâm sàng, lưu hồ sơ bệnh án đến quản lý thanh toán.
          </p>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-secondary-50 text-secondary">
            <Users className="h-5 w-5" aria-hidden="true" />
          </div>
          <h2 className="mt-4 text-lg font-semibold text-ink">Phân vai minh bạch</h2>
          <p className="mt-2 text-sm leading-relaxed text-slate-600">
            Mỗi nhóm người dùng (Quản trị viên, Bác sĩ, Lễ tân, Bệnh nhân) có không gian làm việc
            riêng và được kiểm tra phân quyền nghiêm ngặt ở cả máy chủ lẫn giao diện.
          </p>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-primary-50 text-primary">
            <Workflow className="h-5 w-5" aria-hidden="true" />
          </div>
          <h2 className="mt-4 text-lg font-semibold text-ink">Trạng thái phát triển hiện tại</h2>
          <p className="mt-2 text-sm leading-relaxed text-slate-600">
            Dự án đang ở giai đoạn Base Project: đã hoàn thiện kiến trúc monorepo, bảo mật xác thực
            JWT, phân quyền 4 vai trò và nền tảng tích hợp Spring AI. Các phân hệ nghiệp vụ phòng
            khám sẽ được triển khai ở các giai đoạn tiếp theo.
          </p>
        </div>

        <div className="rounded-2xl border border-amber-200 bg-amber-50/70 p-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-amber-100 text-amber-700">
            <ShieldAlert className="h-5 w-5" aria-hidden="true" />
          </div>
          <h2 className="mt-4 text-lg font-semibold text-ink">Nguyên tắc an toàn AI</h2>
          <p className="mt-2 text-sm leading-relaxed text-slate-700">
            AI không tự động chẩn đoán xác định, không kê đơn thuốc và không thay thế quyết định
            chuyên môn của bác sĩ. Mọi tình huống cấp cứu cần liên hệ trực tiếp cơ sở y tế.
          </p>
        </div>
      </div>
    </div>
  );
}
