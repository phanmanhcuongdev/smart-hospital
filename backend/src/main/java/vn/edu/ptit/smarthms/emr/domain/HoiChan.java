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
 * Mục đích: Thực thể hội chẩn ca bệnh khó (tblHoiChan, UC-EMR-22)
 */
@Entity
@Table(name = "tblHoiChan")
public class HoiChan extends CoSoThucThe {

    public enum TrangThai {
        DE_NGHI, DA_KY
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @Column(name = "lyDoHoiChan", nullable = false, columnDefinition = "text")
    private String lyDoHoiChan;

    @Column(name = "thoiGian")
    private OffsetDateTime thoiGian;

    @Column(name = "thanhPhan", columnDefinition = "text")
    private String thanhPhan;

    @Column(name = "ketLuan", columnDefinition = "text")
    private String ketLuan;

    @Column(name = "huongXuTri", columnDefinition = "text")
    private String huongXuTri;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiDeNghiId", nullable = false)
    private NhanVien nguoiDeNghi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiChuTriId")
    private NhanVien nguoiChuTri;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "hashNoiDung", length = 64)
    private String hashNoiDung;

    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public String getLyDoHoiChan() { return lyDoHoiChan; }
    public void setLyDoHoiChan(String lyDoHoiChan) { this.lyDoHoiChan = lyDoHoiChan; }
    public OffsetDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(OffsetDateTime thoiGian) { this.thoiGian = thoiGian; }
    public String getThanhPhan() { return thanhPhan; }
    public void setThanhPhan(String thanhPhan) { this.thanhPhan = thanhPhan; }
    public String getKetLuan() { return ketLuan; }
    public void setKetLuan(String ketLuan) { this.ketLuan = ketLuan; }
    public String getHuongXuTri() { return huongXuTri; }
    public void setHuongXuTri(String huongXuTri) { this.huongXuTri = huongXuTri; }
    public NhanVien getNguoiDeNghi() { return nguoiDeNghi; }
    public void setNguoiDeNghi(NhanVien nguoiDeNghi) { this.nguoiDeNghi = nguoiDeNghi; }
    public NhanVien getNguoiChuTri() { return nguoiChuTri; }
    public void setNguoiChuTri(NhanVien nguoiChuTri) { this.nguoiChuTri = nguoiChuTri; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public String getHashNoiDung() { return hashNoiDung; }
    public void setHashNoiDung(String hashNoiDung) { this.hashNoiDung = hashNoiDung; }
}
