package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.emr.domain.DanhMucICD10;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository tra cứu danh mục mã bệnh ICD-10 (UC-EMR-07, 36)
 */
public interface DanhMucICD10Repository extends JpaRepository<DanhMucICD10, UUID>, JpaSpecificationExecutor<DanhMucICD10> {
    Optional<DanhMucICD10> findByMaICD(String maICD);
    List<DanhMucICD10> findByDangDungTrue();
}
