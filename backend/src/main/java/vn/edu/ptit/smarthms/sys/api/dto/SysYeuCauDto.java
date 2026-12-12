package vn.edu.ptit.smarthms.sys.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.edu.ptit.smarthms.sys.domain.DanhMucDungChung;
import vn.edu.ptit.smarthms.sys.domain.PhamViQuyen;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Tập hợp các DTO yêu cầu (*YeuCau) của module SYS đúng quy chuẩn thiết kế IV.0 và IV.2.10
 */
public final class SysYeuCauDto {

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Chặn khởi tạo đối tượng cho lớp tiện ích tĩnh SysYeuCauDto
     */
    private SysYeuCauDto() {}

    public record DangNhapTaiKhoanYeuCau(
        @NotBlank(message = "Tên đăng nhập không được để trống") String tenDangNhap,
        @NotBlank(message = "Mật khẩu không được để trống") String matKhau
    ) {}

    public record DoiMatKhauTaiKhoanYeuCau(
        @NotBlank(message = "Mật khẩu hiện tại không được để trống") String matKhauCu,
        @NotBlank(message = "Mật khẩu mới không được để trống") String matKhauMoi
    ) {}

    public record LayLaiMatKhauTaiKhoanYeuCau(
        @NotBlank(message = "Tên đăng nhập không được để trống") String tenDangNhap,
        String maOtp,
        String matKhauMoi
    ) {}

    public record TaoTuHoSoTaiKhoanYeuCau(
        @NotNull(message = "Phải chọn hồ sơ nhân viên") UUID tblNhanVienId,
        @NotBlank(message = "Tên đăng nhập không được để trống") @Size(min = 3, max = 50) String tenDangNhap,
        @NotBlank(message = "Mật khẩu khởi tạo không được để trống") String matKhauTam
    ) {}

    public record KhoaHoacMoTaiKhoanYeuCau(
        @NotNull(message = "Phải chỉ định hành động khóa hoặc mở") Boolean khoa,
        @NotBlank(message = "Phải nhập lý do khóa hoặc mở tài khoản") String lyDo
    ) {}

    public record LuuVaiTroYeuCau(
        UUID id,
        @NotBlank(message = "Mã vai trò không được để trống") @Size(max = 30) String maVaiTro,
        @NotBlank(message = "Tên vai trò không được để trống") @Size(max = 100) String tenVaiTro,
        String module,
        Boolean dangDung,
        Integer phienBan
    ) {}

    public record PhanQuyenMucYeuCau(
        @NotNull UUID tblQuyenId,
        @NotNull PhamViQuyen phamVi
    ) {}

    public record PhanQuyenYeuCau(
        @NotNull List<PhanQuyenMucYeuCau> danhSachQuyen
    ) {}

    public record GanVaiTroYeuCau(
        @NotNull(message = "Phải chọn vai trò") UUID tblVaiTroId,
        UUID khoaApDungId,
        @NotNull(message = "Phải chọn ngày bắt đầu hiệu lực") LocalDate tuNgay,
        LocalDate denNgay
    ) {}

    public record ThuHoiVaiTroYeuCau(
        @NotBlank(message = "Phải nhập lý do thu hồi vai trò") String lyDoThuHoi
    ) {}

    public record DeNghiQuyenYeuCau(
        @NotNull(message = "Phải chọn tài khoản nhân viên") UUID tblTaiKhoanId,
        @NotNull(message = "Phải chọn quyền nhạy cảm") UUID tblQuyenId,
        @NotNull(message = "Phải chọn phạm vi quyền") PhamViQuyen phamVi,
        @NotNull(message = "Phải chọn thời hạn hiệu lực") LocalDate thoiHan,
        @NotBlank(message = "Phải nhập lý do đề nghị") String lyDo
    ) {}

    public record DuyetQuyenYeuCau(
        @NotNull(message = "Phải chọn phê duyệt hoặc từ chối") Boolean pheDuyet,
        String lyDoTuChoi
    ) {}

    public record ApDungSuKienTaiKhoanYeuCau(
        String ghiChuXuLy
    ) {}

    public record SuaThamSoYeuCau(
        @NotBlank(message = "Giá trị tham số không được để trống") String giaTri,
        @NotBlank(message = "Phải nhập lý do sửa tham số") String lyDoSua,
        @NotNull(message = "Thiếu phiên bản khóa lạc quan") Integer phienBan
    ) {}

    public record MucDanhMucYeuCau(
        @NotNull DanhMucDungChung.LoaiDanhMuc loaiDanhMuc,
        @NotBlank @Size(max = 20) String ma,
        @NotBlank @Size(max = 300) String ten,
        UUID danhMucChaId,
        @NotNull LocalDate ngayHieuLuc,
        Boolean dangDung
    ) {}

    public record ApDungDanhMucYeuCau(
        @NotNull List<MucDanhMucYeuCau> danhSachMuc
    ) {}

    public record LuuRaSoatYeuCau(
        @NotBlank(message = "Kỳ rà soát không được để trống") String ky,
        @NotBlank(message = "Kết quả rà soát không được để trống") String ketQua,
        List<UUID> danhSachGanVaiTroThuHoiIds,
        String lyDoThuHoi
    ) {}
}
