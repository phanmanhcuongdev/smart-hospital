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
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblGanVaiTro gán vai trò cho tài khoản kèm khoa áp dụng và thời hạn
 */
@Entity
@Table(name = "tblGanVaiTro")
public class GanVaiTro extends CoSoThucThe {

    public enum TrangThai {
        HIEU_LUC, DA_THU_HOI
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblTaiKhoanId", nullable = false)
    private TaiKhoan taiKhoan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblVaiTroId", nullable = false)
    private VaiTro vaiTro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khoaApDungId")
    private KhoaPhong khoaApDung;

    @Column(name = "tuNgay", nullable = false)
    private LocalDate tuNgay;

    @Column(name = "denNgay")
    private LocalDate denNgay;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiGanId", nullable = false)
    private NhanVien nguoiGan;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai = TrangThai.HIEU_LUC;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblRaSoatQuyenId")
    private RaSoatQuyen raSoatQuyen;

    @Column(name = "lyDoThuHoi")
    private String lyDoThuHoi;

    public TaiKhoan getTaiKhoan() { return taiKhoan; }
    public void setTaiKhoan(TaiKhoan taiKhoan) { this.taiKhoan = taiKhoan; }
    public VaiTro getVaiTro() { return vaiTro; }
    public void setVaiTro(VaiTro vaiTro) { this.vaiTro = vaiTro; }
    public KhoaPhong getKhoaApDung() { return khoaApDung; }
    public void setKhoaApDung(KhoaPhong khoaApDung) { this.khoaApDung = khoaApDung; }
    public LocalDate getTuNgay() { return tuNgay; }
    public void setTuNgay(LocalDate tuNgay) { this.tuNgay = tuNgay; }
    public LocalDate getDenNgay() { return denNgay; }
    public void setDenNgay(LocalDate denNgay) { this.denNgay = denNgay; }
    public NhanVien getNguoiGan() { return nguoiGan; }
    public void setNguoiGan(NhanVien nguoiGan) { this.nguoiGan = nguoiGan; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public RaSoatQuyen getRaSoatQuyen() { return raSoatQuyen; }
    public void setRaSoatQuyen(RaSoatQuyen raSoatQuyen) { this.raSoatQuyen = raSoatQuyen; }
    public String getLyDoThuHoi() { return lyDoThuHoi; }
    public void setLyDoThuHoi(String lyDoThuHoi) { this.lyDoThuHoi = lyDoThuHoi; }
}
