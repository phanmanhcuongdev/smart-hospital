package vn.edu.ptit.smarthms.hr.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import vn.edu.ptit.smarthms.hr.domain.GiayPhepHanhNghe;
import vn.edu.ptit.smarthms.hr.domain.HopDongLaoDong;
import vn.edu.ptit.smarthms.hr.domain.KhenThuongKyLuat;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.domain.QuyetDinhNhanSu;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Tập hợp các DTO yêu cầu (*YeuCau) của module HR đúng quy chuẩn thiết kế IV.0 và IV.2.2
 */
public final class HrYeuCauDto {

    private HrYeuCauDto() {}

    public record LuuNhanVienYeuCau(
        @NotBlank(message = "Mã nhân viên không được để trống") @Size(max = 20) String maNhanVien,
        @NotBlank(message = "Họ tên không được để trống") @Size(max = 200) String hoTen,
        @NotNull(message = "Ngày sinh không được để trống") @Past(message = "Ngày sinh phải ở quá khứ") LocalDate ngaySinh,
        @NotNull(message = "Giới tính không được để trống") NhanVien.GioiTinh gioiTinh,
        @NotBlank(message = "Số căn cước công dân không được để trống") @Pattern(regexp = "^(\\d{9}|\\d{12})$", message = "Số căn cước công dân phải gồm 9 hoặc 12 chữ số") String soCanCuoc,
        @Email(message = "Email công vụ không đúng định dạng") @Size(max = 200) String email,
        @Pattern(regexp = "^$|^0\\d{9}$", message = "Số điện thoại phải gồm 10 chữ số bắt đầu bằng 0") String soDienThoai,
        @Size(max = 300) String diaChi,
        LocalDate ngayVaoLam,
        @NotNull(message = "Phải chọn khoa phòng") UUID khoaPhongId,
        @NotNull(message = "Phải chọn vị trí việc làm") UUID viTriViecLamId,
        NhanVien.TrangThai trangThai,
        Integer phienBan
    ) {}

    public record LuuKhoaPhongYeuCau(
        UUID id,
        @NotBlank(message = "Mã khoa không được để trống") @Size(max = 20) String maKhoa,
        @NotBlank(message = "Tên khoa không được để trống") @Size(max = 200) String tenKhoa,
        @NotNull(message = "Loại khoa không được để trống") KhoaPhong.LoaiKhoa loaiKhoa,
        Boolean dangHoatDong,
        Integer phienBan
    ) {}

    public record LuuViTriYeuCau(
        UUID id,
        @NotBlank(message = "Mã vị trí không được để trống") @Size(max = 20) String maViTri,
        @NotBlank(message = "Tên vị trí không được để trống") @Size(max = 200) String tenViTri,
        @NotNull(message = "Phải xác định yêu cầu giấy phép hành nghề") Boolean canGiayPhep,
        @Size(max = 50) String vaiTroMacDinh,
        Boolean dangDung,
        Integer phienBan
    ) {}

    public record LuuHopDongYeuCau(
        @NotBlank(message = "Số hợp đồng không được để trống") @Size(max = 30) String soHopDong,
        @NotNull(message = "Loại hợp đồng không được để trống") HopDongLaoDong.LoaiHopDong loaiHopDong,
        @NotNull(message = "Ngày ký không được để trống") LocalDate ngayKy,
        @NotNull(message = "Ngày bắt đầu hiệu lực không được để trống") LocalDate tuNgay,
        LocalDate denNgay,
        UUID hopDongGocId,
        @Size(max = 500) String fileScan
    ) {}

    public record ChamDutHopDongYeuCau(
        @NotBlank(message = "Phải nhập lý do chấm dứt hợp đồng") String lyDoChamDut
    ) {}

    public record GhiGiayPhepYeuCau(
        @NotBlank(message = "Số giấy phép không được để trống") @Size(max = 30) String soGiayPhep,
        @NotBlank(message = "Phạm vi hành nghề không được để trống") @Size(max = 300) String phamViHanhNghe,
        @Size(max = 200) String noiCap,
        @NotNull(message = "Ngày cấp không được để trống") LocalDate ngayCap,
        LocalDate ngayHetHan,
        @Size(max = 500) String fileScan
    ) {}

