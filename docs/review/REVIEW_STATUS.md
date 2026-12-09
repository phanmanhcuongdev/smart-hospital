# REVIEW_STATUS — Trạng thái Hoàn thành Kiểm định Độc lập SmartHMS V2

**Chế độ làm việc:** REVIEW ONLY (giữ nguyên toàn bộ source code, migration, seed, test hiện tại, tài liệu thiết kế gốc, `USE_CASE_MATRIX.md`, `IMPLEMENTATION_STATUS.md`; chỉ tạo/cập nhật tài liệu trong `docs/review/`).

**Trạng thái hiện tại:** **ĐÃ HOÀN TẤT REVIEW ĐỘC LẬP — SẴN SÀNG CHUYỂN GIAO SỬA LỖI**  
**Kết luận bàn giao:** **`NOT READY — FIX REQUIRED`**

---

## 1. Phạm vi Đã Review (Hoàn tất 7/7 nhóm)
- **Nhóm 1 — Tài liệu chuẩn, phạm vi 71 UC & đối chiếu sai khác:** Hoàn tất.
- **Nhóm 2 — Dữ liệu PostgreSQL 17, Flyway V1–V4, Docker Compose & Triển khai:** Hoàn tất (`3/3` service `healthy` trên `127.0.0.1:8080`, `122` bảng, `270` FK, Flyway `4`).
- **Nhóm 3 — Kiến trúc, Bảo mật, `common` & Module `SYS` (`16` UC):** Hoàn tất.
- **Nhóm 4 — Module `HR` (`19` UC + `NOI-HR-SYS-01` + `NOI-HR-EMR-01`):** Hoàn tất.
- **Nhóm 5 — Module `EMR` (`36` UC + phụ thuộc `PAT/PHA/BIL/ADM` + adapter mô phỏng):** Hoàn tất.
- **Nhóm 6 — Kiểm toán Chất lượng Test (`11` backend tests + `7` Playwright E2E) & Kiểm tra Thực tế (Trình duyệt + HTTP Probes):** Hoàn tất.
- **Nhóm 7 — Tổng hợp 5 Tài liệu Bàn giao Kết quả Review (`docs/review/`):** Hoàn tất.

## 2. Phạm vi Chưa Xác minh Hết / Ngoài Phạm vi Review
- Không khảo sát lại toàn bộ `561` file V2 ngoài phạm vi `REQUIRED` / `ON_DEMAND` đã chốt trong `DOCUMENT_SCOPE.md`.
- Không dựng container `prod` thứ hai để giữ nguyên stack demo; lỗi `demo-otp-preview` trong `application-prod.yml` (`RV-008`) được xác minh trực tiếp qua mã nguồn và cấu hình.
- Các form phụ chưa có Playwright submit test được kiểm chứng qua mã nguồn TSX + Java + probe API/browser trọng điểm (`lt01`, `bs01`, `bs02`, `qlns01`).

