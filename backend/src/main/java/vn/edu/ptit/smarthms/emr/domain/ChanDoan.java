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
 * Mục đích: Thực thể chẩn đoán gắn mã ICD-10 của lượt khám (tblChanDoan, UC-EMR-07, 08)
 */
@Entity
@Table(name = "tblChanDoan")
public class ChanDoan extends CoSoThucThe {

    public enum LoaiChanDoan {
        CHINH, KEM_THEO
    }

    public enum TrangThai {
        SO_BO, XAC_DINH, DA_HUY
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblDanhMucICD10Id", nullable = false)
    private DanhMucICD10 icd10;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiChanDoan", nullable = false, length = 30)
    private LoaiChanDoan loaiChanDoan;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "ghiChu", columnDefinition = "text")
    private String ghiChu;

    @Column(name = "thoiGianGhi", nullable = false)
    private OffsetDateTime thoiGianGhi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bacSiId", nullable = false)
    private NhanVien bacSi;

    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public DanhMucICD10 getIcd10() { return icd10; }
    public void setIcd10(DanhMucICD10 icd10) { this.icd10 = icd10; }
    public LoaiChanDoan getLoaiChanDoan() { return loaiChanDoan; }
    public void setLoaiChanDoan(LoaiChanDoan loaiChanDoan) { this.loaiChanDoan = loaiChanDoan; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public OffsetDateTime getThoiGianGhi() { return thoiGianGhi; }
    public void setThoiGianGhi(OffsetDateTime thoiGianGhi) { this.thoiGianGhi = thoiGianGhi; }
    public NhanVien getBacSi() { return bacSi; }
    public void setBacSi(NhanVien bacSi) { this.bacSi = bacSi; }
}
