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
 * Mục đích: Thực thể ánh xạ bảng tblKhenThuongKyLuat lưu quyết định khen thưởng và kỷ luật nhân viên (UC-HR-17)
 */
@Entity
@Table(name = "tblKhenThuongKyLuat")
public class KhenThuongKyLuat extends CoSoThucThe {

    public enum Loai {
        KHEN_THUONG, KY_LUAT
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNhanVienId", nullable = false)
    private NhanVien nhanVien;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai", nullable = false, length = 30)
    private Loai loai;

    @Column(name = "hinhThuc", nullable = false, length = 100)
    private String hinhThuc;

    @Column(name = "soQuyetDinh", nullable = false, length = 30)
    private String soQuyetDinh;

    @Column(name = "ngayQuyetDinh", nullable = false)
    private LocalDate ngayQuyetDinh;

    @Column(name = "lyDo", nullable = false)
    private String lyDo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiKyId")
    private NhanVien nguoiKy;

    @Column(name = "fileScan", length = 500)
    private String fileScan;

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public Loai getLoai() { return loai; }
    public void setLoai(Loai loai) { this.loai = loai; }
    public String getHinhThuc() { return hinhThuc; }
    public void setHinhThuc(String hinhThuc) { this.hinhThuc = hinhThuc; }
    public String getSoQuyetDinh() { return soQuyetDinh; }
    public void setSoQuyetDinh(String soQuyetDinh) { this.soQuyetDinh = soQuyetDinh; }
    public LocalDate getNgayQuyetDinh() { return ngayQuyetDinh; }
    public void setNgayQuyetDinh(LocalDate ngayQuyetDinh) { this.ngayQuyetDinh = ngayQuyetDinh; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public NhanVien getNguoiKy() { return nguoiKy; }
    public void setNguoiKy(NhanVien nguoiKy) { this.nguoiKy = nguoiKy; }
    public String getFileScan() { return fileScan; }
    public void setFileScan(String fileScan) { this.fileScan = fileScan; }
}
