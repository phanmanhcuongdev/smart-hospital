package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.emr.domain.LoThuoc;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Người thực hiện:Trần Duy Hiếu
 * Mục đích: Repository tra cứu tồn kho lô thuốc tối thiểu khi bác sĩ kê đơn (NOI-PHA-EMR-01)
 */
public interface LoThuocRepository extends JpaRepository<LoThuoc, UUID> {

    @Query("SELECT COALESCE(SUM(l.soLuongTon), 0) FROM LoThuoc l WHERE l.thuoc.id = :thuocId AND l.khuChoHuy = false AND l.hanDung >= :today")
    Integer tongTonKhaDung(@Param("thuocId") UUID thuocId, @Param("today") LocalDate today);
}
