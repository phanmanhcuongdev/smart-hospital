package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.YLenh;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Repository quản lý y lệnh điều trị nội trú (UC-EMR-21)
 */
public interface YLenhRepository extends JpaRepository<YLenh, UUID> {

    @EntityGraph(attributePaths = {"thuoc", "bacSi"})
    List<YLenh> findByLuotKhamIdOrderByNgayTaoDesc(UUID luotKhamId);
}
