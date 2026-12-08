import { CheckCircle2, AlertTriangle, XCircle, Info, X } from 'lucide-react';
import { useToastStore } from '../../store/toastStore';

const TOAST_CONFIG = {
  success: {
    icon: CheckCircle2,
    classes: 'border-green-200 bg-white text-ink',
    iconColor: 'text-success',
  },
  warning: {
    icon: AlertTriangle,
    classes: 'border-amber-200 bg-white text-ink',
    iconColor: 'text-warning',
  },
  error: {
    icon: XCircle,
    classes: 'border-red-200 bg-white text-ink',
    iconColor: 'text-danger',
  },
  info: {
    icon: Info,
    classes: 'border-blue-200 bg-white text-ink',
    iconColor: 'text-primary',
  },
};

export function ToastNotification() {
  const { toasts, removeToast } = useToastStore();

  if (toasts.length === 0) return null;

  return (
    <div
      aria-live="polite"
      className="fixed right-4 top-4 z-50 flex w-full max-w-sm flex-col gap-2.5"
    >
      {toasts.map((toast) => {
        const config = TOAST_CONFIG[toast.type] || TOAST_CONFIG.info;
        const Icon = config.icon;
        return (
          <div
            key={toast.id}
            role="status"
            className={`flex items-start gap-3 rounded-xl border p-4 shadow-lg ${config.classes}`}
          >
            <Icon className={`mt-0.5 h-5 w-5 shrink-0 ${config.iconColor}`} aria-hidden="true" />
            <div className="flex-1 text-sm">
              {toast.title && <p className="font-semibold text-ink">{toast.title}</p>}
              {toast.message && <p className="mt-0.5 text-slate-600">{toast.message}</p>}
            </div>
            <button
              type="button"
              onClick={() => removeToast(toast.id)}
              aria-label="Đóng thông báo"
              className="rounded p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
            >
              <X className="h-4 w-4" aria-hidden="true" />
            </button>
          </div>
        );
      })}
    </div>
  );
}
