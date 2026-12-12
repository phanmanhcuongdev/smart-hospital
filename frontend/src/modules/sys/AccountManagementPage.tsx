import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Lock, Plus, Search, ShieldPlus, Unlock, X } from 'lucide-react';
import { useAuth } from '../../common/auth/AuthContext';
import { ConfirmModal } from '../../common/components/ConfirmModal';
import { SearchableAutocomplete } from '../../common/components/SearchableAutocomplete';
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
import {
  GanVaiTroPhanHoi,
  KhoaPhongTraCuuPhanHoi,
  NhanVienChuaTaiKhoanPhanHoi,
  TaiKhoanPhanHoi,
  TrangThaiTaiKhoan,
  VaiTroPhanHoi,
} from './sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình quản lý tài khoản, tạo tài khoản từ HR, khóa/mở và gán vai trò theo khoa (MH-SYS-04, 07; UC-SYS-05, 08, 11)
 */
export function AccountManagementPage() {
  const { hasPerm } = useAuth();
  const [tuKhoa, setTuKhoa] = useState('');
  const [trangThai, setTrangThai] = useState<TrangThaiTaiKhoan | ''>('');
  const [trang, setTrang] = useState(0);
  const [data, setData] = useState<TrangPhanHoi<TaiKhoanPhanHoi> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Create account modal
  const [createOpen, setCreateOpen] = useState(false);
  const [selectedEmp, setSelectedEmp] = useState<NhanVienChuaTaiKhoanPhanHoi | null>(null);
  const [newUsername, setNewUsername] = useState('');
  const [tempPassword, setTempPassword] = useState('');
  const [creating, setCreating] = useState(false);

  // Lock/Unlock confirm modal
  const [lockTarget, setLockTarget] = useState<{ acc: TaiKhoanPhanHoi; lock: boolean } | null>(null);
  const [locking, setLocking] = useState(false);

  // Role grant modal (UC-SYS-08)
  const [grantAcc, setGrantAcc] = useState<TaiKhoanPhanHoi | null>(null);
  const [grants, setGrants] = useState<GanVaiTroPhanHoi[]>([]);
  const [roles, setRoles] = useState<VaiTroPhanHoi[]>([]);
  const [grantsLoading, setGrantsLoading] = useState(false);
  const [selectedRoleId, setSelectedRoleId] = useState('');
  const [selectedKhoa, setSelectedKhoa] = useState<KhoaPhongTraCuuPhanHoi | null>(null);
  const [tuNgay, setTuNgay] = useState(() => new Date().toISOString().slice(0, 10));
  const [denNgay, setDenNgay] = useState('');
  const [granting, setGranting] = useState(false);
  const [revokeTarget, setRevokeTarget] = useState<GanVaiTroPhanHoi | null>(null);
  const [revoking, setRevoking] = useState(false);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tải danh sách tài khoản theo bộ lọc và trang hiện tại
   */
  const loadAccounts = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await sysApi.danhSachTaiKhoan({ tuKhoa, trangThai, trang, kichThuoc: 10 });
      setData(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh sách tài khoản.');
    } finally {
      setLoading(false);
    }
  }, [tuKhoa, trangThai, trang]);

  useEffect(() => {
    const t = window.setTimeout(() => void loadAccounts(), 220);
    return () => window.clearTimeout(t);
  }, [loadAccounts]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tìm nhân viên chưa có tài khoản cho ô gợi ý khi tạo tài khoản
   */
  const searchUnassignedEmp = useCallback(async (kw: string) => {
    const res = await sysApi.timNhanVienChuaCoTaiKhoan(kw, 0, 10);
    return res.danhSach;
  }, []);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tìm khoa phòng cho ô gợi ý khi gán vai trò
   */
  const searchKhoaPhong = useCallback(async (kw: string) => {
    const res = await sysApi.traCuuKhoaPhong(kw, 0, 10);
    return res.danhSach;
  }, []);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra dữ liệu và gửi yêu cầu tạo tài khoản từ hồ sơ nhân viên
   */
  const handleCreateAccount = async (e: FormEvent) => {
    e.preventDefault();
    if (!selectedEmp || !newUsername.trim() || !tempPassword) {
      setToast({ type: 'error', message: 'Vui lòng chọn nhân viên và nhập đủ tên đăng nhập, mật khẩu khởi tạo.' });
      return;
    }
    setCreating(true);
    try {
      await sysApi.taoTaiKhoan({
        tblNhanVienId: selectedEmp.id,
        tenDangNhap: newUsername.trim(),
        matKhauTam: tempPassword,
      });
      setCreateOpen(false);
      setSelectedEmp(null);
      setNewUsername('');
      setTempPassword('');
      setToast({ type: 'success', message: 'Tạo tài khoản thành công. Người dùng sẽ phải đổi mật khẩu khi đăng nhập lần đầu.' });
      await loadAccounts();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể tạo tài khoản.' });
    } finally {
      setCreating(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gửi yêu cầu khóa hoặc mở khóa tài khoản sau khi người dùng xác nhận lý do
   */
  const handleLockConfirm = async (reason: string) => {
    if (!lockTarget) return;
    setLocking(true);
    try {
      await sysApi.khoaHoacMoTaiKhoan(lockTarget.acc.id, lockTarget.lock, reason);
      setLockTarget(null);
      setToast({
        type: 'success',
        message: lockTarget.lock
          ? 'Đã khóa tài khoản và hủy ngay các phiên đang mở.'
          : 'Đã mở khóa tài khoản thành công.',
      });
      await loadAccounts();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Thao tác thất bại.' });
    } finally {
      setLocking(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Mở hộp thoại gán vai trò và nạp các lượt gán hiện có của tài khoản
   */
  const openGrantModal = async (acc: TaiKhoanPhanHoi) => {
    setGrantAcc(acc);
    setGrantsLoading(true);
    try {
      const [gList, rList] = await Promise.all([
        sysApi.danhSachVaiTroCuaTaiKhoan(acc.id),
        sysApi.danhSachVaiTro(),
      ]);
      setGrants(gList);
      setRoles(rList.filter((r) => r.dangDung));
      if (rList.length > 0) setSelectedRoleId(rList[0].id);
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể tải vai trò tài khoản.' });
      setGrantAcc(null);
    } finally {
      setGrantsLoading(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gửi yêu cầu gán vai trò cho tài khoản đang chọn
   */
  const handleGrantRole = async (e: FormEvent) => {
    e.preventDefault();
    if (!grantAcc || !selectedRoleId || !tuNgay) return;
    setGranting(true);
    try {
      await sysApi.ganVaiTro(grantAcc.id, {
        tblVaiTroId: selectedRoleId,
        khoaApDungId: selectedKhoa?.id ?? null,
        tuNgay,
        denNgay: denNgay || null,
      });
      const updated = await sysApi.danhSachVaiTroCuaTaiKhoan(grantAcc.id);
      setGrants(updated);
      setSelectedKhoa(null);
      setDenNgay('');
      setToast({ type: 'success', message: 'Gán vai trò cho tài khoản thành công.' });
      await loadAccounts();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể gán vai trò.' });
    } finally {
      setGranting(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gửi yêu cầu thu hồi lượt gán vai trò kèm lý do
   */
  const handleRevokeGrant = async (reason: string) => {
    if (!revokeTarget || !grantAcc) return;
    setRevoking(true);
    try {
      await sysApi.thuHoiVaiTro(revokeTarget.id, reason);
      setRevokeTarget(null);
      const updated = await sysApi.danhSachVaiTroCuaTaiKhoan(grantAcc.id);
      setGrants(updated);
      setToast({ type: 'success', message: 'Đã thu hồi vai trò và hủy phiên đăng nhập của tài khoản.' });
      await loadAccounts();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể thu hồi vai trò.' });
    } finally {
      setRevoking(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Chọn màu nhãn theo trạng thái tài khoản
   */
  const statusTone = (st: TrangThaiTaiKhoan) =>
    st === 'HOAT_DONG' ? 'success' : st === 'KHOA_TAM' ? 'warning' : 'danger';

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Quản lý Tài khoản & Gán Vai trò</h1>
          <p>Tạo tài khoản gắn 1-1 hồ sơ HR, khóa/mở phiên và phân công vai trò theo khoa</p>
        </div>
        {hasPerm('SYS-05') && (
          <button type="button" className="btn btn-primary" onClick={() => setCreateOpen(true)}>
            <Plus size={16} />
            <span>Tạo tài khoản từ HR</span>
          </button>
        )}
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="card">
        <div className="toolbar">
          <div className="input-icon-wrap toolbar-search">
            <Search size={16} className="input-icon" />
            <input
              type="text"
              className="form-control input-with-icon"
              placeholder="Tìm tên đăng nhập hoặc họ tên nhân viên..."
              value={tuKhoa}
              onChange={(e) => {
                setTuKhoa(e.target.value);
                setTrang(0);
              }}
            />
          </div>
          <select
            className="form-control toolbar-select"
            value={trangThai}
            onChange={(e) => {
              setTrangThai(e.target.value as TrangThaiTaiKhoan | '');
              setTrang(0);
            }}
          >
            <option value="">Tất cả trạng thái</option>
            <option value="HOAT_DONG">Hoạt động</option>
            <option value="KHOA_TAM">Khóa tạm</option>
            <option value="DA_KHOA">Đã khóa</option>
          </select>
        </div>

        {loading && <LoadingState />}
        {!loading && error && <ErrorState message={error} onRetry={() => void loadAccounts()} />}
        {!loading && !error && data && data.danhSach.length === 0 && <EmptyState />}
        {!loading && !error && data && data.danhSach.length > 0 && (
          <>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Tài khoản</th>
                    <th>Nhân viên</th>
                    <th>Khoa / Phòng</th>
                    <th>Vai trò hiệu lực</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.danhSach.map((acc) => (
                    <tr key={acc.id}>
                      <td><code>{acc.tenDangNhap}</code></td>
                      <td>
                        <div><strong>{acc.hoTen}</strong></div>
                        <div className="muted-text">{acc.maNhanVien}</div>
                      </td>
                      <td>{acc.tenKhoaPhong || '—'}</td>
                      <td>
                        <div className="role-chips">
                          {acc.vaiTro.length === 0 ? '—' : acc.vaiTro.map((r) => <StatusBadge key={r} label={r.replace('ROLE_', '')} tone="info" />)}
                        </div>
                      </td>
                      <td>
                        <StatusBadge label={acc.trangThai} tone={statusTone(acc.trangThai)} />
                        {acc.lyDoKhoa && <div className="muted-text mt-1">{acc.lyDoKhoa}</div>}
                      </td>
                      <td>
                        <div className="row-actions">
                          {hasPerm('SYS-08') && (
                            <button type="button" className="btn btn-secondary btn-sm" onClick={() => void openGrantModal(acc)}>
                              <ShieldPlus size={14} />
                              <span>Vai trò</span>
                            </button>
                          )}
                          {hasPerm('SYS-11') && (
                            <button
                              type="button"
                              className={`btn btn-sm ${acc.trangThai === 'DA_KHOA' ? 'btn-secondary' : 'btn-danger'}`}
                              onClick={() => setLockTarget({ acc, lock: acc.trangThai !== 'DA_KHOA' })}
                            >
                              {acc.trangThai === 'DA_KHOA' ? <Unlock size={14} /> : <Lock size={14} />}
                              <span>{acc.trangThai === 'DA_KHOA' ? 'Mở khóa' : 'Khóa'}</span>
                            </button>
                          )}
                        </div>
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

      {createOpen && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Tạo tài khoản từ hồ sơ nhân sự (UC-SYS-05)</h3>
              <button type="button" className="icon-btn" onClick={() => setCreateOpen(false)} aria-label="Đóng">
                <X size={18} />
              </button>
            </div>
            <form onSubmit={(e) => void handleCreateAccount(e)}>
              <div className="modal-body form-stack">
                <SearchableAutocomplete
                  label="Nhân viên đang làm việc chưa có tài khoản"
                  required
                  value={selectedEmp}
                  onChange={(emp) => {
                    setSelectedEmp(emp);
                    if (emp && !newUsername) {
                      setNewUsername(emp.maNhanVien.toLowerCase());
                    }
                  }}
                  onSearch={searchUnassignedEmp}
                  getKey={(e) => e.id}
                  getLabel={(e) => `${e.maNhanVien} — ${e.hoTen} (${e.tenKhoaPhong || 'N/A'})`}
                  renderOption={(e) => (
                    <div>
                      <strong>{e.hoTen}</strong> <span className="muted-text">({e.maNhanVien})</span>
                      <div className="muted-text">
                        {e.tenKhoaPhong || 'Chưa gắn khoa'} · {e.tenViTriViecLam || '—'} · {e.email || 'Chưa có email'}
                      </div>
                    </div>
                  )}
                />
                <div className="form-group">
                  <label className="form-label">Tên đăng nhập <span className="required">*</span></label>
                  <input
                    type="text"
                    className="form-control"
                    value={newUsername}
                    disabled={creating}
                    onChange={(e) => setNewUsername(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Mật khẩu tạm (bắt buộc đổi khi đăng nhập lần đầu) <span className="required">*</span></label>
                  <input
                    type="password"
                    className="form-control"
                    value={tempPassword}
                    disabled={creating}
                    placeholder="Ít nhất 8 ký tự gồm hoa, thường, số, ký tự đặc biệt"
                    onChange={(e) => setTempPassword(e.target.value)}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setCreateOpen(false)} disabled={creating}>
                  Hủy
                </button>
                <button type="submit" className="btn btn-primary" disabled={creating}>
                  {creating ? 'Đang tạo...' : 'Tạo tài khoản'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {grantAcc && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card modal-lg">
            <div className="modal-header">
              <h3>Gán & Thu hồi vai trò — {grantAcc.hoTen} ({grantAcc.tenDangNhap})</h3>
              <button type="button" className="icon-btn" onClick={() => setGrantAcc(null)} aria-label="Đóng">
                <X size={18} />
              </button>
            </div>
            <div className="modal-body page-stack">
              {grantsLoading ? (
                <LoadingState />
              ) : (
                <>
                  <form onSubmit={(e) => void handleGrantRole(e)} className="card-subtle form-grid">
                    <div className="form-group">
                      <label className="form-label">Vai trò <span className="required">*</span></label>
                      <select
                        className="form-control"
                        value={selectedRoleId}
                        onChange={(e) => setSelectedRoleId(e.target.value)}
                      >
                        {roles.map((r) => (
                          <option key={r.id} value={r.id}>
                            {r.tenVaiTro} ({r.maVaiTro})
                          </option>
                        ))}
                      </select>
                    </div>
                    <SearchableAutocomplete
                      label="Khoa áp dụng (để trống = Toàn viện)"
                      value={selectedKhoa}
                      onChange={setSelectedKhoa}
                      onSearch={searchKhoaPhong}
                      getKey={(k) => k.id}
                      getLabel={(k) => `${k.maKhoa} — ${k.tenKhoa}`}
                      renderOption={(k) => (
                        <div>
                          <strong>{k.tenKhoa}</strong> <span className="muted-text">({k.maKhoa} · {k.loaiKhoa})</span>
                        </div>
                      )}
                    />
                    <div className="form-group">
                      <label className="form-label">Từ ngày <span className="required">*</span></label>
                      <input type="date" className="form-control" value={tuNgay} onChange={(e) => setTuNgay(e.target.value)} />
                    </div>
                    <div className="form-group">
                      <label className="form-label">Đến ngày</label>
                      <input type="date" className="form-control" value={denNgay} onChange={(e) => setDenNgay(e.target.value)} />
                    </div>
                    <div className="form-actions-end">
                      <button type="submit" className="btn btn-primary" disabled={granting}>
                        {granting ? 'Đang gán...' : 'Gán vai trò'}
                      </button>
                    </div>
                  </form>

                  <div className="table-wrap">
                    <table className="table">
                      <thead>
                        <tr>
                          <th>Vai trò</th>
                          <th>Khoa áp dụng</th>
                          <th>Thời hạn</th>
                          <th>Trạng thái</th>
                          <th>Thao tác</th>
                        </tr>
                      </thead>
                      <tbody>
                        {grants.map((g) => (
                          <tr key={g.id}>
                            <td><strong>{g.tenVaiTro}</strong> ({g.maVaiTro})</td>
                            <td>{g.tenKhoaApDung || 'Toàn viện'}</td>
                            <td>{g.tuNgay} → {g.denNgay || 'Không giới hạn'}</td>
                            <td>
                              <StatusBadge label={g.trangThai} tone={g.trangThai === 'HIEU_LUC' ? 'success' : 'neutral'} />
                              {g.lyDoThuHoi && <div className="muted-text">{g.lyDoThuHoi}</div>}
                            </td>
                            <td>
                              {g.trangThai === 'HIEU_LUC' ? (
                                <button
                                  type="button"
                                  className="btn btn-danger btn-sm"
                                  onClick={() => setRevokeTarget(g)}
                                >
                                  Thu hồi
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
                </>
              )}
            </div>
          </div>
        </div>
      )}

      <ConfirmModal
        open={Boolean(lockTarget)}
        title={lockTarget?.lock ? 'Khóa tài khoản người dùng' : 'Mở khóa tài khoản'}
        description={
          lockTarget?.lock
            ? `Khóa tài khoản ${lockTarget.acc.tenDangNhap} sẽ lập tức hủy toàn bộ phiên đang đăng nhập.`
            : `Mở khóa tài khoản ${lockTarget?.acc.tenDangNhap} để cho phép đăng nhập lại.`
        }
        confirmLabel={lockTarget?.lock ? 'Khóa tài khoản' : 'Mở khóa'}
        danger={Boolean(lockTarget?.lock)}
        requireReason
        reasonLabel="Lý do thực hiện"
        submitting={locking}
        onConfirm={(reason) => void handleLockConfirm(reason)}
        onCancel={() => setLockTarget(null)}
      />

      <ConfirmModal
        open={Boolean(revokeTarget)}
        title="Thu hồi vai trò"
        description={`Thu hồi vai trò ${revokeTarget?.tenVaiTro} của ${revokeTarget?.tenDangNhap} sẽ hủy phiên đăng nhập hiện tại.`}
        confirmLabel="Thu hồi"
        danger
        requireReason
        reasonLabel="Lý do thu hồi"
        submitting={revoking}
        onConfirm={(reason) => void handleRevokeGrant(reason)}
        onCancel={() => setRevokeTarget(null)}
      />
    </div>
  );
}
