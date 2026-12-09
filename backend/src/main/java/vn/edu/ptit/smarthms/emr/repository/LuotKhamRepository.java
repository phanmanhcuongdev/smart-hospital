package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.emr.domain.LuotKham;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý lượt khám ngoại trú và đợt điều trị nội trú (UC-EMR-01..03, 09, 19, 20)
 */
public interface LuotKhamRepository extends JpaRepository<LuotKham, UUID>, JpaSpecificationExecutor<LuotKham> {

    @EntityGraph(attributePaths = {"nguoiBenh", "khoaPhong", "bacSiPhuTrach"})
    Optional<LuotKham> findWithDetailsById(UUID id);

    @EntityGraph(attributePaths = {"nguoiBenh", "khoaPhong", "bacSiPhuTrach"})
    List<LuotKham> findByNguoiBenhIdOrderByThoiGianVaoDesc(UUID nguoiBenhId);

    boolean existsByMaLuotKham(String maLuotKham);
}
