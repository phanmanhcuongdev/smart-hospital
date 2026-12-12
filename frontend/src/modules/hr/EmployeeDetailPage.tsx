import { FormEvent, useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  ArrowRightLeft,
  Award,
  BookOpen,
  CheckCircle,
  FileSignature,
  Plus,
  ShieldCheck,
  Users,
  XCircle,
} from 'lucide-react';
import { useAuth } from '../../common/auth/AuthContext';
import { ConfirmModal } from '../../common/components/ConfirmModal';
import { SearchableAutocomplete } from '../../common/components/SearchableAutocomplete';
import { ErrorState, LoadingState, StatusBadge, ToastBanner } from '../../common/components/StateViews';
import { hrApi } from './hrApi';
import { HrModal } from './HrModal';
import { FileScanField } from './FileScanField';
import {
  nhanGioiTinh,
  nhanLoaiHopDong,
  nhanLoaiKhenThuongKyLuat,
  nhanTrangThaiGiayPhep,
  nhanTrangThaiHopDong,
  nhanTrangThaiKhenThuongKyLuat,
  nhanTrangThaiNhanVien,
} from './hrLabels';
import {
  GiayPhepPhanHoi,
  KhenThuongKyLuatPhanHoi,
  KhoaPhongPhanHoi,
  LoaiHopDong,
  LoaiKhenThuongKyLuat,
  NhanVienChiTietPhanHoi,
  TrangThaiGiayPhep,
  ViTriViecLamPhanHoi,
} from './hrTypes';

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Màn hình hồ sơ chi tiết nhân viên theo tab (quá trình công tác, hợp đồng, giấy phép, CME, khen thưởng/kỷ luật, điều chuyển) - MH-HR-03, 04, 07, 09, 11, 12
 */
