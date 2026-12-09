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

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể sinh hiệu người bệnh tại mỗi thời điểm đo (tblSinhHieu, UC-EMR-04, 05, 25)
 */
@Entity
@Table(name = "tblSinhHieu")
public class SinhHieu extends CoSoThucThe {

    public enum Nguon {
        NHAP_TAY, THIET_BI
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @Column(name = "thoiGianDo", nullable = false)
    private OffsetDateTime thoiGianDo;

    @Column(name = "mach")
    private Integer mach;

    @Column(name = "nhietDo", precision = 4, scale = 1)
    private BigDecimal nhietDo;

    @Column(name = "huyetApTamThu")
    private Integer huyetApTamThu;

    @Column(name = "huyetApTamTruong")
    private Integer huyetApTamTruong;

    @Column(name = "nhipTho")
    private Integer nhipTho;

    @Column(name = "spO2")
    private Integer spO2;

    @Column(name = "canNang", precision = 5, scale = 1)
    private BigDecimal canNang;

    @Column(name = "chieuCao", precision = 5, scale = 1)
    private BigDecimal chieuCao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiDoId")
    private NhanVien nguoiDo;

    @Enumerated(EnumType.STRING)
    @Column(name = "nguon", nullable = false, length = 30)
    private Nguon nguon;

    @Column(name = "hopLe", nullable = false)
    private boolean hopLe;

    @Column(name = "lyDoNhapLai", columnDefinition = "text")
    private String lyDoNhapLai;

    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public OffsetDateTime getThoiGianDo() { return thoiGianDo; }
    public void setThoiGianDo(OffsetDateTime thoiGianDo) { this.thoiGianDo = thoiGianDo; }
    public Integer getMach() { return mach; }
    public void setMach(Integer mach) { this.mach = mach; }
    public BigDecimal getNhietDo() { return nhietDo; }
    public void setNhietDo(BigDecimal nhietDo) { this.nhietDo = nhietDo; }
    public Integer getHuyetApTamThu() { return huyetApTamThu; }
    public void setHuyetApTamThu(Integer huyetApTamThu) { this.huyetApTamThu = huyetApTamThu; }
    public Integer getHuyetApTamTruong() { return huyetApTamTruong; }
    public void setHuyetApTamTruong(Integer huyetApTamTruong) { this.huyetApTamTruong = huyetApTamTruong; }
    public Integer getNhipTho() { return nhipTho; }
    public void setNhipTho(Integer nhipTho) { this.nhipTho = nhipTho; }
    public Integer getSpO2() { return spO2; }
    public void setSpO2(Integer spO2) { this.spO2 = spO2; }
    public BigDecimal getCanNang() { return canNang; }
    public void setCanNang(BigDecimal canNang) { this.canNang = canNang; }
    public BigDecimal getChieuCao() { return chieuCao; }
    public void setChieuCao(BigDecimal chieuCao) { this.chieuCao = chieuCao; }
    public NhanVien getNguoiDo() { return nguoiDo; }
    public void setNguoiDo(NhanVien nguoiDo) { this.nguoiDo = nguoiDo; }
    public Nguon getNguon() { return nguon; }
    public void setNguon(Nguon nguon) { this.nguon = nguon; }
    public boolean isHopLe() { return hopLe; }
    public void setHopLe(boolean hopLe) { this.hopLe = hopLe; }
    public String getLyDoNhapLai() { return lyDoNhapLai; }
    public void setLyDoNhapLai(String lyDoNhapLai) { this.lyDoNhapLai = lyDoNhapLai; }
}
