import { useCallback, useEffect, useState } from 'react';
import { Download, Eye, Search, X } from 'lucide-react';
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
import { KetQuaNhatKy, NhatKyPhanHoi } from './sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình tra cứu và xuất nhật ký thao tác bất biến dành cho Ban Giám đốc (MH-SYS-10; UC-SYS-13)
 */
export function AuditLogPage() {
  const [moduleFilter, setModuleFilter] = useState('');
  const [ketQua, setKetQua] = useState<KetQuaNhatKy | ''>('');
  const [maDoiTuong, setMaDoiTuong] = useState('');
  const [trang, setTrang] = useState(0);
  const [data, setData] = useState<TrangPhanHoi<NhatKyPhanHoi> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [exporting, setExporting] = useState(false);
  const [detail, setDetail] = useState<NhatKyPhanHoi | null>(null);
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tải nhật ký hoạt động theo bộ lọc và trang hiện tại
   */
  const loadLogs = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await sysApi.traCuuNhatKy({
        module: moduleFilter || undefined,
        ketQua,
        maDoiTuong: maDoiTuong || undefined,
        trang,
        kichThuoc: 20,
      });
      setData(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải nhật ký thao tác.');
    } finally {
      setLoading(false);
    }
  }, [moduleFilter, ketQua, maDoiTuong, trang]);

  useEffect(() => {
    const t = window.setTimeout(() => void loadLogs(), 220);
    return () => window.clearTimeout(t);
  }, [loadLogs]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Xuất nhật ký đang lọc ra tệp CSV
   */
  const handleExport = async () => {
    setExporting(true);
    try {
      await sysApi.xuatNhatKyCsv({
        module: moduleFilter || undefined,
        ketQua,
      });
      setToast({ type: 'success', message: 'Đã xuất tệp CSV nhật ký thao tác.' });
      await loadLogs();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể xuất nhật ký.' });
    } finally {
      setExporting(false);
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Nhật ký Thao tác Hệ thống</h1>
          <p>Dữ liệu nhật ký bất biến (append-only) phục vụ kiểm tra truy vết và hậu kiểm Ban Giám đốc</p>
        </div>
        <button type="button" className="btn btn-primary" disabled={exporting} onClick={() => void handleExport()}>
          <Download size={16} />
          <span>{exporting ? 'Đang xuất...' : 'Xuất CSV UTF-8'}</span>
        </button>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="card">
        <div className="toolbar">
          <select
            className="form-control toolbar-select"
            value={moduleFilter}
            onChange={(e) => {
              setModuleFilter(e.target.value);
              setTrang(0);
            }}
          >
            <option value="">Tất cả module</option>
            <option value="SYS">SYS (Hệ thống)</option>
            <option value="HR">HR (Nhân sự)</option>
            <option value="EMR">EMR (Bệnh án)</option>
          </select>
          <select
            className="form-control toolbar-select"
            value={ketQua}
            onChange={(e) => {
              setKetQua(e.target.value as KetQuaNhatKy | '');
              setTrang(0);
            }}
          >
            <option value="">Tất cả kết quả</option>
            <option value="THANH_CONG">Thành công</option>
            <option value="TU_CHOI">Từ chối</option>
            <option value="LOI">Lỗi</option>
          </select>
          <div className="input-icon-wrap toolbar-search">
            <Search size={16} className="input-icon" />
            <input
              type="text"
              className="form-control input-with-icon"
              placeholder="Lọc theo mã đối tượng..."
              value={maDoiTuong}
              onChange={(e) => {
                setMaDoiTuong(e.target.value);
                setTrang(0);
              }}
            />
          </div>
        </div>

        {loading && <LoadingState />}
        {!loading && error && <ErrorState message={error} onRetry={() => void loadLogs()} />}
        {!loading && !error && data && data.danhSach.length === 0 && <EmptyState />}
        {!loading && !error && data && data.danhSach.length > 0 && (
          <>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Thời điểm</th>
                    <th>Tài khoản</th>
                    <th>Module / Thao tác</th>
                    <th>Đối tượng</th>
                    <th>Máy trạm</th>
                    <th>Kết quả</th>
                    <th>Chi tiết</th>
                  </tr>
                </thead>
                <tbody>
                  {data.danhSach.map((row) => (
                    <tr key={row.id}>
                      <td>{new Date(row.thoiDiem).toLocaleString('vi-VN')}</td>
                      <td>
                        <div><strong>{row.tenDangNhap || 'Hệ thống'}</strong></div>
                        <div className="muted-text">{row.hoTenNhanVien || ''}</div>
                      </td>
                      <td>
                        <StatusBadge label={row.module} tone="info" /> <code>{row.thaoTac}</code>
                      </td>
                      <td>
                        <div>{row.doiTuong}</div>
                        <div className="muted-text">{row.maDoiTuong || '—'}</div>
                      </td>
                      <td>{row.mayTram || '—'}</td>
                      <td>
                        <StatusBadge
                          label={row.ketQua}
                          tone={row.ketQua === 'THANH_CONG' ? 'success' : row.ketQua === 'TU_CHOI' ? 'warning' : 'danger'}
                        />
                      </td>
                      <td>
                        <button type="button" className="btn btn-ghost btn-sm" onClick={() => setDetail(row)}>
                          <Eye size={14} />
                          <span>Xem</span>
                        </button>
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

      {detail && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Chi tiết nhật ký thao tác</h3>
              <button type="button" className="icon-btn" onClick={() => setDetail(null)} aria-label="Đóng">
                <X size={18} />
              </button>
            </div>
            <div className="modal-body form-stack">
              <div><strong>Thời điểm:</strong> {new Date(detail.thoiDiem).toLocaleString('vi-VN')}</div>
              <div><strong>Đối tượng:</strong> {detail.doiTuong} ({detail.maDoiTuong || 'N/A'})</div>
              <div>
                <strong>Giá trị cũ:</strong>
                <pre className="json-pre">{JSON.stringify(detail.giaTriCu ?? {}, null, 2)}</pre>
              </div>
              <div>
                <strong>Giá trị mới:</strong>
                <pre className="json-pre">{JSON.stringify(detail.giaTriMoi ?? {}, null, 2)}</pre>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
