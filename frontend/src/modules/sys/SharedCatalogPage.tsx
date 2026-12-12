import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Plus, Search, X } from 'lucide-react';
import {
  EmptyState,
  ErrorState,
  LoadingState,
  PaginationBar,
  StatusBadge,
  ToastBanner,
} from '../../common/components/StateViews';
import { TrangPhanHoi } from '../../common/types/api';
import { sysApi } from './sysApi';
import { DanhMucDungChungPhanHoi, LoaiDanhMuc } from './sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình quản lý danh mục dùng chung (dân tộc, nghề nghiệp, đơn vị hành chính, cơ sở KCB) (MH-SYS-13; UC-SYS-16)
 */
export function SharedCatalogPage() {
  const [loaiDanhMuc, setLoaiDanhMuc] = useState<LoaiDanhMuc | ''>('');
  const [tuKhoa, setTuKhoa] = useState('');
  const [trang, setTrang] = useState(0);
  const [data, setData] = useState<TrangPhanHoi<DanhMucDungChungPhanHoi> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [newLoai, setNewLoai] = useState<LoaiDanhMuc>('CO_SO_KCB');
  const [ma, setMa] = useState('');
  const [ten, setTen] = useState('');
  const [ngayHieuLuc, setNgayHieuLuc] = useState(() => new Date().toISOString().slice(0, 10));
  const [dangDung, setDangDung] = useState(true);
  const [saving, setSaving] = useState(false);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tải danh mục dùng chung theo loại và từ khóa
   */
  const loadCatalog = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await sysApi.timDanhMuc({ loaiDanhMuc, tuKhoa, trang, kichThuoc: 15 });
      setData(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh mục dùng chung.');
    } finally {
      setLoading(false);
    }
  }, [loaiDanhMuc, tuKhoa, trang]);

  useEffect(() => {
    const t = window.setTimeout(() => void loadCatalog(), 220);
    return () => window.clearTimeout(t);
  }, [loadCatalog]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra và lưu mục danh mục dùng chung
   */
  const handleUpsert = async (e: FormEvent) => {
    e.preventDefault();
    if (!ma.trim() || !ten.trim()) {
      setToast({ type: 'error', message: 'Vui lòng nhập đầy đủ mã và tên mục danh mục.' });
      return;
    }
    setSaving(true);
    try {
      await sysApi.apDungDanhMuc([
        {
          loaiDanhMuc: newLoai,
          ma: ma.trim(),
          ten: ten.trim(),
          ngayHieuLuc,
          dangDung,
        },
      ]);
      setModalOpen(false);
      setMa('');
      setTen('');
      setToast({ type: 'success', message: 'Đã cập nhật danh mục dùng chung.' });
      await loadCatalog();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể cập nhật danh mục.' });
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Danh mục Dùng chung</h1>
          <p>Quản lý danh mục chuẩn Bộ Y tế phục vụ EMR và HR (tìm kiếm hỗ trợ có dấu và không dấu)</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={() => setModalOpen(true)}>
          <Plus size={16} />
          <span>Thêm / Cập nhật mục</span>
        </button>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="card">
        <div className="toolbar">
          <div className="input-icon-wrap toolbar-search">
            <Search size={16} className="input-icon" />
            <input
              type="text"
              className="form-control input-with-icon"
              placeholder="Tìm mã hoặc tên (ví dụ: quang manh, bach mai)..."
              value={tuKhoa}
              onChange={(e) => {
                setTuKhoa(e.target.value);
                setTrang(0);
              }}
            />
          </div>
          <select
            className="form-control toolbar-select"
            value={loaiDanhMuc}
            onChange={(e) => {
              setLoaiDanhMuc(e.target.value as LoaiDanhMuc | '');
              setTrang(0);
            }}
          >
            <option value="">Tất cả loại danh mục</option>
            <option value="CO_SO_KCB">Cơ sở KCB</option>
            <option value="DON_VI_HANH_CHINH">Đơn vị hành chính</option>
            <option value="DAN_TOC">Dân tộc</option>
            <option value="NGHE_NGHIEP">Nghề nghiệp</option>
          </select>
        </div>

        {loading && <LoadingState />}
        {!loading && error && <ErrorState message={error} onRetry={() => void loadCatalog()} />}
        {!loading && !error && data && data.danhSach.length === 0 && <EmptyState />}
        {!loading && !error && data && data.danhSach.length > 0 && (
          <>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Loại danh mục</th>
                    <th>Mã</th>
                    <th>Tên hiển thị</th>
                    <th>Ngày hiệu lực</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  {data.danhSach.map((item) => (
                    <tr key={item.id}>
                      <td><StatusBadge label={item.loaiDanhMuc} tone="info" /></td>
                      <td><code>{item.ma}</code></td>
                      <td>{item.ten}</td>
                      <td>{item.ngayHieuLuc}</td>
                      <td>
                        <StatusBadge label={item.dangDung ? 'Đang dùng' : 'Ngừng'} tone={item.dangDung ? 'success' : 'neutral'} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <PaginationBar
              trang={data.trang}
              tongSoTrang={data.tongSoTrang}
              tongSoPhanTu={data.tongSoPhanTu}
              onPageChange={setTrang}
            />
          </>
        )}
      </div>

      {modalOpen && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card modal-sm">
            <div className="modal-header">
              <h3>Nhập / Cập nhật mục danh mục</h3>
              <button type="button" className="icon-btn" onClick={() => setModalOpen(false)} aria-label="Đóng">
                <X size={18} />
              </button>
            </div>
            <form onSubmit={(e) => void handleUpsert(e)}>
              <div className="modal-body form-stack">
                <div className="form-group">
                  <label className="form-label">Loại danh mục</label>
                  <select className="form-control" value={newLoai} onChange={(e) => setNewLoai(e.target.value as LoaiDanhMuc)}>
                    <option value="CO_SO_KCB">Cơ sở KCB</option>
                    <option value="DON_VI_HANH_CHINH">Đơn vị hành chính</option>
                    <option value="DAN_TOC">Dân tộc</option>
                    <option value="NGHE_NGHIEP">Nghề nghiệp</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Mã <span className="required">*</span></label>
                  <input type="text" className="form-control" value={ma} onChange={(e) => setMa(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Tên <span className="required">*</span></label>
                  <input type="text" className="form-control" value={ten} onChange={(e) => setTen(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Ngày hiệu lực</label>
                  <input type="date" className="form-control" value={ngayHieuLuc} onChange={(e) => setNgayHieuLuc(e.target.value)} />
                </div>
                <label className="checkbox-inline">
                  <input type="checkbox" checked={dangDung} onChange={(e) => setDangDung(e.target.checked)} />
                  <span>Đang sử dụng</span>
                </label>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Đang lưu...' : 'Lưu mục danh mục'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
