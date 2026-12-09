package vn.edu.ptit.smarthms.emr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Ánh xạ tối thiểu danh mục thuốc (tblThuoc) và dịch vụ kỹ thuật (tblDichVu) cho kê đơn và chỉ định CLS EMR
 */
@Entity
@Table(name = "tblThuoc")
public class Thuoc extends CoSoThucThe {

    public enum NhomKiemSoat {
        THONG_THUONG, GAY_NGHIEN, HUONG_THAN, TIEN_CHAT
    }

    @Column(name = "maThuoc", nullable = false, unique = true, length = 20)
    private String maThuoc;

    @Column(name = "hoatChat", nullable = false, length = 200)
    private String hoatChat;

    @Column(name = "maHoatChat", length = 20)
    private String maHoatChat;

    @Column(name = "tenThuongMai", nullable = false, length = 200)
    private String tenThuongMai;

    @Column(name = "hamLuong", nullable = false, length = 50)
    private String hamLuong;

    @Column(name = "donViTinh", nullable = false, length = 30)
    private String donViTinh;

    @Column(name = "duongDung", nullable = false, length = 50)
    private String duongDung;

    @Enumerated(EnumType.STRING)
    @Column(name = "nhomKiemSoat", nullable = false, length = 30)
    private NhomKiemSoat nhomKiemSoat;

    @Column(name = "dangDung", nullable = false)
    private boolean dangDung;

    public String getMaThuoc() { return maThuoc; }
    public String getHoatChat() { return hoatChat; }
    public String getMaHoatChat() { return maHoatChat; }
    public String getTenThuongMai() { return tenThuongMai; }
    public String getHamLuong() { return hamLuong; }
    public String getDonViTinh() { return donViTinh; }
    public String getDuongDung() { return duongDung; }
    public NhomKiemSoat getNhomKiemSoat() { return nhomKiemSoat; }
    public boolean isDangDung() { return dangDung; }
}
