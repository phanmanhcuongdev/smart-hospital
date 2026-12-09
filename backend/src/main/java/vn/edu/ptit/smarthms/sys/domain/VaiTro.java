package vn.edu.ptit.smarthms.sys.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblVaiTro quản lý danh mục vai trò RBAC
 */
@Entity
@Table(name = "tblVaiTro")
public class VaiTro extends CoSoThucThe {

    @Column(name = "maVaiTro", nullable = false, unique = true, length = 30)
    private String maVaiTro;

    @Column(name = "tenVaiTro", nullable = false, length = 100)
    private String tenVaiTro;

    @Column(name = "module", length = 10)
    private String module;

    @Column(name = "dangDung", nullable = false)
    private boolean dangDung = true;

    public String getMaVaiTro() { return maVaiTro; }
    public void setMaVaiTro(String maVaiTro) { this.maVaiTro = maVaiTro; }
    public String getTenVaiTro() { return tenVaiTro; }
    public void setTenVaiTro(String tenVaiTro) { this.tenVaiTro = tenVaiTro; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public boolean isDangDung() { return dangDung; }
    public void setDangDung(boolean dangDung) { this.dangDung = dangDung; }
}
