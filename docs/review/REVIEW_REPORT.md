# REVIEW_REPORT — Báo cáo Kiểm chứng Kỹ thuật & QA Độc lập SmartHMS V2

- **Phạm vi dự án:** SmartHMS V2 (Bệnh viện Quang Mạnh) — `71` Use Case (`36` EMR + `19` HR + `16` SYS)
- **Môi trường kiểm chứng:** Docker Compose 3 service (`frontend`, `backend`, `postgres`) tại `http://127.0.0.1:8080`, PostgreSQL 17.2 + Flyway V1–V4
- **Kết luận sẵn sàng bàn giao:** **`NOT READY — FIX REQUIRED`**

---

## 1. Executive Summary

Báo cáo tự đánh giá của Agent triển khai trước tuyên bố đã hoàn thành **71/71 UC** (`IMPLEMENTED / PASSED`), `11/11` backend tests và `7/7` Playwright E2E tests `PASSED`. Qua kiểm chứng độc lập trên mã nguồn, cơ sở dữ liệu thực tế, kiểm thử tự động, HTTP probe trực tiếp và trình duyệt thật, kết quả như sau:

1. **Nền tảng hạ tầng, kiến trúc và khung nghiệp vụ đã dựng khá bài bản:** Docker Compose `3/3` container healthy trên `127.0.0.1:8080`, PostgreSQL 17 giữ đủ `122` bảng và `270` khóa ngoại qua Flyway `V1–V4`, kiến trúc 5 lớp Modular Monolith (`common`, `sys`, `hr`, `emr`) tách rạch ròi, không còn kế thừa code V1. Bộ test chạy lại thực tế đều xanh (`11/11` backend Testcontainers, `7/7` Playwright E2E).
2. **Tuy nhiên, sản phẩm CHƯA sẵn sàng bàn giao cho đội dự án thực hiện UAT (`NOT READY — FIX REQUIRED`):**
   - Trong `71` UC, chỉ **`27` UC (`38.0%`)** đạt **`FULLY_IMPLEMENTED`**; **`44` UC (`62.0%`)** ở trạng thái **`PARTIALLY_IMPLEMENTED`** (không có UC nào trắng hoàn toàn ở backend, nhưng nhiều UC bị gãy ở UI, thiếu luồng phụ/ngoại lệ hoặc còn lỗ hổng kiểm soát bảo mật/toàn vẹn).
   - Phát hiện **`21` finding**, trong đó có **`8 HIGH`**, **`7 MEDIUM`**, **`4 LOW`**, **`2 INFO`** (`0 CRITICAL`).
   - Những lỗi chặn trực tiếp người dùng gồm: **3 UC EMR hoàn toàn chưa có UI** (`UC-EMR-22, 27, 28` — `RV-001`), Lễ tân `lt01` / BS `bs02` / ĐD `dd01` **bị lỗi `HTTP 403` ngay khi mở lượt khám trên UI** (`RV-002`), Trưởng khoa `bs01` **bị `403` khi đề nghị quyền nhạy cảm** (`RV-003`), Bác sĩ phạm vi `R` **không tìm được hồ sơ ngoài khoa để mở khẩn cấp 4 giờ `UC-EMR-34`** trên UI (`RV-004`), lỗ hổng **lọt `lichSuTruoc` liên khoa (IDOR)** và **chưa chặn ghi chẩn đoán/CLS/đơn thuốc/y lệnh lên bệnh án `DA_KHOA`** (`RV-006`), **bỏ sót `demo-otp-preview=false` ở profile `prod`** (`RV-008`), cùng hàng loạt luồng phụ/cảnh báo `QUA_HAN` (`EMR-15, 25`) và tính toàn vẹn ký điện tử `SHA-256` (`TD-ISS-05`) còn thiếu (`RV-005, RV-007`).

---

## 2. Phạm vi đã Review & Những phần Chưa Xác minh Hết

