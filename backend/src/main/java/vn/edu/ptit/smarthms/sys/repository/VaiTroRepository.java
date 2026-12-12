package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.VaiTro;

import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Kho truy vấn bảng tblVaiTro
 */
public interface VaiTroRepository extends JpaRepository<VaiTro, UUID> {
    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tìm vai trò theo mã vai trò
     */
    Optional<VaiTro> findByMaVaiTro(String maVaiTro);
    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra trùng mã vai trò khi tạo mới (UC-SYS-06)
     */
    boolean existsByMaVaiTro(String maVaiTro);
    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra trùng mã vai trò với vai trò khác khi cập nhật (UC-SYS-06)
     */
    boolean existsByMaVaiTroAndIdNot(String maVaiTro, UUID id);
}
