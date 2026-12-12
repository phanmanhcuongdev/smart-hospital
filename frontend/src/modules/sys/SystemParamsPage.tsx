import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Edit3, X } from 'lucide-react';
import { ErrorState, LoadingState, ToastBanner } from '../../common/components/StateViews';
import { sysApi } from './sysApi';
import { ThamSoPhanHoi } from './sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình cấu hình tham số chung có kiểm tra giới hạn hợp lệ và khóa lạc quan phienBan (MH-SYS-12; UC-SYS-15)
 */
export function SystemParamsPage() {
  const [items, setItems] = useState<ThamSoPhanHoi[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  const [editing, setEditing] = useState<ThamSoPhanHoi | null>(null);
  const [giaTri, setGiaTri] = useState('');
  const [lyDoSua, setLyDoSua] = useState('');
  const [saving, setSaving] = useState(false);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tải danh sách tham số hệ thống
   */
  const loadParams = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const list = await sysApi.danhSachThamSo();
      setItems(list);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh sách tham số.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadParams();
  }, [loadParams]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Mở hộp thoại sửa tham số đang chọn
   */
  const openEdit = (item: ThamSoPhanHoi) => {
    setEditing(item);
    setGiaTri(item.giaTri);
    setLyDoSua('');
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra và lưu giá trị tham số kèm lý do sửa
   */
  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    if (!editing || !giaTri.trim() || !lyDoSua.trim()) {
      setToast({ type: 'error', message: 'Vui lòng nhập giá trị mới và lý do sửa tham số.' });
      return;
    }
    setSaving(true);
    try {
      await sysApi.suaThamSo(editing.id, giaTri.trim(), lyDoSua.trim(), editing.phienBan);
      setEditing(null);
      setToast({ type: 'success', message: 'Cập nhật tham số hệ thống thành công.' });
      await loadParams();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể cập nhật tham số.' });
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <LoadingState />;
  if (error) return <ErrorState message={error} onRetry={() => void loadParams()} />;

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Tham số Cấu hình Hệ thống</h1>
          <p>Quản lý ngưỡng cảnh báo giấy phép (90,30,7), hạn cảnh báo CLS (30 phút), sinh hiệu (10 phút) và bảo mật</p>
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="card">
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Tên tham số</th>
                <th>Giá trị</th>
                <th>Giới hạn hợp lệ</th>
                <th>Cập nhật gần nhất</th>
                <th>Lý do sửa</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {items.map((ts) => (
                <tr key={ts.id}>
                  <td><code>{ts.ten}</code></td>
                  <td><strong>{ts.giaTri}</strong></td>
                  <td>{ts.gioiHan || '—'}</td>
                  <td>
                    <div>{ts.tenNguoiSua || 'Mặc định'}</div>
                    <div className="muted-text">
                      {ts.thoiGianSua ? new Date(ts.thoiGianSua).toLocaleString('vi-VN') : '—'}
                    </div>
                  </td>
                  <td>{ts.lyDoSua || '—'}</td>
                  <td>
                    <button type="button" className="btn btn-secondary btn-sm" onClick={() => openEdit(ts)}>
                      <Edit3 size={14} />
                      <span>Điều chỉnh</span>
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {editing && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card modal-sm">
            <div className="modal-header">
              <h3>Điều chỉnh tham số</h3>
              <button type="button" className="icon-btn" onClick={() => setEditing(null)} aria-label="Đóng">
                <X size={18} />
              </button>
            </div>
            <form onSubmit={(e) => void handleSave(e)}>
              <div className="modal-body form-stack">
                <div>
                  <code>{editing.ten}</code>
                  {editing.gioiHan && <div className="muted-text mt-1">Giới hạn cho phép: {editing.gioiHan}</div>}
                </div>
                <div className="form-group">
                  <label className="form-label">Giá trị mới <span className="required">*</span></label>
                  <input type="text" className="form-control" value={giaTri} onChange={(e) => setGiaTri(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Lý do điều chỉnh <span className="required">*</span></label>
                  <textarea className="form-control" rows={3} value={lyDoSua} onChange={(e) => setLyDoSua(e.target.value)} />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setEditing(null)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Đang lưu...' : 'Lưu thay đổi'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
