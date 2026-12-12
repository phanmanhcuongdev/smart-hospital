package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.RaSoatQuyen;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Kho truy vấn bảng tblRaSoatQuyen (UC-SYS-20)
 */
public interface RaSoatQuyenRepository extends JpaRepository<RaSoatQuyen, UUID> {

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy các đợt rà soát quyền, mới nhất trước (UC-SYS-14)
     */
    @EntityGraph(attributePaths = {"nguoiRaSoat"})
    List<RaSoatQuyen> findAllByOrderByThoiGianDesc();
}