### 2.1. Phạm vi đã review trực tiếp
- Toàn bộ tài liệu định hướng, chuẩn sản phẩm, quyết định kỹ thuật, ma trận UC và tài liệu bàn giao trong `docs/`.
- Cấu hình hạ tầng (`compose.yaml`, `nginx/nginx.conf`, `.env.example`, `backend/Dockerfile`, `frontend/Dockerfile`, `pom.xml`, `package.json`, `application*.yml`) và Flyway migrations (`V1–V4`).
- Truy vấn kiểm tra thực tế trên PostgreSQL 17 container đang chạy và kiểm tra HTTP trực tiếp trên `http://127.0.0.1:8080`.
- Rà soát 100% các controller, service, security filter, exception handler, repository/DTO liên quan và toàn bộ component React/TSX của `common`, `SYS`, `HR`, `EMR`.
- Chạy lại toàn bộ `11` backend integration tests (`.\mvnw.cmd test`) và `7` Playwright E2E tests (`npx playwright test --reporter=list`), đối chiếu khẳng định bên trong từng test.
- Kiểm tra trình duyệt thật (`browser` subagent trên `http://127.0.0.1:8080`) với các vai trò `lt01`, `bs01`, `bs02`, `qlns01`.

### 2.2. Những phần chưa review / chưa kiểm chứng thực thi đầy đủ
- **Tài liệu V2 ngoài tập trọng tâm (`EXCLUDED` / 377 ảnh PNG / 15 PDF pháp lý):** Không khảo sát toàn bộ 561 file theo đúng nguyên tắc review của PM; chỉ đối chiếu theo `DOCUMENT_SCOPE.md`, `PROJECT_SCOPE.md`, `TECHNICAL_DECISIONS.md` và `PRODUCT_STANDARDS.md`.
- **Thực thi container thực tế với profile `prod`:** Lỗi `RV-008` được xác nhận chắc chắn qua đọc `application-prod.yml`, `application.yml` và `XacThucService.java`, chưa khởi chạy container thứ hai bằng `SPRING_PROFILES_ACTIVE=prod` để giữ nguyên môi trường demo.
- **Kiểm thử E2E thao tác ghi hàng loạt cho từng vai trò (`ktv01`, `dd01`, `dd02`, `bgd01`, `qlhs01`):** Bộ Playwright hiện tại chỉ kiểm tra điều hướng nên nhiều form phụ (`khen thưởng`, `hợp đồng`, `điều chuyển`, `trả kết quả CLS`, `giao ca`) được kiểm chứng thông qua đọc code TSX + Java + API probe thay vì chạy E2E bấm submit tất cả 71 màn hình/luồng.

---

## 3. Đánh giá Chất lượng theo Từng Nhóm

### 3.1. Độ đầy đủ Use Case (`71` UC)
- **EMR (`36` UC):** `7` `FULLY_IMPLEMENTED`, `29` `PARTIALLY_IMPLEMENTED`, `0` hoàn toàn `NOT_IMPLEMENTED`. Backend khá đầy đủ API, nhưng UI mới dừng ở mức khung tối thiểu 5 trang (`EncounterListPage`, `EncounterDetailPage`, `ClsAlertsQueuePage`, `NursingShiftPage`, `MedicalRecordsArchivePage`): bỏ trống 100% UI của `UC-EMR-22, 27, 28` (`RV-001`), chặn nhầm `lt01/bs02/dd01` ở `UC-EMR-02` (`RV-002`), thiếu nhiều nút/trường của `EMR-03, 04, 05, 06, 09, 16, 21, 23, 24, 26, 30, 32` (`RV-005`) và thiếu auto-escalation `QUA_HAN` của 2 UC mức `M` là `EMR-15, 25`.
- **HR (`19` UC):** `10` `FULLY_IMPLEMENTED`, `9` `PARTIALLY_IMPLEMENTED`. Khối HR là module hoàn thiện cân đối nhất cả backend và UI; vướng chính là lỗi mất `diaChi` & cho đổi khoa trực tiếp ở `UC-HR-03` (`RV-010`), thu hồi quyết định `DA_AP_DUNG` không hoàn tác nhân sự/tài khoản ở `UC-HR-16` (`RV-012`), thiếu cách ly transaction sang SYS ở `HR-15, 18` (`RV-009`) và lỗi thiếu CSS modal/tab ở `EmployeeDetailPage` / `HrDecisionsReportPage` (`RV-011`).
- **SYS (`16` UC trong phạm vi):** `10` `FULLY_IMPLEMENTED`, `6` `PARTIALLY_IMPLEMENTED` (cùng `UC-SYS-14, 17, 18, 19` ngoài phạm vi). Trục chính bảo mật (`login`, `lockout`, `BCrypt`, `cookie HttpOnly/SameSite`, `CSRF`, `session timeout`, `duyệt V4`, `khóa tài khoản hủy phiên`) hoạt động tốt; vướng `UC-SYS-09` bị `403` trên UI (`RV-003`), `UC-SYS-03` chưa tắt `demo-otp-preview` ở `prod` (`RV-008`), `UC-SYS-12` thiếu `REQUIRES_NEW` (`RV-009`), và khe hở kiểm soát ở `SYS-07, 08, 15` (`RV-014`).

