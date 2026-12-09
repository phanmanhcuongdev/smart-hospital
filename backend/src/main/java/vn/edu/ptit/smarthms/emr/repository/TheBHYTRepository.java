package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.TheBHYT;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository tra cứu đọc thẻ BHYT người bệnh phục vụ EMR (NOI-PAT-EMR-01)
 */
public interface TheBHYTRepository extends JpaRepository<TheBHYT, UUID> {
    List<TheBHYT> findByNguoiBenhIdAndTrangThai(UUID nguoiBenhId, TheBHYT.TrangThai trangThai);
}
