package vn.edu.ptit.smarthms.sys.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.sys.domain.GanVaiTro;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblGanVaiTro quản lý vai trò hiệu lực theo tài khoản và khoa
 */
public interface GanVaiTroRepository extends JpaRepository<GanVaiTro, UUID> {

    @EntityGraph(attributePaths = {"vaiTro", "khoaApDung", "nguoiGan"})
    List<GanVaiTro> findByTaiKhoanIdOrderByTuNgayDesc(UUID taiKhoanId);

    @EntityGraph(attributePaths = {"vaiTro", "khoaApDung"})
    @Query("""
        SELECT g FROM GanVaiTro g
        WHERE g.taiKhoan.id = :taiKhoanId
          AND g.trangThai = vn.edu.ptit.smarthms.sys.domain.GanVaiTro$TrangThai.HIEU_LUC
          AND g.tuNgay <= :ngay
          AND (g.denNgay IS NULL OR g.denNgay >= :ngay)
        """)
    List<GanVaiTro> timVaiTroHieuLuc(@Param("taiKhoanId") UUID taiKhoanId, @Param("ngay") LocalDate ngay);

    long countByVaiTroIdAndTrangThai(UUID vaiTroId, GanVaiTro.TrangThai trangThai);

    @EntityGraph(attributePaths = {"taiKhoan", "taiKhoan.nhanVien", "vaiTro", "khoaApDung"})
    List<GanVaiTro> findByTrangThaiOrderByTuNgayDesc(GanVaiTro.TrangThai trangThai);

    @Query("""
        SELECT DISTINCT g.taiKhoan.nhanVien FROM GanVaiTro g
        WHERE g.vaiTro.maVaiTro = :maVaiTro
          AND g.trangThai = vn.edu.ptit.smarthms.sys.domain.GanVaiTro$TrangThai.HIEU_LUC
          AND g.tuNgay <= :ngay
          AND (g.denNgay IS NULL OR g.denNgay >= :ngay)
          AND g.taiKhoan.trangThai = vn.edu.ptit.smarthms.sys.domain.TaiKhoan$TrangThai.HOAT_DONG
          AND g.taiKhoan.nhanVien.trangThai = vn.edu.ptit.smarthms.hr.domain.NhanVien$TrangThai.DANG_LAM_VIEC
          AND (g.khoaApDung.id = :khoaId OR g.taiKhoan.nhanVien.khoaPhong.id = :khoaId)
        """)
    List<NhanVien> timNhanVienTheoVaiTroVaKhoa(
        @Param("maVaiTro") String maVaiTro, @Param("khoaId") UUID khoaId, @Param("ngay") LocalDate ngay
    );
}
