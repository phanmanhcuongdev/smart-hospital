package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.emr.domain.PhieuMuonBenhAn;

import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý phiếu mượn hồ sơ bệnh án có thời hạn (UC-EMR-33)
 */
public interface PhieuMuonBenhAnRepository extends JpaRepository<PhieuMuonBenhAn, UUID>, JpaSpecificationExecutor<PhieuMuonBenhAn> {

    @EntityGraph(attributePaths = {"benhAn", "benhAn.luotKham", "benhAn.luotKham.nguoiBenh", "nguoiMuon", "nguoiDuyet"})
    Optional<PhieuMuonBenhAn> findWithDetailsById(UUID id);
}
