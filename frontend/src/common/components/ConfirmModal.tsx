import { ReactNode, useEffect, useRef, useState } from 'react';
import { AlertTriangle, X } from 'lucide-react';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Hộp thoại xác nhận chuẩn thay thế window.confirm/alert, hỗ trợ nhập lý do bắt buộc và chống double-submit
 */

interface ConfirmModalProps {
  open: boolean;
  title: string;
  description: ReactNode;
  confirmLabel?: string;
  cancelLabel?: string;
  danger?: boolean;
  requireReason?: boolean;
  reasonLabel?: string;
  reasonPlaceholder?: string;
  minReasonLength?: number;
  submitting?: boolean;
  onConfirm: (reason: string) => void | Promise<void>;
  onCancel: () => void;
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Hộp thoại xác nhận thao tác nguy hiểm có hỗ trợ nhập lý do bắt buộc và chống double-submit
 */
export function ConfirmModal({
  open,
  title,
  description,
  confirmLabel = 'Xác nhận',
  cancelLabel = 'Hủy',
  danger = false,
  requireReason = false,
  reasonLabel = 'Lý do thực hiện',
  reasonPlaceholder = 'Nhập lý do chi tiết...',
  minReasonLength = 3,
  submitting = false,
  onConfirm,
  onCancel,
}: ConfirmModalProps) {
  const [reason, setReason] = useState('');
  const [error, setError] = useState('');
  const closeRef = useRef<HTMLButtonElement>(null);

  const daFocusRef = useRef(false);

  useEffect(() => {
    if (!open) {
      daFocusRef.current = false;
      return;
    }
    if (!daFocusRef.current) {
      daFocusRef.current = true;
      closeRef.current?.focus();
    }
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape' && !submitting) {
        e.stopPropagation();
        setError('');
        setReason('');
        onCancel();
      }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [open, submitting, onCancel]);

  if (!open) return null;

  const handleConfirm = async () => {
    const trimmed = reason.trim();
    if (requireReason && trimmed.length < minReasonLength) {
      setError(`Vui lòng nhập lý do ít nhất ${minReasonLength} ký tự.`);
      return;
    }
    setError('');
    await onConfirm(trimmed);
    setReason('');
  };

  const handleClose = () => {
    if (submitting) return;
    setError('');
    setReason('');
    onCancel();
  };

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="confirm-modal-title">
      <div className="modal-card modal-sm">
        <div className="modal-header">
          <div className="modal-title-row">
            <AlertTriangle size={20} className={danger ? 'text-danger' : 'text-primary'} />
            <h3 id="confirm-modal-title">{title}</h3>
          </div>
          <button type="button" ref={closeRef} className="icon-btn" onClick={handleClose} disabled={submitting} aria-label="Đóng hộp thoại">
            <X size={18} />
          </button>
        </div>
        <div className="modal-body">
          <div className="modal-description">{description}</div>
          {requireReason && (
            <div className="form-group">
              <label className="form-label">
                {reasonLabel} <span className="required">*</span>
              </label>
              <textarea
                className="form-control"
                rows={3}
                value={reason}
                placeholder={reasonPlaceholder}
                disabled={submitting}
                onChange={(e) => {
                  setReason(e.target.value);
                  if (error) setError('');
                }}
              />
              {error && <span className="field-error">{error}</span>}
            </div>
          )}
        </div>
        <div className="modal-footer">
          <button type="button" className="btn btn-secondary" onClick={handleClose} disabled={submitting}>
            {cancelLabel}
          </button>
          <button
            type="button"
            className={`btn ${danger ? 'btn-danger' : 'btn-primary'}`}
            onClick={() => void handleConfirm()}
            disabled={submitting}
          >
            {submitting ? 'Đang xử lý...' : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  );
}
