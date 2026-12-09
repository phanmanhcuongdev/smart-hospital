package vn.edu.ptit.smarthms.hr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.hr.domain.QuaTrinhCongTac;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblQuaTrinhCongTac theo dõi quá trình công tác nhân sự
 */
public interface QuaTrinhCongTacRepository extends JpaRepository<QuaTrinhCongTac, UUID> {

    @EntityGraph(attributePaths = {"khoaPhong", "viTriViecLam", "quyetDinhNhanSu"})
    List<QuaTrinhCongTac> findByNhanVienIdOrderByTuNgayDesc(UUID nhanVienId);

    Optional<QuaTrinhCongTac> findFirstByNhanVienIdAndDenNgayIsNullOrderByTuNgayDesc(UUID nhanVienId);

    boolean existsByNhanVienId(UUID nhanVienId);
}
