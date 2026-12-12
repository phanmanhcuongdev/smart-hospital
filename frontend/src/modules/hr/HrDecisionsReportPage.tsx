import { FormEvent, useCallback, useEffect, useState } from 'react';
import { BarChart3, CheckCircle, Download, FilePlus2, Pencil, RotateCcw, Trash2, Undo2, XCircle } from 'lucide-react';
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
import { nhanLoaiQuyetDinh, nhanTrangThaiQuyetDinh } from './hrLabels';
import {
  BaoCaoNhanLucPhanHoi,
  KhoaPhongPhanHoi,
  LoaiQuyetDinh,
  NhanVienTomTatPhanHoi,
  QuyetDinhNhanSuPhanHoi,
  TrangThaiQuyetDinh,
  ViTriViecLamPhanHoi,
} from './hrTypes';

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Màn hình soạn, phê duyệt bốn mắt V4, thu hồi quyết định nhân sự và xem/xuất báo cáo nhân lực (MH-HR-10, 13; UC-HR-14, 15, 16, 19)
 */
export function HrDecisionsReportPage() {
  const { user, hasPerm, hasAnyPerm } = useAuth();
  const canViewDecisions = hasAnyPerm(['HR-14', 'HR-15', 'HR-16']);
  const canViewReport = hasPerm('HR-19');

  const [tab, setTab] = useState<'decisions' | 'report'>(canViewDecisions ? 'decisions' : 'report');
  const [filterTrangThai, setFilterTrangThai] = useState<TrangThaiQuyetDinh | ''>('');
  const [filterLoai, setFilterLoai] = useState<LoaiQuyetDinh | ''>('');
  const [trang, setTrang] = useState(0);
  const [decisions, setDecisions] = useState<TrangPhanHoi<QuyetDinhNhanSuPhanHoi> | null>(null);
  const [report, setReport] = useState<BaoCaoNhanLucPhanHoi | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Draft decision modal
  const [draftOpen, setDraftOpen] = useState(false);
  const [editingQd, setEditingQd] = useState<QuyetDinhNhanSuPhanHoi | null>(null);
  const [soQuyetDinh, setSoQuyetDinh] = useState('');
  const [selectedNv, setSelectedNv] = useState<NhanVienTomTatPhanHoi | null>(null);
  const [loaiQuyetDinh, setLoaiQuyetDinh] = useState<LoaiQuyetDinh>('NGHI_VIEC');
  const [ngayHieuLuc, setNgayHieuLuc] = useState(() => new Date().toISOString().slice(0, 10));
  const [lyDo, setLyDo] = useState('');
  const [khoaMoi, setKhoaMoi] = useState<KhoaPhongPhanHoi | null>(null);
  const [viTriMoi, setViTriMoi] = useState<ViTriViecLamPhanHoi | null>(null);

  // Approve/Reject/Revoke confirm
  const [confirmAction, setConfirmAction] = useState<{
    qd: QuyetDinhNhanSuPhanHoi;
    mode: 'APPROVE' | 'REJECT' | 'RETURN' | 'REVOKE' | 'DELETE_DRAFT';
  } | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      if (tab === 'decisions' && canViewDecisions) {
        setDecisions(
          await hrApi.danhSachQuyetDinh({
            trangThai: filterTrangThai,
            loaiQuyetDinh: filterLoai,
            trang,
            kichThuoc: 10,
          })
        );
      } else if (tab === 'report' && canViewReport) {
        setReport(await hrApi.baoCaoNhanLuc());
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải dữ liệu nhân sự.');
    } finally {
      setLoading(false);
    }
  }, [tab, canViewDecisions, canViewReport, filterTrangThai, filterLoai, trang]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const searchNhanVien = useCallback(async (q: string) => {
    const res = await hrApi.danhSachNhanVien({ tuKhoa: q, trang: 0, kichThuoc: 10 });
    return res.danhSach;
  }, []);

  const searchKhoa = useCallback(async (q: string) => {
    const res = await hrApi.danhSachKhoaPhong({ tuKhoa: q, chiHoatDong: true, trang: 0, kichThuoc: 10 });
    return res.danhSach;
  }, []);

  const searchViTri = useCallback(async (q: string) => {
    const res = await hrApi.danhSachViTri({ tuKhoa: q, chiDangDung: true, trang: 0, kichThuoc: 10 });
    return res.danhSach;
  }, []);

  const openEditDraft = (qd: QuyetDinhNhanSuPhanHoi) => {
    setEditingQd(qd);
    setSoQuyetDinh(qd.soQuyetDinh);
    setSelectedNv({
      id: qd.nhanVienId,
      maNhanVien: qd.maNhanVien,
      hoTen: qd.hoTenNhanVien,
    } as NhanVienTomTatPhanHoi);
    setLoaiQuyetDinh(qd.loaiQuyetDinh);
    setNgayHieuLuc(qd.ngayHieuLuc);
    setLyDo(qd.lyDo);
    setKhoaMoi(qd.khoaMoiId ? ({ id: qd.khoaMoiId, tenKhoa: qd.tenKhoaMoi ?? '' } as KhoaPhongPhanHoi) : null);
    setViTriMoi(qd.viTriMoiId ? ({ id: qd.viTriMoiId, tenViTri: qd.tenViTriMoi ?? '' } as ViTriViecLamPhanHoi) : null);
    setDraftOpen(true);
  };

  const handleDraftSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!soQuyetDinh.trim() || !selectedNv || !lyDo.trim()) {
      setToast({ type: 'error', message: 'Vui lòng nhập số quyết định, chọn nhân viên và nhập lý do.' });
      return;
    }
    if (loaiQuyetDinh === 'DIEU_CHUYEN' && (!khoaMoi || !viTriMoi)) {
      setToast({ type: 'error', message: 'Quyết định điều chuyển yêu cầu chọn khoa mới và vị trí mới.' });
      return;
    }
    setSubmitting(true);
    try {
      const payload = {
        soQuyetDinh: soQuyetDinh.trim(),
        tblNhanVienId: selectedNv.id,
        loaiQuyetDinh,
        ngayHieuLuc,
        lyDo: lyDo.trim(),
        khoaMoiId: loaiQuyetDinh === 'DIEU_CHUYEN' ? khoaMoi?.id : undefined,
        viTriMoiId: loaiQuyetDinh === 'DIEU_CHUYEN' ? viTriMoi?.id : undefined,
      };
      if (editingQd) {
        await hrApi.suaQuyetDinhDuThao(editingQd.id, payload);
      } else {
        await hrApi.soanQuyetDinh(payload);
      }
      setDraftOpen(false);
      setEditingQd(null);
      setSoQuyetDinh('');
      setSelectedNv(null);
      setLyDo('');
      setKhoaMoi(null);
      setViTriMoi(null);
      setToast({ type: 'success', message: editingQd ? 'Đã sửa dự thảo quyết định nhân sự.' : 'Đã soạn quyết định nhân sự chờ Ban Giám đốc phê duyệt.' });
      await loadData();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Soạn quyết định thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  const handleConfirmAction = async (reason: string) => {
    if (!confirmAction) return;
    setSubmitting(true);
    try {
      if (confirmAction.mode === 'APPROVE') {
        const updated = await hrApi.duyetQuyetDinh(confirmAction.qd.id, true);
        if (updated.daApDung || updated.trangThai === 'DA_AP_DUNG') {
          setToast({ type: 'success', message: 'Đã phê duyệt và áp dụng quyết định nhân sự.' });
        } else if (updated.trangThai === 'DA_DUYET' && !updated.daApDung) {
          setToast({ type: 'success', message: 'Đã duyệt, chờ hiệu lực.' });
        } else {
          setToast({ type: 'success', message: `Đã cập nhật quyết định ở trạng thái ${updated.trangThai}.` });
        }
      } else if (confirmAction.mode === 'REJECT') {
        await hrApi.duyetQuyetDinh(confirmAction.qd.id, false, reason);
        setToast({ type: 'success', message: 'Đã từ chối quyết định.' });
      } else if (confirmAction.mode === 'RETURN') {
        await hrApi.duyetQuyetDinh(confirmAction.qd.id, false, reason, true);
        setToast({ type: 'success', message: 'Đã trả lại dự thảo để người soạn sửa tiếp.' });
      } else if (confirmAction.mode === 'DELETE_DRAFT') {
        await hrApi.xoaQuyetDinhDuThao(confirmAction.qd.id);
        setToast({ type: 'success', message: 'Đã xóa dự thảo quyết định.' });
      } else {
        await hrApi.thuHoiQuyetDinh(confirmAction.qd.id, reason);
        setToast({ type: 'success', message: 'Đã thu hồi quyết định nhân sự.' });
      }
      setConfirmAction(null);
      await loadData();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Thao tác quyết định thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  /**
   * Người thực hiện: Trần Hoàng Nam
   * Mục đích: Tải báo cáo nhân lực dạng CSV hoặc Excel XLSX (UC-HR-19)
   */
  const handleExport = async (dinhDang: 'csv' | 'xlsx') => {
    try {
      await hrApi.xuatBaoCaoNhanLuc(dinhDang);
      setToast({
        type: 'success',
        message: dinhDang === 'xlsx'
          ? 'Đang tải xuống báo cáo nhân lực Excel.'
          : 'Đang tải xuống báo cáo nhân lực CSV.',
      });
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Xuất báo cáo thất bại.' });
    }
  };

  const todayInVietnam = new Date().toLocaleDateString('en-CA', { timeZone: 'Asia/Ho_Chi_Minh' });
  const approvalWaitsForEffectiveDate = Boolean(
    confirmAction?.mode === 'APPROVE' && confirmAction.qd.ngayHieuLuc > todayInVietnam
  );

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Quyết định nhân sự & Báo cáo nhân lực</h1>
          <p className="muted-text">
            Soạn thảo, phê duyệt nguyên tắc bốn mắt V4 (UC-HR-14..16) và thống kê nhân lực toàn viện (UC-HR-19).
          </p>
        </div>
        <div className="inline-actions">
          {tab === 'decisions' && hasPerm('HR-14') && (
            <button type="button" className="btn btn-primary" onClick={() => { setEditingQd(null); setDraftOpen(true); }}>
              <FilePlus2 size={16} />
              <span>Soạn quyết định</span>
            </button>
          )}
          {tab === 'report' && canViewReport && (
            <>
              <button type="button" className="btn btn-secondary" onClick={() => void handleExport('csv')}>
                <Download size={16} />
                <span>Xuất báo cáo CSV</span>
              </button>
              <button type="button" className="btn btn-secondary" onClick={() => void handleExport('xlsx')}>
                <Download size={16} />
                <span>Xuất báo cáo Excel</span>
              </button>
            </>
          )}
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="tabs">
        {canViewDecisions && (
          <button type="button" className={`tab-btn ${tab === 'decisions' ? 'active' : ''}`} onClick={() => setTab('decisions')}>
            Quyết định nhân sự
          </button>
        )}
        {canViewReport && (
          <button type="button" className={`tab-btn ${tab === 'report' ? 'active' : ''}`} onClick={() => setTab('report')}>
            <BarChart3 size={15} /> Báo cáo nhân lực
          </button>
        )}
      </div>

      {tab === 'decisions' && canViewDecisions && (
        <div className="card">
          <div className="toolbar">
            <select
              className="form-control"
              style={{ maxWidth: 220 }}
              value={filterTrangThai}
              onChange={(e) => {
                setFilterTrangThai(e.target.value as TrangThaiQuyetDinh | '');
                setTrang(0);
              }}
            >
              <option value="">Tất cả trạng thái</option>
              <option value="DU_THAO">Chờ duyệt (dự thảo)</option>
              <option value="DA_DUYET">Đã duyệt</option>
              <option value="DA_AP_DUNG">Đã duyệt & Áp dụng</option>
              <option value="DA_THU_HOI">Đã thu hồi / Từ chối</option>
            </select>
            <select
              className="form-control"
              style={{ maxWidth: 220 }}
              value={filterLoai}
              onChange={(e) => {
                setFilterLoai(e.target.value as LoaiQuyetDinh | '');
                setTrang(0);
              }}
            >
              <option value="">Tất cả loại quyết định</option>
              <option value="TIEP_NHAN">Tiếp nhận</option>
              <option value="DIEU_CHUYEN">Điều chuyển</option>
              <option value="DINH_CHI">Đình chỉ</option>
              <option value="CHO_TRO_LAI">Cho trở lại</option>
              <option value="NGHI_VIEC">Nghỉ việc</option>
            </select>
          </div>

          {loading ? (
            <LoadingState message="Đang tải danh sách quyết định nhân sự..." />
          ) : error ? (
            <ErrorState message={error} onRetry={() => void loadData()} />
          ) : !decisions || decisions.danhSach.length === 0 ? (
            <EmptyState title="Chưa có quyết định nhân sự nào" description="Hãy soạn quyết định mới hoặc đổi bộ lọc." />
          ) : (
            <>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Số quyết định</th>
                      <th>Nhân viên</th>
                      <th>Loại</th>
                      <th>Hiệu lực</th>
                      <th>Người soạn / Người duyệt</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {decisions.danhSach.map((qd) => {
                      const sameCreator = user?.nhanVienId === qd.nguoiSoanId;
                      return (
                        <tr key={qd.id}>
                          <td>
                            <code>{qd.soQuyetDinh}</code>
                            <div className="muted-text" style={{ fontSize: 12 }}>{qd.lyDo}</div>
                          </td>
                          <td>
                            <strong>{qd.hoTenNhanVien}</strong>
                            <div className="muted-text" style={{ fontSize: 12 }}>{qd.maNhanVien}</div>
                          </td>
                          <td>
                            <StatusBadge label={nhanLoaiQuyetDinh(qd.loaiQuyetDinh)} tone="info" />
                            {qd.tenKhoaMoi && <div className="muted-text" style={{ fontSize: 12 }}>→ {qd.tenKhoaMoi}</div>}
                          </td>
                          <td>{qd.ngayHieuLuc}</td>
                          <td>
                            <div>Soạn: {qd.tenNguoiSoan}</div>
                            {qd.tenNguoiDuyet && <div className="muted-text">Duyệt: {qd.tenNguoiDuyet}</div>}
                          </td>
                          <td>
                            <StatusBadge
                              label={nhanTrangThaiQuyetDinh(qd.trangThai)}
                              tone={
                                qd.trangThai === 'DA_AP_DUNG' || qd.trangThai === 'DA_DUYET'
                                  ? 'success'
                                  : qd.trangThai === 'DU_THAO'
                                    ? 'warning'
                                    : 'danger'
                              }
                            />
                            {qd.lyDoThuHoi && (
                              <div className="muted-text text-danger" style={{ fontSize: 12 }}>
                                {qd.trangThai === 'DU_THAO' ? 'Trả lại: ' : 'Lý do: '}{qd.lyDoThuHoi}
                              </div>
                            )}
                          </td>
                          <td>
                            <div className="row-actions">
                              {qd.trangThai === 'DU_THAO' && hasPerm('HR-14') && sameCreator && (
                                <>
                                  <button
                                    type="button"
                                    className="btn btn-secondary btn-sm"
                                    onClick={() => openEditDraft(qd)}
                                  >
                                    <Pencil size={14} /> Sửa
                                  </button>
                                  <button
                                    type="button"
                                    className="btn btn-ghost btn-sm danger-text"
                                    onClick={() => setConfirmAction({ qd, mode: 'DELETE_DRAFT' })}
                                  >
                                    <Trash2 size={14} /> Xóa
                                  </button>
                                </>
                              )}
                              {qd.trangThai === 'DU_THAO' && hasPerm('HR-15') && (
                                <>
                                  <button
                                    type="button"
                                    className="btn btn-primary btn-sm"
                                    disabled={sameCreator}
                                    title={sameCreator ? 'Nguyên tắc bốn mắt V4: không thể tự duyệt quyết định do mình soạn' : undefined}
                                    onClick={() => setConfirmAction({ qd, mode: 'APPROVE' })}
                                  >
                                    <CheckCircle size={14} /> Duyệt
                                  </button>
                                  <button
                                    type="button"
                                    className="btn btn-secondary btn-sm"
                                    disabled={sameCreator}
                                    title={sameCreator ? 'Nguyên tắc bốn mắt V4: không thể tự trả lại quyết định do mình soạn' : undefined}
                                    onClick={() => setConfirmAction({ qd, mode: 'RETURN' })}
                                  >
                                    <Undo2 size={14} /> Trả lại
                                  </button>
                                  <button
                                    type="button"
                                    className="btn btn-secondary btn-sm danger-text"
                                    disabled={sameCreator}
                                    title={sameCreator ? 'Nguyên tắc bốn mắt V4: không thể tự từ chối quyết định do mình soạn' : undefined}
                                    onClick={() => setConfirmAction({ qd, mode: 'REJECT' })}
                                  >
                                    <XCircle size={14} /> Từ chối
                                  </button>
                                </>
                              )}
                              {(qd.trangThai === 'DU_THAO' || qd.trangThai === 'DA_DUYET') && !qd.daApDung && hasPerm('HR-16') && (
                                <button
                                  type="button"
                                  className="btn btn-ghost btn-sm danger-text"
                                  disabled={sameCreator}
                                  title={sameCreator ? 'Nguyên tắc bốn mắt V4: không thể tự thu hồi quyết định do mình soạn' : undefined}
                                  onClick={() => setConfirmAction({ qd, mode: 'REVOKE' })}
                                >
                                  <RotateCcw size={14} /> Thu hồi
                                </button>
                              )}
                            </div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
              <PaginationBar
                trang={decisions.trang}
                tongSoTrang={decisions.tongSoTrang}
                tongSoPhanTu={decisions.tongSoPhanTu}
                onPageChange={setTrang}
              />
            </>
          )}
        </div>
      )}

      {tab === 'report' && canViewReport && (
        loading ? (
          <LoadingState message="Đang tổng hợp báo cáo nhân lực..." />
        ) : error ? (
          <ErrorState message={error} onRetry={() => void loadData()} />
        ) : !report ? (
          <EmptyState />
        ) : (
          <div className="page-stack">
            <div className="form-grid" style={{ gridTemplateColumns: 'repeat(4, minmax(0, 1fr))' }}>
              <div className="card">
                <div className="muted-text">Tổng nhân sự</div>
                <strong style={{ fontSize: 28 }}>{report.tongNhanVien}</strong>
              </div>
              <div className="card">
                <div className="muted-text">Đang làm việc</div>
                <strong style={{ fontSize: 28, color: '#0d9488' }}>{report.dangLamViec}</strong>
              </div>
              <div className="card">
                <div className="muted-text">Giấy phép hợp lệ</div>
                <strong style={{ fontSize: 28 }}>{report.soCoGiayPhepHopLe}</strong>
              </div>
              <div className="card">
                <div className="muted-text">Sắp hết hạn ≤ 90 ngày</div>
                <strong style={{ fontSize: 28, color: '#d97706' }}>{report.soSapHetHan90Ngay}</strong>
              </div>
            </div>

            <div className="form-grid" style={{ gridTemplateColumns: 'repeat(2, minmax(0, 1fr))' }}>
              <div className="card">
                <div className="card-header"><h2>Phân bổ theo Khoa / Phòng</h2></div>
                <div className="table-wrap">
                  <table className="data-table">
                    <thead>
                      <tr><th>Khoa / Phòng</th><th>Số nhân sự</th></tr>
                    </thead>
                    <tbody>
                      {report.theoKhoa.map((item) => (
                        <tr key={item.ten}>
                          <td>{item.ten}</td>
                          <td><strong>{item.soLuong}</strong></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              <div className="card">
                <div className="card-header"><h2>Phân bổ theo Vị trí việc làm</h2></div>
                <div className="table-wrap">
                  <table className="data-table">
                    <thead>
                      <tr><th>Vị trí việc làm</th><th>Số nhân sự</th></tr>
                    </thead>
                    <tbody>
                      {report.theoViTri.map((item) => (
                        <tr key={item.ten}>
                          <td>{item.ten}</td>
                          <td><strong>{item.soLuong}</strong></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          </div>
        )
      )}

      {draftOpen && (
        <HrModal
          title={editingQd ? 'Sửa dự thảo quyết định nhân sự (UC-HR-14)' : 'Soạn quyết định nhân sự (UC-HR-14)'}
          onClose={() => setDraftOpen(false)}
        >
            <form onSubmit={(e) => void handleDraftSubmit(e)} className="modal-body">
              <div className="form-grid">
                <div className="form-group">
                  <label className="form-label">Số quyết định <span className="required">*</span></label>
                  <input type="text" className="form-control" value={soQuyetDinh} onChange={(e) => setSoQuyetDinh(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Loại quyết định</label>
                  <select className="form-control" value={loaiQuyetDinh} onChange={(e) => setLoaiQuyetDinh(e.target.value as LoaiQuyetDinh)}>
                    <option value="TIEP_NHAN">Tiếp nhận</option>
                    <option value="DIEU_CHUYEN">Điều chuyển</option>
                    <option value="DINH_CHI">Đình chỉ</option>
                    <option value="CHO_TRO_LAI">Cho trở lại</option>
                    <option value="NGHI_VIEC">Nghỉ việc</option>
                  </select>
                </div>
                <SearchableAutocomplete
                  label="Nhân viên"
                  required
                  minChars={2}
                  value={selectedNv}
                  onChange={setSelectedNv}
                  onSearch={searchNhanVien}
                  getKey={(nv) => nv.id}
                  getLabel={(nv) => `${nv.hoTen} (${nv.maNhanVien})`}
                  renderOption={(nv) => (
                    <div>
                      <strong>{nv.hoTen}</strong> <span className="muted-text">({nv.maNhanVien} · {nv.tenKhoaPhong || '-'})</span>
                    </div>
                  )}
                />
                <div className="form-group">
                  <label className="form-label">Ngày hiệu lực</label>
                  <input type="date" className="form-control" value={ngayHieuLuc} onChange={(e) => setNgayHieuLuc(e.target.value)} />
                </div>
                {loaiQuyetDinh === 'DIEU_CHUYEN' && (
                  <>
                    <SearchableAutocomplete
                      label="Khoa mới"
                      required
                      value={khoaMoi}
                      onChange={setKhoaMoi}
                      onSearch={searchKhoa}
                      getKey={(k) => k.id}
                      getLabel={(k) => k.tenKhoa}
                      renderOption={(k) => <div><strong>{k.tenKhoa}</strong> ({k.maKhoa})</div>}
                    />
                    <SearchableAutocomplete
                      label="Vị trí mới"
                      required
                      value={viTriMoi}
                      onChange={setViTriMoi}
                      onSearch={searchViTri}
                      getKey={(v) => v.id}
                      getLabel={(v) => v.tenViTri}
                      renderOption={(v) => <div><strong>{v.tenViTri}</strong> ({v.maViTri})</div>}
                    />
                  </>
                )}
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="form-label">Lý do / Nội dung <span className="required">*</span></label>
                  <textarea className="form-control" rows={3} value={lyDo} onChange={(e) => setLyDo(e.target.value)} />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setDraftOpen(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>{editingQd ? 'Lưu sửa dự thảo' : 'Lưu quyết định dự thảo'}</button>
              </div>
            </form>
        </HrModal>
      )}

      <ConfirmModal
        open={!!confirmAction}
        title={
          confirmAction?.mode === 'APPROVE'
            ? approvalWaitsForEffectiveDate
              ? 'Phê duyệt, chờ hiệu lực'
              : 'Phê duyệt quyết định nhân sự'
            : confirmAction?.mode === 'REJECT'
              ? 'Từ chối quyết định nhân sự'
              : confirmAction?.mode === 'RETURN'
                ? 'Trả lại dự thảo quyết định'
                : confirmAction?.mode === 'DELETE_DRAFT'
                  ? 'Xóa dự thảo quyết định'
                  : 'Thu hồi quyết định nhân sự'
        }
        description={
          <span>
            Quyết định <strong>{confirmAction?.qd.soQuyetDinh}</strong> áp dụng cho{' '}
            <strong>{confirmAction?.qd.hoTenNhanVien}</strong> ({confirmAction ? nhanLoaiQuyetDinh(confirmAction.qd.loaiQuyetDinh) : ''}).
          </span>
        }
        confirmLabel={
          confirmAction?.mode === 'APPROVE'
            ? approvalWaitsForEffectiveDate ? 'Duyệt, chờ hiệu lực' : 'Phê duyệt & Áp dụng'
            : 'Xác nhận'
        }
        danger={confirmAction?.mode !== 'APPROVE'}
        requireReason={confirmAction?.mode !== 'APPROVE' && confirmAction?.mode !== 'DELETE_DRAFT'}
        reasonLabel={confirmAction?.mode === 'RETURN' ? 'Ý kiến trả lại' : 'Lý do từ chối / thu hồi'}
        submitting={submitting}
        onConfirm={(r) => void handleConfirmAction(r)}
        onCancel={() => setConfirmAction(null)}
      />
    </div>
  );
}
