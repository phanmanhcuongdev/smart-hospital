/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểu dữ liệu yêu cầu và phản hồi cho toàn bộ 36 Use Case module EMR
 */

export type GioiTinh = 'NAM' | 'NU';
export type LoaiLuotKham = 'NGOAI_TRU' | 'NOI_TRU';
export type TrangThaiLuotKham =
  | 'CHO_KHAM'
  | 'DANG_KHAM'
  | 'CHO_CLS'
  | 'DA_CHAN_DOAN'
  | 'HOAN_THANH'
  | 'DANG_DIEU_TRI'
  | 'DA_RA_VIEN'
  | 'VANG'
  | 'DA_HUY';
export type LoaiChanDoan = 'CHINH' | 'KEM_THEO';
export type TrangThaiChanDoan = 'SO_BO' | 'XAC_DINH' | 'DA_HUY';
export type LoaiChiDinh = 'XET_NGHIEM' | 'CHAN_DOAN_HINH_ANH' | 'THAM_DO_CHUC_NANG';
export type TrangThaiChiDinh = 'NHAP' | 'DA_GUI' | 'DA_NHAN' | 'DANG_THUC_HIEN' | 'HOAN_THANH' | 'DA_HUY';
export type TrangThaiKetQua = 'HIEU_LUC' | 'DA_THAY_THE';
export type LoaiCanhBao = 'KET_QUA' | 'SINH_HIEU';
export type MucDoCanhBao = 'CAO' | 'NGUY_KICH';
export type TrangThaiCanhBao = 'CHO_XAC_NHAN' | 'DA_XAC_NHAN' | 'QUA_HAN';
export type TrangThaiDonThuoc = 'NHAP' | 'DA_PHAT_HANH' | 'DA_CAP_PHAT' | 'DA_HUY';
export type LoaiYLenh = 'THUOC' | 'CHAM_SOC' | 'THEO_DOI';
export type TrangThaiYLenh = 'NHAP' | 'DA_KY' | 'DA_NGUNG';
export type KetQuaYLenh = 'CHUA_LAM' | 'DA_LAM' | 'KHONG_LAM';
export type CapChamSoc = 'CAP_1' | 'CAP_2' | 'CAP_3';
export type CaTruc = 'SANG' | 'CHIEU' | 'DEM';
export type TrangThaiGiaoCa = 'NHAP' | 'CHO_NHAN' | 'DA_NHAN';
export type TrangThaiBenhAn = 'NHAP' | 'CHO_DUYET' | 'DA_KHOA';
export type TrangThaiBanBoSung = 'CHO_XAC_NHAN' | 'DA_XAC_NHAN' | 'TU_CHOI';
export type TrangThaiPhieuMuon = 'CHO_DUYET' | 'DANG_MUON' | 'TU_CHOI' | 'DA_THU_HOI';

export interface BacSiTraCuuPhanHoi {
  id: string;
  maNhanVien: string;
  hoTen: string;
  tenKhoaPhong: string | null;
  tenViTri: string | null;
  coGiayPhepHopLe: boolean;
}

export interface HoSoKhanCapTraCuuPhanHoi {
  luotKhamId: string;
  maLuotKham: string;
  maNguoiBenh: string;
  hoTenNguoiBenh: string;
  tenKhoaPhong: string;
  trangThai: TrangThaiLuotKham;
  thoiGianVao: string;
}

export interface BenhAnTraCuuMuonPhanHoi {
  benhAnId: string;
  maBenhAn: string;
  maLuotKham: string;
  maNguoiBenh: string;
  hoTenNguoiBenh: string;
  tenKhoaPhong: string;
  trangThai: TrangThaiBenhAn;
}

export interface ThongBaoCanhBaoPhanHoi {
  id: string;
  canhBaoId: string | null;
  maLuotKham: string | null;
  loaiThongBao: string;
  noiDung: string;
  thoiGianGui: string;
  daDoc: boolean;
}

