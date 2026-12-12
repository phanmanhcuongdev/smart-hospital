/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Định nghĩa các kiểu dữ liệu yêu cầu và phản hồi cho toàn bộ 19 use case module HR
 */

export type GioiTinh = 'NAM' | 'NU';
export type TrangThaiNhanVien = 'CHO_NHAN_VIEC' | 'DANG_LAM_VIEC' | 'TAM_DINH_CHI' | 'DA_NGHI_VIEC';
export type LoaiKhoa = 'LAM_SANG' | 'CAN_LAM_SANG' | 'HANH_CHINH';
export type LoaiHopDong = 'XAC_DINH_THOI_HAN' | 'KHONG_XAC_DINH_THOI_HAN';
export type TrangThaiHopDong = 'HIEU_LUC' | 'HET_HAN' | 'CHAM_DUT';
export type TrangThaiGiayPhep = 'CHO_XAC_MINH' | 'DA_XAC_MINH' | 'TU_CHOI' | 'THU_HOI';
export type LoaiQuyetDinh = 'TIEP_NHAN' | 'DINH_CHI' | 'CHO_TRO_LAI' | 'NGHI_VIEC' | 'DIEU_CHUYEN';
export type TrangThaiQuyetDinh = 'DU_THAO' | 'DA_DUYET' | 'DA_AP_DUNG' | 'DA_THU_HOI';
export type LoaiKhenThuongKyLuat = 'KHEN_THUONG' | 'KY_LUAT';
export type TrangThaiKhenThuongKyLuat = 'CHO_DUYET' | 'DA_DUYET' | 'TU_CHOI';

export interface NhanVienTomTatPhanHoi {
  id: string;
  maNhanVien: string;
  hoTen: string;
  ngaySinh: string;
  gioiTinh: GioiTinh;
  soCanCuoc: string;
  email: string | null;
  soDienThoai: string | null;
  khoaPhongId: string | null;
  tenKhoaPhong: string | null;
  viTriViecLamId: string | null;
  tenViTriViecLam: string | null;
  trangThai: TrangThaiNhanVien;
  phienBan: number;
}

export interface QuaTrinhCongTacPhanHoi {
  id: string;
  khoaPhongId: string;
  tenKhoaPhong: string;
  viTriViecLamId: string;
  tenViTriViecLam: string;
  tuNgay: string;
  denNgay: string | null;
  soQuyetDinh: string | null;
  daApDung: boolean;
}

export interface LichSuTrangThaiPhanHoi {
  id: string;
  trangThaiCu: string;
  trangThaiMoi: string;
  thoiDiem: string;
  soQuyetDinh: string | null;
}

export interface HopDongPhanHoi {
  id: string;
  soHopDong: string;
  loaiHopDong: LoaiHopDong;
  ngayKy: string;
  tuNgay: string;
  denNgay: string | null;
  trangThai: TrangThaiHopDong;
  lyDoChamDut: string | null;
  hopDongGocId: string | null;
  fileScan: string | null;
}

export interface GiayPhepPhanHoi {
  id: string;
  nhanVienId: string;
  maNhanVien: string;
  hoTenNhanVien: string;
  tenKhoaPhong: string | null;
  soGiayPhep: string;
  phamViHanhNghe: string;
  noiCap: string | null;
  ngayCap: string;
  ngayHetHan: string | null;
  trangThaiXacMinh: TrangThaiGiayPhep;
  lyDoThuHoi: string | null;
  fileScan: string | null;
  soNgayConLai: number | null;
  mucCanhBao: string | null;
}

export interface DaoTaoPhanHoi {
  id: string;
  tenKhoaHoc: string;
  donViToChuc: string | null;
  tuNgay: string;
  denNgay: string | null;
  soTiet: number;
  soChungChi: string | null;
  fileScan: string | null;
}

export interface KhenThuongKyLuatPhanHoi {
  id: string;
  loai: LoaiKhenThuongKyLuat;
  hinhThuc: string;
  soQuyetDinh: string;
  ngayQuyetDinh: string;
  lyDo: string;
  tenNguoiKy: string | null;
  fileScan: string | null;
  trangThai: TrangThaiKhenThuongKyLuat;
  tenNguoiDuyet: string | null;
  ngayDuyet: string | null;
  lyDoTuChoi: string | null;
}

export interface NhanVienChiTietPhanHoi {
  nhanVien: NhanVienTomTatPhanHoi;
  diaChi: string | null;
  ngayVaoLam: string | null;
  quaTrinhCongTac: QuaTrinhCongTacPhanHoi[];
  lichSuTrangThai: LichSuTrangThaiPhanHoi[];
  hopDong: HopDongPhanHoi[];
  giayPhep: GiayPhepPhanHoi[];
  daoTao: DaoTaoPhanHoi[];
  tongSoTietCme: number;
  khenThuongKyLuat: KhenThuongKyLuatPhanHoi[];
}

export interface NhanVienChinhSuaPhanHoi {
  nhanVien: NhanVienTomTatPhanHoi;
  diaChi: string | null;
  ngayVaoLam: string | null;
}

export interface KhoaPhongPhanHoi {
  id: string;
  maKhoa: string;
  tenKhoa: string;
  loaiKhoa: LoaiKhoa;
  dangHoatDong: boolean;
  soNhanVienDangLam: number;
  phienBan: number;
}

export interface ViTriViecLamPhanHoi {
  id: string;
  maViTri: string;
  tenViTri: string;
  canGiayPhep: boolean;
  vaiTroMacDinh: string | null;
  dangDung: boolean;
  phienBan: number;
}

export interface QuyetDinhNhanSuPhanHoi {
  id: string;
  soQuyetDinh: string;
  nhanVienId: string;
  maNhanVien: string;
  hoTenNhanVien: string;
  loaiQuyetDinh: LoaiQuyetDinh;
  ngayHieuLuc: string;
  lyDo: string;
  khoaMoiId: string | null;
  tenKhoaMoi: string | null;
  viTriMoiId: string | null;
  tenViTriMoi: string | null;
  trangThai: TrangThaiQuyetDinh;
  nguoiSoanId: string;
  tenNguoiSoan: string;
  tenNguoiDuyet: string | null;
  lyDoThuHoi: string | null;
  daApDung: boolean;
  ngayTao: string;
}

export interface BaoCaoNhanLucPhanHoi {
  tongNhanVien: number;
  dangLamViec: number;
  tamDinhChi: number;
  daNghiViec: number;
  choNhanViec: number;
  soCoGiayPhepHopLe: number;
  soSapHetHan90Ngay: number;
  theoKhoa: Array<{ ten: string; soLuong: number }>;
  theoViTri: Array<{ ten: string; soLuong: number }>;
}

export interface DaoTaoTheoLopYeuCau {
  tenKhoaHoc: string;
  donViToChuc?: string;
  tuNgay: string;
  denNgay?: string;
  soTiet: number;
  fileScan?: string;
  danhSachHocVien: Array<{ nhanVienId: string; soChungChi?: string }>;
}

export interface DaoTaoTheoLopPhanHoi {
  tenKhoaHoc: string;
  soHocVien: number;
  danhSachHocVien: unknown[];
}
