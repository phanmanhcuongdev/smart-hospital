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
 * Mục đích: Thực thể ánh xạ bảng tblQuyetDinhNhanSu phục vụ lưu trữ quyết định nhân sự của HR
 */
@Entity
@Table(name = "tblQuyetDinhNhanSu")
public class QuyetDinhNhanSu extends CoSoThucThe {

    public enum LoaiQuyetDinh {
        TIEP_NHAN, DINH_CHI, CHO_TRO_LAI, NGHI_VIEC, DIEU_CHUYEN
    }

    public enum TrangThai {
        DU_THAO, DA_DUYET, DA_AP_DUNG, DA_THU_HOI
    }

    @Column(name = "soQuyetDinh", nullable = false, unique = true, length = 30)
    private String soQuyetDinh;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNhanVienId", nullable = false)
    private NhanVien nhanVien;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiQuyetDinh", nullable = false, length = 30)
    private LoaiQuyetDinh loaiQuyetDinh;

    @Column(name = "ngayHieuLuc", nullable = false)
    private LocalDate ngayHieuLuc;

    @Column(name = "lyDo", nullable = false)
    private String lyDo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khoaMoiId")
    private KhoaPhong khoaMoi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "viTriMoiId")
    private ViTriViecLam viTriMoi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiSoanId", nullable = false)
    private NhanVien nguoiSoan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiDuyetId")
    private NhanVien nguoiDuyet;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "lyDoThuHoi")
    private String lyDoThuHoi;

    @Column(name = "daApDung", nullable = false)
    private boolean daApDung = false;

    public String getSoQuyetDinh() { return soQuyetDinh; }
    public void setSoQuyetDinh(String soQuyetDinh) { this.soQuyetDinh = soQuyetDinh; }
    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public LoaiQuyetDinh getLoaiQuyetDinh() { return loaiQuyetDinh; }
    public void setLoaiQuyetDinh(LoaiQuyetDinh loaiQuyetDinh) { this.loaiQuyetDinh = loaiQuyetDinh; }
    public LocalDate getNgayHieuLuc() { return ngayHieuLuc; }
    public void setNgayHieuLuc(LocalDate ngayHieuLuc) { this.ngayHieuLuc = ngayHieuLuc; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public KhoaPhong getKhoaMoi() { return khoaMoi; }
    public void setKhoaMoi(KhoaPhong khoaMoi) { this.khoaMoi = khoaMoi; }
    public ViTriViecLam getViTriMoi() { return viTriMoi; }
    public void setViTriMoi(ViTriViecLam viTriMoi) { this.viTriMoi = viTriMoi; }
    public NhanVien getNguoiSoan() { return nguoiSoan; }
    public void setNguoiSoan(NhanVien nguoiSoan) { this.nguoiSoan = nguoiSoan; }
    public NhanVien getNguoiDuyet() { return nguoiDuyet; }
    public void setNguoiDuyet(NhanVien nguoiDuyet) { this.nguoiDuyet = nguoiDuyet; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public String getLyDoThuHoi() { return lyDoThuHoi; }
    public void setLyDoThuHoi(String lyDoThuHoi) { this.lyDoThuHoi = lyDoThuHoi; }
    public boolean isDaApDung() { return daApDung; }
    public void setDaApDung(boolean daApDung) { this.daApDung = daApDung; }
}
