package vn.edu.ptit.smarthms.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Chuẩn hóa cấu trúc phản hồi REST JSON thống nhất toàn hệ thống SmartHMS V2
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiPhanHoi<T>(
    boolean thanhCong,
    String thongBao,
    T duLieu,
    OffsetDateTime thoiDiem
) {
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo phản hồi thành công kèm dữ liệu và thông báo tiếng Việt
     */
    public static <T> ApiPhanHoi<T> thanhCong(String thongBao, T duLieu) {
        return new ApiPhanHoi<>(true, thongBao, duLieu, OffsetDateTime.now(VN_ZONE));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo phản hồi thành công không kèm payload
     */
    public static <T> ApiPhanHoi<T> thanhCong(String thongBao) {
        return new ApiPhanHoi<>(true, thongBao, null, OffsetDateTime.now(VN_ZONE));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo phản hồi lỗi chuẩn tiếng Việt không lộ stack trace
     */
    public static <T> ApiPhanHoi<T> loi(String thongBao) {
        return new ApiPhanHoi<>(false, thongBao, null, OffsetDateTime.now(VN_ZONE));
    }
}
