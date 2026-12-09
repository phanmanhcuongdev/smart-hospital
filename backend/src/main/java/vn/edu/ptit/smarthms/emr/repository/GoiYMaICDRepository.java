package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.GoiYMaICD;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository lưu gợi ý mã ICD-10 tất định từ bệnh sử (UC-EMR-36)
 */
public interface GoiYMaICDRepository extends JpaRepository<GoiYMaICD, UUID> {

    @EntityGraph(attributePaths = {"icd10"})
    List<GoiYMaICD> findByLuotKhamIdOrderByThuTuAsc(UUID luotKhamId);
}
