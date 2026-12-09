package vn.edu.ptit.smarthms.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.emr.domain.CanhBao;
import vn.edu.ptit.smarthms.hr.domain.GiayPhepHanhNghe;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể thông báo nhắc hết hạn giấy phép HR và cảnh báo y khoa quá hạn 30p/10p (tblThongBao)
 */
@Entity
@Table(name = "tblThongBao")
public class ThongBao extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblGiayPhepHanhNgheId")
    private GiayPhepHanhNghe giayPhepHanhNghe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblCanhBaoId")
    private CanhBao canhBao;

    @Column(name = "mocNgay", nullable = false)
    private Integer mocNgay;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiNhanId", nullable = false)
    private NhanVien nguoiNhan;

    @Column(name = "thoiGianGui", nullable = false)
    private OffsetDateTime thoiGianGui;

    @Column(name = "daDoc", nullable = false)
    private boolean daDoc;

    @Column(name = "loaiThongBao", nullable = false, length = 30)
    private String loaiThongBao = "GIAY_PHEP";

    @Column(name = "noiDung", columnDefinition = "text")
    private String noiDung;

    public GiayPhepHanhNghe getGiayPhepHanhNghe() { return giayPhepHanhNghe; }
    public void setGiayPhepHanhNghe(GiayPhepHanhNghe giayPhepHanhNghe) { this.giayPhepHanhNghe = giayPhepHanhNghe; }
    public CanhBao getCanhBao() { return canhBao; }
    public void setCanhBao(CanhBao canhBao) { this.canhBao = canhBao; }
    public Integer getMocNgay() { return mocNgay; }
    public void setMocNgay(Integer mocNgay) { this.mocNgay = mocNgay; }
    public NhanVien getNguoiNhan() { return nguoiNhan; }
    public void setNguoiNhan(NhanVien nguoiNhan) { this.nguoiNhan = nguoiNhan; }
    public OffsetDateTime getThoiGianGui() { return thoiGianGui; }
    public void setThoiGianGui(OffsetDateTime thoiGianGui) { this.thoiGianGui = thoiGianGui; }
    public boolean isDaDoc() { return daDoc; }
    public void setDaDoc(boolean daDoc) { this.daDoc = daDoc; }
    public String getLoaiThongBao() { return loaiThongBao; }
    public void setLoaiThongBao(String loaiThongBao) { this.loaiThongBao = loaiThongBao; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
}