export interface NguoiBenhTomTatPhanHoi {
  id: string;
  maNguoiBenh: string;
  hoTen: string;
  ngaySinh: string;
  gioiTinh: GioiTinh;
  soDinhDanh: string | null;
  diaChi: string;
  soDienThoai: string;
  maTheBHYT: string | null;
  mucHuongBHYT: number | null;
  canhBaoDiUng: string[];
}

export interface Icd10PhanHoi {
  id: string;
  maICD: string;
  tenBenh: string;
  chuong: string | null;
}

export interface DichVuPhanHoi {
  id: string;
  maDichVu: string;
  tenDichVu: string;
  nhomDichVu: string;
  thuocDanhMucBHYT: boolean;
}

export interface ThuocTraCuuPhanHoi {
  id: string;
  maThuoc: string;
  hoatChat: string;
  maHoatChat: string | null;
  tenThuongMai: string;
  hamLuong: string;
  donViTinh: string;
  duongDung: string;
  nhomKiemSoat: string;
  tonKhoKhaDung: number | null;
  trangThaiTonKho: string;
}

export interface LuotKhamTomTatPhanHoi {
  id: string;
  maLuotKham: string;
  nguoiBenhId: string;
  maNguoiBenh: string;
  hoTenNguoiBenh: string;
  ngaySinhNguoiBenh: string;
  khoaPhongId: string;
  tenKhoaPhong: string;
  bacSiPhuTrachId: string;
  tenBacSiPhuTrach: string;
  loaiLuotKham: LoaiLuotKham;
  lyDoDenKham: string | null;
  thoiGianVao: string;
  thoiGianKetThuc: string | null;
  trangThai: TrangThaiLuotKham;
  ketLuan: string | null;
  henTaiKham: string | null;
  phienBan: number;
}

export interface SinhHieuPhanHoi {
  id: string;
  thoiGianDo: string;
  mach: number | null;
  nhietDo: number | null;
  huyetApTamThu: number | null;
  huyetApTamTruong: number | null;
  nhipTho: number | null;
  spO2: number | null;
  canNang: number | null;
  chieuCao: number | null;
  tenNguoiDo: string | null;
  nguon: 'NHAP_TAY' | 'THIET_BI';
  hopLe: boolean;
  lyDoNhapLai: string | null;
}

export interface ChanDoanPhanHoi {
  id: string;
  icd10Id: string;
  maICD: string;
  tenBenh: string;
  loaiChanDoan: LoaiChanDoan;
  trangThai: TrangThaiChanDoan;
  ghiChu: string | null;
  thoiGianGhi: string;
  tenBacSi: string;
}

export interface GoiYIcdPhanHoi {
  id: string;
  icd10Id: string;
  maICD: string;
  tenBenh: string;
  thuTu: number;
  mucTinCay: number;
  duocChon: boolean;
  ghiChuNguonMoPhong: string;
}

export interface ChiDinhClsPhanHoi {
  id: string;
  maChiDinh: string;
  luotKhamId: string;
  maLuotKham: string;
  hoTenNguoiBenh: string;
  dichVuId: string;
  maDichVu: string;
  tenDichVu: string;
  khoaThucHienId: string;
  tenKhoaThucHien: string;
  loaiChiDinh: LoaiChiDinh;
  trangThai: TrangThaiChiDinh;
  lyDoHuy: string | null;
  thoiGianGui: string | null;
  tenBacSiChiDinh: string;
  trangThaiKetNoiLisPacs: string;
}

export interface KetQuaClsPhanHoi {
  id: string;
  chiDinhCLSId: string;
  maChiDinh: string;
  tenDichVu: string;
  soPhienBan: number;
  chiSo: Record<string, unknown> | null;
  ketLuan: string | null;
  fileDinhKem: string | null;
  trangThai: TrangThaiKetQua;
  lyDoSua: string | null;
  thoiGianTra: string;
  tenKyThuatVien: string | null;
  nguon: 'NHAP_TAY' | 'LIS';
  daDoc: boolean;
  trangThaiKetNoiLis: string;
}

