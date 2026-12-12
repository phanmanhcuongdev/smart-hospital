package vn.edu.ptit.smarthms.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.audit.NhatKyHoatDongService;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;

import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Dịch vụ kiểm tra mã quyền, phạm vi R/K/V/V4/T và chống tự duyệt tại tầng Service (IV.1, PQ-01..08)
 */
@Service
public class KiemTraQuyenService {

    private final NhatKyHoatDongService nhatKyService;

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Khởi tạo KiemTraQuyenService và tiêm các phụ thuộc cần thiết qua constructor injection
     */
    public KiemTraQuyenService(NhatKyHoatDongService nhatKyService) {
        this.nhatKyService = nhatKyService;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy thông tin người dùng đang đăng nhập hoặc ném lỗi 401
     */
    public HmsUserPrincipal nguoiDungHienTai() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof HmsUserPrincipal principal)) {
            throw NgoaiLeHeThong.chuaXacThuc("Phiên đăng nhập không hợp lệ hoặc đã hết hạn.");
        }
        return principal;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra bắt buộc người dùng phải có mã quyền tương ứng; nếu thiếu ghi nhật ký TU_CHOI và trả HTTP 403
     */
    public HmsUserPrincipal yeuCauQuyen(String maQuyen, String doiTuong, String maDoiTuong) {
        HmsUserPrincipal user = nguoiDungHienTai();
        String module = trichXuatModule(maQuyen);

        if (!user.coQuyen(maQuyen) || laQthtVuotPhamVi(user, module)) {
            nhatKyService.ghiDocLap(
                user.taiKhoanId(),
                null,
                module,
                NhatKy.ThaoTac.XEM,
                doiTuong,
                maDoiTuong,
                Map.of("maQuyen", maQuyen, "lyDo", "Không có quyền thực hiện chức năng"),
                NhatKy.KetQua.TU_CHOI
            );
            throw NgoaiLeHeThong.khongCoQuyen("Bạn không có quyền thực hiện chức năng (" + maQuyen + ").");
        }
        return user;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra quyền theo phạm vi R/K/V/V4/T và đối tượng dữ liệu (chống IDOR)
     */
    public HmsUserPrincipal yeuCauQuyenVaPhamVi(String maQuyen, UUID khoaMucTieuId, UUID nguoiPhuTrachId,
                                                UUID nguoiBenhId, String doiTuong, String maDoiTuong) {
        HmsUserPrincipal user = yeuCauQuyen(maQuyen, doiTuong, maDoiTuong);
        boolean hopLe = user.coPhamViToanVien(maQuyen)
            || user.coPhamViKhoa(maQuyen, khoaMucTieuId)
            || (user.coPhamViRieng(maQuyen) && user.nhanVienId().equals(nguoiPhuTrachId))
            || user.coQuyenKhanCap(maQuyen, nguoiBenhId);

        if (!hopLe) {
            nhatKyService.ghiDocLap(
                user.taiKhoanId(),
                null,
                trichXuatModule(maQuyen),
                NhatKy.ThaoTac.XEM,
                doiTuong,
                maDoiTuong,
                Map.of("maQuyen", maQuyen, "lyDo", "Vượt phạm vi truy cập dữ liệu"),
                NhatKy.KetQua.TU_CHOI
            );
            throw NgoaiLeHeThong.khongCoQuyen("Bạn không được phép truy cập hồ sơ ngoài phạm vi phụ trách.");
        }
        return user;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Thực thi quy tắc bốn mắt V4 (người duyệt phải khác người lập/đề nghị)
     */
    public void kiemTraBonMat(UUID nguoiLapId, String maQuyen, String thongBaoLoi) {
        HmsUserPrincipal user = nguoiDungHienTai();
        if (nguoiLapId != null && nguoiLapId.equals(user.nhanVienId())) {
            nhatKyService.ghiDocLap(
                user.taiKhoanId(),
                null,
                trichXuatModule(maQuyen),
                NhatKy.ThaoTac.SUA,
                "BonMatV4",
                nguoiLapId.toString(),
                Map.of("maQuyen", maQuyen, "lyDo", thongBaoLoi),
                NhatKy.KetQua.TU_CHOI
            );
            throw NgoaiLeHeThong.khongCoQuyen(thongBaoLoi);
        }
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra quy tắc PQ-04 ngăn tài khoản có vai trò ROLE_QTHT truy cập nghiệp vụ ngoài module SYS
     */
    private boolean laQthtVuotPhamVi(HmsUserPrincipal user, String module) {
        if ("SYS".equals(module)) {
            return false;
        }
        return user.roleCodes().contains("ROLE_QTHT");
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Trích xuất mã module từ tiền tố của mã quyền
     */
    private String trichXuatModule(String maQuyen) {
        if (maQuyen == null || !maQuyen.contains("-")) {
            return "SYS";
        }
        return maQuyen.substring(0, maQuyen.indexOf('-'));
    }
}
