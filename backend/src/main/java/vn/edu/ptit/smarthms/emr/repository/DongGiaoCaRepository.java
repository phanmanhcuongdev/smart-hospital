package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.DongGiaoCa;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý danh sách người bệnh lưu ý trong biên bản giao ca (UC-EMR-26)
 */
public interface DongGiaoCaRepository extends JpaRepository<DongGiaoCa, UUID> {

    @EntityGraph(attributePaths = {"luotKham", "luotKham.nguoiBenh"})
    List<DongGiaoCa> findByBienBanGiaoCaId(UUID bienBanId);
}
