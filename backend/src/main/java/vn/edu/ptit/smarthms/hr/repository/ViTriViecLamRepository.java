package vn.edu.ptit.smarthms.hr.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.hr.domain.ViTriViecLam;

import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn dữ liệu bảng tblViTriViecLam
 */
public interface ViTriViecLamRepository extends JpaRepository<ViTriViecLam, UUID> {

    Optional<ViTriViecLam> findByMaViTri(String maViTri);

    boolean existsByMaViTri(String maViTri);

    boolean existsByMaViTriAndIdNot(String maViTri, UUID id);

    @Query("""
        SELECT v FROM ViTriViecLam v
        WHERE (:chiDangDung = false OR v.dangDung = true)
          AND (:tuKhoa = '' OR LOWER(v.maViTri) LIKE CONCAT('%', :tuKhoa, '%')
               OR LOWER(FUNCTION('translate', v.tenViTri, 'àáảãạăằắẳẵặâầấẩẫậèéẻẽẹêềếểễệìíỉĩịòóỏõọôồốổỗộơờớởỡợùúủũụưừứửữựỳýỷỹỵđÀÁẢÃẠĂẰẮẲẴẶÂẦẤẨẪẬÈÉẺẼẸÊỀẾỂỄỆÌÍỈĨỊÒÓỎÕỌÔỒỐỔỖỘƠỜỚỞỠỢÙÚỦŨỤƯỪỨỬỮỰỲÝỶỸỴĐ', 'aaaaaaaaaaaaaaaaaeeeeeeeeeeeiiiiiooooooooooooooooouuuuuuuuuuuyyyyydaaaaaaaaaaaaaaaaaeeeeeeeeeeeiiiiiooooooooooooooooouuuuuuuuuuuyyyyyd'))
               LIKE CONCAT('%', :tuKhoa, '%'))
        ORDER BY v.maViTri ASC
        """)
    Page<ViTriViecLam> timKiem(@Param("tuKhoa") String tuKhoaKhongDau, @Param("chiDangDung") boolean chiDangDung, Pageable pageable);
}
