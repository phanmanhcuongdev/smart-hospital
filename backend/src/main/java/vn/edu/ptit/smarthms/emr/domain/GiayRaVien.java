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

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể giấy ra viện và tóm tắt bệnh án theo Thông tư 32/2023/TT-BYT (tblGiayRaVien, UC-EMR-27)
 */
@Entity
@Table(name = "tblGiayRaVien")
public class GiayRaVien extends CoSoThucThe {

    public enum TrangThai {
        NHAP, DA_KY
    }

    @Column(name = "soGiay", nullable = false, unique = true, length = 20)
    private String soGiay;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false, unique = true)
    private LuotKham luotKham;

    @Column(name = "ngayRaVien", nullable = false)
    private LocalDate ngayRaVien;

    @Column(name = "chanDoanRaVien", nullable = false, columnDefinition = "text")
    private String chanDoanRaVien;

    @Column(name = "tomTatBenhAn", columnDefinition = "text")
    private String tomTatBenhAn;

    @Column(name = "phuongPhapDieuTri", columnDefinition = "text")
    private String phuongPhapDieuTri;

    @Column(name = "loiDan", columnDefinition = "text")
    private String loiDan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiKyId")
    private NhanVien nguoiKy;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "hashNoiDung", length = 64)
    private String hashNoiDung;

    public String getSoGiay() { return soGiay; }
    public void setSoGiay(String soGiay) { this.soGiay = soGiay; }
    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public LocalDate getNgayRaVien() { return ngayRaVien; }
    public void setNgayRaVien(LocalDate ngayRaVien) { this.ngayRaVien = ngayRaVien; }
    public String getChanDoanRaVien() { return chanDoanRaVien; }
    public void setChanDoanRaVien(String chanDoanRaVien) { this.chanDoanRaVien = chanDoanRaVien; }
    public String getTomTatBenhAn() { return tomTatBenhAn; }
    public void setTomTatBenhAn(String tomTatBenhAn) { this.tomTatBenhAn = tomTatBenhAn; }
    public String getPhuongPhapDieuTri() { return phuongPhapDieuTri; }
    public void setPhuongPhapDieuTri(String phuongPhapDieuTri) { this.phuongPhapDieuTri = phuongPhapDieuTri; }
    public String getLoiDan() { return loiDan; }
    public void setLoiDan(String loiDan) { this.loiDan = loiDan; }
    public NhanVien getNguoiKy() { return nguoiKy; }
    public void setNguoiKy(NhanVien nguoiKy) { this.nguoiKy = nguoiKy; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public String getHashNoiDung() { return hashNoiDung; }
    public void setHashNoiDung(String hashNoiDung) { this.hashNoiDung = hashNoiDung; }
}
