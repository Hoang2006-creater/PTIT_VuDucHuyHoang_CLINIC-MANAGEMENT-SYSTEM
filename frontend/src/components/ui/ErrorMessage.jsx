import { AlertCircle } from 'lucide-react';

export function ErrorMessage({ title = 'Đã xảy ra lỗi', message, onRetry }) {
  if (!message) return null;

  return (
    <div
      role="alert"
      className="flex items-start gap-3 rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-800"
    >
      <AlertCircle className="mt-0.5 h-5 w-5 shrink-0 text-danger" aria-hidden="true" />
      <div className="flex-1">
        {title && <p className="font-semibold text-red-900">{title}</p>}
        <p className="mt-0.5">{message}</p>
        {onRetry && (
          <button
            type="button"
            onClick={onRetry}
            className="mt-2 font-medium text-danger underline hover:text-red-700"
          >
            Thử lại
          </button>
        )}
      </div>
    </div>
  );
}
