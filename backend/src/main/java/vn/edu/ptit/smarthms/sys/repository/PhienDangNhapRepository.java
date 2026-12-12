package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.sys.domain.PhienDangNhap;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Kho truy vấn bảng tblPhienDangNhap quản lý phiên và thu hồi phiên khi khóa tài khoản/điều chuyển
 */
public interface PhienDangNhapRepository extends JpaRepository<PhienDangNhap, UUID> {

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tìm phiên đăng nhập theo mã phiên (giá trị băm cookie) kèm tài khoản và khoa để xác thực mỗi yêu cầu
     */
    @EntityGraph(attributePaths = {"taiKhoan", "taiKhoan.nhanVien", "taiKhoan.nhanVien.khoaPhong"})
    Optional<PhienDangNhap> findByMaPhien(String maPhien);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy lịch sử phiên đăng nhập của tài khoản, mới nhất trước
     */
    List<PhienDangNhap> findByTaiKhoanIdOrderByBatDauDesc(UUID taiKhoanId);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Gia hạn thời điểm hết hạn của phiên đang mở (sliding timeout 30 phút)
     */
    @Modifying
    @Query("""
        UPDATE PhienDangNhap p
        SET p.hetHan = :hetHanMoi, p.ngaySua = :lucSua
        WHERE p.id = :phienId
          AND p.trangThai = vn.edu.ptit.smarthms.sys.domain.PhienDangNhap$TrangThai.DANG_MO
        """)
    int giaHanPhien(@Param("phienId") UUID phienId, @Param("hetHanMoi") OffsetDateTime hetHanMoi, @Param("lucSua") OffsetDateTime lucSua);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Hủy toàn bộ phiên đang mở của tài khoản khi khóa, đổi mật khẩu hoặc đồng bộ sự kiện nhân sự
     */
    @Modifying
    @Query("""
        UPDATE PhienDangNhap p
        SET p.trangThai = vn.edu.ptit.smarthms.sys.domain.PhienDangNhap$TrangThai.BI_HUY
        WHERE p.taiKhoan.id = :taiKhoanId
          AND p.trangThai = vn.edu.ptit.smarthms.sys.domain.PhienDangNhap$TrangThai.DANG_MO
        """)
    int huyTatCaPhienDangMo(@Param("taiKhoanId") UUID taiKhoanId);
}
