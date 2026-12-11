package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.emr.domain.PhienBanBenhAn;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện:Trần Duy Hiếu
 * Mục đích: Repository quản lý các phiên bản nội dung JSONB của bệnh án (UC-EMR-06, 29)
 */
public interface PhienBanBenhAnRepository extends JpaRepository<PhienBanBenhAn, UUID> {

    @EntityGraph(attributePaths = {"nguoiLuu"})
    List<PhienBanBenhAn> findByBenhAnIdOrderBySoPhienBanDesc(UUID benhAnId);

    Optional<PhienBanBenhAn> findFirstByBenhAnIdOrderBySoPhienBanDesc(UUID benhAnId);

    int countByBenhAnId(UUID benhAnId);
}
