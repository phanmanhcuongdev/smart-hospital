package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.emr.domain.KetQuaCLS;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý kết quả cận lâm sàng có phân phiên bản (UC-EMR-13, 14)
 */
public interface KetQuaCLSRepository extends JpaRepository<KetQuaCLS, UUID> {

    @EntityGraph(attributePaths = {"chiDinhCLS", "chiDinhCLS.dichVu", "kyThuatVien"})
    @Query("SELECT k FROM KetQuaCLS k WHERE k.chiDinhCLS.luotKham.id = :luotKhamId ORDER BY k.thoiGianTra DESC")
    List<KetQuaCLS> findByLuotKhamIdOrderByThoiGianTraDesc(@Param("luotKhamId") UUID luotKhamId);

    List<KetQuaCLS> findByChiDinhCLSIdAndTrangThaiOrderBySoPhienBanDesc(UUID chiDinhId, KetQuaCLS.TrangThai trangThai);

    int countByChiDinhCLSId(UUID chiDinhId);
}
