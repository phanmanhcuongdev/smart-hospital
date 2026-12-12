# IMPLEMENTATION_STATUS — Trạng thái Triển khai SmartHMS V2

Nguồn trạng thái chính để khôi phục ngữ cảnh cho các Coding Agent qua nhiều phiên làm việc (cập nhật ngay sau mỗi nhóm công việc có kết quả kiểm chứng được).

---

## 1. Tổng quan Tiến độ Hiện tại

| Hạng mục | Trạng thái hiện tại |
|---|---|
| **Milestone hiện tại** | **Hoàn thành Milestone 1–7 + Remediation (`RV-001..RV-021`) + Final Targeted Fix (`NRV-001..NRV-005`) + Final Engineering Compliance & Release** |
| **Milestone đã hoàn thành** | **Milestone 1–7**, **Remediation (`RV-001..RV-021`)**, **Final Targeted Fix (`NRV-001..NRV-005`)**, **Engineering Compliance & Release Gate** ([ENGINEERING_COMPLIANCE.md](../release/ENGINEERING_COMPLIANCE.md), [RELEASE_STATUS.md](../release/RELEASE_STATUS.md)) |
| **Nhóm công việc đang thực hiện** | Hoàn tất kiểm định clean Docker deployment, persistence, rà soát chuẩn kỹ thuật và bàn giao nhóm trên nhánh `main` |
| **Công việc tiếp theo** | Thành viên nhóm clone nhánh `main` và thực hiện **UAT độc lập theo `VI.1..VI.5`** tại [TEAM_UAT_CHECKLIST.md](../regression-review/TEAM_UAT_CHECKLIST.md) *(giữ nguyên trạng thái `Chờ thành viên nhóm review/UAT`)* |
| **Trạng thái Build** | `PASSED` *(Backend `.\mvnw.cmd test` **`18/18` tests PASS** gồm 11 test gốc + `ProdProfileSecurityTest` + 6 test `RemediationRegressionTest`; Frontend `tsc -b && vite build` PASS 0 lỗi)* |
| **Trạng thái Docker** | `RUNNING_HEALTHY` *(3 service `postgres`, `backend`, `frontend` chạy tại `http://127.0.0.1:8080`, đã rebuild bảo toàn volume demo, `/swagger-ui/index.html` = `200`, `/api/actuator/health` = `200 UP`)* |
| **Trạng thái Migration & Seed** | `VERIFIED` *(Flyway `V1`–`V5`: V1 122 bảng, V2 37.962 dòng seed, V3 `TU_CHOI` + `tblThamSo` + neo ngày `Asia/Ho_Chi_Minh`, V4 phạm vi `T` cho `EMR-34`, V5 schema SHA-256 / `tblThongBao` quá hạn / `ngayTra` / `trangThaiLienThong` / mẫu `LOI`)* |

---

## 2. Số lượng Use Case Theo Tiến độ (`71 / 71`)

