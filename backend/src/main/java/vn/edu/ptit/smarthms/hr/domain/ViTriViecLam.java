package vn.edu.ptit.smarthms.hr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblViTriViecLam phục vụ quản lý vị trí và vai trò mặc định nhân viên
 */
@Entity
@Table(name = "tblViTriViecLam")
public class ViTriViecLam extends CoSoThucThe {

    @Column(name = "maViTri", nullable = false, unique = true, length = 20)
    private String maViTri;

    @Column(name = "tenViTri", nullable = false, length = 200)
    private String tenViTri;

    @Column(name = "canGiayPhep", nullable = false)
    private boolean canGiayPhep;

    @Column(name = "vaiTroMacDinh", length = 50)
    private String vaiTroMacDinh;

    @Column(name = "dangDung", nullable = false)
    private boolean dangDung = true;

    public String getMaViTri() { return maViTri; }
    public void setMaViTri(String maViTri) { this.maViTri = maViTri; }
    public String getTenViTri() { return tenViTri; }
    public void setTenViTri(String tenViTri) { this.tenViTri = tenViTri; }
    public boolean isCanGiayPhep() { return canGiayPhep; }
    public void setCanGiayPhep(boolean canGiayPhep) { this.canGiayPhep = canGiayPhep; }
    public String getVaiTroMacDinh() { return vaiTroMacDinh; }
    public void setVaiTroMacDinh(String vaiTroMacDinh) { this.vaiTroMacDinh = vaiTroMacDinh; }
    public boolean isDangDung() { return dangDung; }
    public void setDangDung(boolean dangDung) { this.dangDung = dangDung; }
}
