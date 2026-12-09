package vn.edu.ptit.smarthms.emr.domain;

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
import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Ánh xạ tối thiểu bảng tblTheBHYT phục vụ tra cứu thẻ BHYT khi mở lượt khám EMR (NOI-PAT-EMR-01)
 */
@Entity
@Table(name = "tblTheBHYT")
public class TheBHYT extends CoSoThucThe {

    public enum TrangThai {
        DANG_DUNG, HET_HAN, DA_THAY
    }

    @Column(name = "maThe", nullable = false, length = 15)
    private String maThe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNguoiBenhId", nullable = false)
    private NguoiBenh nguoiBenh;

    @Column(name = "noiDangKyBanDau", nullable = false, length = 10)
    private String noiDangKyBanDau;

    @Column(name = "mucHuong", nullable = false)
    private int mucHuong;

    @Column(name = "tuNgay", nullable = false)
    private LocalDate tuNgay;

    @Column(name = "denNgay")
    private LocalDate denNgay;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @Column(name = "ketQuaTraCuu", length = 30)
    private String ketQuaTraCuu;

    @Column(name = "thoiGianTraCuu")
    private OffsetDateTime thoiGianTraCuu;

    public String getMaThe() { return maThe; }
    public NguoiBenh getNguoiBenh() { return nguoiBenh; }
    public String getNoiDangKyBanDau() { return noiDangKyBanDau; }
    public int getMucHuong() { return mucHuong; }
    public LocalDate getTuNgay() { return tuNgay; }
    public LocalDate getDenNgay() { return denNgay; }
    public TrangThai getTrangThai() { return trangThai; }
    public String getKetQuaTraCuu() { return ketQuaTraCuu; }
    public OffsetDateTime getThoiGianTraCuu() { return thoiGianTraCuu; }
}
