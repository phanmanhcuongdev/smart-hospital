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
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể biên bản giao ca điều dưỡng theo khoa (tblBienBanGiaoCa, UC-EMR-26)
 */
@Entity
@Table(name = "tblBienBanGiaoCa")
public class BienBanGiaoCa extends CoSoThucThe {

    public enum CaTruc {
        SANG, CHIEU, DEM
    }

    public enum TrangThai {
        NHAP, CHO_NHAN, DA_NHAN
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblKhoaPhongId", nullable = false)
    private KhoaPhong khoaPhong;

    @Enumerated(EnumType.STRING)
    @Column(name = "caTruc", nullable = false, length = 30)
    private CaTruc caTruc;

    @Column(name = "ngay", nullable = false)
    private LocalDate ngay;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiGiaoId", nullable = false)
    private NhanVien nguoiGiao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiNhanId")
    private NhanVien nguoiNhan;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "thoiGianNhan")
    private OffsetDateTime thoiGianNhan;

    public KhoaPhong getKhoaPhong() { return khoaPhong; }
    public void setKhoaPhong(KhoaPhong khoaPhong) { this.khoaPhong = khoaPhong; }
    public CaTruc getCaTruc() { return caTruc; }
    public void setCaTruc(CaTruc caTruc) { this.caTruc = caTruc; }
    public LocalDate getNgay() { return ngay; }
    public void setNgay(LocalDate ngay) { this.ngay = ngay; }
    public NhanVien getNguoiGiao() { return nguoiGiao; }
    public void setNguoiGiao(NhanVien nguoiGiao) { this.nguoiGiao = nguoiGiao; }
    public NhanVien getNguoiNhan() { return nguoiNhan; }
    public void setNguoiNhan(NhanVien nguoiNhan) { this.nguoiNhan = nguoiNhan; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public OffsetDateTime getThoiGianNhan() { return thoiGianNhan; }
    public void setThoiGianNhan(OffsetDateTime thoiGianNhan) { this.thoiGianNhan = thoiGianNhan; }
}
