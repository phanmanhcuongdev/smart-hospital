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

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể phiếu mượn bệnh án có thời hạn (tblPhieuMuonBenhAn, UC-EMR-33)
 */
@Entity
@Table(name = "tblPhieuMuonBenhAn")
public class PhieuMuonBenhAn extends CoSoThucThe {

    public enum TrangThai {
        CHO_DUYET, DANG_MUON, TU_CHOI, DA_THU_HOI
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblBenhAnId", nullable = false)
    private BenhAn benhAn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nguoiMuonId", nullable = false)
    private NhanVien nguoiMuon;

    @Column(name = "lyDoMuon", nullable = false, columnDefinition = "text")
    private String lyDoMuon;

    @Column(name = "ngayMuon")
    private LocalDate ngayMuon;

    @Column(name = "hanTra")
    private LocalDate hanTra;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoiDuyetId")
    private NhanVien nguoiDuyet;

    @Column(name = "ngayTra")
    private LocalDate ngayTra;

    @Column(name = "lyDoTuChoi", columnDefinition = "text")
    private String lyDoTuChoi;

    @Column(name = "hanTraGiaHanDeNghi")
    private LocalDate hanTraGiaHanDeNghi;

    @Column(name = "lyDoGiaHan", columnDefinition = "text")
    private String lyDoGiaHan;

    @Column(name = "trangThaiGiaHan", length = 20)
    private String trangThaiGiaHan;

    public BenhAn getBenhAn() { return benhAn; }
    public void setBenhAn(BenhAn benhAn) { this.benhAn = benhAn; }
    public NhanVien getNguoiMuon() { return nguoiMuon; }
    public void setNguoiMuon(NhanVien nguoiMuon) { this.nguoiMuon = nguoiMuon; }
    public String getLyDoMuon() { return lyDoMuon; }
    public void setLyDoMuon(String lyDoMuon) { this.lyDoMuon = lyDoMuon; }
    public LocalDate getNgayMuon() { return ngayMuon; }
    public void setNgayMuon(LocalDate ngayMuon) { this.ngayMuon = ngayMuon; }
    public LocalDate getHanTra() { return hanTra; }
    public void setHanTra(LocalDate hanTra) { this.hanTra = hanTra; }
    public TrangThai getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThai trangThai) { this.trangThai = trangThai; }
    public NhanVien getNguoiDuyet() { return nguoiDuyet; }
    public void setNguoiDuyet(NhanVien nguoiDuyet) { this.nguoiDuyet = nguoiDuyet; }
    public LocalDate getNgayTra() { return ngayTra; }
    public void setNgayTra(LocalDate ngayTra) { this.ngayTra = ngayTra; }
    public String getLyDoTuChoi() { return lyDoTuChoi; }
    public void setLyDoTuChoi(String lyDoTuChoi) { this.lyDoTuChoi = lyDoTuChoi; }
    public LocalDate getHanTraGiaHanDeNghi() { return hanTraGiaHanDeNghi; }
    public void setHanTraGiaHanDeNghi(LocalDate hanTraGiaHanDeNghi) { this.hanTraGiaHanDeNghi = hanTraGiaHanDeNghi; }
    public String getLyDoGiaHan() { return lyDoGiaHan; }
    public void setLyDoGiaHan(String lyDoGiaHan) { this.lyDoGiaHan = lyDoGiaHan; }
    public String getTrangThaiGiaHan() { return trangThaiGiaHan; }
    public void setTrangThaiGiaHan(String trangThaiGiaHan) { this.trangThaiGiaHan = trangThaiGiaHan; }
}
