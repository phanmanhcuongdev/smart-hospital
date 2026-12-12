package vn.edu.ptit.smarthms.hr;

import jakarta.servlet.http.Cookie;
import vn.edu.ptit.smarthms.hr.service.GiayPhepDaoTaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import vn.edu.ptit.smarthms.hr.service.QuyetDinhDieuChuyenService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Kiểm thử tích hợp 19 UC HR (Slice 3A, 3B, 3C), phân quyền/che CCCD và đồng bộ NOI-HR-SYS-01
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class HrModuleIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.2-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private QuyetDinhDieuChuyenService quyetDinhDieuChuyenService;
    @Autowired
    private GiayPhepDaoTaoService giayPhepDaoTaoService;

    private record AuthSession(Cookie sessionCookie, Cookie xsrfCookie, String csrfToken) {}

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Đăng nhập tài khoản demo và lấy cookie phiên cùng CSRF token cho MockMvc
     */
    private AuthSession loginAs(String username, String password) throws Exception {
        MvcResult csrfRes = mockMvc.perform(get("/api/sys/csrf"))
            .andExpect(status().isOk())
            .andReturn();
        Cookie xsrfCookie = csrfRes.getResponse().getCookie("XSRF-TOKEN");
        assertThat(xsrfCookie).isNotNull();
        String csrfToken = objectMapper.readTree(csrfRes.getResponse().getContentAsString())
            .get("duLieu").get("token").asText();

        MvcResult loginRes = mockMvc.perform(post("/api/sys/dang-nhap")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("tenDangNhap", username, "matKhau", password)))
                .cookie(xsrfCookie)
                .header("X-XSRF-TOKEN", csrfToken))
            .andExpect(status().isOk())
            .andReturn();
        Cookie sessionCookie = loginRes.getResponse().getCookie("SMARTHMS_SESSION");
        assertThat(sessionCookie).isNotNull();
        MvcResult sessionCsrfRes = mockMvc.perform(get("/api/sys/csrf").cookie(sessionCookie, xsrfCookie))
            .andExpect(status().isOk())
            .andReturn();
        Cookie sessionXsrfCookie = sessionCsrfRes.getResponse().getCookie("XSRF-TOKEN");
        if (sessionXsrfCookie == null) sessionXsrfCookie = xsrfCookie;
        String sessionCsrfToken = objectMapper.readTree(sessionCsrfRes.getResponse().getContentAsString())
            .get("duLieu").get("token").asText();
        return new AuthSession(sessionCookie, sessionXsrfCookie, sessionCsrfToken);
    }

    private String createTestEmployee(AuthSession qlns, String tag) throws Exception {
        String[] org = jdbcTemplate.queryForObject("""
            SELECT kp.id::text, vt.id::text FROM smarthms."tblKhoaPhong" kp
            CROSS JOIN LATERAL (SELECT id FROM smarthms."tblViTriViecLam" WHERE "dangDung" = true ORDER BY id LIMIT 1) vt
            WHERE kp."dangHoatDong" = true ORDER BY kp.id LIMIT 1
            """, (rs, rowNum) -> new String[]{rs.getString(1), rs.getString(2)});
        long suffix = Math.abs(System.nanoTime() % 1_000_000_000L);
        MvcResult response = mockMvc.perform(post("/api/hr/nhan-vien")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie()).header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", "NV" + tag + suffix), Map.entry("hoTen", "Fixture " + tag),
                    Map.entry("ngaySinh", "1990-01-01"), Map.entry("gioiTinh", "NU"),
                    Map.entry("soCanCuoc", String.format("079%09d", suffix)),
                    Map.entry("email", tag.toLowerCase() + suffix + "@fixture.test"),
                    Map.entry("khoaPhongId", org[0]), Map.entry("viTriViecLamId", org[1])
                ))))
            .andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(response.getResponse().getContentAsString()).get("duLieu").get("id").asText();
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm tra B1/HR-18 chờ trước ngày hiệu lực, áp dụng bù đúng hạn đúng một lần và tạo event SCH đang chờ
     */
    @Test
    void shouldDeferFutureTransferAndApplyItOnceWhenDueB1Hr18() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        AuthSession bgd = loginAs("bgd01", "SmartHMS@2026");
        String[] employee = jdbcTemplate.queryForObject("""
            SELECT nv.id::text, nv."tblKhoaPhongId"::text, nv."tblViTriViecLamId"::text,
                   target.id::text
            FROM smarthms."tblNhanVien" nv
            CROSS JOIN LATERAL (
                SELECT kp.id FROM smarthms."tblKhoaPhong" kp
                WHERE kp."dangHoatDong" = true AND kp.id <> nv."tblKhoaPhongId"
                ORDER BY kp.id LIMIT 1
            ) target
            WHERE nv."trangThai" = 'DANG_LAM_VIEC' AND nv."tblKhoaPhongId" IS NOT NULL
              AND nv."tblViTriViecLamId" IS NOT NULL
              AND NOT EXISTS (SELECT 1 FROM smarthms."tblTaiKhoan" tk
                  WHERE tk."tblNhanVienId" = nv.id AND tk."tenDangNhap" IN ('qlns01', 'bgd01'))
            ORDER BY nv."maNhanVien" LIMIT 1
            """, (rs, rowNum) -> new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)});
        assertThat(employee).isNotNull();

        LocalDate effective = LocalDate.now().plusDays(1);
        MvcResult transferRes = mockMvc.perform(post("/api/hr/nhan-vien/" + employee[0] + "/dieu-chuyen")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "khoaMoiId", employee[3],
                    "viTriMoiId", employee[2],
                    "ngayHieuLuc", effective.toString(),
                    "lyDo", "Kiểm thử điều chuyển tương lai B1/HR-18",
                    "soQuyetDinh", "QD-B1-FUTURE-" + System.nanoTime()
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.daApDung").value(false))
            .andReturn();
        String decisionId = objectMapper.readTree(transferRes.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();

        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"tblKhoaPhongId\"::text FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, employee[0]))
            .isEqualTo(employee[1]);
        assertThat(jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            Integer.class, decisionId)).isZero();

        jdbcTemplate.update(
            "UPDATE smarthms.\"tblQuyetDinhNhanSu\" SET \"ngayHieuLuc\" = CURRENT_DATE - 1 WHERE id = ?::uuid", decisionId);
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> {
                start.await();
                quyetDinhDieuChuyenService.apDungQuyetDinhDenHan();
                return null;
            });
            var second = executor.submit(() -> {
                start.await();
                quyetDinhDieuChuyenService.apDungQuyetDinhDenHan();
                return null;
            });
            start.countDown();
            first.get(10, TimeUnit.SECONDS);
            second.get(10, TimeUnit.SECONDS);
        }

        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"tblKhoaPhongId\"::text FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, employee[0]))
            .isEqualTo(employee[3]);
        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"trangThai\" FROM smarthms.\"tblQuyetDinhNhanSu\" WHERE id = ?::uuid", String.class, decisionId))
            .isEqualTo("DA_AP_DUNG");
        assertThat(jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            Integer.class, decisionId)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"schTrangThaiGui\" FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            String.class, decisionId)).isEqualTo("CHO_GUI");
        String schJson = jdbcTemplate.queryForObject(
            "SELECT \"schNoiDung\"::text FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            String.class, decisionId);
        JsonNode schPayload = objectMapper.readTree(schJson);
        assertThat(schPayload.get("eventId").asText()).isEqualTo(decisionId + ":SCH");
        assertThat(schPayload.get("nhanVienId").asText()).isEqualTo(employee[0]);
        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"schSoLanThu\" FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            Integer.class, decisionId)).isZero();

        quyetDinhDieuChuyenService.apDungQuyetDinhDenHan();
        assertThat(jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            Integer.class, decisionId)).isEqualTo(1);

        // Khôi phục fixture nhân sự sau khi đã chứng minh áp dụng, tránh làm thay đổi quyền của tài khoản dùng chung.
        jdbcTemplate.update("UPDATE smarthms.\"tblNhanVien\" SET \"tblKhoaPhongId\" = ?::uuid WHERE id = ?::uuid",
            employee[1], employee[0]);

        String hr15EmployeeId = jdbcTemplate.queryForObject("""
            SELECT nv.id::text FROM smarthms."tblNhanVien" nv
            WHERE nv."trangThai" = 'DANG_LAM_VIEC'
              AND nv.id <> ?::uuid
              AND NOT EXISTS (SELECT 1 FROM smarthms."tblTaiKhoan" tk
                  WHERE tk."tblNhanVienId" = nv.id AND tk."tenDangNhap" IN ('qlns01', 'bgd01'))
            ORDER BY nv."maNhanVien" LIMIT 1
            """, String.class, employee[0]);
        String hr15OriginalStatus = jdbcTemplate.queryForObject(
            "SELECT \"trangThai\" FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, hr15EmployeeId);
        MvcResult futureDecision = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-B1-HR15-" + System.nanoTime(),
                    "tblNhanVienId", hr15EmployeeId,
                    "loaiQuyetDinh", "DINH_CHI",
                    "ngayHieuLuc", LocalDate.now().plusDays(1).toString(),
                    "lyDo", "Kiểm thử quyết định bốn mắt hiệu lực tương lai"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String approvedDecisionId = objectMapper.readTree(futureDecision.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();
        // Tạo phiên BGĐ ngay trước bước duyệt để bài thử scheduler đồng thời không dùng lại phiên cũ.
        AuthSession bgdApprover = loginAs("bgd01", "SmartHMS@2026");
        mockMvc.perform(post("/api/hr/quyet-dinh/" + approvedDecisionId + "/duyet")
                .cookie(bgdApprover.sessionCookie(), bgdApprover.xsrfCookie())
                .header("X-XSRF-TOKEN", bgdApprover.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_DUYET"))
            .andExpect(jsonPath("$.duLieu.daApDung").value(false));
        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"trangThai\" FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, hr15EmployeeId))
            .isEqualTo(hr15OriginalStatus);
        assertThat(jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            Integer.class, approvedDecisionId)).isZero();
        jdbcTemplate.update(
            "UPDATE smarthms.\"tblQuyetDinhNhanSu\" SET \"ngayHieuLuc\" = CURRENT_DATE WHERE id = ?::uuid", approvedDecisionId);
        quyetDinhDieuChuyenService.apDungQuyetDinhDenHan();
        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"trangThai\" FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, hr15EmployeeId))
            .isEqualTo("TAM_DINH_CHI");
        assertThat(jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            Integer.class, approvedDecisionId)).isEqualTo(1);
        jdbcTemplate.update("UPDATE smarthms.\"tblNhanVien\" SET \"trangThai\" = ? WHERE id = ?::uuid",
            hr15OriginalStatus, hr15EmployeeId);
        // Đồng bộ HR→SYS đã khóa tài khoản khi đình chỉ; khôi phục để không làm hỏng fixture dùng chung (bs01) cho test sau
        jdbcTemplate.update("UPDATE smarthms.\"tblTaiKhoan\" SET \"trangThai\" = 'HOAT_DONG', \"lyDoKhoa\" = NULL, "
            + "\"soLanSai\" = 0, \"khoaDen\" = NULL WHERE \"tblNhanVienId\" = ?::uuid", hr15EmployeeId);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm tra HR-15 duyệt quyết định tương lai và BGĐ thu hồi bằng HR-16 trước hạn, không đổi nhân sự hay phát event
     */
    @Test
    void shouldRevokeFutureApprovedDecisionBeforeItCanApplyC3() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        AuthSession bgd = loginAs("bgd01", "SmartHMS@2026");
        String employeeId = jdbcTemplate.queryForObject("""
            SELECT id::text FROM smarthms."tblNhanVien"
            WHERE "trangThai" = 'DANG_LAM_VIEC' ORDER BY "maNhanVien" LIMIT 1
            """, String.class);
        String originalStatus = jdbcTemplate.queryForObject(
            "SELECT \"trangThai\" FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, employeeId);

        MvcResult draft = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-C3-FUTURE-" + System.nanoTime(),
                    "tblNhanVienId", employeeId,
                    "loaiQuyetDinh", "DINH_CHI",
                    "ngayHieuLuc", LocalDate.now().plusDays(1).toString(),
                    "lyDo", "Kiểm thử thu hồi quyết định tương lai C3"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String decisionId = objectMapper.readTree(draft.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/hr/quyet-dinh/" + decisionId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_DUYET"))
            .andExpect(jsonPath("$.duLieu.daApDung").value(false));

        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"trangThai\" FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, employeeId))
            .isEqualTo(originalStatus);
        assertThat(jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            Integer.class, decisionId)).isZero();

        mockMvc.perform(post("/api/hr/quyet-dinh/" + decisionId + "/thu-hoi")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("lyDoThuHoi", "Thu hồi trước ngày hiệu lực"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_THU_HOI"));

        jdbcTemplate.update(
            "UPDATE smarthms.\"tblQuyetDinhNhanSu\" SET \"ngayHieuLuc\" = CURRENT_DATE - 1 WHERE id = ?::uuid", decisionId);
        quyetDinhDieuChuyenService.apDungQuyetDinhDenHan();
        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"trangThai\" FROM smarthms.\"tblQuyetDinhNhanSu\" WHERE id = ?::uuid", String.class, decisionId))
            .isEqualTo("DA_THU_HOI");
        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"daApDung\" FROM smarthms.\"tblQuyetDinhNhanSu\" WHERE id = ?::uuid", Boolean.class, decisionId))
            .isFalse();
        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"trangThai\" FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, employeeId))
            .isEqualTo(originalStatus);
        assertThat(jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblQuyetDinhNhanSuId\" = ?::uuid",
            Integer.class, decisionId)).isZero();
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm thử Slice 3A (UC-HR-01..05, 07..09): che CCCD với Trưởng khoa, IDOR, PQ-04, khóa lạc quan và xóa nhập nhầm
     */
    @Test
    void shouldManageOrganizationAndEmployeeProfilesWithScopeAndMasking() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        AuthSession bs01 = loginAs("bs01", "SmartHMS@2026"); // ROLE_TK khoa Nội
        AuthSession qtht = loginAs("qtht01", "SmartHMS@2026");

        // PQ-04: QTHT bị chặn khỏi dữ liệu HR
        mockMvc.perform(get("/api/hr/nhan-vien").cookie(qtht.sessionCookie()))
            .andExpect(status().isForbidden());

        // UC-HR-01 & BR-HR-12: Trưởng khoa thấy nhân viên khoa mình với CCCD đã che ****
        MvcResult tkList = mockMvc.perform(get("/api/hr/nhan-vien?kichThuoc=5").cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        String firstCccd = objectMapper.readTree(tkList.getResponse().getContentAsString())
            .get("duLieu").get("danhSach").get(0).get("soCanCuoc").asText();
        assertThat(firstCccd).startsWith("****");

        // IDOR: Trưởng khoa bs01 bị chặn xem chi tiết nhân viên khoa khác (bs05)
        String bs05EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs05'", String.class);
        mockMvc.perform(get("/api/hr/nhan-vien/" + bs05EmpId).cookie(bs01.sessionCookie()))
            .andExpect(status().isForbidden());

        // UC-HR-07 & UC-HR-08: Tạo khoa phòng trống, chặn ngừng khoa có nhân viên, ngừng khoa trống thành công
        MvcResult kpRes = mockMvc.perform(post("/api/hr/khoa-phong")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"maKhoa\":\"KTEST\",\"tenKhoa\":\"Khoa Kiểm Thử M3\",\"loaiKhoa\":\"LAM_SANG\"}"))
            .andExpect(status().isOk())
            .andReturn();
        String emptyKhoaId = objectMapper.readTree(kpRes.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();

        String khoaNoiId = jdbcTemplate.queryForObject(
            "SELECT \"tblKhoaPhongId\"::text FROM smarthms.\"tblNhanVien\" nv JOIN smarthms.\"tblTaiKhoan\" tk ON tk.\"tblNhanVienId\" = nv.\"id\" WHERE tk.\"tenDangNhap\" = 'bs01'",
            String.class);
        mockMvc.perform(post("/api/hr/khoa-phong/" + khoaNoiId + "/ngung")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken()))
            .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/hr/khoa-phong/" + emptyKhoaId + "/ngung")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.dangHoatDong").value(false));

        // UC-HR-09: Quản lý vị trí việc làm
        MvcResult vtRes = mockMvc.perform(post("/api/hr/vi-tri")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"maViTri\":\"VTTEST\",\"tenViTri\":\"Bác sĩ kiểm thử M3\",\"canGiayPhep\":true,\"vaiTroMacDinh\":\"ROLE_BS\"}"))
            .andExpect(status().isOk())
            .andReturn();
        String viTriId = objectMapper.readTree(vtRes.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();

        // UC-HR-02, 03, 04, 05: Thêm nhân viên, sửa lạc quan 409, xem chi tiết và xóa nhập nhầm
        mockMvc.perform(post("/api/hr/nhan-vien")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", "NVHRFUTURE"), Map.entry("hoTen", "Nhân viên ngày sinh tương lai"),
                    Map.entry("ngaySinh", LocalDate.now().plusDays(1).toString()), Map.entry("gioiTinh", "NU"),
                    Map.entry("soCanCuoc", "079194003399"), Map.entry("email", "future.birth@quangmanh.vn"),
                    Map.entry("khoaPhongId", khoaNoiId), Map.entry("viTriViecLamId", viTriId)
                ))))
            .andExpect(status().is4xxClientError());
        MvcResult nvCreate = mockMvc.perform(post("/api/hr/nhan-vien")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", "NVHR301"),
                    Map.entry("hoTen", "Phạm Nguyễn Thảo Nguyên"),
                    Map.entry("ngaySinh", "1994-08-20"),
                    Map.entry("gioiTinh", "NU"),
                    Map.entry("soCanCuoc", "079194003301"),
                    Map.entry("email", "nguyen.pnt@quangmanh.vn"),
                    Map.entry("soDienThoai", "0912345301"),
                    Map.entry("khoaPhongId", khoaNoiId),
                    Map.entry("viTriViecLamId", viTriId)
                ))))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode createdNv = objectMapper.readTree(nvCreate.getResponse().getContentAsString()).get("duLieu");
        String newNvId = createdNv.get("id").asText();
        int pb = createdNv.get("phienBan").asInt();

        mockMvc.perform(put("/api/hr/nhan-vien/" + newNvId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", "NVHR301"), Map.entry("hoTen", "Phạm Nguyễn Thảo Nguyên"),
                    Map.entry("ngaySinh", LocalDate.now().plusDays(1).toString()), Map.entry("gioiTinh", "NU"),
                    Map.entry("soCanCuoc", "079194003301"), Map.entry("email", "nguyen.pnt@quangmanh.vn"),
                    Map.entry("khoaPhongId", khoaNoiId), Map.entry("viTriViecLamId", viTriId), Map.entry("phienBan", pb)
                ))))
            .andExpect(status().is4xxClientError());

        // Xem chi tiết hồ sơ (UC-HR-05) - có 1 quá trình công tác ban đầu, CCCD không che với QLNS
        mockMvc.perform(get("/api/hr/nhan-vien/" + newNvId).cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.nhanVien.soCanCuoc").value("079194003301"))
            .andExpect(jsonPath("$.duLieu.quaTrinhCongTac.length()").value(1));

        // Sai phienBan -> 409 Conflict (UC-HR-03)
        mockMvc.perform(put("/api/hr/nhan-vien/" + newNvId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", "NVHR301"),
                    Map.entry("hoTen", "Phạm Nguyễn Thảo Nguyên"),
                    Map.entry("ngaySinh", "1994-08-20"),
                    Map.entry("gioiTinh", "NU"),
                    Map.entry("soCanCuoc", "079194003301"),
                    Map.entry("email", "nguyen.pnt@quangmanh.vn"),
                    Map.entry("khoaPhongId", khoaNoiId),
                    Map.entry("viTriViecLamId", viTriId),
                    Map.entry("phienBan", pb + 5)
                ))))
            .andExpect(status().isConflict());

        // Chặn xóa nhân viên đã có tài khoản/dữ liệu (BR-HR-02)
        mockMvc.perform(delete("/api/hr/nhan-vien/" + bs05EmpId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken()))
            .andExpect(status().isBadRequest());

        // Xóa nhân viên vừa nhập nhầm thành công (UC-HR-04)
        mockMvc.perform(delete("/api/hr/nhan-vien/" + newNvId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken()))
            .andExpect(status().isOk());
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm thử Slice 3B (UC-HR-06, 10..13): hợp đồng, giấy phép TU_CHOI/THU_HOI, mốc 90/30/7 ngày và CME
     */
    @Test
    void shouldManageContractsLicensesWithTuChoiAndExpiryThresholds() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        String bs02EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class);

        String contractEmpId = bs02EmpId;
        String existingContractId = jdbcTemplate.queryForObject("""
            SELECT id::text FROM smarthms."tblHopDongLaoDong"
            WHERE "tblNhanVienId" = ?::uuid AND "trangThai" = 'HIEU_LUC'
            ORDER BY "tuNgay" DESC LIMIT 1
            """, String.class, bs02EmpId);
        mockMvc.perform(post("/api/hr/hop-dong/" + existingContractId + "/cham-dut")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lyDoChamDut\":\"Đóng hợp đồng seed trong fixture kiểm thử vòng đời\"}"))
            .andExpect(status().isOk());

        // UC-HR-06: Lưu và chấm dứt hợp đồng lao động
        MvcResult hdRes = mockMvc.perform(post("/api/hr/nhan-vien/" + contractEmpId + "/hop-dong")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soHopDong", "HD-M3-001",
                    "loaiHopDong", "XAC_DINH_THOI_HAN",
                    "ngayKy", LocalDate.now().toString(),
                    "tuNgay", LocalDate.now().toString(),
                    "denNgay", LocalDate.now().plusYears(1).toString()
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String hdId = objectMapper.readTree(hdRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/hr/hop-dong/" + hdId + "/cham-dut")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lyDoChamDut\":\"Chuyển đổi loại hợp đồng không xác định thời hạn\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("CHAM_DUT"));

        // UC-HR-10 & UC-HR-11: Ghi giấy phép -> CHO_XAC_MINH -> TU_CHOI (DEV-001) -> THU_HOI
        mockMvc.perform(post("/api/hr/nhan-vien/" + bs02EmpId + "/giay-phep")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soGiayPhep", "CCHN-FUTURE-" + (System.nanoTime() % 100000),
                    "phamViHanhNghe", "B10 ngày cấp tương lai",
                    "noiCap", "Bộ Y tế",
                    "ngayCap", LocalDate.now().plusDays(1).toString(),
                    "ngayHetHan", LocalDate.now().plusYears(3).toString()
                ))))
            .andExpect(status().is4xxClientError());

        MvcResult gpRes = mockMvc.perform(post("/api/hr/nhan-vien/" + bs02EmpId + "/giay-phep")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soGiayPhep", "CCHN-M3-001",
                    "phamViHanhNghe", "Khám chữa bệnh Nội khoa",
                    "noiCap", "Bộ Y tế",
                    "ngayCap", LocalDate.now().toString(),
                    "ngayHetHan", LocalDate.now().plusYears(3).toString()
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThaiXacMinh").value("CHO_XAC_MINH"))
            .andReturn();
        String gpId = objectMapper.readTree(gpRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // Từ chối không nhập lý do -> 400
        mockMvc.perform(post("/api/hr/giay-phep/" + gpId + "/xac-minh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"trangThaiXacMinh\":\"TU_CHOI\"}"))
            .andExpect(status().isBadRequest());

        // Từ chối hợp lệ với TU_CHOI
        mockMvc.perform(post("/api/hr/giay-phep/" + gpId + "/xac-minh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"trangThaiXacMinh\":\"TU_CHOI\",\"lyDo\":\"Bản scan mờ số hiệu\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThaiXacMinh").value("TU_CHOI"));

        // UC-HR-12: Kiểm tra cảnh báo giấy phép sắp hết hạn tại mốc 7, 30, 90 ngày (từ seed V3)
        MvcResult exp7 = mockMvc.perform(get("/api/hr/giay-phep/sap-het-han?mocNgay=7").cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        int count7 = objectMapper.readTree(exp7.getResponse().getContentAsString())
            .get("duLieu").get("tongSoPhanTu").asInt();
        MvcResult exp30 = mockMvc.perform(get("/api/hr/giay-phep/sap-het-han?mocNgay=30").cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        int count30 = objectMapper.readTree(exp30.getResponse().getContentAsString())
            .get("duLieu").get("tongSoPhanTu").asInt();
        MvcResult exp90 = mockMvc.perform(get("/api/hr/giay-phep/sap-het-han?mocNgay=90").cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        int count90 = objectMapper.readTree(exp90.getResponse().getContentAsString())
            .get("duLieu").get("tongSoPhanTu").asInt();

        assertThat(count7).isGreaterThanOrEqualTo(1);
        assertThat(count30).isGreaterThan(count7);
        assertThat(count90).isGreaterThan(count30);

        // UC-HR-13: Ghi đào tạo liên tục và cộng dồn số tiết CME
        mockMvc.perform(post("/api/hr/nhan-vien/" + bs02EmpId + "/dao-tao")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tenKhoaHoc", "Cập nhật hồi sức cấp cứu tim mạch",
                    "donViToChuc", "Bệnh viện Bạch Mai",
                    "tuNgay", LocalDate.now().minusDays(10).toString(),
                    "denNgay", LocalDate.now().minusDays(5).toString(),
                    "soTiet", 24,
                    "soChungChi", "CME-2026-001"
                ))))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/hr/nhan-vien/" + bs02EmpId).cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.tongSoTietCme").value(org.hamcrest.Matchers.greaterThanOrEqualTo(24)));
    }

    @Test
    void b4ShouldRejectOverlapsAllowUnboundedAndValidateRenewalWithConcurrentRequests() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        String permanentEmployee = createTestEmployee(qlns, "B4A");
        mockMvc.perform(post("/api/hr/nhan-vien/" + permanentEmployee + "/hop-dong")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie()).header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soHopDong", "B4-OPEN-" + System.nanoTime(), "loaiHopDong", "KHONG_XAC_DINH_THOI_HAN",
                    "ngayKy", LocalDate.now().toString(), "tuNgay", LocalDate.now().toString()
                ))))
            .andExpect(status().isOk());
        for (String noEnd : List.of("2028-01-01", "2029-01-01")) {
            mockMvc.perform(post("/api/hr/nhan-vien/" + permanentEmployee + "/hop-dong")
                    .cookie(qlns.sessionCookie(), qlns.xsrfCookie()).header("X-XSRF-TOKEN", qlns.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "soHopDong", "B4-OVERLAP-" + System.nanoTime(), "loaiHopDong", "XAC_DINH_THOI_HAN",
                        "ngayKy", LocalDate.now().toString(), "tuNgay", noEnd, "denNgay", "2030-01-01"
                    ))))
                .andExpect(status().isConflict());
        }

        String renewalEmployee = createTestEmployee(qlns, "B4B");
        LocalDate parentEnd = LocalDate.now().plusDays(14);
        MvcResult parent = mockMvc.perform(post("/api/hr/nhan-vien/" + renewalEmployee + "/hop-dong")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie()).header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soHopDong", "B4-PARENT-" + System.nanoTime(), "loaiHopDong", "XAC_DINH_THOI_HAN",
                    "ngayKy", LocalDate.now().toString(), "tuNgay", LocalDate.now().toString(), "denNgay", parentEnd.toString()
                ))))
            .andExpect(status().isOk()).andReturn();
        String parentId = objectMapper.readTree(parent.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        String renewalBody = objectMapper.writeValueAsString(Map.of(
            "soHopDong", "B4-RENEW-" + System.nanoTime(), "loaiHopDong", "XAC_DINH_THOI_HAN",
            "ngayKy", LocalDate.now().toString(), "tuNgay", parentEnd.plusDays(1).toString(),
            "denNgay", parentEnd.plusYears(1).toString()
        ));
        Map<String, Object> wrongParentBody = new java.util.HashMap<>(objectMapper.readValue(renewalBody, Map.class));
        wrongParentBody.put("soHopDong", "B4-WRONG-" + System.nanoTime());
        wrongParentBody.put("hopDongGocId", java.util.UUID.randomUUID().toString());
        mockMvc.perform(post("/api/hr/nhan-vien/" + renewalEmployee + "/hop-dong")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie()).header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(wrongParentBody)))
            .andExpect(status().is4xxClientError());
        Map<String, Object> validRenewalBody = new java.util.HashMap<>(objectMapper.readValue(renewalBody, Map.class));
        validRenewalBody.put("hopDongGocId", parentId);
        mockMvc.perform(post("/api/hr/nhan-vien/" + renewalEmployee + "/hop-dong")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie()).header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(validRenewalBody)))
            .andExpect(status().isOk());
        assertThat(jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblHopDongLaoDong\" WHERE \"tblNhanVienId\" = ?::uuid",
            Integer.class, renewalEmployee)).isEqualTo(2);

        String concurrentEmployee = createTestEmployee(qlns, "B4C");
        String concurrentBodyA = objectMapper.writeValueAsString(Map.of(
            "soHopDong", "B4-CONC-A-" + System.nanoTime(), "loaiHopDong", "XAC_DINH_THOI_HAN",
            "ngayKy", LocalDate.now().toString(), "tuNgay", LocalDate.now().plusDays(30).toString(), "denNgay", LocalDate.now().plusYears(1).toString()
        ));
        String concurrentBodyB = concurrentBodyA.replace("B4-CONC-A-", "B4-CONC-B-");
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> {
                start.await();
                return mockMvc.perform(post("/api/hr/nhan-vien/" + concurrentEmployee + "/hop-dong")
                    .cookie(qlns.sessionCookie(), qlns.xsrfCookie()).header("X-XSRF-TOKEN", qlns.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON).content(concurrentBodyA)).andReturn().getResponse().getStatus();
            });
            var second = executor.submit(() -> {
                start.await();
                return mockMvc.perform(post("/api/hr/nhan-vien/" + concurrentEmployee + "/hop-dong")
                    .cookie(qlns.sessionCookie(), qlns.xsrfCookie()).header("X-XSRF-TOKEN", qlns.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON).content(concurrentBodyB)).andReturn().getResponse().getStatus();
            });
            start.countDown();
            assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                .containsExactlyInAnyOrder(200, 409);
        }
        assertThat(jdbcTemplate.queryForObject("""
            SELECT count(*) FROM smarthms."tblHopDongLaoDong" WHERE "tblNhanVienId" = ?::uuid AND "trangThai" = 'HIEU_LUC'
            """, Integer.class, concurrentEmployee)).isEqualTo(1);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm thử Slice 3C (UC-HR-14..19) & NOI-HR-SYS-01: duyệt V4 khóa phiên tức thời, điều chuyển thu hồi vai trò khoa cũ và báo cáo
     */
    @Test
    void shouldEnforceFourEyesDecisionsSyncEventsToSysAndGenerateReport() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        AuthSession bgd = loginAs("bgd01", "SmartHMS@2026");
        AuthSession dd04 = loginAs("dd04", "SmartHMS@2026");
        AuthSession bs03 = loginAs("bs03", "SmartHMS@2026");

        String dd04EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'dd04'", String.class);
        String bs03EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs03'", String.class);

        // UC-HR-14: QLNS soạn quyết định nghỉ việc cho dd04
        MvcResult qdRes = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-NV-M3-01",
                    "tblNhanVienId", dd04EmpId,
                    "loaiQuyetDinh", "NGHI_VIEC",
                    "ngayHieuLuc", LocalDate.now().toString(),
                    "lyDo", "Nghỉ việc theo nguyện vọng cá nhân"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DU_THAO"))
            .andReturn();
        String qdId = objectMapper.readTree(qdRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // QLNS không được quyền duyệt (HR-15 chỉ BGĐ)
        mockMvc.perform(post("/api/hr/quyet-dinh/" + qdId + "/duyet")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isForbidden());

        // UC-HR-15 + NOI-HR-SYS-01: BGĐ duyệt -> dd04 thành DA_NGHI_VIEC, tài khoản DA_KHOA, phiên cũ mất hiệu lực 401
        mockMvc.perform(post("/api/hr/quyet-dinh/" + qdId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_AP_DUNG"))
            .andExpect(jsonPath("$.duLieu.daApDung").value(true));

        mockMvc.perform(get("/api/sys/tai-khoan/cua-toi").cookie(dd04.sessionCookie()))
            .andExpect(status().isUnauthorized());

        // Kiểm tra UC-HR-16: Soạn và thu hồi quyết định
        MvcResult qd2Res = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-DC-M3-02",
                    "tblNhanVienId", bs03EmpId,
                    "loaiQuyetDinh", "DINH_CHI",
                    "ngayHieuLuc", LocalDate.now().toString(),
                    "lyDo", "Dự thảo kiểm thử thu hồi"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String qd2Id = objectMapper.readTree(qd2Res.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/hr/quyet-dinh/" + qd2Id + "/thu-hoi")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lyDoThuHoi\":\"Hủy dự thảo không áp dụng\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_THU_HOI"));

        // UC-HR-17: Ghi khen thưởng kỷ luật
        mockMvc.perform(post("/api/hr/nhan-vien/" + bs03EmpId + "/khen-thuong-ky-luat")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "loai", "KHEN_THUONG",
                    "hinhThuc", "Giấy khen Giám đốc Bệnh viện",
                    "soQuyetDinh", "QD-KT-2026-01",
                    "ngayQuyetDinh", LocalDate.now().toString(),
                    "lyDo", "Hoàn thành xuất sắc công tác trực cấp cứu"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.loai").value("KHEN_THUONG"));

        // UC-HR-18 + NOI-HR-SYS-01: Điều chuyển bs03 sang khoa khác -> hủy phiên cũ & thu hồi vai trò khoa cũ
        String targetKhoaId = jdbcTemplate.queryForObject(
            "SELECT \"id\"::text FROM smarthms.\"tblKhoaPhong\" WHERE \"dangHoatDong\" = true AND \"id\" <> "
                + "(SELECT \"tblKhoaPhongId\" FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid) LIMIT 1",
            String.class, bs03EmpId);
        String targetViTriId = jdbcTemplate.queryForObject(
            "SELECT \"tblViTriViecLamId\"::text FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid",
            String.class, bs03EmpId);

        mockMvc.perform(post("/api/hr/nhan-vien/" + bs03EmpId + "/dieu-chuyen")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "khoaMoiId", targetKhoaId,
                    "viTriMoiId", targetViTriId,
                    "ngayHieuLuc", LocalDate.now().toString(),
                    "lyDo", "Bổ sung bác sĩ cho khoa mới",
                    "soQuyetDinh", "QD-DC-2026-99"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.khoaPhongId").value(targetKhoaId));

        mockMvc.perform(get("/api/sys/tai-khoan/cua-toi").cookie(bs03.sessionCookie()))
            .andExpect(status().isUnauthorized());

        // UC-HR-19: Báo cáo nhân lực và xuất CSV
        mockMvc.perform(get("/api/hr/bao-cao/nhan-luc").cookie(bgd.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.tongNhanVien").isNumber())
            .andExpect(jsonPath("$.duLieu.theoKhoa").isArray());

        mockMvc.perform(get("/api/hr/bao-cao/nhan-luc/xuat").cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString("text/csv")));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Hồi quy UAT HR 2026-12-10: trạng thái hồ sơ mới, che dữ liệu Trưởng khoa, giấy phép TU_CHOI không xác minh lại, quyết định hiệu lực tương lai DA_DUYET
     */
    @Test
    void shouldEnforceHrUatRegressionRules() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        AuthSession bgd = loginAs("bgd01", "SmartHMS@2026");
        AuthSession bs01 = loginAs("bs01", "SmartHMS@2026");
        String bs02EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class);
        String bs02KhoaId = jdbcTemplate.queryForObject(
            "SELECT \"tblKhoaPhongId\"::text FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs02EmpId);
        String bs02ViTriId = jdbcTemplate.queryForObject(
            "SELECT \"tblViTriViecLamId\"::text FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs02EmpId);

        // BR-HR-12: Trưởng khoa không tìm được nhân viên bằng đoạn CCCD và chi tiết bị rút gọn
        mockMvc.perform(get("/api/hr/nhan-vien?tuKhoa=0010755486").cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.tongSoPhanTu").value(0));
        mockMvc.perform(get("/api/hr/nhan-vien/" + bs02EmpId).cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.diaChi").value(org.hamcrest.Matchers.nullValue()))
            .andExpect(jsonPath("$.duLieu.nhanVien.email").value("***@***"))
            .andExpect(jsonPath("$.duLieu.hopDong.length()").value(0))
            .andExpect(jsonPath("$.duLieu.khenThuongKyLuat.length()").value(0));

        // BR-HR-08: client gửi DA_NGHI_VIEC vẫn bị ép CHO_NHAN_VIEC
        MvcResult nvRes = mockMvc.perform(post("/api/hr/nhan-vien")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", "NVHRUAT1"),
                    Map.entry("hoTen", "Nhân Viên UAT Hồi Quy"),
                    Map.entry("ngaySinh", "1995-01-15"),
                    Map.entry("gioiTinh", "NAM"),
                    Map.entry("soCanCuoc", "001095009901"),
                    Map.entry("khoaPhongId", bs02KhoaId),
                    Map.entry("viTriViecLamId", bs02ViTriId),
                    Map.entry("trangThai", "DA_NGHI_VIEC")
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_NHAN_VIEC"))
            .andReturn();
        String nvId = objectMapper.readTree(nvRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // BR-HR-08: TIEP_NHAN hợp lệ từ CHO_NHAN_VIEC, DINH_CHI từ CHO_NHAN_VIEC bị chặn
        mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-UAT-DC-01", "tblNhanVienId", nvId, "loaiQuyetDinh", "DINH_CHI",
                    "ngayHieuLuc", LocalDate.now().toString(), "lyDo", "Kiểm thử chuyển trạng thái không hợp lệ"))))
            .andExpect(status().isBadRequest());

        // UC-HR-15: quyết định hiệu lực tương lai duyệt xong ở DA_DUYET, chưa áp dụng, thu hồi được
        MvcResult qdRes = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-UAT-NV-01", "tblNhanVienId", nvId, "loaiQuyetDinh", "NGHI_VIEC",
                    "ngayHieuLuc", LocalDate.now().plusDays(30).toString(), "lyDo", "Nghỉ việc hiệu lực tương lai"))))
            .andExpect(status().isOk())
            .andReturn();
        String qdId = objectMapper.readTree(qdRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/hr/quyet-dinh/" + qdId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_DUYET"))
            .andExpect(jsonPath("$.duLieu.daApDung").value(false));
        mockMvc.perform(get("/api/hr/nhan-vien/" + nvId).cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.nhanVien.trangThai").value("CHO_NHAN_VIEC"));
        mockMvc.perform(post("/api/hr/quyet-dinh/" + qdId + "/thu-hoi")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lyDoThuHoi\":\"Hủy quyết định chưa áp dụng\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_THU_HOI"));

        // UC-HR-11: giấy phép đã TU_CHOI không xác minh lại thành DA_XAC_MINH được
        MvcResult gpRes = mockMvc.perform(post("/api/hr/nhan-vien/" + bs02EmpId + "/giay-phep")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soGiayPhep", "CCHN-UAT-001", "phamViHanhNghe", "Khám chữa bệnh Nội khoa",
                    "ngayCap", LocalDate.now().minusYears(1).toString(),
                    "ngayHetHan", LocalDate.now().plusYears(3).toString()))))
            .andExpect(status().isOk())
            .andReturn();
        String gpId = objectMapper.readTree(gpRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/hr/giay-phep/" + gpId + "/xac-minh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"trangThaiXacMinh\":\"TU_CHOI\",\"lyDo\":\"Hồ sơ không hợp lệ\"}"))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/hr/giay-phep/" + gpId + "/xac-minh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"trangThaiXacMinh\":\"DA_XAC_MINH\"}"))
            .andExpect(status().isBadRequest());
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Hồi quy AUD-01/02/05: chặn oracle CCCD qua API phụ trợ, Trưởng khoa chỉ xem giấy phép sắp hết hạn, sửa/xóa/trả lại dự thảo quyết định
     */
    @Test
    void shouldFixAud010205LookupLicenseScopeAndDraftDecisions() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        AuthSession bgd = loginAs("bgd01", "SmartHMS@2026");
        AuthSession bs01 = loginAs("bs01", "SmartHMS@2026");
        AuthSession qtht = loginAs("qtht01", "SmartHMS@2026");
        String bs02EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class);
        String bs02Cccd = jdbcTemplate.queryForObject(
            "SELECT \"soCanCuoc\" FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs02EmpId);
        String bs02Ma = jdbcTemplate.queryForObject(
            "SELECT \"maNhanVien\" FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs02EmpId);
        String bs02KhoaId = jdbcTemplate.queryForObject(
            "SELECT \"tblKhoaPhongId\"::text FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs02EmpId);
        String bs02ViTriId = jdbcTemplate.queryForObject(
            "SELECT \"tblViTriViecLamId\"::text FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs02EmpId);
        String doanCccd = bs02Cccd.substring(3, 11);

        // AUD-01: Trưởng khoa gõ đoạn CCCD qua API phụ trợ SYS/EMR không khớp, tìm theo mã vẫn được
        mockMvc.perform(get("/api/sys/tra-cuu/nhan-vien?tuKhoa=" + doanCccd).cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.tongSoPhanTu").value(0));
        mockMvc.perform(get("/api/emr/bac-si?tuKhoa=" + doanCccd).cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.tongSoPhanTu").value(0));
        mockMvc.perform(get("/api/sys/tra-cuu/nhan-vien?tuKhoa=" + bs02Ma).cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.tongSoPhanTu").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
        // AUD-01: QTHT bị chặn khỏi API tra cứu nhân sự, QLNS toàn viện vẫn tìm theo CCCD được
        mockMvc.perform(get("/api/sys/tra-cuu/nhan-vien?tuKhoa=" + bs02Ma).cookie(qtht.sessionCookie()))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/sys/tra-cuu/nhan-vien?tuKhoa=" + doanCccd).cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.tongSoPhanTu").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        // AUD-02: giấy phép chờ xác minh sắp hết hạn không lộ với Trưởng khoa qua API phụ trợ
        MvcResult gpChoRes = mockMvc.perform(post("/api/hr/nhan-vien/" + bs02EmpId + "/giay-phep")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soGiayPhep", "CCHN-AUD02-CHO", "phamViHanhNghe", "Khám chữa bệnh Nội khoa",
                    "ngayCap", LocalDate.now().minusYears(1).toString(),
                    "ngayHetHan", LocalDate.now().plusDays(30).toString()))))
            .andExpect(status().isOk())
            .andReturn();
        assertThat(objectMapper.readTree(gpChoRes.getResponse().getContentAsString())
            .get("duLieu").get("trangThaiXacMinh").asText()).isEqualTo("CHO_XAC_MINH");
        mockMvc.perform(get("/api/hr/giay-phep?trangThai=CHO_XAC_MINH&kichThuoc=50").cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.tongSoPhanTu").value(0));
        MvcResult gpTkRes = mockMvc.perform(get("/api/hr/giay-phep?kichThuoc=50").cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode gpTkList = objectMapper.readTree(gpTkRes.getResponse().getContentAsString())
            .get("duLieu").get("danhSach");
        for (JsonNode gp : gpTkList) {
            assertThat(gp.get("trangThaiXacMinh").asText()).isEqualTo("DA_XAC_MINH");
            assertThat(LocalDate.parse(gp.get("ngayHetHan").asText()))
                .isBetween(LocalDate.now(), LocalDate.now().plusDays(90));
        }
        mockMvc.perform(get("/api/hr/giay-phep?trangThai=CHO_XAC_MINH&kichThuoc=50").cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.tongSoPhanTu").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        // AUD-05: tạo nhân viên, tiếp nhận, soạn dự thảo đình chỉ hiệu lực tương lai
        MvcResult nvRes = mockMvc.perform(post("/api/hr/nhan-vien")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", "NVAUD05"),
                    Map.entry("hoTen", "Nhân Viên AUD05"),
                    Map.entry("ngaySinh", "1996-02-20"),
                    Map.entry("gioiTinh", "NU"),
                    Map.entry("soCanCuoc", "001096009905"),
                    Map.entry("khoaPhongId", bs02KhoaId),
                    Map.entry("viTriViecLamId", bs02ViTriId)))))
            .andExpect(status().isOk())
            .andReturn();
        String nvId = objectMapper.readTree(nvRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        MvcResult tnRes = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-AUD05-TN", "tblNhanVienId", nvId, "loaiQuyetDinh", "TIEP_NHAN",
                    "ngayHieuLuc", LocalDate.now().toString(), "lyDo", "Tiếp nhận nhân viên AUD05"))))
            .andExpect(status().isOk())
            .andReturn();
        String tnId = objectMapper.readTree(tnRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/hr/quyet-dinh/" + tnId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_AP_DUNG"));
        // Quyết định đã áp dụng không sửa/xóa được
        mockMvc.perform(put("/api/hr/quyet-dinh/" + tnId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-AUD05-TN", "tblNhanVienId", nvId, "loaiQuyetDinh", "TIEP_NHAN",
                    "ngayHieuLuc", LocalDate.now().toString(), "lyDo", "Sửa quyết định đã áp dụng"))))
            .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/hr/quyet-dinh/" + tnId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken()))
            .andExpect(status().isBadRequest());

        MvcResult dcRes = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-AUD05-DC", "tblNhanVienId", nvId, "loaiQuyetDinh", "DINH_CHI",
                    "ngayHieuLuc", LocalDate.now().plusDays(10).toString(), "lyDo", "Đình chỉ dự thảo AUD05"))))
            .andExpect(status().isOk())
            .andReturn();
        String dcId = objectMapper.readTree(dcRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // AUD-05: BGĐ Trả lại giữ DU_THAO kèm ý kiến, QLNS sửa tiếp được
        mockMvc.perform(post("/api/hr/quyet-dinh/" + dcId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":false,\"traLai\":true,\"lyDoThuHoi\":\"Bổ sung căn cứ đình chỉ\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DU_THAO"))
            .andExpect(jsonPath("$.duLieu.lyDoThuHoi").value("Bổ sung căn cứ đình chỉ"));
        mockMvc.perform(put("/api/hr/quyet-dinh/" + dcId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-AUD05-DC", "tblNhanVienId", nvId, "loaiQuyetDinh", "DINH_CHI",
                    "ngayHieuLuc", LocalDate.now().plusDays(20).toString(),
                    "lyDo", "Đình chỉ dự thảo AUD05 đã bổ sung căn cứ"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DU_THAO"))
            .andExpect(jsonPath("$.duLieu.lyDoThuHoi").value(org.hamcrest.Matchers.nullValue()));
        mockMvc.perform(post("/api/hr/quyet-dinh/" + dcId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_DUYET"));
        // Đã duyệt chờ áp dụng không sửa/xóa được, thu hồi theo UC-HR-16
        mockMvc.perform(delete("/api/hr/quyet-dinh/" + dcId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken()))
            .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/hr/quyet-dinh/" + dcId + "/thu-hoi")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lyDoThuHoi\":\"Hủy đình chỉ AUD05\"}"))
            .andExpect(status().isOk());

        // AUD-05: xóa được dự thảo của chính người soạn
        MvcResult nvDraftRes = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-AUD05-XOA", "tblNhanVienId", nvId, "loaiQuyetDinh", "NGHI_VIEC",
                    "ngayHieuLuc", LocalDate.now().plusDays(15).toString(), "lyDo", "Dự thảo sẽ xóa AUD05"))))
            .andExpect(status().isOk())
            .andReturn();
        String xoaId = objectMapper.readTree(nvDraftRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        mockMvc.perform(delete("/api/hr/quyet-dinh/" + xoaId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken()))
            .andExpect(status().isOk());
        mockMvc.perform(delete("/api/hr/quyet-dinh/" + xoaId)
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken()))
            .andExpect(status().isNotFound());
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Hồi quy UAT-HR-04/05: duyệt khen thưởng V4 bởi Ban Giám đốc, chặn tự duyệt và duyệt lại, xuất XLSX thật và CSV vẫn đúng
     */
    @Test
    void shouldApproveRewardFourEyesAndExportRealXlsx() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        AuthSession bgd = loginAs("bgd01", "SmartHMS@2026");
        String bs02EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class);

        // QLNS lập khen thưởng -> Chờ duyệt, chưa có người ký
        MvcResult ktRes = mockMvc.perform(post("/api/hr/nhan-vien/" + bs02EmpId + "/khen-thuong-ky-luat")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "loai", "KHEN_THUONG",
                    "hinhThuc", "Giấy khen UAT-HR-04",
                    "soQuyetDinh", "QD-KT-UAT04-01",
                    "ngayQuyetDinh", LocalDate.now().toString(),
                    "lyDo", "Hoàn thành tốt nhiệm vụ UAT-HR-04"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_DUYET"))
            .andExpect(jsonPath("$.duLieu.tenNguoiKy").value(org.hamcrest.Matchers.nullValue()))
            .andReturn();
        String ktId = objectMapper.readTree(ktRes.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();

        // QLNS không có quyền HR-15 nên không tự duyệt được
        mockMvc.perform(post("/api/hr/khen-thuong-ky-luat/" + ktId + "/duyet")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isForbidden());

        // Ban Giám đốc lập bản ghi của mình thì bị bốn mắt V4 chặn tự duyệt
        MvcResult ktBgdRes = mockMvc.perform(post("/api/hr/nhan-vien/" + bs02EmpId + "/khen-thuong-ky-luat")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "loai", "KHEN_THUONG",
                    "hinhThuc", "Giấy khen tự lập UAT-HR-04",
                    "soQuyetDinh", "QD-KT-UAT04-02",
                    "ngayQuyetDinh", LocalDate.now().toString(),
                    "lyDo", "Kiểm tra chặn tự duyệt V4"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String ktBgdId = objectMapper.readTree(ktBgdRes.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/hr/khen-thuong-ky-luat/" + ktBgdId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isForbidden());

        // Ban Giám đốc duyệt bản ghi của QLNS -> Đã duyệt, người duyệt là người ký
        mockMvc.perform(post("/api/hr/khen-thuong-ky-luat/" + ktId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_DUYET"))
            .andExpect(jsonPath("$.duLieu.tenNguoiDuyet").isNotEmpty())
            .andExpect(jsonPath("$.duLieu.tenNguoiKy").isNotEmpty())
            .andExpect(jsonPath("$.duLieu.ngayDuyet").isNotEmpty());

        // Duyệt lại bản ghi đã duyệt bị chặn
        mockMvc.perform(post("/api/hr/khen-thuong-ky-luat/" + ktId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isBadRequest());

        // Từ chối phải có lý do; từ chối xong không duyệt lại được
        MvcResult kt2Res = mockMvc.perform(post("/api/hr/nhan-vien/" + bs02EmpId + "/khen-thuong-ky-luat")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "loai", "KY_LUAT",
                    "hinhThuc", "Khiển trách UAT-HR-04",
                    "soQuyetDinh", "QD-KL-UAT04-03",
                    "ngayQuyetDinh", LocalDate.now().toString(),
                    "lyDo", "Kiểm tra luồng từ chối"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String kt2Id = objectMapper.readTree(kt2Res.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/hr/khen-thuong-ky-luat/" + kt2Id + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":false}"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/hr/khen-thuong-ky-luat/" + kt2Id + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":false,\"lyDoTuChoi\":\"Chưa đủ căn cứ UAT-HR-04\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("TU_CHOI"))
            .andExpect(jsonPath("$.duLieu.lyDoTuChoi").value("Chưa đủ căn cứ UAT-HR-04"));
        mockMvc.perform(post("/api/hr/khen-thuong-ky-luat/" + kt2Id + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.xsrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true}"))
            .andExpect(status().isBadRequest());

        // UAT-HR-05: xuất XLSX là tệp ZIP/OOXML thật, đọc lại được sheet và đủ dòng tổng hợp
        MvcResult xlsxRes = mockMvc.perform(get("/api/hr/bao-cao/nhan-luc/xuat?dinhDang=xlsx")
                .cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type",
                org.hamcrest.Matchers.containsString("spreadsheetml.sheet")))
            .andExpect(header().string("Content-Disposition",
                org.hamcrest.Matchers.containsString("bao-cao-nhan-luc.xlsx")))
            .andReturn();
        byte[] xlsx = xlsxRes.getResponse().getContentAsByteArray();
        assertThat(xlsx.length).isGreaterThan(4);
        assertThat(xlsx[0]).isEqualTo((byte) 'P');
        assertThat(xlsx[1]).isEqualTo((byte) 'K');
        String sheetXml = null;
        try (java.util.zip.ZipInputStream zip = new java.util.zip.ZipInputStream(
                new java.io.ByteArrayInputStream(xlsx))) {
            java.util.zip.ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if ("xl/worksheets/sheet1.xml".equals(entry.getName())) {
                    sheetXml = new String(zip.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                }
            }
        }
        assertThat(sheetXml).isNotNull()
            .contains("Tổng nhân viên")
            .contains("Khoa phòng");
        long soDongXlsx = sheetXml.split("<row ").length - 1;
        assertThat(soDongXlsx).isGreaterThanOrEqualTo(9);

        // CSV giữ nguyên hành vi: BOM, tiêu đề tiếng Việt, đủ dòng như XLSX
        MvcResult csvRes = mockMvc.perform(get("/api/hr/bao-cao/nhan-luc/xuat?dinhDang=csv")
                .cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString("text/csv")))
            .andReturn();
        String csv = csvRes.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(csv).startsWith("\uFEFFNhóm,Tên,Số lượng")
            .contains("Tổng hợp,\"Tổng nhân viên\",");
        assertThat(csv.lines().count()).isEqualTo(soDongXlsx);

        // Định dạng lạ bị chặn thay vì trả CSV lặng lẽ
        mockMvc.perform(get("/api/hr/bao-cao/nhan-luc/xuat?dinhDang=pdf")
                .cookie(qlns.sessionCookie()))
            .andExpect(status().isBadRequest());
    }
    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Hồi quy BUG-HR-20/21: thông báo hết hạn giấy phép/hợp đồng chống trùng, xuất danh sách đúng phạm vi/định dạng, ghi CME theo lớp và rollback khi một học viên lỗi
     */
    @Test
    void shouldNotifyExpiryWithoutDuplicatesExportScopedListAndRecordBulkCme() throws Exception {
        AuthSession qlns = loginAs("qlns01", "SmartHMS@2026");
        AuthSession bs01 = loginAs("bs01", "SmartHMS@2026"); // ROLE_TK khoa Nội
        java.time.LocalDate homNay = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
        String bs01EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs01'", String.class);
        String bs02EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class);
        String bs05EmpId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs05'", String.class);

        // BUG-HR-20: giấy phép DA_XAC_MINH hết hạn sau 20 ngày (mốc 30), hợp đồng HIEU_LUC sau 5 ngày (mốc 7),
        // giấy phép CHO_XAC_MINH hết hạn sau 5 ngày không được thông báo
        String gpId = jdbcTemplate.queryForObject(
            "INSERT INTO smarthms.\"tblGiayPhepHanhNghe\" (\"soGiayPhep\", \"tblNhanVienId\", \"phamViHanhNghe\", \"ngayCap\", \"ngayHetHan\", \"trangThaiXacMinh\") "
                + "VALUES ('CCHN-BUG20-01', ?::uuid, 'Khám chữa bệnh Nội khoa', ?, ?, 'DA_XAC_MINH') RETURNING \"id\"::text",
            String.class, bs02EmpId, java.sql.Date.valueOf(homNay.minusYears(1)), java.sql.Date.valueOf(homNay.plusDays(20)));
        String gpChoId = jdbcTemplate.queryForObject(
            "INSERT INTO smarthms.\"tblGiayPhepHanhNghe\" (\"soGiayPhep\", \"tblNhanVienId\", \"phamViHanhNghe\", \"ngayCap\", \"ngayHetHan\", \"trangThaiXacMinh\") "
                + "VALUES ('CCHN-BUG20-02', ?::uuid, 'Khám chữa bệnh Nội khoa', ?, ?, 'CHO_XAC_MINH') RETURNING \"id\"::text",
            String.class, bs02EmpId, java.sql.Date.valueOf(homNay.minusYears(1)), java.sql.Date.valueOf(homNay.plusDays(5)));
        jdbcTemplate.update(
            "INSERT INTO smarthms.\"tblHopDongLaoDong\" (\"soHopDong\", \"tblNhanVienId\", \"loaiHopDong\", \"ngayKy\", \"tuNgay\", \"denNgay\", \"trangThai\") "
                + "VALUES ('HD-BUG20-01', ?::uuid, 'XAC_DINH_THOI_HAN', ?, ?, ?, 'HIEU_LUC')",
            bs02EmpId, java.sql.Date.valueOf(homNay.minusYears(1)),
            java.sql.Date.valueOf(homNay.minusYears(1)), java.sql.Date.valueOf(homNay.plusDays(5)));

        int lanDau = giayPhepDaoTaoService.sinhThongBaoHetHan(homNay);
        int lanHai = giayPhepDaoTaoService.sinhThongBaoHetHan(homNay);
        assertThat(lanDau).isGreaterThanOrEqualTo(2);
        assertThat(lanHai).isZero();

        Integer tbGiayPhep = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM smarthms.\"tblThongBao\" WHERE \"tblGiayPhepHanhNgheId\" = ?::uuid "
                + "AND \"loaiThongBao\" = 'GIAY_PHEP' AND \"mocNgay\" = 30 AND \"nguoiNhanId\" = ?::uuid AND \"daDoc\" = false",
            Integer.class, gpId, bs02EmpId);
        assertThat(tbGiayPhep).isEqualTo(1);
        Integer tbChoXacMinh = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM smarthms.\"tblThongBao\" WHERE \"tblGiayPhepHanhNgheId\" = ?::uuid",
            Integer.class, gpChoId);
        assertThat(tbChoXacMinh).isZero();
        Integer tbHopDong = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM smarthms.\"tblThongBao\" WHERE \"loaiThongBao\" = 'HOP_DONG' AND \"mocNgay\" = 7 "
                + "AND \"nguoiNhanId\" = ?::uuid AND \"tblGiayPhepHanhNgheId\" IS NULL AND \"noiDung\" LIKE '%HD-BUG20-01%'",
            Integer.class, bs02EmpId);
        assertThat(tbHopDong).isEqualTo(1);

        // BUG-HR-21 xuất danh sách: Trưởng khoa truyền khoaId khoa khác vẫn chỉ xuất khoa mình, CCCD đã che
        String bs01Ma = jdbcTemplate.queryForObject(
            "SELECT \"maNhanVien\" FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs01EmpId);
        String bs01Cccd = jdbcTemplate.queryForObject(
            "SELECT \"soCanCuoc\" FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs01EmpId);
        String bs05Ma = jdbcTemplate.queryForObject(
            "SELECT \"maNhanVien\" FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs05EmpId);
        String bs05KhoaId = jdbcTemplate.queryForObject(
            "SELECT \"tblKhoaPhongId\"::text FROM smarthms.\"tblNhanVien\" WHERE \"id\" = ?::uuid", String.class, bs05EmpId);
        MvcResult csvRes = mockMvc.perform(get("/api/hr/nhan-vien/xuat?dinhDang=csv&khoaId=" + bs05KhoaId)
                .cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString("text/csv")))
            .andExpect(header().string("Content-Disposition",
                org.hamcrest.Matchers.containsString("danh-sach-nhan-vien.csv")))
            .andReturn();
        String csv = csvRes.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(csv).startsWith("\uFEFF\"Mã nhân viên\"")
            .contains(bs01Ma)
            .doesNotContain(bs05Ma)
            .doesNotContain(bs01Cccd)
            .contains("****");

        // QLNS xuất XLSX theo bộ lọc từ khóa: tệp OOXML thật, CCCD không che ở phạm vi toàn viện
        MvcResult xlsxRes = mockMvc.perform(get("/api/hr/nhan-vien/xuat?dinhDang=xlsx&tuKhoa=" + bs01Ma)
                .cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type",
                org.hamcrest.Matchers.containsString("spreadsheetml.sheet")))
            .andReturn();
        byte[] xlsx = xlsxRes.getResponse().getContentAsByteArray();
        assertThat(xlsx[0]).isEqualTo((byte) 'P');
        assertThat(xlsx[1]).isEqualTo((byte) 'K');
        String sheetXml = null;
        try (java.util.zip.ZipInputStream zip = new java.util.zip.ZipInputStream(
                new java.io.ByteArrayInputStream(xlsx))) {
            java.util.zip.ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if ("xl/worksheets/sheet1.xml".equals(entry.getName())) {
                    sheetXml = new String(zip.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                }
            }
        }
        assertThat(sheetXml).isNotNull().contains(bs01Ma).contains(bs01Cccd).doesNotContain(bs05Ma);

        mockMvc.perform(get("/api/hr/nhan-vien/xuat?dinhDang=pdf").cookie(qlns.sessionCookie()))
            .andExpect(status().isBadRequest());

        // BUG-HR-21 CME theo lớp: ghi đủ 2 học viên kèm số chứng chỉ riêng từng người
        mockMvc.perform(post("/api/hr/dao-tao/theo-lop")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tenKhoaHoc", "CME lớp BUG-HR-21",
                    "donViToChuc", "Bệnh viện Quang Mạnh",
                    "tuNgay", homNay.minusDays(3).toString(),
                    "denNgay", homNay.minusDays(1).toString(),
                    "soTiet", 16,
                    "danhSachHocVien", java.util.List.of(
                        Map.of("nhanVienId", bs01EmpId, "soChungChi", "CME-BUG21-01"),
                        Map.of("nhanVienId", bs02EmpId, "soChungChi", "CME-BUG21-02"))))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.soHocVien").value(2))
            .andExpect(jsonPath("$.duLieu.danhSachHocVien.length()").value(2));
        Integer soCmeLop = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM smarthms.\"tblDaoTaoLienTuc\" WHERE \"tenKhoaHoc\" = 'CME lớp BUG-HR-21' AND \"soTiet\" = 16",
            Integer.class);
        assertThat(soCmeLop).isEqualTo(2);

        // Một học viên không tồn tại -> 404 và rollback, không ghi người còn lại
        mockMvc.perform(post("/api/hr/dao-tao/theo-lop")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tenKhoaHoc", "CME lớp BUG-HR-21 rollback",
                    "tuNgay", homNay.minusDays(3).toString(),
                    "soTiet", 8,
                    "danhSachHocVien", java.util.List.of(
                        Map.of("nhanVienId", bs01EmpId),
                        Map.of("nhanVienId", java.util.UUID.randomUUID().toString()))))))
            .andExpect(status().isNotFound());
        Integer soCmeRollback = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM smarthms.\"tblDaoTaoLienTuc\" WHERE \"tenKhoaHoc\" = 'CME lớp BUG-HR-21 rollback'",
            Integer.class);
        assertThat(soCmeRollback).isZero();

        // Trùng học viên trong lớp -> 400, không ghi bản ghi nào
        mockMvc.perform(post("/api/hr/dao-tao/theo-lop")
                .cookie(qlns.sessionCookie(), qlns.xsrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tenKhoaHoc", "CME lớp BUG-HR-21 trùng",
                    "tuNgay", homNay.minusDays(3).toString(),
                    "soTiet", 8,
                    "danhSachHocVien", java.util.List.of(
                        Map.of("nhanVienId", bs01EmpId),
                        Map.of("nhanVienId", bs01EmpId))))))
            .andExpect(status().isBadRequest());
        Integer soCmeTrung = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM smarthms.\"tblDaoTaoLienTuc\" WHERE \"tenKhoaHoc\" = 'CME lớp BUG-HR-21 trùng'",
            Integer.class);
        assertThat(soCmeTrung).isZero();
    }
}
