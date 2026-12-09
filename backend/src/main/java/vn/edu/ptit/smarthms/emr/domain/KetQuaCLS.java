package vn.edu.ptit.smarthms.emr.domain;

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
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể kết quả cận lâm sàng hỗ trợ phiên bản bất biến khi đính chính (tblKetQuaCLS, UC-EMR-13, 14)
 */
@Entity
@Table(name = "tblKetQuaCLS")
public class KetQuaCLS extends CoSoThucThe {

    public enum TrangThai {
        HIEU_LUC, DA_THAY_THE
    }

    public enum Nguon {
        NHAP_TAY, LIS
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblChiDinhCLSId", nullable = false)
    private ChiDinhCLS chiDinhCLS;

    @Column(name = "soPhienBan", nullable = false)
    private int soPhienBan;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "chiSo", columnDefinition = "jsonb")
    private Map<String, Object> chiSo;

    @Column(name = "ketLuan", columnDefinition = "text")
    private String ketLuan;

    @Column(name = "fileDinhKem", length = 500)
    private String fileDinhKem;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "lyDoSua", columnDefinition = "text")
    private String lyDoSua;

    @Column(name = "thoiGianTra", nullable = false)
    private OffsetDateTime thoiGianTra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kyThuatVienId")
    private NhanVien kyThuatVien;

    @Enumerated(EnumType.STRING)
    @Column(name = "nguon", nullable = false, length = 30)
    private Nguon nguon;

    @Column(name = "daDoc", nullable = false)
    private boolean daDoc;

    public ChiDinhCLS getChiDinhCLS() { return chiDinhCLS; }
    public void setChiDinhCLS(ChiDinhCLS chiDinhCLS) { this.chiDinhCLS = chiDinhCLS; }
    public int getSoPhienBan() { return soPhienBan; }
    public void setSoPhienBan(int soPhienBan) { this.soPhienBan = soPhienBan; }
    public Map<String, Object> getChiSo() { return chiSo; }
    public void setChiSo(Map<String, Object> chiSo) { this.chiSo = chiSo; }
    public String getKetLuan() { return ketLuan; }
    public void setKetLuan(String ketLuan) { this.ketLuan = ketLuan; }
    public String getFileDinhKem() { return fileDinhKem; }
    public void setFileDinhKem(String fileDinhKem) { this.fileDinhKem = fileDinhKem; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public String getLyDoSua() { return lyDoSua; }
    public void setLyDoSua(String lyDoSua) { this.lyDoSua = lyDoSua; }
    public OffsetDateTime getThoiGianTra() { return thoiGianTra; }
    public void setThoiGianTra(OffsetDateTime thoiGianTra) { this.thoiGianTra = thoiGianTra; }
    public NhanVien getKyThuatVien() { return kyThuatVien; }
    public void setKyThuatVien(NhanVien kyThuatVien) { this.kyThuatVien = kyThuatVien; }
    public Nguon getNguon() { return nguon; }
    public void setNguon(Nguon nguon) { this.nguon = nguon; }
    public boolean isDaDoc() { return daDoc; }
    public void setDaDoc(boolean daDoc) { this.daDoc = daDoc; }
}
