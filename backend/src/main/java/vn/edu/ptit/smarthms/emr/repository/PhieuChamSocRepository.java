package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.PhieuChamSoc;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý phiếu chăm sóc điều dưỡng (UC-EMR-24)
 */
public interface PhieuChamSocRepository extends JpaRepository<PhieuChamSoc, UUID> {

    @EntityGraph(attributePaths = {"nguoiGhi"})
    List<PhieuChamSoc> findByLuotKhamIdOrderByThoiGianDesc(UUID luotKhamId);
}
