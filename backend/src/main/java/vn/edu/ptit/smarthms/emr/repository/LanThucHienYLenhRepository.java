package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.emr.domain.LanThucHienYLenh;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý lịch thực hiện y lệnh nội trú theo giờ (UC-EMR-21, 23)
 */
public interface LanThucHienYLenhRepository extends JpaRepository<LanThucHienYLenh, UUID> {

    @EntityGraph(attributePaths = {"yLenh", "yLenh.luotKham", "yLenh.luotKham.nguoiBenh", "yLenh.luotKham.khoaPhong", "nguoiThucHien"})
    @Query("SELECT l FROM LanThucHienYLenh l WHERE l.yLenh.luotKham.id = :luotKhamId ORDER BY l.gioDuKien ASC")
    List<LanThucHienYLenh> findByLuotKhamIdOrderByGioDuKienAsc(@Param("luotKhamId") UUID luotKhamId);

    @EntityGraph(attributePaths = {"yLenh", "yLenh.luotKham", "yLenh.luotKham.nguoiBenh", "yLenh.luotKham.khoaPhong"})
    Optional<LanThucHienYLenh> findWithDetailsById(UUID id);
}
