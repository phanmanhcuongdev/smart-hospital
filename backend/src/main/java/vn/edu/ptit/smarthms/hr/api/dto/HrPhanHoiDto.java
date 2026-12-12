package vn.edu.ptit.smarthms.hr.api.dto;

import vn.edu.ptit.smarthms.hr.domain.GiayPhepHanhNghe;
import vn.edu.ptit.smarthms.hr.domain.HopDongLaoDong;
import vn.edu.ptit.smarthms.hr.domain.KhenThuongKyLuat;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.domain.QuyetDinhNhanSu;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Tập hợp các DTO phản hồi (*PhanHoi) của module HR đúng chuẩn bảo mật che CCCD và IV.0
 */
public final class HrPhanHoiDto {

    private HrPhanHoiDto() {}

    public record NhanVienTomTatPhanHoi(
        UUID id,
        String maNhanVien,
        String hoTen,
        LocalDate ngaySinh,
        NhanVien.GioiTinh gioiTinh,
        String soCanCuoc,
        String email,
        String soDienThoai,
        UUID khoaPhongId,
        String tenKhoaPhong,
        UUID viTriViecLamId,
        String tenViTriViecLam,
        NhanVien.TrangThai trangThai,
        Integer phienBan
    ) {}

    public record QuaTrinhCongTacPhanHoi(
        UUID id,
        UUID khoaPhongId,
        String tenKhoaPhong,
        UUID viTriViecLamId,
        String tenViTriViecLam,
        LocalDate tuNgay,
        LocalDate denNgay,
        String soQuyetDinh,
        boolean daApDung
    ) {}

    public record LichSuTrangThaiPhanHoi(
        UUID id,
        String trangThaiCu,
        String trangThaiMoi,
        OffsetDateTime thoiDiem,
        String soQuyetDinh
    ) {}

    public record HopDongPhanHoi(
        UUID id,
        String soHopDong,
        HopDongLaoDong.LoaiHopDong loaiHopDong,
        LocalDate ngayKy,
        LocalDate tuNgay,
        LocalDate denNgay,
        HopDongLaoDong.TrangThai trangThai,
        String lyDoChamDut,
        UUID hopDongGocId,
        String fileScan
    ) {}

    public record GiayPhepPhanHoi(
        UUID id,
        UUID nhanVienId,
        String maNhanVien,
        String hoTenNhanVien,
        String tenKhoaPhong,
        String soGiayPhep,
        String phamViHanhNghe,
        String noiCap,
        LocalDate ngayCap,
        LocalDate ngayHetHan,
        GiayPhepHanhNghe.TrangThaiXacMinh trangThaiXacMinh,
        String lyDoThuHoi,
        String fileScan,
        Long soNgayConLai,
        String mucCanhBao
    ) {}

    public record DaoTaoPhanHoi(
        UUID id,
        String tenKhoaHoc,
        String donViToChuc,
        LocalDate tuNgay,
        LocalDate denNgay,
        Integer soTiet,
        String soChungChi,
        String fileScan
    ) {}

    public record DaoTaoHocVienPhanHoi(
        UUID daoTaoId,
        UUID nhanVienId,
        String maNhanVien,
        String hoTenNhanVien,
        Integer soTiet,
        String soChungChi
    ) {}

    public record DaoTaoTheoLopPhanHoi(
        String tenKhoaHoc,
        int soHocVien,
        List<DaoTaoHocVienPhanHoi> danhSachHocVien
    ) {}

    public record KhenThuongKyLuatPhanHoi(
        UUID id,
        KhenThuongKyLuat.Loai loai,
        String hinhThuc,
        String soQuyetDinh,
        LocalDate ngayQuyetDinh,
        String lyDo,
        String tenNguoiKy,
        String fileScan,
        KhenThuongKyLuat.TrangThai trangThai,
        String tenNguoiDuyet,
        java.time.OffsetDateTime ngayDuyet,
        String lyDoTuChoi
    ) {}

    public record NhanVienChiTietPhanHoi(
        NhanVienTomTatPhanHoi nhanVien,
        String diaChi,
        LocalDate ngayVaoLam,
        List<QuaTrinhCongTacPhanHoi> quaTrinhCongTac,
        List<LichSuTrangThaiPhanHoi> lichSuTrangThai,
        List<HopDongPhanHoi> hopDong,
        List<GiayPhepPhanHoi> giayPhep,
        List<DaoTaoPhanHoi> daoTao,
        int tongSoTietCme,
        List<KhenThuongKyLuatPhanHoi> khenThuongKyLuat
    ) {}

    public record NhanVienChinhSuaPhanHoi(
        NhanVienTomTatPhanHoi nhanVien,
        String diaChi,
        LocalDate ngayVaoLam
    ) {}

    public record KhoaPhongPhanHoi(
        UUID id,
        String maKhoa,
        String tenKhoa,
        KhoaPhong.LoaiKhoa loaiKhoa,
        boolean dangHoatDong,
        long soNhanVienDangLam,
        Integer phienBan
    ) {}

    public record ViTriViecLamPhanHoi(
        UUID id,
        String maViTri,
        String tenViTri,
        boolean canGiayPhep,
        String vaiTroMacDinh,
        boolean dangDung,
        Integer phienBan
    ) {}

    public record QuyetDinhNhanSuPhanHoi(
        UUID id,
        String soQuyetDinh,
        UUID nhanVienId,
        String maNhanVien,
        String hoTenNhanVien,
        QuyetDinhNhanSu.LoaiQuyetDinh loaiQuyetDinh,
        LocalDate ngayHieuLuc,
        String lyDo,
        UUID khoaMoiId,
        String tenKhoaMoi,
        UUID viTriMoiId,
        String tenViTriMoi,
        QuyetDinhNhanSu.TrangThai trangThai,
        UUID nguoiSoanId,
        String tenNguoiSoan,
        String tenNguoiDuyet,
        String lyDoThuHoi,
        boolean daApDung,
        OffsetDateTime ngayTao
    ) {}

    public record NhomThongKe(String ten, long soLuong) {}

    public record BaoCaoNhanLucPhanHoi(
        long tongNhanVien,
        long dangLamViec,
        long tamDinhChi,
        long daNghiViec,
        long choNhanViec,
        long soCoGiayPhepHopLe,
        long soSapHetHan90Ngay,
        List<NhomThongKe> theoKhoa,
        List<NhomThongKe> theoViTri
    ) {}
}
