package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.YeuCauNhapVien;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository lưu và đọc yêu cầu nhập viện tối thiểu từ EMR sang ADM (NOI-EMR-ADM-01)
 */
public interface YeuCauNhapVienRepository extends JpaRepository<YeuCauNhapVien, UUID> {
    List<YeuCauNhapVien> findByLuotKhamIdOrderByThoiGianChiDinhDesc(UUID luotKhamId);
}
