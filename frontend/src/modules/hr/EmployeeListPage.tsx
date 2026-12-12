import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Download, Edit3, Eye, Plus, Search, Trash2 } from 'lucide-react';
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
import { hrApi } from './hrApi';
import { HrModal } from './HrModal';
import { nhanTrangThaiNhanVien } from './hrLabels';
import {
  GioiTinh,
  KhoaPhongPhanHoi,
  NhanVienTomTatPhanHoi,
  TrangThaiNhanVien,
  ViTriViecLamPhanHoi,
} from './hrTypes';

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Màn hình tìm kiếm, lọc, thêm, sửa, xóa nhập nhầm hồ sơ nhân viên (MH-HR-01, 02; UC-HR-01..04)
 */
export function EmployeeListPage() {
  const { user, hasPerm, hasAnyPerm } = useAuth();
  const [tuKhoa, setTuKhoa] = useState('');
  const [filterKhoa, setFilterKhoa] = useState<KhoaPhongPhanHoi | null>(null);
  const [filterViTri, setFilterViTri] = useState<ViTriViecLamPhanHoi | null>(null);
  const [exporting, setExporting] = useState(false);
  const [trangThai, setTrangThai] = useState<TrangThaiNhanVien | ''>('');
  const [trang, setTrang] = useState(0);
  const [data, setData] = useState<TrangPhanHoi<NhanVienTomTatPhanHoi> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Add/Edit modal
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<NhanVienTomTatPhanHoi | null>(null);
  const [maNhanVien, setMaNhanVien] = useState('');
  const [hoTen, setHoTen] = useState('');
  const [ngaySinh, setNgaySinh] = useState('1990-01-01');
  const [gioiTinh, setGioiTinh] = useState<GioiTinh>('NAM');
  const [soCanCuoc, setSoCanCuoc] = useState('');
  const [email, setEmail] = useState('');
  const [soDienThoai, setSoDienThoai] = useState('');
  const [diaChi, setDiaChi] = useState('');
  const [ngayVaoLam, setNgayVaoLam] = useState(() => new Date().toISOString().slice(0, 10));
  const [selectedKhoa, setSelectedKhoa] = useState<KhoaPhongPhanHoi | null>(null);
  const [selectedViTri, setSelectedViTri] = useState<ViTriViecLamPhanHoi | null>(null);
  const [saving, setSaving] = useState(false);

  // Delete confirm
  const [deleteTarget, setDeleteTarget] = useState<NhanVienTomTatPhanHoi | null>(null);
  const [deleting, setDeleting] = useState(false);

  // Phạm vi toàn viện suy từ các quyền quản trị HR; không có thì khóa bộ lọc theo khoa của người dùng (BUG-HR-21)
  const phamViToanVien = hasAnyPerm([
    'HR-02', 'HR-03', 'HR-04', 'HR-07', 'HR-08', 'HR-09', 'HR-14', 'HR-15', 'HR-16', 'HR-19',
  ]);
  const khoaBiKhoa = !phamViToanVien && Boolean(user?.khoaPhongId);

  useEffect(() => {
    if (khoaBiKhoa && user?.khoaPhongId) {
      setFilterKhoa({
        id: user.khoaPhongId,
        maKhoa: '',
        tenKhoa: user.tenKhoaPhong ?? 'Khoa của bạn',
        loaiKhoa: 'LAM_SANG',
        dangHoatDong: true,
        soNhanVienDangLam: 0,
        phienBan: 0,
      });
    }
  }, [khoaBiKhoa, user?.khoaPhongId, user?.tenKhoaPhong]);

  const loadList = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await hrApi.danhSachNhanVien({
        tuKhoa,
        khoaId: filterKhoa?.id,
        viTriId: filterViTri?.id,
        trangThai,
        trang,
        kichThuoc: 20,
      });
      setData(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh sách nhân viên.');
    } finally {
      setLoading(false);
    }
  }, [tuKhoa, filterKhoa, filterViTri, trangThai, trang]);

  useEffect(() => {
    const t = window.setTimeout(() => void loadList(), 220);
    return () => window.clearTimeout(t);
  }, [loadList]);

  const searchKhoa = useCallback(async (kw: string) => {
    const res = await hrApi.danhSachKhoaPhong({ tuKhoa: kw, chiHoatDong: true, trang: 0, kichThuoc: 10 });
    return res.danhSach;
  }, []);

  const searchViTri = useCallback(async (kw: string) => {
    const res = await hrApi.danhSachViTri({ tuKhoa: kw, chiDangDung: true, trang: 0, kichThuoc: 10 });
    return res.danhSach;
  }, []);

  const openCreate = () => {
    setEditing(null);
    setMaNhanVien('');
    setHoTen('');
    setNgaySinh('1990-01-01');
    setGioiTinh('NAM');
    setSoCanCuoc('');
    setEmail('');
    setSoDienThoai('');
    setDiaChi('');
    setNgayVaoLam(new Date().toISOString().slice(0, 10));
    setSelectedKhoa(null);
    setSelectedViTri(null);
    setModalOpen(true);
  };

  const openEdit = async (nv: NhanVienTomTatPhanHoi) => {
    try {
      const detail = await hrApi.duLieuChinhSuaNhanVien(nv.id);
      setEditing(detail.nhanVien);
      setMaNhanVien(detail.nhanVien.maNhanVien);
      setHoTen(detail.nhanVien.hoTen);
      setNgaySinh(detail.nhanVien.ngaySinh);
      setGioiTinh(detail.nhanVien.gioiTinh);
      setSoCanCuoc(detail.nhanVien.soCanCuoc);
      setEmail(detail.nhanVien.email ?? '');
      setSoDienThoai(detail.nhanVien.soDienThoai ?? '');
      setDiaChi(detail.diaChi ?? '');
      setSelectedKhoa(detail.nhanVien.khoaPhongId ? {
        id: detail.nhanVien.khoaPhongId, maKhoa: '', tenKhoa: detail.nhanVien.tenKhoaPhong ?? '',
        loaiKhoa: 'LAM_SANG', dangHoatDong: true, soNhanVienDangLam: 0, phienBan: 0,
      } : null);
      setSelectedViTri(detail.nhanVien.viTriViecLamId ? {
        id: detail.nhanVien.viTriViecLamId, maViTri: '', tenViTri: detail.nhanVien.tenViTriViecLam ?? '',
        canGiayPhep: false, vaiTroMacDinh: null, dangDung: true, phienBan: 0,
      } : null);
      setModalOpen(true);
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể tải dữ liệu gốc để sửa hồ sơ.' });
    }
  };

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    if (!selectedKhoa || !selectedViTri || !maNhanVien.trim() || !hoTen.trim() || !soCanCuoc.trim()) {
      setToast({ type: 'error', message: 'Vui lòng nhập đầy đủ mã nhân viên, họ tên, CCCD, khoa phòng và vị trí.' });
      return;
    }
    setSaving(true);
    try {
      if (editing) {
        await hrApi.suaNhanVien(editing.id, {
          maNhanVien: maNhanVien.trim(),
          hoTen: hoTen.trim(),
          ngaySinh,
          gioiTinh,
          soCanCuoc: soCanCuoc.trim(),
          email: email.trim() || undefined,
          soDienThoai: soDienThoai.trim() || undefined,
          diaChi: diaChi.trim() || undefined,
          khoaPhongId: selectedKhoa.id,
          viTriViecLamId: selectedViTri.id,
          phienBan: editing.phienBan,
        });
        setToast({ type: 'success', message: 'Cập nhật hồ sơ nhân viên thành công.' });
      } else {
        await hrApi.themNhanVien({
          maNhanVien: maNhanVien.trim(),
          hoTen: hoTen.trim(),
          ngaySinh,
          gioiTinh,
          soCanCuoc: soCanCuoc.trim(),
          email: email.trim() || undefined,
          soDienThoai: soDienThoai.trim() || undefined,
          diaChi: diaChi.trim() || undefined,
          ngayVaoLam,
          khoaPhongId: selectedKhoa.id,
          viTriViecLamId: selectedViTri.id,
        });
        setToast({ type: 'success', message: 'Thêm hồ sơ nhân viên và tạo quá trình công tác ban đầu thành công.' });
      }
      setModalOpen(false);
      await loadList();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể lưu hồ sơ nhân viên.' });
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await hrApi.xoaNhanVien(deleteTarget.id);
      setDeleteTarget(null);
      setToast({ type: 'success', message: 'Đã xóa hồ sơ nhân viên nhập nhầm.' });
      await loadList();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể xóa hồ sơ nhân viên.' });
      setDeleteTarget(null);
    } finally {
      setDeleting(false);
    }
  };

  /**
   * Người thực hiện: Trần Hoàng Nam
   * Mục đích: Xuất danh sách nhân viên CSV/Excel theo bộ lọc hiện tại (BUG-HR-21)
   */
  const handleExportList = async (dinhDang: 'csv' | 'xlsx') => {
    setExporting(true);
    try {
      await hrApi.xuatDanhSachNhanVien(
        { tuKhoa, khoaId: filterKhoa?.id, viTriId: filterViTri?.id, trangThai },
        dinhDang
      );
      setToast({
        type: 'success',
        message: dinhDang === 'xlsx' ? 'Đang tải xuống danh sách nhân viên Excel.' : 'Đang tải xuống danh sách nhân viên CSV.',
      });
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Xuất danh sách nhân viên thất bại.' });
    } finally {
      setExporting(false);
    }
  };

  const statusTone = (st: TrangThaiNhanVien) =>
    st === 'DANG_LAM_VIEC' ? 'success' : st === 'TAM_DINH_CHI' ? 'warning' : st === 'DA_NGHI_VIEC' ? 'danger' : 'info';

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Quản lý Hồ sơ Nhân viên</h1>
          <p>Tìm kiếm có dấu/không dấu, phân trang phía server và che CCCD theo phạm vi quyền</p>
        </div>
        <div className="inline-actions">
          <button type="button" className="btn btn-secondary" disabled={exporting} onClick={() => void handleExportList('csv')}>
            <Download size={16} />
            <span>Xuất CSV</span>
          </button>
          <button type="button" className="btn btn-secondary" disabled={exporting} onClick={() => void handleExportList('xlsx')}>
            <Download size={16} />
            <span>Xuất Excel</span>
          </button>
          {hasPerm('HR-02') && (
            <button type="button" className="btn btn-primary" onClick={openCreate}>
              <Plus size={16} />
              <span>Thêm nhân viên</span>
            </button>
          )}
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="card">
        <div className="toolbar">
          <div className="input-icon-wrap toolbar-search">
            <Search size={16} className="input-icon" />
            <input
              type="text"
              className="form-control input-with-icon"
              placeholder="Tìm mã nhân viên, họ tên hoặc số CCCD..."
              value={tuKhoa}
              onChange={(e) => {
                setTuKhoa(e.target.value);
                setTrang(0);
              }}
            />
          </div>
          <div style={{ minWidth: 240 }}>
            <SearchableAutocomplete
              value={filterKhoa}
              disabled={khoaBiKhoa}
              onChange={(k) => {
                if (khoaBiKhoa) return;
                setFilterKhoa(k);
                setTrang(0);
              }}
              onSearch={searchKhoa}
              getKey={(k) => k.id}
              getLabel={(k) => k.tenKhoa}
              placeholder="Lọc theo khoa phòng..."
              renderOption={(k) => (
                <div>
                  <strong>{k.tenKhoa}</strong> <span className="muted-text">({k.maKhoa})</span>
                </div>
              )}
            />
          </div>
          <div style={{ minWidth: 240 }}>
            <SearchableAutocomplete
              value={filterViTri}
              onChange={(v) => {
                setFilterViTri(v);
                setTrang(0);
              }}
              onSearch={searchViTri}
              getKey={(v) => v.id}
              getLabel={(v) => v.tenViTri}
              placeholder="Lọc theo vị trí việc làm..."
              renderOption={(v) => (
                <div>
                  <strong>{v.tenViTri}</strong> <span className="muted-text">({v.maViTri})</span>
                </div>
              )}
            />
          </div>
          <select
            className="form-control toolbar-select"
            value={trangThai}
            onChange={(e) => {
              setTrangThai(e.target.value as TrangThaiNhanVien | '');
              setTrang(0);
            }}
          >
            <option value="">Tất cả trạng thái</option>
            <option value="DANG_LAM_VIEC">Đang làm việc</option>
            <option value="CHO_NHAN_VIEC">Chờ nhận việc</option>
            <option value="TAM_DINH_CHI">Tạm đình chỉ</option>
            <option value="DA_NGHI_VIEC">Đã nghỉ việc</option>
          </select>
        </div>

        {khoaBiKhoa && (
          <p className="muted-text" style={{ marginTop: 8 }}>
            Phạm vi khoa của bạn: bộ lọc khoa/phòng đã khóa theo quyền, chỉ xem nhân viên thuộc khoa này.
          </p>
        )}

        {loading && <LoadingState />}
        {!loading && error && <ErrorState message={error} onRetry={() => void loadList()} />}
        {!loading && !error && data && data.danhSach.length === 0 && <EmptyState />}
        {!loading && !error && data && data.danhSach.length > 0 && (
          <>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Mã NV</th>
                    <th>Họ tên & Liên hệ</th>
                    <th>CCCD</th>
                    <th>Khoa / Vị trí</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.danhSach.map((nv) => (
                    <tr key={nv.id}>
                      <td><code>{nv.maNhanVien}</code></td>
                      <td>
                        <div><strong>{nv.hoTen}</strong></div>
                        <div className="muted-text">{nv.email || nv.soDienThoai || nv.ngaySinh}</div>
                      </td>
                      <td><code>{nv.soCanCuoc}</code></td>
                      <td>
                        <div>{nv.tenKhoaPhong || '—'}</div>
                        <div className="muted-text">{nv.tenViTriViecLam || '—'}</div>
                      </td>
                      <td><StatusBadge label={nhanTrangThaiNhanVien(nv.trangThai)} tone={statusTone(nv.trangThai)} /></td>
                      <td>
                        <div className="row-actions">
                          {hasPerm('HR-05') && (
                            <Link to={`/hr/nhan-vien/${nv.id}`} className="btn btn-secondary btn-sm">
                              <Eye size={14} />
                              <span>Hồ sơ</span>
                            </Link>
                          )}
                          {hasPerm('HR-03') && nv.trangThai !== 'DA_NGHI_VIEC' && (
                            <button
                              type="button"
                              className="btn btn-secondary btn-sm"
                              aria-label={`Sửa hồ sơ ${nv.maNhanVien}`}
                              title="Cập nhật hồ sơ nhân viên (UC-HR-03)"
                              onClick={() => void openEdit(nv)}
                            >
                              <Edit3 size={14} />
                              <span>Sửa</span>
                            </button>
                          )}
                          {hasPerm('HR-04') && nv.trangThai === 'CHO_NHAN_VIEC' && (
                            <button
                              type="button"
                              className="btn btn-danger btn-sm"
                              aria-label={`Xóa hồ sơ ${nv.maNhanVien}`}
                              title="Xóa hồ sơ nhập nhầm (UC-HR-04)"
                              onClick={() => setDeleteTarget(nv)}
                            >
                              <Trash2 size={14} />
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

      {modalOpen && (
        <HrModal
          title={editing ? 'Cập nhật hồ sơ nhân viên (UC-HR-03)' : 'Thêm hồ sơ nhân viên (UC-HR-02)'}
          onClose={() => setModalOpen(false)}
          cardClassName="modal-card modal-lg"
        >
            <form onSubmit={(e) => void handleSave(e)}>
              <div className="modal-body form-grid">
                <div className="form-group">
                  <label className="form-label">Mã nhân viên <span className="required">*</span></label>
                  <input type="text" className="form-control" value={maNhanVien} onChange={(e) => setMaNhanVien(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Họ và tên <span className="required">*</span></label>
                  <input type="text" className="form-control" value={hoTen} onChange={(e) => setHoTen(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Ngày sinh <span className="required">*</span></label>
                  <input type="date" className="form-control" value={ngaySinh} onChange={(e) => setNgaySinh(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Giới tính <span className="required">*</span></label>
                  <select className="form-control" value={gioiTinh} onChange={(e) => setGioiTinh(e.target.value as GioiTinh)}>
                    <option value="NAM">Nam</option>
                    <option value="NU">Nữ</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Số CCCD <span className="required">*</span></label>
                  <input type="text" className="form-control" value={soCanCuoc} onChange={(e) => setSoCanCuoc(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Email công vụ</label>
                  <input type="email" className="form-control" value={email} onChange={(e) => setEmail(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Số điện thoại</label>
                  <input type="text" className="form-control" value={soDienThoai} onChange={(e) => setSoDienThoai(e.target.value)} />
                </div>
                {!editing && (
                  <div className="form-group">
                    <label className="form-label">Ngày vào làm</label>
                    <input type="date" className="form-control" value={ngayVaoLam} onChange={(e) => setNgayVaoLam(e.target.value)} />
                  </div>
                )}
                <SearchableAutocomplete
                  label="Khoa / Phòng"
                  required
                  disabled={Boolean(editing)}
                  value={selectedKhoa}
                  onChange={setSelectedKhoa}
                  onSearch={searchKhoa}
                  getKey={(k) => k.id}
                  getLabel={(k) => k.tenKhoa}
                  error={editing ? 'Đổi khoa/phòng phải lập Quyết định điều chuyển (UC-HR-18).' : undefined}
                  renderOption={(k) => (
                    <div>
                      <strong>{k.tenKhoa}</strong> <span className="muted-text">({k.maKhoa})</span>
                    </div>
                  )}
                />
                <SearchableAutocomplete
                  label="Vị trí việc làm"
                  required
                  value={selectedViTri}
                  onChange={setSelectedViTri}
                  onSearch={searchViTri}
                  getKey={(v) => v.id}
                  getLabel={(v) => v.tenViTri}
                  renderOption={(v) => (
                    <div>
                      <strong>{v.tenViTri}</strong> <span className="muted-text">({v.maViTri})</span>
                    </div>
                  )}
                />
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="form-label">Địa chỉ</label>
                  <input type="text" className="form-control" value={diaChi} onChange={(e) => setDiaChi(e.target.value)} />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? 'Đang lưu...' : 'Lưu hồ sơ'}
                </button>
              </div>
            </form>
        </HrModal>
      )}

      <ConfirmModal
        open={Boolean(deleteTarget)}
        title="Xóa hồ sơ nhân viên nhập nhầm (UC-HR-04)"
        description={`Xóa vĩnh viễn hồ sơ ${deleteTarget?.hoTen} (${deleteTarget?.maNhanVien})? Hệ thống sẽ tự chặn nếu đã phát sinh tài khoản hoặc dữ liệu nghiệp vụ.`}
        confirmLabel="Xóa hồ sơ"
        danger
        submitting={deleting}
        onConfirm={() => void handleDelete()}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
