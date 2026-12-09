package vn.edu.ptit.smarthms.emr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể chi tiết từng dòng thuốc trong đơn thuốc (tblDongThuoc, UC-EMR-16)
 */
@Entity
@Table(name = "tblDongThuoc")
public class DongThuoc extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblDonThuocId", nullable = false)
    private DonThuoc donThuoc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblThuocId", nullable = false)
    private Thuoc thuoc;

    @Column(name = "lieuMoiLan", nullable = false, length = 50)
    private String lieuMoiLan;

    @Column(name = "soLanMoiNgay", nullable = false)
    private int soLanMoiNgay;

    @Column(name = "soNgay", nullable = false)
    private int soNgay;

    @Column(name = "cachDung", nullable = false, length = 200)
    private String cachDung;

    @Column(name = "soLuong", nullable = false)
    private int soLuong;

    @Column(name = "lyDoGiuDiUng", columnDefinition = "text")
    private String lyDoGiuDiUng;

    public DonThuoc getDonThuoc() { return donThuoc; }
    public void setDonThuoc(DonThuoc donThuoc) { this.donThuoc = donThuoc; }
    public Thuoc getThuoc() { return thuoc; }
    public void setThuoc(Thuoc thuoc) { this.thuoc = thuoc; }
    public String getLieuMoiLan() { return lieuMoiLan; }
    public void setLieuMoiLan(String lieuMoiLan) { this.lieuMoiLan = lieuMoiLan; }
    public int getSoLanMoiNgay() { return soLanMoiNgay; }
    public void setSoLanMoiNgay(int soLanMoiNgay) { this.soLanMoiNgay = soLanMoiNgay; }
    public int getSoNgay() { return soNgay; }
    public void setSoNgay(int soNgay) { this.soNgay = soNgay; }
    public String getCachDung() { return cachDung; }
    public void setCachDung(String cachDung) { this.cachDung = cachDung; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public String getLyDoGiuDiUng() { return lyDoGiuDiUng; }
    public void setLyDoGiuDiUng(String lyDoGiuDiUng) { this.lyDoGiuDiUng = lyDoGiuDiUng; }
}
