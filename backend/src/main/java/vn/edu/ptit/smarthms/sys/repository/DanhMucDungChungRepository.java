package vn.edu.ptit.smarthms.sys.repository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.sys.domain.DanhMucDungChung;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Kho truy vấn bảng tblDanhMucDungChung
 */
public interface DanhMucDungChungRepository extends JpaRepository<DanhMucDungChung, UUID>, JpaSpecificationExecutor<DanhMucDungChung> {

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tìm mục danh mục dùng chung theo loại danh mục và mã (UC-SYS-15)
     */
    Optional<DanhMucDungChung> findByLoaiDanhMucAndMa(DanhMucDungChung.LoaiDanhMuc loaiDanhMuc, String ma);

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tìm kiếm danh mục dùng chung theo loại, trạng thái và từ khóa không dấu
     */
    default Page<DanhMucDungChung> timKiem(
        DanhMucDungChung.LoaiDanhMuc loaiDanhMuc,
        String tuKhoaKhongDau,
        boolean chiDangDung,
        Pageable pageable
    ) {
        Specification<DanhMucDungChung> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (loaiDanhMuc != null) {
                predicates.add(cb.equal(root.get("loaiDanhMuc"), loaiDanhMuc));
            }
            if (chiDangDung) {
                predicates.add(cb.isTrue(root.get("dangDung")));
            }
            if (tuKhoaKhongDau != null && !tuKhoaKhongDau.isBlank()) {
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("ma")), "%" + tuKhoaKhongDau + "%"),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("ten"), tuKhoaKhongDau)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Pageable sorted = pageable.getSort().isSorted()
            ? pageable
            : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("loaiDanhMuc").ascending().and(Sort.by("ma").ascending()));
        return findAll(spec, sorted);
    }
}