## 3. Finding Đã Xác nhận (`21` finding)
- **CRITICAL (`0`):** Không có.
- **HIGH (`8`):** `RV-001` (thiếu UI `UC-EMR-22, 27, 28`), `RV-002` (`lt01`/`bs02`/`dd01` dính `403` khi mở lượt khám `UC-EMR-02`), `RV-003` (`bs01` dính `403` khi đề nghị quyền nhạy cảm `UC-SYS-09`), `RV-004` (`UC-EMR-33, 34` không tìm được hồ sơ ngoài phạm vi trên UI), `RV-005` (thiếu nhiều luồng phụ/ngoại lệ EMR & thiếu auto `QUA_HAN` cho `EMR-15, 25`), `RV-006` (lọt `lichSuTruoc` IDOR + không chặn ghi khi `BenhAn == DA_KHOA` + bỏ qua `CCHN` ở `ghiChanDoan`), `RV-007` (thiếu SHA-256 hash nội dung ký & thiếu nhánh `Thất bại` adapter mô phỏng `TD-ISS-05`), `RV-008` (`application-prod.yml` chưa tắt `demo-otp-preview`).
- **MEDIUM (`7`):** `RV-009` (`xuLySuKienTuDong` không cách ly `REQUIRES_NEW`), `RV-010` (`UC-HR-03` xóa trắng `diaChi` trên UI & cho đổi khoa bỏ qua `DIEU_CHUYEN`), `RV-011` (`index.css` thiếu style modal/tab/table ở EMR & 2 trang HR), `RV-012` (`UC-HR-16` thu hồi `DA_AP_DUNG` không hoàn tác nhân sự/tài khoản & thiếu `V4`), `RV-013` (`UC-EMR-36` lệch thang điểm `0..1` vs `0..100` & fallback 3 ICD đầu bảng), `RV-014` (5 điểm phòng thủ: `PQ-04`, giới hạn `tblThamSo`, `ganVaiTro`, `danhSachTatCaGiayPhep`, `chiDinhNhapVien` bỏ qua `ADM`), `RV-015` (autocomplete từ 0 ký tự/20 dòng + URL Swagger sai trong `README.md:23`).
- **LOW (`4`):** `RV-016` .. `RV-019`.
- **INFO (`2`):** `RV-020` .. `RV-021`.

## 4. Kết quả Kiểm thử & Xác minh Đã Chạy
- **Backend (`.\mvnw.cmd test` tại `backend/`):** `Tests run: 11, Failures: 0, Errors: 0, Skipped: 0` (`01:05 min`, `BUILD SUCCESS`, PostgreSQL 17.2 Testcontainers + Flyway V1–V4).
- **Playwright E2E (`npx playwright test --reporter=list` tại `frontend/`):** `7 passed (5.4s)` (chỉ kiểm tra điều hướng/hiển thị, 0 test submit form).
- **Trình duyệt thật & HTTP Probes (`http://127.0.0.1:8080`):** Xác nhận thực tế `lt01` (`403` `EMR-01` & `HR-01`), `bs01` (`403` `SYS-05`, thiếu CSS modal/tab, `0.75%..0.79%` ICD-10, thiếu `EMR-22/27/28`), `bs02` (`16` lượt phạm vi `R`, không tìm thấy ca ngoài khoa cho `EMR-34`), `qlns01` (sửa `NV0001` trống ô `Địa chỉ`), `/api/swagger-ui/index.html` → `401` vs `/v3/api-docs` → `200`.

## 5. Bộ Tài liệu Review Đã Hoàn thành (`docs/review/`)
1. [REVIEW_REPORT.md](file:///D:/QLDAPM/SmartHMS_V2/docs/review/REVIEW_REPORT.md) — Báo cáo tổng hợp & kết luận bàn giao.
2. [REVIEW_FINDINGS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/review/REVIEW_FINDINGS.md) — Chi tiết `21` finding (`RV-001`..`RV-021`).
3. [UC_VERIFICATION_MATRIX.md](file:///D:/QLDAPM/SmartHMS_V2/docs/review/UC_VERIFICATION_MATRIX.md) — Ma trận đối chiếu độc lập toàn bộ `71` UC (`27 FULLY_IMPLEMENTED`, `44 PARTIALLY_IMPLEMENTED`, `0 NOT_IMPLEMENTED`, `0 UNVERIFIED`).
4. [TEST_COVERAGE_REVIEW.md](file:///D:/QLDAPM/SmartHMS_V2/docs/review/TEST_COVERAGE_REVIEW.md) — Đánh giá chi tiết `11` backend tests, `7` Playwright E2E và các kiểm chứng độc lập.
5. [REVIEW_STATUS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/review/REVIEW_STATUS.md) — Checkpoint tổng kết (tài liệu này).

## 6. Bước Tiếp theo Đề xuất cho PM
- Giao **Coding Agent** xử lý ưu tiên nhóm `HIGH` (`RV-001`..`RV-008`) cùng `RV-009`..`RV-013`, mở rộng test tự động thực thao tác ghi/negative cases, sau đó tiến hành kiểm thử lại trước khi mở UAT cho đội dự án.
