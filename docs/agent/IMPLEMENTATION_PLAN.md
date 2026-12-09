# IMPLEMENTATION_PLAN — Kế hoạch Triển khai SmartHMS V2

Kế hoạch này tổ chức triển khai **71 Use Case** trong phạm vi (`36` EMR + `19` HR + `16` SYS) theo kiến trúc Modular Monolith, ưu tiên **vertical slice** (Backend + Frontend + DB + Test theo từng nhóm nghiệp vụ hoàn chỉnh), bảo đảm phụ thuộc kỹ thuật và tích hợp liên module từ sớm.

---

## Tổng quan Luồng Phụ thuộc & Trình tự Thực thi

```mermaid
flowchart LR
  M1["Milestone 1<br/>Project Foundation & Deploy"] --> M2["Milestone 2<br/>Shared Infra + HR Core Entities + SYS (16 UC)"]
  M2 --> M3["Milestone 3<br/>HR Module (19 UC) + HR-SYS Sync"]
  M2 --> M4["Milestone 4<br/>EMR Module (36 UC) theo 4 Vertical Slices"]
  M3 --> M4
  M3 --> M5["Milestone 5<br/>Cross-Module Integration & Mock Adapters"]
  M4 --> M5
  M5 --> M6["Milestone 6<br/>System Verification & Hardening"]
  M6 --> M7["Milestone 7<br/>Handover & Independent UAT Prep"]
```

> **Lưu ý phụ thuộc cốt lõi:**
> - **M2 → HR foundation:** `SYS` có khóa ngoại sang `HR` (`tblNhanVien`, `tblKhoaPhong`, `tblSuKienNhanSu`). Vì vậy **Milestone 2** khởi tạo sớm entity/repository/service đọc nền tảng của `HR` (`NhanVien`, `KhoaPhong`, `ViTriViecLam`, `GiayPhepHanhNghe`) trước hoặc song song với `SYS` để `UC-SYS-01..05, 08, 11, 12` chạy thật trên PostgreSQL.
> - **M3 → M4 (điểm nối `NOI-HR-EMR-01`):** EMR cần kiểm tra giấy phép hành nghề hợp lệ của bác sĩ và chia sẻ `tblKhoaPhong`; cần có tối thiểu service tra cứu nhân viên/giấy phép (`Slice 3B` hoặc service nền từ M2/M3) trước khi kiểm thử trọn luồng EMR khám/kê đơn/y lệnh.
> - **Tích hợp đi cùng Use Case:** Mọi API tra cứu `PAT`/`PHA`/`BIL` và adapter mô phỏng gắn trực tiếp với từng UC ở M3–M4; **Milestone 5** tập trung hoàn thiện, nối thông tổng thể và kiểm thử kịch bản liên module/fallback.

---

## Milestone 1 — Project Foundation

- **Mục tiêu:** Khởi tạo bộ khung dự án sạch (không dính V1), thiết lập pipeline build & đóng gói Docker Compose 3 service chạy ngay `http://localhost:8080` bằng 1 lệnh `docker compose up -d --build`, nạp toàn bộ schema 122 bảng + 37.962 dòng seed + migration hiệu chỉnh qua Flyway và xác minh dữ liệu demo + BCrypt ngay từ đầu.
- **Điều kiện bắt đầu:** `TECHNICAL_DECISIONS.md` (toàn bộ `ISS-01..05`, `CON-01..07`, `PS-CON-01..05` đã chốt `DECIDED`), `AGENTS.md`, `PRODUCT_STANDARDS.md`.
- **Nhóm công việc cụ thể:**
  1. Tạo cấu trúc repo (`backend/` Java 21 + Spring Boot 4 + khóa dependency version, `frontend/` React + TypeScript + Vite, `nginx/`, `compose.yaml`, `.env.example`, `.gitignore`).
  2. Cấu hình PostgreSQL 17 (`schema smarthms`), Hibernate (`PhysicalNamingStrategyStandardImpl`, `globally_quoted_identifiers=true`, `ddl-auto=validate`).
  3. Đóng gói Flyway: `V1__init_smarthms_schema.sql` (122 bảng gốc), `V2__seed_smarthms_data.sql` (37.962 dòng gốc), `V3__pm_decisions_and_demo_dates.sql` (thêm `'TU_CHOI'` vào `ck_tblGiayPhepHanhNghe_trangThaiXacMinh`, tách tham số `tblThamSo` cho `90,30,7` ngày / `30` phút CLS / `10` phút sinh hiệu, neo mốc ngày demo quanh ngày khởi tạo theo múi giờ `Asia/Ho_Chi_Minh` chỉ chạy một lần trong migration).
  4. Cấu hình Docker Compose 3 service (`frontend`/Nginx cổng `8080`, `backend` internal, `postgres` internal + persistent volume + healthcheck `service_healthy`), `/actuator/health` công khai tối thiểu, OpenAPI/Swagger theo profile.
  5. Viết smoke kiểm chứng dữ liệu seed & khớp hash BCrypt của 13 tài khoản mẫu trong `tblTaiKhoan`.
