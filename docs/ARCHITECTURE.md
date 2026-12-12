# ARCHITECTURE — Kiến trúc Kỹ thuật Thực tế SmartHMS V2

Tài liệu này mô tả đúng kiến trúc **đã cài đặt thực tế** trong repository SmartHMS V2 (không phóng đại hạ tầng phần cứng bệnh viện chưa triển khai trong đồ án).

---

## 1. Tổng quan Hệ thống & Kiến trúc Triển khai Docker

SmartHMS V2 vận hành theo kiến trúc **Modular Monolith** đóng gói qua 3 service container trong [compose.yaml](../compose.yaml):

1. **`frontend` (`nginx:1.27.4-alpine`):**
   - Multi-stage build từ `node:22.14.0-alpine` (`npm ci` + `tsc -b && vite build`), chỉ đóng gói bundle tĩnh (`React 19`, `TypeScript 5.8`, `Vite 6.2`) vào Nginx.
   - Reverse proxy qua [nginx/nginx.conf](../nginx/nginx.conf):
     - `/api/` → `http://backend:8081`
     - `/swagger-ui/` → `http://backend:8081`
     - `/v3/api-docs` → `http://backend:8081`
     - `/` → `try_files $uri $uri/ /index.html` (SPA fallback)
   - Mặc định chỉ bind loopback `${HOST_BIND_IP:-127.0.0.1}:${HOST_PORT:-8080}:80`.
2. **`backend` (`eclipse-temurin:21-jre-alpine`):**
   - Multi-stage build từ `maven:3.9.9-eclipse-temurin-21-alpine`, chạy non-root user `smarthms`, cổng nội bộ `8081` (chỉ giao tiếp qua mạng `smarthms_internal`, không expose trực tiếp ra host).
   - Healthcheck dùng `wget -qO- http://127.0.0.1:8081/api/actuator/health`.
3. **`postgres` (`postgres:17.2-alpine`):**
   - Schema `smarthms`, múi giờ `Asia/Ho_Chi_Minh`, lưu dữ liệu bền vững qua volume `smarthms_pg_data`, healthcheck `pg_isready`, chỉ mở cổng `5432` trong `smarthms_internal`.

---

## 2. Cấu trúc Repository & Phân tầng 5 Gói (`IV.0`)

```text
SmartHMS_V2/
├── backend/                     # Java 21 + Spring Boot 4.1.3 (Maven Wrapper 3.3.4)
│   └── src/main/java/vn/edu/ptit/smarthms/
│       ├── common/              # Security, RBAC/Scope, CSRF, GlobalExceptionHandler, Audit, Clock
│       ├── sys/                 # 16 UC SYS (api, service, repository, domain)
│       ├── hr/                  # 19 UC HR (api, service, repository, domain)
│       └── emr/                 # 36 UC EMR + entity đọc tối thiểu PAT/PHA/BIL/ADM
├── frontend/                    # React 19 + TypeScript + Vite + Playwright E2E
│   ├── src/common/              # AuthContext, httpClient CSRF, AppShell, SearchableAutocomplete, ConfirmModal
│   ├── src/modules/{sys,hr,emr}/
│   └── e2e/                     # m2-sys, m3-hr, m4-emr, remediation-e2e
├── nginx/nginx.conf             # Static serving + Reverse proxy
├── compose.yaml & .env.example  # Baseline 3-service deployment
└── docs/                        # Tài liệu thiết kế bàn giao, review, remediation, release
```

### Luồng gọi 5 gói một chiều & Ranh giới liên module
`giaodien (React) -> api (Controller + DTO *YeuCau/*PhanHoi) -> service -> repository -> domain`

- **Cấm gọi chéo repository:** Không module nào truy cập trực tiếp `repository` của module khác:
  - `EMR` và `SYS` gọi `HR` qua `NhanSuNenTangService` (`NOI-HR-EMR-01`, `NOI-HR-SYS-01`).
  - `HR` đồng bộ sự kiện nhân sự sang `SYS` bằng `TransactionSynchronizationManager.afterCommit` + `REQUIRES_NEW` gọi `QuanTriTaiKhoanService.xuLySuKienTuDongTheoId` (lỗi SYS ghi trạng thái `LOI` và nhật ký độc lập, không rollback giao dịch HR).
  - `EMR` dùng `NhatKyThamSoDanhMucService` (đọc tham số `tblThamSo`, danh mục dùng chung `SYS-16`), `XacThucService` (re-auth mật khẩu ký điện tử), `KiemTraQuyenService` và `NhatKyHoatDongService` (`NOI-SYS-EMR-01`).
  - Đối với 7 phân hệ ngoài phạm vi (`PAT`, `PHA`, `BIL`, `ADM`, `APT`, `SCH`, `IOT`), module `emr` chỉ ánh xạ thực thể/repository tối thiểu chỉ đọc hoặc ghi điểm nối bắt buộc (`NguoiBenh`, `TheBHYT`, `DiUng`, `Thuoc`, `LoThuoc`, `DichVu`, `YeuCauNhapVien`) phục vụ khóa ngoại và tra cứu của EMR/HR.

---

## 3. Cơ sở dữ liệu & Flyway Migration (`V1`–`V8`)

