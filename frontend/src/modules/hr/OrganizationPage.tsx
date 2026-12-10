import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Building2, Edit3, Plus, PowerOff, Search, X } from 'lucide-react';
import { useAuth } from '../../common/auth/AuthContext';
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
import { hrApi } from './hrApi';
import { KhoaPhongPhanHoi, LoaiKhoa, ViTriViecLamPhanHoi } from './hrTypes';

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Màn hình quản lý khoa phòng (thêm, sửa, ngừng hoạt động) và vị trí việc làm (MH-HR-05, 06; UC-HR-07..09)
 */
export function OrganizationPage() {
  const { hasPerm } = useAuth();
  const [tab, setTab] = useState<'khoa' | 'vitri'>('khoa');
  const [tuKhoa, setTuKhoa] = useState('');
  const [trang, setTrang] = useState(0);
  const [khoaData, setKhoaData] = useState<TrangPhanHoi<KhoaPhongPhanHoi> | null>(null);
  const [viTriData, setViTriData] = useState<TrangPhanHoi<ViTriViecLamPhanHoi> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Khoa modal
  const [khoaModal, setKhoaModal] = useState(false);
  const [editKhoaId, setEditKhoaId] = useState<string | undefined>(undefined);
  const [editKhoaPhienBan, setEditKhoaPhienBan] = useState<number | undefined>(undefined);
  const [maKhoa, setMaKhoa] = useState('');
  const [tenKhoa, setTenKhoa] = useState('');
  const [loaiKhoa, setLoaiKhoa] = useState<LoaiKhoa>('LAM_SANG');
  const [stopKhoaTarget, setStopKhoaTarget] = useState<KhoaPhongPhanHoi | null>(null);

  // Vi tri modal
  const [vtModal, setVtModal] = useState(false);
  const [editVtId, setEditVtId] = useState<string | undefined>(undefined);
  const [editVtPhienBan, setEditVtPhienBan] = useState<number | undefined>(undefined);
  const [maViTri, setMaViTri] = useState('');
  const [tenViTri, setTenViTri] = useState('');
  const [canGiayPhep, setCanGiayPhep] = useState(false);
  const [dangDung, setDangDung] = useState(true);
  const [vaiTroMacDinh, setVaiTroMacDinh] = useState('');
  const [saving, setSaving] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      if (tab === 'khoa') {
        setKhoaData(await hrApi.danhSachKhoaPhong({ tuKhoa, trang, kichThuoc: 12 }));
      } else {
        setViTriData(await hrApi.danhSachViTri({ tuKhoa, trang, kichThuoc: 12 }));
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải dữ liệu tổ chức.');
    } finally {
      setLoading(false);
    }
  }, [tab, tuKhoa, trang]);

  useEffect(() => {
    const t = window.setTimeout(() => void loadData(), 200);
    return () => window.clearTimeout(t);
  }, [loadData]);

  const handleSaveKhoa = async (e: FormEvent) => {
    e.preventDefault();
    if (!maKhoa.trim() || !tenKhoa.trim()) return;
    setSaving(true);
    try {
      await hrApi.luuKhoaPhong({
        id: editKhoaId,
        maKhoa: maKhoa.trim(),
        tenKhoa: tenKhoa.trim(),
        loaiKhoa,
        phienBan: editKhoaPhienBan,
      });
      setKhoaModal(false);
      setToast({ type: 'success', message: 'Lưu thông tin khoa phòng thành công.' });
      await loadData();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể lưu khoa phòng.' });
    } finally {
      setSaving(false);
    }
  };

  const handleStopKhoa = async () => {
    if (!stopKhoaTarget) return;
    setSaving(true);
    try {
      await hrApi.ngungKhoaPhong(stopKhoaTarget.id);
      setStopKhoaTarget(null);
      setToast({ type: 'success', message: 'Đã ngừng hoạt động khoa phòng.' });
      await loadData();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể ngừng hoạt động khoa phòng.' });
      setStopKhoaTarget(null);
    } finally {
      setSaving(false);
    }
  };

  const handleSaveViTri = async (e: FormEvent) => {
    e.preventDefault();
    if (!maViTri.trim() || !tenViTri.trim()) return;
    setSaving(true);
    try {
      await hrApi.luuViTri({
        id: editVtId,
        maViTri: maViTri.trim(),
        tenViTri: tenViTri.trim(),
        canGiayPhep,
        dangDung,
        vaiTroMacDinh: vaiTroMacDinh.trim() || undefined,
        phienBan: editVtPhienBan,
      });
      setVtModal(false);
      setToast({ type: 'success', message: 'Lưu vị trí việc làm thành công.' });
      await loadData();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể lưu vị trí việc làm.' });
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Cơ cấu Tổ chức & Vị trí Việc làm</h1>
          <p>Quản lý khoa phòng dùng chung cho HR, SYS, EMR và vị trí việc làm gắn cờ giấy phép hành nghề</p>
        </div>
        <div className="row-actions">
          {tab === 'khoa' && hasPerm('HR-07') && (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => {
                setEditKhoaId(undefined);
                setEditKhoaPhienBan(undefined);
                setMaKhoa('');
                setTenKhoa('');
                setLoaiKhoa('LAM_SANG');
                setKhoaModal(true);
              }}
            >
              <Plus size={16} />
              <span>Thêm khoa phòng</span>
            </button>
          )}
          {tab === 'vitri' && hasPerm('HR-09') && (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => {
                setEditVtId(undefined);
                setEditVtPhienBan(undefined);
                setMaViTri('');
                setTenViTri('');
                setCanGiayPhep(false);
                setDangDung(true);
                setVaiTroMacDinh('');
                setVtModal(true);
              }}
            >
              <Plus size={16} />
              <span>Thêm vị trí</span>
            </button>
          )}
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="row-actions">
        <button
          type="button"
          className={`btn ${tab === 'khoa' ? 'btn-primary' : 'btn-secondary'}`}
          onClick={() => {
            setTab('khoa');
            setTrang(0);
          }}
        >
          <Building2 size={16} />
          <span>Khoa / Phòng</span>
        </button>
        <button
          type="button"
          className={`btn ${tab === 'vitri' ? 'btn-primary' : 'btn-secondary'}`}
          onClick={() => {
            setTab('vitri');
            setTrang(0);
          }}
        >
          <span>Vị trí việc làm</span>
        </button>
      </div>

      <div className="card">
        <div className="toolbar">
          <div className="input-icon-wrap toolbar-search">
            <Search size={16} className="input-icon" />
            <input
              type="text"
              className="form-control input-with-icon"
              placeholder="Tìm theo mã hoặc tên..."
              value={tuKhoa}
              onChange={(e) => {
                setTuKhoa(e.target.value);
                setTrang(0);
              }}
            />
          </div>
        </div>

        {loading && <LoadingState />}
        {!loading && error && <ErrorState message={error} onRetry={() => void loadData()} />}

        {!loading && !error && tab === 'khoa' && khoaData && (
          khoaData.danhSach.length === 0 ? (
            <EmptyState />
          ) : (
            <>
              <div className="table-wrap">
                <table className="table">
                  <thead>
                    <tr>
                      <th>Mã khoa</th>
                      <th>Tên khoa / phòng</th>
                      <th>Loại khoa</th>
                      <th>Nhân sự đang làm</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {khoaData.danhSach.map((kp) => (
                      <tr key={kp.id}>
                        <td><code>{kp.maKhoa}</code></td>
                        <td><strong>{kp.tenKhoa}</strong></td>
                        <td><StatusBadge label={kp.loaiKhoa} tone="info" /></td>
                        <td>{kp.soNhanVienDangLam}</td>
                        <td>
                          <StatusBadge
                            label={kp.dangHoatDong ? 'Hoạt động' : 'Đã ngừng'}
                            tone={kp.dangHoatDong ? 'success' : 'neutral'}
                          />
                        </td>
                        <td>
                          <div className="row-actions">
                            {hasPerm('HR-07') && (
                              <button
                                type="button"
                                className="btn btn-ghost btn-sm"
                                onClick={() => {
                                  setEditKhoaId(kp.id);
                                  setEditKhoaPhienBan(kp.phienBan);
                                  setMaKhoa(kp.maKhoa);
                                  setTenKhoa(kp.tenKhoa);
                                  setLoaiKhoa(kp.loaiKhoa);
                                  setKhoaModal(true);
                                }}
                              >
                                <Edit3 size={14} />
                              </button>
                            )}
                            {hasPerm('HR-08') && kp.dangHoatDong && (
                              <button
                                type="button"
                                className="btn btn-danger btn-sm"
                                onClick={() => setStopKhoaTarget(kp)}
                              >
                                <PowerOff size={14} />
                                <span>Ngừng</span>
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
                trang={khoaData.trang}
                tongSoTrang={khoaData.tongSoTrang}
                tongSoPhanTu={khoaData.tongSoPhanTu}
                onPageChange={setTrang}
              />
            </>
          )
        )}

        {!loading && !error && tab === 'vitri' && viTriData && (
          viTriData.danhSach.length === 0 ? (
            <EmptyState />
          ) : (
            <>
              <div className="table-wrap">
                <table className="table">
                  <thead>
                    <tr>
                      <th>Mã vị trí</th>
                      <th>Tên vị trí việc làm</th>
                      <th>Cần giấy phép</th>
                      <th>Vai trò mặc định</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {viTriData.danhSach.map((vt) => (
                      <tr key={vt.id}>
                        <td><code>{vt.maViTri}</code></td>
                        <td><strong>{vt.tenViTri}</strong></td>
                        <td>
                          <StatusBadge
                            label={vt.canGiayPhep ? 'Bắt buộc GPHN' : 'Không bắt buộc'}
                            tone={vt.canGiayPhep ? 'warning' : 'neutral'}
                          />
                        </td>
                        <td>{vt.vaiTroMacDinh ? <code>{vt.vaiTroMacDinh}</code> : '—'}</td>
                        <td><StatusBadge label={vt.dangDung ? 'Đang dùng' : 'Ngừng'} tone={vt.dangDung ? 'success' : 'neutral'} /></td>
                        <td>
                          {hasPerm('HR-09') && (
                            <button
                              type="button"
                              className="btn btn-ghost btn-sm"
                              onClick={() => {
                                setEditVtId(vt.id);
                                setEditVtPhienBan(vt.phienBan);
                                setMaViTri(vt.maViTri);
                                setTenViTri(vt.tenViTri);
                                setCanGiayPhep(vt.canGiayPhep);
                                setDangDung(vt.dangDung);
                                setVaiTroMacDinh(vt.vaiTroMacDinh ?? '');
                                setVtModal(true);
                              }}
                            >
                              <Edit3 size={14} />
                            </button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <PaginationBar
                trang={viTriData.trang}
                tongSoTrang={viTriData.tongSoTrang}
                tongSoPhanTu={viTriData.tongSoPhanTu}
                onPageChange={setTrang}
              />
            </>
          )
        )}
      </div>

      {khoaModal && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card modal-sm">
            <div className="modal-header">
              <h3>{editKhoaId ? 'Cập nhật khoa phòng' : 'Thêm khoa phòng'}</h3>
              <button type="button" className="icon-btn" onClick={() => setKhoaModal(false)} aria-label="Đóng">
                <X size={18} />
              </button>
            </div>
            <form onSubmit={(e) => void handleSaveKhoa(e)}>
              <div className="modal-body form-stack">
                <div className="form-group">
                  <label className="form-label">Mã khoa <span className="required">*</span></label>
                  <input type="text" className="form-control" value={maKhoa} onChange={(e) => setMaKhoa(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Tên khoa <span className="required">*</span></label>
                  <input type="text" className="form-control" value={tenKhoa} onChange={(e) => setTenKhoa(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Loại khoa</label>
                  <select className="form-control" value={loaiKhoa} onChange={(e) => setLoaiKhoa(e.target.value as LoaiKhoa)}>
                    <option value="LAM_SANG">Lâm sàng</option>
                    <option value="CAN_LAM_SANG">Cận lâm sàng</option>
                    <option value="HANH_CHINH">Hành chính</option>
                  </select>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setKhoaModal(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>Lưu khoa phòng</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {vtModal && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card modal-sm">
            <div className="modal-header">
              <h3>{editVtId ? 'Cập nhật vị trí việc làm' : 'Thêm vị trí việc làm'}</h3>
              <button type="button" className="icon-btn" onClick={() => setVtModal(false)} aria-label="Đóng">
                <X size={18} />
              </button>
            </div>
            <form onSubmit={(e) => void handleSaveViTri(e)}>
              <div className="modal-body form-stack">
                <div className="form-group">
                  <label className="form-label">Mã vị trí <span className="required">*</span></label>
                  <input type="text" className="form-control" value={maViTri} onChange={(e) => setMaViTri(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Tên vị trí <span className="required">*</span></label>
                  <input type="text" className="form-control" value={tenViTri} onChange={(e) => setTenViTri(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Vai trò mặc định</label>
                  <input type="text" className="form-control" value={vaiTroMacDinh} placeholder="ROLE_BS, ROLE_DD..." onChange={(e) => setVaiTroMacDinh(e.target.value)} />
                </div>
                <label className="checkbox-inline">
                  <input type="checkbox" checked={canGiayPhep} onChange={(e) => setCanGiayPhep(e.target.checked)} />
                  <span>Yêu cầu giấy phép hành nghề</span>
                </label>
                <label className="checkbox-inline">
                  <input type="checkbox" checked={dangDung} onChange={(e) => setDangDung(e.target.checked)} />
                  <span>Đang sử dụng vị trí việc làm</span>
                </label>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setVtModal(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>Lưu vị trí</button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmModal
        open={Boolean(stopKhoaTarget)}
        title="Ngừng hoạt động khoa phòng (UC-HR-08)"
        description={`Xác nhận ngừng hoạt động "${stopKhoaTarget?.tenKhoa}"? Hệ thống sẽ chặn nếu vẫn còn nhân viên đang làm việc.`}
        confirmLabel="Ngừng hoạt động"
        danger
        submitting={saving}
        onConfirm={() => void handleStopKhoa()}
        onCancel={() => setStopKhoaTarget(null)}
      />
    </div>
  );
}