export interface CanhBaoPhanHoi {
  id: string;
  luotKhamId: string;
  maLuotKham: string;
  hoTenNguoiBenh: string;
  tenKhoaPhong: string;
  loaiCanhBao: LoaiCanhBao;
  mucDo: MucDoCanhBao;
  chiSoVuotNguong: string;
  nguongCanhBao: string | null;
  nguongNguyKich: string | null;
  thoiGianPhat: string;
  hanXacNhan: string;
  quaHan: boolean;
  trangThai: TrangThaiCanhBao;
  tenNguoiXacNhan: string | null;
  cachXuLy: string | null;
  thoiGianXacNhan: string | null;
  canBacSi: boolean | null;
}

export interface DongThuocPhanHoi {
  id: string;
  thuocId: string;
  maThuoc: string;
  tenThuongMai: string;
  hoatChat: string;
  hamLuong: string;
  donViTinh: string;
  lieuMoiLan: string;
  soLanMoiNgay: number;
  soNgay: number;
  cachDung: string;
  soLuong: number;
  lyDoGiuDiUng: string | null;
}

export interface DonThuocPhanHoi {
  id: string;
  maDon: string;
  trangThai: TrangThaiDonThuoc;
  thoiGianPhatHanh: string | null;
  tenNguoiKy: string | null;
  lyDoHuy: string | null;
  trangThaiLienThongQuocGia: string;
  danhSachThuoc: DongThuocPhanHoi[];
  hashNoiDung?: string | null;
}

export interface YeuCauNhapVienPhanHoi {
  id: string;
  tenKhoaPhong: string;
  mucDo: 'THUONG' | 'UU_TIEN' | 'CAP_CUU';
  chanDoanSoBo: string;
  trangThai: string;
  thoiGianChiDinh: string;
  trangThaiDongBoAdm: string;
}

export interface YLenhPhanHoi {
  id: string;
  loaiYLenh: LoaiYLenh;
  tenThuoc: string | null;
  noiDung: string;
  tanSuat: string | null;
  dienBien: string | null;
  trangThai: TrangThaiYLenh;
  thoiGianKy: string | null;
  tenBacSi: string;
  lyDoNgung: string | null;
}

export interface LanThucHienYLenhPhanHoi {
  id: string;
  yLenhId: string;
  noiDungYLenh: string;
  gioDuKien: string;
  gioThucHien: string | null;
  tenNguoiThucHien: string | null;
  ketQua: KetQuaYLenh;
  lyDoKhongThucHien: string | null;
}

export interface HoiChanPhanHoi {
  id: string;
  lyDoHoiChan: string;
  thoiGian: string | null;
  thanhPhan: string | null;
  ketLuan: string | null;
  huongXuTri: string | null;
  tenNguoiDeNghi: string;
  tenNguoiChuTri: string | null;
  trangThai: 'DE_NGHI' | 'DA_KY';
  hashNoiDung?: string | null;
}

export interface PhieuChamSocPhanHoi {
  id: string;
  thoiGian: string;
  capChamSoc: CapChamSoc;
  nhanDinh: string | null;
  canThiep: string | null;
  danhGia: string | null;
  tenNguoiGhi: string;
}

export interface BienBanGiaoCaPhanHoi {
  id: string;
  khoaPhongId: string;
  tenKhoaPhong: string;
  caTruc: CaTruc;
  ngay: string;
  tenNguoiGiao: string;
  tenNguoiNhan: string | null;
  trangThai: TrangThaiGiaoCa;
  thoiGianNhan: string | null;
  danhSachNguoiBenh: Array<{
    id: string;
    luotKhamId: string;
    maLuotKham: string;
    hoTenNguoiBenh: string;
    tinhTrang: string | null;
    luuY: string | null;
    canHoiLai: boolean;
  }>;
}

export interface GiayRaVienPhanHoi {
  id: string;
  soGiay: string;
  ngayRaVien: string;
  chanDoanRaVien: string;
  tomTatBenhAn: string | null;
  phuongPhapDieuTri: string | null;
  loiDan: string | null;
  tenNguoiKy: string | null;
  trangThai: 'NHAP' | 'DA_KY';
  hashNoiDung?: string | null;
}

