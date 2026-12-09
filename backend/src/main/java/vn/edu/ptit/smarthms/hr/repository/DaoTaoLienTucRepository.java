package vn.edu.ptit.smarthms.hr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.hr.domain.DaoTaoLienTuc;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblDaoTaoLienTuc quản lý chứng chỉ và số tiết CME (UC-HR-13)
 */
public interface DaoTaoLienTucRepository extends JpaRepository<DaoTaoLienTuc, UUID> {

    List<DaoTaoLienTuc> findByNhanVienIdOrderByTuNgayDesc(UUID nhanVienId);

    boolean existsByNhanVienId(UUID nhanVienId);
}
