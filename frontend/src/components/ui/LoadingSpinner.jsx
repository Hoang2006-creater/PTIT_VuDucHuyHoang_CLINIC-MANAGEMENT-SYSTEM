import { Loader2 } from 'lucide-react';

const SIZE_MAP = {
  sm: 'h-4 w-4',
  md: 'h-6 w-6',
  lg: 'h-10 w-10',
};

export function LoadingSpinner({ size = 'md', label = 'Đang tải...', fullScreen = false }) {
  const content = (
    <div className="flex flex-col items-center justify-center gap-3 py-8 text-slate-600" role="status">
      <Loader2 className={`${SIZE_MAP[size] || SIZE_MAP.md} animate-spin text-primary`} aria-hidden="true" />
      {label && <span className="text-sm font-medium">{label}</span>}
    </div>
  );

  if (fullScreen) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-surface">{content}</div>
    );
  }

  return content;
}
