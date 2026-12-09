package vn.edu.ptit.smarthms.emr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * Mục đích: Thực thể lưu kết quả gợi ý mã ICD-10 tất định và lựa chọn xác nhận của bác sĩ (tblGoiYMaICD, UC-EMR-36)
 */
@Entity
@Table(name = "tblGoiYMaICD")
public class GoiYMaICD extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblDanhMucICD10Id", nullable = false)
    private DanhMucICD10 icd10;

    @Column(name = "thuTu", nullable = false)
    private int thuTu;

    @Column(name = "mucTinCay", nullable = false, precision = 5, scale = 2)
    private BigDecimal mucTinCay;

    @Column(name = "duocChon", nullable = false)
    private boolean duocChon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXacNhanId")
    private NhanVien nguoiXacNhan;

    @Column(name = "thoiGian", nullable = false)
    private OffsetDateTime thoiGian;

    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public DanhMucICD10 getIcd10() { return icd10; }
    public void setIcd10(DanhMucICD10 icd10) { this.icd10 = icd10; }
    public int getThuTu() { return thuTu; }
    public void setThuTu(int thuTu) { this.thuTu = thuTu; }
    public BigDecimal getMucTinCay() { return mucTinCay; }
    public void setMucTinCay(BigDecimal mucTinCay) { this.mucTinCay = mucTinCay; }
    public boolean isDuocChon() { return duocChon; }
    public void setDuocChon(boolean duocChon) { this.duocChon = duocChon; }
    public NhanVien getNguoiXacNhan() { return nguoiXacNhan; }
    public void setNguoiXacNhan(NhanVien nguoiXacNhan) { this.nguoiXacNhan = nguoiXacNhan; }
    public OffsetDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(OffsetDateTime thoiGian) { this.thoiGian = thoiGian; }
}
