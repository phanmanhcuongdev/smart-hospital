package vn.edu.ptit.smarthms.hr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblQuaTrinhCongTac lưu quá trình công tác theo khoa và vị trí của nhân viên
 */
@Entity
@Table(name = "tblQuaTrinhCongTac")
public class QuaTrinhCongTac extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNhanVienId", nullable = false)
    private NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblKhoaPhongId", nullable = false)
    private KhoaPhong khoaPhong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblViTriViecLamId", nullable = false)
    private ViTriViecLam viTriViecLam;

    @Column(name = "tuNgay", nullable = false)
    private LocalDate tuNgay;

    @Column(name = "denNgay")
    private LocalDate denNgay;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblQuyetDinhNhanSuId")
    private QuyetDinhNhanSu quyetDinhNhanSu;

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public KhoaPhong getKhoaPhong() { return khoaPhong; }
    public void setKhoaPhong(KhoaPhong khoaPhong) { this.khoaPhong = khoaPhong; }
    public ViTriViecLam getViTriViecLam() { return viTriViecLam; }
    public void setViTriViecLam(ViTriViecLam viTriViecLam) { this.viTriViecLam = viTriViecLam; }
    public LocalDate getTuNgay() { return tuNgay; }
    public void setTuNgay(LocalDate tuNgay) { this.tuNgay = tuNgay; }
    public LocalDate getDenNgay() { return denNgay; }
    public void setDenNgay(LocalDate denNgay) { this.denNgay = denNgay; }
    public QuyetDinhNhanSu getQuyetDinhNhanSu() { return quyetDinhNhanSu; }
    public void setQuyetDinhNhanSu(QuyetDinhNhanSu quyetDinhNhanSu) { this.quyetDinhNhanSu = quyetDinhNhanSu; }
}
