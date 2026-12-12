import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Check, Edit3, Plus, Shield, X } from 'lucide-react';
import { useAuth } from '../../common/auth/AuthContext';
import { ErrorState, LoadingState, StatusBadge, ToastBanner } from '../../common/components/StateViews';
import { PhamViQuyen } from '../../common/types/api';
import { sysApi } from './sysApi';
import { QuyenPhanHoi, VaiTroPhanHoi } from './sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình quản lý vai trò và ma trận phân quyền R/K/V/V4/T (MH-SYS-05, 06; UC-SYS-06, 07)
 */

const SCOPES: PhamViQuyen[] = ['R', 'K', 'V', 'V4', 'T'];

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình quản lý vai trò và ma trận phân quyền (UC-SYS-06, UC-SYS-07)
 */
export function RolePermissionPage() {
  const { hasPerm } = useAuth();
  const [roles, setRoles] = useState<VaiTroPhanHoi[]>([]);
  const [allPerms, setAllPerms] = useState<QuyenPhanHoi[]>([]);
  const [selectedRole, setSelectedRole] = useState<VaiTroPhanHoi | null>(null);
  const [selectedMatrix, setSelectedMatrix] = useState<Record<string, PhamViQuyen>>({});
  const [moduleFilter, setModuleFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [matrixLoading, setMatrixLoading] = useState(false);
  const [savingMatrix, setSavingMatrix] = useState(false);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Add/Edit role modal
  const [roleModalOpen, setRoleModalOpen] = useState(false);
  const [editingRoleId, setEditingRoleId] = useState<string | undefined>(undefined);
  const [editingRolePhienBan, setEditingRolePhienBan] = useState<number | undefined>(undefined);
  const [maVaiTro, setMaVaiTro] = useState('');
  const [tenVaiTro, setTenVaiTro] = useState('');
  const [roleModule, setRoleModule] = useState('SYS');
  const [dangDung, setDangDung] = useState(true);
  const [savingRole, setSavingRole] = useState(false);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tải danh sách vai trò và danh mục quyền ban đầu
   */
  const loadBase = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [rList, pList] = await Promise.all([sysApi.danhSachVaiTro(), sysApi.danhSachQuyen()]);
      setRoles(rList);
      setAllPerms(pList);
      if (rList.length > 0) {
        setSelectedRole((prev) => prev ?? rList[0]);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh mục vai trò và quyền.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadBase();
  }, [loadBase]);

  useEffect(() => {
    if (!selectedRole || !hasPerm('SYS-07')) return;
    setMatrixLoading(true);
    sysApi
      .xemQuyenCuaVaiTro(selectedRole.id)
      .then((list) => {
        const next: Record<string, PhamViQuyen> = {};
        for (const item of list) {
          next[item.quyenId] = item.phamVi;
        }
        setSelectedMatrix(next);
      })
      .catch((err) => {
        setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể tải ma trận quyền.' });
      })
      .finally(() => setMatrixLoading(false));
  }, [selectedRole, hasPerm]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Mở hộp thoại tạo mới hoặc sửa vai trò
   */
  const openRoleModal = (role?: VaiTroPhanHoi) => {
    if (role) {
      setEditingRoleId(role.id);
      setEditingRolePhienBan(role.phienBan);
      setMaVaiTro(role.maVaiTro);
      setTenVaiTro(role.tenVaiTro);
      setRoleModule(role.module || '');
      setDangDung(role.dangDung);
    } else {
      setEditingRoleId(undefined);
      setEditingRolePhienBan(undefined);
      setMaVaiTro('ROLE_');
      setTenVaiTro('');
      setRoleModule('SYS');
      setDangDung(true);
    }
    setRoleModalOpen(true);
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra và lưu thông tin vai trò
   */
  const handleSaveRole = async (e: FormEvent) => {
    e.preventDefault();
    if (!maVaiTro.trim() || !tenVaiTro.trim()) return;
    setSavingRole(true);
    try {
      const saved = await sysApi.luuVaiTro({
        id: editingRoleId,
        maVaiTro: maVaiTro.trim(),
        tenVaiTro: tenVaiTro.trim(),
        module: roleModule.trim() || undefined,
        dangDung,
        phienBan: editingRolePhienBan,
      });
      setRoleModalOpen(false);
      setToast({ type: 'success', message: 'Lưu vai trò thành công.' });
      const rList = await sysApi.danhSachVaiTro();
      setRoles(rList);
      setSelectedRole(saved);
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể lưu vai trò.' });
    } finally {
      setSavingRole(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Bật hoặc tắt một quyền trong ma trận của vai trò đang chọn
   */
  const togglePermission = (quyenId: string, checked: boolean) => {
    setSelectedMatrix((prev) => {
      const next = { ...prev };
      if (checked) {
        next[quyenId] = next[quyenId] ?? 'K';
      } else {
        delete next[quyenId];
      }
      return next;
    });
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lưu ma trận quyền của vai trò đang chọn
   */
  const handleSaveMatrix = async () => {
    if (!selectedRole) return;
    setSavingMatrix(true);
    try {
      const payload = Object.entries(selectedMatrix).map(([tblQuyenId, phamVi]) => ({
        tblQuyenId,
        phamVi,
      }));
      await sysApi.phanQuyen(selectedRole.id, payload);
      setToast({ type: 'success', message: `Đã cập nhật ma trận quyền cho ${selectedRole.tenVaiTro}.` });
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể lưu ma trận quyền.' });
    } finally {
      setSavingMatrix(false);
    }
  };

  if (loading) return <LoadingState />;
  if (error) return <ErrorState message={error} onRetry={() => void loadBase()} />;

  const modules = ['ALL', ...Array.from(new Set(allPerms.map((p) => p.module)))];
  const visiblePerms = allPerms.filter((p) => moduleFilter === 'ALL' || p.module === moduleFilter);

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Vai trò & Ma trận Phân quyền</h1>
          <p>Quản lý vai trò RBAC và lưới quyền × phạm vi R / K / V / V4 / T (quy tắc PQ-04 tách biệt QTHT)</p>
        </div>
        {hasPerm('SYS-06') && (
          <button type="button" className="btn btn-primary" onClick={() => openRoleModal()}>
            <Plus size={16} />
            <span>Thêm vai trò</span>
          </button>
        )}
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="split-layout">
        <section className="card">
          <div className="card-header">
            <Shield size={18} />
            <h2>Danh sách vai trò ({roles.length})</h2>
          </div>
          <div className="role-list">
            {roles.map((role) => (
              <div
                key={role.id}
                className={`role-item ${selectedRole?.id === role.id ? 'selected' : ''}`}
                onClick={() => setSelectedRole(role)}
              >
                <div>
                  <strong>{role.tenVaiTro}</strong>
                  <div className="muted-text">
                    <code>{role.maVaiTro}</code> · {role.soTaiKhoanDangGan} tài khoản
                  </div>
                </div>
                <div className="row-actions">
                  <StatusBadge label={role.dangDung ? 'Đang dùng' : 'Ngừng'} tone={role.dangDung ? 'success' : 'neutral'} />
                  {hasPerm('SYS-06') && (
                    <button
                      type="button"
                      className="icon-btn"
                      aria-label={`Sửa ${role.tenVaiTro}`}
                      onClick={(e) => {
                        e.stopPropagation();
                        openRoleModal(role);
                      }}
                    >
                      <Edit3 size={15} />
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        </section>

        <section className="card">
          <div className="card-header spread">
            <div>
              <h2>Phân quyền: {selectedRole ? `${selectedRole.tenVaiTro} (${selectedRole.maVaiTro})` : 'Chọn vai trò'}</h2>
              {selectedRole?.maVaiTro === 'ROLE_QTHT' && (
                <p className="muted-text">Quy tắc PQ-04: ROLE_QTHT chỉ được cấp các quyền thuộc module SYS.</p>
              )}
            </div>
            <div className="row-actions">
              <select
                className="form-control form-control-sm"
                value={moduleFilter}
                onChange={(e) => setModuleFilter(e.target.value)}
              >
                {modules.map((m) => (
                  <option key={m} value={m}>
                    {m === 'ALL' ? 'Tất cả module' : `Module ${m}`}
                  </option>
                ))}
              </select>
              {hasPerm('SYS-07') && selectedRole && (
                <button
                  type="button"
                  className="btn btn-primary btn-sm"
                  disabled={savingMatrix || matrixLoading}
                  onClick={() => void handleSaveMatrix()}
                >
                  <Check size={15} />
                  <span>{savingMatrix ? 'Đang lưu...' : 'Lưu phân quyền'}</span>
                </button>
              )}
            </div>
          </div>

          {!hasPerm('SYS-07') ? (
            <p className="muted-text">Bạn không có quyền SYS-07 để chỉnh sửa ma trận phân quyền.</p>
          ) : matrixLoading ? (
            <LoadingState />
          ) : (
            <div className="table-wrap matrix-scroll">
              <table className="table">
                <thead>
                  <tr>
                    <th>Chọn</th>
                    <th>Mã quyền</th>
                    <th>Tên chức năng</th>
                    <th>Module</th>
                    <th>Phạm vi (R/K/V/V4/T)</th>
                  </tr>
                </thead>
                <tbody>
                  {visiblePerms.map((perm) => {
                    const checked = Boolean(selectedMatrix[perm.id]);
                    return (
                      <tr key={perm.id}>
                        <td>
                          <input
                            type="checkbox"
                            checked={checked}
                            onChange={(e) => togglePermission(perm.id, e.target.checked)}
                          />
                        </td>
                        <td>
                          <code>{perm.maQuyen}</code>{' '}
                          {perm.nhayCam && <StatusBadge label="Nhạy cảm" tone="warning" />}
                        </td>
                        <td>{perm.tenQuyen}</td>
                        <td><StatusBadge label={perm.module} tone="neutral" /></td>
                        <td>
                          <select
                            className="form-control form-control-sm"
                            disabled={!checked}
                            value={selectedMatrix[perm.id] ?? 'K'}
                            onChange={(e) =>
                              setSelectedMatrix((prev) => ({
                                ...prev,
                                [perm.id]: e.target.value as PhamViQuyen,
                              }))
                            }
                          >
                            {SCOPES.map((s) => (
                              <option key={s} value={s}>
                                {s}
                              </option>
                            ))}
                          </select>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>

      {roleModalOpen && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card modal-sm">
            <div className="modal-header">
              <h3>{editingRoleId ? 'Cập nhật vai trò' : 'Thêm vai trò mới'}</h3>
              <button type="button" className="icon-btn" onClick={() => setRoleModalOpen(false)} aria-label="Đóng">
                <X size={18} />
              </button>
            </div>
            <form onSubmit={(e) => void handleSaveRole(e)}>
              <div className="modal-body form-stack">
                <div className="form-group">
                  <label className="form-label">Mã vai trò <span className="required">*</span></label>
                  <input
                    type="text"
                    className="form-control"
                    value={maVaiTro}
                    disabled={savingRole}
                    onChange={(e) => setMaVaiTro(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Tên vai trò <span className="required">*</span></label>
                  <input
                    type="text"
                    className="form-control"
                    value={tenVaiTro}
                    disabled={savingRole}
                    onChange={(e) => setTenVaiTro(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Module mặc định</label>
                  <input
                    type="text"
                    className="form-control"
                    value={roleModule}
                    disabled={savingRole}
                    onChange={(e) => setRoleModule(e.target.value)}
                  />
                </div>
                <label className="checkbox-inline">
                  <input
                    type="checkbox"
                    checked={dangDung}
                    onChange={(e) => setDangDung(e.target.checked)}
                  />
                  <span>Đang sử dụng</span>
                </label>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setRoleModalOpen(false)}>
                  Hủy
                </button>
                <button type="submit" className="btn btn-primary" disabled={savingRole}>
                  {savingRole ? 'Đang lưu...' : 'Lưu vai trò'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