- **Quan hệ phụ thuộc:** Nền tảng bắt buộc cho toàn bộ các milestone sau.
- **UC liên quan:** Không triển khai UC nghiệp vụ cụ thể (hỗ trợ nền cho cả `71` UC).
- **Đầu ra kiểm chứng được:** Repo build thành công Backend JAR + Frontend bundle; `docker compose up -d --build` lên xanh 3 container; `http://localhost:8080` phục vụ trang khởi động và `/api/actuator/health` (hoặc proxy health) trả `UP`; Flyway chạy 100% không lỗi trên đủ 122 bảng.
- **Kiểm thử bắt buộc:**
  - Smoke build Maven + Vite.
  - Docker Compose clean-boot test (`down -v` → `up -d --build`) và restart/rebuild persistence test.
  - Migration + Seed row-count (122 bảng) + BCrypt password verification test cho tài khoản demo.
- **Điều kiện hoàn thành:** Toàn bộ migration & seed chạy tự động idempotent, không lỗi Hibernate schema validation, xác minh được BCrypt demo accounts, 1-command deploy hoạt động ổn định.
- **Điều kiện chuyển sang Milestone 2:** Backend & Frontend Docker container khỏe mạnh, DB schema `smarthms` sẵn sàng và kết nối thành công.

---

## Milestone 2 — Shared Infrastructure (`common` + HR Core + `SYS` 16 UC)

- **Mục tiêu:** Xây dựng tầng dùng chung (`common`), khởi tạo các entity/repository đọc nền tảng của HR (`tblNhanVien`, `tblKhoaPhong`, `tblViTriViecLam`, `tblGiayPhepHanhNghe`), khung giao diện Frontend (layout, sidebar theo vai trò, design system, interceptor lỗi/CSRF) và triển khai đủ **16 UC `SYS` trong phạm vi**.
- **Điều kiện bắt đầu:** Milestone 1 hoàn thành.
- **Nhóm công việc cụ thể:**
  1. **HR Core Foundation:** Entity & Repository nền cho `KhoaPhong`, `ViTriViecLam`, `NhanVien`, `GiayPhepHanhNghe` (chỉ mức cần thiết để `SYS` và module dùng chung tham chiếu FK hợp lệ).
  2. **`common` Backend Infrastructure:** Spring Security `Deny-by-default`, Auth cookie `HttpOnly` + `SameSite=Strict` + CSRF protection (profile `Secure=false` cho local HTTP `localhost:8080`, `Secure=true` cho HTTPS), RBAC + Data Scope Engine (`R/K/V/V4/T`, `PQ-01..08`), immutable audit aspect/service (`tblNhatKy`), global exception handler tiếng Việt chuẩn `ApiPhanHoi`, JPA auditing + `@Version` (`phienBan`) optimistic locking.
  3. **Auth & Phiên (`UC-SYS-01..04`):** Đăng nhập (khóa tạm sau 5 lần sai, bắt đổi mật khẩu lần đầu), đăng xuất/đổi mật khẩu, lấy lại mật khẩu, xem tài khoản & phiên đang mở.
  4. **Quản trị tài khoản, Vai trò & Phân quyền (`UC-SYS-05..12, 20`):** Tạo tài khoản từ hồ sơ nhân sự, khóa/mở tài khoản, quản lý vai trò, phân quyền cho vai trò, gán vai trò theo khoa/thời hạn, đề nghị & duyệt quyền nhạy cảm (`V4`), rà soát quyền định kỳ, khung xử lý sự kiện nhân sự gửi lỗi (`UC-SYS-12`, hoàn thiện kích hoạt cùng M3).
  5. **Nhật ký, Tham số & Danh mục (`UC-SYS-13, 15, 16`):** Tra cứu/xuất `tblNhatKy`, cấu hình `tblThamSo`, quản lý/nhập `tblDanhMucDungChung`.
  6. **Frontend Shared Shell & Màn hình `SYS` (`MH-SYS-01..10, 12, 13, 17`):** Layout, thanh điều hướng động theo quyền (ẩn chức năng ngoài phạm vi/không có quyền), component tìm kiếm gợi ý dùng chung (`SearchableAutocomplete`), confirm modal, error/empty/loading states.
