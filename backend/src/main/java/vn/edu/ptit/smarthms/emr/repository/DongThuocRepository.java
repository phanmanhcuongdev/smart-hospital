package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.DongThuoc;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý từng dòng thuốc trong đơn thuốc (UC-EMR-16)
 */
public interface DongThuocRepository extends JpaRepository<DongThuoc, UUID> {

    @EntityGraph(attributePaths = {"thuoc"})
    List<DongThuoc> findByDonThuocIdOrderByNgayTaoAscIdAsc(UUID donThuocId);
}
