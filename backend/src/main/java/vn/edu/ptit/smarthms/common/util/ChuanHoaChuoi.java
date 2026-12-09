package vn.edu.ptit.smarthms.common.util;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Tiện ích chuẩn hóa chuỗi tiếng Việt không dấu phục vụ tìm kiếm autocomplete và che dữ liệu nhạy cảm
 */
public final class ChuanHoaChuoi {

    private static final String VN_CHARS =
        "àáảãạăằắẳẵặâầấẩẫậèéẻẽẹêềếểễệìíỉĩịòóỏõọôồốổỗộơờớởỡợùúủũụưừứửữựỳýỷỹỵđ"
            + "ÀÁẢÃẠĂẰẮẲẴẶÂẦẤẨẪẬÈÉẺẼẸÊỀẾỂỄỆÌÍỈĨỊÒÓỎÕỌÔỒỐỔỖỘƠỜỚỞỠỢÙÚỦŨỤƯỪỨỬỮỰỲÝỶỸỴĐ";
    private static final String ASCII_CHARS =
        "aaaaaaaaaaaaaaaaaeeeeeeeeeeeiiiiiooooooooooooooooouuuuuuuuuuuyyyyyd"
            + "aaaaaaaaaaaaaaaaaeeeeeeeeeeeiiiiiooooooooooooooooouuuuuuuuuuuyyyyyd";

    private ChuanHoaChuoi() {
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo biểu thức LIKE không dấu trong PostgreSQL dùng chung cho Specification
     */
    public static Predicate likeKhongDau(CriteriaBuilder cb, Expression<String> column, String tuKhoaKhongDau) {
        Expression<String> translated = cb.function(
            "translate",
            String.class,
            column,
            cb.literal(VN_CHARS),
            cb.literal(ASCII_CHARS)
        );
        return cb.like(cb.lower(translated), "%" + tuKhoaKhongDau + "%");
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Chuyển chuỗi tiếng Việt có dấu sang chữ thường không dấu để tìm kiếm thống nhất
     */
    public static String khongDau(String input) {
        if (input == null) {
            return "";
        }
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
            .replace('đ', 'd')
            .replace('Đ', 'D');
        return normalized.toLowerCase(Locale.ROOT).trim();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Che một phần số căn cước công dân giữ lại 4 ký tự cuối theo quy tắc bảo mật BR-HR-12
     */
    public static String cheCanCuoc(String soCanCuoc) {
        if (soCanCuoc == null || soCanCuoc.length() <= 4) {
            return "****";
        }
        int visible = 4;
        return "*".repeat(soCanCuoc.length() - visible) + soCanCuoc.substring(soCanCuoc.length() - visible);
    }
}
