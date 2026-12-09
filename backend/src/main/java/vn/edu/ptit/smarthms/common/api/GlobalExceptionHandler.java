package vn.edu.ptit.smarthms.common.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Chuẩn hóa xử lý lỗi REST trả thông báo tiếng Việt thân thiện, không lộ stacktrace
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý ngoại lệ nghiệp vụ và trả đúng mã HTTP tương ứng
     */
    @ExceptionHandler(NgoaiLeHeThong.class)
    public ResponseEntity<ApiPhanHoi<Void>> handleNgoaiLeHeThong(NgoaiLeHeThong ex) {
        return ResponseEntity.status(ex.getStatus()).body(ApiPhanHoi.loi(ex.getMessage()));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý lỗi khóa lạc quan khi hai người cùng sửa một bản ghi
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiPhanHoi<Void>> handleOptimisticLock(ObjectOptimisticLockingFailureException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ApiPhanHoi.loi("Dữ liệu đã được người khác cập nhật trước đó. Vui lòng tải lại trang và thử lại."));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý lỗi validation dữ liệu đầu vào DTO
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiPhanHoi<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : (fe.getField() + " không hợp lệ"))
            .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(ApiPhanHoi.loi(msg.isBlank() ? "Dữ liệu đầu vào không hợp lệ." : msg));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý lỗi JSON không đọc được, thiếu trường hoặc sai kiểu dữ liệu trả HTTP 400 tiếng Việt không lộ chi tiết kỹ thuật (NRV-003)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiPhanHoi<Void>> handleUnreadableMessage(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest()
            .body(ApiPhanHoi.loi("Dữ liệu yêu cầu không hợp lệ hoặc sai định dạng (kiểm tra các trường bắt buộc và kiểu dữ liệu)."));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý lỗi sai kiểu tham số đường dẫn hoặc query trả HTTP 400 thân thiện (NRV-003)
     */
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ApiPhanHoi<Void>> handleBadRequestParam(Exception ex) {
        return ResponseEntity.badRequest()
            .body(ApiPhanHoi.loi("Tham số yêu cầu không hợp lệ hoặc bị thiếu."));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý lỗi toàn vẹn dữ liệu CSDL (trùng mã hoặc còn tham chiếu)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiPhanHoi<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ApiPhanHoi.loi("Dữ liệu bị trùng lặp hoặc đang được bản ghi khác tham chiếu."));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý lỗi từ chối quyền từ Spring Security
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiPhanHoi<Void>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiPhanHoi.loi("Bạn không có quyền truy cập chức năng này."));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Bắt lỗi hệ thống ngoài dự kiến mà không lộ chi tiết kỹ thuật ra giao diện
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiPhanHoi<Void>> handleGeneric(Exception ex) {
        log.error("Lỗi hệ thống chưa xử lý", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiPhanHoi.loi("Hệ thống gặp sự cố tạm thời. Vui lòng thử lại sau."));
    }
}
