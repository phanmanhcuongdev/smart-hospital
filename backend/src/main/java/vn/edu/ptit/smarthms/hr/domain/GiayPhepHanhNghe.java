package vn.edu.ptit.smarthms.hr.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import vn.edu.ptit.smarthms.common.domain.CoSoThucThe;

import java.time.LocalDate;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblGiayPhepHanhNghe bao gồm trạng thái TU_CHOI theo TD-ISS-04
 */
@Entity
@Table(name = "tblGiayPhepHanhNghe")
public class GiayPhepHanhNghe extends CoSoThucThe {

    public enum TrangThaiXacMinh {
        CHO_XAC_MINH, DA_XAC_MINH, TU_CHOI, THU_HOI
    }

    @Column(name = "soGiayPhep", nullable = false, unique = true, length = 30)
    private String soGiayPhep;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNhanVienId", nullable = false)
    private NhanVien nhanVien;

    @Column(name = "phamViHanhNghe", nullable = false, length = 300)
    private String phamViHanhNghe;

    @Column(name = "noiCap", length = 200)
    private String noiCap;

    @Column(name = "ngayCap", nullable = false)
    private LocalDate ngayCap;

    @Column(name = "ngayHetHan")
    private LocalDate ngayHetHan;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThaiXacMinh", nullable = false, length = 30)
    private TrangThaiXacMinh trangThaiXacMinh;

    @Column(name = "lyDoThuHoi")
    private String lyDoThuHoi;

    @Column(name = "fileScan", length = 500)
    private String fileScan;

    public String getSoGiayPhep() { return soGiayPhep; }
    public void setSoGiayPhep(String soGiayPhep) { this.soGiayPhep = soGiayPhep; }
    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }
    public String getPhamViHanhNghe() { return phamViHanhNghe; }
    public void setPhamViHanhNghe(String phamViHanhNghe) { this.phamViHanhNghe = phamViHanhNghe; }
    public String getNoiCap() { return noiCap; }
    public void setNoiCap(String noiCap) { this.noiCap = noiCap; }
    public LocalDate getNgayCap() { return ngayCap; }
    public void setNgayCap(LocalDate ngayCap) { this.ngayCap = ngayCap; }
    public LocalDate getNgayHetHan() { return ngayHetHan; }
    public void setNgayHetHan(LocalDate ngayHetHan) { this.ngayHetHan = ngayHetHan; }
    public TrangThaiXacMinh getTrangThaiXacMinh() { return trangThaiXacMinh; }
    public void setTrangThaiXacMinh(TrangThaiXacMinh trangThaiXacMinh) { this.trangThaiXacMinh = trangThaiXacMinh; }
    public String getLyDoThuHoi() { return lyDoThuHoi; }
    public void setLyDoThuHoi(String lyDoThuHoi) { this.lyDoThuHoi = lyDoThuHoi; }
    public String getFileScan() { return fileScan; }
    public void setFileScan(String fileScan) { this.fileScan = fileScan; }
}
