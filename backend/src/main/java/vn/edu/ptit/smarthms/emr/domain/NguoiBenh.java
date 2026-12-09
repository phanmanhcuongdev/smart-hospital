package vn.edu.ptit.smarthms.emr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Ánh xạ tối thiểu bảng tblNguoiBenh phục vụ tra cứu đọc của module EMR (NOI-PAT-EMR-01)
 */
@Entity
@Table(name = "tblNguoiBenh")
public class NguoiBenh extends CoSoThucThe {

    public enum GioiTinh {
        NAM, NU
    }

    public enum TrangThai {
        HOAT_DONG, DA_GOP, DA_TU_VONG
    }

    @Column(name = "maNguoiBenh", nullable = false, unique = true, length = 20)
    private String maNguoiBenh;

    @Column(name = "hoTen", nullable = false, length = 200)
    private String hoTen;

    @Column(name = "ngaySinh", nullable = false)
    private LocalDate ngaySinh;

    @Enumerated(EnumType.STRING)
    @Column(name = "gioiTinh", nullable = false, length = 30)
    private GioiTinh gioiTinh;

    @Column(name = "soDinhDanh", unique = true, length = 12)
    private String soDinhDanh;

    @Column(name = "diaChi", nullable = false, length = 300)
    private String diaChi;

    @Column(name = "soDienThoai", nullable = false, length = 15)
    private String soDienThoai;

    @Column(name = "ngheNghiep", length = 100)
    private String ngheNghiep;

    @Column(name = "danToc", length = 50)
    private String danToc;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "hoSoGiuLaiId")
    private UUID hoSoGiuLaiId;

    public String getMaNguoiBenh() { return maNguoiBenh; }
    public String getHoTen() { return hoTen; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public GioiTinh getGioiTinh() { return gioiTinh; }
    public String getSoDinhDanh() { return soDinhDanh; }
    public String getDiaChi() { return diaChi; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getNgheNghiep() { return ngheNghiep; }
    public String getDanToc() { return danToc; }
    public TrangThai getTrangThai() { return trangThai; }
    public UUID getHoSoGiuLaiId() { return hoSoGiuLaiId; }
}
