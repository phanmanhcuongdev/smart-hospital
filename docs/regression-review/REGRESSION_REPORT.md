# REGRESSION_REPORT — Báo cáo Hậu kiểm Độc lập SmartHMS V2

**Vai trò thực hiện:** Senior Software Engineer & QA Reviewer Độc lập  
**Nguyên tắc:** REVIEW ONLY (không chỉnh sửa mã nguồn, migration, test suite, dữ liệu demo hay tài liệu review/remediation cũ)  
**Đối tượng hậu kiểm:** Repository `D:\QLDAPM\SmartHMS_V2` sau đợt Remediation (`21/21` finding & `71/71` UC tự báo cáo hoàn thành)

---

## 1. Kết luận Tổng thể

### **Trạng thái sẵn sàng bàn giao UAT: `READY FOR TEAM UAT WITH KNOWN ISSUES`**

**Lý do kết luận:**
- Đợt Remediation đã xử lý đúng nguyên nhân gốc phần lớn các lỗ hổng trọng yếu từ đợt review đầu: **toàn bộ `8/8` finding mức `HIGH` (`RV-001`..`RV-008`) đã được khắc phục ở mức luồng nghiệp vụ chính**, riêng `RV-006` còn `1` khe hở cục bộ ở API `PATCH /api/emr/chi-dinh/{id}/tien-do` (`NRV-001` — mức `MEDIUM`).
- Tổng kết xác minh `21` finding cũ: **`20 / 21` `VERIFIED_FIXED`**, **`1 / 21` `PARTIALLY_FIXED`** (`RV-006`), **`0` `NOT_FIXED`**.
- Tổng kết xác minh `71` Use Case: **`69 / 71` (`97.2%`) `FULLY_IMPLEMENTED`** (tăng từ `27/71`), **`2 / 71` (`2.8%`) `PARTIALLY_IMPLEMENTED`** (`UC-EMR-12`, `UC-EMR-26`), **`0` `NOT_IMPLEMENTED`**, **`0` `UNVERIFIED`**.
- Toàn bộ bộ test tự động chạy độc lập đều đạt (**Backend Maven `17/17`**, **Frontend `npm run build` exit 0**, **Playwright E2E `11/11` trên stack cô lập**), dữ liệu và container demo `smarthms_v2` sạch sẽ, kiểm tra trình duyệt thật đa vai trò không có lỗi console hay HTTP `500`/`403` ngoài dự kiến.
- Không chọn `READY FOR TEAM UAT` vì hậu kiểm độc lập đã xác minh **`2` lỗi mới/còn sót mức `MEDIUM`** (`NRV-001`, `NRV-002`) và **`3` tồn tại mức `LOW`** (`NRV-003`, `NRV-004`, `NRV-005`). Nhóm vẫn có thể tiến hành kiểm thử chấp nhận thủ công ngay dựa trên [TEAM_UAT_CHECKLIST.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/TEAM_UAT_CHECKLIST.md), đồng thời nên vá dứt điểm `NRV-001` & `NRV-002` trước mốc nghiệm thu cuối cùng.

---

## 2. Kết quả Xác minh `RV-001` đến `RV-021`

Chi tiết đầy đủ xem tại [FINDING_VERIFICATION_MATRIX.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/FINDING_VERIFICATION_MATRIX.md).

| Trạng thái Hậu kiểm | Số lượng | Danh sách |
|---|---:|---|
| **`VERIFIED_FIXED`** | **20** | `RV-001`, `RV-002`, `RV-003`, `RV-004`, `RV-005`, `RV-007`, `RV-008`, `RV-009`, `RV-010`, `RV-011`, `RV-012`, `RV-013`, `RV-014`, `RV-015`, `RV-016`, `RV-017`, `RV-018`, `RV-019`, `RV-020`, `RV-021` |
| **`PARTIALLY_FIXED`** | **1** | `RV-006` *(lọc `lichSuTruoc`, check CCHN `ghiChanDoan`, check `XAC_DINH` khi kết thúc lượt khám, và hầu hết API ghi khi `DA_KHOA` đều đạt; chỉ còn sót `CanLamSangDonThuocService.capNhatTienDoCls` chưa chặn `DA_KHOA` -> `NRV-001`)* |
| **`NOT_FIXED`** | **0** | — |

