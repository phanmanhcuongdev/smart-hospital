package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.BienBanGiaoCa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện:Trần Duy Hiếu
 * Mục đích: Repository quản lý biên bản giao ca điều dưỡng (UC-EMR-26)
 */
public interface BienBanGiaoCaRepository extends JpaRepository<BienBanGiaoCa, UUID> {

    @EntityGraph(attributePaths = {"khoaPhong", "nguoiGiao", "nguoiNhan"})
    List<BienBanGiaoCa> findByKhoaPhongIdOrderByNgayDesc(UUID khoaPhongId);

    @EntityGraph(attributePaths = {"khoaPhong", "nguoiGiao", "nguoiNhan"})
    List<BienBanGiaoCa> findAllByOrderByNgayDesc();

    @EntityGraph(attributePaths = {"khoaPhong", "nguoiGiao", "nguoiNhan"})
    Optional<BienBanGiaoCa> findWithDetailsById(UUID id);
}
