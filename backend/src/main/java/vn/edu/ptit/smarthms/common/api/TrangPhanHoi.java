package vn.edu.ptit.smarthms.common.api;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: DTO phân trang chuẩn Trang<*PhanHoi> phục vụ server-side pagination trên toàn bộ API danh sách
 */
public record TrangPhanHoi<T>(
    List<T> danhSach,
    int trang,
    int kichThuoc,
    long tongSoPhanTu,
    int tongSoTrang
) {
    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Chuyển đổi đối tượng Page của Spring Data sang TrangPhanHoi
     */
    public static <T> TrangPhanHoi<T> tuPage(Page<T> page) {
        return new TrangPhanHoi<>(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages()
        );
    }
}
