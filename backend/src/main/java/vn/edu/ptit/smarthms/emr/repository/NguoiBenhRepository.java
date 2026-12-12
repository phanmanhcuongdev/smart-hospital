package vn.edu.ptit.smarthms.emr.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.emr.domain.NguoiBenh;

import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository tra cứu đọc hồ sơ người bệnh phục vụ EMR (NOI-PAT-EMR-01)
 */
public interface NguoiBenhRepository extends JpaRepository<NguoiBenh, UUID>, JpaSpecificationExecutor<NguoiBenh> {
    Optional<NguoiBenh> findByMaNguoiBenh(String maNguoiBenh);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from NguoiBenh n where n.id = :id")
    Optional<NguoiBenh> findByIdForUpdate(@Param("id") UUID id);
}
