package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.sys.domain.RaSoatQuyen;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblRaSoatQuyen (UC-SYS-20)
 */
public interface RaSoatQuyenRepository extends JpaRepository<RaSoatQuyen, UUID> {

    @EntityGraph(attributePaths = {"nguoiRaSoat"})
    List<RaSoatQuyen> findAllByOrderByThoiGianDesc();
}
