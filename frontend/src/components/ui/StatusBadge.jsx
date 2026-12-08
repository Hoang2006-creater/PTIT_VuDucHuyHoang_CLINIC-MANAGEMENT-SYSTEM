const STATUS_STYLES = {
  success: 'bg-green-50 text-success border-green-200',
  warning: 'bg-amber-50 text-amber-700 border-amber-200',
  error: 'bg-red-50 text-danger border-red-200',
  info: 'bg-primary-50 text-primary border-blue-200',
  neutral: 'bg-slate-100 text-slate-700 border-slate-200',
};

export function StatusBadge({ label, variant = 'neutral' }) {
  return (
    <span
      className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium ${
        STATUS_STYLES[variant] || STATUS_STYLES.neutral
      }`}
    >
      {label}
    </span>
  );
}
