package vn.edu.ptit.smarthms.hr.repository;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.hr.domain.QuyetDinhNhanSu;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Kho truy vấn bảng tblQuyetDinhNhanSu phục vụ soạn, duyệt V4 và thu hồi quyết định (UC-HR-14..16)
 */
public interface QuyetDinhNhanSuRepository extends JpaRepository<QuyetDinhNhanSu, UUID>, JpaSpecificationExecutor<QuyetDinhNhanSu> {

    boolean existsBySoQuyetDinh(String soQuyetDinh);

    boolean existsBySoQuyetDinhAndIdNot(String soQuyetDinh, UUID id);

    boolean existsByNhanVienId(UUID nhanVienId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong", "khoaMoi", "viTriMoi", "nguoiSoan", "nguoiDuyet"})
    @Query("select q from QuyetDinhNhanSu q where q.id = :id")
    Optional<QuyetDinhNhanSu> findByIdForUpdate(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong", "khoaMoi", "viTriMoi", "nguoiSoan", "nguoiDuyet"})
    @Query("select q from QuyetDinhNhanSu q where q.trangThai = :trangThai and q.daApDung = false and q.ngayHieuLuc <= :ngayHieuLuc order by q.ngayHieuLuc, q.id")
    List<QuyetDinhNhanSu> timQuyetDinhDenHanKhoa(
        @Param("trangThai") QuyetDinhNhanSu.TrangThai trangThai,
        @Param("ngayHieuLuc") LocalDate ngayHieuLuc
    );

    @EntityGraph(attributePaths = {"nhanVien", "khoaMoi", "viTriMoi"})
    List<QuyetDinhNhanSu> findByNhanVienIdAndLoaiQuyetDinhAndTrangThaiAndDaApDungFalseOrderByNgayHieuLucAsc(
        UUID nhanVienId,
        QuyetDinhNhanSu.LoaiQuyetDinh loaiQuyetDinh,
        QuyetDinhNhanSu.TrangThai trangThai
    );
    boolean existsByNhanVienIdAndLoaiQuyetDinhAndTrangThaiIn(
        UUID nhanVienId, QuyetDinhNhanSu.LoaiQuyetDinh loaiQuyetDinh,
        java.util.Collection<QuyetDinhNhanSu.TrangThai> trangThai);

    boolean existsByNhanVienIdAndLoaiQuyetDinhAndTrangThaiInAndIdNot(
        UUID nhanVienId, QuyetDinhNhanSu.LoaiQuyetDinh loaiQuyetDinh,
        java.util.Collection<QuyetDinhNhanSu.TrangThai> trangThai, UUID id);

    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong", "khoaMoi", "viTriMoi", "nguoiSoan", "nguoiDuyet"})
    java.util.List<QuyetDinhNhanSu> findByTrangThaiAndNgayHieuLucLessThanEqualOrderByNgayHieuLucAsc(
        QuyetDinhNhanSu.TrangThai trangThai, java.time.LocalDate ngayHieuLuc);

    @Override
    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong", "khoaMoi", "viTriMoi", "nguoiSoan", "nguoiDuyet"})
    Page<QuyetDinhNhanSu> findAll(Specification<QuyetDinhNhanSu> spec, Pageable pageable);

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tìm kiếm quyết định nhân sự theo trạng thái, loại quyết định và nhân viên
     */
    default Page<QuyetDinhNhanSu> timTheoBoLoc(
        QuyetDinhNhanSu.TrangThai trangThai,
        QuyetDinhNhanSu.LoaiQuyetDinh loaiQuyetDinh,
        UUID nhanVienId,
        Pageable pageable
    ) {
        Specification<QuyetDinhNhanSu> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (trangThai != null) {
                predicates.add(cb.equal(root.get("trangThai"), trangThai));
            }
            if (loaiQuyetDinh != null) {
                predicates.add(cb.equal(root.get("loaiQuyetDinh"), loaiQuyetDinh));
            }
            if (nhanVienId != null) {
                predicates.add(cb.equal(root.get("nhanVien").get("id"), nhanVienId));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Pageable sorted = pageable.getSort().isSorted()
            ? pageable
            : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "ngayTao"));
        return findAll(spec, sorted);
    }
}
