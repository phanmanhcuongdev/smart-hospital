import { AlertCircle, CheckCircle2, ChevronLeft, ChevronRight, Inbox, Loader2, RefreshCw, X } from 'lucide-react';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Tập hợp các component trạng thái Loading, Empty, Error, Badge, Phân trang và Thông báo chuẩn UX bệnh viện
 */

export function LoadingState({ message = 'Đang tải dữ liệu...' }: { message?: string }) {
  return (
    <div className="state-box state-loading" role="status" aria-live="polite">
      <Loader2 className="spin" size={24} />
      <span>{message}</span>
    </div>
  );
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Hiển thị trạng thái danh sách rỗng thống nhất trên các màn hình tra cứu
 */
export function EmptyState({
  title = 'Chưa có dữ liệu phù hợp',
  description = 'Thử thay đổi từ khóa tìm kiếm hoặc bộ lọc để xem kết quả khác.',
}: {
  title?: string;
  description?: string;
}) {
  return (
    <div className="state-box state-empty">
      <Inbox size={32} className="state-icon" />
      <strong>{title}</strong>
      <p>{description}</p>
    </div>
  );
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Hiển thị trạng thái lỗi kèm nút thử lại khi gọi API thất bại
 */
export function ErrorState({
  message,
  onRetry,
}: {
  message: string;
  onRetry?: () => void;
}) {
  return (
    <div className="state-box state-error" role="alert">
      <AlertCircle size={28} />
      <strong>Không thể tải dữ liệu</strong>
      <p>{message}</p>
      {onRetry && (
        <button type="button" className="btn btn-secondary" onClick={onRetry}>
          <RefreshCw size={15} />
          <span>Thử lại</span>
        </button>
      )}
    </div>
  );
}

export type BadgeTone = 'success' | 'warning' | 'danger' | 'info' | 'neutral';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Hiển thị huy hiệu trạng thái nghiệp vụ theo ngữ cảnh màu sắc thống nhất
 */
export function StatusBadge({ label, tone = 'neutral' }: { label: string; tone?: BadgeTone }) {
  return <span className={`badge badge-${tone}`}>{label}</span>;
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thanh phân trang chuẩn server-side cho toàn bộ bảng dữ liệu lớn
 */
export function PaginationBar({
  trang,
  tongSoTrang,
  tongSoPhanTu,
  onPageChange,
}: {
  trang: number;
  tongSoTrang: number;
  tongSoPhanTu: number;
  onPageChange: (page: number) => void;
}) {
  if (tongSoPhanTu === 0) return null;
  const safeTotal = Math.max(tongSoTrang, 1);

  return (
    <div className="pagination-bar">
      <span className="pagination-summary">
        Tổng <strong>{tongSoPhanTu}</strong> bản ghi · Trang {trang + 1}/{safeTotal}
      </span>
      <div className="pagination-actions">
        <button
          type="button"
          className="btn btn-ghost btn-sm"
          disabled={trang <= 0}
          onClick={() => onPageChange(trang - 1)}
        >
          <ChevronLeft size={16} />
          <span>Trước</span>
        </button>
        <button
          type="button"
          className="btn btn-ghost btn-sm"
          disabled={trang + 1 >= safeTotal}
          onClick={() => onPageChange(trang + 1)}
        >
          <span>Sau</span>
          <ChevronRight size={16} />
        </button>
      </div>
    </div>
  );
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Hiển thị thông báo kết quả thao tác thành công hoặc thất bại trên giao diện
 */
export function ToastBanner({
  toast,
  onClose,
}: {
  toast: { type: 'success' | 'error'; message: string } | null;
  onClose: () => void;
}) {
  if (!toast) return null;
  return (
    <div className={`toast-banner toast-${toast.type}`} role="status">
      {toast.type === 'success' ? <CheckCircle2 size={18} /> : <AlertCircle size={18} />}
      <span>{toast.message}</span>
      <button type="button" className="icon-btn" onClick={onClose} aria-label="Đóng thông báo">
        <X size={16} />
      </button>
    </div>
  );
}
