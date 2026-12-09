# AGENTS.md — Hướng dẫn Bắt buộc cho Coding Agent (SmartHMS V2)

Tài liệu này là quy tắc thực thi bắt buộc cho mọi Coding Agent làm việc trên repository **SmartHMS V2** (kể cả khi chuyển model, mở phiên mới hoặc tiếp tục sau khi hết context).

---

## 1. Bối cảnh, Phạm vi & Kiến trúc Bắt buộc

- **Mục tiêu:** Xây dựng mới hoàn toàn **SmartHMS V2** (Bệnh viện Quang Mạnh) thành sản phẩm vận hành thực tế, an toàn, có UX phù hợp quy mô bệnh viện và chạy trọn vẹn bằng 1 lệnh `docker compose up -d --build` tại `http://localhost:8080`. **Không kế thừa bất kỳ source code, kiến trúc hay UI nào của V1.**
- **Phạm vi triển khai đã chốt (Tổng `71` Use Case):**
  - **`EMR` (`36` UC):** `UC-EMR-01..36` (triển khai đầy đủ, gồm cả 4 UC mức `M`: `EMR-15, 25, 34, 36`).
  - **`HR` (`19` UC):** `UC-HR-01..19` (triển khai đầy đủ).
  - **`SYS` (`16` UC):** `UC-SYS-01..13, 15, 16, 20` + hạ tầng dùng chung `common`. **Không triển khai** `UC-SYS-14, 17, 18, 19` trừ thành phần tối thiểu bắt buộc về bảo mật/phụ thuộc (phải ghi lý do tại `docs/agent/TECHNICAL_DECISIONS.md`).
  - **7 module ngoài phạm vi (`PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT`):** Giữ đủ 122 bảng + seed trong PostgreSQL (`smarthms`); chỉ viết tầng đọc/tra cứu/adapter/fallback tối thiểu ở điểm nối trực tiếp của EMR/HR (`NOI-*`), **không** dựng quy trình/UI đầy đủ hay hiển thị như đã hoàn thiện.
  - **Tích hợp ngoài mô phỏng (`TD-ISS-05`):** `UC-EMR-36` (AI gợi ý ICD-10 tất định), `LIS/PACS`, `BHXH/BHYT`, `VNeID`, Payment/IoT/Đơn thuốc QG dùng adapter mô phỏng có trạng thái rõ + fallback thủ công; ký điện tử dùng xác thực lại + audit.
- **Tech stack & Kiến trúc Modular Monolith:**
  - Backend: **Java 21**, **Spring Boot 4** (Spring Web, Security, Data JPA), package `vn.edu.ptit.smarthms.<mod>` và `common`.
  - Frontend: **React + TypeScript + Vite**, đặt tại `src/modules/<mod>`.
  - Database: **PostgreSQL 17**, schema `smarthms`, **Flyway** (`ddl-auto=validate/none`), khóa phiên bản dependency.
  - Infra: **Nginx** reverse proxy `/api`, **Docker Compose 3 service** (`frontend`, `backend`, `postgres`), **OpenAPI/Swagger**, test **JUnit + Testcontainers + Playwright**.
  - **Luồng gọi 5 gói một chiều nghiêm ngặt (`IV.0`):** `giaodien -> api -> service -> repository -> domain`. Module gọi chéo qua tầng `service`, cấm gọi thẳng sang `repository` module khác.

---

## 2. Tài liệu Tham chiếu & Quy tắc Sử dụng

