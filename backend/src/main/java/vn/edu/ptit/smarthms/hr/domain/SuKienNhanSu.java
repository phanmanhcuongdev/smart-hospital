package vn.edu.ptit.smarthms.hr.domain;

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

import java.time.LocalDate;
import java.util.Map;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblSuKienNhanSu phục vụ đồng bộ sự kiện HR sang SYS (NOI-HR-SYS-01)
 */
@Entity
@Table(name = "tblSuKienNhanSu")
public class SuKienNhanSu extends CoSoThucThe {

    public enum LoaiSuKien {
        TIEP_NHAN, DINH_CHI, CHO_TRO_LAI, NGHI_VIEC, DIEU_CHUYEN
    }

    public enum TrangThaiGui {
        CHO_GUI, DA_GUI, LOI
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNhanVienId", nullable = false)
    private NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblQuyetDinhNhanSuId")
    private QuyetDinhNhanSu quyetDinhNhanSu;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiSuKien", nullable = false, length = 30)
    private LoaiSuKien loaiSuKien;

    @Column(name = "ngayHieuLuc", nullable = false)
    private LocalDate ngayHieuLuc;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "noiDung", columnDefinition = "jsonb")
    private Map<String, Object> noiDung;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThaiGui", nullable = false, length = 30)
    private TrangThaiGui trangThaiGui;

    @Column(name = "soLanThu", nullable = false)
    private Integer soLanThu = 0;

    @Column(name = "schTrangThaiGui", nullable = false, length = 20)
    private String schTrangThaiGui = "CHO_GUI";
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "schNoiDung", columnDefinition = "jsonb")
    private Map<String, Object> schNoiDung;
    @Column(name = "schSoLanThu", nullable = false)
    private Integer schSoLanThu = 0;

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public QuyetDinhNhanSu getQuyetDinhNhanSu() { return quyetDinhNhanSu; }
    public void setQuyetDinhNhanSu(QuyetDinhNhanSu quyetDinhNhanSu) { this.quyetDinhNhanSu = quyetDinhNhanSu; }
    public LoaiSuKien getLoaiSuKien() { return loaiSuKien; }
    public void setLoaiSuKien(LoaiSuKien loaiSuKien) { this.loaiSuKien = loaiSuKien; }
    public LocalDate getNgayHieuLuc() { return ngayHieuLuc; }
    public void setNgayHieuLuc(LocalDate ngayHieuLuc) { this.ngayHieuLuc = ngayHieuLuc; }
    public Map<String, Object> getNoiDung() { return noiDung; }
    public void setNoiDung(Map<String, Object> noiDung) { this.noiDung = noiDung; }
    public TrangThaiGui getTrangThaiGui() { return trangThaiGui; }
    public void setTrangThaiGui(TrangThaiGui trangThaiGui) { this.trangThaiGui = trangThaiGui; }
    public Integer getSoLanThu() { return soLanThu; }
    public void setSoLanThu(Integer soLanThu) { this.soLanThu = soLanThu; }
    public String getSchTrangThaiGui() { return schTrangThaiGui; }
    public void setSchTrangThaiGui(String value) { this.schTrangThaiGui = value; }
    public Map<String, Object> getSchNoiDung() { return schNoiDung; }
    public void setSchNoiDung(Map<String, Object> value) { this.schNoiDung = value; }
    public Integer getSchSoLanThu() { return schSoLanThu; }
    public void setSchSoLanThu(Integer value) { this.schSoLanThu = value; }
}
