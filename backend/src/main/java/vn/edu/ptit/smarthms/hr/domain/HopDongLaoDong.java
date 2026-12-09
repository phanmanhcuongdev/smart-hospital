package vn.edu.ptit.smarthms.hr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblHopDongLaoDong phục vụ lưu, gia hạn và chấm dứt hợp đồng (UC-HR-06)
 */
@Entity
@Table(name = "tblHopDongLaoDong")
public class HopDongLaoDong extends CoSoThucThe {

    public enum LoaiHopDong {
        XAC_DINH_THOI_HAN, KHONG_XAC_DINH_THOI_HAN
    }

    public enum TrangThai {
        HIEU_LUC, HET_HAN, CHAM_DUT
    }

    @Column(name = "soHopDong", nullable = false, unique = true, length = 30)
    private String soHopDong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNhanVienId", nullable = false)
    private NhanVien nhanVien;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiHopDong", nullable = false, length = 30)
    private LoaiHopDong loaiHopDong;

    @Column(name = "ngayKy", nullable = false)
    private LocalDate ngayKy;

    @Column(name = "tuNgay", nullable = false)
    private LocalDate tuNgay;

    @Column(name = "denNgay")
    private LocalDate denNgay;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai = TrangThai.HIEU_LUC;

    @Column(name = "lyDoChamDut")
    private String lyDoChamDut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hopDongGocId")
    private HopDongLaoDong hopDongGoc;

    @Column(name = "fileScan", length = 500)
    private String fileScan;

    public String getSoHopDong() { return soHopDong; }
    public void setSoHopDong(String soHopDong) { this.soHopDong = soHopDong; }
    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public LoaiHopDong getLoaiHopDong() { return loaiHopDong; }
    public void setLoaiHopDong(LoaiHopDong loaiHopDong) { this.loaiHopDong = loaiHopDong; }
    public LocalDate getNgayKy() { return ngayKy; }
    public void setNgayKy(LocalDate ngayKy) { this.ngayKy = ngayKy; }
    public LocalDate getTuNgay() { return tuNgay; }
    public void setTuNgay(LocalDate tuNgay) { this.tuNgay = tuNgay; }
    public LocalDate getDenNgay() { return denNgay; }
    public void setDenNgay(LocalDate denNgay) { this.denNgay = denNgay; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public String getLyDoChamDut() { return lyDoChamDut; }
    public void setLyDoChamDut(String lyDoChamDut) { this.lyDoChamDut = lyDoChamDut; }
    public HopDongLaoDong getHopDongGoc() { return hopDongGoc; }
    public void setHopDongGoc(HopDongLaoDong hopDongGoc) { this.hopDongGoc = hopDongGoc; }
    public String getFileScan() { return fileScan; }
    public void setFileScan(String fileScan) { this.fileScan = fileScan; }
}
