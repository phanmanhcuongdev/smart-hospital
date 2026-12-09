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
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn dữ liệu bảng tblNhanVien phục vụ cả HR, SYS và EMR
 */
public interface NhanVienRepository extends JpaRepository<NhanVien, UUID>, JpaSpecificationExecutor<NhanVien> {

    @EntityGraph(attributePaths = {"khoaPhong", "viTriViecLam"})
    Optional<NhanVien> findWithDetailsById(UUID id);

    Optional<NhanVien> findByMaNhanVien(String maNhanVien);

    boolean existsByMaNhanVien(String maNhanVien);

    boolean existsByMaNhanVienAndIdNot(String maNhanVien, UUID id);

    boolean existsBySoCanCuoc(String soCanCuoc);

    boolean existsBySoCanCuocAndIdNot(String soCanCuoc, UUID id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    long countByKhoaPhongIdAndTrangThai(UUID khoaPhongId, NhanVien.TrangThai trangThai);

    @Override
    @EntityGraph(attributePaths = {"khoaPhong", "viTriViecLam"})
    Page<NhanVien> findAll(Specification<NhanVien> spec, Pageable pageable);

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tìm kiếm nhân viên theo khoa, vị trí, trạng thái và từ khóa không dấu
     */
    default Page<NhanVien> timTheoBoLoc(
        String tuKhoaKhongDau,
        UUID khoaId,
        UUID viTriId,
        NhanVien.TrangThai trangThai,
        Pageable pageable
    ) {
        Specification<NhanVien> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (khoaId != null) {
                predicates.add(cb.equal(root.get("khoaPhong").get("id"), khoaId));
            }
            if (viTriId != null) {
                predicates.add(cb.equal(root.get("viTriViecLam").get("id"), viTriId));
            }
            if (trangThai != null) {
                predicates.add(cb.equal(root.get("trangThai"), trangThai));
            }
            if (tuKhoaKhongDau != null && !tuKhoaKhongDau.isBlank()) {
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("maNhanVien")), "%" + tuKhoaKhongDau + "%"),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("hoTen"), tuKhoaKhongDau),
                    cb.like(root.get("soCanCuoc"), "%" + tuKhoaKhongDau + "%")
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Pageable sorted = pageable.getSort().isSorted()
            ? pageable
            : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.ASC, "maNhanVien"));
        return findAll(spec, sorted);
    }

    @EntityGraph(attributePaths = {"khoaPhong", "viTriViecLam"})
    @Query("""
        SELECT n FROM NhanVien n
        WHERE n.trangThai = vn.edu.ptit.smarthms.hr.domain.NhanVien$TrangThai.DANG_LAM_VIEC
          AND NOT EXISTS (SELECT 1 FROM TaiKhoan t WHERE t.nhanVien.id = n.id)
          AND (:tuKhoa = '' OR LOWER(n.maNhanVien) LIKE CONCAT('%', :tuKhoa, '%')
               OR LOWER(FUNCTION('translate', n.hoTen, 'àáảãạăằắẳẵặâầấẩẫậèéẻẽẹêềếểễệìíỉĩịòóỏõọôồốổỗộơờớởỡợùúủũụưừứửữựỳýỷỹỵđÀÁẢÃẠĂẰẮẲẴẶÂẦẤẨẪẬÈÉẺẼẸÊỀẾỂỄỆÌÍỈĨỊÒÓỎÕỌÔỒỐỔỖỘƠỜỚỞỠỢÙÚỦŨỤƯỪỨỬỮỰỲÝỶỸỴĐ', 'aaaaaaaaaaaaaaaaaeeeeeeeeeeeiiiiiooooooooooooooooouuuuuuuuuuuyyyyydaaaaaaaaaaaaaaaaaeeeeeeeeeeeiiiiiooooooooooooooooouuuuuuuuuuuyyyyyd'))
               LIKE CONCAT('%', :tuKhoa, '%'))
        ORDER BY n.maNhanVien ASC
        """)
    Page<NhanVien> timNhanVienChuaCoTaiKhoan(@Param("tuKhoa") String tuKhoaKhongDau, Pageable pageable);
}
