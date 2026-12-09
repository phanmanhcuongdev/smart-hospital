package vn.edu.ptit.smarthms.hr.repository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn dữ liệu bảng tblKhoaPhong
 */
public interface KhoaPhongRepository extends JpaRepository<KhoaPhong, UUID>, JpaSpecificationExecutor<KhoaPhong> {

    Optional<KhoaPhong> findByMaKhoa(String maKhoa);

    boolean existsByMaKhoa(String maKhoa);

    boolean existsByMaKhoaAndIdNot(String maKhoa, UUID id);

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tìm kiếm khoa phòng theo từ khóa không dấu, loại khoa và trạng thái hoạt động
     */
    default Page<KhoaPhong> timKiem(
        String tuKhoaKhongDau,
        KhoaPhong.LoaiKhoa loaiKhoa,
        boolean chiHoatDong,
        Pageable pageable
    ) {
        Specification<KhoaPhong> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (chiHoatDong) {
                predicates.add(cb.isTrue(root.get("dangHoatDong")));
            }
            if (loaiKhoa != null) {
                predicates.add(cb.equal(root.get("loaiKhoa"), loaiKhoa));
            }
            if (tuKhoaKhongDau != null && !tuKhoaKhongDau.isBlank()) {
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("maKhoa")), "%" + tuKhoaKhongDau + "%"),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("tenKhoa"), tuKhoaKhongDau)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Pageable sorted = pageable.getSort().isSorted()
            ? pageable
            : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.ASC, "maKhoa"));
        return findAll(spec, sorted);
    }
}
