package vn.edu.ptit.smarthms.sys.domain;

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

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblDanhMucDungChung (dân tộc, nghề nghiệp, đơn vị hành chính, cơ sở KCB)
 */
@Entity
@Table(name = "tblDanhMucDungChung")
public class DanhMucDungChung extends CoSoThucThe {

    public enum LoaiDanhMuc {
        DAN_TOC, NGHE_NGHIEP, DON_VI_HANH_CHINH, CO_SO_KCB
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiDanhMuc", nullable = false, length = 30)
    private LoaiDanhMuc loaiDanhMuc;

    @Column(name = "ma", nullable = false, length = 20)
    private String ma;

    @Column(name = "ten", nullable = false, length = 300)
    private String ten;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "danhMucChaId")
    private DanhMucDungChung danhMucCha;

    @Column(name = "ngayHieuLuc", nullable = false)
    private LocalDate ngayHieuLuc;

    @Column(name = "dangDung", nullable = false)
    private boolean dangDung = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiSuaId")
    private NhanVien nguoiCapNhatDanhMuc;

    public LoaiDanhMuc getLoaiDanhMuc() { return loaiDanhMuc; }
    public void setLoaiDanhMuc(LoaiDanhMuc loaiDanhMuc) { this.loaiDanhMuc = loaiDanhMuc; }
    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = ma; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public DanhMucDungChung getDanhMucCha() { return danhMucCha; }
    public void setDanhMucCha(DanhMucDungChung danhMucCha) { this.danhMucCha = danhMucCha; }
    public LocalDate getNgayHieuLuc() { return ngayHieuLuc; }
    public void setNgayHieuLuc(LocalDate ngayHieuLuc) { this.ngayHieuLuc = ngayHieuLuc; }
    public boolean isDangDung() { return dangDung; }
    public void setDangDung(boolean dangDung) { this.dangDung = dangDung; }
    public NhanVien getNguoiCapNhatDanhMuc() { return nguoiCapNhatDanhMuc; }
    public void setNguoiCapNhatDanhMuc(NhanVien nguoiCapNhatDanhMuc) { this.nguoiCapNhatDanhMuc = nguoiCapNhatDanhMuc; }
}
