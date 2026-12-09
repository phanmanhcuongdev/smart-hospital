package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.QuyenCuaVaiTro;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblQuyenCuaVaiTro
 */
public interface QuyenCuaVaiTroRepository extends JpaRepository<QuyenCuaVaiTro, UUID> {

    @EntityGraph(attributePaths = {"quyen", "vaiTro"})
    List<QuyenCuaVaiTro> findByVaiTroId(UUID vaiTroId);

    @EntityGraph(attributePaths = {"quyen", "vaiTro"})
    List<QuyenCuaVaiTro> findByVaiTroIdIn(List<UUID> vaiTroIds);

    void deleteByVaiTroId(UUID vaiTroId);
}
