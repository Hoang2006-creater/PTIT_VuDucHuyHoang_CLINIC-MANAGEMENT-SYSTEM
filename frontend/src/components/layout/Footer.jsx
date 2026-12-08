import { HeartPulse, ShieldCheck } from 'lucide-react';
import { Link } from 'react-router-dom';
import { ROUTES } from '../../constants/routes';

export function Footer() {
  return (
    <footer className="border-t border-slate-200 bg-white">
      <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
        <div className="grid gap-8 md:grid-cols-3">
          <div>
            <div className="flex items-center gap-2 text-ink">
              <HeartPulse className="h-5 w-5 text-primary" aria-hidden="true" />
              <span className="font-bold">ClinicCare AI</span>
            </div>
            <p className="mt-2 text-sm text-slate-600">
              Hệ thống đặt lịch và quản lý phòng khám tích hợp trí tuệ nhân tạo hỗ trợ sàng lọc
              triệu chứng ban đầu.
            </p>
          </div>

          <div>
            <h3 className="text-sm font-semibold text-ink">Liên kết nhanh</h3>
            <ul className="mt-2 space-y-1.5 text-sm text-slate-600">
              <li>
                <Link to={ROUTES.HOME} className="hover:text-primary">
                  Trang chủ
                </Link>
              </li>
              <li>
                <Link to={ROUTES.ABOUT} className="hover:text-primary">
                  Giới thiệu phòng khám
                </Link>
              </li>
              <li>
                <Link to={ROUTES.LOGIN} className="hover:text-primary">
                  Đăng nhập hệ thống
                </Link>
              </li>
            </ul>
          </div>

          <div>
            <div className="flex items-center gap-1.5 text-sm font-semibold text-ink">
              <ShieldCheck className="h-4 w-4 text-secondary" aria-hidden="true" />
              <span>Lưu ý an toàn y khoa</span>
            </div>
            <p className="mt-2 text-xs leading-relaxed text-slate-500">
              Trợ lý AI chỉ đóng vai trò hỗ trợ tham khảo và gợi ý chuyên khoa, không thay thế chẩn
              đoán chính thức hoặc chỉ định điều trị của bác sĩ.
            </p>
          </div>
        </div>
        <div className="mt-8 border-t border-slate-100 pt-6 text-center text-xs text-slate-500">
          ClinicCare AI – Base Project Architecture
        </div>
      </div>
    </footer>
  );
}
