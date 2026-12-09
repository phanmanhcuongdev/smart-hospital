package vn.edu.ptit.smarthms.common.security;

import vn.edu.ptit.smarthms.sys.domain.PhamViQuyen;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Đối tượng xác thực lưu thông tin tài khoản, nhân viên, vai trò và quyền theo phạm vi trong SecurityContext
 */
public record HmsUserPrincipal(
    UUID taiKhoanId,
    UUID nhanVienId,
    String tenDangNhap,
    String hoTen,
    UUID khoaPhongId,
    String tenKhoaPhong,
    String maPhien,
    boolean phaiDoiMatKhau,
    Set<String> roleCodes,
    Map<String, List<QuyenHieuLuc>> permissions,
    Set<UUID> emergencyPatientIds
) {
    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Mô tả một quyền hiệu lực kèm phạm vi và khoa áp dụng
     */
    public record QuyenHieuLuc(PhamViQuyen phamVi, UUID khoaApDungId) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm tra người dùng có sở hữu một mã quyền cụ thể hay không
     */
    public boolean coQuyen(String maQuyen) {
        return permissions.containsKey(maQuyen) && !permissions.get(maQuyen).isEmpty();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm tra người dùng có phạm vi toàn viện hoặc bốn mắt đối với mã quyền
     */
    public boolean coPhamViToanVien(String maQuyen) {
        List<QuyenHieuLuc> list = permissions.get(maQuyen);
        if (list == null) return false;
        return list.stream().anyMatch(q -> q.phamVi() == PhamViQuyen.V || q.phamVi() == PhamViQuyen.V4);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm tra người dùng có phạm vi khoa phòng khớp khoa mục tiêu
     */
    public boolean coPhamViKhoa(String maQuyen, UUID targetKhoaId) {
        if (targetKhoaId == null) return false;
        List<QuyenHieuLuc> list = permissions.get(maQuyen);
        if (list == null) return false;
        return list.stream().anyMatch(q ->
            q.phamVi() == PhamViQuyen.K && (
                targetKhoaId.equals(q.khoaApDungId()) ||
                (q.khoaApDungId() == null && targetKhoaId.equals(this.khoaPhongId))
            )
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm tra người dùng có phạm vi phụ trách riêng đối với mã quyền
     */
    public boolean coPhamViRieng(String maQuyen) {
        List<QuyenHieuLuc> list = permissions.get(maQuyen);
        if (list == null) return false;
        return list.stream().anyMatch(q -> q.phamVi() == PhamViQuyen.R);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm tra người dùng có quyền mở hồ sơ khẩn cấp phạm vi T còn hiệu lực trên người bệnh
     */
    public boolean coQuyenKhanCap(String maQuyen, UUID nguoiBenhId) {
        if (nguoiBenhId == null || emergencyPatientIds == null || !emergencyPatientIds.contains(nguoiBenhId)) {
            return false;
        }
        if (!Set.of("EMR-01", "EMR-05", "EMR-09", "EMR-14", "EMR-34").contains(maQuyen)) {
            return false;
        }
        List<QuyenHieuLuc> list34 = permissions.get("EMR-34");
        return list34 != null && list34.stream()
            .anyMatch(q -> q.phamVi() == PhamViQuyen.T || q.phamVi() == PhamViQuyen.K);
    }
}
