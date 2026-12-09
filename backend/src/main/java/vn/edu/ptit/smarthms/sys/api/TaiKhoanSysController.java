package vn.edu.ptit.smarthms.sys.api;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.ptit.smarthms.common.api.ApiPhanHoi;
import vn.edu.ptit.smarthms.common.api.TrangPhanHoi;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.domain.SuKienNhanSu;
import vn.edu.ptit.smarthms.hr.service.NhanSuNenTangService;
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.api.dto.SysYeuCauDto;
import vn.edu.ptit.smarthms.sys.domain.TaiKhoan;
import vn.edu.ptit.smarthms.sys.service.QuanTriTaiKhoanService;

import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Controller quản trị tài khoản, sự kiện nhân sự lỗi và API tra cứu phụ trợ (UC-SYS-05, 11, 12)
 */
@RestController
@RequestMapping("/api/sys")
public class TaiKhoanSysController {

    private final QuanTriTaiKhoanService quanTriTaiKhoanService;
    private final NhanSuNenTangService nhanSuService;
    private final KiemTraQuyenService kiemTraQuyenService;

    public TaiKhoanSysController(
        QuanTriTaiKhoanService quanTriTaiKhoanService,
        NhanSuNenTangService nhanSuService,
        KiemTraQuyenService kiemTraQuyenService
    ) {
        this.quanTriTaiKhoanService = quanTriTaiKhoanService;
        this.nhanSuService = nhanSuService;
        this.kiemTraQuyenService = kiemTraQuyenService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tìm kiếm danh sách tài khoản hệ thống có phân trang phía server (API phụ trợ UC-SYS-05/11)
     */
    @GetMapping("/tai-khoan")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.TaiKhoanPhanHoi>> danhSachTaiKhoan(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(required = false) TaiKhoan.TrangThai trangThai,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách tài khoản thành công.",
            quanTriTaiKhoanService.danhSachTaiKhoan(tuKhoa, trangThai, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tìm nhân viên đang làm việc chưa có tài khoản cho ô gợi ý autocomplete (API phụ trợ UC-SYS-05)
     */
    @GetMapping("/nhan-vien-chua-co-tai-khoan")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.NhanVienChuaTaiKhoanPhanHoi>> timNhanVienChuaCoTaiKhoan(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tìm nhân viên chưa có tài khoản thành công.",
            quanTriTaiKhoanService.timNhanVienChuaCoTaiKhoan(tuKhoa, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo tài khoản mới từ hồ sơ nhân viên HR (UC-SYS-05)
     */
    @PostMapping("/tai-khoan")
    public ApiPhanHoi<SysPhanHoiDto.TaiKhoanPhanHoi> taoTaiKhoan(
        @Valid @RequestBody SysYeuCauDto.TaoTuHoSoTaiKhoanYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Tạo tài khoản thành công.", quanTriTaiKhoanService.taoTuHoSo(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Khóa hoặc mở khóa tài khoản người dùng (UC-SYS-11)
     */
    @PostMapping("/tai-khoan/{id}/khoa")
    public ApiPhanHoi<SysPhanHoiDto.TaiKhoanPhanHoi> khoaHoacMo(
        @PathVariable UUID id,
        @Valid @RequestBody SysYeuCauDto.KhoaHoacMoTaiKhoanYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Cập nhật trạng thái tài khoản thành công.", quanTriTaiKhoanService.khoaHoacMo(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy danh sách sự kiện nhân sự đồng bộ HR-SYS (API phụ trợ UC-SYS-12)
     */
    @GetMapping("/su-kien-nhan-su")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.SuKienNhanSuPhanHoi>> danhSachSuKien(
        @RequestParam(required = false) SuKienNhanSu.TrangThaiGui trangThaiGui,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách sự kiện nhân sự thành công.",
            quanTriTaiKhoanService.danhSachSuKienNhanSu(trangThaiGui, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Áp dụng thủ công sự kiện nhân sự gửi lỗi (UC-SYS-12)
     */
    @PostMapping("/su-kien-nhan-su/{id}/ap-dung")
    public ApiPhanHoi<SysPhanHoiDto.SuKienNhanSuPhanHoi> apDungSuKien(
        @PathVariable UUID id,
        @RequestBody(required = false) SysYeuCauDto.ApDungSuKienTaiKhoanYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong(
            "Áp dụng sự kiện nhân sự thành công.",
            quanTriTaiKhoanService.apDungSuKien(id, yeuCau)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu khoa phòng phục vụ các ô tìm kiếm gợi ý dùng chung (API phụ trợ TD-ISS-03)
     */
    @GetMapping("/tra-cuu/khoa-phong")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.KhoaPhongTraCuuPhanHoi>> traCuuKhoaPhong(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(required = false) KhoaPhong.LoaiKhoa loaiKhoa,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        kiemTraQuyenService.nguoiDungHienTai();
        var page = nhanSuService.traCuuKhoaPhong(tuKhoa, loaiKhoa, true, trang, kichThuoc)
            .map(k -> new SysPhanHoiDto.KhoaPhongTraCuuPhanHoi(k.getId(), k.getMaKhoa(), k.getTenKhoa(), k.getLoaiKhoa().name()));
        return ApiPhanHoi.thanhCong("Tra cứu khoa phòng thành công.", TrangPhanHoi.tuPage(page));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu nhân viên đang làm việc phục vụ các ô tìm kiếm gợi ý liên module (API phụ trợ TD-ISS-03)
     */
    @GetMapping("/tra-cuu/nhan-vien")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.NhanVienTraCuuPhanHoi>> traCuuNhanVien(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(required = false) UUID khoaId,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        kiemTraQuyenService.nguoiDungHienTai();
        var page = nhanSuService.traCuuNhanVien(tuKhoa, khoaId, NhanVien.TrangThai.DANG_LAM_VIEC, trang, kichThuoc)
            .map(n -> new SysPhanHoiDto.NhanVienTraCuuPhanHoi(
                n.getId(),
                n.getMaNhanVien(),
                n.getHoTen(),
                n.getKhoaPhong() != null ? n.getKhoaPhong().getId() : null,
                n.getKhoaPhong() != null ? n.getKhoaPhong().getTenKhoa() : null,
                n.getViTriViecLam() != null ? n.getViTriViecLam().getTenViTri() : null
            ));
        return ApiPhanHoi.thanhCong("Tra cứu nhân viên thành công.", TrangPhanHoi.tuPage(page));
    }
}
