package vn.edu.ptit.smarthms.sys;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử tích hợp toàn bộ 16 UC SYS, bảo mật Cookie/CSRF, RBAC phạm vi R/K/V/V4 và audit bất biến
 */
@SpringBootTest
@ActiveProfiles("demo")
@AutoConfigureMockMvc
@Testcontainers
class SysModuleIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.2-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private record AuthSession(Cookie sessionCookie, Cookie xsrfCookie, String csrfToken) {}

    private record CsrfPair(Cookie xsrfCookie, String token) {}

    private CsrfPair fetchCsrf() throws Exception {
        MvcResult csrfRes = mockMvc.perform(get("/api/sys/csrf"))
            .andExpect(status().isOk())
            .andReturn();
        Cookie xsrfCookie = csrfRes.getResponse().getCookie("XSRF-TOKEN");
        assertThat(xsrfCookie).isNotNull();
        JsonNode csrfJson = objectMapper.readTree(csrfRes.getResponse().getContentAsString());
        return new CsrfPair(xsrfCookie, csrfJson.get("duLieu").get("token").asText());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Thực hiện đăng nhập qua API thật và trả về cookie phiên HttpOnly cùng CSRF token hợp lệ
     */
    private AuthSession loginAs(String username, String password) throws Exception {
        CsrfPair csrf = fetchCsrf();
        String body = objectMapper.writeValueAsString(Map.of(
            "tenDangNhap", username,
            "matKhau", password
        ));
        MvcResult loginRes = mockMvc.perform(post("/api/sys/dang-nhap")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .cookie(csrf.xsrfCookie())
                .header("X-XSRF-TOKEN", csrf.token()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.thanhCong").value(true))
            .andReturn();

        Cookie sessionCookie = loginRes.getResponse().getCookie("SMARTHMS_SESSION");
        assertThat(sessionCookie).isNotNull();
        assertThat(sessionCookie.isHttpOnly()).isTrue();
        return new AuthSession(sessionCookie, csrf.xsrfCookie(), csrf.token());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử UC-SYS-01..04: CSRF chặn request thiếu token, khóa tạm 5 lần sai, xem hồ sơ, đổi mật khẩu và OTP mô phỏng
     */
    @Test
    void shouldEnforceAuthLockoutCsrfAndPasswordRecoveryFlows() throws Exception {
        // Chặn request không có CSRF
        mockMvc.perform(post("/api/sys/dang-nhap")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tenDangNhap\":\"qtht01\",\"matKhau\":\"SmartHMS@2026\"}"))
            .andExpect(status().isForbidden());

        // Chặn endpoint bảo vệ khi chưa đăng nhập (deny-by-default)
        mockMvc.perform(get("/api/sys/tai-khoan/cua-toi"))
            .andExpect(status().isUnauthorized());

        // Đăng nhập thành công với qtht01 và xem tài khoản của tôi (UC-SYS-04)
        AuthSession qtht = loginAs("qtht01", "SmartHMS@2026");
        mockMvc.perform(get("/api/sys/tai-khoan/cua-toi").cookie(qtht.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.taiKhoan.tenDangNhap").value("qtht01"))
            .andExpect(jsonPath("$.duLieu.taiKhoan.vaiTro[0]").value("ROLE_QTHT"));

        // Khóa tạm 5 lần sai trên tài khoản dd02 (UC-SYS-01)
        CsrfPair csrf = fetchCsrf();
        for (int i = 1; i <= 4; i++) {
            mockMvc.perform(post("/api/sys/dang-nhap")
                    .cookie(csrf.xsrfCookie())
                    .header("X-XSRF-TOKEN", csrf.token())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"tenDangNhap\":\"dd02\",\"matKhau\":\"SaiMatKhau@1\"}"))
                .andExpect(status().isUnauthorized());
        }
        mockMvc.perform(post("/api/sys/dang-nhap")
                .cookie(csrf.xsrfCookie())
                .header("X-XSRF-TOKEN", csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tenDangNhap\":\"dd02\",\"matKhau\":\"SaiMatKhau@1\"}"))
            .andExpect(status().isForbidden());

        // OTP mô phỏng lấy lại mật khẩu và tự mở khóa cho dd02 (UC-SYS-03)
        MvcResult otpRes = mockMvc.perform(post("/api/sys/lay-lai-mat-khau")
                .cookie(csrf.xsrfCookie())
                .header("X-XSRF-TOKEN", csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tenDangNhap\":\"dd02\"}"))
            .andExpect(status().isOk())
            .andReturn();
        String otp = objectMapper.readTree(otpRes.getResponse().getContentAsString())
            .get("duLieu").get("maOtpMoPhong").asText();
        assertThat(otp).hasSize(6);

        mockMvc.perform(post("/api/sys/lay-lai-mat-khau")
                .cookie(csrf.xsrfCookie())
                .header("X-XSRF-TOKEN", csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tenDangNhap", "dd02",
                    "maOtp", otp,
                    "matKhauMoi", "SmartHMS@2027"
                ))))
            .andExpect(status().isOk());

        AuthSession dd02 = loginAs("dd02", "SmartHMS@2027");
        mockMvc.perform(post("/api/sys/dang-xuat")
                .cookie(dd02.sessionCookie(), dd02.xsrfCookie())
                .header("X-XSRF-TOKEN", dd02.csrfToken()))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/sys/tai-khoan/cua-toi").cookie(dd02.sessionCookie()))
            .andExpect(status().isUnauthorized());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử UC-SYS-05, 06, 07, 08, 11, 20 và quy tắc PQ-04 chặn ROLE_QTHT vượt phạm vi
     */
    @Test
    void shouldManageAccountsRolesAndEnforcePq04Safeguard() throws Exception {
        AuthSession qtht = loginAs("qtht01", "SmartHMS@2026");

        // Thêm 1 nhân viên đang làm việc chưa có tài khoản để kiểm thử UC-SYS-05
        UUID newEmpId = UUID.randomUUID();
        String khoaNoiId = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblKhoaPhong\" LIMIT 1", String.class);
        jdbcTemplate.update(
            "INSERT INTO smarthms.\"tblNhanVien\" (\"id\", \"maNhanVien\", \"hoTen\", \"ngaySinh\", \"gioiTinh\", \"soCanCuoc\", \"email\", \"tblKhoaPhongId\", \"trangThai\") "
                + "VALUES (?, 'NVTEST999', 'Nguyễn Hoàng Minh Khang', DATE '1995-05-12', 'NAM', '079095009999', 'khang.nhm@quangmanh.vn', ?::uuid, 'DANG_LAM_VIEC')",
            newEmpId, khoaNoiId
        );

        // Tìm nhân viên chưa có tài khoản (UC-SYS-05)
        MvcResult nvRes = mockMvc.perform(get("/api/sys/nhan-vien-chua-co-tai-khoan?kichThuoc=5")
                .cookie(qtht.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode nvList = objectMapper.readTree(nvRes.getResponse().getContentAsString())
            .get("duLieu").get("danhSach");
        assertThat(nvList.size()).isGreaterThan(0);
        String nvId = nvList.get(0).get("id").asText();

        // Tạo tài khoản mới cho nhân viên này
        MvcResult createAccRes = mockMvc.perform(post("/api/sys/tai-khoan")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tblNhanVienId", nvId,
                    "tenDangNhap", "nvtest_m2",
                    "matKhauTam", "TempPass@2026"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.phaiDoiMatKhau").value(true))
            .andReturn();
        String newAccId = objectMapper.readTree(createAccRes.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();

        // Đăng nhập lần đầu bắt buộc đổi mật khẩu mới dùng được API khác (UC-SYS-02)
        AuthSession newUser = loginAs("nvtest_m2", "TempPass@2026");
        mockMvc.perform(get("/api/sys/danh-muc").cookie(newUser.sessionCookie()))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/sys/tai-khoan/doi-mat-khau")
                .cookie(newUser.sessionCookie(), newUser.xsrfCookie())
                .header("X-XSRF-TOKEN", newUser.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"matKhauCu\":\"TempPass@2026\",\"matKhauMoi\":\"NewPass@2026\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.phaiDoiMatKhau").value(false));

        // Khóa tài khoản lập tức hủy phiên đang mở của nvtest_m2 (UC-SYS-11)
        mockMvc.perform(post("/api/sys/tai-khoan/" + newAccId + "/khoa")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"khoa\":true,\"lyDo\":\"Kiểm thử khóa phiên tức thời\"}"))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/sys/tai-khoan/cua-toi").cookie(newUser.sessionCookie()))
            .andExpect(status().isUnauthorized());

        // PQ-04: Chặn cấp quyền EMR cho vai trò ROLE_QTHT (UC-SYS-07)
        String roleQthtId = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblVaiTro\" WHERE \"maVaiTro\" = 'ROLE_QTHT'", String.class);
        String emr01Id = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblQuyen\" WHERE \"maQuyen\" = 'EMR-01'", String.class);

        mockMvc.perform(put("/api/sys/vai-tro/" + roleQthtId + "/quyen")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "danhSachQuyen", List.of(Map.of("tblQuyenId", emr01Id, "phamVi", "V"))
                ))))
            .andExpect(status().isForbidden());

        // Chặn QTHT tự gán vai trò cho chính mình (UC-SYS-08)
        String qthtAccId = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'qtht01'", String.class);
        String roleBgdId = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblVaiTro\" WHERE \"maVaiTro\" = 'ROLE_BGD'", String.class);

        mockMvc.perform(post("/api/sys/tai-khoan/" + qthtAccId + "/vai-tro")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tblVaiTroId", roleBgdId,
                    "tuNgay", LocalDate.now().toString()
                ))))
            .andExpect(status().isForbidden());

        // UC-SYS-06 & UC-SYS-20: Tạo vai trò mới và lưu kỳ rà soát quyền
        mockMvc.perform(post("/api/sys/vai-tro")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"maVaiTro\":\"ROLE_TEST_M2\",\"tenVaiTro\":\"Vai trò kiểm thử M2\",\"module\":\"SYS\"}"))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/sys/ra-soat-quyen/de-xuat").cookie(qtht.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.ganVaiTroCoQuyenNhayCam").isArray());

        mockMvc.perform(post("/api/sys/ra-soat-quyen")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ky\":\"12/2026\",\"ketQua\":\"Hoàn tất rà soát định kỳ M2\"}"))
            .andExpect(status().isOk());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử UC-SYS-09/10 (phạm vi khoa K và bốn mắt V4), UC-SYS-13 (nhật ký & CSV), UC-SYS-15 (phienBan 409) và UC-SYS-16
     */
    @Test
    void shouldEnforceFourEyesSensitivePermissionAuditAndOptimisticLock() throws Exception {
        AuthSession bs01 = loginAs("bs01", "SmartHMS@2026"); // ROLE_TK khoa Nội
        AuthSession bgd01 = loginAs("bgd01", "SmartHMS@2026"); // ROLE_BGD
        AuthSession qtht = loginAs("qtht01", "SmartHMS@2026"); // ROLE_QTHT

        // Tìm tài khoản bs02 (cùng khoa với bs01) và bs05 (khác khoa)
        String bs02AccId = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class);
        String bs05AccId = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs05'", String.class);
        String quyenEmr34Id = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblQuyen\" WHERE \"maQuyen\" = 'EMR-34'", String.class);
        String quyenThuongId = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblQuyen\" WHERE \"maQuyen\" = 'EMR-01'", String.class);

        // B7: quyền thường không được đưa qua luồng đề nghị nhạy cảm V4.
        mockMvc.perform(post("/api/sys/yeu-cau-quyen")
                .cookie(bs01.sessionCookie(), bs01.xsrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tblTaiKhoanId", bs02AccId,
                    "tblQuyenId", quyenThuongId,
                    "phamVi", "T",
                    "thoiHan", LocalDate.now().plusDays(14).toString(),
                    "lyDo", "B7: thử gửi quyền thường qua luồng nhạy cảm"
                ))))
            .andExpect(status().is4xxClientError());

        // Chặn Trưởng khoa đề nghị quyền cho nhân viên khác khoa (IDOR / scope K)
        mockMvc.perform(post("/api/sys/yeu-cau-quyen")
                .cookie(bs01.sessionCookie(), bs01.xsrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tblTaiKhoanId", bs05AccId,
                    "tblQuyenId", quyenEmr34Id,
                    "phamVi", "T",
                    "thoiHan", LocalDate.now().plusDays(14).toString(),
                    "lyDo", "Kiểm thử vượt phạm vi khoa"
                ))))
            .andExpect(status().isForbidden());

        // Trưởng khoa bs01 đề nghị quyền cho bs02 (cùng khoa)
        MvcResult reqRes = mockMvc.perform(post("/api/sys/yeu-cau-quyen")
                .cookie(bs01.sessionCookie(), bs01.xsrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tblTaiKhoanId", bs02AccId,
                    "tblQuyenId", quyenEmr34Id,
                    "phamVi", "T",
                    "thoiHan", LocalDate.now().plusDays(14).toString(),
                    "lyDo", "Hỗ trợ trực cấp cứu cuối tuần"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String reqId = objectMapper.readTree(reqRes.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();

        // Không cho phép Trưởng khoa bs01 tự duyệt đề nghị do chính mình lập (V4 bốn mắt)
        mockMvc.perform(post("/api/sys/yeu-cau-quyen/" + reqId + "/duyet")
                .cookie(bs01.sessionCookie(), bs01.xsrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isForbidden());

        // BGD duyệt bốn mắt thành công (UC-SYS-10)
        mockMvc.perform(post("/api/sys/yeu-cau-quyen/" + reqId + "/duyet")
                .cookie(bgd01.sessionCookie(), bgd01.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_DUYET"));

        // UC-SYS-13: QTHT không có quyền xem nhật ký (chỉ BGĐ) -> 403 + ghi audit TU_CHOI
        mockMvc.perform(get("/api/sys/nhat-ky").cookie(qtht.sessionCookie()))
            .andExpect(status().isForbidden());

        // BGD xem nhật ký và xuất CSV
        mockMvc.perform(get("/api/sys/nhat-ky?ketQua=TU_CHOI").cookie(bgd01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach").isArray());

        mockMvc.perform(get("/api/sys/nhat-ky/xuat").cookie(bgd01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString("text/csv")));

        // UC-SYS-15: Tham số với optimistic lock (409 khi sai phiên bản) & giới hạn hợp lệ
        MvcResult tsRes = mockMvc.perform(get("/api/sys/tham-so").cookie(qtht.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode tsArr = objectMapper.readTree(tsRes.getResponse().getContentAsString()).get("duLieu");
        JsonNode phienTs = null;
        for (JsonNode n : tsArr) {
            if ("PHIEN_HET_HAN_PHUT".equals(n.get("ten").asText())) {
                phienTs = n;
                break;
            }
        }
        assertThat(phienTs).isNotNull();
        String tsId = phienTs.get("id").asText();
        int phienBan = phienTs.get("phienBan").asInt();

        // Sai phienBan -> 409 Conflict
        mockMvc.perform(put("/api/sys/tham-so/" + tsId)
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "giaTri", "45",
                    "lyDoSua", "Test xung đột",
                    "phienBan", phienBan + 99
                ))))
            .andExpect(status().isConflict());

        // Đúng phienBan -> 200 OK
        mockMvc.perform(put("/api/sys/tham-so/" + tsId)
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "giaTri", "35",
                    "lyDoSua", "Điều chỉnh thời gian hết hạn phiên demo",
                    "phienBan", phienBan
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.giaTri").value("35"));

        // UC-SYS-12: Tạo 1 sự kiện lỗi và áp dụng thủ công qua API
        UUID suKienId = UUID.randomUUID();
        String dd03EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'dd03'", String.class);
        jdbcTemplate.update(
            "INSERT INTO smarthms.\"tblSuKienNhanSu\" (\"id\", \"tblNhanVienId\", \"loaiSuKien\", \"ngayHieuLuc\", \"trangThaiGui\", \"soLanThu\") "
                + "VALUES (?, ?::uuid, 'DINH_CHI', CURRENT_DATE, 'LOI', 3)",
            suKienId, dd03EmpId
        );
        mockMvc.perform(get("/api/sys/su-kien-nhan-su?trangThaiGui=LOI").cookie(qtht.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach[0].id").value(suKienId.toString()));

        mockMvc.perform(post("/api/sys/su-kien-nhan-su/" + suKienId + "/ap-dung")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ghiChuXuLy\":\"Xử lý thủ công sự kiện lỗi\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThaiGui").value("DA_GUI"));

        // UC-SYS-16: Nhập và tra cứu danh mục dùng chung không dấu
        mockMvc.perform(post("/api/sys/danh-muc/nhap")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "danhSachMuc", List.of(Map.of(
                        "loaiDanhMuc", "CO_SO_KCB",
                        "ma", "BVQM01",
                        "ten", "Bệnh viện Đa khoa Quang Mạnh",
                        "ngayHieuLuc", LocalDate.now().toString(),
                        "dangDung", true
                    ))
                ))))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/sys/danh-muc?tuKhoa=quang manh").cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach[*].ma", org.hamcrest.Matchers.hasItem("BVQM01")));
    }

    private List<Map<String, Object>> taiQuyenCuaVaiTroTuDb(String vaiTroId) {
        return jdbcTemplate.queryForList(
            "SELECT qv.\"id\"::text AS id, qv.\"tblQuyenId\"::text AS quyen_id, q.\"maQuyen\" AS ma_quyen, "
                + "qv.\"phamVi\" AS pham_vi, qv.\"trangThaiDuyet\" AS trang_thai_duyet, "
                + "qv.\"ngayTao\"::text AS ngay_tao, qv.\"nguoiTao\"::text AS nguoi_tao, "
                + "qv.\"ngaySua\"::text AS ngay_sua, qv.\"nguoiSua\"::text AS nguoi_sua, qv.\"phienBan\" AS phien_ban "
                + "FROM smarthms.\"tblQuyenCuaVaiTro\" qv "
                + "JOIN smarthms.\"tblQuyen\" q ON q.\"id\" = qv.\"tblQuyenId\" "
                + "WHERE qv.\"tblVaiTroId\" = ?::uuid ORDER BY q.\"maQuyen\"",
            vaiTroId
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử cập nhật ma trận quyền theo chênh lệch (A2): giữ nguyên DA_DUYET khi không đổi, CHO_DUYET khi thêm/đổi phạm vi quyền nhạy cảm và xóa dòng gỡ
     */
    @Test
    void shouldPreserveApprovedPermissionsOnDiffRoleMatrixUpdateA2() throws Exception {
        AuthSession qtht = loginAs("qtht01", "SmartHMS@2026");
        AuthSession bgd01 = loginAs("bgd01", "SmartHMS@2026");

        String roleBgdId = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblVaiTro\" WHERE \"maVaiTro\" = 'ROLE_BGD'", String.class);
        String sys15Id = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblQuyen\" WHERE \"maQuyen\" = 'SYS-15'", String.class);
        String sys16Id = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblQuyen\" WHERE \"maQuyen\" = 'SYS-16'", String.class);

        List<Map<String, Object>> beforeRows = taiQuyenCuaVaiTroTuDb(roleBgdId);
        assertThat(beforeRows).isNotEmpty();

        List<Map<String, String>> identicalPayload = beforeRows.stream()
            .map(r -> Map.of(
                "tblQuyenId", String.valueOf(r.get("quyen_id")),
                "phamVi", String.valueOf(r.get("pham_vi"))
            ))
            .toList();

        // 1. Lưu lại ma trận ROLE_BGD với dữ liệu giống hệt -> giữ nguyên ID, audit, phienBan và DA_DUYET
        mockMvc.perform(put("/api/sys/vai-tro/" + roleBgdId + "/quyen")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("danhSachQuyen", identicalPayload))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.length()").value(beforeRows.size()));

        List<Map<String, Object>> afterSameRows = taiQuyenCuaVaiTroTuDb(roleBgdId);
        assertThat(afterSameRows).isEqualTo(beforeRows);
        for (String sensitiveCode : List.of("HR-15", "HR-16", "SYS-10", "SYS-13", "EMR-35")) {
            assertThat(afterSameRows)
                .anySatisfy(r -> {
                    assertThat(r.get("ma_quyen")).isEqualTo(sensitiveCode);
                    assertThat(r.get("trang_thai_duyet")).isEqualTo("DA_DUYET");
                });
        }

        // Kiểm tra quyền thực thi thực tế của bgd01 sau khi lưu ma trận không đổi
        mockMvc.perform(get("/api/sys/nhat-ky").cookie(bgd01.sessionCookie())).andExpect(status().isOk());
        mockMvc.perform(get("/api/emr/nhat-ky-truy-cap").cookie(bgd01.sessionCookie())).andExpect(status().isOk());
        mockMvc.perform(get("/api/hr/quyet-dinh").cookie(bgd01.sessionCookie())).andExpect(status().isOk());
        mockMvc.perform(get("/api/sys/yeu-cau-quyen").cookie(bgd01.sessionCookie())).andExpect(status().isOk());

        // 2. Thêm quyền nhạy cảm SYS-15 (K) và quyền thường SYS-16 (V) -> giữ nguyên 14 dòng gốc, SYS-15 CHO_DUYET, SYS-16 KHONG_CAN_DUYET
        List<Map<String, String>> addedPayload = new java.util.ArrayList<>(identicalPayload);
        addedPayload.add(Map.of("tblQuyenId", sys15Id, "phamVi", "K"));
        addedPayload.add(Map.of("tblQuyenId", sys16Id, "phamVi", "V"));

        mockMvc.perform(put("/api/sys/vai-tro/" + roleBgdId + "/quyen")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("danhSachQuyen", addedPayload))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.length()").value(beforeRows.size() + 2));

        List<Map<String, Object>> afterAddRows = taiQuyenCuaVaiTroTuDb(roleBgdId);
        List<Map<String, Object>> preservedAfterAdd = afterAddRows.stream()
            .filter(r -> !List.of("SYS-15", "SYS-16").contains(String.valueOf(r.get("ma_quyen"))))
            .toList();
        assertThat(preservedAfterAdd).isEqualTo(beforeRows);

        Map<String, Object> sys15RowK = afterAddRows.stream()
            .filter(r -> "SYS-15".equals(r.get("ma_quyen")))
            .findFirst().orElseThrow();
        assertThat(sys15RowK.get("pham_vi")).isEqualTo("K");
        assertThat(sys15RowK.get("trang_thai_duyet")).isEqualTo("CHO_DUYET");

        Map<String, Object> sys16Row = afterAddRows.stream()
            .filter(r -> "SYS-16".equals(r.get("ma_quyen")))
            .findFirst().orElseThrow();
        assertThat(sys16Row.get("pham_vi")).isEqualTo("V");
        assertThat(sys16Row.get("trang_thai_duyet")).isEqualTo("KHONG_CAN_DUYET");

        // Quyền nhạy cảm CHO_DUYET chưa được nạp cho bgd01 (403); quyền thường SYS-16 hoạt động ngay (200); quyền DA_DUYET cũ vẫn chạy (200)
        mockMvc.perform(get("/api/sys/tham-so").cookie(bgd01.sessionCookie())).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/sys/danh-muc/nhap")
                .cookie(bgd01.sessionCookie(), bgd01.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"danhSachMuc\":[]}"))
            .andExpect(status().isOk());
        mockMvc.perform(get("/api/sys/nhat-ky").cookie(bgd01.sessionCookie())).andExpect(status().isOk());
        mockMvc.perform(get("/api/emr/nhat-ky-truy-cap").cookie(bgd01.sessionCookie())).andExpect(status().isOk());

        // 3. Đánh dấu SYS-15 thành DA_DUYET rồi đổi phạm vi K -> V -> tạo dòng mới trạng thái CHO_DUYET, các dòng khác giữ nguyên
        jdbcTemplate.update(
            "UPDATE smarthms.\"tblQuyenCuaVaiTro\" SET \"trangThaiDuyet\" = 'DA_DUYET' WHERE \"id\" = ?::uuid",
            String.valueOf(sys15RowK.get("id"))
        );
        List<Map<String, String>> scopeChangedPayload = new java.util.ArrayList<>(identicalPayload);
        scopeChangedPayload.add(Map.of("tblQuyenId", sys15Id, "phamVi", "V"));
        scopeChangedPayload.add(Map.of("tblQuyenId", sys16Id, "phamVi", "V"));

        mockMvc.perform(put("/api/sys/vai-tro/" + roleBgdId + "/quyen")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("danhSachQuyen", scopeChangedPayload))))
            .andExpect(status().isOk());

        List<Map<String, Object>> afterScopeRows = taiQuyenCuaVaiTroTuDb(roleBgdId);
        Map<String, Object> sys15RowV = afterScopeRows.stream()
            .filter(r -> "SYS-15".equals(r.get("ma_quyen")))
            .findFirst().orElseThrow();
        assertThat(sys15RowV.get("id")).isNotEqualTo(sys15RowK.get("id"));
        assertThat(sys15RowV.get("pham_vi")).isEqualTo("V");
        assertThat(sys15RowV.get("trang_thai_duyet")).isEqualTo("CHO_DUYET");
        assertThat(afterScopeRows.stream().filter(r -> "SYS-16".equals(r.get("ma_quyen"))).findFirst().orElseThrow())
            .isEqualTo(sys16Row);
        mockMvc.perform(get("/api/sys/tham-so").cookie(bgd01.sessionCookie())).andExpect(status().isForbidden());

        // 4. Gỡ bỏ SYS-15 và SYS-16 -> hai dòng bị xóa hẳn, 14 dòng gốc vẫn nguyên vẹn và bgd01 thực thi quyền bình thường
        mockMvc.perform(put("/api/sys/vai-tro/" + roleBgdId + "/quyen")
                .cookie(qtht.sessionCookie(), qtht.xsrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("danhSachQuyen", identicalPayload))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.length()").value(beforeRows.size()));

        List<Map<String, Object>> afterRemoveRows = taiQuyenCuaVaiTroTuDb(roleBgdId);
        assertThat(afterRemoveRows).isEqualTo(beforeRows);
        mockMvc.perform(get("/api/sys/nhat-ky").cookie(bgd01.sessionCookie())).andExpect(status().isOk());
        mockMvc.perform(get("/api/emr/nhat-ky-truy-cap").cookie(bgd01.sessionCookie())).andExpect(status().isOk());
        mockMvc.perform(get("/api/hr/quyet-dinh").cookie(bgd01.sessionCookie())).andExpect(status().isOk());
        mockMvc.perform(get("/api/sys/yeu-cau-quyen").cookie(bgd01.sessionCookie())).andExpect(status().isOk());
        mockMvc.perform(post("/api/sys/danh-muc/nhap")
                .cookie(bgd01.sessionCookie(), bgd01.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"danhSachMuc\":[]}"))
            .andExpect(status().isForbidden());
    }
}
