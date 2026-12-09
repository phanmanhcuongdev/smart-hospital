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
 * Mục đích: Thực thể phiếu chăm sóc điều dưỡng (tblPhieuChamSoc, UC-EMR-24)
 */
@Entity
@Table(name = "tblPhieuChamSoc")
public class PhieuChamSoc extends CoSoThucThe {

    public enum CapChamSoc {
        CAP_1, CAP_2, CAP_3
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @Column(name = "thoiGian", nullable = false)
    private OffsetDateTime thoiGian;

    @Enumerated(EnumType.STRING)
    @Column(name = "capChamSoc", nullable = false, length = 30)
    private CapChamSoc capChamSoc;

    @Column(name = "nhanDinh", columnDefinition = "text")
    private String nhanDinh;

    @Column(name = "canThiep", columnDefinition = "text")
    private String canThiep;

    @Column(name = "danhGia", columnDefinition = "text")
    private String danhGia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiGhiId", nullable = false)
    private NhanVien nguoiGhi;

    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public OffsetDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(OffsetDateTime thoiGian) { this.thoiGian = thoiGian; }
    public CapChamSoc getCapChamSoc() { return capChamSoc; }
    public void setCapChamSoc(CapChamSoc capChamSoc) { this.capChamSoc = capChamSoc; }
    public String getNhanDinh() { return nhanDinh; }
    public void setNhanDinh(String nhanDinh) { this.nhanDinh = nhanDinh; }
    public String getCanThiep() { return canThiep; }
    public void setCanThiep(String canThiep) { this.canThiep = canThiep; }
    public String getDanhGia() { return danhGia; }
    public void setDanhGia(String danhGia) { this.danhGia = danhGia; }
    public NhanVien getNguoiGhi() { return nguoiGhi; }
    public void setNguoiGhi(NhanVien nguoiGhi) { this.nguoiGhi = nguoiGhi; }
}
