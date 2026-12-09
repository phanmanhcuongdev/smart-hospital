package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.emr.domain.QuyenKhanCap;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý quyền mở hồ sơ khẩn cấp tạm thời T trong 4 giờ (UC-EMR-34, DEV-004)
 */
public interface QuyenKhanCapRepository extends JpaRepository<QuyenKhanCap, UUID> {

    @Query("SELECT DISTINCT q.luotKham.nguoiBenh.id FROM QuyenKhanCap q WHERE q.bacSi.id = :bacSiId AND q.thoiGianHetHan > :now")
    Set<UUID> timNguoiBenhKhanCapConHan(@Param("bacSiId") UUID bacSiId, @Param("now") OffsetDateTime now);

    @EntityGraph(attributePaths = {"luotKham", "luotKham.nguoiBenh", "bacSi", "nguoiHauKiem"})
    List<QuyenKhanCap> findAllByOrderByThoiGianCapDesc();
}
