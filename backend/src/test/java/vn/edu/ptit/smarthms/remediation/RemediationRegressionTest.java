package vn.edu.ptit.smarthms.remediation;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import vn.edu.ptit.smarthms.SmartHmsApplication;
import vn.edu.ptit.smarthms.emr.service.CanLamSangDonThuocService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử hồi quy toàn diện trên PostgreSQL 17 thật cho các finding RV-001..RV-021 (IDOR, khóa bệnh án, GPHN, V4, Clock 30p/10p, HR-SYS REQUIRES_NEW, thu hồi phiên, tồn kho/dị ứng, fallback, phienBan 409)
 */
@SpringBootTest(
    classes = SmartHmsApplication.class,
    properties = "spring.main.allow-bean-definition-overriding=true"
)
@Import(RemediationRegressionTest.MutableClockConfig.class)
@AutoConfigureMockMvc
@Testcontainers
class RemediationRegressionTest {

    private static final String KHOA_KKB_ID = "3f709528-7195-564c-a89f-5eda451c8397";
    private static final String KHOA_NOI_ID = "bc8420a0-1756-523f-8c9f-436239b4da39";
    private static final String KHOA_XN_ID = "4b4b4042-77c2-54be-8bdd-26ab8efd700f";
    private static final String BS01_NV_ID = "a5ead8f5-c48f-54eb-9429-f5cabc1f60ca";
    private static final String NB_ALLERGY_AZI_ID = "10c4b2c1-6a52-57d9-b588-ae8ef6513f52";
    private static final String NB_THUONG_ID = "983a1556-8676-598c-b6f7-7cf6464f9c58";
    private static final String THUOC_AZI_ID = "1d3b215e-c37e-55f2-9ce2-7c01ef735cbe";
    private static final String THUOC_PARA_ID = "c8f043be-2b3b-54db-a653-59ca225eff82";
    private static final String DV_XET_NGHIEM_ID = "dd282297-c89d-58b7-8e2f-e4844c166aaf";
    private static final String ICD_J06_ID = "ea75f16c-4556-536b-8751-7899523e58a4";

    @TestConfiguration
    static class MutableClockConfig {
        static final AtomicReference<Instant> FIXED = new AtomicReference<>(null);
        private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

        /**
         * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
         * Mục đích: Cung cấp Clock có thể điều khiển để kiểm thử điều kiện biên 30 phút và 10 phút cảnh báo quá hạn
         */
        @Bean
        public Clock appClock() {
            return new Clock() {
                @Override
                public ZoneId getZone() {
                    return ZONE;
                }

                @Override
                public Clock withZone(ZoneId zone) {
                    return this;
                }

                @Override
                public Instant instant() {
                    Instant f = FIXED.get();
                    return f != null ? f : Instant.now();
                }
            };
        }
    }

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.2-alpine");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cô lập các ca mở lượt khỏi lượt seed chưa kết thúc để kiểm tra B11 đúng theo dữ liệu đầu vào
     */
    @BeforeEach
    void closeSeedVisitsForSharedOpenVisitFixtures() {
        jdbcTemplate.update("""
            UPDATE smarthms."tblLuotKham"
            SET "trangThai" = 'DA_HUY', "lyDoHuy" = 'Đóng lượt seed trong fixture hồi quy'
            WHERE ("tblNguoiBenhId" IN (?::uuid, ?::uuid)
                   OR "tblNguoiBenhId" = (SELECT id FROM smarthms."tblNguoiBenh" WHERE "maNguoiBenh" = 'NB-2026-000002'))
              AND "tblKhoaPhongId" IN (?::uuid, ?::uuid)
              AND "trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'DANG_DIEU_TRI', 'VANG')
            """, NB_ALLERGY_AZI_ID, NB_THUONG_ID, KHOA_KKB_ID, KHOA_NOI_ID);
    }

    @AfterEach
    void removeTemporaryB12LicenseFixture() {
        jdbcTemplate.update("DELETE FROM smarthms.\"tblGiayPhepHanhNghe\" WHERE \"soGiayPhep\" = 'CCHN-RV004-TEMP'");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CanLamSangDonThuocService clsDonThuocService;

    private record AuthSession(Cookie sessionCookie, Cookie csrfCookie, String csrfToken) {}

    private AuthSession login(String username, String password) throws Exception {
        MvcResult csrfRes = mockMvc.perform(get("/api/sys/csrf"))
            .andExpect(status().isOk())
            .andReturn();
        Cookie xsrf = csrfRes.getResponse().getCookie("XSRF-TOKEN");
        String token = objectMapper.readTree(csrfRes.getResponse().getContentAsString())
            .get("duLieu").get("token").asText();

        MvcResult loginRes = mockMvc.perform(post("/api/sys/dang-nhap")
                .cookie(xsrf)
                .header("X-XSRF-TOKEN", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tenDangNhap", username,
                    "matKhau", password
                ))))
            .andExpect(status().isOk())
            .andReturn();

        Cookie sessionCookie = loginRes.getResponse().getCookie("SMARTHMS_SESSION");
        Cookie freshXsrf = loginRes.getResponse().getCookie("XSRF-TOKEN");
        if (freshXsrf == null) freshXsrf = xsrf;