### 3.2. Kiến trúc & Source Code
- **Điểm tốt:** Cấu trúc Modular Monolith `vn.edu.ptit.smarthms.<mod>` và phân tầng `api -> service -> repository -> domain` gọn, nhất quán camelCase tiếng Việt không dấu khớp PostgreSQL (`PhysicalNamingStrategyStandardImpl`), không phụ thuộc chéo vào repository module khác (HR giao tiếp EMR qua `NhanSuNenTangService`, EMR đọc lookup PAT/PHA/BIL qua `EmrTraCuuNenTangService`), dùng 6 cột audit từ `CoSoThucThe`.
- **Điểm cần khắc phục:**
  - Chức năng ký điện tử mới chỉ re-auth + lưu log văn bản, thiếu hash nội dung SHA-256 (`RV-007`); tích hợp mô phỏng thiếu nhánh trạng thái `Thất bại` + fallback.
  - Còn code chết `traCuuNhatKyChoEmr` không check quyền trong `NhatKyThamSoDanhMucService`, và `danhSachTatCaGiayPhep` dùng `findAll()` không phân trang (`RV-014`).
  - Quy ước comment 2 thông tin (`Người thực hiện` + `Mục đích`) đạt tốt ở cấp class/method public chính, thiếu ở `main.tsx` và các inner handler/helper nhỏ (`RV-020`).

### 3.3. Bảo mật & Tính Toàn vẹn Dữ liệu *(Ưu tiên cao)*
- **Đã làm tốt:** BCrypt password, khóa 5 lần sai, cookie `HttpOnly` + `SameSite=Strict` + CSRF cookie, `tblNhatKy` append-only bảo vệ bằng `@Transactional(REQUIRES_NEW)` (`ghiDocLap` tách riêng nên audit thao tác lỗi vẫn giữ được mà không làm hỏng giao dịch ngoài), phân quyền phủ định mặc định ở `SecurityConfig`, kiểm tra hết hạn quyền khẩn cấp `T` (`4` giờ) và tự thu hồi phiên khi khóa tài khoản.
- **Lỗ hổng & Khiếm khuyết cần sửa ngay:**
  1. `chiTietHoSoLuotKham` (`GET /api/emr/luot-kham/{id}`) trả `lichSuTruoc` không lọc theo phạm vi `R/K/V/T` → rò rỉ dữ liệu khám ở khoa/bác sĩ khác (`RV-006` — **HIGH**).
  2. Các endpoint ghi lâm sàng (`chan-doan`, `xac-nhan`, `chi-dinh-cls`, `don-thuoc`, `y-lenh`) **không chặn khi `BenhAn` đã `DA_KHOA`** hoặc lượt khám `DA_HUY` (`RV-006` — **HIGH**).
  3. `application-prod.yml` không đặt `app.security.demo-otp-preview: false`, làm lộ OTP reset mật khẩu trên API công khai khi chạy `prod` (`RV-008` — **HIGH**).
  4. `QuanTriTaiKhoanService.xuLySuKienTuDong` chạy cùng transaction `REQUIRED` của HR nên lỗi DB từ phía SYS làm rollback luôn quyết định HR thay vì lưu lại sự kiện `LOI` cho `UC-SYS-12` (`RV-009` — **MEDIUM**).
  5. Guard `PQ-04` chưa lọc nhánh `YeuCauQuyen` ở `PhienXacThucService` và chỉ chặn `roleCodes.size() == 1` (`RV-014` — **MEDIUM**).
  6. `phienBan` optimistic locking từ DTO mới kiểm tra ở `UC-SYS-15` và `UC-HR-03`, chưa áp dụng cho `KhoaPhong`, `ViTri`, `VaiTro`, `LuotKham`, `BenhAn` (`RV-018` — **LOW**).

