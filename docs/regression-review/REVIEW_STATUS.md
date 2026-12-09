# REVIEW_STATUS — Checkpoint Hậu kiểm Độc lập SmartHMS V2

**Cập nhật lần cuối:** Hoàn tất toàn bộ `6` tài liệu hậu kiểm tại `docs/regression-review/`  
**Kết luận cuối cùng:** **`READY FOR TEAM UAT WITH KNOWN ISSUES`**  
**Nguyên tắc:** REVIEW ONLY — không sửa mã nguồn, migration, test suite hay tài liệu review/remediation cũ.

---

## 1. Tiến độ Theo Nhóm Công việc

| Nhóm việc | Trạng thái | Tóm tắt kết quả |
|---|---|---|
| 1. Đọc tài liệu tham chiếu & Flyway V5 | `DONE` | Đối chiếu đầy đủ `21` finding, `44` UC, `DEV-007..010`, `V5__remediation_schema_and_data.sql`. |
| 2. Kiểm tra mã nguồn Backend & Bảo mật (`common`, `SYS`, `HR`, `EMR`) | `DONE` | `20/21` finding sửa đúng nguyên nhân gốc; phát hiện `NRV-001` (`capNhatTienDoCls` chưa chặn `DA_KHOA`), `NRV-002` (`lapGiaoCa` không check khoa của `luotKhamId`), `NRV-003` (`HttpMessageNotReadableException` → `500`), `NRV-004` (điểm biên nhẹ). |
| 3. Kiểm tra mã nguồn Frontend (`EMR`, `HR`, `SYS`, `common`) | `DONE` | Xác nhận CSS (`RV-011`), `SearchableAutocomplete` `minChars=0/2` (`RV-015`), 5 page EMR đủ nghiệp vụ cho `UC-EMR-01..36` kể cả `UC-EMR-22, 27, 28`, ghi nhận `NRV-004` tại `EncounterDetailPage:1686`. |
| 4. Kiểm tra chất lượng test & chạy lại `mvnw test`, `npm run build`, Playwright | `DONE` | `.\mvnw.cmd test` (`17/17 PASS`), `npm run build` (`exit 0`), `npx playwright test --workers=1` trên `smarthms_regrev:28080` (`11/11 PASS`). Ghi nhận `NRV-005`. |
| 5. Kiểm tra trình duyệt thật & HTTP/DB probes độc lập | `DONE` | Hoàn tất Probes A/B/C1/C2/D, kiểm tra SQL `smarthms` (`123` bảng = `122` + `flyway_schema_history`, `V1..V5`, `tblThamSo=26`, `LOI=1`, `tblThuoc=209`) và live Chromium QA đa vai trò (`lt01`, `bs01`, `qlns01`) không có console/500/unexpected-403; dọn sạch stack cô lập `smarthms_regrev`. |
| 6. Tổng hợp `6` tài liệu `docs/regression-review/*` & `TEAM_UAT_CHECKLIST.md` | `DONE` | Đã hoàn thiện `REGRESSION_REPORT.md`, `FINDING_VERIFICATION_MATRIX.md`, `UC_VERIFICATION_MATRIX.md`, `NEW_FINDINGS.md`, `REVIEW_STATUS.md`, `TEAM_UAT_CHECKLIST.md` (để trống cho thành viên UAT tự điền). |

---

## 2. Danh sách Tài liệu Đầu ra tại `docs/regression-review/`

1. [REGRESSION_REPORT.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/REGRESSION_REPORT.md) — Báo cáo tổng hợp hậu kiểm (`READY FOR TEAM UAT WITH KNOWN ISSUES`).
2. [FINDING_VERIFICATION_MATRIX.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/FINDING_VERIFICATION_MATRIX.md) — Ma trận xác minh `RV-001`..`RV-021` (`20 VERIFIED_FIXED`, `1 PARTIALLY_FIXED`, `0 NOT_FIXED`).
3. [UC_VERIFICATION_MATRIX.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/UC_VERIFICATION_MATRIX.md) — Ma trận `71` UC (`69 FULLY_IMPLEMENTED`, `2 PARTIALLY_IMPLEMENTED`, `0 NOT_IMPLEMENTED`, `0 UNVERIFIED`).
4. [NEW_FINDINGS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/NEW_FINDINGS.md) — `5` lỗi/tồn tại mới phát hiện (`2 MEDIUM`: `NRV-001`, `NRV-002`; `3 LOW`: `NRV-003`, `NRV-004`, `NRV-005`).
5. [TEAM_UAT_CHECKLIST.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/TEAM_UAT_CHECKLIST.md) — `22` kịch bản kiểm thử UAT độc lập (để trống kết quả cho thành viên nhóm).
6. [REVIEW_STATUS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/REVIEW_STATUS.md) — Checkpoint trạng thái hoàn tất.
