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

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Ánh xạ tối thiểu bảng tblDiUng phục vụ cảnh báo dị ứng khi kê đơn EMR (UC-EMR-16, NOI-PAT-EMR-01)
 */
@Entity
@Table(name = "tblDiUng")
public class DiUng extends CoSoThucThe {

    public enum LoaiTacNhan {
        THUOC, THUC_AN, KHAC
    }

    public enum MucDo {
        NHE, TRUNG_BINH, NANG, PHAN_VE
    }

    public enum TrangThai {
        DANG_GHI_NHAN, NGUNG_GHI_NHAN
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblNguoiBenhId", nullable = false)
    private NguoiBenh nguoiBenh;

    @Column(name = "tacNhan", nullable = false, length = 200)
    private String tacNhan;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiTacNhan", nullable = false, length = 30)
    private LoaiTacNhan loaiTacNhan;

    @Column(name = "maHoatChat", length = 20)
    private String maHoatChat;

    @Enumerated(EnumType.STRING)
    @Column(name = "mucDo", nullable = false, length = 30)
    private MucDo mucDo;

    @Column(name = "bieuHien", columnDefinition = "text")
    private String bieuHien;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false, length = 30)
    private TrangThai trangThai;

    public NguoiBenh getNguoiBenh() { return nguoiBenh; }
    public String getTacNhan() { return tacNhan; }
    public LoaiTacNhan getLoaiTacNhan() { return loaiTacNhan; }
    public String getMaHoatChat() { return maHoatChat; }
    public MucDo getMucDo() { return mucDo; }
    public String getBieuHien() { return bieuHien; }
    public TrangThai getTrangThai() { return trangThai; }
}
