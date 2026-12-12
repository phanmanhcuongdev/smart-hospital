import { ReactNode, useEffect, useRef } from 'react';
import { X } from 'lucide-react';

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Khung modal dùng chung cho HR, đóng bằng phím Escape, focus nút đóng khi mở (BUG-HR-22)
 */

interface HrModalProps {
  title: string;
  onClose: () => void;
  cardClassName?: string;
  children: ReactNode;
}

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Hiển thị hộp thoại HR với role dialog, aria-modal và khả năng bàn phím
 */
export function HrModal({ title, onClose, cardClassName = 'modal-card', children }: HrModalProps) {
  const closeRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    closeRef.current?.focus();
  }, []);

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        e.stopPropagation();
        onClose();
      }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [onClose]);

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" aria-label={title}>
      <div className={cardClassName}>
        <div className="modal-header">
          <h3>{title}</h3>
          <button
            type="button"
            ref={closeRef}
            className="icon-btn"
            onClick={onClose}
            aria-label="Đóng hộp thoại"
          >
            <X size={18} />
          </button>
        </div>
        {children}
      </div>
    </div>
  );
}