- **Quan hệ phụ thuộc:** Phụ thuộc M1; `UC-SYS-05, 08, 12` phụ thuộc bảng HR; mọi UC của M3 và M4 phụ thuộc hệ thống Auth/RBAC/Audit từ M2. *(Lưu ý: `UC-SYS-12` chỉ kiểm chứng full end-to-end với sự kiện từ HR sau khi Slice 3C hoàn thành).*
- **UC liên quan (`16` UC):** `UC-SYS-01`, `UC-SYS-02`, `UC-SYS-03`, `UC-SYS-04`, `UC-SYS-05`, `UC-SYS-06`, `UC-SYS-07`, `UC-SYS-08`, `UC-SYS-09`, `UC-SYS-10`, `UC-SYS-11`, `UC-SYS-12`, `UC-SYS-13`, `UC-SYS-15`, `UC-SYS-16`, `UC-SYS-20`.
- **Đầu ra kiểm chứng được:** Người dùng đăng nhập được bằng tài khoản mẫu trên trình duyệt thật, đổi mật khẩu, xem menu đúng vai trò, tạo/khóa tài khoản, phân quyền `R/K/V/V4/T`, ghi & tra cứu `tblNhatKy`, cấu hình `tblThamSo`/`tblDanhMucDungChung`; mọi truy cập trái quyền trả `403` và ghi audit.
- **Kiểm thử bắt buộc:**
  - Unit & Integration test (`JUnit` + `Testcontainers` PostgreSQL) cho auth, khóa 5 lần sai, hết hạn 30 phút, RBAC default-deny, `PQ-04` chặn `ROLE_QTHT` tự gán/truy cập EMR-HR, `V4` bốn mắt, `tblNhatKy` append-only.
  - API + Playwright E2E cho đăng nhập/đổi mật khẩu/quản trị vai trò trên trình duyệt.
- **Điều kiện hoàn thành:** Hoàn thiện và test pass các luồng Auth, RBAC/Scope, Audit, Tham số/Danh mục và UI của `16` UC `SYS` (trừ kịch bản đồng bộ chéo HR->SYS hoàn tất chốt tại M3/M5).
- **Điều kiện chuyển sang Milestone 3 & 4:** Hệ thống xác thực cookie+CSRF, kiểm quyền `IV.1` và layout Frontend hoạt động ổn định.

---

## Milestone 3 — Module HR (`19` UC)

- **Mục tiêu:** Triển khai hoàn chỉnh end-to-end (Backend + Frontend + API lookup phụ trợ + Test) toàn bộ **19 UC `HR`** qua 3 vertical slice, đồng thời hoàn thành cơ chế đồng bộ sự kiện nhân sự sang `SYS` (`NOI-HR-SYS-01`).
- **Điều kiện bắt đầu:** Milestone 2 đạt điều kiện chuyển tiếp (Auth/RBAC/Audit + HR core entities sẵn sàng).
- **Nhóm công việc cụ thể:**
  1. **Slice 3A — Tổ chức & Hồ sơ nhân viên (`UC-HR-07, 08, 09, 01, 02, 03, 04, 05`):** Quản lý khoa phòng (ngừng hoạt động kiểm tra ràng buộc), vị trí việc làm, tìm/lọc/thêm/sửa/xóa nhập nhầm (`BR-HR-02`), xem chi tiết quá trình công tác & lịch sử trạng thái, che một phần CCCD với `ROLE_TK` (`BR-HR-12`), searchable autocomplete + API `GET` phụ trợ (`DEV-005`).
  2. **Slice 3B — Hợp đồng, Giấy phép hành nghề & Đào tạo (`UC-HR-06, 10, 11, 12, 13`):** Quản lý hợp đồng lao động, ghi/xác minh/từ chối (`TU_CHOI` — `DEV-001`)/thu hồi giấy phép hành nghề, cảnh báo giấy phép sắp hết hạn tại mốc **`90, 30, 7` ngày** (`DEV-003`), ghi đào tạo liên tục & cộng dồn số tiết.
  3. **Slice 3C — Quyết định nhân sự, Khen thưởng/Kỷ luật, Điều chuyển, Báo cáo & Đồng bộ `SYS` (`UC-HR-14, 15, 16, 17, 18, 19` + `NOI-HR-SYS-01`):** Soạn/duyệt (`V4` bốn mắt)/thu hồi quyết định nhân sự, khen thưởng kỷ luật, điều chuyển công tác, báo cáo nhân lực; phát & xử lý `tblSuKienNhanSu` đồng bộ sang `SYS` (`UC-SYS-05, 11, 12` tự khóa tài khoản/hủy phiên khi nghỉ việc/đình chỉ, thu hồi vai trò khoa cũ khi điều chuyển).
