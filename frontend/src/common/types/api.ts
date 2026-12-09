/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Định nghĩa các kiểu dữ liệu phản hồi REST API dùng chung khớp ApiPhanHoi và TrangPhanHoi của Backend
 */

export interface ApiPhanHoi<T> {
  thanhCong: boolean;
  thongBao: string;
  duLieu: T;
  thoiDiem?: string;
}

export interface TrangPhanHoi<T> {
  danhSach: T[];
  trang: number;
  kichThuoc: number;
  tongSoPhanTu: number;
  tongSoTrang: number;
}

export type PhamViQuyen = 'R' | 'K' | 'V' | 'V4' | 'T';
