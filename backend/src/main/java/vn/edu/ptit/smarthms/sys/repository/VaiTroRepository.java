package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.VaiTro;

import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblVaiTro
 */
public interface VaiTroRepository extends JpaRepository<VaiTro, UUID> {
    Optional<VaiTro> findByMaVaiTro(String maVaiTro);
    boolean existsByMaVaiTro(String maVaiTro);
    boolean existsByMaVaiTroAndIdNot(String maVaiTro, UUID id);
}
