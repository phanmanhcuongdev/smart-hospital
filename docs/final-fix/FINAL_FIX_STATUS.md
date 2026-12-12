# FINAL_FIX_STATUS — Kết quả Đợt Sửa lỗi Tập trung Cuối Trước Bàn giao UAT (`NRV-001`..`NRV-005`)

> Hồ sơ lịch sử theo đợt. Kết quả nghiệm thu mới nhất xem tại [Trạng thái triển khai](../agent/IMPLEMENTATION_STATUS.md#1-tổng-quan-tiến-độ-hiện-tại).

**Ngày hoàn tất:** 2026-12-09  
**Trạng thái tổng thể:** **Đã khắc phục toàn bộ `NRV-001`..`NRV-005` và kiểm chứng hồi quy hoàn chỉnh**  
**Đánh giá sẵn sàng bàn giao cho nhóm kiểm thử:** **`READY FOR TEAM UAT`**

---

## 1. Trạng thái Từng Finding (`NRV-001`..`NRV-005`)

| Mã | Mức độ gốc | Trạng thái | Nguyên nhân gốc | File đã sửa | Kiểm chứng thực tế |
|---|---|---|---|---|---|
| `NRV-001` | `MEDIUM` | **`VERIFIED_FIXED`** | `CanLamSangDonThuocService.capNhatTienDoCls` thiếu kiểm tra `BenhAn == DA_KHOA` / `LuotKham == DA_HUY` và không kiểm tra state transition (cho phép chuyển ngược sau `HOAN_THANH` hoặc về `NHAP`). Ngoài ra `trinhKyBenhAn` / `duyetKhoaBenhAn` chưa chặn rõ trường hợp lượt khám `DA_HUY`. | [CanLamSangDonThuocService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java), [BenhAnHoSoBaoMatService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/BenhAnHoSoBaoMatService.java) | `RemediationRegressionTest` (`rv006` + `nrv001To005...`): luồng tiến tới hợp lệ `DA_GUI -> DA_NHAN -> DANG_THUC_HIEN` trả `200`, chuyển ngược/sau `HOAN_THANH`/sau `DA_KHOA` đều trả `400`. Probe B trên `28080`: `200 -> 200 -> 400 (backward) -> 400 (DA_KHOA)`. |
| `NRV-002` | `MEDIUM` | **`VERIFIED_FIXED`** | `NoiTruDieuTriService.lapGiaoCa` chỉ kiểm tra quyền `EMR-26` trên `yeuCau.khoaPhongId()` mà không xác thực từng `dong.luotKhamId()` có thuộc `khoaPhong` đó; `NursingShiftPage` chưa lọc danh sách autocomplete theo khoa giao ca. | [NoiTruDieuTriService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/NoiTruDieuTriService.java), [NursingShiftPage.tsx](file:///D:/QLDAPM/SmartHMS_V2/frontend/src/modules/emr/NursingShiftPage.tsx) | `RemediationRegressionTest` + Probe C2: gửi `1` dòng KKB + `1` dòng ngoài khoa -> trả **`403`**, ghi audit `TU_CHOI`, toàn bộ transaction rollback (`tblBienBanGiaoCa` & `tblDongGiaoCa` không phát sinh dòng rác). Trên trình duyệt thật (`dd01` `28080`), ô gợi ý chỉ trả lượt khám `Khoa Khám bệnh`. |
| `NRV-003` | `LOW` | **`VERIFIED_FIXED`** | `GlobalExceptionHandler` thiếu handler cho `HttpMessageNotReadableException` / `MethodArgumentTypeMismatchException` / `MissingServletRequestParameterException` và một số cờ boolean trong `EmrYeuCauDto` dùng kiểu nguyên thủy `boolean`. | [GlobalExceptionHandler.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/common/api/GlobalExceptionHandler.java), [EmrYeuCauDto.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/api/dto/EmrYeuCauDto.java), [CanLamSangDonThuocService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java), [NoiTruDieuTriService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/NoiTruDieuTriService.java), [BenhAnHoSoBaoMatService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/BenhAnHoSoBaoMatService.java) | `RemediationRegressionTest` + Probe C1: thiếu `canHoiLai` mặc định `false` (`200`); sai enum / sai kiểu boolean / thiếu `@NotNull Boolean pheDuyet` trả **`HTTP 400`** thông báo tiếng Việt, không HTTP `500`, không lộ stacktrace/class nội bộ. |
| `NRV-004` | `LOW` | **`VERIFIED_FIXED`** | 1) `tiepNhanNhapVienMoPhong` thiếu `kiemTraHoSoMoDeGhi(lk)`.<br>2) `GiayChuyenTuyenPhanHoi` thiếu `nguoiLapId` nên nút duyệt V4 hiện cả cho người lập.<br>3) `ThuocTraCuuPhanHoi.tonKhoKhaDung` dùng `int` nên `"Chưa rõ tồn"` hiển thị nhầm `Tồn: 0`.<br>4) Nút icon bút chì HR và `.topbar` trên viewport hẹp bị hit-box nhỏ/bóp méo. | [NoiTruDieuTriService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/NoiTruDieuTriService.java), [EmrPhanHoiDto.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/api/dto/EmrPhanHoiDto.java), [EmrTraCuuNenTangService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/EmrTraCuuNenTangService.java), [CanLamSangDonThuocService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java), [BenhAnHoSoBaoMatService.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/main/java/vn/edu/ptit/smarthms/emr/service/BenhAnHoSoBaoMatService.java), [emrTypes.ts](file:///D:/QLDAPM/SmartHMS_V2/frontend/src/modules/emr/emrTypes.ts), [EncounterDetailPage.tsx](file:///D:/QLDAPM/SmartHMS_V2/frontend/src/modules/emr/EncounterDetailPage.tsx), [EmployeeListPage.tsx](file:///D:/QLDAPM/SmartHMS_V2/frontend/src/modules/hr/EmployeeListPage.tsx), [index.css](file:///D:/QLDAPM/SmartHMS_V2/frontend/src/index.css) | JUnit `rv006` chặn tiếp nhận `ADM` khi `DA_KHOA` (`400`), `nrv001To005...` xác nhận tách biệt `ton == 0` (`Hết tồn kho dự kiến`, vẫn kê ngoại trú theo `UC-EMR-16`) vs `ton == null` (`Chưa rõ tồn`, `NOI-PHA-EMR-01`). Playwright E2E + Browser QA tại `800x700` xác nhận click chuột mở modal `"Sửa"` và `"Đăng xuất"` mượt, `bs01` tự lập `GCT` không thấy nút `Duyệt V4 / Từ chối`. |
| `NRV-005` | `LOW` | **`VERIFIED_FIXED`** | Bộ test thiếu các ca âm bản chỉ ra trong hậu kiểm (`DA_AP_DUNG` `/thu-hoi`, `y-lenh` và `tien-do` sau `DA_KHOA`, giao ca ngoài khoa, payload lỗi trả `400`) và `README.md:74` ghi nhầm `DEV-001..006`. | [RemediationRegressionTest.java](file:///D:/QLDAPM/SmartHMS_V2/backend/src/test/java/vn/edu/ptit/smarthms/remediation/RemediationRegressionTest.java), [remediation-e2e.spec.ts](file:///D:/QLDAPM/SmartHMS_V2/frontend/e2e/remediation-e2e.spec.ts), [README.md](file:///D:/QLDAPM/SmartHMS_V2/README.md) | `.\mvnw.cmd test`: **`18/18` PASSED**; `npm run build`: **Exit 0**; Playwright E2E trên `28080`: **`11/11` PASSED** (`29.7s`). |

---

## 2. Kết quả Kiểm thử Hồi quy & Trình duyệt Thật

1. **Backend Integration & Regression (`PostgreSQL 17.2-alpine` + Flyway `V1..V5`):**
   - Lệnh: `.\mvnw.cmd test`
   - Kết quả: **`Tests run: 18, Failures: 0, Errors: 0, Skipped: 0`** (`BUILD SUCCESS`, `01:31 min`).
2. **Frontend Production Build:**
   - Lệnh: `npm run build` (`tsc -b && vite build`)
   - Kết quả: **Exit `0`** (`2.19s`, `1633 modules`).
3. **Playwright E2E (`http://127.0.0.1:28080`, stack cô lập `smarthms_finalcheck`):**
   - Lệnh: `npx playwright test --workers=1`
   - Kết quả: **`11 passed (29.7s)`**, `0` failed (`m2-sys` 2, `m3-hr` 2, `m4-emr` 3, `remediation-e2e` 4 — bao gồm `UC-EMR-28` ẩn nút V4 với người lập và `EmployeeListPage` + `Đăng xuất` tại `800×700`).
4. **Kiểm tra Trình duyệt thật (`browser` subagent trên `28080`):**
   - Xác minh trực tiếp `qlns01` (`800×700` mở modal `"Sửa"` & `"Đăng xuất"`), `dd01` (giao ca chỉ gợi ý `Khoa Khám bệnh`), `bs01` (`Tramadol Stada` hiển thị `Tồn: 0 · Hết tồn kho dự kiến`; `UC-EMR-28` ẩn nút `Duyệt V4 / Từ chối` của người lập `bs01`), `ktv01` (hàng đợi CLS 114 bản ghi, `0` lỗi console/500/403).
5. **Tài liệu & Tính nguyên vẹn báo cáo cũ:**
   - Giữ nguyên toàn bộ `docs/review/`, `docs/remediation/`, `docs/regression-review/` (bao gồm kết quả UAT để trống trong [TEAM_UAT_CHECKLIST.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/TEAM_UAT_CHECKLIST.md)) và các migration `V1`–`V5`.
   - Đã cập nhật [USE_CASE_MATRIX.md](file:///D:/QLDAPM/SmartHMS_V2/docs/USE_CASE_MATRIX.md), [IMPLEMENTATION_STATUS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/IMPLEMENTATION_STATUS.md), [TESTING.md](file:///D:/QLDAPM/SmartHMS_V2/docs/TESTING.md), [KNOWN_ISSUES.md](file:///D:/QLDAPM/SmartHMS_V2/docs/KNOWN_ISSUES.md).

## 3. Hạng mục Còn lại / Checkpoint Bàn giao
- Không còn lỗi kỹ thuật hoặc blocker mở nào trong phạm vi `71` UC (`EMR` 36, `HR` 19, `SYS` 16).
- Stack demo chính `smarthms_v2` đã được rebuild bằng `docker compose up -d --build` (không `-v`), phục vụ `3/3` container `healthy` tại `http://127.0.0.1:8080` để thành viên nhóm thực hiện UAT độc lập theo [TEAM_UAT_CHECKLIST.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/TEAM_UAT_CHECKLIST.md).
