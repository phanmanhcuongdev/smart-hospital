package vn.edu.ptit.smarthms.emr.domain;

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

import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể y lệnh điều trị nội trú (tblYLenh, UC-EMR-21)
 */
@Entity
@Table(name = "tblYLenh")
public class YLenh extends CoSoThucThe {

    public enum LoaiYLenh {
        THUOC, CHAM_SOC, THEO_DOI
    }

    public enum TrangThai {
        NHAP, DA_KY, DA_NGUNG
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiYLenh", nullable = false, length = 30)
    private LoaiYLenh loaiYLenh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblThuocId")
    private Thuoc thuoc;

    @Column(name = "noiDung", nullable = false, columnDefinition = "text")
    private String noiDung;

    @Column(name = "tanSuat", length = 100)
    private String tanSuat;

    @Column(name = "dienBien", columnDefinition = "text")
    private String dienBien;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "thoiGianKy")
    private OffsetDateTime thoiGianKy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bacSiId", nullable = false)
    private NhanVien bacSi;

    @Column(name = "lyDoNgung", columnDefinition = "text")
    private String lyDoNgung;

    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public LoaiYLenh getLoaiYLenh() { return loaiYLenh; }
    public void setLoaiYLenh(LoaiYLenh loaiYLenh) { this.loaiYLenh = loaiYLenh; }
    public Thuoc getThuoc() { return thuoc; }
    public void setThuoc(Thuoc thuoc) { this.thuoc = thuoc; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
    public String getTanSuat() { return tanSuat; }
    public void setTanSuat(String tanSuat) { this.tanSuat = tanSuat; }
    public String getDienBien() { return dienBien; }
    public void setDienBien(String dienBien) { this.dienBien = dienBien; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public OffsetDateTime getThoiGianKy() { return thoiGianKy; }
    public void setThoiGianKy(OffsetDateTime thoiGianKy) { this.thoiGianKy = thoiGianKy; }
    public NhanVien getBacSi() { return bacSi; }
    public void setBacSi(NhanVien bacSi) { this.bacSi = bacSi; }
    public String getLyDoNgung() { return lyDoNgung; }
    public void setLyDoNgung(String lyDoNgung) { this.lyDoNgung = lyDoNgung; }
}