### Điểm xác minh trọng tâm nổi bật
1. **Bảo mật `prod` & OTP (`RV-008`):** `application.yml` và `application-prod.yml` đặt `demo-otp-preview: false`, `cookie-secure: true`, tắt Swagger UI. `ProdProfileSecurityTest` chứng minh OTP trả về `null` và cookie bật `Secure + HttpOnly`.
2. **Transaction `HR -> SYS` & Audit Log (`RV-009`):** `QuyetDinhDieuChuyenService` dùng `TransactionSynchronizationManager.registerSynchronization(afterCommit)` gọi `QuanTriTaiKhoanService.xuLySuKienTuDongTheoId` với `REQUIRES_NEW` và `nhatKyService.ghiDocLap`. Trigger lỗi DB thật ở `tblGanVaiTro` trong `RemediationRegressionTest.rv009` chứng minh HR giữ `DA_AP_DUNG`, SYS lưu `LOI` cùng audit độc lập, rồi chạy lại thành công và thu hồi phiên ngay (`401`).
3. **Mở hồ sơ khẩn cấp 4 giờ (`RV-004` / `UC-EMR-34`):** Probe D trên `smarthms_regrev:28080` chứng minh `bs02` bị `403` khi gọi `GET /api/emr/luot-kham/{otherLkId}` trước khi mở khẩn cấp, nhận `200` từ `POST /api/emr/quyen-khan-cap`, và đọc được hồ sơ `200` sau đó (kèm test hết hạn 4 giờ → `403` trong `CrossModuleAndRiskTest`).
4. **Cảnh báo quá hạn `30` phút / `10` phút (`RV-005` / `UC-EMR-15, 25`):** Flyway V5 bổ sung `thoiGianQuaHan`, `daGuiThongBaoQuaHan` và unique index `ux_tblThongBao_canhBao_nguoiNhan`; logic đọc `tblThamSo` và kiểm chứng biên bằng `Clock` (`9p59s / 10p01s` và `29p59s / 30p01s`) chống gửi trùng lặp hoạt động đúng.
5. **UI `UC-EMR-22, 27, 28` & API Lookup chuyên biệt (`RV-001, 002, 003`):** Đều đã triển khai đầy đủ đúng nguyên tắc *Least Privilege* và được ghi nhận hợp lệ tại `DEV-007`, `DEV-008` trong [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md).

---

## 3. Kết quả Đánh giá `71` Use Case & Sai khác `DEV-007..010`

Chi tiết từng UC xem tại [UC_VERIFICATION_MATRIX.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/UC_VERIFICATION_MATRIX.md).

- **`FULLY_IMPLEMENTED`:** **`69 / 71` (`97.2%`)** (`EMR`: `34/36`, `HR`: `19/19`, `SYS`: `16/16`).
- **`PARTIALLY_IMPLEMENTED`:** **`2 / 71` (`2.8%`)**
  - `UC-EMR-12` (Cập nhật tiến độ CLS): Do `NRV-001` (`capNhatTienDoCls` chưa chặn bệnh án `DA_KHOA` và chưa khóa chuyển ngược sau `HOAN_THANH`).
  - `UC-EMR-26` (Giao ca điều dưỡng): Do `NRV-002` (`lapGiaoCa` chưa kiểm tra `luotKhamId` có thuộc `khoaPhongId` của biên bản giao ca) và `NRV-003` (`canHoiLai` primitive gây `500` nếu client API bỏ trống).
