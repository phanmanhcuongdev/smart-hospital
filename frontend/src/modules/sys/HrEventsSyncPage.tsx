import { useCallback, useEffect, useState } from 'react';
import { Play } from 'lucide-react';
import { ConfirmModal } from '../../common/components/ConfirmModal';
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
import { SuKienNhanSuPhanHoi, TrangThaiGuiSuKien } from './sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình theo dõi và xử lý thủ công sự kiện nhân sự đồng bộ HR→SYS bị lỗi (MH-SYS-09; UC-SYS-12)
 */
export function HrEventsSyncPage() {
  const [trangThaiGui, setTrangThaiGui] = useState<TrangThaiGuiSuKien | ''>('');
  const [trang, setTrang] = useState(0);
  const [data, setData] = useState<TrangPhanHoi<SuKienNhanSuPhanHoi> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const [applyTarget, setApplyTarget] = useState<SuKienNhanSuPhanHoi | null>(null);
  const [applying, setApplying] = useState(false);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tải danh sách sự kiện nhân sự theo trạng thái gửi
   */
  const loadEvents = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await sysApi.danhSachSuKienNhanSu({ trangThaiGui, trang, kichThuoc: 10 });
      setData(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh sách sự kiện nhân sự.');
    } finally {
      setLoading(false);
    }
  }, [trangThaiGui, trang]);

  useEffect(() => {
    void loadEvents();
  }, [loadEvents]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Áp dụng thủ công sự kiện nhân sự đang chọn kèm ghi chú xử lý
   */
  const handleApply = async (note: string) => {
    if (!applyTarget) return;
    setApplying(true);
    try {
      await sysApi.apDungSuKienNhanSu(applyTarget.id, note);
      setApplyTarget(null);
      setToast({ type: 'success', message: 'Đã áp dụng sự kiện nhân sự vào tài khoản/phiên thành công.' });
      await loadEvents();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể áp dụng sự kiện.' });
    } finally {
      setApplying(false);
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Đồng bộ Sự kiện Nhân sự HR → SYS</h1>
          <p>Giám sát hàng đợi sự kiện nhân sự (Nghỉ việc, Đình chỉ, Điều chuyển) và áp dụng thủ công khi lỗi</p>
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="card">
        <div className="toolbar">
          <select
            className="form-control toolbar-select"
            value={trangThaiGui}
            onChange={(e) => {
              setTrangThaiGui(e.target.value as TrangThaiGuiSuKien | '');
              setTrang(0);
            }}
          >
            <option value="">Tất cả trạng thái</option>
            <option value="LOI">Gửi lỗi (LOI)</option>
            <option value="CHO_GUI">Chờ gửi (CHO_GUI)</option>
            <option value="DA_GUI">Đã áp dụng (DA_GUI)</option>
          </select>
        </div>

        {loading && <LoadingState />}
        {!loading && error && <ErrorState message={error} onRetry={() => void loadEvents()} />}
        {!loading && !error && data && data.danhSach.length === 0 && <EmptyState />}
        {!loading && !error && data && data.danhSach.length > 0 && (
          <>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Nhân viên</th>
                    <th>Loại sự kiện</th>
                    <th>Ngày hiệu lực</th>
                    <th>Số lần thử</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.danhSach.map((ev) => (
                    <tr key={ev.id}>
                      <td>
                        <strong>{ev.hoTenNhanVien}</strong>
                        <div className="muted-text">{ev.maNhanVien}</div>
                      </td>
                      <td><StatusBadge label={ev.loaiSuKien} tone="info" /></td>
                      <td>{ev.ngayHieuLuc}</td>
                      <td>{ev.soLanThu}</td>
                      <td>
                        <StatusBadge
                          label={ev.trangThaiGui}
                          tone={ev.trangThaiGui === 'DA_GUI' ? 'success' : ev.trangThaiGui === 'LOI' ? 'danger' : 'warning'}
                        />
                      </td>
                      <td>
                        {ev.trangThaiGui !== 'DA_GUI' ? (
                          <button
                            type="button"
                            className="btn btn-primary btn-sm"
                            onClick={() => setApplyTarget(ev)}
                          >
                            <Play size={14} />
                            <span>Áp dụng ngay</span>
                          </button>
                        ) : (
                          '—'
                        )}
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

      <ConfirmModal
        open={Boolean(applyTarget)}
        title="Áp dụng sự kiện nhân sự (UC-SYS-12)"
        description={`Áp dụng sự kiện ${applyTarget?.loaiSuKien} cho nhân viên ${applyTarget?.hoTenNhanVien} sẽ cập nhật tài khoản/vai trò và hủy phiên ngay lập tức nếu cần.`}
        confirmLabel="Áp dụng"
        requireReason
        reasonLabel="Ghi chú xử lý"
        submitting={applying}
        onConfirm={(reason) => void handleApply(reason)}
        onCancel={() => setApplyTarget(null)}
      />
    </div>
  );
}
