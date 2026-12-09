package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.SinhHieu;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý số đo sinh hiệu của lượt khám (UC-EMR-04, 05)
 */
public interface SinhHieuRepository extends JpaRepository<SinhHieu, UUID> {
    List<SinhHieu> findByLuotKhamIdOrderByThoiGianDoDesc(UUID luotKhamId);
}
