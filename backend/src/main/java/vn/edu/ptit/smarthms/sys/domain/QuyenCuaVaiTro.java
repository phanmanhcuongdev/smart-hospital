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

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thực thể ánh xạ bảng tblQuyenCuaVaiTro gắn mã quyền, phạm vi R/K/V/V4/T và trạng thái duyệt
 */
@Entity
@Table(name = "tblQuyenCuaVaiTro")
public class QuyenCuaVaiTro extends CoSoThucThe {

    public enum TrangThaiDuyet {
        KHONG_CAN_DUYET, CHO_DUYET, DA_DUYET, TU_CHOI
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblVaiTroId", nullable = false)
    private VaiTro vaiTro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tblQuyenId", nullable = false)
    private Quyen quyen;

    @Enumerated(EnumType.STRING)
    @Column(name = "phamVi", nullable = false, length = 30)
    private PhamViQuyen phamVi;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThaiDuyet", nullable = false, length = 30)
    private TrangThaiDuyet trangThaiDuyet;

    public VaiTro getVaiTro() { return vaiTro; }
    public void setVaiTro(VaiTro vaiTro) { this.vaiTro = vaiTro; }
    public Quyen getQuyen() { return quyen; }
    public void setQuyen(Quyen quyen) { this.quyen = quyen; }
    public PhamViQuyen getPhamVi() { return phamVi; }
    public void setPhamVi(PhamViQuyen phamVi) { this.phamVi = phamVi; }
    public TrangThaiDuyet getTrangThaiDuyet() { return trangThaiDuyet; }
    public void setTrangThaiDuyet(TrangThaiDuyet trangThaiDuyet) { this.trangThaiDuyet = trangThaiDuyet; }
}