Hibernate dùng `PhysicalNamingStrategyStandardImpl`, `globally_quoted_identifiers=true` và `ddl-auto=validate` để khớp 100% camelCase có dấu ngoặc kép của PostgreSQL `smarthms`:
- `V1__init_smarthms_schema.sql`: Toàn bộ **122 bảng nghiệp vụ** gốc và **270 khóa ngoại**.
- `V2__seed_smarthms_data.sql`: **37.962 dòng dữ liệu mẫu** nhất quán liên module.
- `V3__pm_decisions_and_demo_dates.sql`: Bổ sung `TU_CHOI` cho `tblGiayPhepHanhNghe` (`TD-ISS-04`), tách tham số `tblThamSo` (`90,30,7` ngày GPHN, `30` phút CLS nguy kịch, `10` phút sinh hiệu), neo mốc ngày demo hợp lý quanh thời điểm khởi tạo (không đột biến khi restart).
- `V4__emr_scope_t.sql`: Phạm vi tạm thời `T` (`4` giờ) cho `UC-EMR-34`.
- `V5__remediation_schema_and_data.sql`: Bổ sung cột toàn vẹn `hashNoiDung` (SHA-256) trên chứng từ ký số, `trangThaiLienThong` (CLS/Đơn thuốc), `ngayTra` cho phiếu mượn (`UC-EMR-33`), `tblThongBao` + `thoiGianQuaHan`/`daGuiThongBaoQuaHan` + unique index chống phát trùng cảnh báo quá hạn, dọn 2 tham số dư cũ (giữ đúng 26 dòng `tblThamSo`), và seed 1 mẫu sự kiện `LOI` cho `UC-SYS-12`.
- `V6__chuan_hoa_du_lieu_mau_uat.sql`: Chuẩn hóa dữ liệu mẫu theo kết quả UAT.
- `V7__repair_verified_uat_seed_integrity.sql`: Hiệu chỉnh giờ vào, trạng thái sự kiện HR mẫu và hash chứng từ.
- `V8__hoan_thien_muon_ho_so_va_trang_thai_tich_hop.sql`: Thêm trường phục vụ phiếu mượn và bàn giao BIL/APT/SCH trên các bảng hiện có.

---

## 4. Bảo mật, Phân quyền & Nhật ký Audit

- **Spring Security Deny-by-default:** Chỉ mở công khai `/api/sys/dang-nhap`, `/api/sys/quen-mat-khau`, `/api/sys/lay-lai-mat-khau`, `/api/actuator/health` (và `/swagger-ui/**`, `/v3/api-docs/**` chỉ khi `demo` bật cờ Swagger; profile `prod` tự động tắt và trả `401`).
- **Cookie & CSRF:** Phiên đăng nhập lưu trong bảng `tblPhienDangNhap`, gửi cookie `SMARTHMS_SESSION` (`HttpOnly`, `SameSite=Strict`, `Secure=false` khi demo HTTP local / `Secure=true` ở profile `prod`), kết hợp CSRF Double-Submit (`XSRF-TOKEN` / `X-XSRF-TOKEN`) và gia hạn phiên trượt nguyên tử (`@Modifying` `giaHanPhien`).
- **Mật khẩu & Khóa tài khoản:** BCrypt, khóa tạm sau 5 lần đăng nhập sai liên tiếp, thu hồi phiên tức thời khi khóa tài khoản (`UC-SYS-11`) hoặc đồng bộ nghỉ việc/đình chỉ từ HR.
- **RBAC + Data Scope (`R / K / V / V4 / T` + `PQ-04`):** Kiểm tra tại tầng `service` qua `KiemTraQuyenService` (ngăn IDOR và chặn tuyệt đối `ROLE_QTHT` truy cập dữ liệu EMR/HR ngay cả khi bị gán kèm vai trò khác); tách riêng **4 API tra cứu chuyên biệt** (`DEV-007`) để tránh cấp thừa quyền quản trị.
- **Nhật ký bất biến (`tblNhatKy`):** Chỉ thêm mới (append-only), ghi thành công cùng transaction hoặc ghi `TU_CHOI`/`LOI` qua `REQUIRES_NEW` để không mất dấu vết khi rollback.
- **Optimistic Locking & Validation:** Kiểm tra `@Version` (`phienBan`) trả `409 Conflict` khi xung đột; `GlobalExceptionHandler` chuẩn hóa `400/401/403/404/409` tiếng Việt (kể cả `HttpMessageNotReadableException`), không lộ stack trace.

---

## 5. Tích hợp Mô phỏng (`TD-ISS-05`) & Giới hạn Triển khai

- **Tích hợp mô phỏng trong đồ án:** Gợi ý ICD-10 tất định (`UC-EMR-36`, bác sĩ tự xác nhận), `LIS/PACS`, `Đơn thuốc QG`, `BHYT/VNeID`, chữ ký điện tử re-auth + SHA-256, hàng đợi nhập viện `ADM` tối thiểu (`NOI-EMR-ADM-01`), tồn kho `PHA` fallback `"Chưa rõ tồn"`, và OTP `UC-SYS-03` (ẩn preview ở `prod`).
- **Giới hạn hạ tầng:** Baseline đóng gói cho môi trường chạy demo/UAT qua Docker Compose 3 service trên máy cá nhân; không bao gồm Kubernetes, Redis, Kafka, HA cluster, TLS reverse-proxy hay tích hợp thiết bị/CA thật của bệnh viện (xem thêm `docs/agent/OPEN_ISSUES.md` & `docs/KNOWN_ISSUES.md`).
