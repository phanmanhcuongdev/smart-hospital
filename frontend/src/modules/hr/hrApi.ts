import { apiRequest, downloadFile } from '../../common/api/httpClient';
import { TrangPhanHoi } from '../../common/types/api';
import {
  BaoCaoNhanLucPhanHoi,
  DaoTaoPhanHoi,
  DaoTaoTheoLopPhanHoi,
  DaoTaoTheoLopYeuCau,
  GiayPhepPhanHoi,
  GioiTinh,
  HopDongPhanHoi,
  KhenThuongKyLuatPhanHoi,
  KhoaPhongPhanHoi,
  LoaiHopDong,
  LoaiKhenThuongKyLuat,
  LoaiKhoa,
  LoaiQuyetDinh,
  NhanVienChiTietPhanHoi,
  NhanVienChinhSuaPhanHoi,
  NhanVienTomTatPhanHoi,
  QuaTrinhCongTacPhanHoi,
  QuyetDinhNhanSuPhanHoi,
  TrangThaiGiayPhep,
  TrangThaiNhanVien,
  TrangThaiQuyetDinh,
  ViTriViecLamPhanHoi,
} from './hrTypes';

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Tầng gọi REST API của module HR (UC-HR-01..19)
 */

function toQuery(params: Record<string, string | number | boolean | undefined | null>): string {
  const qs = new URLSearchParams();
  for (const [k, v] of Object.entries(params)) {
    if (v !== undefined && v !== null && v !== '') {
      qs.set(k, String(v));
    }
  }
  const s = qs.toString();
  return s ? `?${s}` : '';
}

