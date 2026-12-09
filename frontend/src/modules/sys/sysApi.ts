import { apiRequest, downloadFile } from '../../common/api/httpClient';
import { PhamViQuyen, TrangPhanHoi } from '../../common/types/api';
import {
  DanhMucDungChungPhanHoi,
  DeXuatRaSoatPhanHoi,
  GanVaiTroPhanHoi,
  HoSoCaNhanPhanHoi,
  KetQuaNhatKy,
  KhoaPhongTraCuuPhanHoi,
  LayLaiMatKhauPhanHoi,
  LoaiDanhMuc,
  NhanVienChuaTaiKhoanPhanHoi,
  NhatKyPhanHoi,
  QuyenCuaVaiTroPhanHoi,
  QuyenPhanHoi,
  RaSoatQuyenPhanHoi,
  SuKienNhanSuPhanHoi,
  TaiKhoanPhanHoi,
  ThamSoPhanHoi,
  TrangThaiGuiSuKien,
  TrangThaiTaiKhoan,
  TrangThaiYeuCauQuyen,
  VaiTroPhanHoi,
  YeuCauQuyenPhanHoi,
} from './sysTypes';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Tầng gọi REST API của module SYS (UC-SYS-01..13, 15, 16, 20 và tra cứu phụ trợ)
 */

function toQuery(params: Record<string, string | number | boolean | undefined | null>): string {
  const qs = new URLSearchParams();
  for (const [k, v] of Object.entries(params)) {
    if (v !== undefined && v !== null && v !== '') {
      qs.set(k, String(v));
    }
  }
  const str = qs.toString();
  return str ? `?${str}` : '';
}

