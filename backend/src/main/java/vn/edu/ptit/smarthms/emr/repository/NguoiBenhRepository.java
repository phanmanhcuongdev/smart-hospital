package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.emr.domain.NguoiBenh;

import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository tra cứu đọc hồ sơ người bệnh phục vụ EMR (NOI-PAT-EMR-01)
 */
public interface NguoiBenhRepository extends JpaRepository<NguoiBenh, UUID>, JpaSpecificationExecutor<NguoiBenh> {
    Optional<NguoiBenh> findByMaNguoiBenh(String maNguoiBenh);
}
