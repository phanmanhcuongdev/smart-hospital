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
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Ánh xạ tối thiểu bảng tblYeuCauNhapVien phục vụ adapter chuyển thông tin nhập viện EMR -> ADM (UC-EMR-20)
 */
@Entity
@Table(name = "tblYeuCauNhapVien")
public class YeuCauNhapVien extends CoSoThucThe {

    public enum MucDo {
        THUONG, UU_TIEN, CAP_CUU
    }

    public enum TrangThai {
        CHO_TIEP_NHAN, DA_GIU_GIUONG, DA_TIEP_NHAN, DA_HUY
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblKhoaPhongId", nullable = false)
    private KhoaPhong khoaPhong;

    @Enumerated(EnumType.STRING)
    @Column(name = "mucDo", nullable = false, length = 30)
    private MucDo mucDo;

    @Column(name = "chanDoanSoBo", nullable = false, length = 300)
    private String chanDoanSoBo;

    @Column(name = "tblLoaiGiuongId")
    private UUID loaiGiuongId;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "thoiGianChiDinh", nullable = false)
    private OffsetDateTime thoiGianChiDinh;

    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public KhoaPhong getKhoaPhong() { return khoaPhong; }
    public void setKhoaPhong(KhoaPhong khoaPhong) { this.khoaPhong = khoaPhong; }
    public MucDo getMucDo() { return mucDo; }
    public void setMucDo(MucDo mucDo) { this.mucDo = mucDo; }
    public String getChanDoanSoBo() { return chanDoanSoBo; }
    public void setChanDoanSoBo(String chanDoanSoBo) { this.chanDoanSoBo = chanDoanSoBo; }
    public UUID getLoaiGiuongId() { return loaiGiuongId; }
    public void setLoaiGiuongId(UUID loaiGiuongId) { this.loaiGiuongId = loaiGiuongId; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public OffsetDateTime getThoiGianChiDinh() { return thoiGianChiDinh; }
    public void setThoiGianChiDinh(OffsetDateTime thoiGianChiDinh) { this.thoiGianChiDinh = thoiGianChiDinh; }
}
