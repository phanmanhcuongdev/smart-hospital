package vn.edu.ptit.smarthms.common.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ptit.smarthms.common.domain.ThongBao;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kho truy vấn bảng tblThongBao phục vụ thông báo cảnh báo quá hạn và chống trùng lặp (UC-EMR-15, 25)
 */
public interface ThongBaoRepository extends JpaRepository<ThongBao, UUID> {

    boolean existsByCanhBaoIdAndNguoiNhanId(UUID canhBaoId, UUID nguoiNhanId);

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Chống trùng thông báo giấy phép sắp hết hạn theo giấy phép, người nhận, mốc ngày và loại (BUG-HR-20)
     */
    boolean existsByGiayPhepHanhNgheIdAndNguoiNhanIdAndMocNgayAndLoaiThongBao(
        UUID giayPhepHanhNgheId, UUID nguoiNhanId, Integer mocNgay, String loaiThongBao);

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Chống trùng thông báo không gắn giấy phép (hợp đồng) theo loại, người nhận, mốc ngày và nội dung xác định đối tượng (BUG-HR-20)
     */
    boolean existsByLoaiThongBaoAndNguoiNhanIdAndMocNgayAndNoiDung(
        String loaiThongBao, UUID nguoiNhanId, Integer mocNgay, String noiDung);

    @EntityGraph(attributePaths = {"canhBao", "canhBao.luotKham", "nguoiNhan"})
    List<ThongBao> findByNguoiNhanIdAndLoaiThongBaoOrderByThoiGianGuiDesc(UUID nguoiNhanId, String loaiThongBao);

    @EntityGraph(attributePaths = {"canhBao", "canhBao.luotKham", "nguoiNhan"})
    List<ThongBao> findByCanhBaoIdOrderByThoiGianGuiDesc(UUID canhBaoId);
}
