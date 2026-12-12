package vn.edu.ptit.smarthms.hr.repository;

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
import vn.edu.ptit.smarthms.hr.domain.GiayPhepHanhNghe;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Kho truy vấn bảng tblGiayPhepHanhNghe phục vụ HR và kiểm tra hành nghề của EMR
 */
public interface GiayPhepHanhNgheRepository extends JpaRepository<GiayPhepHanhNghe, UUID>, JpaSpecificationExecutor<GiayPhepHanhNghe> {

    boolean existsBySoGiayPhep(String soGiayPhep);

    boolean existsByNhanVienId(UUID nhanVienId);

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Liệt kê giấy phép theo trạng thái xác minh có ngày hết hạn trong khoảng để sinh thông báo tự động (BUG-HR-20)
     */
    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong"})
    List<GiayPhepHanhNghe> findByTrangThaiXacMinhAndNgayHetHanBetweenOrderByNgayHetHanAsc(
        GiayPhepHanhNghe.TrangThaiXacMinh trangThaiXacMinh, LocalDate tuNgay, LocalDate denNgay);

    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong"})
    List<GiayPhepHanhNghe> findByNhanVienIdOrderByNgayCapDesc(UUID nhanVienId);

    @Query("""
        SELECT COUNT(g) > 0 FROM GiayPhepHanhNghe g
        WHERE g.nhanVien.id = :nhanVienId
          AND g.trangThaiXacMinh = vn.edu.ptit.smarthms.hr.domain.GiayPhepHanhNghe$TrangThaiXacMinh.DA_XAC_MINH
          AND (g.ngayHetHan IS NULL OR g.ngayHetHan >= :ngayKiemTra)
        """)
    boolean coGiayPhepHopLe(@Param("nhanVienId") UUID nhanVienId, @Param("ngayKiemTra") LocalDate ngayKiemTra);

    @Override
    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong"})
    Page<GiayPhepHanhNghe> findAll(Specification<GiayPhepHanhNghe> spec, Pageable pageable);

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Liệt kê giấy phép hành nghề có phân trang và lọc theo trạng thái xác minh + khoa phòng (UC-HR-10, 11)
     */
    default Page<GiayPhepHanhNghe> timTheoTrangThai(
        GiayPhepHanhNghe.TrangThaiXacMinh trangThai, UUID khoaId, Pageable pageable
    ) {
        Specification<GiayPhepHanhNghe> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (trangThai != null) {
                predicates.add(cb.equal(root.get("trangThaiXacMinh"), trangThai));
            }
            if (khoaId != null) {
                predicates.add(cb.equal(root.get("nhanVien").get("khoaPhong").get("id"), khoaId));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Pageable sorted = pageable.getSort().isSorted()
            ? pageable
            : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "ngayCap"));
        return findAll(spec, sorted);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tìm giấy phép hành nghề đã xác minh có ngày hết hạn trước mốc ngày chỉ định (tùy chọn chỉ lấy sắp hết hạn chưa quá ngày)
     */
    default Page<GiayPhepHanhNghe> timHetHanTruoc(
        LocalDate tuNgay, LocalDate denNgay, UUID khoaId, Pageable pageable
    ) {
        Specification<GiayPhepHanhNghe> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("trangThaiXacMinh"), GiayPhepHanhNghe.TrangThaiXacMinh.DA_XAC_MINH));
            predicates.add(cb.isNotNull(root.get("ngayHetHan")));
            if (tuNgay != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("ngayHetHan"), tuNgay));
            }
            predicates.add(cb.lessThanOrEqualTo(root.get("ngayHetHan"), denNgay));
            if (khoaId != null) {
                predicates.add(cb.equal(root.get("nhanVien").get("khoaPhong").get("id"), khoaId));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Pageable sorted = pageable.getSort().isSorted()
            ? pageable
            : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.ASC, "ngayHetHan"));
        return findAll(spec, sorted);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tiện ích nạp giấy phép sắp hết hạn hoặc đã hết hạn tính đến mốc ngày (UC-HR-19)
     */
    default Page<GiayPhepHanhNghe> timHetHanTruoc(LocalDate denNgay, UUID khoaId, Pageable pageable) {
        return timHetHanTruoc(null, denNgay, khoaId, pageable);
    }
}
