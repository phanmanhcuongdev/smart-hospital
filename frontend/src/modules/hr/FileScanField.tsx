import { Paperclip, X } from 'lucide-react';

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Ô chọn tệp scan PDF/ảnh cho form HR, lưu tên tệp vào fileScan (BUG-HR-22)
 */

interface FileScanFieldProps {
  value: string;
  onChange: (tenFile: string) => void;
  label?: string;
}

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Chọn tệp scan và hiển thị tên tệp đã chọn, cho phép xóa lựa chọn
 */
export function FileScanField({ value, onChange, label = 'Tệp scan đính kèm (PDF/ảnh)' }: FileScanFieldProps) {
  return (
    <div className="form-group" style={{ gridColumn: '1 / -1' }}>
      <label className="form-label">{label}</label>
      <input
        type="file"
        className="form-control"
        accept=".pdf,image/*"
        aria-label={label}
        onChange={(e) => onChange(e.target.files?.[0]?.name ?? '')}
      />
      {value ? (
        <div className="muted-text" style={{ marginTop: 6, display: 'flex', alignItems: 'center', gap: 6 }}>
          <Paperclip size={14} />
          <span>Đã chọn: {value}</span>
          <button
            type="button"
            className="icon-btn"
            onClick={() => onChange('')}
            aria-label="Xóa tệp scan đã chọn"
          >
            <X size={14} />
          </button>
        </div>
      ) : (
        <div className="muted-text" style={{ marginTop: 6 }}>Chưa chọn tệp scan.</div>
      )}
    </div>
  );
}
