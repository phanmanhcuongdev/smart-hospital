# REMEDIATION_STATUS — Trạng thái Triển khai Khắc phục SmartHMS V2

**Cập nhật lần cuối:** 2026-12-09 (Hoàn tất toàn bộ P0, P1, P2, kiểm thử hồi quy Backend/E2E và nâng cấp stack Docker `smarthms_v2`)  
**Trạng thái tổng thể:** **Hoàn thành khắc phục `21/21` finding (`VERIFIED_FIXED`)** — Sẵn sàng bàn giao để đội dự án tổ chức Review độc lập & UAT thủ công.

---

## 1. Tiến độ theo Nhóm Ưu tiên

| Nhóm | Finding mục tiêu | Trạng thái | Tóm tắt tiến độ |
|---|---|---|---|
| **Hồ sơ Remediation & Phân tích** | Khởi tạo kế hoạch | `DONE` | Đã đối chiếu đủ 5 tài liệu review, 4 tài liệu chuẩn và mã nguồn thực tế; hoàn tất `REMEDIATION_PLAN.md`, `REMEDIATION_STATUS.md`, `REMEDIATION_MATRIX.md`. |
| **P0 — Bảo mật & Toàn vẹn** | `RV-006, RV-008, RV-009, RV-004, RV-014` | `DONE` | Đã vá IDOR lịch sử khám bệnh, chặn ghi trên bệnh án `DA_KHOA`, CCHN chẩn đoán, kết thúc lượt chỉ `SO_BO`, ẩn OTP/Swagger/cookie `Secure` ở `prod`, `REQUIRES_NEW` sự kiện HR→SYS & audit, lookup khẩn cấp/mượn `UC-EMR-33/34`, phân rã `ADM` nhập viện & guard `PQ-04`. |
| **P1 — Hoàn thiện Chức năng Chính** | `RV-002, RV-003, RV-001, RV-005, RV-007` | `DONE` | Bổ sung API tra cứu chuyên biệt `/api/emr/bac-si`, `/api/sys/yeu-cau-quyen/nhan-su` (`TD-ISS-03`), dựng đầy đủ UI cho `UC-EMR-22, 27, 28`, luồng phụ EMR (`VANG`, nhập lại sinh hiệu, `lichSuTruoc`, nhiều thuốc/đơn, `KHONG_LAM`, trả lại bệnh án, giao ca nhiều BN), phát hiện quá hạn `30p`/`10p` theo `Clock` + `tblThongBao`, SHA-256 hash & nhánh lỗi/fallback cho CLS/Đơn thuốc QG. |
| **P2 — Hoàn thiện Còn lại** | `RV-010..RV-021` | `DONE` | Bảo toàn `diaChi` & chặn đổi khoa trái quy trình điều chuyển; khóa thu hồi QĐ `DA_AP_DUNG` + V4; chuẩn hóa AI ICD-10 thang `0..1` + ngưỡng DB; bổ sung CSS `.modal-overlay`/`.tabs`/`.data-table`; kiểm tra `phienBan` (`409`); phân tầng autocomplete `minChars=2`; cập nhật `LoginPage`, Swagger URL, Flyway `V5` & `DESIGN_DEVIATIONS.md` (`DEV-007..010`). |
| **Kiểm thử Hồi quy Backend (Testcontainers)** | Mục 5 yêu cầu remediation | `DONE` | `.\mvnw.cmd test` → **`17/17` PASSED** (`0` failed, `0` skipped) với PostgreSQL 17 thật + Flyway `V1..V5`. |
| **Playwright E2E Nghiệp vụ Đa vai trò** | Mục 5 yêu cầu remediation | `DONE` | `npx playwright test --workers=1` trên stack cô lập `smarthms_e2e` (`18080`) → **`11/11` PASSED** (`26.5s`, `0` failed), sau đó đã gỡ sạch `smarthms_e2e`. |
| **Build & Verify Docker Compose Chính** | Mục 7 điều kiện hoàn thành | `DONE` | `docker compose up -d --build` (không `-v`) tại `127.0.0.1:8080` → `3/3` container `healthy`, Flyway `V1..V5` thành công, `122` bảng nghiệp vụ (`123` tính cả `flyway_schema_history`), HTTP `200` cho Health/Swagger/OpenAPI. |

## 2. Thống kê Finding Hiện tại (`21` Finding)

| Trạng thái | Số lượng | Danh sách mã |
|---|---:|---|
| `OPEN` | 0 | — |
| `IN_PROGRESS` | 0 | — |
| `FIXED_PENDING_VERIFICATION` | 0 | — |
| `VERIFIED_FIXED` | 21 | `RV-001` .. `RV-021` |
| `DEFERRED` | 0 | — |
| `BLOCKED` | 0 | — |

## 3. Bằng chứng Kiểm chứng Cuối cùng & Lưu ý Bàn giao
1. **Backend Integration & Regression (`PostgreSQL 17.2-alpine` + Flyway `V1..V5`):**
   - `.\mvnw.cmd test`: `Tests run: 17, Failures: 0, Errors: 0, Skipped: 0`.
   - Gồm `11` test gốc (`FoundationSmokeTest` 1, `SysModuleIntegrationTest` 3, `HrModuleIntegrationTest` 3, `EmrModuleIntegrationTest` 3, `CrossModuleAndRiskTest` 1) không suy yếu assertion + `ProdProfileSecurityTest` (`1`) + `RemediationRegressionTest` (`5`).
2. **Frontend Build & Playwright E2E:**
   - `npm run build` (`tsc -b && vite build`): exit `0`, bundle JS `521.61 kB`.
   - `npx playwright test --workers=1` (`m2-sys`, `m3-hr`, `m4-emr`, `remediation-e2e`): **`11 passed` (`26.5s`)** trên `http://127.0.0.1:18080`.
3. **Docker Compose Demo Stack (`smarthms_v2`):**
   - `smarthms_v2-postgres-1`, `smarthms_v2-backend-1`, `smarthms_v2-frontend-1`: toàn bộ `healthy` (dữ liệu demo giữ nguyên, không dùng `down -v`).
   - `GET http://127.0.0.1:8080/api/actuator/health` → `200 UP`
   - `GET http://127.0.0.1:8080/swagger-ui/index.html` → `200`
   - `GET http://127.0.0.1:8080/v3/api-docs` → `200` (`132,289` bytes)
4. **Tính nguyên vẹn tài liệu gốc & kiểm định:**
   - Thư mục `docs/review/` và các migration `V1`–`V4` giữ nguyên không chỉnh sửa.
   - Kết quả trên là kết quả khắc phục và tự kiểm thử sau sửa lỗi; **không** thay thế vòng review độc lập tiếp theo hay UAT thủ công của thành viên nhóm.
