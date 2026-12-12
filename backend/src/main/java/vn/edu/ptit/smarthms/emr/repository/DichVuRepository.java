package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.emr.domain.DichVu;

import java.util.UUID;

/**
 * Người thực hiện:Trần Duy Hiếu
 * Mục đích: Repository tra cứu danh mục dịch vụ kỹ thuật cho chỉ định cận lâm sàng EMR
 */
public interface DichVuRepository extends JpaRepository<DichVu, UUID>, JpaSpecificationExecutor<DichVu> {
}
