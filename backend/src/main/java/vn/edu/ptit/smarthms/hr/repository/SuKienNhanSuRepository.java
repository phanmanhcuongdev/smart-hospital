package vn.edu.ptit.smarthms.hr.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.hr.domain.SuKienNhanSu;

import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblSuKienNhanSu cho luồng đồng bộ HR-SYS (UC-SYS-12)
 */
public interface SuKienNhanSuRepository extends JpaRepository<SuKienNhanSu, UUID> {

    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong", "quyetDinhNhanSu"})
    Page<SuKienNhanSu> findByTrangThaiGuiOrderByNgayTaoDesc(SuKienNhanSu.TrangThaiGui trangThaiGui, Pageable pageable);

    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong", "quyetDinhNhanSu"})
    Page<SuKienNhanSu> findAllByOrderByNgayTaoDesc(Pageable pageable);
}
