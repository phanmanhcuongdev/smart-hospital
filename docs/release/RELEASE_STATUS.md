# RELEASE_STATUS — Cổng Kiểm định Phát hành SmartHMS V2

> Hồ sơ lịch sử theo đợt. Kết quả nghiệm thu mới nhất xem tại [Trạng thái triển khai](../agent/IMPLEMENTATION_STATUS.md#1-tổng-quan-tiến-độ-hiện-tại).

**Phiên bản chuẩn bị phát hành:** SmartHMS V2 (`71` UC: `36` EMR + `19` HR + `16` SYS)  
**Nhánh phát hành:** `main` (`origin`: `git@github-acc1:phanmanhcuongdev/smart-hospital.git`)  
**Trạng thái bàn giao:** **`READY FOR TEAM UAT`**

---

## 1. Tiến độ Cổng Kiểm định Release (`DONE`)

| Hạng mục | Trạng thái | Bằng chứng Thực tế Quan sát được |
|---|---|---|
| 1. Rà soát chuẩn kỹ thuật [PRODUCT_STANDARDS.md](../PRODUCT_STANDARDS.md) & cleanup | `DONE` | Quét toàn bộ `backend/src`, `frontend/src`, `frontend/e2e`: `0` `TODO/FIXME`, `0` `System.out`, `0` `console.log`, `0` đường dẫn máy cá nhân trong source, `0` comment thừa trường thứ 3, `0` image tag `latest`; đã xóa `1` unused import (`ToChucGiayPhepHrController.java`) và bổ sung comment 2 trường cho `CanLamSangDonThuocService`, `QuyetDinhDieuChuyenService.afterCommit`, `StateViews.tsx`, `ConfirmModal.tsx`, `SearchableAutocomplete.tsx`, `AppShell.tsx`, `LoginPage.tsx`. |
| 2. Kiểm tra dữ liệu mẫu (`PostgreSQL 17`) | `DONE` | `123` bảng (`122` nghiệp vụ + `flyway_schema_history`), `0` tên placeholder (`200` NB, `60` NV), `11` lượt khám ngày demo (`Asia/Ho_Chi_Minh`), phân bố GPHN `12` (>90d) / `3` (<=90d) / `25` (hết hạn cũ) / `4` (`CHO_XAC_MINH`) / `6` (`THU_HOI`), `10/10` tài khoản trong [DEMO_ACCOUNTS.md](../DEMO_ACCOUNTS.md) đăng nhập `200 OK`. |
| 3. Đồng bộ & hoàn thiện tài liệu bàn giao | `DONE` | Đã cập nhật `README.md`, `docs/ARCHITECTURE.md`, `docs/DEMO_ACCOUNTS.md`, `docs/TESTING.md`, `docs/USE_CASE_MATRIX.md`, `docs/KNOWN_ISSUES.md`, `docs/agent/IMPLEMENTATION_STATUS.md`, `docs/DESIGN_DEVIATIONS.md`; tạo `docs/TEAM_HANDOVER.md` và `docs/release/ENGINEERING_COMPLIANCE.md`; giữ nguyên tài liệu lịch sử & kết quả UAT để trống trong [TEAM_UAT_CHECKLIST.md](../regression-review/TEAM_UAT_CHECKLIST.md). |
| 4. Backend & Frontend Build sau cleanup cuối | `DONE` | `.\mvnw.cmd test` → **`Tests run: 18, Failures: 0, Errors: 0, Skipped: 0`** (`01:26 min`, PostgreSQL 17.2 Testcontainers + Flyway `V1..V5`); `npm run build` → **Exit `0`** (`2.09s`, `1633 modules`). |
| 5. Clean Docker Deployment (từ bản xuất sạch `261` file) | `DONE` | Chạy `docker compose up -d --build` từ thư mục xuất sạch độc lập (không `node_modules`, không `target`, không `dist`, không `.env`, không volume cũ) trên `smarthms_cleanrel:38080` → `3/3` Healthy, Flyway `V1..V5:true`, `123` base tables, `/` (`200`), `/api/actuator/health` (`200`), `/api/actuator/env` (`401`), `/swagger-ui/index.html` (`200`), `/v3/api-docs` (`200`), `10/10` tài khoản demo login `200`, `0` dòng `ERROR` backend log. |
| 6. Persistence & Playwright E2E trên bản sạch | `DONE` | Tạo lượt khám `LK-7D8B64D5` → `docker compose down` → `docker compose up -d --build` → xác nhận bản ghi tồn tại trong DB (`1`) & API (`GET /api/emr/luot-kham/{id}` = `True`), `COUNTS` giữ nguyên (`200, 60, 26`, `301` lượt), Flyway không chạy lại (`installed_rank 0..5`); chạy `npx playwright test --workers=1` trên `:38080` → **`11 passed (27.3s)`**, `0` failed. Đã dọn riêng `smarthms_cleanrel`, bảo toàn volume demo `smarthms_v2`. |
| 7. Chuẩn bị & Phát hành GitHub (`main`) | `DONE` | Đã kiểm tra `git status -uall`, `git diff --check`, loại bỏ `tsconfig.tsbuildinfo` vào `.gitignore`, không có secret/artifact thừa; sẵn sàng commit `feat: release SmartHMS V2 for team UAT` và push `origin/main`. |

---

## 2. Giới hạn Còn tồn tại & Trạng thái Nghiệm thu

- `71/71` UC đã triển khai và tự kiểm thử tự động thành công; đợt hậu kiểm độc lập trước Final Targeted Fix đã xác minh `69/71` UC, `2` UC (`UC-EMR-12`, `UC-EMR-26`) được vá ở đợt Final Targeted Fix vừa qua sẽ được thành viên nhóm xác minh trực tiếp trong UAT.
- Toàn bộ `22` kịch bản trong [TEAM_UAT_CHECKLIST.md](../regression-review/TEAM_UAT_CHECKLIST.md) giữ nguyên trạng thái chưa thực hiện (`Chờ thành viên nhóm review/UAT`).
- Các tích hợp ngoài mô phỏng (`TD-ISS-05`) và giới hạn 7 phân hệ ngoài phạm vi được ghi rõ tại [KNOWN_ISSUES.md](../KNOWN_ISSUES.md).
