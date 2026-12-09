package vn.edu.ptit.smarthms.sys;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;
import vn.edu.ptit.smarthms.SmartHmsApplication;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử hồi quy cấu hình bảo mật profile prod (không lộ OTP, tắt Swagger công khai, cookie Secure=true) - RV-008, RV-015
 */
@SpringBootTest(classes = SmartHmsApplication.class)
@ActiveProfiles("prod")
@AutoConfigureMockMvc
@Testcontainers
class ProdProfileSecurityTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.2-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác minh profile prod ẩn hoàn toàn mã OTP qua API, khóa Swagger công khai và bật cookie Secure=true
     */
    @Test
    void shouldHideOtpDisablePublicSwaggerAndSetSecureCookiesInProdProfile() throws Exception {
        MvcResult csrfRes = mockMvc.perform(get("/api/sys/csrf"))
            .andExpect(status().isOk())
            .andReturn();
        Cookie xsrf = csrfRes.getResponse().getCookie("XSRF-TOKEN");
        assertThat(xsrf).isNotNull();
        assertThat(xsrf.getSecure()).isTrue();
        String csrfToken = objectMapper.readTree(csrfRes.getResponse().getContentAsString())
            .get("duLieu").get("token").asText();

        // RV-008: API quên mật khẩu trong prod KHÔNG được trả maOtpMoPhong
        mockMvc.perform(post("/api/sys/lay-lai-mat-khau")
                .cookie(xsrf)
                .header("X-XSRF-TOKEN", csrfToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("tenDangNhap", "bs02"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.maOtpMoPhong").isEmpty());

        // RV-015: Swagger/OpenAPI bị tắt công khai trong profile prod
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/swagger-ui/index.html"))
            .andExpect(status().isUnauthorized());

        // Cookie phiên đăng nhập ở prod phải có Secure=true và HttpOnly=true
        MvcResult loginRes = mockMvc.perform(post("/api/sys/dang-nhap")
                .cookie(xsrf)
                .header("X-XSRF-TOKEN", csrfToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tenDangNhap", "bs02",
                    "matKhau", "SmartHMS@2026"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        Cookie session = loginRes.getResponse().getCookie("SMARTHMS_SESSION");
        assertThat(session).isNotNull();
        assertThat(session.isHttpOnly()).isTrue();
        assertThat(session.getSecure()).isTrue();
    }
}
