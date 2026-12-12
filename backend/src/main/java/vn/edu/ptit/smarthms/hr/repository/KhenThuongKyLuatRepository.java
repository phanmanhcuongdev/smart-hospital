package vn.edu.ptit.smarthms.hr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.hr.domain.KhenThuongKyLuat;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Kho truy vấn bảng tblKhenThuongKyLuat quản lý quyết định khen thưởng và kỷ luật (UC-HR-17)
 */
public interface KhenThuongKyLuatRepository extends JpaRepository<KhenThuongKyLuat, UUID> {

    @EntityGraph(attributePaths = {"nhanVien", "nguoiKy", "nguoiDuyet"})
    List<KhenThuongKyLuat> findByNhanVienIdOrderByNgayQuyetDinhDesc(UUID nhanVienId);

    boolean existsByNhanVienId(UUID nhanVienId);

    boolean existsBySoQuyetDinh(String soQuyetDinh);
}
