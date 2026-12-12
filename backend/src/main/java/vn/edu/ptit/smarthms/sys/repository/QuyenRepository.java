package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.Quyen;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Kho truy vấn bảng tblQuyen
 */
public interface QuyenRepository extends JpaRepository<Quyen, UUID> {
    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tìm quyền theo mã quyền
     */
    Optional<Quyen> findByMaQuyen(String maQuyen);
    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy danh mục quyền sắp xếp theo mã phục vụ màn hình phân quyền
     */
    List<Quyen> findAllByOrderByMaQuyenAsc();
}
