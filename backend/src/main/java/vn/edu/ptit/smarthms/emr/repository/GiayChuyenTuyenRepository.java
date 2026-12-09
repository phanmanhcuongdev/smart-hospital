package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.GiayChuyenTuyen;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý giấy chuyển tuyến cơ sở KCB (UC-EMR-28)
 */
public interface GiayChuyenTuyenRepository extends JpaRepository<GiayChuyenTuyen, UUID> {

    @EntityGraph(attributePaths = {"nguoiLap", "nguoiDuyet", "luotKham", "luotKham.khoaPhong", "luotKham.nguoiBenh"})
    List<GiayChuyenTuyen> findByLuotKhamIdOrderByNgayTaoDesc(UUID luotKhamId);

    @EntityGraph(attributePaths = {"nguoiLap", "nguoiDuyet", "luotKham", "luotKham.khoaPhong", "luotKham.nguoiBenh"})
    Optional<GiayChuyenTuyen> findWithDetailsById(UUID id);
}
