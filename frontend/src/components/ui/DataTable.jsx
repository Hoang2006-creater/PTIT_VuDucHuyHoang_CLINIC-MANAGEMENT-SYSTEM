import { EmptyState } from './EmptyState';
import { ErrorMessage } from './ErrorMessage';
import { Skeleton } from './Skeleton';

export function DataTable({
  columns = [],
  data = [],
  isLoading = false,
  error = null,
  onRetry,
  emptyTitle = 'Chưa có dữ liệu',
  emptyDescription = 'Hiện chưa có bản ghi nào được tạo.',
  rowKey = 'id',
}) {
  if (isLoading) {
    return (
      <div className="rounded-xl border border-slate-200 bg-white p-6">
        <Skeleton lines={5} className="h-8 w-full" />
      </div>
    );
  }

  if (error) {
    return <ErrorMessage message={error} onRetry={onRetry} />;
  }

  if (!data || data.length === 0) {
    return <EmptyState title={emptyTitle} description={emptyDescription} />;
  }

  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
      <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
        <thead className="bg-slate-50">
          <tr>
            {columns.map((col) => (
              <th
                key={col.key}
                scope="col"
                className="px-4 py-3 text-xs font-semibold uppercase tracking-wider text-slate-600"
              >
                {col.header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-200 bg-white">
          {data.map((row, idx) => (
            <tr key={row[rowKey] ?? idx} className="hover:bg-slate-50/70">
              {columns.map((col) => (
                <td key={col.key} className="whitespace-nowrap px-4 py-3.5 text-slate-700">
                  {col.render ? col.render(row) : row[col.key]}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
