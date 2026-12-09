package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.GiayRaVien;

import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý giấy ra viện và tóm tắt bệnh án (UC-EMR-27)
 */
public interface GiayRaVienRepository extends JpaRepository<GiayRaVien, UUID> {

    @EntityGraph(attributePaths = {"nguoiKy"})
    Optional<GiayRaVien> findByLuotKhamId(UUID luotKhamId);
}
