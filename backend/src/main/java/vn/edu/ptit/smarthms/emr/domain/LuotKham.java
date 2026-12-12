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
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể lượt khám / đợt nằm viện của người bệnh (tblLuotKham)
 */
@Entity
@Table(name = "tblLuotKham")
public class LuotKham extends CoSoThucThe {

    public enum LoaiLuotKham {
        NGOAI_TRU, NOI_TRU
    }

    public enum TrangThai {
        CHO_KHAM, DANG_KHAM, CHO_CLS, DA_CHAN_DOAN, HOAN_THANH, DANG_DIEU_TRI, DA_RA_VIEN, VANG, DA_HUY
    }

    @Column(name = "maLuotKham", nullable = false, unique = true, length = 20)
    private String maLuotKham;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNguoiBenhId", nullable = false)
    private NguoiBenh nguoiBenh;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblKhoaPhongId", nullable = false)
    private KhoaPhong khoaPhong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bacSiPhuTrachId", nullable = false)
    private NhanVien bacSiPhuTrach;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "luotKhamGocId")
    private LuotKham luotKhamGoc;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiLuotKham", nullable = false, length = 30)
    private LoaiLuotKham loaiLuotKham;

    @Column(name = "lyDoDenKham", columnDefinition = "text")
    private String lyDoDenKham;

    @Column(name = "thoiGianVao", nullable = false)
    private OffsetDateTime thoiGianVao;

    @Column(name = "thoiGianKetThuc")
    private OffsetDateTime thoiGianKetThuc;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "ketLuan", columnDefinition = "text")
    private String ketLuan;

    @Column(name = "henTaiKham")
    private LocalDate henTaiKham;

    @Column(name = "lyDoHuy", columnDefinition = "text")
    private String lyDoHuy;

    @Column(name = "bilTrangThaiDongBo", nullable = false, length = 20)
    private String bilTrangThaiDongBo = "CHUA_TAO";
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "bilPayload", columnDefinition = "jsonb")
    private Map<String, Object> bilPayload;
    @Column(name = "bilSoLanThu", nullable = false)
    private Integer bilSoLanThu = 0;
    @Column(name = "aptTrangThaiDongBo", nullable = false, length = 20)
    private String aptTrangThaiDongBo = "CHUA_TAO";
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "aptPayload", columnDefinition = "jsonb")
    private Map<String, Object> aptPayload;
    @Column(name = "aptSoLanThu", nullable = false)
    private Integer aptSoLanThu = 0;

    public String getMaLuotKham() { return maLuotKham; }
    public void setMaLuotKham(String maLuotKham) { this.maLuotKham = maLuotKham; }
    public NguoiBenh getNguoiBenh() { return nguoiBenh; }
    public void setNguoiBenh(NguoiBenh nguoiBenh) { this.nguoiBenh = nguoiBenh; }
    public KhoaPhong getKhoaPhong() { return khoaPhong; }
    public void setKhoaPhong(KhoaPhong khoaPhong) { this.khoaPhong = khoaPhong; }
    public NhanVien getBacSiPhuTrach() { return bacSiPhuTrach; }
    public void setBacSiPhuTrach(NhanVien bacSiPhuTrach) { this.bacSiPhuTrach = bacSiPhuTrach; }
    public LuotKham getLuotKhamGoc() { return luotKhamGoc; }
    public void setLuotKhamGoc(LuotKham luotKhamGoc) { this.luotKhamGoc = luotKhamGoc; }
    public LoaiLuotKham getLoaiLuotKham() { return loaiLuotKham; }
    public void setLoaiLuotKham(LoaiLuotKham loaiLuotKham) { this.loaiLuotKham = loaiLuotKham; }
    public String getLyDoDenKham() { return lyDoDenKham; }
    public void setLyDoDenKham(String lyDoDenKham) { this.lyDoDenKham = lyDoDenKham; }
    public OffsetDateTime getThoiGianVao() { return thoiGianVao; }
    public void setThoiGianVao(OffsetDateTime thoiGianVao) { this.thoiGianVao = thoiGianVao; }
    public OffsetDateTime getThoiGianKetThuc() { return thoiGianKetThuc; }
    public void setThoiGianKetThuc(OffsetDateTime thoiGianKetThuc) { this.thoiGianKetThuc = thoiGianKetThuc; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public String getKetLuan() { return ketLuan; }
    public void setKetLuan(String ketLuan) { this.ketLuan = ketLuan; }
    public LocalDate getHenTaiKham() { return henTaiKham; }
    public void setHenTaiKham(LocalDate henTaiKham) { this.henTaiKham = henTaiKham; }
    public String getLyDoHuy() { return lyDoHuy; }
    public void setLyDoHuy(String lyDoHuy) { this.lyDoHuy = lyDoHuy; }
    public String getBilTrangThaiDongBo() { return bilTrangThaiDongBo; }
    public void setBilTrangThaiDongBo(String value) { this.bilTrangThaiDongBo = value; }
    public Map<String, Object> getBilPayload() { return bilPayload; }
    public void setBilPayload(Map<String, Object> value) { this.bilPayload = value; }
    public Integer getBilSoLanThu() { return bilSoLanThu; }
    public void setBilSoLanThu(Integer value) { this.bilSoLanThu = value; }
    public String getAptTrangThaiDongBo() { return aptTrangThaiDongBo; }
    public void setAptTrangThaiDongBo(String value) { this.aptTrangThaiDongBo = value; }
    public Map<String, Object> getAptPayload() { return aptPayload; }
    public void setAptPayload(Map<String, Object> value) { this.aptPayload = value; }
    public Integer getAptSoLanThu() { return aptSoLanThu; }
    public void setAptSoLanThu(Integer value) { this.aptSoLanThu = value; }
}
