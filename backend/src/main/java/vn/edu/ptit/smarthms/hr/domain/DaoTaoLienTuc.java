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
 * Mục đích: Thực thể ánh xạ bảng tblDaoTaoLienTuc lưu chứng chỉ và số tiết CME của nhân viên (UC-HR-13)
 */
@Entity
@Table(name = "tblDaoTaoLienTuc")
public class DaoTaoLienTuc extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNhanVienId", nullable = false)
    private NhanVien nhanVien;

    @Column(name = "tenKhoaHoc", nullable = false, length = 300)
    private String tenKhoaHoc;

    @Column(name = "donViToChuc", length = 200)
    private String donViToChuc;

    @Column(name = "tuNgay", nullable = false)
    private LocalDate tuNgay;

    @Column(name = "denNgay")
    private LocalDate denNgay;

    @Column(name = "soTiet", nullable = false)
    private Integer soTiet;

    @Column(name = "soChungChi", length = 50)
    private String soChungChi;

    @Column(name = "fileScan", length = 500)
    private String fileScan;

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public String getTenKhoaHoc() { return tenKhoaHoc; }
    public void setTenKhoaHoc(String tenKhoaHoc) { this.tenKhoaHoc = tenKhoaHoc; }
    public String getDonViToChuc() { return donViToChuc; }
    public void setDonViToChuc(String donViToChuc) { this.donViToChuc = donViToChuc; }
    public LocalDate getTuNgay() { return tuNgay; }
    public void setTuNgay(LocalDate tuNgay) { this.tuNgay = tuNgay; }
    public LocalDate getDenNgay() { return denNgay; }
    public void setDenNgay(LocalDate denNgay) { this.denNgay = denNgay; }
    public Integer getSoTiet() { return soTiet; }
    public void setSoTiet(Integer soTiet) { this.soTiet = soTiet; }
    public String getSoChungChi() { return soChungChi; }
    public void setSoChungChi(String soChungChi) { this.soChungChi = soChungChi; }
    public String getFileScan() { return fileScan; }
    public void setFileScan(String fileScan) { this.fileScan = fileScan; }
}
