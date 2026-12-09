import { PhamViQuyen } from '../../common/types/api';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Định nghĩa các kiểu dữ liệu yêu cầu và phản hồi cho toàn bộ 16 use case module SYS
 */

export type TrangThaiTaiKhoan = 'HOAT_DONG' | 'KHOA_TAM' | 'DA_KHOA';
export type TrangThaiPhien = 'DANG_MO' | 'DA_DANG_XUAT' | 'HET_HAN' | 'BI_HUY';
export type TrangThaiGanVaiTro = 'HIEU_LUC' | 'DA_THU_HOI';
export type TrangThaiDuyetQuyen = 'KHONG_CAN_DUYET' | 'CHO_DUYET' | 'DA_DUYET' | 'TU_CHOI';
export type TrangThaiYeuCauQuyen = 'CHO_DUYET' | 'DA_DUYET' | 'TU_CHOI' | 'HET_HAN';
export type LoaiSuKienNhanSu = 'TIEP_NHAN' | 'DINH_CHI' | 'CHO_TRO_LAI' | 'NGHI_VIEC' | 'DIEU_CHUYEN';
export type TrangThaiGuiSuKien = 'CHO_GUI' | 'DA_GUI' | 'LOI';
export type ThaoTacNhatKy = 'DANG_NHAP' | 'DANG_XUAT' | 'XEM' | 'THEM' | 'SUA' | 'XOA' | 'XUAT';
export type KetQuaNhatKy = 'THANH_CONG' | 'TU_CHOI' | 'LOI';
export type LoaiDanhMuc = 'DAN_TOC' | 'NGHE_NGHIEP' | 'DON_VI_HANH_CHINH' | 'CO_SO_KCB';

export interface TaiKhoanPhanHoi {
  id: string;
  nhanVienId: string;
  maNhanVien: string;
  hoTen: string;
  tenDangNhap: string;
  trangThai: TrangThaiTaiKhoan;
  phaiDoiMatKhau: boolean;
  lanDangNhapCuoi: string | null;
  lyDoKhoa: string | null;
  khoaPhongId: string | null;
  tenKhoaPhong: string | null;
  vaiTro: string[];
  quyen: string[];
  phienBan: number;
}

export interface PhienDangNhapPhanHoi {
  id: string;
  batDau: string;
  hetHan: string;
  mayTram: string | null;
  trangThai: TrangThaiPhien;
  laPhienHienTai: boolean;
}

export interface GanVaiTroPhanHoi {
  id: string;
  taiKhoanId: string;
  tenDangNhap: string;
  hoTenNhanVien: string;
  vaiTroId: string;
  maVaiTro: string;
  tenVaiTro: string;
  khoaApDungId: string | null;
  tenKhoaApDung: string | null;
  tuNgay: string;
  denNgay: string | null;
  tenNguoiGan: string;
  trangThai: TrangThaiGanVaiTro;
  lyDoThuHoi: string | null;
}

export interface HoSoCaNhanPhanHoi {
  taiKhoan: TaiKhoanPhanHoi;
  vaiTroDuocGan: GanVaiTroPhanHoi[];
  phienDangNhap: PhienDangNhapPhanHoi[];
}

export interface LayLaiMatKhauPhanHoi {
  trangThai: string;
  kenhNhan: string;
  maOtpMoPhong: string | null;
}

export interface NhanVienChuaTaiKhoanPhanHoi {
  id: string;
  maNhanVien: string;
  hoTen: string;
  email: string | null;
  tenKhoaPhong: string | null;
  tenViTriViecLam: string | null;
  vaiTroMacDinh: string | null;
}

export interface KhoaPhongTraCuuPhanHoi {
  id: string;
  maKhoa: string;
  tenKhoa: string;
  loaiKhoa: string;
}

export interface VaiTroPhanHoi {
  id: string;
  maVaiTro: string;
  tenVaiTro: string;
  module: string | null;
  dangDung: boolean;
  soTaiKhoanDangGan: number;
  phienBan: number;
}

export interface QuyenPhanHoi {
  id: string;
  maQuyen: string;
  tenQuyen: string;
  module: string;
  nhayCam: boolean;
}

export interface QuyenCuaVaiTroPhanHoi {
  id: string;
  vaiTroId: string;
  quyenId: string;
  maQuyen: string;
  tenQuyen: string;
  module: string;
  nhayCam: boolean;
  phamVi: PhamViQuyen;
  trangThaiDuyet: TrangThaiDuyetQuyen;
}

export interface YeuCauQuyenPhanHoi {
  id: string;
  taiKhoanId: string;
  tenDangNhap: string;
  hoTenNhanVien: string;
  quyenId: string;
  maQuyen: string;
  tenQuyen: string;
  phamVi: PhamViQuyen;
  thoiHan: string;
  lyDo: string;
  nguoiDeNghiId: string;
  tenNguoiDeNghi: string;
  trangThai: TrangThaiYeuCauQuyen;
  tenNguoiDuyet: string | null;
  lyDoTuChoi: string | null;
  ngayTao: string;
}

export interface SuKienNhanSuPhanHoi {
  id: string;
  nhanVienId: string;
  maNhanVien: string;
  hoTenNhanVien: string;
  loaiSuKien: LoaiSuKienNhanSu;
  ngayHieuLuc: string;
  noiDung: Record<string, unknown> | null;
  trangThaiGui: TrangThaiGuiSuKien;
  soLanThu: number;
  ngayTao: string;
}

export interface NhatKyPhanHoi {
  id: string;
  thoiDiem: string;
  tenDangNhap: string | null;
  hoTenNhanVien: string | null;
  module: string;
  thaoTac: ThaoTacNhatKy;
  doiTuong: string;
  maDoiTuong: string | null;
  giaTriCu: Record<string, unknown> | null;
  giaTriMoi: Record<string, unknown> | null;
  mayTram: string | null;
  ketQua: KetQuaNhatKy;
}

export interface ThamSoPhanHoi {
  id: string;
  ten: string;
  giaTri: string;
  gioiHan: string | null;
  tenNguoiSua: string | null;
  thoiGianSua: string | null;
  lyDoSua: string | null;
  phienBan: number;
}

export interface DanhMucDungChungPhanHoi {
  id: string;
  loaiDanhMuc: LoaiDanhMuc;
  ma: string;
  ten: string;
  danhMucChaId: string | null;
  ngayHieuLuc: string;
  dangDung: boolean;
}

export interface RaSoatQuyenPhanHoi {
  id: string;
  ky: string;
  tenNguoiRaSoat: string;
  ketQua: string;
  thoiGian: string;
}

export interface DeXuatRaSoatPhanHoi {
  taiKhoanLauKhongDangNhap: TaiKhoanPhanHoi[];
  ganVaiTroCoQuyenNhayCam: GanVaiTroPhanHoi[];
}
