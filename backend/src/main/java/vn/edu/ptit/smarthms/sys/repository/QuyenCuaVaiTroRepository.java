package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.QuyenCuaVaiTro;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Kho truy vấn bảng tblQuyenCuaVaiTro
 */
public interface QuyenCuaVaiTroRepository extends JpaRepository<QuyenCuaVaiTro, UUID> {

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy ma trận quyền của một vai trò (UC-SYS-07)
     */
    @EntityGraph(attributePaths = {"quyen", "vaiTro"})
    List<QuyenCuaVaiTro> findByVaiTroId(UUID vaiTroId);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy quyền của nhiều vai trò cùng lúc để dựng danh sách quyền hiệu lực khi đăng nhập
     */
    @EntityGraph(attributePaths = {"quyen", "vaiTro"})
    List<QuyenCuaVaiTro> findByVaiTroIdIn(List<UUID> vaiTroIds);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Xóa toàn bộ quyền gắn với một vai trò
     */
    void deleteByVaiTroId(UUID vaiTroId);
}
