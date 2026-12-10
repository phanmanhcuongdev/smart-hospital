package vn.edu.ptit.smarthms.hr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.hr.domain.HopDongLaoDong;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Kho truy vấn bảng tblHopDongLaoDong phục vụ lưu, gia hạn và chấm dứt hợp đồng (UC-HR-06)
 */
public interface HopDongLaoDongRepository extends JpaRepository<HopDongLaoDong, UUID> {

    @EntityGraph(attributePaths = {"nhanVien", "hopDongGoc"})
    List<HopDongLaoDong> findByNhanVienIdOrderByTuNgayDesc(UUID nhanVienId);

    boolean existsBySoHopDong(String soHopDong);

    boolean existsByNhanVienId(UUID nhanVienId);

    boolean existsByNhanVienIdAndTrangThaiAndTuNgayLessThanEqualAndDenNgayGreaterThanEqual(
        UUID nhanVienId, HopDongLaoDong.TrangThai trangThai, java.time.LocalDate denNgay, java.time.LocalDate tuNgay);

    boolean existsByNhanVienIdAndTrangThaiAndTuNgayLessThanEqualAndDenNgayIsNull(
        UUID nhanVienId, HopDongLaoDong.TrangThai trangThai, java.time.LocalDate denNgay);
}
