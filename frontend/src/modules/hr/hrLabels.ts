import {
  GioiTinh,
  LoaiHopDong,
  LoaiKhenThuongKyLuat,
  LoaiKhoa,
  LoaiQuyetDinh,
  TrangThaiGiayPhep,
  TrangThaiHopDong,
  TrangThaiKhenThuongKyLuat,
  TrangThaiNhanVien,
  TrangThaiQuyetDinh,
} from './hrTypes';

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Nhãn tiếng Việt dùng chung cho các enum HR, tránh hiển thị mã kỹ thuật (BUG-HR-22)
 */

function nhanTuBang(bang: Record<string, string>, giaTri: string | null | undefined): string {
  if (!giaTri) return '—';
  return bang[giaTri] ?? giaTri.replace(/_/g, ' ').toLowerCase().replace(/^./, (c) => c.toUpperCase());
}

const NHAN_GIOI_TINH: Record<GioiTinh, string> = {
  NAM: 'Nam',
  NU: 'Nữ',
};

const NHAN_TRANG_THAI_NHAN_VIEN: Record<TrangThaiNhanVien, string> = {
  CHO_NHAN_VIEC: 'Chờ nhận việc',
  DANG_LAM_VIEC: 'Đang làm việc',
  TAM_DINH_CHI: 'Tạm đình chỉ',
  DA_NGHI_VIEC: 'Đã nghỉ việc',
};

const NHAN_LOAI_KHOA: Record<LoaiKhoa, string> = {
  LAM_SANG: 'Lâm sàng',
  CAN_LAM_SANG: 'Cận lâm sàng',
  HANH_CHINH: 'Hành chính',
};

const NHAN_LOAI_HOP_DONG: Record<LoaiHopDong, string> = {
  XAC_DINH_THOI_HAN: 'Xác định thời hạn',
  KHONG_XAC_DINH_THOI_HAN: 'Không xác định thời hạn',
};

const NHAN_TRANG_THAI_HOP_DONG: Record<TrangThaiHopDong, string> = {
  HIEU_LUC: 'Đang hiệu lực',
  HET_HAN: 'Đã hết hạn',
  CHAM_DUT: 'Đã chấm dứt',
};

const NHAN_TRANG_THAI_GIAY_PHEP: Record<TrangThaiGiayPhep, string> = {
  CHO_XAC_MINH: 'Chờ xác minh',
  DA_XAC_MINH: 'Đã xác minh',
  TU_CHOI: 'Bị từ chối',
  THU_HOI: 'Đã thu hồi',
};

const NHAN_LOAI_QUYET_DINH: Record<LoaiQuyetDinh, string> = {
  TIEP_NHAN: 'Tiếp nhận',
  DINH_CHI: 'Đình chỉ',
  CHO_TRO_LAI: 'Cho trở lại làm việc',
  NGHI_VIEC: 'Nghỉ việc',
  DIEU_CHUYEN: 'Điều chuyển',
};

const NHAN_TRANG_THAI_QUYET_DINH: Record<TrangThaiQuyetDinh, string> = {
  DU_THAO: 'Chờ duyệt (dự thảo)',
  DA_DUYET: 'Đã duyệt',
  DA_AP_DUNG: 'Đã duyệt & áp dụng',
  DA_THU_HOI: 'Đã thu hồi / từ chối',
};

const NHAN_LOAI_KHEN_THUONG_KY_LUAT: Record<LoaiKhenThuongKyLuat, string> = {
  KHEN_THUONG: 'Khen thưởng',
  KY_LUAT: 'Kỷ luật',
};

const NHAN_TRANG_THAI_KHEN_THUONG_KY_LUAT: Record<TrangThaiKhenThuongKyLuat, string> = {
  CHO_DUYET: 'Chờ duyệt',
  DA_DUYET: 'Đã duyệt',
  TU_CHOI: 'Bị từ chối',
};

export const nhanGioiTinh = (v: GioiTinh | string | null | undefined) => nhanTuBang(NHAN_GIOI_TINH, v);
export const nhanTrangThaiNhanVien = (v: TrangThaiNhanVien | string | null | undefined) =>
  nhanTuBang(NHAN_TRANG_THAI_NHAN_VIEN, v);
export const nhanLoaiKhoa = (v: LoaiKhoa | string | null | undefined) => nhanTuBang(NHAN_LOAI_KHOA, v);
export const nhanLoaiHopDong = (v: LoaiHopDong | string | null | undefined) => nhanTuBang(NHAN_LOAI_HOP_DONG, v);
export const nhanTrangThaiHopDong = (v: TrangThaiHopDong | string | null | undefined) =>
  nhanTuBang(NHAN_TRANG_THAI_HOP_DONG, v);
export const nhanTrangThaiGiayPhep = (v: TrangThaiGiayPhep | string | null | undefined) =>
  nhanTuBang(NHAN_TRANG_THAI_GIAY_PHEP, v);
export const nhanLoaiQuyetDinh = (v: LoaiQuyetDinh | string | null | undefined) =>
  nhanTuBang(NHAN_LOAI_QUYET_DINH, v);
export const nhanTrangThaiQuyetDinh = (v: TrangThaiQuyetDinh | string | null | undefined) =>
  nhanTuBang(NHAN_TRANG_THAI_QUYET_DINH, v);
export const nhanLoaiKhenThuongKyLuat = (v: LoaiKhenThuongKyLuat | string | null | undefined) =>
  nhanTuBang(NHAN_LOAI_KHEN_THUONG_KY_LUAT, v);
export const nhanTrangThaiKhenThuongKyLuat = (v: TrangThaiKhenThuongKyLuat | string | null | undefined) =>
  nhanTuBang(NHAN_TRANG_THAI_KHEN_THUONG_KY_LUAT, v);

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Hiển thị mức cảnh báo giấy phép bằng tiếng Việt, giữ nguyên nếu backend đã trả nhãn tiếng Việt
 */
export function nhanMucCanhBao(mucCanhBao: string | null | undefined, soNgayConLai: number | null | undefined): string {
  if (mucCanhBao) {
    if (!mucCanhBao.includes('_')) return mucCanhBao;
    const so = mucCanhBao.match(/\d+/)?.[0];
    if (mucCanhBao.includes('QUA_HAN') || mucCanhBao.includes('HET_HAN') && (soNgayConLai ?? 0) < 0) {
      return so ? `Đã quá hạn ${so} ngày` : 'Đã hết hạn';
    }
    return so ? `Còn ${so} ngày` : 'Sắp hết hạn';
  }
  if (soNgayConLai === null || soNgayConLai === undefined) return '—';
  return soNgayConLai < 0 ? `Đã quá hạn ${Math.abs(soNgayConLai)} ngày` : `Còn ${soNgayConLai} ngày`;
}