export function EmployeeDetailPage() {
  const { id } = useParams<{ id: string }>();
  const { hasPerm } = useAuth();

  const [detail, setDetail] = useState<NhanVienChiTietPhanHoi | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [tab, setTab] = useState<'overview' | 'contracts' | 'licenses' | 'rewards'>('overview');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Contract modal
  const [hdOpen, setHdOpen] = useState(false);
  const [soHopDong, setSoHopDong] = useState('');
  const [loaiHopDong, setLoaiHopDong] = useState<LoaiHopDong>('XAC_DINH_THOI_HAN');
  const [ngayKy, setNgayKy] = useState(() => new Date().toISOString().slice(0, 10));
  const [tuNgayHd, setTuNgayHd] = useState(() => new Date().toISOString().slice(0, 10));
  const [denNgayHd, setDenNgayHd] = useState('');
  const [hopDongGocId, setHopDongGocId] = useState('');
  const [fileScanHd, setFileScanHd] = useState('');
  const [terminateTargetId, setTerminateTargetId] = useState<string | null>(null);

  // License modal & verify confirm
  const [gpOpen, setGpOpen] = useState(false);
  const [soGiayPhep, setSoGiayPhep] = useState('');
  const [phamViHanhNghe, setPhamViHanhNghe] = useState('');
  const [noiCap, setNoiCap] = useState('Sở Y tế Hà Nội');
  const [ngayCap, setNgayCap] = useState(() => new Date().toISOString().slice(0, 10));
  const [ngayHetHan, setNgayHetHan] = useState('');
  const [fileScanGp, setFileScanGp] = useState('');
  const [verifyTarget, setVerifyTarget] = useState<{ gp: GiayPhepPhanHoi; status: TrangThaiGiayPhep } | null>(null);

  // CME modal
  const [cmeOpen, setCmeOpen] = useState(false);
  const [tenKhoaHoc, setTenKhoaHoc] = useState('');
  const [donViToChuc, setDonViToChuc] = useState('');
  const [tuNgayCme, setTuNgayCme] = useState(() => new Date().toISOString().slice(0, 10));
  const [denNgayCme, setDenNgayCme] = useState('');
  const [soTiet, setSoTiet] = useState('8');
  const [soChungChi, setSoChungChi] = useState('');
  const [fileScanCme, setFileScanCme] = useState('');

  // CME theo lớp (BUG-HR-21)
  const [cmeLopOpen, setCmeLopOpen] = useState(false);
  const [maNvDanhSach, setMaNvDanhSach] = useState('');
  const [tenKhoaHocLop, setTenKhoaHocLop] = useState('');
  const [donViDaoTaoLop, setDonViDaoTaoLop] = useState('');
  const [ngayBatDauLop, setNgayBatDauLop] = useState(() => new Date().toISOString().slice(0, 10));
  const [ngayKetThucLop, setNgayKetThucLop] = useState('');
  const [soTietLop, setSoTietLop] = useState('8');
  const [fileScanCmeLop, setFileScanCmeLop] = useState('');

  // Reward/Discipline modal
  const [ktOpen, setKtOpen] = useState(false);
  const [loaiKt, setLoaiKt] = useState<LoaiKhenThuongKyLuat>('KHEN_THUONG');
  const [hinhThuc, setHinhThuc] = useState('');
  const [soQuyetDinhKt, setSoQuyetDinhKt] = useState('');
  const [ngayQuyetDinhKt, setNgayQuyetDinhKt] = useState(() => new Date().toISOString().slice(0, 10));
  const [lyDoKt, setLyDoKt] = useState('');
  const [fileScanKt, setFileScanKt] = useState('');
  const [duyetKtTarget, setDuyetKtTarget] = useState<{ kt: KhenThuongKyLuatPhanHoi; pheDuyet: boolean } | null>(null);

  // Transfer modal
  const [dcOpen, setDcOpen] = useState(false);
  const [khoaMoi, setKhoaMoi] = useState<KhoaPhongPhanHoi | null>(null);
  const [viTriMoi, setViTriMoi] = useState<ViTriViecLamPhanHoi | null>(null);
  const [ngayHieuLucDc, setNgayHieuLucDc] = useState(() => new Date().toISOString().slice(0, 10));
  const [soQuyetDinhDc, setSoQuyetDinhDc] = useState('');
  const [lyDoDc, setLyDoDc] = useState('');

  const [submitting, setSubmitting] = useState(false);

  const loadDetail = useCallback(async () => {
    if (!id) return;
    setLoading(true);
    setError('');
    try {
      setDetail(await hrApi.chiTietNhanVien(id));
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải hồ sơ nhân viên.');
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    void loadDetail();
  }, [loadDetail]);

  const searchKhoa = useCallback(async (q: string) => {
    const res = await hrApi.danhSachKhoaPhong({ tuKhoa: q, chiHoatDong: true, trang: 0, kichThuoc: 10 });
    return res.danhSach;
  }, []);

  const searchViTri = useCallback(async (q: string) => {
    const res = await hrApi.danhSachViTri({ tuKhoa: q, chiDangDung: true, trang: 0, kichThuoc: 10 });
    return res.danhSach;
  }, []);

  const handleSaveContract = async (e: FormEvent) => {
    e.preventDefault();
    if (!id) return;
    if (!soHopDong.trim()) {
      setToast({ type: 'error', message: 'Vui lòng nhập số hợp đồng.' });
      return;
    }
    setSubmitting(true);
    try {
      await hrApi.luuHopDong(id, {
        soHopDong: soHopDong.trim(),
        loaiHopDong,
        ngayKy,
        tuNgay: tuNgayHd,
        denNgay: denNgayHd || undefined,
        hopDongGocId: hopDongGocId || undefined,
        fileScan: fileScanHd || undefined,
      });
      setHdOpen(false);
      setSoHopDong('');
      setDenNgayHd('');
      setHopDongGocId('');
      setFileScanHd('');
      setToast({ type: 'success', message: 'Đã lưu hợp đồng lao động.' });
      await loadDetail();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Lưu hợp đồng thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  const handleTerminateContract = async (reason: string) => {
    if (!terminateTargetId) return;
    setSubmitting(true);
    try {
      await hrApi.chamDutHopDong(terminateTargetId, reason);
      setTerminateTargetId(null);
      setToast({ type: 'success', message: 'Đã chấm dứt hợp đồng lao động.' });
      await loadDetail();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Chấm dứt hợp đồng thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  const handleSaveLicense = async (e: FormEvent) => {
    e.preventDefault();
    if (!id) return;
    if (!soGiayPhep.trim() || !phamViHanhNghe.trim()) {
      setToast({ type: 'error', message: 'Vui lòng nhập đủ số giấy phép và phạm vi hành nghề.' });
      return;
    }
    setSubmitting(true);
    try {
      await hrApi.ghiGiayPhep(id, {
        soGiayPhep: soGiayPhep.trim(),
        phamViHanhNghe: phamViHanhNghe.trim(),
        noiCap: noiCap.trim() || undefined,
        ngayCap,
        ngayHetHan: ngayHetHan || undefined,
        fileScan: fileScanGp || undefined,
      });
      setGpOpen(false);
      setSoGiayPhep('');
      setPhamViHanhNghe('');
      setNgayHetHan('');
      setFileScanGp('');
      setToast({ type: 'success', message: 'Đã ghi giấy phép hành nghề ở trạng thái chờ xác minh.' });
      await loadDetail();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Ghi giấy phép thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  const handleVerifyLicense = async (reason: string) => {
    if (!verifyTarget) return;
    setSubmitting(true);
    try {
      await hrApi.xacMinhGiayPhep(verifyTarget.gp.id, verifyTarget.status, reason || undefined);
      setVerifyTarget(null);
      setToast({ type: 'success', message: 'Đã cập nhật trạng thái xác minh giấy phép.' });
      await loadDetail();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Cập nhật xác minh thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  const handleSaveCme = async (e: FormEvent) => {
    e.preventDefault();
    if (!id) return;
    const parsedTiet = Number(soTiet);
    if (!tenKhoaHoc.trim() || !Number.isFinite(parsedTiet) || parsedTiet <= 0) {
      setToast({ type: 'error', message: 'Vui lòng nhập tên khóa học và số tiết CME hợp lệ (> 0).' });
      return;
    }
    setSubmitting(true);
    try {
      await hrApi.ghiDaoTao(id, {
        tenKhoaHoc: tenKhoaHoc.trim(),
        donViToChuc: donViToChuc.trim() || undefined,
        tuNgay: tuNgayCme,
        denNgay: denNgayCme || undefined,
        soTiet: parsedTiet,
        soChungChi: soChungChi.trim() || undefined,
        fileScan: fileScanCme || undefined,
      });
      setCmeOpen(false);
      setTenKhoaHoc('');
      setDonViToChuc('');
      setSoChungChi('');
      setFileScanCme('');
      setToast({ type: 'success', message: 'Đã ghi nhận đào tạo liên tục CME.' });
      await loadDetail();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Ghi đào tạo CME thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  /**
   * Người thực hiện: Trần Hoàng Nam
   * Mục đích: Ghi đào tạo CME theo lớp cho nhiều nhân viên theo danh sách mã (BUG-HR-21)
   */
  const handleSaveCmeLop = async (e: FormEvent) => {
    e.preventDefault();
    const danhSach = Array.from(new Set(maNvDanhSach.split(/[\s,;]+/).map((m) => m.trim()).filter(Boolean)));
    const parsedTiet = Number(soTietLop);
    if (danhSach.length === 0 || !tenKhoaHocLop.trim() || !Number.isFinite(parsedTiet) || parsedTiet <= 0) {
      setToast({ type: 'error', message: 'Vui lòng nhập danh sách mã nhân viên, tên khóa học và số tiết CME hợp lệ (> 0).' });
      return;
    }
    if (danhSach.length > 200) {
      setToast({ type: 'error', message: 'Một lớp CME ghi tối đa 200 học viên.' });
      return;
    }
    setSubmitting(true);
    try {
      // Backend nhận nhanVienId: tra cứu từng mã nhân viên sang id, khớp đúng mã
      const danhSachHocVien: Array<{ nhanVienId: string }> = [];
      const khongTimThay: string[] = [];
      for (const ma of danhSach) {
        const res = await hrApi.danhSachNhanVien({ tuKhoa: ma, trang: 0, kichThuoc: 5 });
        const nv = res.danhSach.find((item) => item.maNhanVien.toLowerCase() === ma.toLowerCase());
        if (nv) danhSachHocVien.push({ nhanVienId: nv.id });
        else khongTimThay.push(ma);
      }
      if (khongTimThay.length > 0) {
        setToast({ type: 'error', message: `Không tìm thấy mã nhân viên: ${khongTimThay.join(', ')}.` });
        return;
      }
      const ketQua = await hrApi.ghiDaoTaoTheoLop({
        tenKhoaHoc: tenKhoaHocLop.trim(),
        donViToChuc: donViDaoTaoLop.trim() || undefined,
        tuNgay: ngayBatDauLop,
        denNgay: ngayKetThucLop || undefined,
        soTiet: parsedTiet,
        fileScan: fileScanCmeLop || undefined,
        danhSachHocVien,
      });
      setCmeLopOpen(false);
      setMaNvDanhSach('');
      setTenKhoaHocLop('');
      setDonViDaoTaoLop('');
      setNgayKetThucLop('');
      setFileScanCmeLop('');
      setToast({ type: 'success', message: `Đã ghi đào tạo CME theo lớp cho ${ketQua.soHocVien} nhân viên.` });
      await loadDetail();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Ghi đào tạo CME theo lớp thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  const handleSaveReward = async (e: FormEvent) => {
    e.preventDefault();
    if (!id) return;
    if (!hinhThuc.trim() || !soQuyetDinhKt.trim() || !lyDoKt.trim()) {
      setToast({ type: 'error', message: 'Vui lòng nhập đủ hình thức, số quyết định và lý do.' });
      return;
    }
    setSubmitting(true);
    try {
      await hrApi.ghiKhenThuongKyLuat(id, {
        loai: loaiKt,
        hinhThuc: hinhThuc.trim(),
        soQuyetDinh: soQuyetDinhKt.trim(),
        ngayQuyetDinh: ngayQuyetDinhKt,
        lyDo: lyDoKt.trim(),
        fileScan: fileScanKt || undefined,
      });
      setKtOpen(false);
      setHinhThuc('');
      setSoQuyetDinhKt('');
      setLyDoKt('');
      setFileScanKt('');
      setToast({ type: 'success', message: 'Đã lưu quyết định khen thưởng / kỷ luật.' });
      await loadDetail();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Lưu khen thưởng / kỷ luật thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  /**
   * Người thực hiện: Trần Hoàng Nam
   * Mục đích: Ban Giám đốc duyệt hoặc từ chối khen thưởng/kỷ luật đang Chờ duyệt (UC-HR-17, V4)
   */
  const handleDuyetKhenThuong = async (reason: string) => {
    if (!duyetKtTarget) return;
    setSubmitting(true);
    try {
      await hrApi.duyetKhenThuongKyLuat(
        duyetKtTarget.kt.id,
        duyetKtTarget.pheDuyet,
        duyetKtTarget.pheDuyet ? undefined : reason
      );
      setDuyetKtTarget(null);
      setToast({
        type: 'success',
        message: duyetKtTarget.pheDuyet
          ? 'Đã duyệt khen thưởng / kỷ luật.'
          : 'Đã từ chối khen thưởng / kỷ luật.',
      });
      await loadDetail();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Duyệt khen thưởng / kỷ luật thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  const handleTransfer = async (e: FormEvent) => {
    e.preventDefault();
    if (!id) return;
    if (!khoaMoi || !viTriMoi || !lyDoDc.trim()) {
      setToast({ type: 'error', message: 'Vui lòng chọn khoa mới, vị trí mới và nhập lý do điều chuyển.' });
      return;
    }
    setSubmitting(true);
    try {
      const dieuChuyen = await hrApi.dieuChuyenNhanVien(id, {
        khoaMoiId: khoaMoi.id,
        viTriMoiId: viTriMoi.id,
        ngayHieuLuc: ngayHieuLucDc,
        soQuyetDinh: soQuyetDinhDc.trim() || undefined,
        lyDo: lyDoDc.trim(),
      });
      setDcOpen(false);
      setKhoaMoi(null);
      setViTriMoi(null);
      setSoQuyetDinhDc('');
      setLyDoDc('');
      setToast({
        type: 'success',
        message: dieuChuyen.daApDung
          ? 'Đã điều chuyển công tác và ghi nhận sự kiện đồng bộ sang SYS.'
          : `Đã duyệt yêu cầu điều chuyển, chờ áp dụng từ ngày ${dieuChuyen.tuNgay}.`,
      });
      await loadDetail();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Điều chuyển nhân viên thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingState message="Đang tải hồ sơ nhân viên..." />;
  if (error || !detail) return <ErrorState message={error || 'Không tìm thấy hồ sơ.'} onRetry={() => void loadDetail()} />;

  const nv = detail.nhanVien;

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <Link to="/hr/nhan-vien" className="btn btn-ghost btn-sm" style={{ marginBottom: 8 }}>
            <ArrowLeft size={15} />
            <span>Quay lại danh sách nhân viên</span>
          </Link>
          <h1>
            {nv.hoTen} <span className="muted-text">({nv.maNhanVien})</span>
          </h1>
          <p className="muted-text">
            {nv.tenKhoaPhong || 'Chưa phân khoa'} · {nv.tenViTriViecLam || 'Chưa gắn vị trí'} · Tổng tiết CME:{' '}
            <strong>{detail.tongSoTietCme}</strong>
          </p>
        </div>
        <div className="inline-actions">
          <StatusBadge
            label={nhanTrangThaiNhanVien(nv.trangThai)}
            tone={
              nv.trangThai === 'DANG_LAM_VIEC'
                ? 'success'
                : nv.trangThai === 'TAM_DINH_CHI'
                  ? 'warning'
                  : nv.trangThai === 'DA_NGHI_VIEC'
                    ? 'danger'
                    : 'info'
            }
          />
          {hasPerm('HR-18') && nv.trangThai === 'DANG_LAM_VIEC' && (
            <button type="button" className="btn btn-primary" onClick={() => setDcOpen(true)}>
              <ArrowRightLeft size={16} />
              <span>Điều chuyển công tác</span>
            </button>
          )}
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="card">
        <div className="form-grid" style={{ gridTemplateColumns: 'repeat(4, minmax(0, 1fr))' }}>
          <div>
            <div className="muted-text">Ngày sinh / Giới tính</div>
            <strong>{nv.ngaySinh} ({nhanGioiTinh(nv.gioiTinh)})</strong>
          </div>
          <div>
            <div className="muted-text">Số CCCD</div>
            <strong><code>{nv.soCanCuoc}</code></strong>
          </div>
          <div>
            <div className="muted-text">Liên hệ</div>
            <strong>{nv.email || '-'} · {nv.soDienThoai || '-'}</strong>
          </div>
          <div>
            <div className="muted-text">Ngày vào làm / Địa chỉ</div>
            <strong>{detail.ngayVaoLam || '-'} · {detail.diaChi || '-'}</strong>
          </div>
        </div>
      </div>

      <div className="tabs">
        <button type="button" className={`tab-btn ${tab === 'overview' ? 'active' : ''}`} onClick={() => setTab('overview')}>
          Quá trình công tác & Trạng thái
        </button>
        {hasPerm('HR-06') && (
          <button type="button" className={`tab-btn ${tab === 'contracts' ? 'active' : ''}`} onClick={() => setTab('contracts')}>
            <FileSignature size={15} /> Hợp đồng ({detail.hopDong.length})
          </button>
        )}
        {(hasPerm('HR-10') || hasPerm('HR-11') || hasPerm('HR-13')) && (
          <button type="button" className={`tab-btn ${tab === 'licenses' ? 'active' : ''}`} onClick={() => setTab('licenses')}>
            <ShieldCheck size={15} /> Giấy phép ({detail.giayPhep.length}) & CME ({detail.tongSoTietCme} tiết)
          </button>
        )}
        {hasPerm('HR-17') && (
          <button type="button" className={`tab-btn ${tab === 'rewards' ? 'active' : ''}`} onClick={() => setTab('rewards')}>
            <Award size={15} /> Khen thưởng / Kỷ luật ({detail.khenThuongKyLuat.length})
          </button>
        )}
      </div>

      {tab === 'overview' && (
        <div className="page-stack">
          <div className="card">
            <div className="card-header">
              <h2>Quá trình công tác</h2>
            </div>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Khoa / Phòng</th>
                    <th>Vị trí việc làm</th>
                    <th>Từ ngày</th>
                    <th>Đến ngày</th>
                    <th>Số quyết định</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  {detail.quaTrinhCongTac.length === 0 ? (
                    <tr><td colSpan={6} className="muted-text">Chưa có lịch sử công tác.</td></tr>
                  ) : detail.quaTrinhCongTac.map((qt) => (
                    <tr key={qt.id}>
                      <td>{qt.tenKhoaPhong}</td>
                      <td>{qt.tenViTriViecLam}</td>
                      <td>{qt.tuNgay}</td>
                      <td>{qt.denNgay || 'Hiện tại'}</td>
                      <td>{qt.soQuyetDinh || '-'}</td>
                      <td><StatusBadge label={qt.daApDung ? 'Đã áp dụng' : 'Chờ đến ngày hiệu lực'} tone={qt.daApDung ? 'success' : 'warning'} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h2>Lịch sử biến động trạng thái nhân sự</h2>
            </div>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Thời điểm</th>
                    <th>Trạng thái cũ</th>
                    <th>Trạng thái mới</th>
                    <th>Số quyết định</th>
                  </tr>
                </thead>
                <tbody>
                  {detail.lichSuTrangThai.length === 0 ? (
                    <tr><td colSpan={4} className="muted-text">Chưa có biến động trạng thái.</td></tr>
                  ) : detail.lichSuTrangThai.map((ls) => (
                    <tr key={ls.id}>
                      <td>{new Date(ls.thoiDiem).toLocaleString('vi-VN')}</td>
                      <td><StatusBadge label={nhanTrangThaiNhanVien(ls.trangThaiCu)} tone="neutral" /></td>
                      <td><StatusBadge label={nhanTrangThaiNhanVien(ls.trangThaiMoi)} tone="info" /></td>
                      <td>{ls.soQuyetDinh || '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {tab === 'contracts' && (
        <div className="card">
          <div className="card-header">
            <h2>Danh sách hợp đồng lao động (UC-HR-06)</h2>
            {hasPerm('HR-06') && (
              <button type="button" className="btn btn-primary btn-sm" onClick={() => setHdOpen(true)}>
                <Plus size={15} />
                <span>Thêm / Gia hạn hợp đồng</span>
              </button>
            )}
          </div>
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Số hợp đồng</th>
                  <th>Loại hợp đồng</th>
                  <th>Ngày ký</th>
                  <th>Hiệu lực</th>
                  <th>Trạng thái</th>
                  <th>Lý do chấm dứt</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {detail.hopDong.length === 0 ? (
                  <tr><td colSpan={7} className="muted-text">Chưa có hợp đồng lao động.</td></tr>
                ) : detail.hopDong.map((hd) => (
                  <tr key={hd.id}>
                    <td>
                      <code>{hd.soHopDong}</code>
                      {hd.fileScan && <div className="muted-text">Scan: {hd.fileScan}</div>}
                    </td>
                    <td>{nhanLoaiHopDong(hd.loaiHopDong)}</td>
                    <td>{hd.ngayKy}</td>
                    <td>{hd.tuNgay} → {hd.denNgay || 'Vô thời hạn'}</td>
                    <td>
                      <StatusBadge
                        label={nhanTrangThaiHopDong(hd.trangThai)}
                        tone={hd.trangThai === 'HIEU_LUC' ? 'success' : hd.trangThai === 'CHAM_DUT' ? 'danger' : 'warning'}
                      />
                    </td>
                    <td>{hd.lyDoChamDut || '-'}</td>
                    <td>
                      {hasPerm('HR-06') && hd.trangThai === 'HIEU_LUC' && (
                        <div className="row-actions">
                          <button
                            type="button"
                            className="btn btn-ghost btn-sm"
                            onClick={() => {
                              setHopDongGocId(hd.id);
                              setHdOpen(true);
                            }}
                          >
                            Gia hạn
                          </button>
                          <button
                            type="button"
                            className="btn btn-ghost btn-sm danger-text"
                            onClick={() => setTerminateTargetId(hd.id)}
                          >
                            Chấm dứt
                          </button>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'licenses' && (
        <div className="page-stack">
          <div className="card">
            <div className="card-header">
              <h2>Giấy phép hành nghề (UC-HR-10, 11)</h2>
              {hasPerm('HR-10') && (
                <button type="button" className="btn btn-primary btn-sm" onClick={() => setGpOpen(true)}>
                  <Plus size={15} />
                  <span>Ghi giấy phép mới</span>
                </button>
              )}
            </div>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Số giấy phép</th>
                    <th>Phạm vi hành nghề</th>
                    <th>Ngày cấp / Hết hạn</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {detail.giayPhep.length === 0 ? (
                    <tr><td colSpan={5} className="muted-text">Chưa có giấy phép hành nghề.</td></tr>
                  ) : detail.giayPhep.map((gp) => (
                    <tr key={gp.id}>
                      <td>
                        <code>{gp.soGiayPhep}</code>
                        {gp.fileScan && <div className="muted-text">Scan: {gp.fileScan}</div>}
                      </td>
                      <td>{gp.phamViHanhNghe}</td>
                      <td>{gp.ngayCap} → {gp.ngayHetHan || 'Không thời hạn'}</td>
                      <td>
                        <StatusBadge
                          label={nhanTrangThaiGiayPhep(gp.trangThaiXacMinh)}
                          tone={
                            gp.trangThaiXacMinh === 'DA_XAC_MINH'
                              ? 'success'
                              : gp.trangThaiXacMinh === 'CHO_XAC_MINH'
                                ? 'warning'
                                : 'danger'
                          }
                        />
                      </td>
                      <td>
                        {hasPerm('HR-11') && (
                          <div className="row-actions">
                            {gp.trangThaiXacMinh === 'CHO_XAC_MINH' && (
                              <>
                                <button
                                  type="button"
                                  className="btn btn-primary btn-sm"
                                  onClick={() => setVerifyTarget({ gp, status: 'DA_XAC_MINH' })}
                                >
                                  <CheckCircle size={14} /> Xác minh
                                </button>
                                <button
                                  type="button"
                                  className="btn btn-secondary btn-sm danger-text"
                                  onClick={() => setVerifyTarget({ gp, status: 'TU_CHOI' })}
                                >
                                  <XCircle size={14} /> Từ chối
                                </button>
                              </>
                            )}
                            {gp.trangThaiXacMinh === 'DA_XAC_MINH' && (
                              <button
                                type="button"
                                className="btn btn-ghost btn-sm danger-text"
                                onClick={() => setVerifyTarget({ gp, status: 'THU_HOI' })}
                              >
                                Thu hồi
                              </button>
                            )}
                          </div>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h2>
                <BookOpen size={18} /> Đào tạo liên tục CME · Tổng tích lũy: {detail.tongSoTietCme} tiết (UC-HR-13)
              </h2>
              {hasPerm('HR-13') && (
                <div className="row-actions">
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    onClick={() => {
                      setMaNvDanhSach(nv.maNhanVien);
                      setCmeLopOpen(true);
                    }}
                  >
                    <Users size={15} />
                    <span>Ghi CME theo lớp</span>
                  </button>
                  <button type="button" className="btn btn-primary btn-sm" onClick={() => setCmeOpen(true)}>
                    <Plus size={15} />
                    <span>Ghi đào tạo CME</span>
                  </button>
                </div>
              )}
            </div>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Tên khóa học</th>
                    <th>Đơn vị tổ chức</th>
                    <th>Thời gian</th>
                    <th>Số tiết</th>
                    <th>Số chứng chỉ</th>
                  </tr>
                </thead>
                <tbody>
                  {detail.daoTao.length === 0 ? (
                    <tr><td colSpan={5} className="muted-text">Chưa có khóa đào tạo CME nào được ghi nhận.</td></tr>
                  ) : detail.daoTao.map((dt) => (
                    <tr key={dt.id}>
                      <td>
                      <strong>{dt.tenKhoaHoc}</strong>
                      {dt.fileScan && <div className="muted-text">Scan: {dt.fileScan}</div>}
                    </td>
                      <td>{dt.donViToChuc || '-'}</td>
                      <td>{dt.tuNgay}{dt.denNgay ? ` → ${dt.denNgay}` : ''}</td>
                      <td><strong>{dt.soTiet}</strong></td>
                      <td>{dt.soChungChi || '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {tab === 'rewards' && (
        <div className="card">
          <div className="card-header">
            <h2>Khen thưởng & Kỷ luật (UC-HR-17)</h2>
            {hasPerm('HR-17') && (
              <button type="button" className="btn btn-primary btn-sm" onClick={() => setKtOpen(true)}>
                <Plus size={15} />
                <span>Ghi quyết định</span>
              </button>
            )}
          </div>
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Loại</th>
                  <th>Hình thức</th>
                  <th>Số quyết định</th>
                  <th>Ngày quyết định</th>
                  <th>Lý do</th>
                  <th>Người ký</th>
                  <th>Trạng thái duyệt</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {detail.khenThuongKyLuat.length === 0 ? (
                  <tr><td colSpan={8} className="muted-text">Chưa có dữ liệu khen thưởng / kỷ luật.</td></tr>
                ) : detail.khenThuongKyLuat.map((kt) => (
                  <tr key={kt.id}>
                    <td>
                      <StatusBadge
                        label={nhanLoaiKhenThuongKyLuat(kt.loai)}
                        tone={kt.loai === 'KHEN_THUONG' ? 'success' : 'danger'}
                      />
                    </td>
                    <td>
                      <strong>{kt.hinhThuc}</strong>
                      {kt.fileScan && <div className="muted-text">Scan: {kt.fileScan}</div>}
                    </td>
                    <td><code>{kt.soQuyetDinh}</code></td>
                    <td>{kt.ngayQuyetDinh}</td>
                    <td>{kt.lyDo}</td>
                    <td>{kt.tenNguoiKy || '-'}</td>
                    <td>
                      <StatusBadge
                        label={nhanTrangThaiKhenThuongKyLuat(kt.trangThai)}
                        tone={kt.trangThai === 'DA_DUYET' ? 'success' : kt.trangThai === 'TU_CHOI' ? 'danger' : 'warning'}
                      />
                      {kt.trangThai === 'TU_CHOI' && kt.lyDoTuChoi && (
                        <div className="muted-text">{kt.lyDoTuChoi}</div>
                      )}
                      {kt.trangThai === 'DA_DUYET' && kt.tenNguoiDuyet && (
                        <div className="muted-text">Duyệt: {kt.tenNguoiDuyet}</div>
                      )}
                    </td>
                    <td>
                      {hasPerm('HR-15') && kt.trangThai === 'CHO_DUYET' && (
                        <div className="inline-actions">
                          <button
                            type="button"
                            className="btn btn-secondary btn-sm"
                            onClick={() => setDuyetKtTarget({ kt, pheDuyet: true })}
                          >
                            <CheckCircle size={14} /> Duyệt
                          </button>
                          <button
                            type="button"
                            className="btn btn-secondary btn-sm"
                            onClick={() => setDuyetKtTarget({ kt, pheDuyet: false })}
                          >
                            <XCircle size={14} /> Từ chối
                          </button>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {hdOpen && (
        <HrModal title={hopDongGocId ? 'Gia hạn hợp đồng lao động' : 'Thêm hợp đồng lao động'} onClose={() => setHdOpen(false)}>
            <form onSubmit={(e) => void handleSaveContract(e)} className="modal-body">
              <div className="form-grid">
                <div className="form-group">
                  <label className="form-label">Số hợp đồng <span className="required">*</span></label>
                  <input type="text" className="form-control" value={soHopDong} onChange={(e) => setSoHopDong(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Loại hợp đồng</label>
                  <select className="form-control" value={loaiHopDong} onChange={(e) => setLoaiHopDong(e.target.value as LoaiHopDong)}>
                    <option value="XAC_DINH_THOI_HAN">Xác định thời hạn</option>
                    <option value="KHONG_XAC_DINH_THOI_HAN">Không xác định thời hạn</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Ngày ký</label>
                  <input type="date" className="form-control" value={ngayKy} onChange={(e) => setNgayKy(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Hiệu lực từ ngày</label>
                  <input type="date" className="form-control" value={tuNgayHd} onChange={(e) => setTuNgayHd(e.target.value)} />
                </div>
                {loaiHopDong === 'XAC_DINH_THOI_HAN' && (
                  <div className="form-group">
                    <label className="form-label">Đến ngày</label>
                    <input type="date" className="form-control" value={denNgayHd} onChange={(e) => setDenNgayHd(e.target.value)} />
                  </div>
                )}
                <FileScanField value={fileScanHd} onChange={setFileScanHd} label="Tệp scan hợp đồng (PDF/ảnh)" />
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setHdOpen(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>Lưu hợp đồng</button>
              </div>
            </form>
        </HrModal>
      )}

      {gpOpen && (
        <HrModal title="Ghi giấy phép hành nghề" onClose={() => setGpOpen(false)}>
            <form onSubmit={(e) => void handleSaveLicense(e)} className="modal-body">
              <div className="form-grid">
                <div className="form-group">
                  <label className="form-label">Số giấy phép <span className="required">*</span></label>
                  <input type="text" className="form-control" value={soGiayPhep} onChange={(e) => setSoGiayPhep(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Nơi cấp</label>
                  <input type="text" className="form-control" value={noiCap} onChange={(e) => setNoiCap(e.target.value)} />
                </div>
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="form-label">Phạm vi hành nghề <span className="required">*</span></label>
                  <input type="text" className="form-control" value={phamViHanhNghe} onChange={(e) => setPhamViHanhNghe(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Ngày cấp</label>
                  <input type="date" className="form-control" value={ngayCap} onChange={(e) => setNgayCap(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Ngày hết hạn</label>
                  <input type="date" className="form-control" value={ngayHetHan} onChange={(e) => setNgayHetHan(e.target.value)} />
                </div>
                <FileScanField value={fileScanGp} onChange={setFileScanGp} label="Tệp scan giấy phép (PDF/ảnh)" />
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setGpOpen(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>Lưu giấy phép</button>
              </div>
            </form>
        </HrModal>
      )}

      {cmeOpen && (
        <HrModal title="Ghi nhận đào tạo liên tục (CME)" onClose={() => setCmeOpen(false)}>
            <form onSubmit={(e) => void handleSaveCme(e)} className="modal-body">
              <div className="form-grid">
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="form-label">Tên khóa học <span className="required">*</span></label>
                  <input type="text" className="form-control" value={tenKhoaHoc} onChange={(e) => setTenKhoaHoc(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Đơn vị tổ chức</label>
                  <input type="text" className="form-control" value={donViToChuc} onChange={(e) => setDonViToChuc(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Số tiết CME <span className="required">*</span></label>
                  <input type="number" min={1} className="form-control" value={soTiet} onChange={(e) => setSoTiet(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Từ ngày</label>
                  <input type="date" className="form-control" value={tuNgayCme} onChange={(e) => setTuNgayCme(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Đến ngày</label>
                  <input type="date" className="form-control" value={denNgayCme} onChange={(e) => setDenNgayCme(e.target.value)} />
                </div>
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="form-label">Số chứng chỉ</label>
                  <input type="text" className="form-control" value={soChungChi} onChange={(e) => setSoChungChi(e.target.value)} />
                </div>
                <FileScanField value={fileScanCme} onChange={setFileScanCme} label="Tệp scan chứng chỉ CME (PDF/ảnh)" />
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setCmeOpen(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>Lưu đào tạo CME</button>
              </div>
            </form>
        </HrModal>
      )}

      {cmeLopOpen && (
        <HrModal title="Ghi đào tạo CME theo lớp" onClose={() => setCmeLopOpen(false)}>
          <form onSubmit={(e) => void handleSaveCmeLop(e)} className="modal-body">
            <div className="form-grid">
              <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                <label className="form-label">Danh sách mã nhân viên <span className="required">*</span></label>
                <textarea
                  className="form-control"
                  rows={4}
                  value={maNvDanhSach}
                  onChange={(e) => setMaNvDanhSach(e.target.value)}
                  placeholder="Mỗi mã một dòng, hoặc cách nhau bằng dấu phẩy. Ví dụ: NV001, NV002"
                />
                <div className="muted-text" style={{ marginTop: 6 }}>
                  Đã nhập {Array.from(new Set(maNvDanhSach.split(/[\s,;]+/).filter(Boolean))).length} mã nhân viên.
                </div>
              </div>
              <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                <label className="form-label">Tên khóa học <span className="required">*</span></label>
                <input type="text" className="form-control" value={tenKhoaHocLop} onChange={(e) => setTenKhoaHocLop(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Đơn vị đào tạo</label>
                <input type="text" className="form-control" value={donViDaoTaoLop} onChange={(e) => setDonViDaoTaoLop(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Số tiết CME <span className="required">*</span></label>
                <input type="number" min={1} className="form-control" value={soTietLop} onChange={(e) => setSoTietLop(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Ngày bắt đầu</label>
                <input type="date" className="form-control" value={ngayBatDauLop} onChange={(e) => setNgayBatDauLop(e.target.value)} />
              </div>
              <div className="form-group">
                <label className="form-label">Ngày kết thúc</label>
                <input type="date" className="form-control" value={ngayKetThucLop} onChange={(e) => setNgayKetThucLop(e.target.value)} />
              </div>
              <FileScanField value={fileScanCmeLop} onChange={setFileScanCmeLop} label="Tệp scan chứng chỉ CME (PDF/ảnh)" />
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-secondary" onClick={() => setCmeLopOpen(false)}>Hủy</button>
              <button type="submit" className="btn btn-primary" disabled={submitting}>Lưu CME theo lớp</button>
            </div>
          </form>
        </HrModal>
      )}

      {ktOpen && (
        <HrModal title="Ghi khen thưởng / kỷ luật" onClose={() => setKtOpen(false)}>
            <form onSubmit={(e) => void handleSaveReward(e)} className="modal-body">
              <div className="form-grid">
                <div className="form-group">
                  <label className="form-label">Phân loại</label>
                  <select className="form-control" value={loaiKt} onChange={(e) => setLoaiKt(e.target.value as LoaiKhenThuongKyLuat)}>
                    <option value="KHEN_THUONG">Khen thưởng</option>
                    <option value="KY_LUAT">Kỷ luật</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Số quyết định <span className="required">*</span></label>
                  <input type="text" className="form-control" value={soQuyetDinhKt} onChange={(e) => setSoQuyetDinhKt(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Hình thức <span className="required">*</span></label>
                  <input type="text" className="form-control" value={hinhThuc} onChange={(e) => setHinhThuc(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Ngày quyết định</label>
                  <input type="date" className="form-control" value={ngayQuyetDinhKt} onChange={(e) => setNgayQuyetDinhKt(e.target.value)} />
                </div>
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="form-label">Lý do <span className="required">*</span></label>
                  <textarea className="form-control" rows={3} value={lyDoKt} onChange={(e) => setLyDoKt(e.target.value)} />
                </div>
                <FileScanField value={fileScanKt} onChange={setFileScanKt} label="Tệp scan quyết định (PDF/ảnh)" />
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setKtOpen(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>Lưu quyết định</button>
              </div>
            </form>
        </HrModal>
      )}

      {dcOpen && (
        <HrModal title="Điều chuyển công tác (UC-HR-18)" onClose={() => setDcOpen(false)}>
            <form onSubmit={(e) => void handleTransfer(e)} className="modal-body">
              <div className="form-grid">
                <SearchableAutocomplete
                  label="Khoa / Phòng mới"
                  required
                  value={khoaMoi}
                  onChange={setKhoaMoi}
                  onSearch={searchKhoa}
                  getKey={(k) => k.id}
                  getLabel={(k) => k.tenKhoa}
                  renderOption={(k) => <div><strong>{k.tenKhoa}</strong> ({k.maKhoa})</div>}
                />
                <SearchableAutocomplete
                  label="Vị trí việc làm mới"
                  required
                  value={viTriMoi}
                  onChange={setViTriMoi}
                  onSearch={searchViTri}
                  getKey={(v) => v.id}
                  getLabel={(v) => v.tenViTri}
                  renderOption={(v) => <div><strong>{v.tenViTri}</strong> ({v.maViTri})</div>}
                />
                <div className="form-group">
                  <label className="form-label">Ngày hiệu lực</label>
                  <input type="date" className="form-control" value={ngayHieuLucDc} onChange={(e) => setNgayHieuLucDc(e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Số quyết định</label>
                  <input type="text" className="form-control" value={soQuyetDinhDc} onChange={(e) => setSoQuyetDinhDc(e.target.value)} />
                </div>
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="form-label">Lý do điều chuyển <span className="required">*</span></label>
                  <textarea className="form-control" rows={3} value={lyDoDc} onChange={(e) => setLyDoDc(e.target.value)} />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setDcOpen(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>Xác nhận điều chuyển</button>
              </div>
            </form>
        </HrModal>
      )}

      <ConfirmModal
        open={!!terminateTargetId}
        title="Chấm dứt hợp đồng lao động"
        description="Hợp đồng sẽ chuyển sang trạng thái Đã chấm dứt và lưu lịch sử không thể hoàn tác."
        confirmLabel="Chấm dứt hợp đồng"
        danger
        requireReason
        reasonLabel="Lý do chấm dứt hợp đồng"
        submitting={submitting}
        onConfirm={(r) => void handleTerminateContract(r)}
        onCancel={() => setTerminateTargetId(null)}
      />

      <ConfirmModal
        open={!!verifyTarget}
        title={
          verifyTarget?.status === 'DA_XAC_MINH'
            ? 'Xác minh giấy phép hành nghề'
            : verifyTarget?.status === 'TU_CHOI'
              ? 'Từ chối giấy phép hành nghề'
              : 'Thu hồi giấy phép hành nghề'
        }
        description={
          <span>
            Giấy phép <strong>{verifyTarget?.gp.soGiayPhep}</strong> của <strong>{nv.hoTen}</strong>.
          </span>
        }
        confirmLabel={
          verifyTarget?.status === 'DA_XAC_MINH'
            ? 'Xác minh'
            : verifyTarget?.status === 'TU_CHOI'
              ? 'Từ chối'
              : 'Thu hồi'
        }
        danger={verifyTarget?.status !== 'DA_XAC_MINH'}
        requireReason={verifyTarget?.status !== 'DA_XAC_MINH'}
        reasonLabel="Lý do từ chối / thu hồi"
        submitting={submitting}
        onConfirm={(r) => void handleVerifyLicense(r)}
        onCancel={() => setVerifyTarget(null)}
      />

      <ConfirmModal
        open={!!duyetKtTarget}
        title={duyetKtTarget?.pheDuyet ? 'Duyệt khen thưởng / kỷ luật' : 'Từ chối khen thưởng / kỷ luật'}
        description={
          <span>
            Quyết định <strong>{duyetKtTarget?.kt.soQuyetDinh}</strong> ({duyetKtTarget?.kt.hinhThuc}) của{' '}
            <strong>{nv.hoTen}</strong>. Người duyệt phải khác người lập bản ghi (bốn mắt V4).
          </span>
        }
        confirmLabel={duyetKtTarget?.pheDuyet ? 'Duyệt' : 'Từ chối'}
        danger={!duyetKtTarget?.pheDuyet}
        requireReason={!duyetKtTarget?.pheDuyet}
        reasonLabel="Lý do từ chối"
        submitting={submitting}
        onConfirm={(r) => void handleDuyetKhenThuong(r)}
        onCancel={() => setDuyetKtTarget(null)}
      />
    </div>
  );
}