- **Quan hệ phụ thuộc:** Phụ thuộc M2; cung cấp dịch vụ `GiayPhepHanhNghe` & `KhoaPhong` (`NOI-HR-EMR-01`) cho Milestone 4 (cụ thể Slice 3A/3B giải phóng đường găng cho EMR).
- **UC liên quan (`19` UC):** `UC-HR-01..19` (+ hoàn tất kiểm chứng tích hợp `UC-SYS-12`).
- **Đầu ra kiểm chứng được:** 13 màn hình `MH-HR-01..13` và 19 API `/api/hr/*` (cùng API `GET` phụ trợ) hoạt động thực tế trên PostgreSQL; `NOI-HR-SYS-01` tự động khóa phiên/thu hồi quyền khi duyệt quyết định nghỉ việc/đình chỉ/điều chuyển.
- **Kiểm thử bắt buộc:** Integration & API tests cho che CCCD theo vai trò `TK`, chặn xóa hồ sơ đã phát sinh dữ liệu, `TU_CHOI` + `THU_HOI` giấy phép, mốc cảnh báo `90/30/7`, `V4` duyệt quyết định, lạc quan `phienBan`, và Playwright E2E cho 3 luồng HR chính.
- **Điều kiện hoàn thành:** `19/19` UC HR đạt `IMPLEMENTED` và `PASSED` kiểm thử chức năng + RBAC/Scope.
- **Điều kiện chuyển sang Milestone 4 / 5:** Service kiểm tra giấy phép hành nghề (`NOI-HR-EMR-01`) & sự kiện nhân sự (`NOI-HR-SYS-01`) hoạt động ổn định. *(Lưu ý: Các slice của M4 không phụ thuộc sâu vào báo cáo `HR-19` có thể bắt đầu ngay sau khi xong Slice 3A–3B).*

---

## Milestone 4 — Module EMR (`36` UC)

