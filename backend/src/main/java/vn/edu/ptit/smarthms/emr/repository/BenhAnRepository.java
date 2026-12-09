package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.emr.domain.BenhAn;

import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý bệnh án điện tử (UC-EMR-06, 29..33)
 */
public interface BenhAnRepository extends JpaRepository<BenhAn, UUID>, JpaSpecificationExecutor<BenhAn> {

    @EntityGraph(attributePaths = {"luotKham", "luotKham.nguoiBenh", "luotKham.khoaPhong", "nguoiLap", "nguoiDuyet"})
    Optional<BenhAn> findByLuotKhamId(UUID luotKhamId);

    @EntityGraph(attributePaths = {"luotKham", "luotKham.nguoiBenh", "luotKham.khoaPhong", "nguoiLap", "nguoiDuyet"})
    Optional<BenhAn> findWithDetailsById(UUID id);
}
