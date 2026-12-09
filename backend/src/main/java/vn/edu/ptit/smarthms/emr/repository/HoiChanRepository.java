package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.HoiChan;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý hội chẩn ca bệnh khó (UC-EMR-22)
 */
public interface HoiChanRepository extends JpaRepository<HoiChan, UUID> {

    @EntityGraph(attributePaths = {"nguoiDeNghi", "nguoiChuTri"})
    List<HoiChan> findByLuotKhamIdOrderByNgayTaoDesc(UUID luotKhamId);
}
