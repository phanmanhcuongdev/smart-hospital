package vn.edu.ptit.smarthms.sys.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;
import vn.edu.ptit.smarthms.hr.domain.SuKienNhanSu;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng bất biến tblNhatKy (chỉ ghi thêm append-only)
 */
@Entity
@Table(name = "tblNhatKy")
public class NhatKy extends CoSoThucThe {

    public enum ThaoTac {
        DANG_NHAP, DANG_XUAT, XEM, THEM, SUA, XOA, XUAT
    }

    public enum KetQua {
        THANH_CONG, TU_CHOI, LOI
    }

    @Column(name = "thoiDiem", nullable = false)
    private OffsetDateTime thoiDiem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblTaiKhoanId")
    private TaiKhoan taiKhoan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblSuKienNhanSuId")
    private SuKienNhanSu suKienNhanSu;

    @Column(name = "module", nullable = false, length = 10)
    private String module;

    @Enumerated(EnumType.STRING)
    @Column(name = "thaoTac", nullable = false, length = 30)
    private ThaoTac thaoTac;

    @Column(name = "doiTuong", nullable = false, length = 100)
    private String doiTuong;

    @Column(name = "maDoiTuong", length = 50)
    private String maDoiTuong;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "giaTriCu", columnDefinition = "jsonb")
    private Map<String, Object> giaTriCu;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "giaTriMoi", columnDefinition = "jsonb")
    private Map<String, Object> giaTriMoi;

    @Column(name = "mayTram", length = 100)
    private String mayTram;

    @Enumerated(EnumType.STRING)
    @Column(name = "ketQua", nullable = false, length = 30)
    private KetQua ketQua;

    public OffsetDateTime getThoiDiem() { return thoiDiem; }
    public void setThoiDiem(OffsetDateTime thoiDiem) { this.thoiDiem = thoiDiem; }
    public TaiKhoan getTaiKhoan() { return taiKhoan; }
    public void setTaiKhoan(TaiKhoan taiKhoan) { this.taiKhoan = taiKhoan; }
    public SuKienNhanSu getSuKienNhanSu() { return suKienNhanSu; }
    public void setSuKienNhanSu(SuKienNhanSu suKienNhanSu) { this.suKienNhanSu = suKienNhanSu; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public ThaoTac getThaoTac() { return thaoTac; }
    public void setThaoTac(ThaoTac thaoTac) { this.thaoTac = thaoTac; }
    public String getDoiTuong() { return doiTuong; }
    public void setDoiTuong(String doiTuong) { this.doiTuong = doiTuong; }
    public String getMaDoiTuong() { return maDoiTuong; }
    public void setMaDoiTuong(String maDoiTuong) { this.maDoiTuong = maDoiTuong; }
    public Map<String, Object> getGiaTriCu() { return giaTriCu; }
    public void setGiaTriCu(Map<String, Object> giaTriCu) { this.giaTriCu = giaTriCu; }
    public Map<String, Object> getGiaTriMoi() { return giaTriMoi; }
    public void setGiaTriMoi(Map<String, Object> giaTriMoi) { this.giaTriMoi = giaTriMoi; }
    public String getMayTram() { return mayTram; }
    public void setMayTram(String mayTram) { this.mayTram = mayTram; }
    public KetQua getKetQua() { return ketQua; }
    public void setKetQua(KetQua ketQua) { this.ketQua = ketQua; }
}