        MvcResult csrf2 = mockMvc.perform(get("/api/sys/csrf").cookie(sessionCookie, freshXsrf))
            .andExpect(status().isOk())
            .andReturn();
        Cookie finalXsrf = csrf2.getResponse().getCookie("XSRF-TOKEN");
        if (finalXsrf == null) finalXsrf = freshXsrf;
        String finalToken = objectMapper.readTree(csrf2.getResponse().getContentAsString())
            .get("duLieu").get("token").asText();
        return new AuthSession(sessionCookie, finalXsrf, finalToken);
    }

    private AuthSession login(String username) throws Exception {
        return login(username, "SmartHMS@2026");
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử RV-002, RV-003, RV-004 API tra cứu chuyên biệt theo quyền Least Privilege (lt01, bs01, bs02)
     */
    @Test
    void rv002Rv003Rv004SpecializedLookupsShouldSucceedWithoutBroadAdminPerms() throws Exception {
        AuthSession lt = login("lt01");
        AuthSession bs01 = login("bs01");
        AuthSession bs02 = login("bs02");

        // RV-002: lt01 tra cứu bác sĩ qua /api/emr/bac-si -> 200, nhưng /api/hr/nhan-vien -> 403
        mockMvc.perform(get("/api/emr/bac-si?khoaId=" + KHOA_KKB_ID).cookie(lt.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach").isNotEmpty());
        mockMvc.perform(get("/api/hr/nhan-vien").cookie(lt.sessionCookie()))
            .andExpect(status().isForbidden());

        // RV-003: bs01 (Trưởng khoa KKB, SYS-09) tra cứu nhân sự trong khoa -> 200, loại trừ ROLE_QTHT và ngoài khoa
        MvcResult staffRes = mockMvc.perform(get("/api/sys/yeu-cau-quyen/nhan-su").cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode staffList = objectMapper.readTree(staffRes.getResponse().getContentAsString()).get("duLieu").get("danhSach");
        assertThat(staffList).isNotEmpty();
        for (JsonNode n : staffList) {
            assertThat(n.get("tenDangNhap").asText()).isNotEqualTo("qtht01");
            assertThat(n.get("khoaPhongId").asText()).isEqualTo(KHOA_KKB_ID);
        }

        // RV-003: Trưởng khoa đề nghị cấp quyền cho ROLE_QTHT (PQ-04) -> 403/400
        String qthtAccId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'qtht01'", String.class);
        String emr34QuyenId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblQuyen\" WHERE \"maQuyen\" = 'EMR-34'", String.class);
        mockMvc.perform(post("/api/sys/yeu-cau-quyen")
                .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tblTaiKhoanId", qthtAccId,
                    "tblQuyenId", emr34QuyenId,
                    "phamVi", "T",
                    "thoiHan", LocalDate.now().plusDays(3).toString(),
                    "lyDo", "Thử đề nghị trái phép cho QTHT"
                ))))
            .andExpect(status().is4xxClientError());

        // RV-004: Mở hồ sơ khẩn cấp tìm < 2 ký tự -> 200 danh sách rỗng; >= 2 ký tự -> 200 có kết quả; Tra cứu bệnh án mượn -> 200
        mockMvc.perform(get("/api/emr/quyen-khan-cap/tim-ho-so?tuKhoa=a").cookie(bs02.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach").isEmpty());
        mockMvc.perform(get("/api/emr/quyen-khan-cap/tim-ho-so?tuKhoa=NB-").cookie(bs02.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach").isNotEmpty());
        mockMvc.perform(get("/api/emr/benh-an/tra-cuu-muon?tuKhoa=BA-").cookie(bs02.sessionCookie()))
            .andExpect(status().isOk());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử RV-006 (IDOR lịch sử khám bệnh, truy cập ngoài khoa, khóa bệnh án chặn mọi điểm ghi, CCHN chẩn đoán, kết thúc lượt khám)
     */
    @Test
    void rv006ShouldEnforceHistoryScopeIdorLockedRecordWriteBlockLicenseAndClosingRules() throws Exception {
        AuthSession lt = login("lt01");
        AuthSession bs01 = login("bs01");
        AuthSession bs02 = login("bs02");

        String bs03NvId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs03'", String.class);
        String bs01NvId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs01'", String.class);
        String patientId = jdbcTemplate.queryForObject("""
            SELECT nb.id::text FROM smarthms."tblNguoiBenh" nb
            WHERE nb."trangThai" = 'HOAT_DONG' AND NOT EXISTS (
                SELECT 1 FROM smarthms."tblLuotKham" lk
                WHERE lk."tblNguoiBenhId" = nb.id
                  AND lk."tblKhoaPhongId" IN (?::uuid, ?::uuid)
                  AND lk."trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'DANG_DIEU_TRI', 'VANG')
            ) ORDER BY nb."maNguoiBenh" LIMIT 1
            """, String.class, KHOA_KKB_ID, KHOA_NOI_ID);

        // Mở lượt KKB bằng BS đúng khoa, rồi tạo lượt Khoa Nội riêng cho cùng người bệnh để kiểm tra IDOR.
        MvcResult resKkb = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(lt.sessionCookie(), lt.csrfCookie())
                .header("X-XSRF-TOKEN", lt.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", patientId,
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", bs01NvId,
                    "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "Khám kiểm tra tại KKB"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String kkbLkId = objectMapper.readTree(resKkb.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        String noiLkId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(
            "INSERT INTO smarthms.\"tblLuotKham\" (\"id\", \"maLuotKham\", \"tblNguoiBenhId\", \"tblKhoaPhongId\", \"bacSiPhuTrachId\", \"loaiLuotKham\", \"thoiGianVao\", \"trangThai\", \"lyDoDenKham\", \"phienBan\") "
                + "VALUES (?::uuid, ?, ?::uuid, ?::uuid, ?::uuid, 'NOI_TRU', now() - interval '1 day', 'DANG_DIEU_TRI', 'Điều trị bí mật tại Khoa Nội', 0)",
            noiLkId, "LK-NOI-IDOR-" + (System.nanoTime() % 100000), patientId, KHOA_NOI_ID, bs03NvId
        );

        // RV-006 (IDOR): bs01 (scope K tại KKB) và bs02 (scope R) xem lịch sử NB KHÔNG được thấy lượt Khoa Nội (noiLkId)
        mockMvc.perform(get("/api/emr/luot-kham/" + noiLkId).cookie(bs02.sessionCookie()))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/emr/luot-kham/" + noiLkId).cookie(bs01.sessionCookie()))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/emr/luot-kham/" + kkbLkId).cookie(bs02.sessionCookie()))
            .andExpect(status().isForbidden());

        MvcResult detailKkb = mockMvc.perform(get("/api/emr/luot-kham/" + kkbLkId).cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode lichSuTruoc = objectMapper.readTree(detailKkb.getResponse().getContentAsString())
            .get("duLieu").get("lichSuKhamTruoc");
        for (JsonNode h : lichSuTruoc) {
            assertThat(h.get("id").asText()).isNotEqualTo(noiLkId);
        }

        MvcResult histRes = mockMvc.perform(get("/api/emr/nguoi-benh/" + patientId + "/lich-su").cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        for (JsonNode h : objectMapper.readTree(histRes.getResponse().getContentAsString()).get("duLieu")) {
            assertThat(h.get("id").asText()).isNotEqualTo(noiLkId);
        }

        // Kết thúc lượt khám khi chỉ mới có chẩn đoán SO_BO phải bị chặn 400 -> xác nhận XAC_DINH mới kết thúc được
        MvcResult cdRes = mockMvc.perform(post("/api/emr/luot-kham/" + kkbLkId + "/chan-doan")
                .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "icd10Id", ICD_J06_ID,
                    "loaiChanDoan", "CHINH",
                    "ghiChu", "Chẩn đoán sơ bộ ban đầu"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("SO_BO"))
            .andReturn();
        String cdId = objectMapper.readTree(cdRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/luot-kham/" + kkbLkId + "/ket-thuc")
                .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("ketLuan", "Thử kết thúc khi chưa xác nhận CĐ chính"))))
            .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/emr/chan-doan/" + cdId + "/xac-nhan")
                .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("XAC_DINH"));

        // Kiểm tra bác sĩ không đủ GPHN bị chặn ghi chẩn đoán (RV-006)
        String expiredDocNvId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs04'", String.class);
        if (expiredDocNvId != null) {
            String patientForLicenseTest = jdbcTemplate.queryForObject("""
                SELECT nb.id::text FROM smarthms."tblNguoiBenh" nb
                WHERE nb."trangThai" = 'HOAT_DONG' AND NOT EXISTS (
                    SELECT 1 FROM smarthms."tblLuotKham" lk
                    WHERE lk."tblNguoiBenhId" = nb.id AND lk."tblKhoaPhongId" = ?::uuid
                      AND lk."trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'DANG_DIEU_TRI', 'VANG')
                ) ORDER BY nb."maNguoiBenh" LIMIT 1
                """, String.class, KHOA_NOI_ID);
            jdbcTemplate.update(
                "UPDATE smarthms.\"tblGiayPhepHanhNghe\" SET \"trangThaiXacMinh\" = 'THU_HOI', \"lyDoThuHoi\" = 'Test GPHN thu hồi' WHERE \"tblNhanVienId\" = ?::uuid",
                expiredDocNvId
            );
            AuthSession bs04 = login("bs04");
            // bs04 có hồ sơ ở KKB? Cho tạm quyền mở khám KKB cho bs04 nếu ở khoa khác hoặc gán phụ trách tạm: chỉ cần kiểm tra đúng CCHN
            mockMvc.perform(post("/api/emr/luot-kham")
                    .cookie(lt.sessionCookie(), lt.csrfCookie())
                    .header("X-XSRF-TOKEN", lt.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "nguoiBenhId", patientForLicenseTest,
                        "khoaPhongId", KHOA_NOI_ID,
                        "bacSiPhuTrachId", expiredDocNvId,
                        "loaiLuotKham", "NGOAI_TRU",
                        "lyDoDenKham", "Test GPHN"
                    ))))
                .andExpect(status().isBadRequest());
            // Khôi phục GPHN cho bs04 nếu cần cho test khác
            jdbcTemplate.update(
                "UPDATE smarthms.\"tblGiayPhepHanhNghe\" SET \"trangThaiXacMinh\" = 'DA_XAC_MINH', \"lyDoThuHoi\" = NULL WHERE \"tblNhanVienId\" = ?::uuid",
                expiredDocNvId
            );
        }

        String patientForLockTest = jdbcTemplate.queryForObject("""
            SELECT nb.id::text FROM smarthms."tblNguoiBenh" nb
            WHERE nb."trangThai" = 'HOAT_DONG' AND NOT EXISTS (
                SELECT 1 FROM smarthms."tblLuotKham" lk
                WHERE lk."tblNguoiBenhId" = nb.id AND lk."tblKhoaPhongId" = ?::uuid
                  AND lk."trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'DANG_DIEU_TRI', 'VANG')
            ) ORDER BY nb."maNguoiBenh" LIMIT 1
            """, String.class, KHOA_KKB_ID);
        // Khóa bệnh án bằng 2 bác sĩ đủ điều kiện: bs02 lưu bệnh sử + trình ký, bs02 tự duyệt bị chặn 403 (V4),
        // bs01 (ROLE_TK, != bs02) duyệt khóa -> DA_KHOA, sau đó mọi API ghi đều phải trả 400
        String bs02NvId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class);
        Integer bs02CchnCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM smarthms.\"tblGiayPhepHanhNghe\" WHERE \"tblNhanVienId\" = ?::uuid AND \"trangThaiXacMinh\" = 'DA_XAC_MINH'",
            Integer.class, bs02NvId);
        String tempCchnId = null;
        if (bs02CchnCount == null || bs02CchnCount == 0) {
            tempCchnId = java.util.UUID.randomUUID().toString();
            jdbcTemplate.update(
                "INSERT INTO smarthms.\"tblGiayPhepHanhNghe\" (\"id\", \"soGiayPhep\", \"tblNhanVienId\", \"phamViHanhNghe\", \"noiCap\", \"ngayCap\", \"ngayHetHan\", \"trangThaiXacMinh\", \"phienBan\") "
                    + "VALUES (?::uuid, ?, ?::uuid, 'Khám chữa bệnh Nội tổng hợp', 'Sở Y tế Hà Nội', CURRENT_DATE - 365, CURRENT_DATE + 730, 'DA_XAC_MINH', 0)",
                tempCchnId, "CCHN-TEMP-" + (System.nanoTime() % 100000), bs02NvId
            );
        }
        try {
            MvcResult resLock = mockMvc.perform(post("/api/emr/luot-kham")
                    .cookie(lt.sessionCookie(), lt.csrfCookie())
                    .header("X-XSRF-TOKEN", lt.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "nguoiBenhId", patientForLockTest,
                        "khoaPhongId", KHOA_KKB_ID,
                        "bacSiPhuTrachId", bs02NvId,
                        "loaiLuotKham", "NGOAI_TRU",
                        "lyDoDenKham", "Khám kiểm tra khóa bệnh án"
                    ))))
                .andExpect(status().isOk())
                .andReturn();
            String lkLockId = objectMapper.readTree(resLock.getResponse().getContentAsString()).get("duLieu").get("id").asText();

            MvcResult detailLock = mockMvc.perform(get("/api/emr/luot-kham/" + lkLockId).cookie(bs02.sessionCookie()))
                .andExpect(status().isOk())
                .andReturn();
            String baId = objectMapper.readTree(detailLock.getResponse().getContentAsString())
                .get("duLieu").get("benhAn").get("id").asText();

            mockMvc.perform(post("/api/emr/luot-kham/" + lkLockId + "/benh-su")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "lyDoVaoVien", "Sốt nhẹ",
                        "benhSu", "Khởi phát 1 ngày trước khám"
                    ))))
                .andExpect(status().isOk());

            MvcResult preLockClsRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkLockId + "/chi-dinh-cls")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "dichVuId", DV_XET_NGHIEM_ID,
                        "khoaThucHienId", KHOA_XN_ID,
                        "loaiChiDinh", "XET_NGHIEM",
                        "guiNgay", true
                    ))))
                .andExpect(status().isOk())
                .andReturn();
            String preLockClsId = objectMapper.readTree(preLockClsRes.getResponse().getContentAsString())
                .get("duLieu").get("id").asText();

            MvcResult preLockAdmRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkLockId + "/nhap-vien")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "khoaNoiTruId", KHOA_NOI_ID,
                        "mucDo", "THUONG",
                        "chanDoanSoBo", "Theo dõi trước khi khóa"
                    ))))
                .andExpect(status().isOk())
                .andReturn();
            String preLockAdmId = objectMapper.readTree(preLockAdmRes.getResponse().getContentAsString())
                .get("duLieu").get("id").asText();

            mockMvc.perform(post("/api/emr/benh-an/" + baId + "/trinh-ky")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true, "matKhauXacNhan", "SmartHMS@2026"))))
                .andExpect(status().isOk());

            mockMvc.perform(post("/api/emr/benh-an/" + baId + "/khoa")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true, "matKhauXacNhan", "SmartHMS@2026"))))
                .andExpect(status().isForbidden());

            mockMvc.perform(post("/api/emr/benh-an/" + baId + "/khoa")
                    .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                    .header("X-XSRF-TOKEN", bs01.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true, "matKhauXacNhan", "SmartHMS@2026"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("DA_KHOA"))
                .andExpect(jsonPath("$.duLieu.hashNoiDung").isNotEmpty());

            mockMvc.perform(post("/api/emr/luot-kham/" + lkLockId + "/chan-doan")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("icd10Id", ICD_J06_ID, "loaiChanDoan", "CHINH"))))
                .andExpect(status().isBadRequest());

            mockMvc.perform(post("/api/emr/luot-kham/" + lkLockId + "/chi-dinh-cls")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "dichVuId", DV_XET_NGHIEM_ID,
                        "khoaThucHienId", KHOA_XN_ID,
                        "loaiChiDinh", "XET_NGHIEM",
                        "guiNgay", true
                    ))))
                .andExpect(status().isBadRequest());

            mockMvc.perform(post("/api/emr/luot-kham/" + lkLockId + "/don-thuoc")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "danhSachThuoc", List.of(Map.of(
                            "thuocId", THUOC_PARA_ID,
                            "lieuMoiLan", "1 viên",
                            "soLanMoiNgay", 2,
                            "soNgay", 3,
                            "cachDung", "Uống",
                            "soLuong", 6
                        ))
                    ))))
                .andExpect(status().isBadRequest());

            AuthSession dd01 = login("dd01");
            mockMvc.perform(post("/api/emr/luot-kham/" + lkLockId + "/phieu-cham-soc")
                    .cookie(dd01.sessionCookie(), dd01.csrfCookie())
                    .header("X-XSRF-TOKEN", dd01.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "capChamSoc", "CAP_2",
                        "nhanDinh", "N",
                        "canThiep", "C",
                        "danhGia", "D"
                    ))))
                .andExpect(status().isBadRequest());

            // NRV-001 + NRV-005: Sau DA_KHOA, chặn y-lenh, chặn capNhatTienDoCls (KTV), chặn tiepNhanNhapVienMoPhong (NRV-004)
            mockMvc.perform(post("/api/emr/luot-kham/" + lkLockId + "/y-lenh")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "loaiYLenh", "CHAM_SOC",
                        "noiDung", "Theo dõi mạch nhiệt huyết áp",
                        "tanSuat", "3 lần/ngày",
                        "soLanDuKien", 2,
                        "khoangCachGio", 6,
                        "kyNgay", true
                    ))))
                .andExpect(status().isBadRequest());

            AuthSession ktv01 = login("ktv01");
            mockMvc.perform(patch("/api/emr/chi-dinh/" + preLockClsId + "/tien-do")
                    .cookie(ktv01.sessionCookie(), ktv01.csrfCookie())
                    .header("X-XSRF-TOKEN", ktv01.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("trangThaiMoi", "DA_NHAN"))))
                .andExpect(status().isBadRequest());

            mockMvc.perform(post("/api/emr/nhap-vien/" + preLockAdmId + "/tiep-nhan")
                    .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                    .header("X-XSRF-TOKEN", bs02.csrfToken()))
                .andExpect(status().isBadRequest());
        } finally {
            if (tempCchnId != null) {
                jdbcTemplate.update("DELETE FROM smarthms.\"tblGiayPhepHanhNghe\" WHERE \"id\" = ?::uuid", tempCchnId);
            }
        }
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử điều kiện biên 30 phút (CLS nguy kịch) và 10 phút (Sinh hiệu) bằng Clock, đọc tham số DB và không phát thông báo trùng (UC-EMR-15, UC-EMR-25)
     */
    @Test
    void rv005ShouldDetectOverdueAlertsAtExact10mAnd30mBoundariesUsingClockWithoutDuplicates() throws Exception {
        Instant t0 = OffsetDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant();
        try {
            MutableClockConfig.FIXED.set(t0);
            AuthSession lt = login("lt01");
            AuthSession bs01 = login("bs01");
            AuthSession dd01 = login("dd01");
            AuthSession ktv01 = login("ktv01");

            MvcResult openRes = mockMvc.perform(post("/api/emr/luot-kham")
                    .cookie(lt.sessionCookie(), lt.csrfCookie())
                    .header("X-XSRF-TOKEN", lt.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "nguoiBenhId", NB_THUONG_ID,
                        "khoaPhongId", KHOA_KKB_ID,
                        "bacSiPhuTrachId", BS01_NV_ID,
                        "loaiLuotKham", "NGOAI_TRU",
                        "lyDoDenKham", "Kiểm thử ranh giới thời gian quá hạn 10p/30p"
                    ))))
                .andExpect(status().isOk())
                .andReturn();
            String lkId = objectMapper.readTree(openRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

            // Sinh cảnh báo sinh hiệu bất thường tại t0 (hạn 10 phút)
            mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/sinh-hieu")
                    .cookie(dd01.sessionCookie(), dd01.csrfCookie())
                    .header("X-XSRF-TOKEN", dd01.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "mach", 142,
                        "nhietDo", 39.8,
                        "spO2", 89,
                        "nguon", "NHAP_TAY"
                    ))))
                .andExpect(status().isOk());

            // Sinh cảnh báo CLS nguy kịch tại t0 (hạn 30 phút)
            MvcResult clsRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/chi-dinh-cls")
                    .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                    .header("X-XSRF-TOKEN", bs01.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "dichVuId", DV_XET_NGHIEM_ID,
                        "khoaThucHienId", KHOA_XN_ID,
                        "loaiChiDinh", "XET_NGHIEM",
                        "guiNgay", true
                    ))))
                .andExpect(status().isOk())
                .andReturn();
            String clsId = objectMapper.readTree(clsRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

            mockMvc.perform(post("/api/emr/chi-dinh/" + clsId + "/ket-qua")
                    .cookie(ktv01.sessionCookie(), ktv01.csrfCookie())
                    .header("X-XSRF-TOKEN", ktv01.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "chiSo", Map.of("PLT", "28 G/L"),
                        "ketLuan", "Nguy kịch tiểu cầu",
                        "nguon", "LIS",
                        "ketQuaNguyKich", true,
                        "chiSoNguyKich", "PLT 28 G/L"
                    ))))
                .andExpect(status().isOk());

            String shAlertId = jdbcTemplate.queryForObject(
                "SELECT id::text FROM smarthms.\"tblCanhBao\" WHERE \"tblLuotKhamId\" = ?::uuid AND \"loaiCanhBao\" = 'SINH_HIEU'",
                String.class, lkId);
            String clsAlertId = jdbcTemplate.queryForObject(
                "SELECT id::text FROM smarthms.\"tblCanhBao\" WHERE \"tblLuotKhamId\" = ?::uuid AND \"loaiCanhBao\" = 'KET_QUA'",
                String.class, lkId);

            // T + 9m59s -> chưa cảnh báo nào QUA_HAN
            MutableClockConfig.FIXED.set(t0.plusSeconds(9 * 60 + 59));
            clsDonThuocService.kiemTraVaPhatCanhBaoQuaHan();
            assertThat(jdbcTemplate.queryForObject(
                "SELECT \"trangThai\" FROM smarthms.\"tblCanhBao\" WHERE id = ?::uuid", String.class, shAlertId))
                .isEqualTo("CHO_XAC_NHAN");
            assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM smarthms.\"tblThongBao\" WHERE \"tblCanhBaoId\" = ?::uuid", Integer.class, shAlertId))
                .isZero();

            // T + 10m01s -> SINH_HIEU -> QUA_HAN + phát thông báo; CLS vẫn CHO_XAC_NHAN
            MutableClockConfig.FIXED.set(t0.plusSeconds(10 * 60 + 1));
            clsDonThuocService.kiemTraVaPhatCanhBaoQuaHan();
            assertThat(jdbcTemplate.queryForObject(
                "SELECT \"trangThai\" FROM smarthms.\"tblCanhBao\" WHERE id = ?::uuid", String.class, shAlertId))
                .isEqualTo("QUA_HAN");
            assertThat(jdbcTemplate.queryForObject(
                "SELECT \"trangThai\" FROM smarthms.\"tblCanhBao\" WHERE id = ?::uuid", String.class, clsAlertId))
                .isEqualTo("CHO_XAC_NHAN");
            int shNotifsAfterFirst = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM smarthms.\"tblThongBao\" WHERE \"tblCanhBaoId\" = ?::uuid", Integer.class, shAlertId);
            assertThat(shNotifsAfterFirst).isGreaterThanOrEqualTo(1);

            // Chạy lại tại t0 + 11m -> KHÔNG phát trùng tblThongBao cho shAlertId
            MutableClockConfig.FIXED.set(t0.plusSeconds(11 * 60));
            clsDonThuocService.kiemTraVaPhatCanhBaoQuaHan();
            int shNotifsAfterSecond = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM smarthms.\"tblThongBao\" WHERE \"tblCanhBaoId\" = ?::uuid", Integer.class, shAlertId);
            assertThat(shNotifsAfterSecond).isEqualTo(shNotifsAfterFirst);

            // T + 29m59s -> KET_QUA vẫn chưa quá hạn
            MutableClockConfig.FIXED.set(t0.plusSeconds(29 * 60 + 59));
            clsDonThuocService.kiemTraVaPhatCanhBaoQuaHan();
            assertThat(jdbcTemplate.queryForObject(
                "SELECT \"trangThai\" FROM smarthms.\"tblCanhBao\" WHERE id = ?::uuid", String.class, clsAlertId))
                .isEqualTo("CHO_XAC_NHAN");

            // T + 30m01s -> KET_QUA chuyển QUA_HAN + phát thông báo chống trùng
            MutableClockConfig.FIXED.set(t0.plusSeconds(30 * 60 + 1));
            clsDonThuocService.kiemTraVaPhatCanhBaoQuaHan();
            assertThat(jdbcTemplate.queryForObject(
                "SELECT \"trangThai\" FROM smarthms.\"tblCanhBao\" WHERE id = ?::uuid", String.class, clsAlertId))
                .isEqualTo("QUA_HAN");
            int clsNotifs1 = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM smarthms.\"tblThongBao\" WHERE \"tblCanhBaoId\" = ?::uuid", Integer.class, clsAlertId);
            assertThat(clsNotifs1).isGreaterThanOrEqualTo(1);
            clsDonThuocService.kiemTraVaPhatCanhBaoQuaHan();
            int clsNotifs2 = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM smarthms.\"tblThongBao\" WHERE \"tblCanhBaoId\" = ?::uuid", Integer.class, clsAlertId);
            assertThat(clsNotifs2).isEqualTo(clsNotifs1);
        } finally {
            MutableClockConfig.FIXED.set(null);
        }
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử chuyển trạng thái phiếu mượn, V4 chuyển tuyến, khóa khoa/địa chỉ HR-03, thu hồi QĐ HR-16, tồn kho PHA, ICD-10 0..1 và 409 phienBan
     */
    @Test
    void rv004Rv007Rv010Rv012Rv013Rv014Rv018ShouldEnforceBusinessAndIntegrityRules() throws Exception {
        AuthSession lt = login("lt01");
        AuthSession bs01 = login("bs01");
        AuthSession bs02 = login("bs02");
        AuthSession bs03 = login("bs03");
        AuthSession qlhs = login("qlhs01");
        AuthSession qlhs02 = login("qlhs02");
        AuthSession qlns = login("qlns01");
        AuthSession bgd = login("bgd01");
        AuthSession qtht = login("qtht01");

        String bs02EmployeeId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class);
        Integer bs02ValidLicenseCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*) FROM smarthms."tblGiayPhepHanhNghe"
            WHERE "tblNhanVienId" = ?::uuid AND "trangThaiXacMinh" = 'DA_XAC_MINH'
              AND "ngayCap" <= CURRENT_DATE AND ("ngayHetHan" IS NULL OR "ngayHetHan" >= CURRENT_DATE)
            """, Integer.class, bs02EmployeeId);
        if (bs02ValidLicenseCount == null || bs02ValidLicenseCount == 0) {
            jdbcTemplate.update("""
                INSERT INTO smarthms."tblGiayPhepHanhNghe"
                    ("id", "soGiayPhep", "tblNhanVienId", "phamViHanhNghe", "noiCap", "ngayCap", "ngayHetHan", "trangThaiXacMinh")
                VALUES (gen_random_uuid(), 'CCHN-RV004-TEMP', ?::uuid, 'Khám bệnh đa khoa', 'Sở Y tế Hà Nội', CURRENT_DATE - 365, CURRENT_DATE + 365, 'DA_XAC_MINH')
                ON CONFLICT ("soGiayPhep") DO NOTHING
                """, bs02EmployeeId);
        }

        // 1. Tạo lượt khám để kiểm thử phiếu mượn, chuyển tuyến V4, fallback CLS/Đơn thuốc QG, tồn kho & ICD-10
        MvcResult openRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(lt.sessionCookie(), lt.csrfCookie())
                .header("X-XSRF-TOKEN", lt.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", NB_ALLERGY_AZI_ID,
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", jdbcTemplate.queryForObject(
                        "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class),
                    "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "Sốt cao ho đờm kiểm thử fallback và tồn kho"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String lkId = objectMapper.readTree(openRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        MvcResult loanEncounterRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(lt.sessionCookie(), lt.csrfCookie())
                .header("X-XSRF-TOKEN", lt.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", NB_THUONG_ID,
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", jdbcTemplate.queryForObject(
                        "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs03'", String.class),
                    "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "Lượt kiểm thử hồ sơ khóa để mượn"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String lkLoanId = objectMapper.readTree(loanEncounterRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        String baId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblBenhAn\" WHERE \"tblLuotKhamId\" = ?::uuid", String.class, lkLoanId);
        String draftBaCode = jdbcTemplate.queryForObject(
            "SELECT \"maBenhAn\" FROM smarthms.\"tblBenhAn\" WHERE id = ?::uuid", String.class, baId);
        MvcResult draftLoanLookup = mockMvc.perform(get("/api/emr/benh-an/tra-cuu-muon?tuKhoa=" + draftBaCode)
                .cookie(qlhs02.sessionCookie()))
            .andExpect(status().isOk()).andReturn();
        assertThat(objectMapper.readTree(draftLoanLookup.getResponse().getContentAsString()).get("duLieu").get("danhSach"))
            .isEmpty();
        mockMvc.perform(post("/api/emr/phieu-muon")
                .cookie(qlhs02.sessionCookie(), qlhs02.csrfCookie()).header("X-XSRF-TOKEN", qlhs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("benhAnId", baId, "lyDoMuon", "Không mượn bệnh án nháp"))))
            .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/emr/luot-kham/" + lkLoanId + "/benh-su")
                .cookie(bs03.sessionCookie(), bs03.csrfCookie())
                .header("X-XSRF-TOKEN", bs03.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("benhSu", "Khám bệnh phục vụ hồ sơ mượn"))))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/emr/benh-an/" + baId + "/trinh-ky")
                .cookie(bs03.sessionCookie(), bs03.csrfCookie())
                .header("X-XSRF-TOKEN", bs03.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true,\"matKhauXacNhan\":\"SmartHMS@2026\"}"))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/emr/benh-an/" + baId + "/khoa")
                .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"pheDuyet\":true,\"matKhauXacNhan\":\"SmartHMS@2026\"}"))
            .andExpect(status().isOk());
        MvcResult lockedLoanLookup = mockMvc.perform(get("/api/emr/benh-an/tra-cuu-muon?tuKhoa=" + draftBaCode)
                .cookie(qlhs02.sessionCookie()))
            .andExpect(status().isOk()).andReturn();
        assertThat(objectMapper.readTree(lockedLoanLookup.getResponse().getContentAsString())
            .get("duLieu").get("danhSach").toString()).contains(baId);

        // RV-004: State machine phiếu mượn bệnh án
        MvcResult pmRes = mockMvc.perform(post("/api/emr/phieu-muon")
                .cookie(qlhs02.sessionCookie(), qlhs02.csrfCookie())
                .header("X-XSRF-TOKEN", qlhs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "benhAnId", baId,
                    "lyDoMuon", "Tham khảo điều trị bệnh nhân cùng khoa"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_DUYET"))
            .andReturn();
        String pmId = objectMapper.readTree(pmRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/xu-ly?trangThaiMoi=DANG_MUON&hanTra=" + LocalDate.now().plusDays(7))
                .cookie(qlhs02.sessionCookie(), qlhs02.csrfCookie()).header("X-XSRF-TOKEN", qlhs02.csrfToken()))
            .andExpect(status().isForbidden());

        // Chặn CHO_DUYET -> DA_THU_HOI
        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/xu-ly?trangThaiMoi=DA_THU_HOI")
                .cookie(qlhs.sessionCookie(), qlhs.csrfCookie())
                .header("X-XSRF-TOKEN", qlhs.csrfToken()))
            .andExpect(status().isBadRequest());
        // Hợp lệ CHO_DUYET -> DANG_MUON -> DA_THU_HOI (ghi ngayTra) -> chặn nhảy tiếp DANG_MUON
        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/xu-ly?trangThaiMoi=DANG_MUON&hanTra=" + LocalDate.now().plusDays(7))
                .cookie(qlhs.sessionCookie(), qlhs.csrfCookie())
                .header("X-XSRF-TOKEN", qlhs.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DANG_MUON"));
        // Gia hạn chỉ được người mượn đề nghị và người khác duyệt theo V4.
        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/gia-han")
                .cookie(qlhs02.sessionCookie(), qlhs02.csrfCookie()).header("X-XSRF-TOKEN", qlhs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "hanTraMoi", LocalDate.now().plusDays(14).toString(), "lyDo", "Tiếp tục đối chiếu hồ sơ điều trị"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThaiGiaHan").value("CHO_DUYET"));
        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/gia-han/xu-ly?pheDuyet=true")
                .cookie(qlhs02.sessionCookie(), qlhs02.csrfCookie()).header("X-XSRF-TOKEN", qlhs02.csrfToken()))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/gia-han/xu-ly?pheDuyet=true")
                .cookie(qlhs.sessionCookie(), qlhs.csrfCookie()).header("X-XSRF-TOKEN", qlhs.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThaiGiaHan").value("DA_DUYET"))
            .andExpect(jsonPath("$.duLieu.hanTra").value(LocalDate.now().plusDays(14).toString()));

        // X1: chính phiên mượn đọc được đúng lượt đã duyệt, không đọc/ghi lượt khác, không tạo dữ liệu nghiệp vụ mới.
        Integer versionsBeforeLoanRead = jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblPhienBanBenhAn\" WHERE \"tblBenhAnId\" = ?::uuid", Integer.class, baId);
        mockMvc.perform(get("/api/emr/luot-kham/" + lkLoanId).cookie(qlhs02.sessionCookie()))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/emr/luot-kham/" + lkLoanId + "/benh-su")
                .cookie(qlhs02.sessionCookie(), qlhs02.csrfCookie()).header("X-XSRF-TOKEN", qlhs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON).content("{\"benhSu\":\"Không được ghi qua quyền mượn\"}"))
            .andExpect(status().isForbidden());
        Integer versionsAfterLoanRead = jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblPhienBanBenhAn\" WHERE \"tblBenhAnId\" = ?::uuid", Integer.class, baId);
        assertThat(versionsAfterLoanRead).isEqualTo(versionsBeforeLoanRead);

        String otherDepartmentDoctor = jdbcTemplate.queryForObject("""
            SELECT nv.id::text FROM smarthms."tblNhanVien" nv JOIN smarthms."tblGiayPhepHanhNghe" gp
              ON gp."tblNhanVienId" = nv.id AND gp."trangThaiXacMinh" = 'DA_XAC_MINH'
             AND (gp."ngayHetHan" IS NULL OR gp."ngayHetHan" >= CURRENT_DATE)
            WHERE nv."tblKhoaPhongId" = ?::uuid AND nv."trangThai" = 'DANG_LAM_VIEC'
            ORDER BY nv."maNhanVien" LIMIT 1
            """, String.class, KHOA_NOI_ID);
        MvcResult otherVisit = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(lt.sessionCookie(), lt.csrfCookie()).header("X-XSRF-TOKEN", lt.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", NB_THUONG_ID, "khoaPhongId", KHOA_NOI_ID, "bacSiPhuTrachId", otherDepartmentDoctor,
                    "loaiLuotKham", "NGOAI_TRU", "lyDoDenKham", "Bệnh án khác của cùng người bệnh"
                )))).andExpect(status().isOk()).andReturn();
        String otherVisitId = objectMapper.readTree(otherVisit.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        mockMvc.perform(get("/api/emr/luot-kham/" + otherVisitId).cookie(qlhs02.sessionCookie()))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/xu-ly?trangThaiMoi=DA_THU_HOI")
                .cookie(qlhs.sessionCookie(), qlhs.csrfCookie())
                .header("X-XSRF-TOKEN", qlhs.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_THU_HOI"))
            .andExpect(jsonPath("$.duLieu.ngayTra").isNotEmpty());
        mockMvc.perform(get("/api/emr/luot-kham/" + lkLoanId).cookie(qlhs02.sessionCookie()))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/xu-ly?trangThaiMoi=DANG_MUON")
                .cookie(qlhs.sessionCookie(), qlhs.csrfCookie())
                .header("X-XSRF-TOKEN", qlhs.csrfToken()))
            .andExpect(status().isBadRequest());

        MvcResult rejectedLoan = mockMvc.perform(post("/api/emr/phieu-muon")
                .cookie(qlhs02.sessionCookie(), qlhs02.csrfCookie()).header("X-XSRF-TOKEN", qlhs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("benhAnId", baId, "lyDoMuon", "Thử từ chối có lý do"))))
            .andExpect(status().isOk()).andReturn();
        String rejectedLoanId = objectMapper.readTree(rejectedLoan.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/emr/phieu-muon/" + rejectedLoanId + "/xu-ly?trangThaiMoi=TU_CHOI")
                .cookie(qlhs.sessionCookie(), qlhs.csrfCookie()).header("X-XSRF-TOKEN", qlhs.csrfToken()))
            .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/emr/phieu-muon/" + rejectedLoanId + "/xu-ly?trangThaiMoi=TU_CHOI&lyDoTuChoi=Thi%E1%BA%BFu+l%C3%BD+do+c%C3%B4ng+vi%E1%BB%87c")
                .cookie(qlhs.sessionCookie(), qlhs.csrfCookie()).header("X-XSRF-TOKEN", qlhs.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("TU_CHOI"));

        MvcResult expiryLoan = mockMvc.perform(post("/api/emr/phieu-muon")
                .cookie(qlhs02.sessionCookie(), qlhs02.csrfCookie()).header("X-XSRF-TOKEN", qlhs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("benhAnId", baId, "lyDoMuon", "Kiểm tra hết hạn ngay trong phiên"))))
            .andExpect(status().isOk()).andReturn();
        String expiryLoanId = objectMapper.readTree(expiryLoan.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/emr/phieu-muon/" + expiryLoanId + "/xu-ly?trangThaiMoi=DANG_MUON&hanTra=" + LocalDate.now().plusDays(7))
                .cookie(qlhs.sessionCookie(), qlhs.csrfCookie()).header("X-XSRF-TOKEN", qlhs.csrfToken()))
            .andExpect(status().isOk());
        mockMvc.perform(get("/api/emr/luot-kham/" + lkLoanId).cookie(qlhs02.sessionCookie()))
            .andExpect(status().isOk());
        // Chỉ dịch ngày hết hạn trong fixture DB cô lập; logic đọc vẫn chạy thật trong cùng phiên cookie.
        jdbcTemplate.update("UPDATE smarthms.\"tblPhieuMuonBenhAn\" SET \"hanTra\" = CURRENT_DATE - 1 WHERE id = ?::uuid", expiryLoanId);
        mockMvc.perform(get("/api/emr/luot-kham/" + lkLoanId).cookie(qlhs02.sessionCookie()))
            .andExpect(status().isForbidden());

        // RV-007: CLS moPhongLoiKetNoi=true -> THAT_BAI -> /fallback -> NHAP_TAY_FALLBACK
        MvcResult clsFailRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/chi-dinh-cls")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "dichVuId", DV_XET_NGHIEM_ID,
                    "khoaThucHienId", KHOA_XN_ID,
                    "loaiChiDinh", "XET_NGHIEM",
                    "guiNgay", true,
                    "moPhongLoiKetNoi", true
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThaiKetNoiLisPacs").value(org.hamcrest.Matchers.startsWith("Thất bại")))
            .andReturn();
        String clsFailId = objectMapper.readTree(clsFailRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/chi-dinh/" + clsFailId + "/fallback")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThaiKetNoiLisPacs").value(org.hamcrest.Matchers.startsWith("Nhập tay fallback")));

        // RV-014 + RV-007: Kê đơn vượt tồn kho -> 400; Dị ứng không lý do -> 400; Phát hành lỗi -> NHAP + THAT_BAI -> Fallback -> DA_PHAT_HANH + SHA-256
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/don-thuoc")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "danhSachThuoc", List.of(Map.of(
                        "thuocId", THUOC_PARA_ID,
                        "lieuMoiLan", "1 viên",
                        "soLanMoiNgay", 2,
                        "soNgay", 5,
                        "cachDung", "Uống",
                        "soLuong", 999999
                    ))
                ))))
            .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/don-thuoc")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "danhSachThuoc", List.of(Map.of(
                        "thuocId", THUOC_AZI_ID,
                        "lieuMoiLan", "1 viên",
                        "soLanMoiNgay", 1,
                        "soNgay", 3,
                        "cachDung", "Uống",
                        "soLuong", 3
                    ))
                ))))
            .andExpect(status().isBadRequest());

        MvcResult rxRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/don-thuoc")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "danhSachThuoc", List.of(Map.of(
                        "thuocId", THUOC_PARA_ID,
                        "lieuMoiLan", "1 viên",
                        "soLanMoiNgay", 2,
                        "soNgay", 5,
                        "cachDung", "Uống sau ăn",
                        "soLuong", 10
                    ))
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String rxId = objectMapper.readTree(rxRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/don-thuoc/" + rxId + "/phat-hanh")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "matKhauXacNhan", "SmartHMS@2026",
                    "moPhongLoiLienThong", true
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("NHAP"))
            .andExpect(jsonPath("$.duLieu.trangThaiLienThongQuocGia").value(org.hamcrest.Matchers.startsWith("Thất bại")));

        mockMvc.perform(post("/api/emr/don-thuoc/" + rxId + "/phat-hanh")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "matKhauXacNhan", "SmartHMS@2026",
                    "dungFallbackThuCong", true
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_PHAT_HANH"))
            .andExpect(jsonPath("$.duLieu.trangThaiLienThongQuocGia").value(org.hamcrest.Matchers.containsString("fallback")))
            .andExpect(jsonPath("$.duLieu.hashNoiDung").value(org.hamcrest.Matchers.hasLength(64)));

        // RV-013: AI ICD-10 thang điểm 0.00..1.00 và trả rỗng nếu không khớp
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/goi-y-icd")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("vanBanLamSang", "Sốt cao ho viêm phổi"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu[0].mucTinCay").value(org.hamcrest.Matchers.lessThanOrEqualTo(1.0)));

        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/goi-y-icd")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("vanBanLamSang", "zzzzalpha999beta"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu").isEmpty());

        // UC-EMR-28: bs02 (R) lập giấy chuyển tuyến -> tự duyệt bị chặn V4 -> bs01 (Trưởng khoa K) duyệt thành công & có hashNoiDung
        String bs02NvId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class);
        MvcResult gpBs02Res = mockMvc.perform(post("/api/hr/nhan-vien/" + bs02NvId + "/giay-phep")
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soGiayPhep", "GP-REG-BS02-" + (System.nanoTime() % 100000),
                    "phamViHanhNghe", "Khám chữa bệnh Nội khoa",
                    "ngayCap", "2024-01-01",
                    "ngayHetHan", LocalDate.now().plusYears(3).toString()
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String gpBs02Id = objectMapper.readTree(gpBs02Res.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/hr/giay-phep/" + gpBs02Id + "/xac-minh")
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("trangThaiXacMinh", "DA_XAC_MINH"))))
            .andExpect(status().isOk());

        MvcResult lkBs02Res = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(lt.sessionCookie(), lt.csrfCookie())
                .header("X-XSRF-TOKEN", lt.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", jdbcTemplate.queryForObject(
                        "SELECT id::text FROM smarthms.\"tblNguoiBenh\" WHERE \"maNguoiBenh\" = 'NB-2026-000002'", String.class),
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", bs02NvId,
                    "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "Kiểm thử chuyển tuyến V4 của bs02"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String lkBs02Id = objectMapper.readTree(lkBs02Res.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        MvcResult gctRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkBs02Id + "/giay-chuyen-tuyen")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "noiChuyenDen", "BV Bạch Mai",
                    "lyDoChuyen", "Cần hội chẩn tuyến trên",
                    "trinhDuyetNgay", true
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String gctId = objectMapper.readTree(gctRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/giay-chuyen-tuyen/" + gctId + "/duyet?pheDuyet=true")
                .cookie(bs02.sessionCookie(), bs02.csrfCookie())
                .header("X-XSRF-TOKEN", bs02.csrfToken()))
            .andExpect(status().is4xxClientError());

        mockMvc.perform(post("/api/emr/giay-chuyen-tuyen/" + gctId + "/duyet?pheDuyet=true")
                .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_DUYET"))
            .andExpect(jsonPath("$.duLieu.hashNoiDung").value(org.hamcrest.Matchers.hasLength(64)));

        // RV-010 + RV-018: HR-03 bảo toàn diaChi khi null, chặn đổi khoa trực tiếp, và kiểm tra 409 phienBan trên KhoaPhong
        MvcResult bs02NvDetail = mockMvc.perform(get("/api/hr/nhan-vien/" + jdbcTemplate.queryForObject(
                "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'bs02'", String.class))
                .cookie(qlns.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode bs02Node = objectMapper.readTree(bs02NvDetail.getResponse().getContentAsString()).get("duLieu");
        JsonNode nvNode = bs02Node.get("nhanVien");
        String nvId = nvNode.get("id").asText();

        // Đổi khoa trực tiếp qua PUT /api/hr/nhan-vien/{id} -> 400
        mockMvc.perform(put("/api/hr/nhan-vien/" + nvId)
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", nvNode.get("maNhanVien").asText()),
                    Map.entry("hoTen", nvNode.get("hoTen").asText()),
                    Map.entry("ngaySinh", nvNode.get("ngaySinh").asText()),
                    Map.entry("gioiTinh", nvNode.get("gioiTinh").asText()),
                    Map.entry("soCanCuoc", "001090000123"),
                    Map.entry("email", "bs02.new@quangmanh.vn"),
                    Map.entry("soDienThoai", "0901000222"),
                    Map.entry("khoaPhongId", KHOA_NOI_ID),
                    Map.entry("viTriViecLamId", nvNode.get("viTriViecLamId").asText()),
                    Map.entry("phienBan", nvNode.get("phienBan").asInt())
                ))))
            .andExpect(status().isBadRequest());

        // Gửi đúng khoaPhongId nhưng bỏ trống diaChi -> diaChi cũ không bị xóa mất
        String oldDiaChi = bs02Node.get("diaChi").asText("");
        mockMvc.perform(put("/api/hr/nhan-vien/" + nvId)
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", nvNode.get("maNhanVien").asText()),
                    Map.entry("hoTen", nvNode.get("hoTen").asText()),
                    Map.entry("ngaySinh", nvNode.get("ngaySinh").asText()),
                    Map.entry("gioiTinh", nvNode.get("gioiTinh").asText()),
                    Map.entry("soCanCuoc", "001090000123"),
                    Map.entry("email", "bs02.keepaddr@quangmanh.vn"),
                    Map.entry("soDienThoai", "0901000222"),
                    Map.entry("khoaPhongId", KHOA_KKB_ID),
                    Map.entry("viTriViecLamId", nvNode.get("viTriViecLamId").asText()),
                    Map.entry("phienBan", nvNode.get("phienBan").asInt())
                ))))
            .andExpect(status().isOk());
        String newDiaChi = jdbcTemplate.queryForObject(
            "SELECT \"diaChi\" FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, nvId);
        assertThat(newDiaChi).isEqualTo(oldDiaChi);

        // RV-018: gửi phienBan cũ cho PUT /api/hr/khoa-phong/{id} -> 409 Conflict
        mockMvc.perform(put("/api/hr/khoa-phong/" + KHOA_KKB_ID)
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "id", KHOA_KKB_ID,
                    "maKhoa", "KKB",
                    "tenKhoa", "Khoa Khám bệnh Test Stale",
                    "loaiKhoa", "LAM_SANG",
                    "phienBan", -1
                ))))
            .andExpect(status().isConflict());

        // RV-012: Thu hồi quyết định ĐÃ ÁP DỤNG hoặc người soạn tự thu hồi bị chặn
        MvcResult draftRes = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-REVOKE-TEST",
                    "tblNhanVienId", nvId,
                    "loaiQuyetDinh", "DIEU_CHUYEN",
                    "ngayHieuLuc", LocalDate.now().plusDays(10).toString(),
                    "lyDo", "Test thu hồi V4",
                    "khoaMoiId", KHOA_NOI_ID,
                    "viTriMoiId", nvNode.get("viTriViecLamId").asText()
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String qdDraftId = objectMapper.readTree(draftRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // qlns là người soạn không được tự thu hồi (V4); bgd là người có thẩm quyền khác thu hồi DU_THAO thành công
        mockMvc.perform(post("/api/hr/quyet-dinh/" + qdDraftId + "/thu-hoi")
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("lyDoThuHoi", "Tự thu hồi"))))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/hr/quyet-dinh/" + qdDraftId + "/thu-hoi")
                .cookie(bgd.sessionCookie(), bgd.csrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("lyDoThuHoi", "Hủy dự thảo"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_THU_HOI"));

        // NRV-005: Chặn thu hồi quyết định đã DA_AP_DUNG kể cả khi thực hiện bởi Ban Giám đốc (khác người lập)
        String qdAppliedId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblQuyetDinhNhanSu\" WHERE \"trangThai\" = 'DA_AP_DUNG' LIMIT 1",
            String.class);
        if (qdAppliedId == null) {
            MvcResult qdAppRes = mockMvc.perform(post("/api/hr/quyet-dinh")
                    .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                    .header("X-XSRF-TOKEN", qlns.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "soQuyetDinh", "QD-APPLIED-TEST",
                        "tblNhanVienId", nvId,
                        "loaiQuyetDinh", "BO_NHIEM",
                        "ngayHieuLuc", LocalDate.now().plusDays(1).toString(),
                        "lyDo", "Bổ nhiệm test chặn thu hồi"
                    ))))
                .andExpect(status().isOk())
                .andReturn();
            qdAppliedId = objectMapper.readTree(qdAppRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();
            mockMvc.perform(post("/api/hr/quyet-dinh/" + qdAppliedId + "/duyet")
                    .cookie(bgd.sessionCookie(), bgd.csrfCookie())
                    .header("X-XSRF-TOKEN", bgd.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true))))
                .andExpect(status().isOk());
        }
        mockMvc.perform(post("/api/hr/quyet-dinh/" + qdAppliedId + "/thu-hoi")
                .cookie(bgd.sessionCookie(), bgd.csrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("lyDoThuHoi", "Thử thu hồi quyết định đã áp dụng"))))
            .andExpect(status().isBadRequest());

        // RV-014 (PQ-04 đa vai trò): Dù gán thêm vai trò lâm sàng cho qtht01, vẫn phải bị chặn 403 khi truy cập EMR
        String qthtId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'qtht01'", String.class);
        String bsRoleId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblVaiTro\" WHERE \"maVaiTro\" = 'ROLE_BS'", String.class);
        String qthtNvId = jdbcTemplate.queryForObject(
            "SELECT \"tblNhanVienId\"::text FROM smarthms.\"tblTaiKhoan\" WHERE \"tenDangNhap\" = 'qtht01'", String.class);
        String gvtTestId = jdbcTemplate.queryForObject(
            "INSERT INTO smarthms.\"tblGanVaiTro\" (\"id\", \"tblTaiKhoanId\", \"tblVaiTroId\", \"tuNgay\", \"nguoiGanId\", \"trangThai\") "
                + "VALUES (gen_random_uuid(), ?::uuid, ?::uuid, CURRENT_DATE, ?::uuid, 'HIEU_LUC') RETURNING id::text",
            String.class, qthtId, bsRoleId, qthtNvId);
        try {
            mockMvc.perform(get("/api/emr/luot-kham").cookie(qtht.sessionCookie()))
                .andExpect(status().isForbidden());
        } finally {
            jdbcTemplate.update("DELETE FROM smarthms.\"tblGanVaiTro\" WHERE id = ?::uuid", gvtTestId);
        }
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử RV-009: thu hồi phiên tức thời khi nhân sự đình chỉ/điều chuyển và cô lập transaction REQUIRES_NEW HR -> SYS khi SYS gặp lỗi
     */
    @Test
    void rv009ShouldRevokeSessionsImmediatelyAndIsolateSysSyncErrorsInRequiresNew() throws Exception {
        AuthSession qlns = login("qlns01");
        AuthSession bgd = login("bgd01");
        AuthSession qtht = login("qtht01");

        // Tạo nhân viên và tài khoản tạm để test đình chỉ thu hồi phiên & lỗi đồng bộ điều chuyển
        String viTriBsId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblViTriViecLam\" WHERE \"canGiayPhep\" = true LIMIT 1", String.class);
        MvcResult nvRes = mockMvc.perform(post("/api/hr/nhan-vien")
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.ofEntries(
                    Map.entry("maNhanVien", "NV-REVOKE-99"),
                    Map.entry("hoTen", "Bác sĩ Kiểm thử Cô lập"),
                    Map.entry("ngaySinh", "1991-05-10"),
                    Map.entry("gioiTinh", "NAM"),
                    Map.entry("soCanCuoc", "001091887766"),
                    Map.entry("email", "revoke99@quangmanh.vn"),
                    Map.entry("soDienThoai", "0912887766"),
                    Map.entry("khoaPhongId", KHOA_KKB_ID),
                    Map.entry("viTriViecLamId", viTriBsId)
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String tempNvId = objectMapper.readTree(nvRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // Hồ sơ mới ở trạng thái CHO_NHAN_VIEC (BR-HR-08): tiếp nhận chính thức trước khi điều chuyển/đình chỉ
        MvcResult qdTnRes = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-TIEPNHAN-99",
                    "tblNhanVienId", tempNvId,
                    "loaiQuyetDinh", "TIEP_NHAN",
                    "ngayHieuLuc", LocalDate.now().toString(),
                    "lyDo", "Tiếp nhận nhân viên mới NV-REVOKE-99"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String qdTnId = objectMapper.readTree(qdTnRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/hr/quyet-dinh/" + qdTnId + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.csrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_AP_DUNG"));


        MvcResult tkRes = mockMvc.perform(post("/api/sys/tai-khoan")
                .cookie(qtht.sessionCookie(), qtht.csrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tblNhanVienId", tempNvId,
                    "tenDangNhap", "bs_rev99",
                    "matKhauTam", "SmartHMS@2026"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String tempTkId = objectMapper.readTree(tkRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        String bsRoleId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblVaiTro\" WHERE \"maVaiTro\" = 'ROLE_BS'", String.class);

        mockMvc.perform(post("/api/sys/tai-khoan/" + tempTkId + "/vai-tro")
                .cookie(qtht.sessionCookie(), qtht.csrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "tblVaiTroId", bsRoleId,
                    "khoaApDungId", KHOA_KKB_ID,
                    "tuNgay", LocalDate.now().toString()
                ))))
            .andExpect(status().isOk());

        // bs_rev99 đăng nhập lấy session cookie hoạt động bình thường
        AuthSession tempUser = login("bs_rev99");
        mockMvc.perform(get("/api/sys/tai-khoan/cua-toi").cookie(tempUser.sessionCookie()))
            .andExpect(status().isOk());

        // Kích hoạt lỗi SYS có chủ đích khi đồng bộ điều chuyển thông qua trigger PostgreSQL tạm thời
        jdbcTemplate.execute(
            "CREATE OR REPLACE FUNCTION smarthms.fn_test_fail_sys_sync() RETURNS TRIGGER AS $$ "
                + "BEGIN IF NEW.\"lyDoThuHoi\" LIKE '%Điều chuyển công tác%' THEN RAISE EXCEPTION 'Simulated SYS sync failure'; END IF; "
                + "RETURN NEW; END; $$ LANGUAGE plpgsql;"
        );
        jdbcTemplate.execute(
            "CREATE TRIGGER trg_test_fail_sys BEFORE UPDATE ON smarthms.\"tblGanVaiTro\" "
                + "FOR EACH ROW EXECUTE FUNCTION smarthms.fn_test_fail_sys_sync();"
        );
        String skDieuChuyenId = null;
        try {
            MvcResult qdDcRes = mockMvc.perform(post("/api/hr/quyet-dinh")
                    .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                    .header("X-XSRF-TOKEN", qlns.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "soQuyetDinh", "QD-ISOLATE-01",
                        "tblNhanVienId", tempNvId,
                        "loaiQuyetDinh", "DIEU_CHUYEN",
                        "ngayHieuLuc", LocalDate.now().toString(),
                        "lyDo", "__TEST_FAIL_SYS__ kiểm thử transaction isolation",
                        "khoaMoiId", KHOA_NOI_ID,
                        "viTriMoiId", viTriBsId
                    ))))
                .andExpect(status().isOk())
                .andReturn();
            String qdDcId = objectMapper.readTree(qdDcRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

            // BGĐ duyệt -> HR quyết định ĐÃ ÁP DỤNG (khoa mới KHOA_NOI_ID), còn SYS đánh dấu LOI trong REQUIRES_NEW và giữ audit LOI
            mockMvc.perform(post("/api/hr/quyet-dinh/" + qdDcId + "/duyet")
                    .cookie(bgd.sessionCookie(), bgd.csrfCookie())
                    .header("X-XSRF-TOKEN", bgd.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duLieu.trangThai").value("DA_AP_DUNG"));

            assertThat(jdbcTemplate.queryForObject(
                "SELECT \"tblKhoaPhongId\"::text FROM smarthms.\"tblNhanVien\" WHERE id = ?::uuid", String.class, tempNvId))
                .isEqualTo(KHOA_NOI_ID);

            skDieuChuyenId = jdbcTemplate.queryForObject(
                "SELECT id::text FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblNhanVienId\" = ?::uuid ORDER BY \"ngayTao\" DESC LIMIT 1",
                String.class, tempNvId);
            assertThat(jdbcTemplate.queryForObject(
                "SELECT \"trangThaiGui\" FROM smarthms.\"tblSuKienNhanSu\" WHERE id = ?::uuid", String.class, skDieuChuyenId))
                .isEqualTo("LOI");
            assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM smarthms.\"tblNhatKy\" WHERE \"maDoiTuong\" = ? AND \"ketQua\" = 'LOI'",
                Integer.class, skDieuChuyenId))
                .isGreaterThanOrEqualTo(1);
        } finally {
            jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_test_fail_sys ON smarthms.\"tblGanVaiTro\"");
            jdbcTemplate.execute("DROP FUNCTION IF EXISTS smarthms.fn_test_fail_sys_sync()");
        }

        // Sau khi hết lỗi hạ tầng, qtht01 chạy lại UC-SYS-12 -> DA_GUI thành công
        mockMvc.perform(post("/api/sys/su-kien-nhan-su/" + skDieuChuyenId + "/ap-dung")
                .cookie(qtht.sessionCookie(), qtht.csrfCookie())
                .header("X-XSRF-TOKEN", qtht.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("ghiChuXuLy", "Chạy lại sau khi khắc phục"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThaiGui").value("DA_GUI"));

        // Kiểm thử đình chỉ thu hồi phiên ngay lập tức (phiên mới của bs_rev99 bị hủy -> 401)
        AuthSession tempUser2 = login("bs_rev99");
        MvcResult qdDc2Res = mockMvc.perform(post("/api/hr/quyet-dinh")
                .cookie(qlns.sessionCookie(), qlns.csrfCookie())
                .header("X-XSRF-TOKEN", qlns.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "soQuyetDinh", "QD-SUSPEND-99",
                    "tblNhanVienId", tempNvId,
                    "loaiQuyetDinh", "DINH_CHI",
                    "ngayHieuLuc", LocalDate.now().toString(),
                    "lyDo", "Đình chỉ công tác thu hồi phiên ngay"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String qdDc2Id = objectMapper.readTree(qdDc2Res.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/hr/quyet-dinh/" + qdDc2Id + "/duyet")
                .cookie(bgd.sessionCookie(), bgd.csrfCookie())
                .header("X-XSRF-TOKEN", bgd.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_AP_DUNG"));

        mockMvc.perform(get("/api/sys/tai-khoan/cua-toi").cookie(tempUser2.sessionCookie()))
            .andExpect(status().isUnauthorized());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm thử hồi quy tập trung NRV-001..NRV-005 (state machine tiến độ CLS, giao ca ngoài khoa rollback toàn transaction, HttpMessageNotReadableException HTTP 400, phân biệt tồn kho = 0)
     */
    @Test
    void nrv001To005TargetedGuardsShouldBlockInvalidClsTransitionsCrossDeptHandoverAndBadRequests() throws Exception {
        AuthSession lt = login("lt01");
        AuthSession bs01 = login("bs01");
        AuthSession ktv01 = login("ktv01");
        AuthSession dd01 = login("dd01");

        MvcResult lkKkbRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(lt.sessionCookie(), lt.csrfCookie())
                .header("X-XSRF-TOKEN", lt.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", NB_THUONG_ID,
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", BS01_NV_ID,
                    "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "Kiểm thử NRV-001..005"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String lkKkbId = objectMapper.readTree(lkKkbRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // NRV-001: Kiểm thử state machine tiến độ CLS (hợp lệ tiến tới & chặn chuyển ngược / sau HOAN_THANH)
        MvcResult clsRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkKkbId + "/chi-dinh-cls")
                .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "dichVuId", DV_XET_NGHIEM_ID,
                    "khoaThucHienId", KHOA_XN_ID,
                    "loaiChiDinh", "XET_NGHIEM",
                    "guiNgay", true
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String clsId = objectMapper.readTree(clsRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // Luồng hợp lệ: DA_GUI -> DA_NHAN -> DANG_THUC_HIEN
        mockMvc.perform(patch("/api/emr/chi-dinh/" + clsId + "/tien-do")
                .cookie(ktv01.sessionCookie(), ktv01.csrfCookie())
                .header("X-XSRF-TOKEN", ktv01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("trangThaiMoi", "DA_NHAN"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_NHAN"));

        mockMvc.perform(patch("/api/emr/chi-dinh/" + clsId + "/tien-do")
                .cookie(ktv01.sessionCookie(), ktv01.csrfCookie())
                .header("X-XSRF-TOKEN", ktv01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("trangThaiMoi", "DANG_THUC_HIEN"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DANG_THUC_HIEN"));

        // Chặn chuyển ngược DANG_THUC_HIEN -> DA_NHAN
        mockMvc.perform(patch("/api/emr/chi-dinh/" + clsId + "/tien-do")
                .cookie(ktv01.sessionCookie(), ktv01.csrfCookie())
                .header("X-XSRF-TOKEN", ktv01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("trangThaiMoi", "DA_NHAN"))))
            .andExpect(status().isBadRequest());

        // Trả kết quả -> HOAN_THANH, sau đó chặn cập nhật ngược lại /tien-do
        mockMvc.perform(post("/api/emr/chi-dinh/" + clsId + "/ket-qua")
                .cookie(ktv01.sessionCookie(), ktv01.csrfCookie())
                .header("X-XSRF-TOKEN", ktv01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "chiSo", Map.of("GLU", "5.2"),
                    "ketLuan", "Bình thường",
                    "nguon", "LIS",
                    "ketQuaNguyKich", false
                ))))
            .andExpect(status().isOk());

        mockMvc.perform(patch("/api/emr/chi-dinh/" + clsId + "/tien-do")
                .cookie(ktv01.sessionCookie(), ktv01.csrfCookie())
                .header("X-XSRF-TOKEN", ktv01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("trangThaiMoi", "DA_NHAN"))))
            .andExpect(status().isBadRequest());

        // NRV-002: Giao ca điều dưỡng chứa lượt khám ngoài khoa -> từ chối 403 & rollback toàn transaction
        String otherDeptLkId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblLuotKham\" WHERE \"tblKhoaPhongId\" <> ?::uuid AND \"trangThai\" <> 'DA_HUY' LIMIT 1",
            String.class, KHOA_KKB_ID);
        assertThat(otherDeptLkId).isNotBlank();
        int beforeGiaoCaCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM smarthms.\"tblBienBanGiaoCa\"", Integer.class);
        int beforeDongGcCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM smarthms.\"tblDongGiaoCa\"", Integer.class);

        mockMvc.perform(post("/api/emr/giao-ca")
                .cookie(dd01.sessionCookie(), dd01.csrfCookie())
                .header("X-XSRF-TOKEN", dd01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "khoaPhongId", KHOA_KKB_ID,
                    "caTruc", "CHIEU",
                    "guiBanGiao", true,
                    "danhSachNguoiBenh", List.of(
                        Map.of("luotKhamId", lkKkbId, "tinhTrang", "Ổn", "canHoiLai", false),
                        Map.of("luotKhamId", otherDeptLkId, "tinhTrang", "Ngoài khoa", "canHoiLai", false)
                    )
                ))))
            .andExpect(status().isForbidden());

        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM smarthms.\"tblBienBanGiaoCa\"", Integer.class))
            .isEqualTo(beforeGiaoCaCount);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM smarthms.\"tblDongGiaoCa\"", Integer.class))
            .isEqualTo(beforeDongGcCount);

        // Giao ca cùng khoa bỏ trống canHoiLai (NRV-003) -> hoạt động bình thường với mặc định false
        mockMvc.perform(post("/api/emr/giao-ca")
                .cookie(dd01.sessionCookie(), dd01.csrfCookie())
                .header("X-XSRF-TOKEN", dd01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "khoaPhongId", KHOA_KKB_ID,
                    "caTruc", "CHIEU",
                    "guiBanGiao", false,
                    "danhSachNguoiBenh", List.of(
                        Map.of("luotKhamId", lkKkbId, "tinhTrang", "Theo dõi ngoại trú")
                    )
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSachNguoiBenh[0].canHoiLai").value(false));

        // NRV-003: Sai enum / kiểu dữ liệu / JSON hỏng / thiếu @NotNull -> HTTP 400 tiếng Việt, không 500, không lộ stacktrace
        MvcResult badEnumRes = mockMvc.perform(post("/api/emr/giao-ca")
                .cookie(dd01.sessionCookie(), dd01.csrfCookie())
                .header("X-XSRF-TOKEN", dd01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"khoaPhongId\":\"" + KHOA_KKB_ID + "\",\"caTruc\":\"KHONG_TON_TAI\",\"danhSachNguoiBenh\":[]}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.thanhCong").value(false))
            .andReturn();
        String badBody = badEnumRes.getResponse().getContentAsString();
        assertThat(badBody).doesNotContain("vn.edu.ptit").doesNotContain("jackson").doesNotContain("Exception");

        mockMvc.perform(post("/api/emr/giao-ca")
                .cookie(dd01.sessionCookie(), dd01.csrfCookie())
                .header("X-XSRF-TOKEN", dd01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"khoaPhongId\":\"" + KHOA_KKB_ID + "\",\"caTruc\":\"SANG\",\"guiBanGiao\":\"khong_phai_boolean\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.thanhCong").value(false));

        String baIdForMissingField = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblBenhAn\" WHERE \"tblLuotKhamId\" = ?::uuid", String.class, lkKkbId);
        mockMvc.perform(post("/api/emr/benh-an/" + baIdForMissingField + "/khoa")
                .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"matKhauXacNhan\":\"SmartHMS@2026\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.thanhCong").value(false));

        // NRV-004: Kiểm tra thuốc tồn kho = 0 hiển thị rõ Hết tồn kho dự kiến (không đánh đồng Chưa rõ tồn) và cho phép kê ngoại trú
        mockMvc.perform(get("/api/emr/thuoc?tuKhoa=Tramadol")
                .cookie(bs01.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach[0].tonKhoKhaDung").value(0))
            .andExpect(jsonPath("$.duLieu.danhSach[0].trangThaiTonKho").value("Hết tồn kho dự kiến"));

        String zeroStockThuocId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblThuoc\" WHERE \"maThuoc\" = 'TH0192' LIMIT 1", String.class);
        mockMvc.perform(post("/api/emr/luot-kham/" + lkKkbId + "/don-thuoc")
                .cookie(bs01.sessionCookie(), bs01.csrfCookie())
                .header("X-XSRF-TOKEN", bs01.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "danhSachThuoc", List.of(Map.of(
                        "thuocId", zeroStockThuocId,
                        "lieuMoiLan", "1 viên",
                        "soLanMoiNgay", 2,
                        "soNgay", 3,
                        "cachDung", "Uống khi đau",
                        "soLuong", 6
                    ))
                ))))
            .andExpect(status().isOk());
    }
}