- **Mục tiêu:** Triển khai hoàn chỉnh end-to-end **36 UC `EMR`** theo 4 vertical slice lâm sàng nối tiếp nhau từ tiếp nhận → khám/CLS/đơn thuốc → nội trú → ký/khóa/lưu trữ/audit, đi kèm đầy đủ lookup tối thiểu (`PAT`, `PHA`, `BIL`) và adapter mô phỏng (`UC-EMR-36`, `LIS/PACS`, ký số re-auth).
- **Điều kiện bắt đầu:** Milestone 2 sẵn sàng và tối thiểu Slice 3A–3B của Milestone 3 đã cung cấp thông tin khoa phòng & kiểm tra giấy phép bác sĩ (`NOI-HR-EMR-01`).
- **Nhóm công việc cụ thể:**
  1. **Slice 4A — Tiếp nhận & Khám ngoại trú (`UC-EMR-01..09, 19, 36`):** Danh sách lượt khám (`R/K`), mở lượt khám (kiểm tra `PAT` & giấy phép BS `NOI-HR-EMR-01`), gọi vào/vắng/hủy, ghi & xem diễn biến sinh hiệu (tự tạo cảnh báo bất thường), lưu phiên bản bệnh sử, tìm mã ICD-10 (≤ 15 gợi ý) & gợi ý ICD-10 bằng bộ luật tất định (`UC-EMR-36` — bắt buộc BS xác nhận), xác nhận chẩn đoán, xem lịch sử khám, kết thúc lượt khám ngoại trú.
  2. **Slice 4B — Cận lâm sàng, Đơn thuốc & Cảnh báo lâm sàng (`UC-EMR-10..18, 25`):** Chỉ định/hủy CLS (tra `tblDichVu` của `BIL`), KTV cập nhật tiến độ & trả kết quả (`LIS` mock + nhập tay fallback, tự phát cảnh báo nguy kịch), BS/TK xem kết quả & xác nhận cảnh báo nguy kịch (**`UC-EMR-15`: hạn `30` phút**), xử lý cảnh báo sinh hiệu (**`UC-EMR-25`: hạn `10` phút**), lập/phát hành/hủy đơn thuốc (tra `tblThuoc`/`tblLoThuoc` của `PHA` có fallback "Chưa rõ tồn", kiểm tra dị ứng `tblDiUng` của `PAT` theo `BR-EMR-11`).
  3. **Slice 4C — Điều trị nội trú (`UC-EMR-20..24, 26, 27, 28`):** Chỉ định nhập viện (`NOI-EMR-ADM-01` fallback/trạng thái chờ), ra y lệnh nội trú, hội chẩn ca bệnh, điều dưỡng xác nhận thực hiện y lệnh theo giờ, ghi phiếu chăm sóc, giao ca điều dưỡng, lập giấy ra viện & tóm tắt bệnh án, lập giấy chuyển tuyến (`tblDanhMucDungChung` cơ sở KCB).
  4. **Slice 4D — Bệnh án, Khóa hồ sơ, Mở khẩn cấp & Audit (`UC-EMR-29..35`):** Trình ký (`UC-EMR-29`), duyệt & khóa bốn mắt `V4` (`UC-EMR-30` dùng re-auth chữ ký điện tử mô phỏng, chặn sửa sau khi khóa), lập & xác nhận bản bổ sung (`UC-EMR-31, 32`), tra cứu & cho mượn hồ sơ (`UC-EMR-33`), mở hồ sơ khẩn cấp phạm vi **`T` 4 giờ** (`UC-EMR-34` theo `DEV-004` — bắt buộc nhập lý do ≥ 10 ký tự + re-auth + tự hết hạn + báo TK), xem nhật ký truy cập bệnh án `Trang<NhatKyPhanHoi>` (`UC-EMR-35` theo `DEV-002`).
- **Quan hệ phụ thuộc:** Phụ thuộc M2 (`common`, `SYS`), M3 (`NOI-HR-EMR-01`), và dữ liệu bảng `PAT`/`PHA`/`BIL` trong schema `smarthms`.
- **UC liên quan (`36` UC):** `UC-EMR-01..36`.
- **Đầu ra kiểm chứng được:** Đủ 24 màn hình `MH-EMR-01..24`, 36 API chính + API `GET` phụ trợ (ghi rõ trong `DESIGN_DEVIATIONS.md`), toàn bộ `BR-EMR-01..21` và phạm vi `R/K/V/V4/T` thực thi trên dữ liệu thật.
- **Kiểm thử bắt buộc:** Test riêng cho từng slice ngay khi hoàn thành: dị ứng thuốc, hết hạn/thu hồi/từ chối giấy phép bác sĩ chặn mở lượt/chẩn đoán/kê đơn/y lệnh, cảnh báo `30` phút CLS (`EMR-15`) & `10` phút sinh hiệu (`EMR-25`), khóa bệnh án chống sửa + bổ sung, bốn mắt `V4`, mở khẩn cấp `T` hết hạn sau 4 giờ, E2E luồng khám ngoại trú & nội trú.
- **Điều kiện hoàn thành:** `36/36` UC EMR đạt `IMPLEMENTED` và `PASSED` kiểm thử theo slice.
- **Điều kiện chuyển sang Milestone 5:** Toàn bộ 36 UC EMR và 19 UC HR chạy được độc lập và theo luồng chính, sẵn sàng kiểm thử tích hợp tổng thể.

---

## Milestone 5 — Cross-Module Integration & Adapter Verification