### 3.4. UI/UX Thực tế trên Trình duyệt
- **Mức độ bao phủ màn hình:** UI gộp `24` màn hình EMR thành `5` trang lớn và bỏ trống `UC-EMR-22, 27, 28`.
- **Lỗi chắn nghiệp vụ trên trình duyệt thật:** `lt01` mở Lượt khám bị banner `403` (`EMR-01`) và dropdown bác sĩ bị `403` (`HR-01`); `bs01` mở dropdown đề nghị quyền nhạy cảm bị `403` (`SYS-05`); `bs02` không tìm được hồ sơ ngoài phạm vi để mở khẩn cấp `T`; `qlns01` mở modal sửa nhân viên bị mất trắng ô `Địa chỉ`.
- **Hiển thị & Tìm kiếm dữ liệu lớn:** `index.css` thiếu style cho `.modal-overlay`, `.tabs`, `.tab-btn`, `.data-table`, `.inline-actions`, `.danger-text` khiến nhiều modal EMR/HR bị đẩy xuống dưới trang và bảng/tab mất định dạng (`RV-011`). `SearchableAutocomplete` có debounce và hỗ trợ tiếng Việt có dấu/không dấu ở server, nhưng gửi query ngay khi focus `0` ký tự và một số màn hình lấy `kichThuoc=20` thay vì quy chuẩn `>=2` ký tự và `10`/`15` dòng (`RV-015`).

### 3.5. Dữ liệu & Triển khai Docker Compose
- **Đạt yêu cầu vận hành 1 lệnh:** `docker compose up -d --build` chạy hoàn chỉnh `3` service `healthy`, Postgres 17.2 + Flyway `V1–V4`, Nginx reverse proxy `/api` trên `127.0.0.1:8080`, không phụ thuộc đường dẫn tuyệt đối ngoài repo.
- **Điểm cần chỉnh nhẹ:** Link Swagger ghi trong `README.md:23` (`/api/swagger-ui/index.html`) trả `401` do đi vào luồng API cần auth, trong khi `/swagger-ui/index.html` (`302`) và `/v3/api-docs` (`200`) lại mở ở root (`RV-015`); dữ liệu seed còn 2 tham số cũ dư thừa ở `tblThamSo`, `25` GPHN hết hạn từ 2020–2023 trộn lên đầu danh sách 90/30/7 ngày và `tblSuKienNhanSu` chưa có dòng `LOI` mẫu (`RV-017`).

