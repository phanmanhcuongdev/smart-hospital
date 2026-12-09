package vn.edu.ptit.smarthms.hr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblNhanVien làm gốc liên kết tài khoản SYS và hành nghề EMR
 */
@Entity
@Table(name = "tblNhanVien")
public class NhanVien extends CoSoThucThe {

    public enum GioiTinh {
        NAM, NU
    }

    public enum TrangThai {
        CHO_NHAN_VIEC, DANG_LAM_VIEC, TAM_DINH_CHI, DA_NGHI_VIEC
    }

    @Column(name = "maNhanVien", nullable = false, unique = true, length = 20)
    private String maNhanVien;

    @Column(name = "hoTen", nullable = false, length = 200)
    private String hoTen;

    @Column(name = "ngaySinh", nullable = false)
    private LocalDate ngaySinh;

    @Enumerated(EnumType.STRING)
    @Column(name = "gioiTinh", nullable = false, length = 30)
    private GioiTinh gioiTinh;

    @Column(name = "soCanCuoc", nullable = false, unique = true, length = 12)
    private String soCanCuoc;

    @Column(name = "email", unique = true, length = 200)
    private String email;

    @Column(name = "soDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "diaChi", length = 300)
    private String diaChi;

    @Column(name = "ngayVaoLam")
    private LocalDate ngayVaoLam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblKhoaPhongId")
    private KhoaPhong khoaPhong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblViTriViecLamId")
    private ViTriViecLam viTriViecLam;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    public String getMaNhanVien() { return maNhanVien; }
    public void setMaNhanVien(String maNhanVien) { this.maNhanVien = maNhanVien; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }
    public GioiTinh getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(GioiTinh gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getSoCanCuoc() { return soCanCuoc; }
    public void setSoCanCuoc(String soCanCuoc) { this.soCanCuoc = soCanCuoc; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public LocalDate getNgayVaoLam() { return ngayVaoLam; }
    public void setNgayVaoLam(LocalDate ngayVaoLam) { this.ngayVaoLam = ngayVaoLam; }
    public KhoaPhong getKhoaPhong() { return khoaPhong; }
    public void setKhoaPhong(KhoaPhong khoaPhong) { this.khoaPhong = khoaPhong; }
    public ViTriViecLam getViTriViecLam() { return viTriViecLam; }
    public void setViTriViecLam(ViTriViecLam viTriViecLam) { this.viTriViecLam = viTriViecLam; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
}