### 2.1. Vị trí tài liệu định hướng trong repo & kho V2
- Hướng dẫn & chuẩn repo: [PRODUCT_STANDARDS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/PRODUCT_STANDARDS.md), [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md), [PROJECT_SCOPE.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/PROJECT_SCOPE.md), [DOCUMENT_SCOPE.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/DOCUMENT_SCOPE.md), [OPEN_ISSUES.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/OPEN_ISSUES.md), [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md).
- Kế hoạch & theo dõi: [IMPLEMENTATION_PLAN.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/IMPLEMENTATION_PLAN.md), [IMPLEMENTATION_STATUS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/IMPLEMENTATION_STATUS.md), [USE_CASE_MATRIX.md](file:///D:/QLDAPM/SmartHMS_V2/docs/USE_CASE_MATRIX.md), [TESTING.md](file:///D:/QLDAPM/SmartHMS_V2/docs/TESTING.md).
- Kho tài liệu gốc V2 (chỉ đọc): `D:\QLDAPM\Vinh_version\QLDAPM_Nhom_10_V2\2.San_pham\Thực hiện dự án theo Phân công`.

### 2.2. Thứ tự ưu tiên nguồn & kỷ luật đọc
- **Thứ tự ưu tiên khi mâu thuẫn (`TD-ISS-01`):** (1) `TECHNICAL_DECISIONS.md` → (2) Pha III (`III.2.*`, `III.3`, `III.4`) cho hành vi nghiệp vụ → (3) Pha IV (`IV.0`, `IV.1`, `IV.2.*`) cho cấu trúc mã nguồn & API → (4) `SmartHMS_schema.sql` cho CSDL thực tế (trừ sửa lỗi đã duyệt như `TU_CHOI`, `tblThamSo`) → (5) *Controlled Engineering Autonomy* ghi vào `docs/DESIGN_DEVIATIONS.md`.
- **Phân loại tài liệu (`DOCUMENT_SCOPE.md`):** Chỉ dùng **13 tài liệu `REQUIRED`** mặc định; mở **`41` file `ON_DEMAND`** khi chạm đúng điểm nối/pháp lý/kiểm thử; **không** đọc mặc định `122` file `EXCLUDED` (chỉ mở lại nếu phát hiện phụ thuộc bắt buộc chưa tổng hợp và phải ghi lý do); với `385` file `UNVERIFIED`, chỉ mở đúng mục/ảnh PNG liên quan trực tiếp.
- **Bảo vệ tài liệu gốc:** Không sửa/xóa/di chuyển file trong `QLDAPM_Nhom_10_V2`. Không tự ý sửa nghiệp vụ nếu phát hiện mâu thuẫn mới chưa được PM chốt. Không đọc lại toàn bộ 561 file ở mỗi phiên.

---

## 3. Quy tắc Triển khai Bắt buộc

- **Naming & CSDL (`IV.0`, `TD-CON-01/02/06`):** Giữ camelCase tiếng Việt không dấu của V2 (`tbl<TenLop>`, `tenThuocTinh`, `PhysicalNamingStrategyStandardImpl`, `globally_quoted_identifiers=true`), ID thực thể dùng `UUID`, DTO `*YeuCau`/`*PhanHoi`, không xóa cứng dữ liệu nghiệp vụ, đủ 6 cột kiểm toán (`id, ngayTao, nguoiTao, ngaySua, nguoiSua, phienBan`).
- **Migration & Seed (`PRODUCT_STANDARDS.md` mục 4–5, `TD-PS-CON-02/04`):** Bọc `SmartHMS_schema.sql`, `SmartHMS_du_lieu_mau.sql` và migration sửa lỗi (`TU_CHOI`, `tblThamSo`) bằng Flyway; kiểm tra BCrypt seed; neo mốc ngày demo hợp lý lúc khởi tạo theo múi giờ `Asia/Ho_Chi_Minh`, **cấm** đột biến dữ liệu khi restart container.
- **Bảo mật & Toàn vẹn (`PRODUCT_STANDARDS.md` mục 9, `TD-PS-CON-01`):** Deny by default; kiểm tra mã quyền **và** phạm vi `R/K/V/V4/T` ở tầng `service` (chống IDOR); `UC-EMR-34` dùng phạm vi `T` (4 giờ); cookie `HttpOnly` + `SameSite=Strict` (`Secure=false` + CSRF ở demo `http://localhost:8080`, `Secure=true` ở HTTPS); `tblNhatKy` append-only; `@Transactional` + `phienBan` optimistic locking; `/actuator/health` công khai tối thiểu, Swagger theo profile.
- **UX Usability First (`PRODUCT_STANDARDS.md` mục 6–7):** Searchable autocomplete (server-side search/filter/pagination, hỗ trợ có dấu & không dấu, cấm dropdown danh sách lớn); đủ Loading/Empty/Error state, confirm dialog chuẩn thay `window.alert/confirm`, chống double-submit, tiếng Việt nhất quán.
- **Controlled Engineering Autonomy (`PRODUCT_STANDARDS.md` mục 8):** Được chủ động sửa bất hợp lý UX/kỹ thuật và bổ sung API `GET` phụ trợ (đi qua RBAC/Scope), nhưng phải ghi đủ 9 trường vào `docs/DESIGN_DEVIATIONS.md`.
- **Trung thực & Không giả lập nghiệp vụ nội bộ:** Cấm dùng mock thay thế nghiệp vụ nội bộ EMR/HR/SYS; cấm báo cáo `PASSED` / `VERIFIED` nếu chưa chạy thực tế; phân biệt rõ `NOT_STARTED / IN_PROGRESS / IMPLEMENTED / BLOCKED` và `NOT_RUN / PASSED / FAILED / BLOCKED`.
- **Comment đầu function/method bắt buộc (`PRODUCT_STANDARDS.md` mục 10):** Mọi function/method do đội dự án viết phải có comment ở đầu gồm **đúng 2 thông tin** (không thêm trường thứ 3):
  1. **Người thực hiện** (phản ánh đúng trách nhiệm thực tế được PM xác nhận, không tự ý gán tên thành viên).
  2. **Mục đích** ngắn gọn của function/method.

---

## 4. Quyền Tự chủ Khi Bắt đầu Implementation

Sau khi PM cho phép bắt đầu lập trình, Agent được chủ động:
- Triển khai tuần tự các milestone (ưu tiên vertical slice theo nhóm nghiệp vụ hoàn chỉnh), viết code, chạy build, Flyway, Docker Compose, JUnit/Testcontainers, Playwright E2E, phân tích lỗi và sửa hồi quy.
- Cải thiện điểm bất hợp lý trong mockup và bổ sung API/DTO phụ trợ trong phạm vi trao quyền, đồng thời cập nhật `DESIGN_DEVIATIONS.md`, `IMPLEMENTATION_STATUS.md`, `USE_CASE_MATRIX.md`.
- Không xin duyệt từng file/function/API nhỏ; nếu gặp blocker cục bộ, ghi nhận và tiếp tục hạng mục độc lập khác. **Chỉ dừng hỏi PM** khi phát sinh thay đổi vượt phạm vi 71 UC, làm sai `BR-*`/phân quyền hoặc đụng điểm mở `DEFERRED` cần quyết định nghiệp vụ mới.

---

## 5. Quy trình Khôi phục Công việc Qua Nhiều Phiên

Mỗi khi bắt đầu phiên mới (hoặc sau khi hết context / đổi model), thực hiện đúng thứ tự:
1. Đọc `AGENTS.md`.
2. Đọc `docs/agent/IMPLEMENTATION_STATUS.md`.
3. Kiểm tra `docs/USE_CASE_MATRIX.md`.
4. Xác định milestone, nhóm việc và blocker hiện tại.
5. Kiểm tra source code và kết quả test liên quan trực tiếp đến phần việc đang làm.
6. Tiếp tục từ checkpoint gần nhất — **không** viết lại phần đã hoàn thành & đã pass nếu không có lỗi/yêu cầu mới.

> Sau mỗi nhóm công việc hoàn thành & kiểm chứng được, cập nhật ngay `IMPLEMENTATION_STATUS.md`, `USE_CASE_MATRIX.md` và `DESIGN_DEVIATIONS.md` (nếu có sai khác).
