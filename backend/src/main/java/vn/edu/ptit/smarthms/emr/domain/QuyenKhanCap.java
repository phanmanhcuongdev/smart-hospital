package vn.edu.ptit.smarthms.emr.domain;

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
 * Mục đích: Thực thể quyền mở hồ sơ khẩn cấp tạm thời 4 giờ phạm vi T (tblQuyenKhanCap, UC-EMR-34, DEV-004)
 */
@Entity
@Table(name = "tblQuyenKhanCap")
public class QuyenKhanCap extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblLuotKhamId", nullable = false)
    private LuotKham luotKham;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bacSiId", nullable = false)
    private NhanVien bacSi;

    @Column(name = "lyDo", nullable = false, columnDefinition = "text")
    private String lyDo;

    @Column(name = "thoiGianCap", nullable = false)
    private OffsetDateTime thoiGianCap;

    @Column(name = "thoiGianHetHan", nullable = false)
    private OffsetDateTime thoiGianHetHan;

    @Column(name = "daHauKiem", nullable = false)
    private boolean daHauKiem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiHauKiemId")
    private NhanVien nguoiHauKiem;

    public LuotKham getLuotKham() { return luotKham; }
    public void setLuotKham(LuotKham luotKham) { this.luotKham = luotKham; }
    public NhanVien getBacSi() { return bacSi; }
    public void setBacSi(NhanVien bacSi) { this.bacSi = bacSi; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public OffsetDateTime getThoiGianCap() { return thoiGianCap; }
    public void setThoiGianCap(OffsetDateTime thoiGianCap) { this.thoiGianCap = thoiGianCap; }
    public OffsetDateTime getThoiGianHetHan() { return thoiGianHetHan; }
    public void setThoiGianHetHan(OffsetDateTime thoiGianHetHan) { this.thoiGianHetHan = thoiGianHetHan; }
    public boolean isDaHauKiem() { return daHauKiem; }
    public void setDaHauKiem(boolean daHauKiem) { this.daHauKiem = daHauKiem; }
    public NhanVien getNguoiHauKiem() { return nguoiHauKiem; }
    public void setNguoiHauKiem(NhanVien nguoiHauKiem) { this.nguoiHauKiem = nguoiHauKiem; }
}
