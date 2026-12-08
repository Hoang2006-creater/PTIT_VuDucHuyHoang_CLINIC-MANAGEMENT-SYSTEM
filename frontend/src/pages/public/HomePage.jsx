import { Link } from 'react-router-dom';
import {
  Bot,
  CalendarClock,
  ClipboardCheck,
  ShieldCheck,
  Stethoscope,
  ArrowRight,
} from 'lucide-react';
import { ROUTES } from '../../constants/routes';
import { Button } from '../../components/ui/Button';

const FEATURE_HIGHLIGHTS = [
  {
    icon: CalendarClock,
    title: 'Đặt lịch khám trực tuyến',
    description:
      'Hỗ trợ lựa chọn chuyên khoa, bác sĩ và khung giờ khám minh bạch, hạn chế trùng lịch.',
  },
  {
    icon: Bot,
    title: 'Trợ lý AI hỗ trợ sàng lọc triệu chứng',
    description:
      'Phân tích mô tả triệu chứng ban đầu, nhận diện dấu hiệu cảnh báo và gợi ý chuyên khoa phù hợp.',
  },
  {
    icon: ClipboardCheck,
    title: 'Quản lý hồ sơ & đơn thuốc tập trung',
    description:
      'Lưu trữ lịch sử thăm khám, hồ sơ bệnh án và thanh toán đồng bộ theo phân quyền chặt chẽ.',
  },
];

export function HomePage() {
  return (
    <div>
      <section className="border-b border-slate-200 bg-gradient-to-br from-primary-50 via-white to-secondary-50">
        <div className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8 lg:py-24">
          <div className="grid items-center gap-12 lg:grid-cols-2">
            <div>
              <span className="inline-flex items-center gap-2 rounded-full border border-blue-200 bg-white px-3.5 py-1 text-xs font-semibold text-primary">
                <Stethoscope className="h-3.5 w-3.5" aria-hidden="true" />
                Nền tảng Quản lý Phòng khám Thông minh
              </span>
              <h1 className="mt-5 text-3xl font-bold tracking-tight text-ink sm:text-5xl">
                Chăm sóc sức khỏe chủ động cùng{' '}
                <span className="text-primary">ClinicCare AI</span>
              </h1>
              <p className="mt-5 text-base leading-relaxed text-slate-600 sm:text-lg">
                Hệ thống đặt lịch khám trực tuyến, quản lý hoạt động phòng khám và hỗ trợ sàng lọc
                triệu chứng ban đầu bằng trí tuệ nhân tạo với tiêu chuẩn bảo mật và an toàn y khoa.
              </p>

              <div className="mt-8 flex flex-wrap gap-3">
                <Link to={ROUTES.REGISTER}>
                  <Button size="lg">
                    Đăng ký tài khoản bệnh nhân
                    <ArrowRight className="h-4 w-4" aria-hidden="true" />
                  </Button>
                </Link>
                <Link to={ROUTES.ABOUT}>
                  <Button variant="outline" size="lg">
                    Tìm hiểu phòng khám
                  </Button>
                </Link>
              </div>
            </div>

            <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
              <div className="flex items-start gap-3 rounded-xl bg-secondary-50 p-4">
                <ShieldCheck className="mt-0.5 h-5 w-5 shrink-0 text-secondary" aria-hidden="true" />
                <div>
                  <h2 className="text-sm font-semibold text-ink">
                    Cam kết an toàn trong ứng dụng AI y tế
                  </h2>
                  <p className="mt-1 text-xs leading-relaxed text-slate-600">
                    Mọi nhận định từ trợ lý AI chỉ mang tính chất tham khảo ban đầu, không thay thế
                    thăm khám và chẩn đoán chính thức của bác sĩ chuyên khoa.
                  </p>
                </div>
              </div>

              <div className="mt-6 space-y-4">
                <div className="flex items-center justify-between rounded-xl border border-slate-200 p-4">
                  <div>
                    <p className="text-sm font-semibold text-ink">Phân quyền 4 vai trò</p>
                    <p className="text-xs text-slate-500">
                      Quản trị viên, Bác sĩ, Lễ tân và Bệnh nhân
                    </p>
                  </div>
                  <span className="rounded-full bg-green-50 px-2.5 py-1 text-xs font-medium text-success">
                    Sẵn sàng
                  </span>
                </div>
                <div className="flex items-center justify-between rounded-xl border border-slate-200 p-4">
                  <div>
                    <p className="text-sm font-semibold text-ink">Xác thực bảo mật JWT & Cookie</p>
                    <p className="text-xs text-slate-500">
                      Access Token bộ nhớ kết hợp Refresh Token Rotation
                    </p>
                  </div>
                  <span className="rounded-full bg-green-50 px-2.5 py-1 text-xs font-medium text-success">
                    Sẵn sàng
                  </span>
                </div>
                <div className="flex items-center justify-between rounded-xl border border-slate-200 p-4">
                  <div>
                    <p className="text-sm font-semibold text-ink">Đặt lịch & Trợ lý AI y khoa</p>
                    <p className="text-xs text-slate-500">
                      Kiến trúc nền tảng đã thiết lập, nghiệp vụ đang phát triển
                    </p>
                  </div>
                  <span className="rounded-full bg-primary-50 px-2.5 py-1 text-xs font-medium text-primary">
                    Lộ trình tiếp theo
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8">
        <div className="max-w-2xl">
          <h2 className="text-2xl font-bold text-ink">Các phân hệ định hướng của ClinicCare AI</h2>
          <p className="mt-2 text-sm text-slate-600">
            Hệ thống được thiết kế theo kiến trúc Modular Monolith rõ ràng để mở rộng bền vững từng
            nghiệp vụ phòng khám.
          </p>
        </div>

        <div className="mt-8 grid gap-6 md:grid-cols-3">
          {FEATURE_HIGHLIGHTS.map((item) => {
            const Icon = item.icon;
            return (
              <div
                key={item.title}
                className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm"
              >
                <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-primary-50 text-primary">
                  <Icon className="h-5 w-5" aria-hidden="true" />
                </div>
                <h3 className="mt-4 text-base font-semibold text-ink">{item.title}</h3>
                <p className="mt-2 text-sm leading-relaxed text-slate-600">{item.description}</p>
              </div>
            );
          })}
        </div>
      </section>
    </div>
  );
}
