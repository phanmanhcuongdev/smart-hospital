package vn.edu.ptit.smarthms.sys.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblThamSo quản lý cấu hình mềm của hệ thống (UC-SYS-15)
 */
@Entity
@Table(name = "tblThamSo")
public class ThamSo extends CoSoThucThe {

    @Column(name = "ten", nullable = false, unique = true, length = 100)
    private String ten;

    @Column(name = "giaTri", nullable = false, length = 200)
    private String giaTri;

    @Column(name = "gioiHan", length = 200)
    private String gioiHan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiSuaId")
    private NhanVien nguoiCapNhatThamSo;

    @Column(name = "thoiGianSua")
    private OffsetDateTime thoiGianSua;

    @Column(name = "lyDoSua")
    private String lyDoSua;

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public String getGiaTri() { return giaTri; }
    public void setGiaTri(String giaTri) { this.giaTri = giaTri; }
    public String getGioiHan() { return gioiHan; }
    public void setGioiHan(String gioiHan) { this.gioiHan = gioiHan; }
    public NhanVien getNguoiCapNhatThamSo() { return nguoiCapNhatThamSo; }
    public void setNguoiCapNhatThamSo(NhanVien nguoiCapNhatThamSo) { this.nguoiCapNhatThamSo = nguoiCapNhatThamSo; }
    public OffsetDateTime getThoiGianSua() { return thoiGianSua; }
    public void setThoiGianSua(OffsetDateTime thoiGianSua) { this.thoiGianSua = thoiGianSua; }
    public String getLyDoSua() { return lyDoSua; }
    public void setLyDoSua(String lyDoSua) { this.lyDoSua = lyDoSua; }
}
