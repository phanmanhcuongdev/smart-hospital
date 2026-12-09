package vn.edu.ptit.smarthms.emr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Ánh xạ bảng danh mục ICD-10 (tblDanhMucICD10) phục vụ chẩn đoán và gợi ý mã ICD-10 (UC-EMR-07, 36)
 */
@Entity
@Table(name = "tblDanhMucICD10")
public class DanhMucICD10 extends CoSoThucThe {

    @Column(name = "maICD", nullable = false, unique = true, length = 10)
    private String maICD;

    @Column(name = "tenBenh", nullable = false, length = 300)
    private String tenBenh;

    @Column(name = "chuong", length = 100)
    private String chuong;

    @Column(name = "dangDung", nullable = false)
    private boolean dangDung;

    public String getMaICD() { return maICD; }
    public String getTenBenh() { return tenBenh; }
    public String getChuong() { return chuong; }
    public boolean isDangDung() { return dangDung; }
}
