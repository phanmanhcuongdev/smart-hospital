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
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Tầng gọi REST API của module SYS (UC-SYS-01..13, 15, 16, 20 và tra cứu phụ trợ)
 */

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Ghép tham số truy vấn thành query string, bỏ qua giá trị rỗng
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
  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gọi API đăng nhập bằng tên đăng nhập và mật khẩu (UC-SYS-01)
   */
  dangNhap(tenDangNhap: string, matKhau: string): Promise<TaiKhoanPhanHoi> {
    return apiRequest('/api/sys/dang-nhap', {
      method: 'POST',
      body: JSON.stringify({ tenDangNhap, matKhau }),
    }, true);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gọi API đăng xuất và hủy phiên hiện tại (UC-SYS-02)
   */
  dangXuat(): Promise<void> {
    return apiRequest('/api/sys/dang-xuat', { method: 'POST' }, true);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gọi API đổi mật khẩu của tài khoản đang đăng nhập (UC-SYS-03)
   */
  doiMatKhau(matKhauCu: string, matKhauMoi: string): Promise<TaiKhoanPhanHoi> {
    return apiRequest('/api/sys/tai-khoan/doi-mat-khau', {
      method: 'POST',
      body: JSON.stringify({ matKhauCu, matKhauMoi }),
    });
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gọi API lấy lại mật khẩu: yêu cầu OTP hoặc đặt mật khẩu mới bằng OTP (UC-SYS-04)
   */
  layLaiMatKhau(tenDangNhap: string, maOtp?: string, matKhauMoi?: string): Promise<LayLaiMatKhauPhanHoi> {
    return apiRequest('/api/sys/lay-lai-mat-khau', {
      method: 'POST',
      body: JSON.stringify({ tenDangNhap, maOtp, matKhauMoi }),
    }, true);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lấy hồ sơ tài khoản và danh sách phiên đăng nhập của người dùng hiện tại
   */
  xemCuaToi(): Promise<HoSoCaNhanPhanHoi> {
    return apiRequest('/api/sys/tai-khoan/cua-toi', {}, true);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Hủy một phiên đăng nhập khác của chính người dùng hiện tại
   */
  huyPhienCuaToi(id: string): Promise<void> {
    return apiRequest(`/api/sys/tai-khoan/cua-toi/phien/${id}`, { method: 'DELETE' });
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tìm kiếm danh sách tài khoản có lọc và phân trang (UC-SYS-05/11)
   */
  danhSachTaiKhoan(params: {
    tuKhoa?: string;
    trangThai?: TrangThaiTaiKhoan | '';
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<TaiKhoanPhanHoi>> {
    return apiRequest(`/api/sys/tai-khoan${toQuery(params)}`);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tra cứu nhân sự có tài khoản để lập đề nghị quyền nhạy cảm (UC-SYS-09)
   */
  traCuuNhanSuDeNghiQuyen(tuKhoa: string, trang = 0, kichThuoc = 10): Promise<TrangPhanHoi<TaiKhoanPhanHoi>> {
    return apiRequest(`/api/sys/yeu-cau-quyen/nhan-su${toQuery({ tuKhoa, trang, kichThuoc })}`);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tìm nhân viên đang làm việc chưa có tài khoản cho ô gợi ý (UC-SYS-05)
   */
  timNhanVienChuaCoTaiKhoan(tuKhoa: string, trang = 0, kichThuoc = 10): Promise<TrangPhanHoi<NhanVienChuaTaiKhoanPhanHoi>> {
    return apiRequest(`/api/sys/nhan-vien-chua-co-tai-khoan${toQuery({ tuKhoa, trang, kichThuoc })}`);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gọi API tạo tài khoản mới từ hồ sơ nhân viên (UC-SYS-05)
   */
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

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gọi API khóa hoặc mở khóa tài khoản kèm lý do (UC-SYS-11)
   */
  khoaHoacMoTaiKhoan(id: string, khoa: boolean, lyDo: string): Promise<TaiKhoanPhanHoi> {
    return apiRequest(`/api/sys/tai-khoan/${id}/khoa`, {
      method: 'POST',
      body: JSON.stringify({ khoa, lyDo }),
    });
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tra cứu khoa phòng cho các ô tìm kiếm gợi ý
   */
  traCuuKhoaPhong(tuKhoa: string, trang = 0, kichThuoc = 10): Promise<TrangPhanHoi<KhoaPhongTraCuuPhanHoi>> {
    return apiRequest(`/api/sys/tra-cuu/khoa-phong${toQuery({ tuKhoa, trang, kichThuoc })}`);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lấy danh sách vai trò (UC-SYS-06)
   */
  danhSachVaiTro(): Promise<VaiTroPhanHoi[]> {
    return apiRequest('/api/sys/vai-tro');
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tạo mới hoặc cập nhật vai trò (UC-SYS-06)
   */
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

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lấy danh mục quyền của hệ thống
   */
  danhSachQuyen(): Promise<QuyenPhanHoi[]> {
    return apiRequest('/api/sys/quyen');
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lấy ma trận quyền hiện tại của một vai trò (UC-SYS-07)
   */
  xemQuyenCuaVaiTro(vaiTroId: string): Promise<QuyenCuaVaiTroPhanHoi[]> {
    return apiRequest(`/api/sys/vai-tro/${vaiTroId}/quyen`);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gửi ma trận quyền mới cho vai trò (UC-SYS-07)
   */
  phanQuyen(
    vaiTroId: string,
    danhSachQuyen: Array<{ tblQuyenId: string; phamVi: PhamViQuyen }>
  ): Promise<QuyenCuaVaiTroPhanHoi[]> {
    return apiRequest(`/api/sys/vai-tro/${vaiTroId}/quyen`, {
      method: 'PUT',
      body: JSON.stringify({ danhSachQuyen }),
    });
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lấy các lượt gán vai trò của một tài khoản (UC-SYS-08)
   */
  danhSachVaiTroCuaTaiKhoan(taiKhoanId: string): Promise<GanVaiTroPhanHoi[]> {
    return apiRequest(`/api/sys/tai-khoan/${taiKhoanId}/vai-tro`);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gán vai trò cho tài khoản kèm khoa áp dụng và thời hạn (UC-SYS-08)
   */
  ganVaiTro(
    taiKhoanId: string,
    payload: { tblVaiTroId: string; khoaApDungId?: string | null; tuNgay: string; denNgay?: string | null }
  ): Promise<GanVaiTroPhanHoi> {
    return apiRequest(`/api/sys/tai-khoan/${taiKhoanId}/vai-tro`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Thu hồi một lượt gán vai trò kèm lý do (UC-SYS-08)
   */
  thuHoiVaiTro(ganVaiTroId: string, lyDoThuHoi: string): Promise<GanVaiTroPhanHoi> {
    return apiRequest(`/api/sys/gan-vai-tro/${ganVaiTroId}/thu-hoi`, {
      method: 'POST',
      body: JSON.stringify({ lyDoThuHoi }),
    });
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tra cứu danh sách yêu cầu quyền nhạy cảm (UC-SYS-09/10)
   */
  danhSachYeuCauQuyen(params: {
    trangThai?: TrangThaiYeuCauQuyen | '';
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<YeuCauQuyenPhanHoi>> {
    return apiRequest(`/api/sys/yeu-cau-quyen${toQuery(params)}`);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lập đề nghị cấp quyền nhạy cảm có thời hạn (UC-SYS-09)
   */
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

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Phê duyệt hoặc từ chối yêu cầu quyền nhạy cảm (UC-SYS-10)
   */
  duyetQuyen(id: string, pheDuyet: boolean, lyDoTuChoi?: string): Promise<YeuCauQuyenPhanHoi> {
    return apiRequest(`/api/sys/yeu-cau-quyen/${id}/duyet`, {
      method: 'POST',
      body: JSON.stringify({ pheDuyet, lyDoTuChoi }),
    });
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lấy danh sách sự kiện nhân sự đồng bộ HR-SYS (UC-SYS-12)
   */
  danhSachSuKienNhanSu(params: {
    trangThaiGui?: TrangThaiGuiSuKien | '';
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<SuKienNhanSuPhanHoi>> {
    return apiRequest(`/api/sys/su-kien-nhan-su${toQuery(params)}`);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Áp dụng thủ công sự kiện nhân sự gửi lỗi (UC-SYS-12)
   */
  apDungSuKienNhanSu(id: string, ghiChuXuLy?: string): Promise<SuKienNhanSuPhanHoi> {
    return apiRequest(`/api/sys/su-kien-nhan-su/${id}/ap-dung`, {
      method: 'POST',
      body: JSON.stringify({ ghiChuXuLy }),
    });
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tra cứu nhật ký hoạt động có lọc và phân trang (UC-SYS-13)
   */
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

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Xuất nhật ký hoạt động theo bộ lọc ra tệp CSV (UC-SYS-13)
   */
  xuatNhatKyCsv(params: {
    module?: string;
    ketQua?: KetQuaNhatKy | '';
    tuLuc?: string;
    denLuc?: string;
  }): Promise<void> {
    return downloadFile(`/api/sys/nhat-ky/xuat${toQuery(params)}`, 'nhat-ky-he-thong.csv');
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lấy danh sách tham số hệ thống (UC-SYS-16)
   */
  danhSachThamSo(): Promise<ThamSoPhanHoi[]> {
    return apiRequest('/api/sys/tham-so');
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Sửa giá trị tham số hệ thống kèm lý do và phiên bản khóa lạc quan (UC-SYS-16)
   */
  suaThamSo(id: string, giaTri: string, lyDoSua: string, phienBan: number): Promise<ThamSoPhanHoi> {
    return apiRequest(`/api/sys/tham-so/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ giaTri, lyDoSua, phienBan }),
    });
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tra cứu danh mục dùng chung có lọc và phân trang (UC-SYS-15)
   */
  timDanhMuc(params: {
    loaiDanhMuc?: LoaiDanhMuc | '';
    tuKhoa?: string;
    chiDangDung?: boolean;
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<DanhMucDungChungPhanHoi>> {
    return apiRequest(`/api/sys/danh-muc${toQuery(params)}`);
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Thêm mới hoặc cập nhật các mục danh mục dùng chung (UC-SYS-15)
   */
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

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lấy đề xuất các lượt gán vai trò cần rà soát định kỳ (UC-SYS-14)
   */
  layDeXuatRaSoat(): Promise<DeXuatRaSoatPhanHoi> {
    return apiRequest('/api/sys/ra-soat-quyen/de-xuat');
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lấy lịch sử các đợt rà soát quyền (UC-SYS-14)
   */
  lichSuRaSoat(): Promise<RaSoatQuyenPhanHoi[]> {
    return apiRequest('/api/sys/ra-soat-quyen');
  },

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Lưu kết quả rà soát quyền và thu hồi các lượt gán được chọn (UC-SYS-14)
   */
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
