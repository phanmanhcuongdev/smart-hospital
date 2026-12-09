package vn.edu.ptit.smarthms.common.api;

import org.springframework.http.HttpStatus;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Tập hợp các ngoại lệ nghiệp vụ và HTTP status chuẩn dùng chung cho toàn bộ SmartHMS V2
 */
public class NgoaiLeHeThong extends RuntimeException {

    private final HttpStatus status;

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Khởi tạo ngoại lệ hệ thống kèm mã HTTP tương ứng
     */
    public NgoaiLeHeThong(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo lỗi vi phạm quy tắc nghiệp vụ (HTTP 400)
     */
    public static NgoaiLeHeThong loiNghiepVu(String thongBao) {
        return new NgoaiLeHeThong(HttpStatus.BAD_REQUEST, thongBao);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo lỗi chưa xác thực phiên đăng nhập (HTTP 401)
     */
    public static NgoaiLeHeThong chuaXacThuc(String thongBao) {
        return new NgoaiLeHeThong(HttpStatus.UNAUTHORIZED, thongBao);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo lỗi vượt quyền hoặc ngoài phạm vi truy cập (HTTP 403)
     */
    public static NgoaiLeHeThong khongCoQuyen(String thongBao) {
        return new NgoaiLeHeThong(HttpStatus.FORBIDDEN, thongBao);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo lỗi không tìm thấy bản ghi (HTTP 404)
     */
    public static NgoaiLeHeThong khongTimThay(String thongBao) {
        return new NgoaiLeHeThong(HttpStatus.NOT_FOUND, thongBao);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo lỗi xung đột dữ liệu hoặc khóa lạc quan (HTTP 409)
     */
    public static NgoaiLeHeThong xungDot(String thongBao) {
        return new NgoaiLeHeThong(HttpStatus.CONFLICT, thongBao);
    }
}
