package vn.edu.ptit.smarthms.common.domain;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Cấu hình JPA Auditing tự động điền nguoiTao, nguoiSua, ngayTao, ngaySua theo múi giờ Việt Nam
 */
@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "vnDateTimeProvider")
public class JpaAuditingConfig {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cung cấp thời điểm OffsetDateTime múi giờ Asia/Ho_Chi_Minh cho JPA Auditing
     */
    @Bean
    public DateTimeProvider vnDateTimeProvider() {
        return () -> Optional.of(OffsetDateTime.now(VN_ZONE));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cung cấp UUID nhân viên đang đăng nhập cho các cột kiểm toán JPA
     */
    @Bean
    public AuditorAware<UUID> auditorProvider() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof HmsUserPrincipal principal) {
                return Optional.ofNullable(principal.nhanVienId());
            }
            return Optional.empty();
        };
    }
}
