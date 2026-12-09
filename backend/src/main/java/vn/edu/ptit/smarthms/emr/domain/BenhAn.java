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
 * Mục đích: Thực thể bệnh án điện tử gắn với lượt khám (tblBenhAn, UC-EMR-29..33)
 */
@Entity
@Table(name = "tblBenhAn")
public class BenhAn extends CoSoThucThe {

    public enum TrangThai {
        NHAP, CHO_DUYET, DA_KHOA
    }

    @Column(name = "maBenhAn", nullable = false, unique = true, length = 20)
    private String maBenhAn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false, unique = true)
    private LuotKham luotKham;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiLapId", nullable = false)
    private NhanVien nguoiLap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiDuyetId")
    private NhanVien nguoiDuyet;

    @Column(name = "thoiGianTrinh")
    private OffsetDateTime thoiGianTrinh;

    @Column(name = "thoiGianKhoa")
    private OffsetDateTime thoiGianKhoa;

    @Column(name = "yKienTraLai", columnDefinition = "text")
    private String yKienTraLai;

    @Column(name = "hashNoiDung", length = 64)
    private String hashNoiDung;

    public String getMaBenhAn() { return maBenhAn; }
    public void setMaBenhAn(String maBenhAn) { this.maBenhAn = maBenhAn; }
    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public NhanVien getNguoiLap() { return nguoiLap; }
    public void setNguoiLap(NhanVien nguoiLap) { this.nguoiLap = nguoiLap; }
    public NhanVien getNguoiDuyet() { return nguoiDuyet; }
    public void setNguoiDuyet(NhanVien nguoiDuyet) { this.nguoiDuyet = nguoiDuyet; }
    public OffsetDateTime getThoiGianTrinh() { return thoiGianTrinh; }
    public void setThoiGianTrinh(OffsetDateTime thoiGianTrinh) { this.thoiGianTrinh = thoiGianTrinh; }
    public OffsetDateTime getThoiGianKhoa() { return thoiGianKhoa; }
    public void setThoiGianKhoa(OffsetDateTime thoiGianKhoa) { this.thoiGianKhoa = thoiGianKhoa; }
    public String getyKienTraLai() { return yKienTraLai; }
    public void setyKienTraLai(String yKienTraLai) { this.yKienTraLai = yKienTraLai; }
    public String getHashNoiDung() { return hashNoiDung; }
    public void setHashNoiDung(String hashNoiDung) { this.hashNoiDung = hashNoiDung; }
}