- **`NOT_IMPLEMENTED` / `UNVERIFIED`:** `0 / 71`.
- **Sai khác `DEV-007`..`DEV-010`:** Cả `4` sai khác trong [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md#L146-L212) đều hợp lý, tuân thủ *Controlled Engineering Autonomy*, không mở rộng quá phạm vi `71` UC, có đủ `9` trường tài liệu và bám sát mã nguồn thực tế (`DEV-007` 4 API lookup chuyên biệt, `DEV-008` hợp nhất 24 màn hình EMR thành 5 trang đủ nghiệp vụ, `DEV-009` Flyway V5 giữ nguyên 122 bảng + tách `ADM`, `DEV-010` phân tầng autocomplete `minChars=0/2` + Swagger URL).

---

## 4. Kết quả Kiểm thử Thực tế & Đánh giá Chất lượng Bộ Test

### 4.1. Thực thi kiểm thử độc lập trong phiên hậu kiểm
| Bộ kiểm thử | Môi trường chạy | Kết quả thực tế |
|---|---|---|
| Backend Maven (`.\mvnw.cmd test`) | Testcontainers PostgreSQL `17.2-alpine` + Flyway `V1..V5` | **`Tests run: 17, Failures: 0, Errors: 0, Skipped: 0`** (`BUILD SUCCESS`, `01:24 min`) |
| Frontend Build (`npm run build`) | `tsc -b && vite build` | **Exit `0`** (`2.24s`, `1633 modules`) |
| Playwright E2E (`npx playwright test --workers=1`) | Stack Docker cô lập `smarthms_regrev` (`http://127.0.0.1:28080`) | **`11 passed (27.6s)`**, `0` failed (`m2-sys` 2, `m3-hr` 2, `m4-emr` 3, `remediation-e2e` 4) |
| Kiểm tra trình duyệt thật (`browser` subagent) | `http://127.0.0.1:28080` (`lt01`, `bs01`, `qlns01`) | **PASS** — `0` console error, `0` HTTP `500`, `0` lỗi `403` bất thường (`final_step_84.png`) |
| Stack Demo chính (`smarthms_v2` tại `:8080`) | Docker Compose 3 service + volume demo | **`3/3` Healthy**, dữ liệu & Flyway `V1..V5` giữ nguyên, `122` bảng nghiệp vụ + `flyway_schema_history` |

### 4.2. Đánh giá chất lượng `ProdProfileSecurityTest`, `RemediationRegressionTest` và `remediation-e2e.spec.ts`
- **Không phát hiện dấu hiệu làm suy yếu assertion của `11` integration test và `7` E2E test gốc** để đạt pass.
- **`ProdProfileSecurityTest` & `RemediationRegressionTest`:** Thiết kế assertion thực chất (kiểm tra HTTP status âm bản `400/401/403/409`, đối chiếu `hashNoiDung` SHA-256 64 ký tự trong PostgreSQL, kiểm soát `Clock` ở biên giây `9p59s/10p01s` và `29p59s/30p01s`, dùng trigger DB ép rollback cục bộ kiểm chứng `REQUIRES_NEW`).
- **`remediation-e2e.spec.ts`:** Đã nâng cấp từ smoke test lên kiểm thử nghiệp vụ thật (nhập form, autocomplete ≥ 2 ký tự, đổi nhiều vai trò `lt01 -> dd01 -> bs02 -> bs01 -> qlns01`, `reload()` kiểm tra persistence PostgreSQL, kiểm tra trường hợp giữ nguyên `diaChi` & khóa `Khoa/Phòng`).
- **Khoảng trống kiểm thử tự động đã nhận diện (`NRV-005`):** JUnit `rv004Rv007` ghi chú nhưng chưa gọi `/thu-hoi` trực tiếp lên quyết định `DA_AP_DUNG` (đã xác minh bổ sung bằng Probe A → `400`), và `rv006` chưa gọi `y-lenh` và `chi-dinh/{id}/tien-do` sau `DA_KHOA`. Các thao tác nút bấm UI của `KTV`, `QLHS`, `BGĐ`, `QTHT` chưa có trong E2E đã được đưa đầy đủ vào [TEAM_UAT_CHECKLIST.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/TEAM_UAT_CHECKLIST.md).

---

## 5. Tổng hợp Lỗi Mới & Đề xuất Biện pháp Trước Bàn giao Cuối

Chi tiết từng finding xem tại [NEW_FINDINGS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/NEW_FINDINGS.md).

- **`CRITICAL` / `HIGH`:** `0`
- **`MEDIUM` (`2`):**
  1. **`NRV-001` (`EMR` — `UC-EMR-12` / `RV-006`):** `CanLamSangDonThuocService.capNhatTienDoCls` (`lines 259-275`) chưa chặn bệnh án `DA_KHOA` và chưa chặn chuyển ngược sau `HOAN_THANH` (Probe B trả `200 OK`).
  2. **`NRV-002` (`EMR` — `UC-EMR-26`):** `NoiTruDieuTriService.lapGiaoCa` (`lines 371-399`) chưa kiểm tra `luotKhamId` có thuộc `khoaPhongId` của biên bản giao ca (Probe C2 trả `200 OK` khi đính kèm lượt khám Khoa Phụ sản vào KKB).
- **`LOW` (`3`):**
  3. **`NRV-003` (`common`/`EMR`):** Thiếu `@ExceptionHandler(HttpMessageNotReadableException.class)` trong `GlobalExceptionHandler` khiến request API thiếu trường primitive `boolean` (`canHoiLai`) trả `HTTP 500` thay vì `400`.
  4. **`NRV-004` (`EMR`/`HR`):** `tiepNhanNhapVienMoPhong` (`line 156`) thiếu check `DA_KHOA`; nút duyệt `V4` trên bảng `UC-EMR-28` chưa ẩn với người lập (`EncounterDetailPage:1686`); chính sách kê thuốc khi `ton == 0` (`CanLamSangDonThuocService:638`) nên chốt rõ giữ fallback hay chặn; lưu ý hit-box click chuột nút bút chì `NV0001` / nút Đăng xuất trên viewport hẹp.
  5. **`NRV-005` (Test & Docs):** Bổ sung ca test âm bản cho `DA_AP_DUNG` `/thu-hoi`, `y-lenh` và `chi-dinh/{id}/tien-do` sau `DA_KHOA`; cập nhật `README.md:73` từ `DEV-001..006` lên `DEV-001..010`.

### Khuyến nghị thực thi cho bước tiếp theo
1. **Nhóm UAT có thể chạy ngay** [TEAM_UAT_CHECKLIST.md](file:///D:/QLDAPM/SmartHMS_V2/docs/regression-review/TEAM_UAT_CHECKLIST.md) trên `http://localhost:8080` (lưu ý 3 điểm Known Issues đã chú thích rõ trong checklist).
2. **Coding Agent nên vá nhanh `NRV-001` và `NRV-002`** (và khuyến khích vá luôn `NRV-003` + `NRV-005`) cùng JUnit hồi quy tương ứng trước khi chốt bàn giao phiên bản cuối cùng.
