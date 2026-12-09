package vn.edu.ptit.smarthms.sys.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblYeuCauQuyen phục vụ đề nghị và duyệt bốn mắt quyền nhạy cảm (UC-SYS-09, 10)
 */
@Entity
@Table(name = "tblYeuCauQuyen")
public class YeuCauQuyen extends CoSoThucThe {

    public enum TrangThai {
        CHO_DUYET, DA_DUYET, TU_CHOI, HET_HAN
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblTaiKhoanId", nullable = false)
    private TaiKhoan taiKhoan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblQuyenId", nullable = false)
    private Quyen quyen;

    @Enumerated(EnumType.STRING)
    @Column(name = "phamVi", nullable = false, length = 30)
    private PhamViQuyen phamVi;

    @Column(name = "thoiHan", nullable = false)
    private LocalDate thoiHan;

    @Column(name = "lyDo", nullable = false)
    private String lyDo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiDeNghiId", nullable = false)
    private NhanVien nguoiDeNghi;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai = TrangThai.CHO_DUYET;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiDuyetId")
    private NhanVien nguoiDuyet;

    @Column(name = "lyDoTuChoi")
    private String lyDoTuChoi;

    public TaiKhoan getTaiKhoan() { return taiKhoan; }
    public void setTaiKhoan(TaiKhoan taiKhoan) { this.taiKhoan = taiKhoan; }
    public Quyen getQuyen() { return quyen; }
    public void setQuyen(Quyen quyen) { this.quyen = quyen; }
    public PhamViQuyen getPhamVi() { return phamVi; }
    public void setPhamVi(PhamViQuyen phamVi) { this.phamVi = phamVi; }
    public LocalDate getThoiHan() { return thoiHan; }
    public void setThoiHan(LocalDate thoiHan) { this.thoiHan = thoiHan; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public NhanVien getNguoiDeNghi() { return nguoiDeNghi; }
    public void setNguoiDeNghi(NhanVien nguoiDeNghi) { this.nguoiDeNghi = nguoiDeNghi; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public NhanVien getNguoiDuyet() { return nguoiDuyet; }
    public void setNguoiDuyet(NhanVien nguoiDuyet) { this.nguoiDuyet = nguoiDuyet; }
    public String getLyDoTuChoi() { return lyDoTuChoi; }
    public void setLyDoTuChoi(String lyDoTuChoi) { this.lyDoTuChoi = lyDoTuChoi; }
}