- **Mục tiêu:** Hoàn thiện, rà soát và kiểm thử thông suốt toàn bộ các điểm nối liên module (`HR–EMR`, `HR–SYS`, `EMR–SYS`), tầng tra cứu tối thiểu từ 7 module phụ thuộc (`PAT`, `PHA`, `BIL`, `ADM`, `APT`, `SCH`, `IOT`) và toàn bộ adapter mô phỏng tích hợp ngoài (`UC-EMR-36`, `LIS/PACS`, `BHYT`, `VNeID`, ký điện tử re-auth).
- **Điều kiện bắt đầu:** Milestone 3 và Milestone 4 đã hoàn thành các slice nghiệp vụ cốt lõi.
- **Nhóm công việc cụ thể:**
  1. Kiểm chứng khép kín 3 điểm nối chính (`V.5`): `NOI-HR-EMR-01` (thu hồi/từ chối/hết hạn giấy phép HR lập tức chặn hành nghề bên EMR), `NOI-HR-SYS-01` (quyết định nghỉ việc/đình chỉ/điều chuyển HR lập tức hủy phiên/đổi vai trò ở SYS và ghi `tblSuKienNhanSu` / xử lý retry `UC-SYS-12`), `NOI-SYS-EMR-01` (thu hồi quyền/phiên ở SYS lập tức phản ánh ở EMR và ghi `tblNhatKy`).
  2. Kiểm chứng nhất quán hợp đồng lookup/adapter với `PAT`, `PHA`, `BIL`, `ADM`, `APT`, `SCH`, `IOT` — bảo đảm không rò rỉ dữ liệu ngoài phạm vi quyền qua API phụ trợ và giữ đúng trạng thái fallback ("Chưa rõ tồn", nhập tay CLS/sinh hiệu).
  3. Kiểm chứng đồng bộ trạng thái tất cả tích hợp ngoài mô phỏng (`Chưa kết nối`, `Đang chờ xử lý`, `Đã nhận kết quả mô phỏng`, `Thất bại`) và luồng fallback thủ công.
- **Quan hệ phụ thuộc:** Khép kín M2 + M3 + M4.
- **UC liên quan:** Trọng tâm các UC liên module: `UC-HR-11, 15, 18`, `UC-SYS-05, 08, 11, 12, 13`, `UC-EMR-02, 04, 07, 10, 13, 15, 16, 17, 20, 25, 29, 30, 34, 35, 36`.
- **Đầu ra kiểm chứng được:** Bộ integration test & E2E kịch bản chéo giữa 3 tác nhân (QLNS → QTHT/SYS → BS/ĐD/KTV/TK/BGĐ) chạy qua không lỗi hợp đồng API/CSDL.
- **Kiểm thử bắt buộc:** End-to-end multi-actor workflow tests (HR thu hồi giấy phép → EMR bị chặn; HR duyệt nghỉ việc → phiên đang mở bị đẩy ra 401/403; mô phỏng kết quả thành công/thất bại/fallback).
- **Điều kiện hoàn thành:** 100% điểm nối trong phạm vi và adapter mô phỏng hoạt động nhất quán, không lỗi contract giữa Backend–Frontend–PostgreSQL.
- **Điều kiện chuyển sang Milestone 6:** Không còn lỗi tích hợp chéo ở cấp chức năng.

---

## Milestone 6 — System Verification & Hardening

- **Mục tiêu:** Đánh giá toàn diện chất lượng kỹ thuật, bảo mật, concurrency, hiệu năng tìm kiếm dữ liệu lớn, UX Usability First và độ ổn định đóng gói Docker Compose trên toàn bộ **71 UC**.
- **Điều kiện bắt đầu:** Milestone 5 hoàn thành (`71/71` UC đã triển khai).
- **Nhóm công việc cụ thể:**
  1. Chạy full bộ kiểm thử tự động: JUnit Unit + Testcontainers Integration + API Security/IDOR/RBAC matrix + Playwright E2E trên trình duyệt thật (dùng môi trường DB test độc lập, không phá DB demo).
  2. Kiểm thử bảo mật & toàn vẹn: chống tự duyệt `V4`, vượt phạm vi `R/K`, `ROLE_QTHT` truy cập EMR/HR, hết hạn phiên `T` sau 4 giờ, lạc quan `phienBan` khi 2 người sửa đồng thời, double-submit, CSRF + Cookie flags.
  3. Kiểm thử UX & dữ liệu lớn: tìm kiếm tiếng Việt có dấu/không dấu, phân trang server-side, trùng họ tên bệnh nhân/nhân viên, loại bỏ triệt để nút chết/tràn layout desktop & tablet.
  4. Kiểm thử triển khai thực tế: `docker compose down -v && docker compose up -d --build` từ sạch, restart/rebuild không mất dữ liệu hoặc nhân đôi seed, kiểm tra log sạch lỗi.
  5. Sửa lỗi phát hiện được, chạy kiểm thử hồi quy và cập nhật bảng sai khác `DESIGN_DEVIATIONS.md`.
