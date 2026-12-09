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
 * Mục đích: Thực thể cảnh báo y khoa (CLS nguy kịch hạn 30 phút và sinh hiệu bất thường hạn 10 phút) - tblCanhBao, UC-EMR-15, 25
 */
@Entity
@Table(name = "tblCanhBao")
public class CanhBao extends CoSoThucThe {

    public enum LoaiCanhBao {
        KET_QUA, SINH_HIEU
    }

    public enum MucDo {
        CAO, NGUY_KICH
    }

    public enum TrangThai {
        CHO_XAC_NHAN, DA_XAC_NHAN, QUA_HAN
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiCanhBao", nullable = false, length = 30)
    private LoaiCanhBao loaiCanhBao;

    @Enumerated(EnumType.STRING)
    @Column(name = "mucDo", nullable = false, length = 30)
    private MucDo mucDo;

    @Column(name = "chiSoVuotNguong", nullable = false, length = 100)
    private String chiSoVuotNguong;

    @Column(name = "thoiGianPhat", nullable = false)
    private OffsetDateTime thoiGianPhat;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiXacNhanId")
    private NhanVien nguoiXacNhan;

    @Column(name = "cachXuLy", columnDefinition = "text")
    private String cachXuLy;

    @Column(name = "thoiGianXacNhan")
    private OffsetDateTime thoiGianXacNhan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblKetQuaCLSId")
    private KetQuaCLS ketQuaCLS;

    @Column(name = "nguongNguyKich", length = 100)
    private String nguongNguyKich;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblSinhHieuId")
    private SinhHieu sinhHieu;

    @Column(name = "nguongCanhBao", length = 100)
    private String nguongCanhBao;

    @Column(name = "canBacSi")
    private Boolean canBacSi;

    @Column(name = "thoiGianQuaHan")
    private OffsetDateTime thoiGianQuaHan;

    @Column(name = "daGuiThongBaoQuaHan", nullable = false)
    private boolean daGuiThongBaoQuaHan;

    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public LoaiCanhBao getLoaiCanhBao() { return loaiCanhBao; }
    public void setLoaiCanhBao(LoaiCanhBao loaiCanhBao) { this.loaiCanhBao = loaiCanhBao; }
    public MucDo getMucDo() { return mucDo; }
    public void setMucDo(MucDo mucDo) { this.mucDo = mucDo; }
    public String getChiSoVuotNguong() { return chiSoVuotNguong; }
    public void setChiSoVuotNguong(String chiSoVuotNguong) { this.chiSoVuotNguong = chiSoVuotNguong; }
    public OffsetDateTime getThoiGianPhat() { return thoiGianPhat; }
    public void setThoiGianPhat(OffsetDateTime thoiGianPhat) { this.thoiGianPhat = thoiGianPhat; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public NhanVien getNguoiXacNhan() { return nguoiXacNhan; }
    public void setNguoiXacNhan(NhanVien nguoiXacNhan) { this.nguoiXacNhan = nguoiXacNhan; }
    public String getCachXuLy() { return cachXuLy; }
    public void setCachXuLy(String cachXuLy) { this.cachXuLy = cachXuLy; }
    public OffsetDateTime getThoiGianXacNhan() { return thoiGianXacNhan; }
    public void setThoiGianXacNhan(OffsetDateTime thoiGianXacNhan) { this.thoiGianXacNhan = thoiGianXacNhan; }
    public KetQuaCLS getKetQuaCLS() { return ketQuaCLS; }
    public void setKetQuaCLS(KetQuaCLS ketQuaCLS) { this.ketQuaCLS = ketQuaCLS; }
    public String getNguongNguyKich() { return nguongNguyKich; }
    public void setNguongNguyKich(String nguongNguyKich) { this.nguongNguyKich = nguongNguyKich; }
    public SinhHieu getSinhHieu() { return sinhHieu; }
    public void setSinhHieu(SinhHieu sinhHieu) { this.sinhHieu = sinhHieu; }
    public String getNguongCanhBao() { return nguongCanhBao; }
    public void setNguongCanhBao(String nguongCanhBao) { this.nguongCanhBao = nguongCanhBao; }
    public Boolean getCanBacSi() { return canBacSi; }
    public void setCanBacSi(Boolean canBacSi) { this.canBacSi = canBacSi; }
    public OffsetDateTime getThoiGianQuaHan() { return thoiGianQuaHan; }
    public void setThoiGianQuaHan(OffsetDateTime thoiGianQuaHan) { this.thoiGianQuaHan = thoiGianQuaHan; }
    public boolean isDaGuiThongBaoQuaHan() { return daGuiThongBaoQuaHan; }
    public void setDaGuiThongBaoQuaHan(boolean daGuiThongBaoQuaHan) { this.daGuiThongBaoQuaHan = daGuiThongBaoQuaHan; }
}
