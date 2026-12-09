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

import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể chỉ định cận lâm sàng (tblChiDinhCLS, UC-EMR-10..12)
 */
@Entity
@Table(name = "tblChiDinhCLS")
public class ChiDinhCLS extends CoSoThucThe {

    public enum LoaiChiDinh {
        XET_NGHIEM, CHAN_DOAN_HINH_ANH, THAM_DO_CHUC_NANG
    }

    public enum TrangThai {
        NHAP, DA_GUI, DA_NHAN, DANG_THUC_HIEN, HOAN_THANH, DA_HUY
    }

    @Column(name = "maChiDinh", nullable = false, unique = true, length = 20)
    private String maChiDinh;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblDichVuId", nullable = false)
    private DichVu dichVu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "khoaThucHienId", nullable = false)
    private KhoaPhong khoaThucHien;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiChiDinh", nullable = false, length = 30)
    private LoaiChiDinh loaiChiDinh;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "lyDoHuy", columnDefinition = "text")
    private String lyDoHuy;

    @Column(name = "thoiGianGui")
    private OffsetDateTime thoiGianGui;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bacSiChiDinhId", nullable = false)
    private NhanVien bacSiChiDinh;

    @Column(name = "trangThaiLienThong", length = 40)
    private String trangThaiLienThong;

    public String getMaChiDinh() { return maChiDinh; }
    public void setMaChiDinh(String maChiDinh) { this.maChiDinh = maChiDinh; }
    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public DichVu getDichVu() { return dichVu; }
    public void setDichVu(DichVu dichVu) { this.dichVu = dichVu; }
    public KhoaPhong getKhoaThucHien() { return khoaThucHien; }
    public void setKhoaThucHien(KhoaPhong khoaThucHien) { this.khoaThucHien = khoaThucHien; }
    public LoaiChiDinh getLoaiChiDinh() { return loaiChiDinh; }
    public void setLoaiChiDinh(LoaiChiDinh loaiChiDinh) { this.loaiChiDinh = loaiChiDinh; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public String getLyDoHuy() { return lyDoHuy; }
    public void setLyDoHuy(String lyDoHuy) { this.lyDoHuy = lyDoHuy; }
    public OffsetDateTime getThoiGianGui() { return thoiGianGui; }
    public void setThoiGianGui(OffsetDateTime thoiGianGui) { this.thoiGianGui = thoiGianGui; }
    public NhanVien getBacSiChiDinh() { return bacSiChiDinh; }
    public void setBacSiChiDinh(NhanVien bacSiChiDinh) { this.bacSiChiDinh = bacSiChiDinh; }
    public String getTrangThaiLienThong() { return trangThaiLienThong; }
    public void setTrangThaiLienThong(String trangThaiLienThong) { this.trangThaiLienThong = trangThaiLienThong; }
}
