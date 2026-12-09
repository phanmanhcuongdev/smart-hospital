package vn.edu.ptit.smarthms.emr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Ánh xạ tối thiểu bảng tblLoThuoc phục vụ tra cứu tồn kho dự kiến khi lập đơn thuốc (NOI-PHA-EMR-01)
 */
@Entity
@Table(name = "tblLoThuoc")
public class LoThuoc extends CoSoThucThe {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblThuocId", nullable = false)
    private Thuoc thuoc;

    @Column(name = "hanDung", nullable = false)
    private LocalDate hanDung;

    @Column(name = "soLuongTon", nullable = false)
    private int soLuongTon;

    @Column(name = "khuChoHuy", nullable = false)
    private boolean khuChoHuy;

    public Thuoc getThuoc() { return thuoc; }
    public LocalDate getHanDung() { return hanDung; }
    public int getSoLuongTon() { return soLuongTon; }
    public boolean isKhuChoHuy() { return khuChoHuy; }
}
