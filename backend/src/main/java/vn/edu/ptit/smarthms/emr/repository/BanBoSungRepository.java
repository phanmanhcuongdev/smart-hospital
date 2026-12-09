package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.BanBoSung;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý bản bổ sung bệnh án đã khóa theo nguyên tắc V4 (UC-EMR-31, 32)
 */
public interface BanBoSungRepository extends JpaRepository<BanBoSung, UUID> {

    @EntityGraph(attributePaths = {"nguoiLap", "nguoiXacNhan", "benhAn"})
    List<BanBoSung> findByBenhAnIdOrderByNgayTaoDesc(UUID benhAnId);

    @EntityGraph(attributePaths = {"nguoiLap", "nguoiXacNhan", "benhAn", "benhAn.luotKham", "benhAn.luotKham.khoaPhong"})
    Optional<BanBoSung> findWithDetailsById(UUID id);
}
