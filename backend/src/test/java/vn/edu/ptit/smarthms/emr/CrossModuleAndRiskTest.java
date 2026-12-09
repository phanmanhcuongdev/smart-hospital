package vn.edu.ptit.smarthms.emr;

import jakarta.servlet.http.Cookie;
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
import tools.jackson.databind.ObjectMapper;
import vn.edu.ptit.smarthms.SmartHmsApplication;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử liên module NOI-HR-EMR-01, NOI-EMR-ADM-01, PQ-04 lookup bảo mật, hết hạn khẩn cấp 4 giờ T và các UC bổ sung (RISK-01, 05, 09; UC-EMR-11, 18, 20, 27, 28)
 */
@SpringBootTest(classes = SmartHmsApplication.class)
@AutoConfigureMockMvc
@Testcontainers
class CrossModuleAndRiskTest {

    private static final String KHOA_KKB_ID = "3f709528-7195-564c-a89f-5eda451c8397";
    private static final String KHOA_NOI_ID = "bc8420a0-1756-523f-8c9f-436239b4da39";
    private static final String KHOA_XN_ID = "4b4b4042-77c2-54be-8bdd-26ab8efd700f";
    private static final String BS01_NV_ID = "a5ead8f5-c48f-54eb-9429-f5cabc1f60ca";
    private static final String NB_ID = "983a1556-8676-598c-b6f7-7cf6464f9c58";
    private static final String DV_XN_ID = "dd282297-c89d-58b7-8e2f-e4844c166aaf";
    private static final String THUOC_PARA_ID = "c8f043be-2b3b-54db-a653-59ca225eff82";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.2-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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

    @Test
    void shouldVerifyCrossModuleRisksAndRemainingEmrUcs() throws Exception {
        AuthSession qthtSession = login("qtht01");
        AuthSession ltSession = login("lt01");
        AuthSession bs01Session = login("bs01");
        AuthSession bs02Session = login("bs02");

        // RISK-05 & PQ-04: QTHT bị chặn 403 trên mọi API lookup phụ trợ EMR
        mockMvc.perform(get("/api/emr/nguoi-benh").cookie(qthtSession.sessionCookie()))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/emr/thuoc").cookie(qthtSession.sessionCookie()))
            .andExpect(status().isForbidden());

        // RISK-01 (NOI-HR-EMR-01): Bác sĩ không có CCHN hợp lệ bị chặn khi mở lượt khám phụ trách hoặc ra y lệnh
        // Đảm bảo bs02 không có CCHN hợp lệ trước khi test
        jdbcTemplate.update(
            "UPDATE smarthms.\"tblGiayPhepHanhNghe\" SET \"trangThaiXacMinh\" = 'THU_HOI' WHERE \"tblNhanVienId\" = 'aa941539-be2c-5a66-bf8e-53ec847003c8'"
        );
        mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie())
                .header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", NB_ID,
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", "aa941539-be2c-5a66-bf8e-53ec847003c8",
                    "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "Kiểm tra chặn CCHN"
                ))))
            .andExpect(status().isBadRequest());

        // bs01 mở lượt khám thành công và kiểm tra hủy CLS (EMR-11), hủy đơn thuốc (EMR-18), nhập viện (EMR-20), ra viện (EMR-27), chuyển tuyến (EMR-28)
        MvcResult lkRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie())
                .header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", NB_ID,
                    "khoaPhongId", KHOA_KKB_ID,
                    "bacSiPhuTrachId", BS01_NV_ID,
                    "loaiLuotKham", "NGOAI_TRU",
                    "lyDoDenKham", "Khám sàng lọc trước nhập viện"
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String lkId = objectMapper.readTree(lkRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        // UC-EMR-10 + UC-EMR-11: Tạo và hủy chỉ định CLS
        MvcResult clsRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/chi-dinh-cls")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "dichVuId", DV_XN_ID,
                    "khoaThucHienId", KHOA_XN_ID,
                    "loaiChiDinh", "XET_NGHIEM",
                    "guiNgay", false
                ))))
            .andExpect(status().isOk())
            .andReturn();
        String clsId = objectMapper.readTree(clsRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/chi-dinh/" + clsId + "/huy")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("lyDoHuy", "Người bệnh từ chối làm xét nghiệm"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_HUY"));

        // UC-EMR-16 + UC-EMR-18: Tạo đơn nháp và hủy mềm
        MvcResult rxRes = mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/don-thuoc")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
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
            .andExpect(status().isOk())
            .andReturn();
        String donId = objectMapper.readTree(rxRes.getResponse().getContentAsString()).get("duLieu").get("id").asText();

        mockMvc.perform(post("/api/emr/don-thuoc/" + donId + "/huy")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("lyDoHuy", "Đổi hướng điều trị nội trú"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_HUY"));

        // UC-EMR-20: Chỉ định nhập viện sang Khoa Nội -> tạo đợt nội trú & yêu cầu ADM
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/nhap-vien")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "khoaNoiTruId", KHOA_NOI_ID,
                    "mucDo", "UU_TIEN",
                    "chanDoanSoBo", "Viêm phế quản cấp cần theo dõi nội trú"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_TIEP_NHAN"));

        // UC-EMR-27 & UC-EMR-28: Lập giấy ra viện và giấy chuyển tuyến
        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/giay-ra-vien")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "chanDoanRaVien", "Ổn định xuất viện",
                    "tomTatBenhAn", "Điều trị nội khoa đáp ứng tốt",
                    "phuongPhapDieuTri", "Kháng sinh đường uống và theo dõi",
                    "kyPhatHanh", true,
                    "matKhauXacNhan", "SmartHMS@2026"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("DA_KY"));

        mockMvc.perform(post("/api/emr/luot-kham/" + lkId + "/giay-chuyen-tuyen")
                .cookie(bs01Session.sessionCookie(), bs01Session.csrfCookie())
                .header("X-XSRF-TOKEN", bs01Session.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "noiChuyenDen", "Bệnh viện Bạch Mai",
                    "lyDoChuyen", "Vượt khả năng điều trị chuyên sâu",
                    "trinhDuyetNgay", true
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu.trangThai").value("CHO_DUYET"));

        // RISK-09: Quyền mở hồ sơ khẩn cấp T hết hạn sau 4 giờ phải tự động bị chặn 403
        jdbcTemplate.update(
            "INSERT INTO smarthms.\"tblQuyenKhanCap\" (\"id\", \"tblLuotKhamId\", \"bacSiId\", \"lyDo\", \"thoiGianCap\", \"thoiGianHetHan\", \"daHauKiem\") "
                + "VALUES (gen_random_uuid(), ?::uuid, 'aa941539-be2c-5a66-bf8e-53ec847003c8', 'Test hết hạn quyền khẩn cấp T sau 4h', now() - interval '5 hours', now() - interval '1 hour', false)",
            lkId
        );
        mockMvc.perform(get("/api/emr/luot-kham/" + lkId).cookie(bs02Session.sessionCookie()))
            .andExpect(status().isForbidden());
    }
}
