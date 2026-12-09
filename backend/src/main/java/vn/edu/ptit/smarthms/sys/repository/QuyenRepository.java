package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.Quyen;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblQuyen
 */
public interface QuyenRepository extends JpaRepository<Quyen, UUID> {
    Optional<Quyen> findByMaQuyen(String maQuyen);
    List<Quyen> findAllByOrderByMaQuyenAsc();
}
