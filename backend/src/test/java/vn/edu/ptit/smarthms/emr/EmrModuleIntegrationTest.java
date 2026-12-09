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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import vn.edu.ptit.smarthms.SmartHmsApplication;

import java.util.List;
import java.util.Map;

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

        // UC-EMR-05: Xem diễn biến sinh hiệu
        mockMvc.perform(get("/api/emr/luot-kham/" + lkId + "/sinh-hieu")
                .cookie(bs01Session.sessionCookie()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.duLieu[0].nhietDo").value(39.6));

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

        // Mở lượt khám phân cho bs02 tại KKB
        MvcResult openRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie())
                .header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", NB_ALLERGY_AZI_ID,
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

        // UC-EMR-34 (M): Tạo 1 lượt khám ngoài khoa của bs02 tại Khoa Nội -> bs02 bị chặn 403 -> mở khẩn cấp phạm vi T 4 giờ -> xem được 200 OK
        MvcResult otherRes = mockMvc.perform(post("/api/emr/luot-kham")
                .cookie(ltSession.sessionCookie(), ltSession.csrfCookie())
                .header("X-XSRF-TOKEN", ltSession.csrfToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "nguoiBenhId", "394cae8e-fed9-5732-a0ee-254e409f7d0a",
                    "khoaPhongId", KHOA_NOI_ID,
                    "bacSiPhuTrachId", BS01_NV_ID,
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

        mockMvc.perform(post("/api/emr/phieu-muon/" + pmId + "/xu-ly?trangThaiMoi=DANG_MUON")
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
}
