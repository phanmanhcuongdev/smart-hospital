package vn.edu.ptit.smarthms.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Tính hàm băm SHA-256 chuẩn hóa cho nội dung văn bản lâm sàng khi ký điện tử (TD-ISS-05)
 */
public final class BaoMatHashUtil {

    private BaoMatHashUtil() {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Sinh chuỗi hex SHA-256 64 ký tự từ dữ liệu chuẩn hóa
     */
    public static String sha256Hex(String noiDungChuanHoa) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((noiDungChuanHoa == null ? "" : noiDungChuanHoa).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Thuật toán SHA-256 không khả dụng trên JVM.", ex);
        }
    }
}
