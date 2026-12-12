# Prompt 2–7 implementation handoff (2026-12-12)

> Hồ sơ lịch sử theo đợt. Kết quả nghiệm thu mới nhất xem tại [Trạng thái triển khai](../agent/IMPLEMENTATION_STATUS.md#1-tổng-quan-tiến-độ-hiện-tại).

## Scope and execution status

This handoff covers Prompt 2 through Prompt 7 only. Prompt 1 work (A2, V6 and V7) was present before this turn and retained. The current turn changed application code, frontend code, migration V8 and documentation only. Tests, builds, Docker, database migrations, runtime checks and UAT were **not run** in this turn; results below are implementation notes, not verification claims.

## Package changes

| Prompt | Scope implemented in code | Principal files | Verification |
|---|---|---|---|
| 2 | HR-15 leaves future-effective decisions `DA_DUYET`; a Vietnam-time scheduled worker applies due decisions under row lock/recheck; HR-18 still applies immediately when effective today and records future transfers as pending. HR event/SYS sync is emitted only on actual application. | `QuyetDinhDieuChuyenService.java`, `QuyetDinhNhanSuRepository.java`, HR employee DTO/detail UI | NOT_RUN |
| 3 | EMR primary diagnosis collision checks; vital-sign plausibility checks before replacement/save; doctor eligibility filtered before pagination and checked again at encounter creation; patient+department open-visit collision check under patient lock; patient autocomplete requires 2 normalized characters and caps at 10. | `KhamBenhChanDoanService.java`, EMR/HR repositories and `EmrTraCuuNenTangService.java` | NOT_RUN |
| 4 | Employee row lock serializes contract writes; overlap and same-employee renewal checks; department-head summary masks CCCD/contact/address and hides sensitive history groups; SYS-09 accepts only sensitive permissions; future birth dates and license issue dates are rejected. No age-18 restriction added. | `GiayPhepDaoTaoService.java`, `HoSoNhanSuService.java`, `PhanQuyenQuanTriService.java`, `EmployeeDetailPage.tsx` | NOT_RUN |
| 5 | Loan requests require locked records; due date is selected at approval; rejection reason and extension request/decision are recorded; borrowed access is restricted to the exact encounter and current Vietnam date, and skips warning-write side effects. | `PhieuMuonBenhAn.java`, `BenhAnHoSoBaoMatService.java`, `EmrTraCuuNenTangService.java`, archive UI/API | NOT_RUN |
| 6 | UC-EMR-19 records distinct BIL/APT payloads and `CHO_GUI` state on existing encounter rows. HR decisions that actually apply create SCH handoff payload/state separately from SYS. No receiving service is configured, so statuses remain pending; SYS no longer marks an event sent without an account recipient. | `LuotKham.java`, `SuKienNhanSu.java`, `KhamBenhChanDoanService.java`, `QuyetDinhDieuChuyenService.java`, `QuanTriTaiKhoanService.java` | NOT_RUN |
| 7 | Added UAT checks C1–C4, implementation notes, payload/API contract and unverified status. | This file, `TEAM_UAT_CHECKLIST.md`, `IMPLEMENTATION_STATUS.md`, `TECHNICAL_DECISIONS.md` | NOT_RUN |

## Migration V8

`V8__hoan_thien_muon_ho_so_va_trang_thai_tich_hop.sql` adds fields to existing `tblPhieuMuonBenhAn`, `tblLuotKham` and `tblSuKienNhanSu`; it does not add a table or rewrite V1–V7. It is designed as additive DDL for a database already at V7 and for a clean V1–V7 initialization. Runtime execution on either database path remains unverified in this turn.

V1–V7 are retained byte-for-byte as they were at turn start. V8's Flyway checksum and restart behavior have not been exercised.

## Integration contract (V2 scope)

- BIL message key: `<luotKhamId>:BIL`; payload carries visit ID/code, patient ID, department ID, visit conclusion, end timestamp and completed CLS service details (order ID/code, service code/name/group and performing department).
- APT message key: `<luotKhamId>:APT`; payload carries visit ID/code, patient ID, department ID and follow-up date.
- Each target has its own payload, status and attempt count. UC-EMR-19 creates one pending handoff per target only; it does not claim delivery or implement billing/appointment business workflows.
- SCH message key: `<quyetDinhId>:SCH`; payload records employee ID, decision type, effective date and target department/position. SCH state and attempts are separate from HR→SYS fields. The current code persists `CHO_GUI`; a real SCH receiver/retry consumer is not present.

## UAT acceptance cases for the next isolated verification turn

- C1: `lt01` opens an encounter with EMR-01 and receives a clear conflict response for a second open encounter for the same patient and department, including concurrent submissions.
- C2: `bs01` sees masked personal/contact fields and no restricted HR-history tabs; `qlns01` sees the full profile. Verify edits load actual values rather than masked response data.
- C3: `bgd01` with HR-16 revokes a future-effective approved decision under V4; no employee state or sync event is changed by revocation.
- C4: verify `/api/actuator/health`, `/api/actuator/env` under the real profile and the configured Swagger route. Record HTTP outcomes instead of assuming them.
- Seed acceptance: compare IDs and non-seed UAT rows before/after each migration path; verify BGD permissions remain approved, new/changed sensitive permissions await approval, V8 execution, Java/SQL A9 hashes, multi-line prescription payload ordering, discharge-summary hashes and Flyway restart behavior.

## Open verification items

- No V1–V5 UAT database copy is available in this turn; protection of live UAT rows and migration behavior against a V1–V5 UAT copy remain for the acceptance turn.
- No clean Compose project or empty database was created; the stated first-run Docker acceptance remains deferred.
- No test/build/Docker command was run after Prompt 2–7.
- B6 edit contract: `GET /api/hr/nhan-vien/{id}/chinh-sua` requires HR-03 and target scope, returns raw form values for authorized edits. The HR-05 detail endpoint remains masked for department-head views. The list/detail masked DTO is never used to populate the edit form.