    public record XacMinhGiayPhepYeuCau(
        @NotNull(message = "Phải chọn trạng thái xử lý giấy phép") GiayPhepHanhNghe.TrangThaiXacMinh trangThaiXacMinh,
        String lyDo
    ) {}

    public record GhiDaoTaoYeuCau(
        @NotBlank(message = "Tên khóa học không được để trống") @Size(max = 300) String tenKhoaHoc,
        @Size(max = 200) String donViToChuc,
        @NotNull(message = "Ngày bắt đầu không được để trống") LocalDate tuNgay,
        LocalDate denNgay,
        @NotNull(message = "Số tiết đào tạo không được để trống") @Min(value = 1, message = "Số tiết phải lớn hơn 0") Integer soTiet,
        @Size(max = 50) String soChungChi,
        @Size(max = 500) String fileScan
    ) {}

    public record HocVienCmeYeuCau(
        @NotNull(message = "Phải chọn nhân viên học CME") UUID nhanVienId,
        @Size(max = 50) String soChungChi
    ) {}

    public record GhiDaoTaoTheoLopYeuCau(
        @NotBlank(message = "Tên khóa học không được để trống") @Size(max = 300) String tenKhoaHoc,
        @Size(max = 200) String donViToChuc,
        @NotNull(message = "Ngày bắt đầu không được để trống") LocalDate tuNgay,
        LocalDate denNgay,
        @NotNull(message = "Số tiết đào tạo không được để trống") @Min(value = 1, message = "Số tiết phải lớn hơn 0") Integer soTiet,
        @Size(max = 500) String fileScan,
        @NotEmpty(message = "Danh sách học viên CME không được để trống")
        @Size(max = 200, message = "Một lớp CME ghi tối đa 200 học viên")
        List<@Valid @NotNull HocVienCmeYeuCau> danhSachHocVien
    ) {}

    public record SoanQuyetDinhYeuCau(
        @NotBlank(message = "Số quyết định không được để trống") @Size(max = 30) String soQuyetDinh,
        @NotNull(message = "Phải chọn nhân viên") UUID tblNhanVienId,
        @NotNull(message = "Loại quyết định không được để trống") QuyetDinhNhanSu.LoaiQuyetDinh loaiQuyetDinh,
        @NotNull(message = "Ngày hiệu lực không được để trống") LocalDate ngayHieuLuc,
        @NotBlank(message = "Lý do không được để trống") String lyDo,
        UUID khoaMoiId,
        UUID viTriMoiId
    ) {}

    public record DuyetQuyetDinhYeuCau(
        @NotNull(message = "Phải chọn phê duyệt hoặc từ chối") Boolean pheDuyet,
        String lyDoThuHoi,
        Boolean traLai
    ) {}

    public record ThuHoiQuyetDinhYeuCau(
        @NotBlank(message = "Phải nhập lý do thu hồi quyết định") String lyDoThuHoi
    ) {}

    public record GhiKhenThuongKyLuatYeuCau(
        @NotNull(message = "Loại quyết định không được để trống") KhenThuongKyLuat.Loai loai,
        @NotBlank(message = "Hình thức không được để trống") @Size(max = 100) String hinhThuc,
        @NotBlank(message = "Số quyết định không được để trống") @Size(max = 30) String soQuyetDinh,
        @NotNull(message = "Ngày quyết định không được để trống") LocalDate ngayQuyetDinh,
        @NotBlank(message = "Lý do không được để trống") String lyDo,
        @Size(max = 500) String fileScan
    ) {}

    public record DuyetKhenThuongKyLuatYeuCau(
        @NotNull(message = "Phải chọn phê duyệt hoặc từ chối") Boolean pheDuyet,
        String lyDoTuChoi
    ) {}

    public record DieuChuyenNhanVienYeuCau(
        @NotNull(message = "Phải chọn khoa phòng mới") UUID khoaMoiId,
        @NotNull(message = "Phải chọn vị trí việc làm mới") UUID viTriMoiId,
        @NotNull(message = "Ngày hiệu lực không được để trống") LocalDate ngayHieuLuc,
        @NotBlank(message = "Phải nhập lý do điều chuyển") String lyDo,
        @Size(max = 30) String soQuyetDinh
    ) {}
}