Chi tiết từng UC xem [USE_CASE_MATRIX.md](file:///D:/QLDAPM/SmartHMS_V2/docs/USE_CASE_MATRIX.md).

| Module | Đã triển khai (`IMPLEMENTED`) | Đã kiểm thử (`PASSED`) | Tổng phạm vi |
|---|---:|---:|---:|
| **EMR** (`UC-EMR-01..36`) | 36 | 36 | 36 |
| **HR** (`UC-HR-01..19`) | 19 | 19 | 19 |
| **SYS** (`UC-SYS-01..13, 15, 16, 20`) | 16 | 16 | 16 |
| **Tổng cộng** | **71** | **71** | **71** |

---

## 3. Lỗi, Blocker & Điểm cần Xác minh

- **Blocker hiện tại (`BLOCKED`):** **0**
- **Các lỗi đã phát hiện và khắc phục ở Milestone 2–3:**
  - *(M2)* Sửa ánh xạ thực thể `QuyetDinhNhanSu`, tách `PhienXacThucService`, cấu hình `vnDateTimeProvider`, chuyển truy vấn lọc động sang `JpaSpecificationExecutor`, gia hạn phiên trượt nguyên tử bằng `@Modifying` `giaHanPhien`, sửa vòng lặp `RolePermissionPage.tsx`.
  - *(M3)* Sửa lỗi khóa ngoại `tblNhatKy_tblSuKienNhanSuId_fkey` khi `QuanTriTaiKhoanService.xuLySuKienNoiBo` gọi `REQUIRES_NEW` `ghiDocLap` với `SuKienNhanSu` vừa tạo chưa commit bằng `ghiThanhCongVoiSuKien` trong cùng transaction (và truyền `null` cho `suKien` ở nhánh catch `REQUIRES_NEW`).
- **Điểm mở chuyển tiếp:**
  - Toàn bộ `21/21` finding trong đợt rà soát đầu (`RV-001..RV-021`) đã được khắc phục và tự kiểm chứng (`VERIFIED_FIXED`) tại [REMEDIATION_MATRIX.md](file:///D:/QLDAPM/SmartHMS_V2/docs/remediation/REMEDIATION_MATRIX.md).
  - Bộ test tích hợp liên phân hệ (`NOI-HR-SYS-01`, `NOI-HR-EMR-01`, `NOI-SYS-EMR-01`, `NOI-EMR-ADM-01`, `NOI-PAT-EMR-01`, `NOI-PHA-EMR-01`) cùng kiểm thử hồi quy IDOR, `Clock` biên 10p/30p, `REQUIRES_NEW` và `prod` profile đều pass trong `.\mvnw.cmd test` (`17/17`).
  - Đợt hậu kiểm độc lập gần nhất xác nhận **`69/71` UC `FULLY_IMPLEMENTED`** và `20/21` finding `RV` đầu tiên `VERIFIED_FIXED`; `2` UC còn lại (`UC-EMR-12`, `UC-EMR-26`) cùng `NRV-001..NRV-005` đã được Coding Agent vá và tự kiểm chứng ở [FINAL_FIX_STATUS.md](../final-fix/FINAL_FIX_STATUS.md) (chưa qua vòng review độc lập thứ 3).
  - Hạng mục **UAT độc lập bởi thành viên nhóm** giữ nguyên trạng thái **`Chờ thành viên nhóm review/UAT`** theo [TEAM_UAT_CHECKLIST.md](../regression-review/TEAM_UAT_CHECKLIST.md).

---

## 4. Checkpoint Gần nhất

- **Thời điểm:** Hoàn thành Final Targeted Fix Before Team UAT (`2026-12-09`).
- **Kết quả kiểm chứng sau chỉnh sửa mã nguồn cuối:**
  - Backend: `.\mvnw.cmd test` → `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0` (`FoundationSmokeTest` 1, `SysModuleIntegrationTest` 3, `ProdProfileSecurityTest` 1, `HrModuleIntegrationTest` 3, `EmrModuleIntegrationTest` 3, `CrossModuleAndRiskTest` 1, `RemediationRegressionTest` 6).
  - Frontend: `npm run build` → `tsc -b && vite build` PASS (`0` lỗi TypeScript).
  - E2E trình duyệt thật: `npx playwright test --workers=1` (`m2-sys.spec.ts` + `m3-hr.spec.ts` + `m4-emr.spec.ts` + `remediation-e2e.spec.ts`) → **`11 passed` (`29.7s`, `0` failed)** trên stack cô lập (`http://127.0.0.1:28080`).
  - Trình duyệt thật (`browser` subagent trên `28080`) và HTTP probes: xác minh đầy đủ `NRV-001`..`NRV-004` (`0` console/500/unexpected-403).
  - Stack demo `smarthms_v2`: đã rebuild bảo toàn dữ liệu (`docker compose up -d --build`, `3/3` container healthy tại `http://127.0.0.1:8080`).
  - Giữ nguyên toàn bộ `docs/review/`, `docs/remediation/`, `docs/regression-review/` và migration `V1`–`V5`.

## 5. Cập nhật sau UAT Vinh — A2 và V6/V7 (`2026-12-12`)

- A2 có code cập nhật quyền theo chênh lệch; V6 gốc được lưu nguyên byte theo Vinh gửi vì dump UAT xác nhận version `6`, checksum `1979997091`. Migration hiệu chỉnh mới dùng V7.
- V7 sửa 10 UUID lượt khám V3 còn giờ tương lai; sửa trạng thái 7 sự kiện HR seed `CHO_GUI` không đồng nghĩa với đã đồng bộ; tính lại hash A9 cho UUID seed đã xác minh. Java và SQL thống nhất thứ tự dòng thuốc theo `ngayTao, id`.
- Trạng thái lượt này: A2 đã qua test tích hợp; V1–V7 qua trên DB sạch cô lập; V7 qua trên clone dump UAT sau V6 và restart Flyway. `EmrModuleIntegrationTest` kiểm tra fixture A1–A10 và Java/SQL hash A9.
- Clone UAT ghi nhận V6 checksum `1979997091`; V7 checksum `312629040`, chạy một lần và restart không chạy lại. Sau migration có 0/10 lượt seed V3 còn giờ tương lai và 7/7 sự kiện ở `CHO_GUI`. Snapshot 15 dòng có actor cho kết quả `0` dòng thay đổi/mất; A6 mới chỉ sửa seed có actor rỗng.
- **Giới hạn nghiệm thu:** không có bản sao DB V1–V5 có UAT trước V6, nên chưa đối chiếu toàn bộ ID và dữ liệu UAT trước/sau V6. V6 gốc giữ checksum nhưng còn DML tổng quát theo điều kiện thời gian; V7 bổ sung sửa A6 có allowlist UUID. Không thao tác volume DB đang dùng.
- Chi tiết test/lệnh: [A2_V6_STATUS.md](../regression-review/A2_V6_STATUS.md).

## 6. Implementation update after Prompt 2–7 (`2026-12-12`)

- Prompt 2–7 were implemented in code/docs in this working tree; Prompt 1 A2/V6/V7 remained intact. This turn did not run tests, build, Docker, database migration, HTTP probes or UAT. Do not interpret earlier PASS entries above as verification of these changes.
- Added V8 as additive DDL for loan lifecycle fields and BIL/APT/SCH handoff state/payload columns on existing tables. V1–V7 were not edited. V8 clean-start, upgrade-from-V7 and restart checks are pending.
- Primary code groups: HR effective-date application and HR-18 pending display; EMR primary diagnosis/vitals/doctor/duplicate encounter/patient lookup; HR contract/profile/security/date validation; EMR loan lifecycle and exact encounter access; BIL/APT and SCH pending handoff states.
- C1–C4 and seed acceptance steps are documented as pending in [PROMPT2_7_HANDOVER.md](../regression-review/PROMPT2_7_HANDOVER.md) and [TEAM_UAT_CHECKLIST.md](../regression-review/TEAM_UAT_CHECKLIST.md).
- **Current verification status:** `NOT_RUN` for Prompt 2–7. The prior clean V1–V7 and post-V6 V7 results remain historical evidence for the earlier A2/V6/V7 change only.
- Acceptance follow-up adds `POST /api/emr/chan-doan/{id}/huy` to realize the B2 replacement path (reason required, open encounter and authorized licensed clinician required, primary diagnoses only, row retained with `DA_HUY` and audit). This contract addition does not change schema; the integration test remains pending until its targeted rerun completes.

## 7. Targeted independent-test follow-up — C3, fixture isolation, X2 (`2026-12-12`)

- C3 UI approval messaging now uses the returned decision `trangThai`/`daApDung`; future-effective drafts show a pending-effective label and toast, while a same-day applied result reports application only. The response DTO does not prove delivery to SYS, so the UI no longer claims synchronization.
- Backend fixtures for `slice4CAnd4DInpatientVitalAlertRecordLockV4SupplementLoanEmergencyScopeTAndAudit` and `rv006ShouldEnforceHistoryScopeIdorLockedRecordWriteBlockLicenseAndClosingRules` select active patients without an open visit in the target department; `rv006` assigns a valid KKB physician for the encounter whose diagnosis it writes. Playwright receptionist/nurse flow uses separate patient IDs and filters the nurse actions to its own visit.
- UC-EMR-19 repeated completion uses a row lock and returns the saved completed encounter; BIL/APT remain single stable handoffs. Targeted verification completed: C3 headed UI confirmed pending-effective/revoked and same-day applied branches; both fixture tests passed; the X2 idempotency integration test passed; the targeted Playwright pair passed in sequence. No receiver/consumer exists here, so real delivery/retry remains unverified. Evidence is appended to `ai_results/ket_qua_kiem_thu_doc_lap_smarthms_v2.md` under “Kiểm thử lại 3 nhóm còn mở”.
