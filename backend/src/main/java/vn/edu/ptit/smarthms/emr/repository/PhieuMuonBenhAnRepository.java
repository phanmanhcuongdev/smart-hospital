package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.emr.domain.PhieuMuonBenhAn;

import java.util.Optional;
import java.util.UUID;
import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý phiếu mượn hồ sơ bệnh án có thời hạn (UC-EMR-33)
 */
public interface PhieuMuonBenhAnRepository extends JpaRepository<PhieuMuonBenhAn, UUID>, JpaSpecificationExecutor<PhieuMuonBenhAn> {

    @EntityGraph(attributePaths = {"benhAn", "benhAn.luotKham", "benhAn.luotKham.nguoiBenh", "nguoiMuon", "nguoiDuyet"})
    Optional<PhieuMuonBenhAn> findWithDetailsById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"benhAn", "benhAn.luotKham", "benhAn.luotKham.nguoiBenh", "nguoiMuon", "nguoiDuyet"})
    @Query("select p from PhieuMuonBenhAn p where p.id = :id")
    Optional<PhieuMuonBenhAn> findWithDetailsByIdForUpdate(@Param("id") UUID id);

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận quyền mượn còn hiệu lực khớp chính xác lượt khám và người mượn theo ngày Việt Nam (X1)
     */
    boolean existsByBenhAnLuotKhamIdAndNguoiMuonIdAndTrangThaiAndNgayMuonLessThanEqualAndHanTraGreaterThanEqual(
        UUID luotKhamId, UUID nguoiMuonId, PhieuMuonBenhAn.TrangThai trangThai, LocalDate ngayBatDau, LocalDate hanCuoi
    );
}
