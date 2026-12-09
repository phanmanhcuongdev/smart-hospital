package vn.edu.ptit.smarthms.common.domain;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Cấu hình Clock chuẩn Asia/Ho_Chi_Minh có thể tiêm phục vụ kiểm thử điều kiện biên và bật lập lịch kiểm tra quá hạn
 */
@Configuration
@EnableScheduling
public class AppTimeConfig {

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cung cấp Clock hệ thống mặc định theo múi giờ Việt Nam
     */
    @Bean
    @ConditionalOnMissingBean
    public Clock appClock() {
        return Clock.system(ZoneId.of("Asia/Ho_Chi_Minh"));
    }
}
