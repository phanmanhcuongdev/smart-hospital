# SmartHMS V2 — Hệ thống Quản lý Bệnh viện Thông minh (Bệnh viện Quang Mạnh)

**Trạng thái phát hành:** **`READY FOR TEAM UAT`** *(Phiên bản bàn giao kiểm thử nội bộ nhóm sau Implementation, hai vòng Review độc lập, Remediation và Final Targeted Fix)*

SmartHMS V2 là hệ thống quản trị bệnh viện kiến trúc **Modular Monolith** triển khai mới hoàn toàn theo đặc tả V2 cho **71 Use Case** thuộc 3 phân hệ cốt lõi:
- **`EMR` (`36` UC: `UC-EMR-01..36`):** Tiếp đón lượt khám, gọi khám/vắng/hủy, sinh hiệu & cảnh báo 10 phút (`UC-EMR-25`), bệnh sử phiên bản bất biến, chẩn đoán ICD-10 & gợi ý ICD-10 tất định (`UC-EMR-36`), cận lâm sàng & cảnh báo nguy kịch 30 phút (`UC-EMR-15`), kê đơn kiểm tra dị ứng/tồn kho PHA & phát hành re-auth SHA-256, nhập viện/y lệnh/chăm sóc/giao ca/hội chẩn/giấy ra viện/chuyển tuyến, trình ký & khóa bệnh án bốn mắt `V4`, bản bổ sung sau khóa, cho mượn, mở hồ sơ khẩn cấp phạm vi tạm thời `T` **4 giờ** (`UC-EMR-34`) và nhật ký truy cập (`UC-EMR-35`).
- **`HR` (`19` UC: `UC-HR-01..19`):** Hồ sơ nhân viên (che CCCD theo phạm vi), khoa phòng & vị trí việc làm, hợp đồng lao động, giấy phép hành nghề (`CHO_XAC_MINH`, `DA_XAC_MINH`, `TU_CHOI`, `THU_HOI`) & cảnh báo mốc `90 / 30 / 7` ngày, đào tạo liên tục CME, quyết định nhân sự bốn mắt `V4` & đồng bộ sự kiện sang SYS (`NOI-HR-SYS-01`), khen thưởng/kỷ luật, điều chuyển công tác và báo cáo nhân lực CSV.
- **`SYS` (`16` UC: `UC-SYS-01..13, 15, 16, 20` + `common`):** Xác thực cookie `HttpOnly` + `SameSite=Strict` + CSRF Double-Submit, khóa 5 lần sai, quản lý tài khoản 1-1 với nhân sự, vai trò & lưới phân quyền `R / K / V / V4 / T`, đề nghị & duyệt quyền nhạy cảm `V4`, xử lý sự kiện nhân sự lỗi (`UC-SYS-12`), rà soát quyền định kỳ, nhật ký thao tác append-only (`tblNhatKy`), tham số hệ thống và danh mục dùng chung.

> *(7 phân hệ ngoài phạm vi — `PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT` — được giữ nguyên **122 bảng** và **37.962 dòng dữ liệu mẫu** trong PostgreSQL `smarthms`, kèm tầng tra cứu/adapter tối thiểu tại các điểm nối trực tiếp của EMR/HR. Các UC `UC-SYS-14, 17, 18, 19` không thuộc phạm vi triển khai theo `TD-ISS-02`.)*

---

## 1. Kiến trúc & Tech Stack