### 3.6. Chất lượng Kiểm thử
- Chi tiết đánh giá từng test ở [TEST_COVERAGE_REVIEW.md](file:///D:/QLDAPM/SmartHMS_V2/docs/review/TEST_COVERAGE_REVIEW.md).
- Dù `11/11` backend và `7/7` E2E đều pass khi chạy lại, độ bao phủ còn nông ở **nhánh ngoại lệ UI** và **negative cases bảo mật**. Đây là nguyên nhân trực tiếp khiến báo cáo `71/71 PASSED` trước đây che khuất các lỗi `403` và thiếu màn hình nghiêm trọng.

---

## 4. Tổng hợp Finding theo Mức độ Nghiêm trọng

Chi tiết mô tả, vị trí code, bằng chứng và hướng dẫn sửa cho từng mã xem tại [REVIEW_FINDINGS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/review/REVIEW_FINDINGS.md).

| Severity | Số lượng | Danh sách mã | Tóm tắt trọng tâm |
|---|---:|---|---|
| **CRITICAL** | **0** | — | Không phát hiện lỗi mất dữ liệu không phục hồi hoặc sập hệ thống diện rộng. |
| **HIGH** | **8** | `RV-001` .. `RV-008` | Thiếu UI `EMR-22/27/28`; `403` UI ở `EMR-02` & `SYS-09`; `EMR-33/34` không tìm được hồ sơ ngoài phạm vi; thiếu luồng phụ EMR & auto `QUA_HAN` (`EMR-15, 25`); lọt `lichSuTruoc` IDOR & không chặn ghi khi `BenhAn` đã `DA_KHOA`; thiếu hash SHA-256 & trạng thái `Thất bại`; `prod` không tắt OTP preview. |
| **MEDIUM** | **7** | `RV-009` .. `RV-015` | Lỗi transaction `HR -> SYS` (`REQUIRES_NEW`); `UC-HR-03` mất `diaChi` & cho đổi khoa trực tiếp; thiếu CSS modal/tab EMR & HR; thu hồi quyết định `DA_AP_DUNG` không hoàn tác; lệch thang điểm ICD-10 `0..1` vs `0..100`; khe hở `PQ-04`/tham số/`ADM`; autocomplete `0` ký tự & URL Swagger `README.md`. |
| **LOW** | **4** | `RV-016` .. `RV-019` | Nhầm nhãn Khoa Nội trên `LoginPage`; seed cũ tham số & 25 GPHN hết hạn cũ; `phienBan` chưa check đủ trên một số DTO danh mục/trạng thái; thiếu cập nhật `DESIGN_DEVIATIONS.md`. |
| **INFO** | **2** | `RV-020` .. `RV-021` | Quy ước comment 2 thông tin và thiếu E2E thao tác submit thực tế. |
| **Tổng cộng** | **21** | | |

---

## 5. Đánh giá Sẵn sàng Bàn giao & Danh mục Bắt buộc Sửa

### Kết luận: **`NOT READY — FIX REQUIRED`**

Hệ thống **không đủ điều kiện** chuyển sang giai đoạn UAT của đội dự án trước khi khắc phục tối thiểu các nhóm lỗi sau:

### 5.1. Danh mục Bắt buộc Sửa trước khi Bàn giao UAT (Giao **Coding Agent**)
1. **Khắc phục ngay 3 điểm chặn truy cập & luồng UI chính (`RV-002`, `RV-003`, `RV-004`):**
   - Tạo endpoint lookup bác sĩ dành riêng cho `EMR-02` và chặn gọi `EMR-01` khi `lt01` không có quyền trên `EncounterListPage`.
   - Tạo endpoint lookup nhân viên/tài khoản trong khoa cho `UC-SYS-09` (lọc theo khoa của Trưởng khoa).
   - Tạo API tra cứu định danh tối thiểu phục vụ mở hồ sơ khẩn cấp `UC-EMR-34` (`T`) và mượn bệnh án `UC-EMR-33`, kèm chuẩn hóa state machine cho `xuLyPhieuMuon`.
2. **Đóng các lỗ hổng bảo mật & toàn vẹn dữ liệu (`RV-006`, `RV-008`, `RV-007`, `RV-009`, `RV-014`):**
   - Lọc `lichSuTruoc` trong `chiTietHoSoLuotKham` theo phạm vi `R/K/V/T`; chặn ghi `chan-doan`, `xac-nhan`, `chi-dinh-cls`, `don-thuoc`, `y-lenh` khi `BenhAn == DA_KHOA` hoặc lượt `DA_HUY`; kiểm tra `CCHN` ở `ghiChanDoan`; siết `ketThucLuotKham` đòi chẩn đoán chính `XAC_DINH`.
   - Đặt mặc định `app.security.demo-otp-preview: false` ở `application.yml` và `application-prod.yml` (chỉ bật `true` ở `application-demo.yml`).
   - Tách transaction `REQUIRES_NEW` / `afterCommit` cho đồng bộ `HR -> SYS` để lỗi SYS thực sự ghi nhận được trạng thái `LOI` cho `UC-SYS-12`.
   - Bổ sung hash nội dung SHA-256 khi ký điện tử và trạng thái `Thất bại` + fallback thủ công cho adapter mô phỏng (`TD-ISS-05`).
   - Vá 5 điểm trong `RV-014` (guard `PQ-04`, kiểm tra giới hạn `tblThamSo`, xóa hàm chết, phân trang danh sách GPHN).
3. **Bổ sung UI còn thiếu & sửa lỗi giao diện/nghiệp vụ ảnh hưởng nặng (`RV-001`, `RV-005`, `RV-010`, `RV-011`, `RV-012`, `RV-013`):**
   - Dựng UI cho `UC-EMR-22` (Hội chẩn), `UC-EMR-27` (Giấy ra viện), `UC-EMR-28` (Giấy chuyển tuyến + duyệt V4).
   - Bổ sung các luồng phụ thiếu trên `EncounterListPage` (`VANG`), `EncounterDetailPage` (`lichSuTruoc`, các trường sinh hiệu & nhập lại, trường bệnh sử, đơn thuốc nhiều dòng + check tồn kho `tblLoThuoc`, y lệnh đầy đủ, `KHONG_LAM`, trả lại bệnh án / từ chối bổ sung, hiển thị danh sách `phieuChamSoc`), `NursingShiftPage` (nhiều bệnh nhân giao ca).
   - Cài đặt chuyển trạng thái `QUA_HAN` tự động + gửi `tblThongBao` cho Trưởng khoa/BS trực sau 30 phút (`EMR-15`) và 10 phút (`EMR-25`).
   - Sửa mất `diaChi` & cấm đổi khoa trực tiếp trên `UC-HR-03` (`RV-010`); chặn hoặc hoàn tác đúng chuẩn ở `UC-HR-16` (`RV-012`); chuẩn hóa thang điểm + ngưỡng `UC-EMR-36` (`RV-013`); bổ sung CSS cho modal/tab/bảng bị vỡ (`RV-011`).
4. **Củng cố bộ test trước khi tái đánh giá:** Bổ sung JUnit negative tests (`DA_KHOA`, `prod` OTP, `PQ-04`, `QUA_HAN`, `HR->SYS` lỗi DB thật) và Playwright E2E có thao tác điền form & submit cho đủ các vai trò `lt01`, `bs01`, `bs02`, `dd01`, `ktv01`, `qlhs01`, `qlns01`, `bgd01`, `qtht01`.

### 5.2. Nghiệp vụ nên Giao Thành viên Nhóm Kiểm thử Thủ công (UAT Sau Khi Fix)
Sau khi Coding Agent hoàn tất các mục tại 5.1 và bàn giao bản build mới, các thành viên nhóm dự án nên tập trung kiểm thử UAT thủ công theo kịch bản liên hoàn đóng vai thật:
- **Luồng 1 — Tuyến Ngoại trú & Cấp cứu (Lễ tân `lt01` → Điều dưỡng `dd01` → BS `bs02` → KTV `ktv01` → BS/TK `bs01`):** Mở lượt khám từ `lt01`, ghi sinh hiệu + gây cảnh báo 10 phút `EMR-25`, chỉ định CLS + trả kết quả nguy kịch 30 phút `EMR-15`, test gợi ý ICD-10 `EMR-36`, kê đơn nhiều thuốc kiểm tra dị ứng `EMR-16` & phát hành `EMR-17`, kết thúc lượt khám `EMR-19`.
- **Luồng 2 — Nội trú, Hồ sơ Bệnh án & Lưu trữ (`bs01` → `dd01`/`dd02` → `qlhs01` → `bs02`):** Nhập viện, y lệnh & xác nhận đã làm / `KHONG_LAM`, chăm sóc, giao ca nhiều bệnh nhân, hội chẩn, giấy ra viện, giấy chuyển tuyến duyệt V4, trình ký → trả lại → trình ký lại → duyệt khóa `V4`, thử sửa bản đã khóa và lập/xác nhận/từ chối bổ sung, mượn & thu hồi hồ sơ, mở khẩn cấp 4 giờ ngoài khoa với `bs02`.
- **Luồng 3 — Nhân sự ↔ Quản trị Hệ thống (`qlns01` ↔ `bgd01` ↔ `qtht01` ↔ `bs01`):** Thêm/sửa nhân viên giữ nguyên địa chỉ, thêm/xác minh/`TU_CHOI`/`THU_HOI` giấy phép (xác nhận bác sĩ mất CCHN bị chặn kê đơn/chẩn đoán ở EMR), kiểm tra cảnh báo 90/30/7 ngày, soạn & duyệt `V4` điều chuyển/đình chỉ/nghỉ việc và kiểm chứng tài khoản tự động khóa/thu hồi quyền khoa cũ tại `SYS`, Trưởng khoa đề nghị quyền nhạy cảm (`UC-SYS-09`) cho nhân viên cùng khoa và BGĐ duyệt `V4`.
- **Luồng 4 — Đóng gói & Tài liệu nghiệm thu:** Kiểm chứng sạch trên clone mới bằng `docker compose up -d --build`, đối chiếu `README.md` (Swagger URL, tài khoản demo), xác nhận sai khác ở `DESIGN_DEVIATIONS.md`.
