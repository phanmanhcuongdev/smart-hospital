package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.DonThuoc;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý đơn thuốc ngoại trú EMR (UC-EMR-16..18)
 */
public interface DonThuocRepository extends JpaRepository<DonThuoc, UUID> {

    @EntityGraph(attributePaths = {"luotKham", "luotKham.nguoiBenh", "nguoiKy"})
    List<DonThuoc> findByLuotKhamIdOrderByNgayTaoDesc(UUID luotKhamId);

    @EntityGraph(attributePaths = {"luotKham", "luotKham.nguoiBenh", "nguoiKy"})
    Optional<DonThuoc> findWithDetailsById(UUID id);
}
