package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.DiUng;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository tra cứu cảnh báo dị ứng người bệnh khi kê đơn thuốc (NOI-PAT-EMR-01, UC-EMR-16)
 */
public interface DiUngRepository extends JpaRepository<DiUng, UUID> {
    List<DiUng> findByNguoiBenhIdAndTrangThai(UUID nguoiBenhId, DiUng.TrangThai trangThai);
}
