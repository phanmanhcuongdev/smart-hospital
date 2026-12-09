package vn.edu.ptit.smarthms.hr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblLichSuTrangThai theo dõi lịch sử thay đổi trạng thái làm việc của nhân viên
 */
@Entity
@Table(name = "tblLichSuTrangThai")
public class LichSuTrangThai extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNhanVienId", nullable = false)
    private NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tblQuyetDinhNhanSuId")
    private QuyetDinhNhanSu quyetDinhNhanSu;

    @Column(name = "trangThaiCu", nullable = false, length = 30)
    private String trangThaiCu;

    @Column(name = "trangThaiMoi", nullable = false, length = 30)
    private String trangThaiMoi;

    @Column(name = "thoiDiem", nullable = false)
    private OffsetDateTime thoiDiem;

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public QuyetDinhNhanSu getQuyetDinhNhanSu() { return quyetDinhNhanSu; }
    public void setQuyetDinhNhanSu(QuyetDinhNhanSu quyetDinhNhanSu) { this.quyetDinhNhanSu = quyetDinhNhanSu; }
    public String getTrangThaiCu() { return trangThaiCu; }
    public void setTrangThaiCu(String trangThaiCu) { this.trangThaiCu = trangThaiCu; }
    public String getTrangThaiMoi() { return trangThaiMoi; }
    public void setTrangThaiMoi(String trangThaiMoi) { this.trangThaiMoi = trangThaiMoi; }
    public OffsetDateTime getThoiDiem() { return thoiDiem; }
    public void setThoiDiem(OffsetDateTime thoiDiem) { this.thoiDiem = thoiDiem; }
}
