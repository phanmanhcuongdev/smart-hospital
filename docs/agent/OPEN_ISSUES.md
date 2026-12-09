# OPEN_ISSUES — Theo dõi Vấn đề, Mâu thuẫn và Điểm mở SmartHMS V2

Tài liệu này theo dõi trạng thái xử lý của toàn bộ vấn đề, mâu thuẫn thiết kế và điểm mở đã phát hiện từ bộ tài liệu V2. Các quyết định đã chốt được lưu chi tiết tại [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md) (nguồn chuẩn duy nhất).

---

## A. Vấn đề Cốt lõi Đã được PM Quyết định (`DECIDED`)

Toàn bộ 5 vấn đề từng chặn lập trình trước Phase 1 đã có quyết định chính thức của PM (**trạng thái `DECIDED`** — chưa triển khai/kiểm thử nên chưa đánh dấu `VERIFIED`):

| Mã | Vấn đề gốc | Trạng thái | Quyết định áp dụng | Tài liệu ghi nhận |
|---|---|---|---|---|
| **ISS-01** | Thiếu các file `<MOD>.json` và "tài liệu cho đội lập trình" | `DECIDED` | Dùng Pha III + Pha IV + SQL + HTML Mockup làm bộ nguồn chuẩn theo thứ tự ưu tiên đã chốt; không tái tạo hàng loạt `<MOD>.json` | [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md) (`TD-ISS-01`) |
| **ISS-02** | Ranh giới triển khai `SYS` và phụ thuộc từ 7 module ngoài phạm vi | `DECIDED` | Triển khai `EMR` (`UC-EMR-01..36`), `HR` (`UC-HR-01..19`), `SYS` (`UC-SYS-01..13, 15, 16, 20`); giữ đủ 122 bảng SQL + lớp tra cứu/adapter tối thiểu cho module phụ thuộc; loại `UC-SYS-14, 17, 18, 19` và 7 module đầy đủ | [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md) (`TD-ISS-02`), [PROJECT_SCOPE.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/PROJECT_SCOPE.md) |
| **ISS-03** | Thiếu đặc tả URL/DTO cho các API tra cứu & chi tiết phụ trợ | `DECIDED` | Cho phép bổ sung API/DTO/UI phụ trợ cần thiết theo quy ước `IV.0`, bắt buộc qua RBAC/Scope `IV.1` và ghi nhận vào sổ sai khác | [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md) (`TD-ISS-03`), [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md) (`DEV-005`) |
| **ISS-04** | Trạng thái `TU_CHOI` của giấy phép hành nghề thiếu trong thiết kế & SQL | `DECIDED` | Bổ sung `'TU_CHOI'` vào `tblGiayPhepHanhNghe.trangThaiXacMinh` và đồng bộ DB `CHECK`, Backend, Frontend, OpenAPI, Seed/Test | [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md) (`TD-ISS-04`), [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md) (`DEV-001`) |
| **ISS-05** | Mức độ thực hiện `UC-EMR-36` (AI) và tích hợp ngoài (`LIS/PACS`, `BHYT`, `VNeID`, ký số) | `DECIDED` | Dùng bộ luật tất định cho `UC-EMR-36`; các tích hợp ngoài dùng adapter mô phỏng có trạng thái rõ ràng + fallback thủ công; ký điện tử dùng re-auth mô phỏng + audit | [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md) (`TD-ISS-05`), [PRODUCT_STANDARDS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/PRODUCT_STANDARDS.md) |

---

## B. Mâu thuẫn Kỹ thuật Tài liệu V2 & Tiêu chuẩn Sản phẩm (`DECIDED`)

