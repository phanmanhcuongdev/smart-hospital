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
 * Mục đích: Thực thể ánh xạ bảng tblRaSoatQuyen lưu kết quả rà soát quyền định kỳ (UC-SYS-20)
 */
@Entity
@Table(name = "tblRaSoatQuyen")
public class RaSoatQuyen extends CoSoThucThe {

    @Column(name = "ky", nullable = false, length = 20)
    private String ky;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiRaSoatId", nullable = false)
    private NhanVien nguoiRaSoat;

    @Column(name = "ketQua")
    private String ketQua;

    @Column(name = "thoiGian", nullable = false)
    private OffsetDateTime thoiGian;

    public String getKy() { return ky; }
    public void setKy(String ky) { this.ky = ky; }
    public NhanVien getNguoiRaSoat() { return nguoiRaSoat; }
    public void setNguoiRaSoat(NhanVien nguoiRaSoat) { this.nguoiRaSoat = nguoiRaSoat; }
    public String getKetQua() { return ketQua; }
    public void setKetQua(String ketQua) { this.ketQua = ketQua; }
    public OffsetDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(OffsetDateTime thoiGian) { this.thoiGian = thoiGian; }
}
