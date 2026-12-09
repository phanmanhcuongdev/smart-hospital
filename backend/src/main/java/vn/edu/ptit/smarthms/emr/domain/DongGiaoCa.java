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
 * Mục đích: Thực thể lưu ý người bệnh trong biên bản giao ca (tblDongGiaoCa, UC-EMR-26)
 */
@Entity
@Table(name = "tblDongGiaoCa")
public class DongGiaoCa extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblBienBanGiaoCaId", nullable = false)
    private BienBanGiaoCa bienBanGiaoCa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @Column(name = "tinhTrang", columnDefinition = "text")
    private String tinhTrang;

    @Column(name = "luuY", columnDefinition = "text")
    private String luuY;

    @Column(name = "canHoiLai", nullable = false)
    private boolean canHoiLai;

    public BienBanGiaoCa getBienBanGiaoCa() { return bienBanGiaoCa; }
    public void setBienBanGiaoCa(BienBanGiaoCa bienBanGiaoCa) { this.bienBanGiaoCa = bienBanGiaoCa; }
    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public String getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }
    public String getLuuY() { return luuY; }
    public void setLuuY(String luuY) { this.luuY = luuY; }
    public boolean isCanHoiLai() { return canHoiLai; }
    public void setCanHoiLai(boolean canHoiLai) { this.canHoiLai = canHoiLai; }
}
