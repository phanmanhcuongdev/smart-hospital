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
 * Mục đích: Thực thể đơn thuốc ngoại trú (tblDonThuoc, UC-EMR-16..18)
 */
@Entity
@Table(name = "tblDonThuoc")
public class DonThuoc extends CoSoThucThe {

    public enum TrangThai {
        NHAP, DA_PHAT_HANH, DA_CAP_PHAT, DA_HUY
    }

    @Column(name = "maDon", nullable = false, unique = true, length = 20)
    private String maDon;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "thoiGianPhatHanh")
    private OffsetDateTime thoiGianPhatHanh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiKyId")
    private NhanVien nguoiKy;

    @Column(name = "lyDoHuy", columnDefinition = "text")
    private String lyDoHuy;

    @Column(name = "hashNoiDung", length = 64)
    private String hashNoiDung;

    @Column(name = "trangThaiLienThong", length = 40)
    private String trangThaiLienThong;

    public String getMaDon() { return maDon; }
    public void setMaDon(String maDon) { this.maDon = maDon; }
    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public OffsetDateTime getThoiGianPhatHanh() { return thoiGianPhatHanh; }
    public void setThoiGianPhatHanh(OffsetDateTime thoiGianPhatHanh) { this.thoiGianPhatHanh = thoiGianPhatHanh; }
    public NhanVien getNguoiKy() { return nguoiKy; }
    public void setNguoiKy(NhanVien nguoiKy) { this.nguoiKy = nguoiKy; }
    public String getLyDoHuy() { return lyDoHuy; }
    public void setLyDoHuy(String lyDoHuy) { this.lyDoHuy = lyDoHuy; }
    public String getHashNoiDung() { return hashNoiDung; }
    public void setHashNoiDung(String hashNoiDung) { this.hashNoiDung = hashNoiDung; }
    public String getTrangThaiLienThong() { return trangThaiLienThong; }
    public void setTrangThaiLienThong(String trangThaiLienThong) { this.trangThaiLienThong = trangThaiLienThong; }
}