| Mã | Mâu thuẫn / Sai lệch | Trạng thái | Tóm tắt hướng xử lý đã chốt | Tài liệu ghi nhận |
|---|---|---|---|---|
| **CON-01** | Kiểu `id: int` và trả `: boolean` ở bảng `3.xb` vs `UUID` và `*YeuCau`/`*PhanHoi` ở `IV.0` & SQL | `DECIDED` | Chuẩn hóa dùng `UUID` và DTO `*YeuCau`/`*PhanHoi` theo SQL & `IV.0` | `TD-CON-01`, [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md) (`DEV-002`) |
| **CON-02** | `IV.2.5`: `xacNhanCanhBaoKetQua` sai kiểu `CanhBaoSinhHieu`; `UC-EMR-35` lệch kiểu trả về `3.30` vs `3.6b` | `DECIDED` | Dùng DTO xác nhận kết quả CLS riêng; `UC-EMR-35` trả `Trang<NhatKyPhanHoi>` | `TD-CON-02`, [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md) (`DEV-002`) |
| **CON-03** | Tham số cảnh báo `tblThamSo` (`60` ngày, `5` phút) lệch `BR-HR-05` (`90,30,7` ngày), `UC-EMR-15` (`30` phút), `UC-EMR-25` (`10` phút) | `DECIDED` | Chuẩn hóa & tách riêng tham số ngưỡng giấy phép (`90,30,7`) và hạn xác nhận **cảnh báo kết quả CLS nguy kịch (`30` phút)** vs **cảnh báo sinh hiệu (`10` phút)** trong Flyway migration | `TD-CON-03`, [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md) (`DEV-003`) |
| **CON-04** | Phạm vi quyền `UC-EMR-34` ghi `V4` / `X` / `T` giữa Pha III và Pha IV | `DECIDED` | Áp dụng phạm vi **`T` (Tạm thời 4 giờ)** theo `PQ-06` + lý do + audit | `TD-CON-04`, [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md) (`DEV-004`) |
| **CON-05** | Chú thích ngược chiều gọi service ở `NOI-HR-EMR-01` & `NOI-SYS-EMR-01` trong `IV.2.2`/`IV.2.10` | `DECIDED` | Thực thi đúng chiều **EMR -> HR** và **EMR -> SYS/common** theo `III.4` & `IV.1` | `TD-CON-05` |
| **CON-06** | PostgreSQL 17 vs 18.4, đếm seed `37.962` vs `37.931`, câu sót V1 ở `III.6` | `DECIDED` | Dùng PostgreSQL 17, giữ 37.962 dòng seed & 122 bảng, bỏ qua câu sót V1 | `TD-CON-06` |
| **CON-07** | Thiếu file nguồn `.vpp` trong `Hinh_ve/_Nguon_VP` | `DECIDED` | Chấp nhận 377 ảnh `.png` hiện có; bổ sung thiết kế bằng Markdown/Mermaid | `TD-CON-07` |
| **PS-CON-01..05** | Mâu thuẫn áp dụng `PRODUCT_STANDARDS.md` (Cookie HTTP localhost vs HTTPS, mốc ngày seed cố định, 3 service Compose, Flyway & BCrypt, Swagger/Actuator) | `DECIDED` | Đã chốt cấu hình profile HTTP local + CSRF + HTTPS `Secure=true`, mốc ngày `Asia/Ho_Chi_Minh` không đột biến khi restart, 3 service Compose, Flyway wrapper + check BCrypt, policy Swagger/Actuator | `TD-PS-CON-01..05`, [PRODUCT_STANDARDS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/PRODUCT_STANDARDS.md), [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md) (`DEV-006`) |

---

## C. Vấn đề Tạm hoãn khỏi Baseline (`DEFERRED`)

Các hạng mục dưới đây **không chặn việc lập kế hoạch và lập trình Phase 1 (EMR, HR, SYS trong phạm vi)** và được hoãn sang giai đoạn triển khai bệnh viện / mở rộng toàn hệ thống:

1. **Điểm mở từ phía Bệnh viện Quang Mạnh (`GAP-*`, `ORG-*`)** *(Nguồn: `II.4` mục 9, `III.3` mục 3, `III.4` mục 6, `IV.5` mục 8, `Phieu_phong_van_19-09-2026.docx` mục 4)*:
   - `GAP-NFR-01` & `GAP-NFR-03`: Ma trận quyền chính thức và thời hạn lưu nhật ký/hồ sơ do Bệnh viện duyệt (baseline dùng `tblQuyenCuaVaiTro` và `THOI_GIAN_LUU_NHAT_KY_NAM = 10`).
   - `GAP-NFR-02`: SLA phản hồi thực tế, tỷ lệ sẵn sàng, RPO/RTO hạ tầng bệnh viện (baseline dùng tham số cấu hình mềm trong `tblThamSo` và 3 service Docker demo).
   - `GAP-INT-01..04`: Thiết bị/phần mềm HIS-LIS-PACS thật, dữ liệu chuyển đổi 12 tháng, dataset AI thật, 30 monitor IoT thí điểm (baseline dùng adapter mô phỏng + fallback thủ công theo `TD-ISS-05`).
   - `ORG-01..06` & `4.1..4.10`: SOP biểu mẫu giấy từng khoa, ngưỡng cảnh báo do Hội đồng chuyên môn bệnh viện phê duyệt, quy tắc chi tiết vắng hẹn/giờ trực/thuốc kiểm soát đặc biệt.
