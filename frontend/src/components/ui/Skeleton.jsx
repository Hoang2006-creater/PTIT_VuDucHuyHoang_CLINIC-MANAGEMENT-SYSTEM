export function Skeleton({ className = 'h-4 w-full', lines = 1 }) {
  if (lines > 1) {
    return (
      <div className="space-y-2.5" aria-hidden="true">
        {Array.from({ length: lines }).map((_, idx) => (
          <div
            key={idx}
            className={`animate-pulse rounded-md bg-slate-200 ${className} ${
              idx === lines - 1 ? 'w-3/4' : ''
            }`}
          />
        ))}
      </div>
    );
  }
  return <div aria-hidden="true" className={`animate-pulse rounded-md bg-slate-200 ${className}`} />;
}
