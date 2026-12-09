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
 * Mục đích: Thực thể bản bổ sung sau khi bệnh án đã khóa (tblBanBoSung, UC-EMR-31, 32)
 */
@Entity
@Table(name = "tblBanBoSung")
public class BanBoSung extends CoSoThucThe {

    public enum TrangThai {
        CHO_XAC_NHAN, DA_XAC_NHAN, TU_CHOI
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblBenhAnId", nullable = false)
    private BenhAn benhAn;

    @Column(name = "noiDung", nullable = false, columnDefinition = "text")
    private String noiDung;

    @Column(name = "lyDo", nullable = false, columnDefinition = "text")
    private String lyDo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiLapId", nullable = false)
    private NhanVien nguoiLap;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXacNhanId")
    private NhanVien nguoiXacNhan;

    @Column(name = "thoiGianXacNhan")
    private OffsetDateTime thoiGianXacNhan;

    @Column(name = "lyDoTuChoi", columnDefinition = "text")
    private String lyDoTuChoi;

    public BenhAn getBenhAn() { return benhAn; }
    public void setBenhAn(BenhAn benhAn) { this.benhAn = benhAn; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public NhanVien getNguoiLap() { return nguoiLap; }
    public void setNguoiLap(NhanVien nguoiLap) { this.nguoiLap = nguoiLap; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public NhanVien getNguoiXacNhan() { return nguoiXacNhan; }
    public void setNguoiXacNhan(NhanVien nguoiXacNhan) { this.nguoiXacNhan = nguoiXacNhan; }
    public OffsetDateTime getThoiGianXacNhan() { return thoiGianXacNhan; }
    public void setThoiGianXacNhan(OffsetDateTime thoiGianXacNhan) { this.thoiGianXacNhan = thoiGianXacNhan; }
    public String getLyDoTuChoi() { return lyDoTuChoi; }
    public void setLyDoTuChoi(String lyDoTuChoi) { this.lyDoTuChoi = lyDoTuChoi; }
}
