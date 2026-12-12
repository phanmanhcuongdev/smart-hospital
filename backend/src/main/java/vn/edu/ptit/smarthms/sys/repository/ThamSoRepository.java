package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.ThamSo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Kho truy vấn bảng tblThamSo quản lý tham số hệ thống
 */
public interface ThamSoRepository extends JpaRepository<ThamSo, UUID> {
    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tìm tham số hệ thống theo tên (ví dụ số lần đăng nhập sai, thời gian khóa)
     */
    Optional<ThamSo> findByTen(String ten);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy danh sách tham số hệ thống sắp xếp theo tên (UC-SYS-16)
     */
    @EntityGraph(attributePaths = {"nguoiCapNhatThamSo"})
    List<ThamSo> findAllByOrderByTenAsc();
}
