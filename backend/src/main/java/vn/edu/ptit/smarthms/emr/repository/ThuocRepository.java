package vn.edu.ptit.smarthms.emr.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.emr.domain.Thuoc;

import java.util.UUID;

/**
 * Người thực hiện:Trần Duy Hiếu
 * Mục đích: Repository tra cứu danh mục thuốc tối thiểu phục vụ kê đơn và y lệnh (NOI-PHA-EMR-01)
 */
public interface ThuocRepository extends JpaRepository<Thuoc, UUID>, JpaSpecificationExecutor<Thuoc> {
}
