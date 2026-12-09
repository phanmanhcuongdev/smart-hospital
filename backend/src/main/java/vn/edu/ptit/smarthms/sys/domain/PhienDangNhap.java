package vn.edu.ptit.smarthms.sys.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblPhienDangNhap quản lý phiên làm việc và hủy phiên tức thời
 */
@Entity
@Table(name = "tblPhienDangNhap")
public class PhienDangNhap extends CoSoThucThe {

    public enum TrangThai {
        DANG_MO, DA_DANG_XUAT, HET_HAN, BI_HUY
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblTaiKhoanId", nullable = false)
    private TaiKhoan taiKhoan;

    @Column(name = "maPhien", nullable = false, unique = true, length = 100)
    private String maPhien;

    @Column(name = "batDau", nullable = false)
    private OffsetDateTime batDau;

    @Column(name = "hetHan", nullable = false)
    private OffsetDateTime hetHan;

    @Column(name = "mayTram", length = 100)
    private String mayTram;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai = TrangThai.DANG_MO;

    public TaiKhoan getTaiKhoan() { return taiKhoan; }
    public void setTaiKhoan(TaiKhoan taiKhoan) { this.taiKhoan = taiKhoan; }
    public String getMaPhien() { return maPhien; }
    public void setMaPhien(String maPhien) { this.maPhien = maPhien; }
    public OffsetDateTime getBatDau() { return batDau; }
    public void setBatDau(OffsetDateTime batDau) { this.batDau = batDau; }
    public OffsetDateTime getHetHan() { return hetHan; }
    public void setHetHan(OffsetDateTime hetHan) { this.hetHan = hetHan; }
    public String getMayTram() { return mayTram; }
    public void setMayTram(String mayTram) { this.mayTram = mayTram; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
}
