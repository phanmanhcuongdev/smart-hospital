import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Key, Monitor, ShieldCheck } from 'lucide-react';
import { useAuth } from '../../common/auth/AuthContext';
import { ConfirmModal } from '../../common/components/ConfirmModal';
import { EmptyState, ErrorState, LoadingState, StatusBadge, ToastBanner } from '../../common/components/StateViews';
import { sysApi } from './sysApi';
import { HoSoCaNhanPhanHoi } from './sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình xem tài khoản cá nhân, vai trò, phiên đang mở và đổi mật khẩu (MH-SYS-02, UC-SYS-02, 04)
 */
export function MyAccountPage() {
  const { refreshProfile } = useAuth();
  const [data, setData] = useState<HoSoCaNhanPhanHoi | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  const [matKhauCu, setMatKhauCu] = useState('');
  const [matKhauMoi, setMatKhauMoi] = useState('');
  const [xacNhanMatKhau, setXacNhanMatKhau] = useState('');
  const [changingPass, setChangingPass] = useState(false);

  const [revokeSessionId, setRevokeSessionId] = useState<string | null>(null);
  const [revoking, setRevoking] = useState(false);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tải hồ sơ tài khoản và danh sách phiên của người dùng hiện tại
   */
  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await sysApi.xemCuaToi();
      setData(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải thông tin tài khoản.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra và gửi yêu cầu đổi mật khẩu
   */
  const handleChangePassword = async (e: FormEvent) => {
    e.preventDefault();
    if (!matKhauCu || !matKhauMoi) {
      setToast({ type: 'error', message: 'Vui lòng nhập đầy đủ mật khẩu hiện tại và mật khẩu mới.' });
      return;
    }
    if (matKhauMoi !== xacNhanMatKhau) {
      setToast({ type: 'error', message: 'Mật khẩu xác nhận không khớp.' });
      return;
    }
    setChangingPass(true);
    try {
      await sysApi.doiMatKhau(matKhauCu, matKhauMoi);
      setMatKhauCu('');
      setMatKhauMoi('');
      setXacNhanMatKhau('');
      await refreshProfile();
      await loadData();
      setToast({ type: 'success', message: 'Đổi mật khẩu thành công. Các phiên đăng nhập khác đã được đăng xuất.' });
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể đổi mật khẩu.' });
    } finally {
      setChangingPass(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Hủy phiên đăng nhập đang chọn của người dùng
   */
  const handleRevokeSession = async () => {
    if (!revokeSessionId) return;
    setRevoking(true);
    try {
      await sysApi.huyPhienCuaToi(revokeSessionId);
      setRevokeSessionId(null);
      await loadData();
      setToast({ type: 'success', message: 'Đã đóng phiên đăng nhập đã chọn.' });
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể hủy phiên.' });
    } finally {
      setRevoking(false);
    }
  };

  if (loading) return <LoadingState message="Đang tải hồ sơ tài khoản..." />;
  if (error || !data) return <ErrorState message={error || 'Không có dữ liệu'} onRetry={() => void loadData()} />;

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Tài khoản & Bảo mật cá nhân</h1>
          <p>Quản lý thông tin đăng nhập, vai trò hiệu lực và các phiên đang mở</p>
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="grid-2">
        <section className="card">
          <div className="card-header">
            <ShieldCheck size={18} />
            <h2>Thông tin tài khoản</h2>
          </div>
          <dl className="info-grid">
            <dt>Họ và tên</dt>
            <dd>{data.taiKhoan.hoTen}</dd>
            <dt>Mã nhân viên</dt>
            <dd>{data.taiKhoan.maNhanVien}</dd>
            <dt>Tên đăng nhập</dt>
            <dd><code>{data.taiKhoan.tenDangNhap}</code></dd>
            <dt>Khoa / Phòng</dt>
            <dd>{data.taiKhoan.tenKhoaPhong || 'Toàn viện'}</dd>
            <dt>Trạng thái</dt>
            <dd><StatusBadge label={data.taiKhoan.trangThai} tone="success" /></dd>
            <dt>Số quyền hiệu lực</dt>
            <dd>{data.taiKhoan.quyen.length} mã quyền</dd>
          </dl>

          <h3 className="sub-heading">Vai trò được gán</h3>
          {data.vaiTroDuocGan.length === 0 ? (
            <EmptyState title="Chưa có vai trò" description="Liên hệ Quản trị hệ thống để được cấp vai trò." />
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Vai trò</th>
                    <th>Khoa áp dụng</th>
                    <th>Hiệu lực</th>
                  </tr>
                </thead>
                <tbody>
                  {data.vaiTroDuocGan.map((g) => (
                    <tr key={g.id}>
                      <td><strong>{g.tenVaiTro}</strong> ({g.maVaiTro})</td>
                      <td>{g.tenKhoaApDung || 'Toàn viện'}</td>
                      <td>{g.tuNgay} → {g.denNgay || 'Không giới hạn'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="card">
          <div className="card-header">
            <Key size={18} />
            <h2>Đổi mật khẩu</h2>
          </div>
          <form onSubmit={(e) => void handleChangePassword(e)} className="form-stack">
            <div className="form-group">
              <label className="form-label">Mật khẩu hiện tại <span className="required">*</span></label>
              <input
                type="password"
                className="form-control"
                value={matKhauCu}
                disabled={changingPass}
                onChange={(e) => setMatKhauCu(e.target.value)}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Mật khẩu mới <span className="required">*</span></label>
              <input
                type="password"
                className="form-control"
                value={matKhauMoi}
                placeholder="Ít nhất 8 ký tự gồm chữ hoa, thường, số, ký tự đặc biệt"
                disabled={changingPass}
                onChange={(e) => setMatKhauMoi(e.target.value)}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Xác nhận mật khẩu mới <span className="required">*</span></label>
              <input
                type="password"
                className="form-control"
                value={xacNhanMatKhau}
                disabled={changingPass}
                onChange={(e) => setXacNhanMatKhau(e.target.value)}
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={changingPass}>
              {changingPass ? 'Đang cập nhật...' : 'Cập nhật mật khẩu'}
            </button>
          </form>
        </section>
      </div>

      <section className="card">
        <div className="card-header">
          <Monitor size={18} />
          <h2>Lịch sử phiên đăng nhập gần đây</h2>
        </div>
        {data.phienDangNhap.length === 0 ? (
          <EmptyState title="Chưa có dữ liệu phiên" />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Bắt đầu</th>
                  <th>Hết hạn</th>
                  <th>Máy trạm</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {data.phienDangNhap.map((p) => (
                  <tr key={p.id}>
                    <td>{new Date(p.batDau).toLocaleString('vi-VN')}</td>
                    <td>{new Date(p.hetHan).toLocaleString('vi-VN')}</td>
                    <td>{p.mayTram || '—'}</td>
                    <td>
                      <StatusBadge
                        label={p.laPhienHienTai ? 'Phiên hiện tại' : p.trangThai}
                        tone={p.trangThai === 'DANG_MO' ? 'success' : 'neutral'}
                      />
                    </td>
                    <td>
                      {p.trangThai === 'DANG_MO' && !p.laPhienHienTai ? (
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => setRevokeSessionId(p.id)}
                        >
                          Đăng xuất phiên này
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
        )}
      </section>

      <ConfirmModal
        open={Boolean(revokeSessionId)}
        title="Đóng phiên đăng nhập"
        description="Bạn có chắc chắn muốn hủy phiên đăng nhập từ xa này?"
        confirmLabel="Đóng phiên"
        danger
        submitting={revoking}
        onConfirm={() => void handleRevokeSession()}
        onCancel={() => setRevokeSessionId(null)}
      />
    </div>
  );
}
