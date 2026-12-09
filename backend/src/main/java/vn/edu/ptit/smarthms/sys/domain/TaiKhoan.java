package vn.edu.ptit.smarthms.sys.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblTaiKhoan gắn 1-1 với hồ sơ nhân viên HR
 */
@Entity
@Table(name = "tblTaiKhoan")
public class TaiKhoan extends CoSoThucThe {

    public enum TrangThai {
        HOAT_DONG, KHOA_TAM, DA_KHOA
    }

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNhanVienId", nullable = false, unique = true)
    private NhanVien nhanVien;

    @Column(name = "tenDangNhap", nullable = false, unique = true, length = 50)
    private String tenDangNhap;

    @Column(name = "matKhauBam", nullable = false, length = 100)
    private String matKhauBam;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai = TrangThai.HOAT_DONG;

    @Column(name = "phaiDoiMatKhau", nullable = false)
    private boolean phaiDoiMatKhau = true;

    @Column(name = "soLanSai", nullable = false)
    private Integer soLanSai = 0;

    @Column(name = "khoaDen")
    private OffsetDateTime khoaDen;

    @Column(name = "lanDangNhapCuoi")
    private OffsetDateTime lanDangNhapCuoi;

    @Column(name = "lyDoKhoa")
    private String lyDoKhoa;

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }
    public String getMatKhauBam() { return matKhauBam; }
    public void setMatKhauBam(String matKhauBam) { this.matKhauBam = matKhauBam; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public boolean isPhaiDoiMatKhau() { return phaiDoiMatKhau; }
    public void setPhaiDoiMatKhau(boolean phaiDoiMatKhau) { this.phaiDoiMatKhau = phaiDoiMatKhau; }
    public Integer getSoLanSai() { return soLanSai; }
    public void setSoLanSai(Integer soLanSai) { this.soLanSai = soLanSai; }
    public OffsetDateTime getKhoaDen() { return khoaDen; }
    public void setKhoaDen(OffsetDateTime khoaDen) { this.khoaDen = khoaDen; }
    public OffsetDateTime getLanDangNhapCuoi() { return lanDangNhapCuoi; }
    public void setLanDangNhapCuoi(OffsetDateTime lanDangNhapCuoi) { this.lanDangNhapCuoi = lanDangNhapCuoi; }
    public String getLyDoKhoa() { return lyDoKhoa; }
    public void setLyDoKhoa(String lyDoKhoa) { this.lyDoKhoa = lyDoKhoa; }
}
