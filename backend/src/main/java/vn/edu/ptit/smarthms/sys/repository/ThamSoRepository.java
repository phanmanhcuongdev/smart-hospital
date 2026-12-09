package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.ThamSo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblThamSo quản lý tham số hệ thống
 */
public interface ThamSoRepository extends JpaRepository<ThamSo, UUID> {
    Optional<ThamSo> findByTen(String ten);

    @EntityGraph(attributePaths = {"nguoiCapNhatThamSo"})
    List<ThamSo> findAllByOrderByTenAsc();
}
