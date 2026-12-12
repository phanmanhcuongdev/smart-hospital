package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.ChanDoan;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý chẩn đoán gắn mã ICD-10 theo lượt khám (UC-EMR-07, 08, 19)
 */
public interface ChanDoanRepository extends JpaRepository<ChanDoan, UUID> {

    @EntityGraph(attributePaths = {"icd10", "bacSi"})
    List<ChanDoan> findByLuotKhamIdOrderByThoiGianGhiDesc(UUID luotKhamId);

    boolean existsByLuotKhamIdAndLoaiChanDoanAndTrangThaiNot(
        UUID luotKhamId, ChanDoan.LoaiChanDoan loaiChanDoan, ChanDoan.TrangThai excluded
    );

    boolean existsByLuotKhamIdAndLoaiChanDoanAndTrangThai(
        UUID luotKhamId, ChanDoan.LoaiChanDoan loaiChanDoan, ChanDoan.TrangThai trangThai
    );

    boolean existsByLuotKhamIdAndLoaiChanDoanAndTrangThaiNotAndIdNot(
        UUID luotKhamId, ChanDoan.LoaiChanDoan loaiChanDoan, ChanDoan.TrangThai excluded, UUID id
    );
}
