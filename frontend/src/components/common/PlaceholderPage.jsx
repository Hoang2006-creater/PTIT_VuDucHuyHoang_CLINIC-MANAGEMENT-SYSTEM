import { Construction } from 'lucide-react';
import { StatusBadge } from '../ui/StatusBadge';

export function PlaceholderPage({ title, description, phase = 'Giai đoạn tiếp theo' }) {
  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-ink">{title}</h1>
          <p className="mt-1 text-sm text-slate-600">{description}</p>
        </div>
        <StatusBadge label="Đang phát triển" variant="info" />
      </div>

      <div className="flex flex-col items-center justify-center rounded-2xl border border-dashed border-slate-300 bg-white px-6 py-16 text-center">
        <div className="mb-4 flex h-14 w-14 items-center justify-center rounded-full bg-primary-50 text-primary">
          <Construction className="h-7 w-7" aria-hidden="true" />
        </div>
        <h2 className="text-lg font-semibold text-ink">Chức năng đang được phát triển</h2>
        <p className="mt-2 max-w-lg text-sm text-slate-600">
          Phân hệ <strong>{title}</strong> nằm trong lộ trình triển khai ({phase}). Hiện tại hệ
          thống đang ở giai đoạn Base Project với xác thực, phân quyền và kiến trúc nền tảng.
        </p>
      </div>
    </div>
  );
}