export const hrApi = {
  danhSachNhanVien(params: {
    tuKhoa?: string;
    khoaId?: string;
    viTriId?: string;
    trangThai?: TrangThaiNhanVien | '';
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<NhanVienTomTatPhanHoi>> {
    return apiRequest(`/api/hr/nhan-vien${toQuery(params)}`);
  },

  /**
   * Người thực hiện: Trần Hoàng Nam
   * Mục đích: Xuất danh sách nhân viên CSV/Excel theo bộ lọc hiện tại (BUG-HR-21)
   */
  xuatDanhSachNhanVien(
    params: {
      tuKhoa?: string;
      khoaId?: string;
      viTriId?: string;
      trangThai?: TrangThaiNhanVien | '';
    },
    dinhDang: 'csv' | 'xlsx' = 'csv'
  ): Promise<void> {
    return downloadFile(
      `/api/hr/nhan-vien/xuat${toQuery({ ...params, dinhDang })}`,
      `danh-sach-nhan-vien.${dinhDang}`
    );
  },

  chiTietNhanVien(id: string): Promise<NhanVienChiTietPhanHoi> {
    return apiRequest(`/api/hr/nhan-vien/${id}`);
  },

  duLieuChinhSuaNhanVien(id: string): Promise<NhanVienChinhSuaPhanHoi> {
    return apiRequest(`/api/hr/nhan-vien/${id}/chinh-sua`);
  },

  themNhanVien(payload: {
    maNhanVien: string;
    hoTen: string;
    ngaySinh: string;
    gioiTinh: GioiTinh;
    soCanCuoc: string;
    email?: string;
    soDienThoai?: string;
    diaChi?: string;
    ngayVaoLam?: string;
    khoaPhongId: string;
    viTriViecLamId: string;
  }): Promise<NhanVienTomTatPhanHoi> {
    return apiRequest('/api/hr/nhan-vien', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  suaNhanVien(
    id: string,
    payload: {
      maNhanVien: string;
      hoTen: string;
      ngaySinh: string;
      gioiTinh: GioiTinh;
      soCanCuoc: string;
      email?: string;
      soDienThoai?: string;
      diaChi?: string;
      ngayVaoLam?: string;
      khoaPhongId: string;
      viTriViecLamId: string;
      phienBan: number;
    }
  ): Promise<NhanVienTomTatPhanHoi> {
    return apiRequest(`/api/hr/nhan-vien/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    });
  },

  xoaNhanVien(id: string): Promise<void> {
    return apiRequest(`/api/hr/nhan-vien/${id}`, { method: 'DELETE' });
  },

  danhSachKhoaPhong(params: {
    tuKhoa?: string;
    loaiKhoa?: LoaiKhoa | '';
    chiHoatDong?: boolean;
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<KhoaPhongPhanHoi>> {
    return apiRequest(`/api/hr/khoa-phong${toQuery(params)}`);
  },

  luuKhoaPhong(payload: {
    id?: string;
    maKhoa: string;
    tenKhoa: string;
    loaiKhoa: LoaiKhoa;
    dangHoatDong?: boolean;
    phienBan?: number;
  }): Promise<KhoaPhongPhanHoi> {
    if (payload.id) {
      return apiRequest(`/api/hr/khoa-phong/${payload.id}`, {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
    }
    return apiRequest('/api/hr/khoa-phong', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  ngungKhoaPhong(id: string): Promise<KhoaPhongPhanHoi> {
    return apiRequest(`/api/hr/khoa-phong/${id}/ngung`, { method: 'POST' });
  },

  danhSachViTri(params: {
    tuKhoa?: string;
    chiDangDung?: boolean;
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<ViTriViecLamPhanHoi>> {
    return apiRequest(`/api/hr/vi-tri${toQuery(params)}`);
  },

  luuViTri(payload: {
    id?: string;
    maViTri: string;
    tenViTri: string;
    canGiayPhep: boolean;
    vaiTroMacDinh?: string;
    dangDung?: boolean;
    phienBan?: number;
  }): Promise<ViTriViecLamPhanHoi> {
    if (payload.id) {
      return apiRequest(`/api/hr/vi-tri/${payload.id}`, {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
    }
    return apiRequest('/api/hr/vi-tri', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  luuHopDong(
    nhanVienId: string,
    payload: {
      soHopDong: string;
      loaiHopDong: LoaiHopDong;
      ngayKy: string;
      tuNgay: string;
      denNgay?: string;
      hopDongGocId?: string;
      fileScan?: string;
    }
  ): Promise<HopDongPhanHoi> {
    return apiRequest(`/api/hr/nhan-vien/${nhanVienId}/hop-dong`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  chamDutHopDong(hopDongId: string, lyDoChamDut: string): Promise<HopDongPhanHoi> {
    return apiRequest(`/api/hr/hop-dong/${hopDongId}/cham-dut`, {
      method: 'POST',
      body: JSON.stringify({ lyDoChamDut }),
    });
  },

  ghiGiayPhep(
    nhanVienId: string,
    payload: {
      soGiayPhep: string;
      phamViHanhNghe: string;
      noiCap?: string;
      ngayCap: string;
      ngayHetHan?: string;
      fileScan?: string;
    }
  ): Promise<GiayPhepPhanHoi> {
    return apiRequest(`/api/hr/nhan-vien/${nhanVienId}/giay-phep`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  danhSachGiayPhep(
    trangThai?: TrangThaiGiayPhep | '',
    trang = 0,
    kichThuoc = 15
  ): Promise<TrangPhanHoi<GiayPhepPhanHoi>> {
    return apiRequest(`/api/hr/giay-phep${toQuery({ trangThai, trang, kichThuoc })}`);
  },

  xacMinhGiayPhep(id: string, trangThaiXacMinh: TrangThaiGiayPhep, lyDo?: string): Promise<GiayPhepPhanHoi> {
    return apiRequest(`/api/hr/giay-phep/${id}/xac-minh`, {
      method: 'POST',
      body: JSON.stringify({ trangThaiXacMinh, lyDo }),
    });
  },

  giayPhepSapHetHan(
    mocNgay?: number,
    trang = 0,
    kichThuoc = 20,
    chiSapHetHan = false
  ): Promise<TrangPhanHoi<GiayPhepPhanHoi>> {
    return apiRequest(`/api/hr/giay-phep/sap-het-han${toQuery({ mocNgay, chiSapHetHan, trang, kichThuoc })}`);
  },

  ghiDaoTao(
    nhanVienId: string,
    payload: {
      tenKhoaHoc: string;
      donViToChuc?: string;
      tuNgay: string;
      denNgay?: string;
      soTiet: number;
      soChungChi?: string;
      fileScan?: string;
    }
  ): Promise<DaoTaoPhanHoi> {
    return apiRequest(`/api/hr/nhan-vien/${nhanVienId}/dao-tao`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  /**
   * Người thực hiện: Trần Hoàng Nam
   * Mục đích: Ghi đào tạo CME cho nhiều nhân viên theo lớp trong một lần (BUG-HR-21)
   */
  ghiDaoTaoTheoLop(payload: DaoTaoTheoLopYeuCau): Promise<DaoTaoTheoLopPhanHoi> {
    return apiRequest('/api/hr/dao-tao/theo-lop', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  danhSachQuyetDinh(params: {
    trangThai?: TrangThaiQuyetDinh | '';
    loaiQuyetDinh?: LoaiQuyetDinh | '';
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<QuyetDinhNhanSuPhanHoi>> {
    return apiRequest(`/api/hr/quyet-dinh${toQuery(params)}`);
  },

  soanQuyetDinh(payload: {
    soQuyetDinh: string;
    tblNhanVienId: string;
    loaiQuyetDinh: LoaiQuyetDinh;
    ngayHieuLuc: string;
    lyDo: string;
    khoaMoiId?: string;
    viTriMoiId?: string;
  }): Promise<QuyetDinhNhanSuPhanHoi> {
    return apiRequest('/api/hr/quyet-dinh', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  suaQuyetDinhDuThao(
    id: string,
    payload: {
      soQuyetDinh: string;
      tblNhanVienId: string;
      loaiQuyetDinh: LoaiQuyetDinh;
      ngayHieuLuc: string;
      lyDo: string;
      khoaMoiId?: string;
      viTriMoiId?: string;
    }
  ): Promise<QuyetDinhNhanSuPhanHoi> {
    return apiRequest(`/api/hr/quyet-dinh/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    });
  },

  xoaQuyetDinhDuThao(id: string): Promise<void> {
    return apiRequest(`/api/hr/quyet-dinh/${id}`, { method: 'DELETE' });
  },

  duyetQuyetDinh(
    id: string,
    pheDuyet: boolean,
    lyDoThuHoi?: string,
    traLai?: boolean
  ): Promise<QuyetDinhNhanSuPhanHoi> {
    return apiRequest(`/api/hr/quyet-dinh/${id}/duyet`, {
      method: 'POST',
      body: JSON.stringify({ pheDuyet, lyDoThuHoi, traLai }),
    });
  },

  thuHoiQuyetDinh(id: string, lyDoThuHoi: string): Promise<QuyetDinhNhanSuPhanHoi> {
    return apiRequest(`/api/hr/quyet-dinh/${id}/thu-hoi`, {
      method: 'POST',
      body: JSON.stringify({ lyDoThuHoi }),
    });
  },

  ghiKhenThuongKyLuat(
    nhanVienId: string,
    payload: {
      loai: LoaiKhenThuongKyLuat;
      hinhThuc: string;
      soQuyetDinh: string;
      ngayQuyetDinh: string;
      lyDo: string;
      fileScan?: string;
    }
  ): Promise<KhenThuongKyLuatPhanHoi> {
    return apiRequest(`/api/hr/nhan-vien/${nhanVienId}/khen-thuong-ky-luat`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  duyetKhenThuongKyLuat(
    id: string,
    pheDuyet: boolean,
    lyDoTuChoi?: string
  ): Promise<KhenThuongKyLuatPhanHoi> {
    return apiRequest(`/api/hr/khen-thuong-ky-luat/${id}/duyet`, {
      method: 'POST',
      body: JSON.stringify({ pheDuyet, lyDoTuChoi }),
    });
  },

  dieuChuyenNhanVien(
    nhanVienId: string,
    payload: {
      khoaMoiId: string;
      viTriMoiId: string;
      ngayHieuLuc: string;
      lyDo: string;
      soQuyetDinh?: string;
    }
  ): Promise<QuaTrinhCongTacPhanHoi> {
    return apiRequest(`/api/hr/nhan-vien/${nhanVienId}/dieu-chuyen`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  baoCaoNhanLuc(): Promise<BaoCaoNhanLucPhanHoi> {
    return apiRequest('/api/hr/bao-cao/nhan-luc');
  },

  xuatBaoCaoNhanLuc(dinhDang: 'csv' | 'xlsx' = 'csv'): Promise<void> {
    return downloadFile(
      `/api/hr/bao-cao/nhan-luc/xuat?dinhDang=${dinhDang}`,
      `bao-cao-nhan-luc.${dinhDang}`
    );
  },
};
