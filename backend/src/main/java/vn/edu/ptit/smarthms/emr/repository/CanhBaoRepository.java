package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.emr.domain.CanhBao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý cảnh báo CLS nguy kịch và sinh hiệu bất thường (UC-EMR-15, 25)
 */
public interface CanhBaoRepository extends JpaRepository<CanhBao, UUID>, JpaSpecificationExecutor<CanhBao> {

    @EntityGraph(attributePaths = {"luotKham", "luotKham.nguoiBenh", "luotKham.khoaPhong", "nguoiXacNhan"})
    List<CanhBao> findByLuotKhamIdOrderByThoiGianPhatDesc(UUID luotKhamId);

    @EntityGraph(attributePaths = {"luotKham", "luotKham.nguoiBenh", "luotKham.khoaPhong", "nguoiXacNhan"})
    Optional<CanhBao> findWithDetailsById(UUID id);

    @EntityGraph(attributePaths = {"luotKham", "luotKham.nguoiBenh", "luotKham.khoaPhong", "luotKham.bacSiPhuTrach"})
    List<CanhBao> findByTrangThaiInOrderByThoiGianPhatAsc(List<CanhBao.TrangThai> trangThais);
}
