package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.emr.domain.ChiDinhCLS;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý chỉ định cận lâm sàng EMR (UC-EMR-10..12)
 */
public interface ChiDinhCLSRepository extends JpaRepository<ChiDinhCLS, UUID>, JpaSpecificationExecutor<ChiDinhCLS> {

    @EntityGraph(attributePaths = {"dichVu", "khoaThucHien", "bacSiChiDinh", "luotKham", "luotKham.nguoiBenh"})
    List<ChiDinhCLS> findByLuotKhamIdOrderByNgayTaoDesc(UUID luotKhamId);

    @EntityGraph(attributePaths = {"dichVu", "khoaThucHien", "bacSiChiDinh", "luotKham", "luotKham.nguoiBenh"})
    Optional<ChiDinhCLS> findWithDetailsById(UUID id);
}
