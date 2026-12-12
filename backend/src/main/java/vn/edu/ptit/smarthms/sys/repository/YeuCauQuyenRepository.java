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
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.sys.domain.YeuCauQuyen;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Kho truy vấn bảng tblYeuCauQuyen cho quy trình đề nghị và duyệt quyền nhạy cảm
 */
public interface YeuCauQuyenRepository extends JpaRepository<YeuCauQuyen, UUID>, JpaSpecificationExecutor<YeuCauQuyen> {

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tra cứu yêu cầu quyền nhạy cảm có lọc động và phân trang (UC-SYS-09/10)
     */
    @Override
    @EntityGraph(attributePaths = {"taiKhoan", "taiKhoan.nhanVien", "quyen", "nguoiDeNghi", "nguoiDuyet"})
    Page<YeuCauQuyen> findAll(Specification<YeuCauQuyen> spec, Pageable pageable);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Truy vấn danh sách đề nghị quyền nhạy cảm theo trạng thái và khoa áp dụng
     */
    default Page<YeuCauQuyen> timTheoBoLoc(YeuCauQuyen.TrangThai trangThai, UUID khoaId, Pageable pageable) {
        Specification<YeuCauQuyen> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (trangThai != null) {
                predicates.add(cb.equal(root.get("trangThai"), trangThai));
            }
            if (khoaId != null) {
                predicates.add(cb.equal(root.get("taiKhoan").get("nhanVien").get("khoaPhong").get("id"), khoaId));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Pageable sorted = pageable.getSort().isSorted()
            ? pageable
            : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "ngayTao"));
        return findAll(spec, sorted);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy các quyền nhạy cảm đã duyệt và còn thời hạn của tài khoản để nạp vào phiên
     */
    @EntityGraph(attributePaths = {"quyen"})
    @Query("""
        SELECT y FROM YeuCauQuyen y
        WHERE y.taiKhoan.id = :taiKhoanId
          AND y.trangThai = vn.edu.ptit.smarthms.sys.domain.YeuCauQuyen$TrangThai.DA_DUYET
          AND y.thoiHan >= :ngay
        """)
    List<YeuCauQuyen> timQuyenNhayCamConHan(@Param("taiKhoanId") UUID taiKhoanId, @Param("ngay") LocalDate ngay);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra tài khoản có yêu cầu quyền nhạy cảm đã duyệt và còn thời hạn cho quyền chỉ định
     */
    boolean existsByTaiKhoanIdAndQuyenIdAndTrangThaiAndThoiHanGreaterThanEqual(
        UUID taiKhoanId, UUID quyenId, YeuCauQuyen.TrangThai trangThai, LocalDate ngay
    );
}