export const sysApi = {
  dangNhap(tenDangNhap: string, matKhau: string): Promise<TaiKhoanPhanHoi> {
    return apiRequest('/api/sys/dang-nhap', {
      method: 'POST',
      body: JSON.stringify({ tenDangNhap, matKhau }),
    }, true);
  },

  dangXuat(): Promise<void> {
    return apiRequest('/api/sys/dang-xuat', { method: 'POST' }, true);
  },

  doiMatKhau(matKhauCu: string, matKhauMoi: string): Promise<TaiKhoanPhanHoi> {
    return apiRequest('/api/sys/tai-khoan/doi-mat-khau', {
      method: 'POST',
      body: JSON.stringify({ matKhauCu, matKhauMoi }),
    });
  },

  layLaiMatKhau(tenDangNhap: string, maOtp?: string, matKhauMoi?: string): Promise<LayLaiMatKhauPhanHoi> {
    return apiRequest('/api/sys/lay-lai-mat-khau', {
      method: 'POST',
      body: JSON.stringify({ tenDangNhap, maOtp, matKhauMoi }),
    }, true);
  },

  xemCuaToi(): Promise<HoSoCaNhanPhanHoi> {
    return apiRequest('/api/sys/tai-khoan/cua-toi', {}, true);
  },

  huyPhienCuaToi(id: string): Promise<void> {
    return apiRequest(`/api/sys/tai-khoan/cua-toi/phien/${id}`, { method: 'DELETE' });
  },

  danhSachTaiKhoan(params: {
    tuKhoa?: string;
    trangThai?: TrangThaiTaiKhoan | '';
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<TaiKhoanPhanHoi>> {
    return apiRequest(`/api/sys/tai-khoan${toQuery(params)}`);
  },

  traCuuNhanSuDeNghiQuyen(tuKhoa: string, trang = 0, kichThuoc = 10): Promise<TrangPhanHoi<TaiKhoanPhanHoi>> {
    return apiRequest(`/api/sys/yeu-cau-quyen/nhan-su${toQuery({ tuKhoa, trang, kichThuoc })}`);
  },

  timNhanVienChuaCoTaiKhoan(tuKhoa: string, trang = 0, kichThuoc = 10): Promise<TrangPhanHoi<NhanVienChuaTaiKhoanPhanHoi>> {
    return apiRequest(`/api/sys/nhan-vien-chua-co-tai-khoan${toQuery({ tuKhoa, trang, kichThuoc })}`);
  },

  taoTaiKhoan(payload: {
    tblNhanVienId: string;
    tenDangNhap: string;
    matKhauTam: string;
  }): Promise<TaiKhoanPhanHoi> {
    return apiRequest('/api/sys/tai-khoan', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  khoaHoacMoTaiKhoan(id: string, khoa: boolean, lyDo: string): Promise<TaiKhoanPhanHoi> {
    return apiRequest(`/api/sys/tai-khoan/${id}/khoa`, {
      method: 'POST',
      body: JSON.stringify({ khoa, lyDo }),
    });
  },

  traCuuKhoaPhong(tuKhoa: string, trang = 0, kichThuoc = 10): Promise<TrangPhanHoi<KhoaPhongTraCuuPhanHoi>> {
    return apiRequest(`/api/sys/tra-cuu/khoa-phong${toQuery({ tuKhoa, trang, kichThuoc })}`);
  },

  danhSachVaiTro(): Promise<VaiTroPhanHoi[]> {
    return apiRequest('/api/sys/vai-tro');
  },

  luuVaiTro(payload: {
    id?: string;
    maVaiTro: string;
    tenVaiTro: string;
    module?: string;
    dangDung?: boolean;
    phienBan?: number;
  }): Promise<VaiTroPhanHoi> {
    if (payload.id) {
      return apiRequest(`/api/sys/vai-tro/${payload.id}`, {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
    }
    return apiRequest('/api/sys/vai-tro', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  danhSachQuyen(): Promise<QuyenPhanHoi[]> {
    return apiRequest('/api/sys/quyen');
  },

  xemQuyenCuaVaiTro(vaiTroId: string): Promise<QuyenCuaVaiTroPhanHoi[]> {
    return apiRequest(`/api/sys/vai-tro/${vaiTroId}/quyen`);
  },

  phanQuyen(
    vaiTroId: string,
    danhSachQuyen: Array<{ tblQuyenId: string; phamVi: PhamViQuyen }>
  ): Promise<QuyenCuaVaiTroPhanHoi[]> {
    return apiRequest(`/api/sys/vai-tro/${vaiTroId}/quyen`, {
      method: 'PUT',
      body: JSON.stringify({ danhSachQuyen }),
    });
  },

  danhSachVaiTroCuaTaiKhoan(taiKhoanId: string): Promise<GanVaiTroPhanHoi[]> {
    return apiRequest(`/api/sys/tai-khoan/${taiKhoanId}/vai-tro`);
  },

  ganVaiTro(
    taiKhoanId: string,
    payload: { tblVaiTroId: string; khoaApDungId?: string | null; tuNgay: string; denNgay?: string | null }
  ): Promise<GanVaiTroPhanHoi> {
    return apiRequest(`/api/sys/tai-khoan/${taiKhoanId}/vai-tro`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  thuHoiVaiTro(ganVaiTroId: string, lyDoThuHoi: string): Promise<GanVaiTroPhanHoi> {
    return apiRequest(`/api/sys/gan-vai-tro/${ganVaiTroId}/thu-hoi`, {
      method: 'POST',
      body: JSON.stringify({ lyDoThuHoi }),
    });
  },

  danhSachYeuCauQuyen(params: {
    trangThai?: TrangThaiYeuCauQuyen | '';
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<YeuCauQuyenPhanHoi>> {
    return apiRequest(`/api/sys/yeu-cau-quyen${toQuery(params)}`);
  },

  deNghiQuyen(payload: {
    tblTaiKhoanId: string;
    tblQuyenId: string;
    phamVi: PhamViQuyen;
    thoiHan: string;
    lyDo: string;
  }): Promise<YeuCauQuyenPhanHoi> {
    return apiRequest('/api/sys/yeu-cau-quyen', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  duyetQuyen(id: string, pheDuyet: boolean, lyDoTuChoi?: string): Promise<YeuCauQuyenPhanHoi> {
    return apiRequest(`/api/sys/yeu-cau-quyen/${id}/duyet`, {
      method: 'POST',
      body: JSON.stringify({ pheDuyet, lyDoTuChoi }),
    });
  },

  danhSachSuKienNhanSu(params: {
    trangThaiGui?: TrangThaiGuiSuKien | '';
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<SuKienNhanSuPhanHoi>> {
    return apiRequest(`/api/sys/su-kien-nhan-su${toQuery(params)}`);
  },

  apDungSuKienNhanSu(id: string, ghiChuXuLy?: string): Promise<SuKienNhanSuPhanHoi> {
    return apiRequest(`/api/sys/su-kien-nhan-su/${id}/ap-dung`, {
      method: 'POST',
      body: JSON.stringify({ ghiChuXuLy }),
    });
  },

  traCuuNhatKy(params: {
    module?: string;
    ketQua?: KetQuaNhatKy | '';
    maDoiTuong?: string;
    tuLuc?: string;
    denLuc?: string;
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<NhatKyPhanHoi>> {
    return apiRequest(`/api/sys/nhat-ky${toQuery(params)}`);
  },

  xuatNhatKyCsv(params: {
    module?: string;
    ketQua?: KetQuaNhatKy | '';
    tuLuc?: string;
    denLuc?: string;
  }): Promise<void> {
    return downloadFile(`/api/sys/nhat-ky/xuat${toQuery(params)}`, 'nhat-ky-he-thong.csv');
  },

  danhSachThamSo(): Promise<ThamSoPhanHoi[]> {
    return apiRequest('/api/sys/tham-so');
  },

  suaThamSo(id: string, giaTri: string, lyDoSua: string, phienBan: number): Promise<ThamSoPhanHoi> {
    return apiRequest(`/api/sys/tham-so/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ giaTri, lyDoSua, phienBan }),
    });
  },

  timDanhMuc(params: {
    loaiDanhMuc?: LoaiDanhMuc | '';
    tuKhoa?: string;
    chiDangDung?: boolean;
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<DanhMucDungChungPhanHoi>> {
    return apiRequest(`/api/sys/danh-muc${toQuery(params)}`);
  },

  apDungDanhMuc(
    danhSachMuc: Array<{
      loaiDanhMuc: LoaiDanhMuc;
      ma: string;
      ten: string;
      ngayHieuLuc: string;
      dangDung: boolean;
    }>
  ): Promise<DanhMucDungChungPhanHoi[]> {
    return apiRequest('/api/sys/danh-muc/nhap', {
      method: 'POST',
      body: JSON.stringify({ danhSachMuc }),
    });
  },

  layDeXuatRaSoat(): Promise<DeXuatRaSoatPhanHoi> {
    return apiRequest('/api/sys/ra-soat-quyen/de-xuat');
  },

  lichSuRaSoat(): Promise<RaSoatQuyenPhanHoi[]> {
    return apiRequest('/api/sys/ra-soat-quyen');
  },

  luuRaSoat(payload: {
    ky: string;
    ketQua: string;
    danhSachGanVaiTroThuHoiIds: string[];
    lyDoThuHoi?: string;
  }): Promise<RaSoatQuyenPhanHoi> {
    return apiRequest('/api/sys/ra-soat-quyen', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },
};
