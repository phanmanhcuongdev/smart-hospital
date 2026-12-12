package vn.edu.ptit.smarthms.emr;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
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
import vn.edu.ptit.smarthms.SmartHmsApplication;
import vn.edu.ptit.smarthms.common.util.BaoMatHashUtil;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử tích hợp 36 UC module EMR qua Testcontainers PostgreSQL 17, gồm cả 4 UC mức M, V4 và phạm vi T 4 giờ
 */
@SpringBootTest(classes = SmartHmsApplication.class)
@AutoConfigureMockMvc
@Testcontainers
class EmrModuleIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.2-alpine");

    private static final String KHOA_KKB_ID = "3f709528-7195-564c-a89f-5eda451c8397";
    private static final String KHOA_NOI_ID = "bc8420a0-1756-523f-8c9f-436239b4da39";
    private static final String KHOA_XN_ID = "4b4b4042-77c2-54be-8bdd-26ab8efd700f";
    private static final String BS01_NV_ID = "a5ead8f5-c48f-54eb-9429-f5cabc1f60ca";
    private static final String NB_ALLERGY_AZI_ID = "10c4b2c1-6a52-57d9-b588-ae8ef6513f52";
    private static final String THUOC_AZI_ID = "1d3b215e-c37e-55f2-9ce2-7c01ef735cbe";
    private static final String THUOC_PARA_ID = "c8f043be-2b3b-54db-a653-59ca225eff82";
    private static final String DV_XET_NGHIEM_ID = "dd282297-c89d-58b7-8e2f-e4844c166aaf";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đóng các lượt còn mở do nhiều ca tích hợp dùng chung người bệnh seed để không xung đột B11
     */
    @BeforeEach
    void closePreviousOpenVisitsForSharedPatientFixture() {
        // Các ca tích hợp dùng chung người bệnh hạt giống; đóng lượt còn mở để fixture không vi phạm B11.
        jdbcTemplate.update("""
            UPDATE smarthms."tblLuotKham"
            SET "trangThai" = 'DA_HUY', "lyDoHuy" = 'Đóng lượt còn mở từ fixture tích hợp trước'
            WHERE "tblNguoiBenhId" = ? AND "tblKhoaPhongId" = ?
              AND "trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'DANG_DIEU_TRI', 'VANG')
            """, java.util.UUID.fromString(NB_ALLERGY_AZI_ID), java.util.UUID.fromString(KHOA_KKB_ID));
    }

    private record AuthSession(Cookie sessionCookie, Cookie csrfCookie, String csrfToken) {}

    private AuthSession login(String username) throws Exception {
        MvcResult csrfRes = mockMvc.perform(get("/api/sys/csrf"))
            .andExpect(status().isOk())
            .andReturn();
        Cookie xsrf = csrfRes.getResponse().getCookie("XSRF-TOKEN");
        String token = objectMapper.readTree(csrfRes.getResponse().getContentAsString())
            .get("duLieu").get("token").asText();

        String body = objectMapper.writeValueAsString(Map.of(
            "tenDangNhap", username,
            "matKhau", "SmartHMS@2026"
        ));
        MvcResult loginRes = mockMvc.perform(post("/api/sys/dang-nhap")
                .cookie(xsrf)
                .header("X-XSRF-TOKEN", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andReturn();

        Cookie sessionCookie = loginRes.getResponse().getCookie("SMARTHMS_SESSION");
        Cookie freshXsrf = loginRes.getResponse().getCookie("XSRF-TOKEN");
        if (freshXsrf == null) {
            freshXsrf = xsrf;
        }
        MvcResult csrf2 = mockMvc.perform(get("/api/sys/csrf").cookie(sessionCookie, freshXsrf))
            .andExpect(status().isOk())
            .andReturn();
        Cookie finalXsrf = csrf2.getResponse().getCookie("XSRF-TOKEN");
        if (finalXsrf == null) finalXsrf = freshXsrf;
        String finalToken = objectMapper.readTree(csrf2.getResponse().getContentAsString())
            .get("duLieu").get("token").asText();
        return new AuthSession(sessionCookie, finalXsrf, finalToken);
    }

    @Test
    void slice4AOutpatientExamVitalsDeterministicIcd10AndCloseEncounter() throws Exception {
        AuthSession ltSession = login("lt01");
        AuthSession bs01Session = login("bs01");
        AuthSession dd01Session = login("dd01");

        // Tra cứu người bệnh dị ứng Azithromycin (NOI-PAT-EMR-01)
        mockMvc.perform(get("/api/emr/nguoi-benh?tuKhoa=NB-")
                .cookie(ltSession.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach").isArray());

        // B13: chuẩn hóa từ khóa, chặn từ khóa ngắn, giới hạn tối đa 10; API trả cùng tập với từ khóa có dấu.
        mockMvc.perform(get("/api/emr/nguoi-benh?tuKhoa=a&kichThuoc=100").cookie(ltSession.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach").isEmpty());
        MvcResult limitedSearch = mockMvc.perform(get("/api/emr/nguoi-benh?tuKhoa=nguyen&kichThuoc=100").cookie(ltSession.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode limited = objectMapper.readTree(limitedSearch.getResponse().getContentAsString()).get("duLieu");
        assertThat(limited.get("kichThuoc").asInt()).isEqualTo(10);
        assertThat(limited.get("danhSach").size()).isLessThanOrEqualTo(10);
        MvcResult accentedSearch = mockMvc.perform(get("/api/emr/nguoi-benh?tuKhoa=nguyễn&kichThuoc=100").cookie(ltSession.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        assertThat(objectMapper.readTree(accentedSearch.getResponse().getContentAsString())
            .get("duLieu").get("danhSach").size()).isEqualTo(limited.get("danhSach").size());

        // UC-EMR-02: Lễ tân mở lượt khám cho bs01 (có CCHN hợp lệ)
        MvcResult openRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie())
                .header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", NB_ALLERGY_AZI_ID,
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", BS01_NV_ID,
                    "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "Sốt cao 39.5 độ, ho khạc đờm và khó thở 2 ngày nay"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_KHAM"))
            .andReturn();
        String lkId = objectMapper.readTree(openRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // UC-EMR-01: bs01 xem danh sách lượt khám
        mockMvc.perform(get("/api/emr/luot-kham")
                .cookie(bs01Session.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach").isNotEmpty());

        // UC-EMR-03: gọi bệnh nhân vào khám
        mockMvc.perform(patch("/api/emr/luot-kham/" + lkId + "/trang-thai")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("trangThaiMoi", "DANG_KHAM"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DANG_KHAM"));

        // UC-EMR-04 + UC-EMR-25: Ghi sinh hiệu bất thường -> tự sinh cảnh báo sinh hiệu
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/sinh-hieu")
                .cookie(dd01Session.sessionCookie(), dd01Session.csrfCookie())
                .header("X-XSRF-TOKEN", dd01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "mach", 136,
                    "nhietDo", 39.6,
                    "huyetApTamThu", 125,
                    "huyetApTamTruong", 80,
                    "nhipTho", 24,
                    "spO2", 90,
                    "nguon", "NHAP_TAY"
                ))))
            .andExpect(status().isOk());

        // B3: biên mạch 25/250 được nhận; 24, 300 bị từ chối; nhập lại sai không làm mất bản đo hợp lệ cũ.
        String originalVitalId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblSinhHieu\" WHERE \"tblLuotKhamId\" = ?::uuid ORDER BY \"thoiGianDo\" DESC LIMIT 1",
            String.class, lkId);
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/sinh-hieu")
                .cookie(dd01Session.sessionCookie(), dd01Session.csrfCookie())
                .header("X-XSRF-TOKEN", dd01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("mach", 25, "nguon", "NHAP_TAY"))))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/sinh-hieu")
                .cookie(dd01Session.sessionCookie(), dd01Session.csrfCookie())
                .header("X-XSRF-TOKEN", dd01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("mach", 250, "nguon", "NHAP_TAY"))))
            .andExpect(status().isOk());
        for (int invalidPulse : List.of(24, 300)) {
            mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/sinh-hieu")
                    .cookie(dd01Session.sessionCookie(), dd01Session.csrfCookie())
                    .header("X-XSRF-TOKEN", dd01Session.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of(
                        "mach", invalidPulse, "nguon", "NHAP_TAY",
                        "thayTheSinhHieuId", originalVitalId, "lyDoNhapLai", "Nhập lại sai ngưỡng B3"
                    ))))
                .andExpect(status().is4xxClientError());
        }
        assertThat(jdbcTemplate.queryForObject(
            "SELECT \"hopLe\" FROM smarthms.\"tblSinhHieu\" WHERE id = ?::uuid", Boolean.class, originalVitalId)).isTrue();

        // UC-EMR-05: Xem diễn biến sinh hiệu
        MvcResult vitalsRes = mockMvc.perform(get("/api/emr/luot-kham/" + lkId + "/sinh-hieu")
                .cookie(bs01Session.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        boolean originalAbnormalReadingPresent = false;
        for (JsonNode reading : objectMapper.readTree(vitalsRes.getResponse().getContentAsString()).get("duLieu")) {
            if (reading.hasNonNull("nhietDo") && reading.get("nhietDo").asDouble() == 39.6) {
                originalAbnormalReadingPresent = true;
            }
        }
        assertThat(originalAbnormalReadingPresent).isTrue();

        // UC-EMR-06: Lưu bệnh sử & khám bệnh
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/benh-su")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "benhSu", "Người bệnh sốt cao, ho khạc đờm vàng và ran ẩm hai đáy phổi",
                    "khamBoPhan", "Phổi ran ẩm rải rác"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.soPhienBan").value(1));

        // UC-EMR-36 (M): Gợi ý ICD-10 tất định và chọn mã xác nhận
        MvcResult goiYRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/goi-y-icd")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "vanBanLamSang", "Bệnh nhân sốt cao, ho khạc đờm, viêm phổi ran ẩm"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu").isNotEmpty())
            .andReturn();
        String goiYId = objectMapper.readTree(goiYRes.getResponse().getContentAsString())
            .get("duLieu").get(0).get("id").asText();

        MvcResult chonRes = mockMvc.perform(post("/api/emr/goi-y-icd/" + goiYId + "/chon")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("SO_BO"))
            .andReturn();
        String chanDoanId = objectMapper.readTree(chonRes.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();

        // B2: không cho tạo chẩn đoán chính thứ hai; chẩn đoán kèm trên cùng lượt vẫn hợp lệ.
        String secondIcdId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblDanhMucICD10\" WHERE \"dangDung\" = true AND id <> ?::uuid ORDER BY \"maICD\" LIMIT 1",
            String.class, objectMapper.readTree(chonRes.getResponse().getContentAsString()).get("duLieu").get("icd10Id").asText());
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/chan-doan")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "icd10Id", secondIcdId, "loaiChanDoan", "CHINH", "ghiChu", "B2: chẩn đoán chính thứ hai"
                ))))
            .andExpect(status().isConflict());
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/chan-doan")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "icd10Id", secondIcdId, "loaiChanDoan", "KEM_THEO", "ghiChu", "B2: chẩn đoán kèm"
                ))))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/emr/chan-doan/" + chanDoanId + "/huy")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("lyDo", "Thay chẩn đoán chính sau khi đánh giá lại lâm sàng"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_HUY"));
        MvcResult replacementPrimary = mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/chan-doan")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "icd10Id", secondIcdId, "loaiChanDoan", "CHINH", "ghiChu", "Chẩn đoán chính thay thế sau hủy có lý do"
                ))))
            .andExpect(status().isOk()).andReturn();
        chanDoanId = objectMapper.readTree(replacementPrimary.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // UC-EMR-08: Xác nhận chẩn đoán
        mockMvc.perform(post("/api/emr/chan-doan/" + chanDoanId + "/xac-nhan")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("XAC_DINH"));

        // UC-EMR-09: Xem lịch sử khám
        mockMvc.perform(get("/api/emr/nguoi-benh/" + NB_ALLERGY_AZI_ID + "/lich-su")
                .cookie(bs01Session.sessionCookie()))
            .andExpect(status().isOk());

        // UC-EMR-19: Kết thúc lượt khám ngoại trú
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/ket-thuc")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("ketLuan", "Viêm phổi cộng đồng mức độ nhẹ, điều trị ngoại trú"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("HOAN_THANH"));

        // X2: BIL và APT được tạo riêng, có khóa sự kiện riêng và ở trạng thái chờ đồng bộ.
        Map<String, Object> sync = jdbcTemplate.queryForMap("""
            SELECT "bilTrangThaiDongBo" AS bil_state, "bilPayload"::text AS bil_payload,
                   "aptTrangThaiDongBo" AS apt_state, "aptPayload"::text AS apt_payload
            FROM smarthms."tblLuotKham" WHERE id = ?::uuid
            """, lkId);
        assertThat(sync.get("bil_state")).isEqualTo("CHO_GUI");
        assertThat(sync.get("apt_state")).isEqualTo("CHO_GUI");
        JsonNode bilPayload = objectMapper.readTree((String) sync.get("bil_payload"));
        JsonNode aptPayload = objectMapper.readTree((String) sync.get("apt_payload"));
        assertThat(bilPayload.get("eventId").asText()).isEqualTo(lkId + ":BIL");
        assertThat(bilPayload.get("ketLuan").asText()).contains("Viêm phổi");
        assertThat(aptPayload.get("eventId").asText()).isEqualTo(lkId + ":APT");
        assertThat(aptPayload.has("ngayHenTaiKham")).isTrue();
        assertThat(bilPayload.get("eventId").asText()).isNotEqualTo(aptPayload.get("eventId").asText());

        // X2: gửi lại thao tác kết thúc trên cùng lượt trả snapshot hiện có, không tạo lại BIL/APT.
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/ket-thuc")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("ketLuan", "Nội dung retry không được ghi đè"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("HOAN_THANH"));
        Map<String, Object> syncAfterRetry = jdbcTemplate.queryForMap("""
            SELECT "bilTrangThaiDongBo" AS bil_state, "bilPayload"::text AS bil_payload,
                   "aptTrangThaiDongBo" AS apt_state, "aptPayload"::text AS apt_payload
            FROM smarthms."tblLuotKham" WHERE id = ?::uuid
            """, lkId);
        assertThat(syncAfterRetry).containsExactlyInAnyOrderEntriesOf(sync);
        assertThat(jdbcTemplate.queryForObject("""
            SELECT count(*) FROM smarthms."tblLuotKham"
            WHERE "bilPayload"->>'eventId' = ?
            """, Integer.class, lkId + ":BIL")).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("""
            SELECT count(*) FROM smarthms."tblLuotKham"
            WHERE "aptPayload"->>'eventId' = ?
            """, Integer.class, lkId + ":APT")).isEqualTo(1);

        // B2: hai request tạo chẩn đoán chính thực sự chạy đồng thời, chỉ một giao dịch được commit.
        String concurrentPatientId = jdbcTemplate.queryForObject("""
            SELECT nb.id::text FROM smarthms."tblNguoiBenh" nb
            WHERE nb."trangThai" = 'HOAT_DONG' AND NOT EXISTS (
                SELECT 1 FROM smarthms."tblLuotKham" lk WHERE lk."tblNguoiBenhId" = nb.id
                  AND lk."tblKhoaPhongId" = ?::uuid
                  AND lk."trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','DANG_DIEU_TRI','VANG')
            ) ORDER BY nb."maNguoiBenh" LIMIT 1
            """, String.class, KHOA_KKB_ID);
        MvcResult concurrentVisit = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie()).header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", concurrentPatientId, "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", BS01_NV_ID, "loaiLuotKham", "NGOAI_TRU", "lyDoDenKham", "B2 đồng thời"
                )))).andExpect(status().isOk()).andReturn();
        String concurrentVisitId = objectMapper.readTree(concurrentVisit.getResponse().getContentAsString()).get("duLieu").get("id").asText();
        String primaryBody = objectMapper.writeValueAsString(Map.of(
            "icd10Id", secondIcdId, "loaiChanDoan", "CHINH", "ghiChu", "B2 concurrent primary"
        ));
        CountDownLatch primaryStart = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> {
                primaryStart.await();
                return mockMvc.perform(post("/api/emr/luot-kham/" + concurrentVisitId + "/chan-doan")
                    .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie()).header("X-XSRF-TOKEN", bs01Session.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON).content(primaryBody)).andReturn().getResponse().getStatus();
            });
            var second = executor.submit(() -> {
                primaryStart.await();
                return mockMvc.perform(post("/api/emr/luot-kham/" + concurrentVisitId + "/chan-doan")
                    .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie()).header("X-XSRF-TOKEN", bs01Session.csrfToken())
                    .contentType(MediaType.APPLICATION_JSON).content(primaryBody)).andReturn().getResponse().getStatus();
            });
            primaryStart.countDown();
            assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                .containsExactlyInAnyOrder(200, 409);
        }
        assertThat(jdbcTemplate.queryForObject("""
            SELECT count(*) FROM smarthms."tblChanDoan" WHERE "tblLuotKhamId" = ?::uuid
              AND "loaiChanDoan" = 'CHINH' AND "trangThai" <> 'DA_HUY'
            """, Integer.class, concurrentVisitId)).isEqualTo(1);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ nghiệm thu theo phạm vi đã chốt
     * Mục đích: Xác minh UC-EMR-19 tạo một gói BIL/APT riêng và thao tác kết thúc lặp không tạo trùng (X2)
     */
    @Test
    void x2ShouldCreateDistinctHandoffsOnceOnRepeatedEncounterCompletion() throws Exception {
        AuthSession ltSession = login("lt01");
        AuthSession bsSession = login("bs01");
        String patientId = jdbcTemplate.queryForObject("""
            SELECT nb.id::text FROM smarthms."tblNguoiBenh" nb
            WHERE nb."trangThai" = 'HOAT_DONG' AND NOT EXISTS (
                SELECT 1 FROM smarthms."tblLuotKham" lk
                WHERE lk."tblNguoiBenhId" = nb.id AND lk."tblKhoaPhongId" = ?::uuid
                  AND lk."trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'DANG_DIEU_TRI', 'VANG')
            ) ORDER BY nb."maNguoiBenh" LIMIT 1
            """, String.class, KHOA_KKB_ID);
        String icd10Id = jdbcTemplate.queryForObject("""
            SELECT id::text FROM smarthms."tblDanhMucICD10" WHERE "dangDung" = true ORDER BY "maICD" LIMIT 1
            """, String.class);

        MvcResult opened = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie())
                .header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", patientId, "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", BS01_NV_ID, "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "X2: ca kiểm chứng chống tạo trùng BIL/APT"
                ))))
            .andExpect(status().isOk()).andReturn();
        String luotKhamId = objectMapper.readTree(opened.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();

        MvcResult diagnosis = mockMvc.perform(post("/api/emr/luot-kham/" + luotKhamId + "/chan-doan")
                .cookie(bsSession.sessionCookie(), bsSession.csrfCookie())
                .header("X-XSRF-TOKEN", bsSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "icd10Id", icd10Id, "loaiChanDoan", "CHINH", "ghiChu", "X2 chẩn đoán chính"
                ))))
            .andExpect(status().isOk()).andReturn();
        String diagnosisId = objectMapper.readTree(diagnosis.getResponse().getContentAsString())
            .get("duLieu").get("id").asText();
        mockMvc.perform(post("/api/emr/chan-doan/" + diagnosisId + "/xac-nhan")
                .cookie(bsSession.sessionCookie(), bsSession.csrfCookie())
                .header("X-XSRF-TOKEN", bsSession.csrfToken()))
            .andExpect(status().isOk());

        Map<String, Object> completionBody = Map.of("ketLuan", "Kết luận UC-EMR-19 kiểm tra BIL và APT");
        mockMvc.perform(post("/api/emr/luot-kham/" + luotKhamId + "/ket-thuc")
                .cookie(bsSession.sessionCookie(), bsSession.csrfCookie())
                .header("X-XSRF-TOKEN", bsSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(completionBody)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("HOAN_THANH"));

        Map<String, Object> beforeRetry = jdbcTemplate.queryForMap("""
            SELECT "bilTrangThaiDongBo" AS bil_state, "bilPayload"::text AS bil_payload,
                   "aptTrangThaiDongBo" AS apt_state, "aptPayload"::text AS apt_payload
            FROM smarthms."tblLuotKham" WHERE id = ?::uuid
            """, luotKhamId);
        JsonNode bil = objectMapper.readTree((String) beforeRetry.get("bil_payload"));
        JsonNode apt = objectMapper.readTree((String) beforeRetry.get("apt_payload"));
        assertThat(beforeRetry.get("bil_state")).isEqualTo("CHO_GUI");
        assertThat(beforeRetry.get("apt_state")).isEqualTo("CHO_GUI");
        assertThat(bil.get("eventId").asText()).isEqualTo(luotKhamId + ":BIL");
        assertThat(bil.get("ketLuan").asText()).contains("UC-EMR-19");
        assertThat(apt.get("eventId").asText()).isEqualTo(luotKhamId + ":APT");
        assertThat(apt.has("ngayHenTaiKham")).isTrue();
        assertThat(bil.get("eventId").asText()).isNotEqualTo(apt.get("eventId").asText());

        mockMvc.perform(post("/api/emr/luot-kham/" + luotKhamId + "/ket-thuc")
                .cookie(bsSession.sessionCookie(), bsSession.csrfCookie())
                .header("X-XSRF-TOKEN", bsSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("ketLuan", "Kết luận retry không được ghi đè"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("HOAN_THANH"));

        Map<String, Object> afterRetry = jdbcTemplate.queryForMap("""
            SELECT "bilTrangThaiDongBo" AS bil_state, "bilPayload"::text AS bil_payload,
                   "aptTrangThaiDongBo" AS apt_state, "aptPayload"::text AS apt_payload
            FROM smarthms."tblLuotKham" WHERE id = ?::uuid
            """, luotKhamId);
        assertThat(afterRetry).containsExactlyInAnyOrderEntriesOf(beforeRetry);
        assertThat(jdbcTemplate.queryForObject("""
            SELECT count(*) FROM smarthms."tblLuotKham" WHERE "bilPayload"->>'eventId' = ?
            """, Integer.class, luotKhamId + ":BIL")).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("""
            SELECT count(*) FROM smarthms."tblLuotKham" WHERE "aptPayload"->>'eventId' = ?
            """, Integer.class, luotKhamId + ":APT")).isEqualTo(1);
    }

    @Test
    void slice4BClsWorkflowCriticalAlerts30MinAnd10MinAndPrescriptionAllergyReauth() throws Exception {
        AuthSession ltSession = login("lt01");
        AuthSession bs01Session = login("bs01");
        AuthSession ktvSession = login("ktv01");

        MvcResult openRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie())
                .header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", NB_ALLERGY_AZI_ID,
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", BS01_NV_ID,
                    "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "Kiểm tra huyết học và sốt cao"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String lkId = objectMapper.readTree(openRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // UC-EMR-10: Tạo chỉ định CLS và gửi ngay
        MvcResult clsRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/chi-dinh-cls")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "dichVuId", DV_XET_NGHIEM_ID,
                    "khoaThucHienId", KHOA_XN_ID,
                    "loaiChiDinh", "XET_NGHIEM",
                    "guiNgay", true
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_GUI"))
            .andReturn();
        String clsId = objectMapper.readTree(clsRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // UC-EMR-12: ktv01 cập nhật tiến độ
        mockMvc.perform(patch("/api/emr/chi-dinh/" + clsId + "/tien-do")
                .cookie(ktvSession.sessionCookie(), ktvSession.csrfCookie())
                .header("X-XSRF-TOKEN", ktvSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("trangThaiMoi", "DANG_THUC_HIEN"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DANG_THUC_HIEN"));

        // UC-EMR-13: Trả kết quả nguy kịch -> tự tạo cảnh báo KET_QUA (hạn 30 phút)
        mockMvc.perform(post("/api/emr/chi-dinh/" + clsId + "/ket-qua")
                .cookie(ktvSession.sessionCookie(), ktvSession.csrfCookie())
                .header("X-XSRF-TOKEN", ktvSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "chiSo", Map.of("WBC", "22.5 G/L", "PLT", "35 G/L"),
                    "ketLuan", "Giảm tiểu cầu nặng cần xử trí khẩn",
                    "nguon", "LIS",
                    "ketQuaNguyKich", true,
                    "chiSoNguyKich", "PLT 35 G/L",
                    "nguongNguyKich", "< 50 G/L"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.soPhienBan").value(1));

        // UC-EMR-14: Bác sĩ xem và đánh dấu đã đọc kết quả CLS
        mockMvc.perform(get("/api/emr/luot-kham/" + lkId + "/ket-qua?danhDauDaDoc=true")
                .cookie(bs01Session.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu[0].daDoc").value(true));

        // UC-EMR-15 (M): Xác nhận cảnh báo CLS nguy kịch với DTO riêng (DEV-002)
        MvcResult cbRes = mockMvc.perform(get("/api/emr/canh-bao?loai=KET_QUA&trangThai=CHO_XAC_NHAN")
                .cookie(bs01Session.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode cbArr = objectMapper.readTree(cbRes.getResponse().getContentAsString()).get("duLieu");
        String cbClsId = null;
        for (JsonNode n : cbArr) {
            if (lkId.equals(n.get("luotKhamId").asText())) {
                cbClsId = n.get("id").asText();
                break;
            }
        }
        assertThat(cbClsId).isNotNull();

        mockMvc.perform(post("/api/emr/canh-bao/" + cbClsId + "/xac-nhan")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "huongXuTriKetQua", "Đã thông báo hội chẩn huyết học và truyền khối tiểu cầu"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_XAC_NHAN"));

        // UC-EMR-16: Lập đơn thuốc trùng dị ứng Azithromycin không nhập lý do -> bị chặn HTTP 400
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/don-thuoc")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "danhSachThuoc", List.of(Map.of(
                        "thuocId", THUOC_AZI_ID,
                        "lieuMoiLan", "1 viên",
                        "soLanMoiNgay", 1,
                        "soNgay", 5,
                        "cachDung", "Uống sau ăn",
                        "soLuong", 5
                    ))
                ))))
            .andExpect(status().isBadRequest());

        // UC-EMR-16 + UC-EMR-17 + UC-EMR-18: Kê đơn an toàn Paracetamol, phát hành re-auth sai mật khẩu bị chặn, đúng mật khẩu thành công
        MvcResult donRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/don-thuoc")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "danhSachThuoc", List.of(Map.of(
                        "thuocId", THUOC_PARA_ID,
                        "lieuMoiLan", "1 viên",
                        "soLanMoiNgay", 3,
                        "soNgay", 3,
                        "cachDung", "Uống khi sốt >= 38.5°C",
                        "soLuong", 9
                    ))
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String donId = objectMapper.readTree(donRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/don-thuoc/" + donId + "/phat-hanh")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("matKhauXacNhan", "SaiMatKhau"))))
            .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/emr/don-thuoc/" + donId + "/phat-hanh")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("matKhauXacNhan", "SmartHMS@2026"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_PHAT_HANH"));
    }

    @Test
    void b11C1ShouldSerializeConcurrentOpenAndAllowOtherDepartmentAndReopen() throws Exception {
        AuthSession receptionist = login("lt01");
        AuthSession doctor = login("bs01");
        String patientId = jdbcTemplate.queryForObject("""
            SELECT nb.id::text FROM smarthms."tblNguoiBenh" nb
            WHERE nb."trangThai" = 'HOAT_DONG' AND NOT EXISTS (
                SELECT 1 FROM smarthms."tblLuotKham" lk WHERE lk."tblNguoiBenhId" = nb.id
                  AND lk."trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','DANG_DIEU_TRI','VANG')
            ) ORDER BY nb."maNguoiBenh" LIMIT 1
            """, String.class);
        String requestBody = objectMapper.writeValueAsString(Map.of(
            "nguoiBenhId", patientId, "khoaPhongId", KHOA_KKB_ID, "bacSiPhuTrachId", BS01_NV_ID,
            "loaiLuotKham", "NGOAI_TRU", "lyDoDenKham", "B11/C1 request đồng thời"
        ));
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> {
                start.await();
                return mockMvc.perform(post("/api/emr/luot-kham")
                    .cookie(receptionist.sessionCookie(), receptionist.csrfCookie())
                    .header("X-XSRF-TOKEN", receptionist.csrfToken()).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andReturn();
            });
            var second = executor.submit(() -> {
                start.await();
                return mockMvc.perform(post("/api/emr/luot-kham")
                    .cookie(receptionist.sessionCookie(), receptionist.csrfCookie())
                    .header("X-XSRF-TOKEN", receptionist.csrfToken()).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andReturn();
            });
            start.countDown();
            MvcResult firstResult = first.get(10, TimeUnit.SECONDS);
            MvcResult secondResult = second.get(10, TimeUnit.SECONDS);
            assertThat(List.of(firstResult.getResponse().getStatus(), secondResult.getResponse().getStatus()))
                .containsExactlyInAnyOrder(200, 409);
        }
        String winningVisitId = jdbcTemplate.queryForObject("""
            SELECT id::text FROM smarthms."tblLuotKham" WHERE "tblNguoiBenhId" = ?::uuid
              AND "tblKhoaPhongId" = ?::uuid AND "trangThai" = 'CHO_KHAM'
            """, String.class, patientId, KHOA_KKB_ID);
        assertThat(jdbcTemplate.queryForObject("""
            SELECT count(*) FROM smarthms."tblLuotKham" WHERE "tblNguoiBenhId" = ?::uuid
              AND "tblKhoaPhongId" = ?::uuid AND "trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','DANG_DIEU_TRI','VANG')
            """, Integer.class, patientId, KHOA_KKB_ID)).isEqualTo(1);

        String noiDoctorId = jdbcTemplate.queryForObject("""
            SELECT nv.id::text FROM smarthms."tblNhanVien" nv JOIN smarthms."tblGiayPhepHanhNghe" gp
              ON gp."tblNhanVienId" = nv.id AND gp."trangThaiXacMinh" = 'DA_XAC_MINH'
             AND (gp."ngayHetHan" IS NULL OR gp."ngayHetHan" >= CURRENT_DATE)
            WHERE nv."tblKhoaPhongId" = ?::uuid AND nv."trangThai" = 'DANG_LAM_VIEC'
            ORDER BY nv."maNhanVien" LIMIT 1
            """, String.class, KHOA_NOI_ID);
        mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(receptionist.sessionCookie(), receptionist.csrfCookie()).header("X-XSRF-TOKEN", receptionist.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", patientId, "khoaPhongId", KHOA_NOI_ID, "bacSiPhuTrachId", noiDoctorId,
                    "loaiLuotKham", "NGOAI_TRU", "lyDoDenKham", "B11 khác khoa"
                ))))
            .andExpect(status().isOk());
        mockMvc.perform(patch("/api/emr/luot-kham/" + winningVisitId + "/trang-thai")
                .cookie(doctor.sessionCookie(), doctor.csrfCookie()).header("X-XSRF-TOKEN", doctor.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("trangThaiMoi", "DA_HUY", "lyDoHuy", "B11 đóng lượt để kiểm thử mở lại"))))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(receptionist.sessionCookie(), receptionist.csrfCookie()).header("X-XSRF-TOKEN", receptionist.csrfToken())
                .contentType(MediaType.APPLICATION_JSON).content(requestBody))
            .andExpect(status().isOk());
        // C1: lễ tân có EMR-02 để mở lượt; danh sách lượt khám vẫn yêu cầu quyền riêng EMR-01.
        mockMvc.perform(get("/api/emr/luot-kham").cookie(receptionist.sessionCookie()))
            .andExpect(status().isForbidden());
    }

    @Test
    void slice4CAnd4DInpatientVitalAlertRecordLockV4SupplementLoanEmergencyScopeTAndAudit() throws Exception {
        AuthSession ltSession = login("lt01");
        AuthSession bs01Session = login("bs01");
        AuthSession bs02Session = login("bs02");
        AuthSession dd01Session = login("dd01");
        AuthSession dd02Session = login("dd02");
        AuthSession qlhsSession = login("qlhs01");

        // Cấp phép hành nghề hợp lệ tạm thời cho bs02 trong test DB (để bs02 trình ký & bs01 Trưởng khoa duyệt V4)
        jdbcTemplate.update("""
            INSERT INTO smarthms."tblGiayPhepHanhNghe" ("id", "soGiayPhep", "tblNhanVienId", "phamViHanhNghe", "noiCap", "ngayCap", "ngayHetHan", "trangThaiXacMinh")
            VALUES (gen_random_uuid(), 'TEST-CCHN-BS02', 'aa941539-be2c-5a66-bf8e-53ec847003c8', 'Khám bệnh đa khoa', 'Sở Y tế Hà Nội', CURRENT_DATE - 365, CURRENT_DATE + 730, 'DA_XAC_MINH')
            ON CONFLICT ("soGiayPhep") DO NOTHING
            """);

        // Chọn người bệnh còn hoạt động chưa có lượt mở tại KKB để fixture độc lập với seed và các test trước.
        String inpatientPatientId = jdbcTemplate.queryForObject("""
            SELECT nb.id::text FROM smarthms."tblNguoiBenh" nb
            WHERE nb."trangThai" = 'HOAT_DONG' AND NOT EXISTS (
                SELECT 1 FROM smarthms."tblLuotKham" lk
                WHERE lk."tblNguoiBenhId" = nb.id AND lk."tblKhoaPhongId" = ?::uuid
                  AND lk."trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'DANG_DIEU_TRI', 'VANG')
            ) ORDER BY nb."maNguoiBenh" LIMIT 1
            """, String.class, KHOA_KKB_ID);
        // Mở lượt khám phân cho bs02 tại KKB
        MvcResult openRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie())
                .header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", inpatientPatientId,
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", "aa941539-be2c-5a66-bf8e-53ec847003c8",
                    "loaiLuotKham", "NOI_TRU",
                    "lyDoDenKham", "Đau thắt ngực theo dõi thiếu máu cơ tim"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String lkId = objectMapper.readTree(openRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // UC-EMR-21: bs02 ra y lệnh nội trú -> sinh lịch thực hiện
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/y-lenh")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "loaiYLenh", "THEO_DOI",
                    "noiDung", "Theo dõi sinh hiệu và SpO2 mỗi 4 giờ",
                    "tanSuat", "3 lần/ngày",
                    "soLanDuKien", 2,
                    "khoangCachGio", 4,
                    "kyNgay", true
                ))))
            .andExpect(status().isOk());

        // UC-EMR-04 + UC-EMR-24 + UC-EMR-25 (M)
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/sinh-hieu")
                .cookie(dd01Session.sessionCookie(), dd01Session.csrfCookie())
                .header("X-XSRF-TOKEN", dd01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "mach", 148,
                    "huyetApTamThu", 190,
                    "huyetApTamTruong", 110,
                    "spO2", 86,
                    "nguon", "NHAP_TAY"
                ))))
            .andExpect(status().isOk());

        MvcResult shCbList = mockMvc.perform(get("/api/emr/canh-bao?loai=SINH_HIEU&trangThai=CHO_XAC_NHAN")
                .cookie(dd01Session.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        String cbShId = null;
        for (JsonNode n : objectMapper.readTree(shCbList.getResponse().getContentAsString()).get("duLieu")) {
            if (lkId.equals(n.get("luotKhamId").asText())) {
                cbShId = n.get("id").asText();
                break;
            }
        }
        assertThat(cbShId).isNotNull();

        mockMvc.perform(post("/api/emr/canh-bao/" + cbShId + "/xu-ly")
                .cookie(dd01Session.sessionCookie(), dd01Session.csrfCookie())
                .header("X-XSRF-TOKEN", dd01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "cachXuLySinhHieu", "Cho thở oxy 3L/phút và báo bác sĩ trực ngay",
                    "daBaoBacSiTruc", true
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_XAC_NHAN"));

        // UC-EMR-26: dd01 lập giao ca -> dd02 nhận ca
        MvcResult gcRes = mockMvc.perform(post("/api/emr/giao-ca")
                .cookie(dd01Session.sessionCookie(), dd01Session.csrfCookie())
                .header("X-XSRF-TOKEN", dd01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "khoaPhongId", KHOA_KKB_ID,
                    "caTruc", "CHIEU",
                    "guiBanGiao", true,
                    "danhSachNguoiBenh", List.of(Map.of(
                        "luotKhamId", lkId,
                        "tinhTrang", "Đang thở oxy 3L/phút",
                        "luuY", "Theo dõi HA liên tục",
                        "canHoiLai", true
                    ))
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String gcId = objectMapper.readTree(gcRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/giao-ca/" + gcId + "/nhan")
                .cookie(dd02Session.sessionCookie(), dd02Session.csrfCookie())
                .header("X-XSRF-TOKEN", dd02Session.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_NHAN"));

        // UC-EMR-22, 23, 24 trước khi trình ký & khóa bệnh án (bảo đảm luồng lâm sàng hợp lệ)
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/hoi-chan")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "lyDoHoiChan", "Ca bệnh phức tạp cần hội chẩn liên chuyên khoa",
                    "thanhPhan", "BS Điều trị, Trưởng khoa Nội",
                    "ketLuan", "Theo dõi sát điện tim",
                    "huongXuTri", "Tiếp tục phác đồ nội trú",
                    "kyKetLuan", false
                ))))
            .andExpect(status().isOk());

        MvcResult detailForYl = mockMvc.perform(get("/api/emr/luot-kham/" + lkId)
                .cookie(dd01Session.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        String lanId = objectMapper.readTree(detailForYl.getResponse().getContentAsString())
            .get("duLieu").get("lichThucHienYLenh").get(0).get("id").asText();

        mockMvc.perform(post("/api/emr/lan-thuc-hien/" + lanId + "/xac-nhan")
                .cookie(dd01Session.sessionCookie(), dd01Session.csrfCookie())
                .header("X-XSRF-TOKEN", dd01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("daThucHien", true))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.ketQua").value("DA_LAM"));

        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/phieu-cham-soc")
                .cookie(dd01Session.sessionCookie(), dd01Session.csrfCookie())
                .header("X-XSRF-TOKEN", dd01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "capChamSoc", "CAP_1",
                    "nhanDinh", "Người bệnh tỉnh, tiếp xúc tốt",
                    "canThiep", "Thực hiện y lệnh thở oxy",
                    "danhGia", "SpO2 cải thiện lên 96%"
                ))))
            .andExpect(status().isOk());

        // UC-EMR-06 -> UC-EMR-29 -> UC-EMR-30 (V4 khóa bệnh án) -> UC-EMR-31 -> UC-EMR-32
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/benh-su")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("benhSu", "Đau ngực sau xương ức lan vai trái"))))
            .andExpect(status().isOk());

        MvcResult detailRes = mockMvc.perform(get("/api/emr/luot-kham/" + lkId)
                .cookie(bs02Session.sessionCookie()))
            .andExpect(status().isOk())
            .andReturn();
        String benhAnId = objectMapper.readTree(detailRes.getResponse().getContentAsString())
            .get("duLieu").get("benhAn").get("id").asText();

        mockMvc.perform(post("/api/emr/benh-an/" + benhAnId + "/trinh-ky")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true, "matKhauXacNhan", "SmartHMS@2026"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_DUYET"));

        // Bốn mắt V4: bs02 tự khóa bị 403
        mockMvc.perform(post("/api/emr/benh-an/" + benhAnId + "/khoa")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true, "matKhauXacNhan", "SmartHMS@2026"))))
            .andExpect(status().isForbidden());

        // bs01 (Trưởng khoa) duyệt và khóa bệnh án
        mockMvc.perform(post("/api/emr/benh-an/" + benhAnId + "/khoa")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true, "matKhauXacNhan", "SmartHMS@2026"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_KHOA"))
            .andExpect(jsonPath("$.duLieu.hashNoiDung").isNotEmpty());

        // Bệnh án đã khóa -> chặn sửa trực tiếp tất cả thao tác lâm sàng (UC-EMR-06, 07, 10, 16, 21, 22, 24), phải lập bổ sung UC-EMR-31 & V4 xác nhận UC-EMR-32
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/benh-su")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("benhSu", "Cố tình sửa bản gốc đã khóa"))))
            .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/y-lenh")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "loaiYLenh", "THEO_DOI", "noiDung", "Cố tình ra y lệnh sau khóa", "tanSuat", "1 lần",
                    "soLanDuKien", 1, "khoangCachGio", 4, "kyNgay", true
                ))))
            .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/hoi-chan")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("lyDoHoiChan", "Thử ghi hội chẩn sau khóa", "kyKetLuan", false))))
            .andExpect(status().isBadRequest());

        MvcResult bbsRes = mockMvc.perform(post("/api/emr/benh-an/" + benhAnId + "/ban-bo-sung")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "noiDung", "Bổ sung kết quả điện tâm đồ lúc nhập khoa",
                    "lyDo", "Bổ sung thông tin chuyên môn sau khóa theo Thông tư 13/2025"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String bbsId = objectMapper.readTree(bbsRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/ban-bo-sung/" + bbsId + "/xac-nhan")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("pheDuyet", true))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_XAC_NHAN"));

        // UC-EMR-34 (M): chọn người bệnh chưa có lượt mở ở Khoa Nội, tạo 1 lượt ngoài khoa của bs02,
        // sau đó xác nhận 403 và mở khẩn cấp phạm vi T 4 giờ.
        String bs03NvId = jdbcTemplate.queryForObject(
            "SELECT id::text FROM smarthms.\"tblNhanVien\" WHERE \"maNhanVien\" = 'NV0010'", String.class);
        String emergencyPatientId = jdbcTemplate.queryForObject("""
            SELECT nb.id::text FROM smarthms."tblNguoiBenh" nb
            WHERE nb."trangThai" = 'HOAT_DONG' AND NOT EXISTS (
                SELECT 1 FROM smarthms."tblLuotKham" lk
                WHERE lk."tblNguoiBenhId" = nb.id AND lk."tblKhoaPhongId" = ?::uuid
                  AND lk."trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'DANG_DIEU_TRI', 'VANG')
            ) ORDER BY nb."maNguoiBenh" LIMIT 1
            """, String.class, KHOA_NOI_ID);
        MvcResult otherRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie())
                .header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", emergencyPatientId,
                    "khoaPhongId", KHOA_NOI_ID,
                    "bacSiPhuTrachId", bs03NvId,
                    "loaiLuotKham", "NOI_TRU",
                    "lyDoDenKham", "Cấp cứu tụt huyết áp ngoài khoa"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String otherLkId = objectMapper.readTree(otherRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(get("/api/emr/luot-kham/" + otherLkId)
                .cookie(bs02Session.sessionCookie()))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/emr/quyen-khan-cap")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "luotKhamId", otherLkId,
                    "lyDo", "Bác sĩ trực cấp cứu hội chẩn khẩn ca tụt huyết áp nặng",
                    "matKhauXacNhan", "SmartHMS@2026"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.conHieuLuc").value(true));

        // Sau khi mở khẩn cấp 4 giờ phạm vi T, bs02 đọc được hồ sơ khẩn cấp
        mockMvc.perform(get("/api/emr/luot-kham/" + otherLkId)
                .cookie(bs02Session.sessionCookie()))
            .andExpect(status().isOk());

        // UC-EMR-33: Cho mượn V4
        MvcResult pmRes = mockMvc.perform(post("/api/emr/phieu-muon")
                .cookie(bs02Session.sessionCookie(), bs02Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs02Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "benhAnId", benhAnId,
                    "lyDoMuon", "Tham khảo điều trị ca bệnh tương đồng"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String pmId = objectMapper.readTree(pmRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/xu-ly?trangThaiMoi=DANG_MUON&hanTra=" + java.time.LocalDate.now().plusDays(7))
                .cookie(qlhsSession.sessionCookie(), qlhsSession.csrfCookie())
                .header("X-XSRF-TOKEN", qlhsSession.csrfToken()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DANG_MUON"));

        // UC-EMR-35: QLHS xem nhật ký truy cập bệnh án (TrangPhanHoi<NhatKyPhanHoi> theo DEV-002)
        mockMvc.perform(get("/api/emr/nhat-ky-truy-cap")
                .cookie(qlhsSession.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.danhSach").isNotEmpty());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đối chiếu hash seed của đơn nhiều dòng và giấy ra viện với payload Java (A9)
     */
    @Test
    void shouldMatchSeedDocumentHashesWithJavaPayloadA9() {
        List<Map<String, Object>> prescriptions = jdbcTemplate.queryForList("""
            SELECT d."id"::text AS id, d."maDon" AS ma_don, d."tblLuotKhamId"::text AS luot_id,
                   d."nguoiKyId"::text AS nguoi_ky_id, d."hashNoiDung" AS hash
              FROM smarthms."tblDonThuoc" d
             WHERE d."trangThai" IN ('DA_PHAT_HANH', 'DA_CAP_PHAT')
               AND d."hashNoiDung" IS NOT NULL AND d."nguoiTao" IS NULL AND d."nguoiSua" IS NULL
               AND NOT EXISTS (SELECT 1 FROM smarthms."tblDongThuoc" dt
                                WHERE dt."tblDonThuocId" = d."id"
                                  AND (dt."nguoiTao" IS NOT NULL OR dt."nguoiSua" IS NOT NULL))
             ORDER BY d."maDon"
            """);
        assertThat(prescriptions).isNotEmpty();

        for (Map<String, Object> prescription : prescriptions) {
            StringBuilder raw = new StringBuilder(prescription.get("ma_don") + "|" + prescription.get("luot_id")
                + "|" + prescription.get("nguoi_ky_id"));
            List<Map<String, Object>> lines = jdbcTemplate.queryForList("""
                SELECT t."maThuoc" AS ma_thuoc, dt."soLuong" AS so_luong, dt."lieuMoiLan" AS lieu
                  FROM smarthms."tblDongThuoc" dt
                  JOIN smarthms."tblThuoc" t ON t."id" = dt."tblThuocId"
                 WHERE dt."tblDonThuocId" = ?::uuid
                 ORDER BY dt."ngayTao", dt."id"
                """, prescription.get("id"));
            for (Map<String, Object> line : lines) {
                raw.append(';').append(line.get("ma_thuoc")).append(':').append(line.get("so_luong"))
                    .append(':').append(line.get("lieu"));
            }
            assertThat(prescription.get("hash")).isEqualTo(BaoMatHashUtil.sha256Hex(raw.toString()));
        }

        List<Map<String, Object>> dischargePapers = jdbcTemplate.queryForList("""
            SELECT g."soGiay" AS so_giay, g."tblLuotKhamId"::text AS luot_id,
                   g."chanDoanRaVien" AS chan_doan, g."tomTatBenhAn" AS tom_tat, g."hashNoiDung" AS hash
              FROM smarthms."tblGiayRaVien" g
             WHERE g."trangThai" = 'DA_KY' AND g."hashNoiDung" IS NOT NULL
               AND g."nguoiTao" IS NULL AND g."nguoiSua" IS NULL
             ORDER BY g."soGiay"
            """);
        assertThat(dischargePapers).isNotEmpty();
        for (Map<String, Object> paper : dischargePapers) {
            String raw = paper.get("so_giay") + "|" + paper.get("luot_id") + "|" + paper.get("chan_doan")
                + "|" + (paper.get("tom_tat") == null ? "null" : paper.get("tom_tat"));
            assertThat(paper.get("hash")).isEqualTo(BaoMatHashUtil.sha256Hex(raw));
        }
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm tra các bất biến dữ liệu seed sau Flyway V6/V7 cho A1, A3-A8, A10 trên DB sạch
     */
    @Test
    void shouldKeepSeedDataConsistentAcrossA1ToA10AfterV7() {
        Map<String, String> countQueries = Map.ofEntries(
            Map.entry("A1_open_charts_not_draft", """
                SELECT count(*) FROM smarthms."tblBenhAn" ba JOIN smarthms."tblLuotKham" lk ON lk."id" = ba."tblLuotKhamId"
                 WHERE ba."nguoiTao" IS NULL AND lk."nguoiTao" IS NULL
                   AND lk."trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','VANG','DANG_DIEU_TRI')
                   AND ba."trangThai" IN ('DA_KHOA','CHO_DUYET')
                """),
            Map.entry("A1_open_charts_have_supplement_or_loan", """
                SELECT (SELECT count(*) FROM smarthms."tblBanBoSung" b JOIN smarthms."tblBenhAn" ba ON ba."id" = b."tblBenhAnId"
                         JOIN smarthms."tblLuotKham" lk ON lk."id" = ba."tblLuotKhamId"
                         WHERE b."nguoiTao" IS NULL AND ba."nguoiTao" IS NULL AND lk."nguoiTao" IS NULL
                           AND lk."trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','VANG','DANG_DIEU_TRI'))
                     + (SELECT count(*) FROM smarthms."tblPhieuMuonBenhAn" p JOIN smarthms."tblBenhAn" ba ON ba."id" = p."tblBenhAnId"
                         JOIN smarthms."tblLuotKham" lk ON lk."id" = ba."tblLuotKhamId"
                         WHERE p."nguoiTao" IS NULL AND ba."nguoiTao" IS NULL AND lk."nguoiTao" IS NULL
                           AND lk."trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','VANG','DANG_DIEU_TRI'))
                """),
            Map.entry("A3_active_staff_without_active_contract", """
                SELECT count(*) FROM smarthms."tblNhanVien" nv
                 WHERE nv."nguoiTao" IS NULL AND nv."trangThai" IN ('DANG_LAM_VIEC','TAM_DINH_CHI')
                   AND NOT EXISTS (SELECT 1 FROM smarthms."tblHopDongLaoDong" hd WHERE hd."tblNhanVienId" = nv."id" AND hd."trangThai" = 'HIEU_LUC' AND hd."nguoiTao" IS NULL)
                """),
            Map.entry("A3_multiple_active_contracts", """
                SELECT count(*) FROM (SELECT "tblNhanVienId" FROM smarthms."tblHopDongLaoDong" WHERE "trangThai" = 'HIEU_LUC' AND "nguoiTao" IS NULL
                                      GROUP BY "tblNhanVienId" HAVING count(*) > 1) d
                """),
            Map.entry("A4_practicing_staff_without_valid_license_except_demo_bs02", """
                SELECT count(*) FROM smarthms."tblNhanVien" nv
                  JOIN smarthms."tblViTriViecLam" vt ON vt."id" = nv."tblViTriViecLamId" AND vt."maViTri" IN ('BS','BSCK')
                 WHERE nv."nguoiTao" IS NULL AND nv."trangThai" = 'DANG_LAM_VIEC' AND nv."maNhanVien" <> 'NV0004'
                   AND NOT EXISTS (SELECT 1 FROM smarthms."tblGiayPhepHanhNghe" g WHERE g."tblNhanVienId" = nv."id" AND g."nguoiTao" IS NULL
                                    AND g."trangThaiXacMinh" = 'DA_XAC_MINH' AND (g."ngayHetHan" IS NULL OR g."ngayHetHan" >= CURRENT_DATE))
                """),
            Map.entry("A5_open_visit_wrong_doctor_department_or_license", """
                SELECT count(*) FROM smarthms."tblLuotKham" lk JOIN smarthms."tblNhanVien" nv ON nv."id" = lk."bacSiPhuTrachId"
                 WHERE lk."nguoiTao" IS NULL AND nv."nguoiTao" IS NULL
                   AND lk."trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','VANG','DANG_DIEU_TRI')
                   AND (nv."tblKhoaPhongId" <> lk."tblKhoaPhongId" OR NOT EXISTS
                       (SELECT 1 FROM smarthms."tblGiayPhepHanhNghe" g WHERE g."tblNhanVienId" = nv."id"
                         AND g."trangThaiXacMinh" = 'DA_XAC_MINH' AND (g."ngayHetHan" IS NULL OR g."ngayHetHan" >= CURRENT_DATE)))
                """),
                Map.entry("A6_future_visit_time", "SELECT count(*) FROM smarthms.\"tblLuotKham\" WHERE \"nguoiTao\" IS NULL AND \"thoiGianVao\" > now()"),
            Map.entry("A6_open_visit_has_final_conclusion", """
                SELECT count(*) FROM smarthms."tblLuotKham" WHERE "nguoiTao" IS NULL AND "trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','VANG','DANG_DIEU_TRI')
                   AND ("ketLuan" IS NOT NULL OR "henTaiKham" IS NOT NULL)
                """),
            Map.entry("A7_duplicate_active_primary_diagnosis", """
                SELECT count(*) FROM (SELECT "tblLuotKhamId" FROM smarthms."tblChanDoan" WHERE "nguoiTao" IS NULL AND "loaiChanDoan" = 'CHINH' AND "trangThai" <> 'DA_HUY'
                                      GROUP BY "tblLuotKhamId" HAVING count(*) > 1) d
                """),
            Map.entry("A7_closed_visit_without_confirmed_primary_diagnosis", """
                SELECT count(*) FROM smarthms."tblLuotKham" lk WHERE lk."nguoiTao" IS NULL AND lk."trangThai" IN ('HOAN_THANH','DA_RA_VIEN')
                   AND NOT EXISTS (SELECT 1 FROM smarthms."tblChanDoan" c WHERE c."tblLuotKhamId" = lk."id" AND c."nguoiTao" IS NULL
                     AND c."loaiChanDoan" = 'CHINH' AND c."trangThai" = 'XAC_DINH')
                """),
            Map.entry("A8_locked_chart_same_creator_and_approver", """
                SELECT count(*) FROM smarthms."tblBenhAn" WHERE "nguoiTao" IS NULL AND "trangThai" = 'DA_KHOA' AND "nguoiLapId" = "nguoiDuyetId"
                """),
            Map.entry("A9_released_prescription_missing_signer_or_hash", """
                SELECT count(*) FROM smarthms."tblDonThuoc" WHERE "nguoiTao" IS NULL AND "trangThai" IN ('DA_PHAT_HANH','DA_CAP_PHAT')
                   AND ("nguoiKyId" IS NULL OR "hashNoiDung" IS NULL)
                """),
            Map.entry("A9_open_visit_has_signed_discharge_paper", """
                SELECT count(*) FROM smarthms."tblGiayRaVien" g JOIN smarthms."tblLuotKham" lk ON lk."id" = g."tblLuotKhamId"
                 WHERE g."trangThai" = 'DA_KY' AND lk."trangThai" NOT IN ('DA_RA_VIEN','HOAN_THANH')
                """),
            Map.entry("A10_overdue_approved_decisions_not_applied", """
                SELECT count(*) FROM smarthms."tblQuyetDinhNhanSu" WHERE "trangThai" = 'DA_DUYET' AND NOT "daApDung"
                   AND "ngayHieuLuc" <= CURRENT_DATE
                """),
            Map.entry("A10_expired_seed_events_falsely_marked_sent", """
                SELECT count(*) FROM smarthms."tblSuKienNhanSu" WHERE "id" IN
                  ('6a8253f8-0fc5-5173-ae18-845349cd9eb0','fe33eaa0-1352-5b93-b359-cca571c5e9ca','3db6bd9a-464a-5da4-abb0-948486f48f1f',
                   '2022cb95-0af5-53fb-a1bb-d4982eb01f9a','aee80d0e-c600-5b60-8123-99a8a2aa3520','e02f896c-4f1d-5570-a7cd-8759d4e5e376',
                   'bd8d21c6-78fc-5f7a-85ae-228c6deef4ee') AND "trangThaiGui" = 'DA_GUI' AND "nguoiSua" IS NULL
                """),
            Map.entry("A10_completed_cls_without_result", """
                SELECT count(*) FROM smarthms."tblChiDinhCLS" c WHERE c."nguoiTao" IS NULL AND c."trangThai" = 'HOAN_THANH'
                   AND NOT EXISTS (SELECT 1 FROM smarthms."tblKetQuaCLS" k WHERE k."tblChiDinhCLSId" = c."id" AND k."trangThai" = 'HIEU_LUC')
                """)
        );
        countQueries.forEach((finding, sql) -> {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            Object diagnostic = finding.equals("A1_open_charts_have_supplement_or_loan") && count != null && count > 0
                ? jdbcTemplate.queryForList("""
                    SELECT 'supplement' AS kind, b."id"::text AS record_id, ba."id"::text AS chart_id,
                           lk."id"::text AS visit_id, ba."trangThai" AS chart_status, lk."trangThai" AS visit_status
                      FROM smarthms."tblBanBoSung" b JOIN smarthms."tblBenhAn" ba ON ba."id" = b."tblBenhAnId"
                      JOIN smarthms."tblLuotKham" lk ON lk."id" = ba."tblLuotKhamId"
                     WHERE lk."trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','VANG','DANG_DIEU_TRI')
                    UNION ALL
                    SELECT 'loan', p."id"::text, ba."id"::text, lk."id"::text, ba."trangThai", lk."trangThai"
                      FROM smarthms."tblPhieuMuonBenhAn" p JOIN smarthms."tblBenhAn" ba ON ba."id" = p."tblBenhAnId"
                      JOIN smarthms."tblLuotKham" lk ON lk."id" = ba."tblLuotKhamId"
                     WHERE lk."trangThai" IN ('CHO_KHAM','DANG_KHAM','CHO_CLS','DA_CHAN_DOAN','VANG','DANG_DIEU_TRI')
                    """)
                : "";
            assertThat(count).as(finding + " " + diagnostic).isZero();
        });
    }
}
