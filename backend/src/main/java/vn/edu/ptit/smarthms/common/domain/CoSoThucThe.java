package vn.edu.ptit.smarthms.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Lớp nền chứa 6 cột kiểm toán và khóa lạc quan bắt buộc cho mọi bảng SmartHMS V2
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class CoSoThucThe {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @CreatedDate
    @Column(name = "ngayTao", nullable = false, updatable = false)
    private OffsetDateTime ngayTao;

    @CreatedBy
    @Column(name = "nguoiTao", updatable = false)
    private UUID nguoiTao;

    @LastModifiedDate
    @Column(name = "ngaySua")
    private OffsetDateTime ngaySua;

    @LastModifiedBy
    @Column(name = "nguoiSua")
    private UUID nguoiSua;

    @Version
    @Column(name = "phienBan", nullable = false)
    private Integer phienBan;

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy định danh UUID của thực thể
     */
    public UUID getId() {
        return id;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gán định danh UUID cho thực thể
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy thời điểm tạo bản ghi
     */
    public OffsetDateTime getNgayTao() {
        return ngayTao;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gán thời điểm tạo bản ghi
     */
    public void setNgayTao(OffsetDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy UUID nhân viên/người tạo bản ghi
     */
    public UUID getNguoiTao() {
        return nguoiTao;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gán UUID người tạo bản ghi
     */
    public void setNguoiTao(UUID nguoiTao) {
        this.nguoiTao = nguoiTao;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy thời điểm cập nhật gần nhất
     */
    public OffsetDateTime getNgaySua() {
        return ngaySua;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gán thời điểm cập nhật bản ghi
     */
    public void setNgaySua(OffsetDateTime ngaySua) {
        this.ngaySua = ngaySua;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy UUID người cập nhật gần nhất
     */
    public UUID getNguoiSua() {
        return nguoiSua;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gán UUID người cập nhật bản ghi
     */
    public void setNguoiSua(UUID nguoiSua) {
        this.nguoiSua = nguoiSua;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy số phiên bản phục vụ khóa lạc quan chống ghi đè
     */
    public Integer getPhienBan() {
        return phienBan;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gán số phiên bản khóa lạc quan
     */
    public void setPhienBan(Integer phienBan) {
        this.phienBan = phienBan;
    }
}
