package vn.edu.ptit.smarthms.hr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.hr.domain.LichSuTrangThai;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Kho truy vấn bảng tblLichSuTrangThai phục vụ xem lịch sử biến động trạng thái nhân viên
 */
public interface LichSuTrangThaiRepository extends JpaRepository<LichSuTrangThai, UUID> {

    @EntityGraph(attributePaths = {"quyetDinhNhanSu"})
    List<LichSuTrangThai> findByNhanVienIdOrderByThoiDiemDesc(UUID nhanVienId);

    boolean existsByNhanVienId(UUID nhanVienId);
}
