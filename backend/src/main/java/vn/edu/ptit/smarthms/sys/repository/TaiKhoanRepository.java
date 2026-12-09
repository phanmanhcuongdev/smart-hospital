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
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.sys.domain.TaiKhoan;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblTaiKhoan
 */
public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, UUID>, JpaSpecificationExecutor<TaiKhoan> {

    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong", "nhanVien.viTriViecLam"})
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);

    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong", "nhanVien.viTriViecLam"})
    Optional<TaiKhoan> findByNhanVienId(UUID nhanVienId);

    boolean existsByTenDangNhap(String tenDangNhap);

    boolean existsByNhanVienId(UUID nhanVienId);

    @Override
    @EntityGraph(attributePaths = {"nhanVien", "nhanVien.khoaPhong"})
    Page<TaiKhoan> findAll(Specification<TaiKhoan> spec, Pageable pageable);

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tìm kiếm tài khoản theo từ khóa không dấu và trạng thái bằng Specification
     */
    default Page<TaiKhoan> timKiem(String tuKhoaKhongDau, TaiKhoan.TrangThai trangThai, Pageable pageable) {
        return timKiemTheoKhoa(tuKhoaKhongDau, trangThai, null, pageable);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tìm kiếm tài khoản theo từ khóa không dấu, trạng thái và phạm vi khoa phòng (UC-SYS-05, 09)
     */
    default Page<TaiKhoan> timKiemTheoKhoa(
        String tuKhoaKhongDau, TaiKhoan.TrangThai trangThai, UUID khoaId, Pageable pageable
    ) {
        Specification<TaiKhoan> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (trangThai != null) {
                predicates.add(cb.equal(root.get("trangThai"), trangThai));
            }
            if (khoaId != null) {
                predicates.add(cb.equal(root.get("nhanVien").get("khoaPhong").get("id"), khoaId));
            }
            if (tuKhoaKhongDau != null && !tuKhoaKhongDau.isBlank()) {
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("tenDangNhap")), "%" + tuKhoaKhongDau + "%"),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("nhanVien").get("hoTen"), tuKhoaKhongDau)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Pageable sorted = pageable.getSort().isSorted()
            ? pageable
            : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.ASC, "tenDangNhap"));
        return findAll(spec, sorted);
    }
}
