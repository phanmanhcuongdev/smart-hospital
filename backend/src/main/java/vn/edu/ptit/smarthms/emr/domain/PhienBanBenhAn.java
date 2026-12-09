package vn.edu.ptit.smarthms.emr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể lưu phiên bản nội dung bệnh án dạng JSONB (tblPhienBanBenhAn, UC-EMR-06, 29, 30)
 */
@Entity
@Table(name = "tblPhienBanBenhAn")
public class PhienBanBenhAn extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblBenhAnId", nullable = false)
    private BenhAn benhAn;

    @Column(name = "soPhienBan", nullable = false)
    private int soPhienBan;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "noiDung", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> noiDung;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiLuuId", nullable = false)
    private NhanVien nguoiLuu;

    @Column(name = "thoiGianLuu", nullable = false)
    private OffsetDateTime thoiGianLuu;

    public BenhAn getBenhAn() { return benhAn; }
    public void setBenhAn(BenhAn benhAn) { this.benhAn = benhAn; }
    public int getSoPhienBan() { return soPhienBan; }
    public void setSoPhienBan(int soPhienBan) { this.soPhienBan = soPhienBan; }
    public Map<String, Object> getNoiDung() { return noiDung; }
    public void setNoiDung(Map<String, Object> noiDung) { this.noiDung = noiDung; }
    public NhanVien getNguoiLuu() { return nguoiLuu; }
    public void setNguoiLuu(NhanVien nguoiLuu) { this.nguoiLuu = nguoiLuu; }
    public OffsetDateTime getThoiGianLuu() { return thoiGianLuu; }
    public void setThoiGianLuu(OffsetDateTime thoiGianLuu) { this.thoiGianLuu = thoiGianLuu; }
}