export interface GiayChuyenTuyenPhanHoi {
  id: string;
  soGiay: string;
  noiChuyenDen: string;
  lyDoChuyen: string;
  tinhTrangKhiChuyen: string | null;
  phuongTien: string | null;
  nguoiLapId: string;
  tenNguoiLap: string;
  tenNguoiDuyet: string | null;
  trangThai: 'NHAP' | 'CHO_DUYET' | 'DA_DUYET' | 'DA_HUY';
  hashNoiDung?: string | null;
}

export interface PhienBanBenhAnPhanHoi {
  id: string;
  soPhienBan: number;
  noiDung: Record<string, unknown>;
  tenNguoiLuu: string;
  thoiGianLuu: string;
}

export interface BanBoSungPhanHoi {
  id: string;
  noiDung: string;
  lyDo: string;
  nguoiLapId: string;
  tenNguoiLap: string;
  trangThai: TrangThaiBanBoSung;
  tenNguoiXacNhan: string | null;
  thoiGianXacNhan: string | null;
  lyDoTuChoi: string | null;
}

export interface BenhAnChiTietPhanHoi {
  id: string;
  maBenhAn: string;
  luotKhamId: string;
  maLuotKham: string;
  hoTenNguoiBenh: string;
  tenKhoaPhong: string;
  trangThai: TrangThaiBenhAn;
  nguoiLapId: string;
  tenNguoiLap: string;
  tenNguoiDuyet: string | null;
  thoiGianTrinh: string | null;
  thoiGianKhoa: string | null;
  yKienTraLai: string | null;
  phienBan: PhienBanBenhAnPhanHoi[];
  banBoSung: BanBoSungPhanHoi[];
  hashNoiDung?: string | null;
  phienBanKhoa?: number | null;
}

export interface PhieuMuonPhanHoi {
  id: string;
  benhAnId: string;
  maBenhAn: string;
  hoTenNguoiBenh: string;
  nguoiMuonId: string;
  tenNguoiMuon: string;
  lyDoMuon: string;
  ngayMuon: string | null;
  hanTra: string | null;
  ngayTra?: string | null;
  quaHanTra?: boolean;
  trangThai: TrangThaiPhieuMuon;
  tenNguoiDuyet: string | null;
  lyDoTuChoi: string | null;
  hanTraGiaHanDeNghi: string | null;
  lyDoGiaHan: string | null;
  trangThaiGiaHan: string | null;
}

export interface QuyenKhanCapPhanHoi {
  id: string;
  luotKhamId: string;
  maLuotKham: string;
  nguoiBenhId: string;
  hoTenNguoiBenh: string;
  tenBacSi: string;
  lyDo: string;
  thoiGianCap: string;
  thoiGianHetHan: string;
  conHieuLuc: boolean;
  daHauKiem: boolean;
  tenNguoiHauKiem: string | null;
}

export interface LuotKhamHoSoChiTietPhanHoi {
  luotKham: LuotKhamTomTatPhanHoi;
  nguoiBenh: NguoiBenhTomTatPhanHoi;
  sinhHieu: SinhHieuPhanHoi[];
  chanDoan: ChanDoanPhanHoi[];
  goiYIcd: GoiYIcdPhanHoi[];
  chiDinhCls: ChiDinhClsPhanHoi[];
  ketQuaCls: KetQuaClsPhanHoi[];
  canhBao: CanhBaoPhanHoi[];
  donThuoc: DonThuocPhanHoi[];
  yLenh: YLenhPhanHoi[];
  lichThucHienYLenh: LanThucHienYLenhPhanHoi[];
  hoiChan: HoiChanPhanHoi[];
  phieuChamSoc: PhieuChamSocPhanHoi[];
  yeuCauNhapVien: YeuCauNhapVienPhanHoi[];
  giayRaVien: GiayRaVienPhanHoi | null;
  giayChuyenTuyen: GiayChuyenTuyenPhanHoi[];
  benhAn: BenhAnChiTietPhanHoi | null;
  lichSuKhamTruoc: LuotKhamTomTatPhanHoi[];
}
