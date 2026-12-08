import { createElement } from 'react';
import { Inbox } from 'lucide-react';

export function EmptyState({
  icon = Inbox,
  title = 'Chưa có dữ liệu',
  description = 'Hiện tại chưa có thông tin để hiển thị.',
  action = null,
}) {
  return (
    <div className="flex flex-col items-center justify-center rounded-xl border border-dashed border-slate-300 bg-white px-6 py-12 text-center">
      <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-full bg-primary-50 text-primary">
        {createElement(icon, { className: 'h-6 w-6', 'aria-hidden': true })}
      </div>
      <h3 className="text-base font-semibold text-ink">{title}</h3>
      <p className="mt-1 max-w-md text-sm text-slate-500">{description}</p>
      {action && <div className="mt-5">{action}</div>}
    </div>
  );
}
