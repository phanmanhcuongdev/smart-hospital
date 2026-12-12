package vn.edu.ptit.smarthms.sys.repository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Kho truy vấn bảng bất biến tblNhatKy (chỉ đọc và ghi thêm append-only)
 */
public interface NhatKyRepository extends JpaRepository<NhatKy, UUID>, JpaSpecificationExecutor<NhatKy> {

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tra cứu nhật ký hoạt động có lọc động và phân trang (UC-SYS-13)
     */
    @Override
    @EntityGraph(attributePaths = {"taiKhoan", "taiKhoan.nhanVien"})
    Page<NhatKy> findAll(Specification<NhatKy> spec, Pageable pageable);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Truy vấn nhật ký thao tác theo bộ lọc động tránh lỗi tham số NULL trên PostgreSQL
     */
    default Page<NhatKy> timTheoBoLoc(
        String module,
        UUID taiKhoanId,
        NhatKy.KetQua ketQua,
        OffsetDateTime tuLuc,
        OffsetDateTime denLuc,
        String maDoiTuong,
        Pageable pageable
    ) {
        Specification<NhatKy> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (module != null && !module.isBlank()) {
                predicates.add(cb.equal(root.get("module"), module));
            }
            if (taiKhoanId != null) {
                predicates.add(cb.equal(root.get("taiKhoan").get("id"), taiKhoanId));
            }
            if (ketQua != null) {
                predicates.add(cb.equal(root.get("ketQua"), ketQua));
            }
            if (tuLuc != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("thoiDiem"), tuLuc));
            }
            if (denLuc != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("thoiDiem"), denLuc));
            }
            if (maDoiTuong != null && !maDoiTuong.isBlank()) {
                predicates.add(cb.equal(root.get("maDoiTuong"), maDoiTuong));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Pageable sorted = pageable.getSort().isSorted()
            ? pageable
            : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "thoiDiem"));
        return findAll(spec, sorted);
    }
}
