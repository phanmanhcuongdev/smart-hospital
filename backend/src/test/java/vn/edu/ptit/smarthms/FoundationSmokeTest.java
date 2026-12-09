package vn.edu.ptit.smarthms;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử tích hợp Milestone 1 trên PostgreSQL 17 thật qua Testcontainers (schema 122 bảng, seed, V3, BCrypt)
 */
@SpringBootTest
@Testcontainers
class FoundationSmokeTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.2-alpine");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác minh đủ 122 bảng, migration V3 (TU_CHOI, tblThamSo), dữ liệu mẫu và BCrypt tài khoản demo
     */
    @Test
    void shouldMigrateAll122TablesAndVerifySeedAndBcrypt() {
        Integer tableCount = jdbcTemplate.queryForObject(
            "SELECT count(*) FROM information_schema.tables WHERE table_schema = 'smarthms' AND table_name LIKE 'tbl%'",
            Integer.class
        );
        assertThat(tableCount).isEqualTo(122);

        List<String> thamSo = jdbcTemplate.queryForList(
            "SELECT \"giaTri\" FROM smarthms.\"tblThamSo\" WHERE \"ten\" IN ('CANH_BAO_GIAY_PHEP_MOC_NGAY', 'HAN_XAC_NHAN_CANH_BAO_CLS_PHUT', 'HAN_XAC_NHAN_CANH_BAO_SINH_HIEU_PHUT')",
            String.class
        );
        assertThat(thamSo).containsExactlyInAnyOrder("90,30,7", "30", "10");

        String constraintDef = jdbcTemplate.queryForObject(
            "SELECT pg_get_constraintdef(oid) FROM pg_constraint WHERE conname = 'ck_tblGiayPhepHanhNghe_trangThaiXacMinh'",
            String.class
        );
        assertThat(constraintDef).contains("TU_CHOI");

        String bs01Hash = jdbcTemplate.queryForObject(
            "SELECT \"matKhauBam\" FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs01'",
            String.class
        );
        assertThat(passwordEncoder.matches("SmartHMS@2026", bs01Hash)).isTrue();
    }
}
