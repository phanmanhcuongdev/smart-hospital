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

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể giấy chuyển tuyến sang cơ sở KCB khác (tblGiayChuyenTuyen, UC-EMR-28)
 */
@Entity
@Table(name = "tblGiayChuyenTuyen")
public class GiayChuyenTuyen extends CoSoThucThe {

    public enum TrangThai {
        NHAP, CHO_DUYET, DA_DUYET, DA_HUY
    }

    @Column(name = "soGiay", nullable = false, unique = true, length = 20)
    private String soGiay;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @Column(name = "noiChuyenDen", nullable = false, length = 200)
    private String noiChuyenDen;

    @Column(name = "lyDoChuyen", nullable = false, columnDefinition = "text")
    private String lyDoChuyen;

    @Column(name = "tinhTrangKhiChuyen", columnDefinition = "text")
    private String tinhTrangKhiChuyen;

    @Column(name = "phuongTien", length = 100)
    private String phuongTien;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiLapId", nullable = false)
    private NhanVien nguoiLap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiDuyetId")
    private NhanVien nguoiDuyet;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "hashNoiDung", length = 64)
    private String hashNoiDung;

    public String getSoGiay() { return soGiay; }
    public void setSoGiay(String soGiay) { this.soGiay = soGiay; }
    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public String getNoiChuyenDen() { return noiChuyenDen; }
    public void setNoiChuyenDen(String noiChuyenDen) { this.noiChuyenDen = noiChuyenDen; }
    public String getLyDoChuyen() { return lyDoChuyen; }
    public void setLyDoChuyen(String lyDoChuyen) { this.lyDoChuyen = lyDoChuyen; }
    public String getTinhTrangKhiChuyen() { return tinhTrangKhiChuyen; }
    public void setTinhTrangKhiChuyen(String tinhTrangKhiChuyen) { this.tinhTrangKhiChuyen = tinhTrangKhiChuyen; }
    public String getPhuongTien() { return phuongTien; }
    public void setPhuongTien(String phuongTien) { this.phuongTien = phuongTien; }
    public NhanVien getNguoiLap() { return nguoiLap; }
    public void setNguoiLap(NhanVien nguoiLap) { this.nguoiLap = nguoiLap; }
    public NhanVien getNguoiDuyet() { return nguoiDuyet; }
    public void setNguoiDuyet(NhanVien nguoiDuyet) { this.nguoiDuyet = nguoiDuyet; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public String getHashNoiDung() { return hashNoiDung; }
    public void setHashNoiDung(String hashNoiDung) { this.hashNoiDung = hashNoiDung; }
}
