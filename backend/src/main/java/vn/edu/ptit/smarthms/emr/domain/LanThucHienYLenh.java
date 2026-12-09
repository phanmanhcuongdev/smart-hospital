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
import vn.edu.ptit.smarthms.hr.domain.NhanVien;

import java.time.OffsetDateTime;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể lịch thực hiện y lệnh theo giờ của điều dưỡng (tblLanThucHienYLenh, UC-EMR-21, 23)
 */
@Entity
@Table(name = "tblLanThucHienYLenh")
public class LanThucHienYLenh extends CoSoThucThe {

    public enum KetQua {
        CHUA_LAM, DA_LAM, KHONG_LAM
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblYLenhId", nullable = false)
    private YLenh yLenh;

    @Column(name = "gioDuKien", nullable = false)
    private OffsetDateTime gioDuKien;

    @Column(name = "gioThucHien")
    private OffsetDateTime gioThucHien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiThucHienId")
    private NhanVien nguoiThucHien;

    @Enumerated(EnumType.STRING)
    @Column(name = "ketQua", nullable = false, length = 30)
    private KetQua ketQua;

    @Column(name = "lyDoKhongThucHien", columnDefinition = "text")
    private String lyDoKhongThucHien;

    public YLenh getyLenh() { return yLenh; }
    public void setyLenh(YLenh yLenh) { this.yLenh = yLenh; }
    public OffsetDateTime getGioDuKien() { return gioDuKien; }
    public void setGioDuKien(OffsetDateTime gioDuKien) { this.gioDuKien = gioDuKien; }
    public OffsetDateTime getGioThucHien() { return gioThucHien; }
    public void setGioThucHien(OffsetDateTime gioThucHien) { this.gioThucHien = gioThucHien; }
    public NhanVien getNguoiThucHien() { return nguoiThucHien; }
    public void setNguoiThucHien(NhanVien nguoiThucHien) { this.nguoiThucHien = nguoiThucHien; }
    public KetQua getKetQua() { return ketQua; }
    public void setKetQua(KetQua ketQua) { this.ketQua = ketQua; }
    public String getLyDoKhongThucHien() { return lyDoKhongThucHien; }
    public void setLyDoKhongThucHien(String lyDoKhongThucHien) { this.lyDoKhongThucHien = lyDoKhongThucHien; }
}
