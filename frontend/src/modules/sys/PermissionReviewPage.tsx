import { FormEvent, useCallback, useEffect, useState } from 'react';
import { ClipboardCheck } from 'lucide-react';
import { EmptyState, ErrorState, LoadingState, StatusBadge, ToastBanner } from '../../common/components/StateViews';
import { sysApi } from './sysApi';
import { DeXuatRaSoatPhanHoi, RaSoatQuyenPhanHoi } from './sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình rà soát quyền định kỳ và thu hồi quyền nhạy cảm/tài khoản lâu không dùng (MH-SYS-17; UC-SYS-20)
 */
export function PermissionReviewPage() {
  const [proposal, setProposal] = useState<DeXuatRaSoatPhanHoi | null>(null);
  const [history, setHistory] = useState<RaSoatQuyenPhanHoi[]>([]);
  const [selectedRevokeIds, setSelectedRevokeIds] = useState<string[]>([]);
  const [ky, setKy] = useState(() => {
    const now = new Date();
    return `${String(now.getMonth() + 1).padStart(2, '0')}/${now.getFullYear()}`;
  });
  const [ketQua, setKetQua] = useState('');
  const [lyDoThuHoi, setLyDoThuHoi] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tải đề xuất rà soát quyền và lịch sử các đợt rà soát
   */
  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [dx, ls] = await Promise.all([sysApi.layDeXuatRaSoat(), sysApi.lichSuRaSoat()]);
      setProposal(dx);
      setHistory(ls);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải dữ liệu rà soát quyền.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Chọn hoặc bỏ chọn lượt gán vai trò cần thu hồi
   */
  const toggleRevoke = (id: string) => {
    setSelectedRevokeIds((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]));
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lưu kết quả đợt rà soát quyền
   */
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!ky.trim() || !ketQua.trim()) {
      setToast({ type: 'error', message: 'Vui lòng nhập kỳ rà soát và kết luận rà soát.' });
      return;
    }
    setSubmitting(true);
    try {
      await sysApi.luuRaSoat({
        ky: ky.trim(),
        ketQua: ketQua.trim(),
        danhSachGanVaiTroThuHoiIds: selectedRevokeIds,
        lyDoThuHoi: lyDoThuHoi.trim() || undefined,
      });
      setSelectedRevokeIds([]);
      setKetQua('');
      setLyDoThuHoi('');
      setToast({ type: 'success', message: 'Đã lưu biên bản rà soát quyền định kỳ.' });
      await loadData();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể lưu biên bản rà soát.' });
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingState />;
  if (error || !proposal) return <ErrorState message={error || 'Không có dữ liệu'} onRetry={() => void loadData()} />;

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Rà soát Quyền Định kỳ</h1>
          <p>Theo dõi tài khoản lâu không đăng nhập (≥ 90 ngày) và đánh dấu thu hồi vai trò khi hết nhu cầu</p>
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="grid-2">
        <section className="card">
          <div className="card-header">
            <ClipboardCheck size={18} />
            <h2>Tài khoản lâu không đăng nhập ({proposal.taiKhoanLauKhongDangNhap.length})</h2>
          </div>
          {proposal.taiKhoanLauKhongDangNhap.length === 0 ? (
            <EmptyState title="Không có tài khoản bất thường" description="Tất cả tài khoản đang hoạt động đều đăng nhập trong 90 ngày gần đây." />
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Tài khoản</th>
                    <th>Nhân viên</th>
                    <th>Đăng nhập cuối</th>
                  </tr>
                </thead>
                <tbody>
                  {proposal.taiKhoanLauKhongDangNhap.map((acc) => (
                    <tr key={acc.id}>
                      <td><code>{acc.tenDangNhap}</code></td>
                      <td>{acc.hoTen} ({acc.maNhanVien})</td>
                      <td>{acc.lanDangNhapCuoi ? new Date(acc.lanDangNhapCuoi).toLocaleDateString('vi-VN') : 'Chưa từng đăng nhập'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="card">
          <div className="card-header">
            <h2>Lập biên bản rà soát kỳ</h2>
          </div>
          <form onSubmit={(e) => void handleSubmit(e)} className="form-stack">
            <div className="form-group">
              <label className="form-label">Kỳ rà soát <span className="required">*</span></label>
              <input type="text" className="form-control" value={ky} onChange={(e) => setKy(e.target.value)} />
            </div>
            <div className="form-group">
              <label className="form-label">Kết quả rà soát <span className="required">*</span></label>
              <textarea
                className="form-control"
                rows={3}
                value={ketQua}
                placeholder="Ghi nhận kết quả kiểm tra và các quyền đã giữ lại/thu hồi..."
                onChange={(e) => setKetQua(e.target.value)}
              />
            </div>
            {selectedRevokeIds.length > 0 && (
              <div className="form-group">
                <label className="form-label">Lý do thu hồi ({selectedRevokeIds.length} vai trò đã chọn)</label>
                <input
                  type="text"
                  className="form-control"
                  value={lyDoThuHoi}
                  placeholder="Ví dụ: Hết thời gian kiêm nhiệm..."
                  onChange={(e) => setLyDoThuHoi(e.target.value)}
                />
              </div>
            )}
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Đang lưu...' : 'Chốt biên bản rà soát'}
            </button>
          </form>
        </section>
      </div>

      <section className="card">
        <div className="card-header">
          <h2>Vai trò đang gán có hiệu lực ({proposal.ganVaiTroCoQuyenNhayCam.length})</h2>
        </div>
        <div className="table-wrap matrix-scroll">
          <table className="table">
            <thead>
              <tr>
                <th>Thu hồi</th>
                <th>Tài khoản</th>
                <th>Vai trò</th>
                <th>Khoa áp dụng</th>
                <th>Thời hạn</th>
              </tr>
            </thead>
            <tbody>
              {proposal.ganVaiTroCoQuyenNhayCam.map((g) => (
                <tr key={g.id}>
                  <td>
                    <input
                      type="checkbox"
                      checked={selectedRevokeIds.includes(g.id)}
                      onChange={() => toggleRevoke(g.id)}
                    />
                  </td>
                  <td><strong>{g.hoTenNhanVien}</strong> (<code>{g.tenDangNhap}</code>)</td>
                  <td><StatusBadge label={g.tenVaiTro} tone="info" /></td>
                  <td>{g.tenKhoaApDung || 'Toàn viện'}</td>
                  <td>{g.tuNgay} → {g.denNgay || 'Không giới hạn'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section className="card">
        <div className="card-header">
          <h2>Lịch sử rà soát định kỳ</h2>
        </div>
        {history.length === 0 ? (
          <EmptyState title="Chưa có lịch sử rà soát" />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Kỳ</th>
                  <th>Người rà soát</th>
                  <th>Thời gian</th>
                  <th>Kết quả</th>
                </tr>
              </thead>
              <tbody>
                {history.map((h) => (
                  <tr key={h.id}>
                    <td><strong>{h.ky}</strong></td>
                    <td>{h.tenNguoiRaSoat}</td>
                    <td>{new Date(h.thoiGian).toLocaleString('vi-VN')}</td>
                    <td>{h.ketQua}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
