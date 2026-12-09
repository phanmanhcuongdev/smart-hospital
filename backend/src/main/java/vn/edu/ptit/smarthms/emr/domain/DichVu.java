package vn.edu.ptit.smarthms.emr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Ánh xạ tối thiểu bảng tblDichVu phục vụ chỉ định cận lâm sàng trong EMR (UC-EMR-10)
 */
@Entity
@Table(name = "tblDichVu")
public class DichVu extends CoSoThucThe {

    public enum NhomDichVu {
        KHAM, XET_NGHIEM, CHAN_DOAN_HINH_ANH, THU_THUAT, PHAU_THUAT, GIUONG, KHAC
    }

    @Column(name = "maDichVu", nullable = false, unique = true, length = 20)
    private String maDichVu;

    @Column(name = "tenDichVu", nullable = false, length = 300)
    private String tenDichVu;

    @Enumerated(EnumType.STRING)
    @Column(name = "nhomDichVu", nullable = false, length = 30)
    private NhomDichVu nhomDichVu;

    @Column(name = "thuocDanhMucBHYT", nullable = false)
    private boolean thuocDanhMucBHYT;

    @Column(name = "dangDung", nullable = false)
    private boolean dangDung;

    public String getMaDichVu() { return maDichVu; }
    public String getTenDichVu() { return tenDichVu; }
    public NhomDichVu getNhomDichVu() { return nhomDichVu; }
    public boolean isThuocDanhMucBHYT() { return thuocDanhMucBHYT; }
    public boolean isDangDung() { return dangDung; }
}