- **Kiến trúc:** Modular Monolith 5 gói một chiều nghiêm ngặt (`giaodien -> api -> service -> repository -> domain`), ranh giới liên module giao tiếp qua tầng `service` (`common`, `sys`, `hr`, `emr`). Xem chi tiết tại [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
- **Backend:** Java 21, Spring Boot `4.1.3` (Spring Web MVC, Spring Security 7, Spring Data JPA / Hibernate 7, Flyway, Spring Actuator, SpringDoc OpenAPI `3.2.1`).
- **Frontend:** React `19.0.0`, TypeScript `5.8.2`, Vite `6.2.0`, React Router `7.3.0`.
- **Database:** PostgreSQL `17.2-alpine`, schema `smarthms`, Flyway migrations `V1`–`V5`.
- **Web Server / Proxy:** Nginx `1.27.4-alpine` phục vụ SPA tĩnh và reverse-proxy `/api/`, `/swagger-ui/`, `/v3/api-docs` sang Backend qua mạng nội bộ Docker.
- **Kiểm thử:** JUnit 5 + Testcontainers PostgreSQL `17.2-alpine` (`18/18` PASS), Playwright Chromium E2E (`11/11` PASS).

---

## 2. Điều kiện Khởi chạy & Hướng dẫn Clone Repository

### Điều kiện tiên quyết
- Chỉ cần cài **Docker** và **Docker Compose** (khuyến nghị Docker Desktop bản hỗ trợ `docker compose` v2).
- **Không cần** cài Java, Maven, Node.js hay PostgreSQL trên máy cá nhân để chạy hệ thống.
- Cổng `8080` trên `127.0.0.1` sẵn sàng (nếu trùng cổng, xem mục Xử lý sự cố).

### Clone & khởi chạy bằng 1 lệnh duy nhất
```bash
git clone git@github-acc1:phanmanhcuongdev/smart-hospital.git
cd smart-hospital
docker compose up -d --build
```
*(Nếu dùng HTTPS remote từ GitHub, thay URL clone tương ứng; không cần tạo file `.env` hay import SQL thủ công để chạy cấu hình demo mặc định.)*

Kiểm tra cả 3 container đều đạt trạng thái `(healthy)`:
```bash
docker compose ps
```

---

## 3. Địa chỉ Truy cập, Tài khoản Demo & Vận hành

- **Ứng dụng Web (qua Nginx):** `http://localhost:8080` (hoặc `http://127.0.0.1:8080`)
- **Healthcheck công khai:** `GET http://localhost:8080/api/actuator/health` *(mọi actuator endpoint quản trị khác đều bị khóa; xem chính sách `TD-PS-CON-05`)*
- **Swagger UI (chỉ bật ở profile `demo`):** `http://localhost:8080/swagger-ui/index.html` (OpenAPI JSON: `http://localhost:8080/v3/api-docs`)
- **Danh sách tài khoản demo đã xác minh:** Xem đầy đủ tại [docs/DEMO_ACCOUNTS.md](docs/DEMO_ACCOUNTS.md) (mật khẩu mặc định `SmartHMS@2026`, cũng có bảng gợi ý ngay trên màn hình `/dang-nhap`).

### Các lệnh vận hành thường dùng
- **Xem log real-time:**
  ```bash
  docker compose logs -f
  docker compose logs -f backend
  ```
- **Cập nhật source mới (`git pull`) và rebuild (giữ nguyên dữ liệu hiện có):**
  ```bash
  git pull origin main
  docker compose up -d --build
  ```
- **Dừng hệ thống và GIỮ NGUYÊN toàn bộ dữ liệu đã thao tác:**
  ```bash
  docker compose down
  ```
- **Reset sạch dữ liệu demo (CẢNH BÁO PHÁ HỦY DỮ LIỆU):**
  ```bash
  docker compose down -v
  docker compose up -d --build
  ```
  > **Cảnh báo:** Cờ `-v` sẽ **xóa vĩnh viễn** PostgreSQL volume (`smarthms_pg_data`) của project hiện tại và khởi tạo lại dữ liệu gốc từ Flyway `V1..V5`. Tuyệt đối không dùng `-v` nếu muốn bảo toàn dữ liệu UAT đang có.

---

## 4. Cấu hình Môi trường (`.env.example`)

Hệ thống chạy mặc định không cần `.env`. Khi cần tùy biến cổng hoặc triển khai HTTPS thật, sao chép [.env.example](.env.example) thành `.env` (file `.env` đã được đưa vào `.gitignore`, không commit secret lên Git):
- **Profile `demo` (mặc định):** Bind `127.0.0.1:8080`, cookie phiên `HttpOnly` + `SameSite=Strict` + `Secure=false` kết hợp bảo vệ CSRF Double-Submit (`XSRF-TOKEN` / `X-XSRF-TOKEN`), bật Swagger UI.
- **Profile `prod` (triển khai HTTPS thực tế):** Bắt buộc `SPRING_PROFILES_ACTIVE=prod`, `APP_COOKIE_SECURE=true`, tắt Swagger UI và ẩn preview OTP trong API quên mật khẩu (`demo-otp-preview: false`).

---

## 5. Kiểm thử Tự động (Dành cho Lập trình viên)

*(Yêu cầu máy dev có Java 21 nếu chạy Maven ngoài Docker, Node.js 22+ cho Playwright, và Docker đang bật cho Testcontainers.)*

```bash
# 1. Backend Integration & Regression Tests (Testcontainers PostgreSQL 17.2 + Flyway V1..V5)
cd backend
.\mvnw.cmd test

# 2. Frontend Type-check & Production Bundle
cd frontend
npm ci
npm run build

# 3. Playwright E2E trên stack đang chạy (nên trỏ vào stack test cô lập, tránh làm bẩn dữ liệu demo)
cd frontend
$env:E2E_BASE_URL="http://127.0.0.1:28080"
npx playwright test --workers=1
```

---

## 6. Xử lý Sự cố Khởi động Phổ biến

1. **Lỗi trùng cổng `8080` (`Bind for 127.0.0.1:8080 failed`):** Đặt tạm biến môi trường `HOST_PORT=18080` (hoặc cấu hình trong `.env`) rồi chạy `docker compose up -d --build`.
2. **Backend báo lỗi kết nối Docker / Postgres lúc boot:** Kiểm tra Docker Desktop đang chạy và chờ `postgres` chuyển `(healthy)` (`start_period: 10s`, Flyway nạp seed `V2` 37.962 dòng mất khoảng 3–8 giây). Xem chi tiết qua `docker compose logs backend`.
3. **Trang trắng hoặc API 404 sau khi pull code mới:** Chạy lại `docker compose up -d --build` (cần `--build` để biên dịch lại JAR và bundle React mới).
4. **Cần dựng lại hoàn toàn dữ liệu seed ban đầu khi DB lỗi trạng thái test:** Chạy `docker compose down -v` rồi `docker compose up -d --build` (nhớ sao lưu dữ liệu cần giữ trước).

---

## 7. Quy trình Kiểm thử UAT, Báo cáo Lỗi & Đóng góp Nhóm

Xem hướng dẫn từng bước cho thành viên nhóm tại [docs/TEAM_HANDOVER.md](docs/TEAM_HANDOVER.md) và checklist kiểm thử chấp nhận chưa điền sẵn tại [docs/regression-review/TEAM_UAT_CHECKLIST.md](docs/regression-review/TEAM_UAT_CHECKLIST.md).
- Khi phát hiện lỗi trong UAT: ghi rõ `Mã KB (UAT-xx)`, actor, các bước tái hiện, kết quả thực tế vs mong đợi và ảnh/log lỗi.
- Khi sửa lỗi: tạo branch riêng từ `main` (`fix/<mo-ta-ngan>`), bổ sung test hồi quy, bảo đảm `.\mvnw.cmd test` + `npm run build` + `docker compose up -d --build` pass, rồi tạo Pull Request để PM review (không push trực tiếp phá lịch sử `main` hoặc nhánh `v1`).

---

## 8. Giới hạn Hiện tại & Tích hợp Mô phỏng (`TD-ISS-05`)

1. Các phân hệ ngoài phạm vi (`PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT` và `UC-SYS-14, 17, 18, 19`) chỉ giữ schema/seed CSDL đầy đủ (122 bảng) và tầng tra cứu/adapter tối thiểu phục vụ EMR/HR (`NOI-*`), **không** phải hệ thống ERP bệnh viện đầy đủ.
2. Các tích hợp ngoài (`UC-EMR-36` AI ICD-10 tất định, `LIS/PACS`, `BHYT/BHXH`, `VNeID`, `Đơn thuốc QG`, `OTP SYS-03`, ký số bằng re-auth mật khẩu) sử dụng **adapter mô phỏng** có hiển thị trạng thái rõ ràng và fallback thủ công; xem chi tiết tại [docs/KNOWN_ISSUES.md](docs/KNOWN_ISSUES.md).

---

## 9. Tài liệu Tham chiếu Kèm theo

- [docs/TEAM_HANDOVER.md](docs/TEAM_HANDOVER.md) — Hướng dẫn nhận bàn giao & thực hiện UAT cho thành viên nhóm.
- [docs/DEMO_ACCOUNTS.md](docs/DEMO_ACCOUNTS.md) — Tài khoản mẫu đã kiểm chứng thực tế trên PostgreSQL.
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — Kiến trúc Modular Monolith 5 gói, Flyway `V1..V5`, bảo mật & giới hạn triển khai.
- [docs/PRODUCT_STANDARDS.md](docs/PRODUCT_STANDARDS.md) — Bộ 12 tiêu chuẩn kỹ thuật và chất lượng bắt buộc.
- [docs/USE_CASE_MATRIX.md](docs/USE_CASE_MATRIX.md) — Ma trận theo dõi `71/71` Use Case.
- [docs/DESIGN_DEVIATIONS.md](docs/DESIGN_DEVIATIONS.md) — Sổ ghi nhận sai khác có kiểm soát (`DEV-001..010`).
- [docs/TESTING.md](docs/TESTING.md) — Chiến lược kiểm thử, 16 kịch bản rủi ro cao và bằng chứng tự động.
- [docs/KNOWN_ISSUES.md](docs/KNOWN_ISSUES.md) — Giới hạn phạm vi và tích hợp mô phỏng.
- [docs/release/ENGINEERING_COMPLIANCE.md](docs/release/ENGINEERING_COMPLIANCE.md) & [docs/release/RELEASE_STATUS.md](docs/release/RELEASE_STATUS.md) — Báo cáo tuân thủ kỹ thuật và cổng kiểm định phát hành V2.
