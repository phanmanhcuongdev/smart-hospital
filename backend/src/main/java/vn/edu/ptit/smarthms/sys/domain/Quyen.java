package vn.edu.ptit.smarthms.sys.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblQuyen chứa mã quyền gắn từng use case
 */
@Entity
@Table(name = "tblQuyen")
public class Quyen extends CoSoThucThe {

    @Column(name = "maQuyen", nullable = false, unique = true, length = 20)
    private String maQuyen;

    @Column(name = "tenQuyen", nullable = false, length = 200)
    private String tenQuyen;

    @Column(name = "module", nullable = false, length = 10)
    private String module;

    @Column(name = "nhayCam", nullable = false)
    private boolean nhayCam;

    public String getMaQuyen() { return maQuyen; }
    public void setMaQuyen(String maQuyen) { this.maQuyen = maQuyen; }
    public String getTenQuyen() { return tenQuyen; }
    public void setTenQuyen(String tenQuyen) { this.tenQuyen = tenQuyen; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public boolean isNhayCam() { return nhayCam; }
    public void setNhayCam(boolean nhayCam) { this.nhayCam = nhayCam; }
}
