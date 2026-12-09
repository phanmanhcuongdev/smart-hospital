package vn.edu.ptit.smarthms.hr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblKhoaPhong dùng chung giữa HR, SYS và EMR
 */
@Entity
@Table(name = "tblKhoaPhong")
public class KhoaPhong extends CoSoThucThe {

    public enum LoaiKhoa {
        LAM_SANG, CAN_LAM_SANG, HANH_CHINH
    }

    @Column(name = "maKhoa", nullable = false, unique = true, length = 20)
    private String maKhoa;

    @Column(name = "tenKhoa", nullable = false, length = 200)
    private String tenKhoa;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiKhoa", nullable = false, length = 30)
    private LoaiKhoa loaiKhoa;

    @Column(name = "dangHoatDong", nullable = false)
    private boolean dangHoatDong = true;

    public String getMaKhoa() { return maKhoa; }
    public void setMaKhoa(String maKhoa) { this.maKhoa = maKhoa; }
    public String getTenKhoa() { return tenKhoa; }
    public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }
    public LoaiKhoa getLoaiKhoa() { return loaiKhoa; }
    public void setLoaiKhoa(LoaiKhoa loaiKhoa) { this.loaiKhoa = loaiKhoa; }
    public boolean isDangHoatDong() { return dangHoatDong; }
    public void setDangHoatDong(boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }
}
