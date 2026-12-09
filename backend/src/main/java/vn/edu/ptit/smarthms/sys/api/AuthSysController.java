package vn.edu.ptit.smarthms.sys.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.ptit.smarthms.common.api.ApiPhanHoi;
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.api.dto.SysYeuCauDto;
import vn.edu.ptit.smarthms.sys.service.XacThucService;

import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Controller xác thực phiên, CSRF, đổi mật khẩu và khôi phục mật khẩu (UC-SYS-01..04)
 */
@RestController
@RequestMapping("/api/sys")
public class AuthSysController {

    private final XacThucService xacThucService;

    public AuthSysController(XacThucService xacThucService) {
        this.xacThucService = xacThucService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cấp CSRF token ban đầu qua cookie XSRF-TOKEN cho ứng dụng SPA
     */
    @GetMapping("/csrf")
    public ApiPhanHoi<Map<String, String>> layCsrf(CsrfToken token) {
        return ApiPhanHoi.thanhCong("Khởi tạo mã bảo vệ phiên thành công.", Map.of(
            "token", token.getToken(),
            "headerName", token.getHeaderName()
        ));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đăng nhập hệ thống bằng tên đăng nhập và mật khẩu (UC-SYS-01)
     */
    @PostMapping("/dang-nhap")
    public ApiPhanHoi<SysPhanHoiDto.TaiKhoanPhanHoi> dangNhap(
        @Valid @RequestBody SysYeuCauDto.DangNhapTaiKhoanYeuCau yeuCau,
        HttpServletRequest request,
        HttpServletResponse response
    ) {
        return ApiPhanHoi.thanhCong("Đăng nhập thành công.", xacThucService.dangNhap(yeuCau, request, response));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đăng xuất khỏi phiên làm việc hiện tại (UC-SYS-02)
     */
    @PostMapping("/dang-xuat")
    public ApiPhanHoi<Void> dangXuat(HttpServletResponse response) {
        xacThucService.dangXuat(response);
        return ApiPhanHoi.thanhCong("Đăng xuất thành công.");
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đổi mật khẩu của người dùng đang đăng nhập (UC-SYS-02)
     */
    @PostMapping("/tai-khoan/doi-mat-khau")
    public ApiPhanHoi<SysPhanHoiDto.TaiKhoanPhanHoi> doiMatKhau(
        @Valid @RequestBody SysYeuCauDto.DoiMatKhauTaiKhoanYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Đổi mật khẩu thành công.", xacThucService.doiMatKhau(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu hoặc xác nhận mã OTP lấy lại mật khẩu (UC-SYS-03)
     */
    @PostMapping("/lay-lai-mat-khau")
    public ApiPhanHoi<SysPhanHoiDto.LayLaiMatKhauPhanHoi> layLaiMatKhau(
        @Valid @RequestBody SysYeuCauDto.LayLaiMatKhauTaiKhoanYeuCau yeuCau
    ) {
        SysPhanHoiDto.LayLaiMatKhauPhanHoi kq = xacThucService.layLaiMatKhau(yeuCau);
        return ApiPhanHoi.thanhCong(kq.trangThai(), kq);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem thông tin tài khoản cá nhân, vai trò và phiên đăng nhập (UC-SYS-04)
     */
    @GetMapping("/tai-khoan/cua-toi")
    public ApiPhanHoi<SysPhanHoiDto.HoSoCaNhanPhanHoi> xemCuaToi() {
        return ApiPhanHoi.thanhCong("Lấy thông tin tài khoản thành công.", xacThucService.xemCuaToi());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tự đóng một phiên đăng nhập lạ thuộc tài khoản cá nhân (UC-SYS-04)
     */
    @DeleteMapping("/tai-khoan/cua-toi/phien/{id}")
    public ApiPhanHoi<Void> huyPhien(@PathVariable UUID id) {
        xacThucService.huyPhienCuaToi(id);
        return ApiPhanHoi.thanhCong("Đã hủy phiên đăng nhập.");
    }
}