2. **Các chức năng `SYS` và module ngoài phạm vi baseline (`OUT_OF_SCOPE` / `DEFERRED`):**
   - `UC-SYS-14`, `UC-SYS-17`, `UC-SYS-18`, `UC-SYS-19` và việc triển khai đầy đủ 7 module `PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT` (trừ phụ thuộc tối thiểu bắt buộc cho bảo mật hoặc EMR/HR nếu phát sinh và được ghi nhận).
3. **Điểm nối liên module pha phân tích ngoài phạm vi EMR/HR:**
   - Sheet `4.1 Diem noi` (`SmartHMS_Use_case_va_Du_toan_UCP.xlsx`): Cột *"Đích xác nhận"* còn trống ở 26 điểm nối và 7 điểm nối đề xuất ở `III.4` Bảng 6.1 chưa hợp nhất (chỉ giải quyết trọn vẹn 3 điểm nối chính `NOI-HR-EMR-01`, `NOI-HR-SYS-01`, `NOI-SYS-EMR-01` phục vụ EMR/HR/SYS; các điểm nối của 7 module khác hoãn tới khi mở rộng).
4. **Biểu mẫu thực thi Pha V – XIV (`V_Lap_trinh` .. `XIV_Ban_giao_nghiem_thu`):**
   - Toàn bộ 34 file `.md` và 34 file `.docx` biểu mẫu (trừ bảng phân công Sprint) đang ở trạng thái trống, sẽ được hoàn thiện dần trong các pha thực thi/kiểm thử/bàn giao.

---

## D. Điểm Mở / Điểm Chặn Hiện tại Trước Giai đoạn Lập Kế hoạch (`OPEN` / `BLOCKED`)

- **Điểm chặn (`BLOCKED`):** **0** — Không còn vấn đề nào cản trở việc chuyển sang lập kế hoạch triển khai và thiết kế chi tiết sprint cho `EMR`, `HR`, `SYS` (trong phạm vi).
- **Điểm cần xác minh ở bước thực thi (`OPEN` — chỉ kiểm chứng khi bắt đầu build/code Phase 1):**
  - Kiểm tra thực tế mật khẩu gốc tương ứng với hash BCrypt trong `SmartHMS_du_lieu_mau.sql` (`tblTaiKhoan`) để đảm bảo tài khoản demo đăng nhập được ngay (`TD-PS-CON-04`).

---

## E. Tài liệu Chưa đọc Toàn văn (`UNVERIFIED`)

- **15 file pháp lý & chuẩn kỹ thuật gốc** tại `XI_Tai_lieu/XI.6_Can_cu_phap_ly/` (`14 PDF` `L01..L09, L13, ICD-10, DICOM` và `1 ZIP` `HL7 FHIR`) mới kiểm tra tính toàn vẹn file / 34 trang đầu `DICOM`, chưa đọc toàn văn. Chỉ mở đọc đúng mục liên quan khi phát sinh yêu cầu trích xuất trường dữ liệu cụ thể từ Thông tư `13/2025`, `26/2025`, `32/2023` chưa có trong `IV.2.5` hoặc `XI.6_Can_cu_phap_ly_SmartHMS.docx`.
- **370 ảnh `.png` trong `Hinh_ve/`** chưa kiểm tra trực quan từng ảnh (đã kiểm tra trực quan 7 ảnh kiến trúc, package, ERD, thiết kế tĩnh chính và mockup trang chủ). Chỉ mở kiểm tra theo nhu cầu từng màn hình/luồng cụ thể.
