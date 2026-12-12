package vn.edu.ptit.smarthms.sys.api.dto;

import vn.edu.ptit.smarthms.hr.domain.SuKienNhanSu;
import vn.edu.ptit.smarthms.sys.domain.DanhMucDungChung;
import vn.edu.ptit.smarthms.sys.domain.GanVaiTro;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.domain.PhamViQuyen;
import vn.edu.ptit.smarthms.sys.domain.PhienDangNhap;
import vn.edu.ptit.smarthms.sys.domain.QuyenCuaVaiTro;
import vn.edu.ptit.smarthms.sys.domain.TaiKhoan;
import vn.edu.ptit.smarthms.sys.domain.YeuCauQuyen;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Tập hợp các DTO phản hồi (*PhanHoi) của module SYS bảo đảm không rò rỉ dữ liệu nhạy cảm
 */
public final class SysPhanHoiDto {

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Chặn khởi tạo đối tượng cho lớp tiện ích tĩnh SysPhanHoiDto
     */
    private SysPhanHoiDto() {}

    public record TaiKhoanPhanHoi(
        UUID id,
        UUID nhanVienId,
        String maNhanVien,
        String hoTen,
        String tenDangNhap,
        TaiKhoan.TrangThai trangThai,
        boolean phaiDoiMatKhau,
        OffsetDateTime lanDangNhapCuoi,
        String lyDoKhoa,
        UUID khoaPhongId,
        String tenKhoaPhong,
        Set<String> vaiTro,
        Set<String> quyen,
        Integer phienBan
    ) {}

    public record PhienDangNhapPhanHoi(
        UUID id,
        OffsetDateTime batDau,
        OffsetDateTime hetHan,
        String mayTram,
        PhienDangNhap.TrangThai trangThai,
        boolean laPhienHienTai
    ) {}

    public record HoSoCaNhanPhanHoi(
        TaiKhoanPhanHoi taiKhoan,
        List<GanVaiTroPhanHoi> vaiTroDuocGan,
        List<PhienDangNhapPhanHoi> phienDangNhap
    ) {}

    public record LayLaiMatKhauPhanHoi(
        String trangThai,
        String kenhNhan,
        String maOtpMoPhong
    ) {}

    public record VaiTroPhanHoi(
        UUID id,
        String maVaiTro,
        String tenVaiTro,
        String module,
        boolean dangDung,
        long soTaiKhoanDangGan,
        Integer phienBan
    ) {}

    public record QuyenPhanHoi(
        UUID id,
        String maQuyen,
        String tenQuyen,
        String module,
        boolean nhayCam
    ) {}

    public record QuyenCuaVaiTroPhanHoi(
        UUID id,
        UUID vaiTroId,
        UUID quyenId,
        String maQuyen,
        String tenQuyen,
        String module,
        boolean nhayCam,
        PhamViQuyen phamVi,
        QuyenCuaVaiTro.TrangThaiDuyet trangThaiDuyet
    ) {}

    public record GanVaiTroPhanHoi(
        UUID id,
        UUID taiKhoanId,
        String tenDangNhap,
        String hoTenNhanVien,
        UUID vaiTroId,
        String maVaiTro,
        String tenVaiTro,
        UUID khoaApDungId,
        String tenKhoaApDung,
        LocalDate tuNgay,
        LocalDate denNgay,
        String tenNguoiGan,
        GanVaiTro.TrangThai trangThai,
        String lyDoThuHoi
    ) {}

    public record YeuCauQuyenPhanHoi(
        UUID id,
        UUID taiKhoanId,
        String tenDangNhap,
        String hoTenNhanVien,
        UUID quyenId,
        String maQuyen,
        String tenQuyen,
        PhamViQuyen phamVi,
        LocalDate thoiHan,
        String lyDo,
        UUID nguoiDeNghiId,
        String tenNguoiDeNghi,
        YeuCauQuyen.TrangThai trangThai,
        String tenNguoiDuyet,
        String lyDoTuChoi,
        OffsetDateTime ngayTao
    ) {}

    public record SuKienNhanSuPhanHoi(
        UUID id,
        UUID nhanVienId,
        String maNhanVien,
        String hoTenNhanVien,
        SuKienNhanSu.LoaiSuKien loaiSuKien,
        LocalDate ngayHieuLuc,
        Map<String, Object> noiDung,
        SuKienNhanSu.TrangThaiGui trangThaiGui,
        Integer soLanThu,
        OffsetDateTime ngayTao
    ) {}

    public record NhatKyPhanHoi(
        UUID id,
        OffsetDateTime thoiDiem,
        String tenDangNhap,
        String hoTenNhanVien,
        String module,
        NhatKy.ThaoTac thaoTac,
        String doiTuong,
        String maDoiTuong,
        Map<String, Object> giaTriCu,
        Map<String, Object> giaTriMoi,
        String mayTram,
        NhatKy.KetQua ketQua
    ) {}

    public record ThamSoPhanHoi(
        UUID id,
        String ten,
        String giaTri,
        String gioiHan,
        String tenNguoiSua,
        OffsetDateTime thoiGianSua,
        String lyDoSua,
        Integer phienBan
    ) {}

    public record DanhMucDungChungPhanHoi(
        UUID id,
        DanhMucDungChung.LoaiDanhMuc loaiDanhMuc,
        String ma,
        String ten,
        UUID danhMucChaId,
        LocalDate ngayHieuLuc,
        boolean dangDung
    ) {}

    public record RaSoatQuyenPhanHoi(
        UUID id,
        String ky,
        String tenNguoiRaSoat,
        String ketQua,
        OffsetDateTime thoiGian
    ) {}

    public record DeXuatRaSoatPhanHoi(
        List<TaiKhoanPhanHoi> taiKhoanLauKhongDangNhap,
        List<GanVaiTroPhanHoi> ganVaiTroCoQuyenNhayCam
    ) {}

    public record NhanVienChuaTaiKhoanPhanHoi(
        UUID id,
        String maNhanVien,
        String hoTen,
        String email,
        String tenKhoaPhong,
        String tenViTriViecLam,
        String vaiTroMacDinh
    ) {}

    public record KhoaPhongTraCuuPhanHoi(
        UUID id,
        String maKhoa,
        String tenKhoa,
        String loaiKhoa
    ) {}

    public record NhanVienTraCuuPhanHoi(
        UUID id,
        String maNhanVien,
        String hoTen,
        UUID khoaPhongId,
        String tenKhoaPhong,
        String tenViTriViecLam
    ) {}
}