- **Quan hệ phụ thuộc:** Cần toàn bộ mã nguồn M1–M5 hoàn chỉnh.
- **UC liên quan:** Toàn bộ `71/71` UC (`36` EMR + `19` HR + `16` SYS).
- **Đầu ra kiểm chứng được:** Báo cáo kết quả kiểm thử thực tế với trạng thái minh bạch trên `USE_CASE_MATRIX.md` và `IMPLEMENTATION_STATUS.md`, log build/test không có lỗi nghiêm trọng (Critical/High blocker = 0).
- **Kiểm thử bắt buộc:** Toàn bộ 10 loại kiểm thử trong `docs/TESTING.md` (trừ mục UAT độc lập thực hiện bởi thành viên nhóm ở M7).
- **Điều kiện hoàn thành:** Mọi ca kiểm thử tự động ưu tiên & rủi ro cao trong `TESTING.md` đều `PASSED` trên phiên bản mã nguồn cuối; 1-command Docker Compose hoạt động sạch.
- **Điều kiện chuyển sang Milestone 7:** 0 defect mức Critical/High mở; Docker demo sẵn sàng bàn giao.

---

## Milestone 7 — Handover & Independent Verification Prep

- **Mục tiêu:** Hoàn thiện đầy đủ hồ sơ bàn giao sản phẩm theo `PRODUCT_STANDARDS.md` mục 12 và chuẩn bị môi trường sạch để thành viên nhóm thực hiện **review code độc lập và UAT độc lập**.
- **Điều kiện bắt đầu:** Milestone 6 hoàn thành, mã nguồn ổn định.
- **Nhóm công việc cụ thể:**
  1. Hoàn thiện `README.md` (hướng dẫn `up -d --build`, `down` giữ dữ liệu vs `down -v` reset, cấu hình `.env.example`, profile HTTPS vs local demo).
  2. Hoàn thiện `docs/DEMO_ACCOUNTS.md` (chỉ ghi tài khoản đã xác minh BCrypt đăng nhập được thực tế), `docs/ARCHITECTURE.md` (kiến trúc thực tế), tài liệu OpenAPI (trích xuất/truy cập `/swagger-ui` ở profile demo), `docs/KNOWN_ISSUES.md` (hạn chế thực tế & tích hợp mô phỏng).
  3. Chốt trạng thái cập nhật cho `docs/USE_CASE_MATRIX.md`, `docs/DESIGN_DEVIATIONS.md`, `docs/TESTING.md` (phân biệt rạch ròi phần đã test tự động/thủ công bởi Agent vs phần chờ thành viên nhóm review/UAT).
  4. Dựng sẵn môi trường sạch và kịch bản kiểm thử cho thành viên nhóm thực hiện review độc lập và UAT theo `VI.1..VI.5`.
- **Quan hệ phụ thuộc:** Phụ thuộc M6; **không** tự đánh dấu hoàn thành phần UAT/review độc lập nếu thành viên nhóm chưa thực hiện.
- **UC liên quan:** Tổng kết toàn bộ `71` UC (và ghi rõ `8` phần ngoài phạm vi đang ở `OUT_OF_SCOPE` / `DEFERRED`).
- **Đầu ra kiểm chứng được:** Đầy đủ toàn bộ danh mục tài liệu bàn giao tại `PRODUCT_STANDARDS.md` mục 12; lệnh `docker compose up -d --build` chạy kiểm chứng lần cuối sau mọi chỉnh sửa; checklist chuẩn bị UAT cho thành viên nhóm sẵn sàng.
- **Kiểm thử bắt buộc:** Final clean-clone / clean-volume verification (`docker compose down -v && docker compose up -d --build`) + verify mọi link/tài khoản demo/Swagger.
- **Điều kiện hoàn thành:** Bộ tài liệu bàn giao khớp 100% với mã nguồn thực tế, không chứa thông tin khống; phần review độc lập & UAT chờ thành viên nhóm ký xác nhận thực tế được ghi đúng trạng thái.
