# UC_VERIFICATION_MATRIX — Ma trận Xác minh Độc lập 71 Use Case (Hậu kiểm)

Tài liệu này ghi nhận kết quả xác minh độc lập toàn bộ **71 Use Case** (`36` EMR + `19` HR + `16` SYS) **sau đợt Remediation (`RV-001`..`RV-021`)**, đối chiếu trực tiếp với mã nguồn backend/frontend hiện tại, Flyway `V1..V5`, kết quả `.\mvnw.cmd test` (`17/17` PASS), `npm run build`, Playwright E2E (`11/11` PASS trên `smarthms_regrev:28080`), kiểm tra trình duyệt thật và HTTP/DB probes.

---

## 1. Bảng Tổng hợp So sánh Trước và Sau Remediation (`71` UC)

| Module | Tổng UC | Trước Remediation (`review/`) | Sau Remediation: **`FULLY_IMPLEMENTED`** | Sau Remediation: **`PARTIALLY_IMPLEMENTED`** | **`NOT_IMPLEMENTED`** | **`UNVERIFIED`** |
|---|---:|---|---:|---:|---:|---:|
| **EMR** (`UC-EMR-01..36`) | **36** | `7 FULL / 29 PARTIAL` | **34** | **2** (`UC-EMR-12`, `UC-EMR-26`) | 0 | 0 |
| **HR** (`UC-HR-01..19`) | **19** | `10 FULL / 9 PARTIAL` | **19** | **0** | 0 | 0 |
| **SYS** (`UC-SYS-01..13, 15, 16, 20`) | **16** | `10 FULL / 6 PARTIAL` | **16** | **0** | 0 | 0 |
| **Tổng cộng** | **71** | **`27 FULL / 44 PARTIAL`** | **`69` (`97.2%`)** | **`2` (`2.8%`)** | **0** | **0** |

> *(4 UC `UC-SYS-14, 17, 18, 19` vẫn nằm ngoài phạm vi theo `TD-ISS-02` và 7 phân hệ ngoài phạm vi chỉ giữ tầng đọc/adapter tối thiểu `NOI-*`).*

---

## 2. Module EMR (`36` UC)

| Mã UC | Trước Remediation | Hậu kiểm Hiện tại | Bằng chứng & Nhận xét Hậu kiểm |
|---|---|---|---|
| `UC-EMR-01` Xem DS lượt khám | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `EmrModuleIntegrationTest`, `RemediationRegressionTest`, E2E `m4-emr` & `remediation-e2e` (Test 1), trình duyệt `lt01`/`bs01`: `lt01` không còn dính `403` khi vào `/emr/luot-kham`. |
| `UC-EMR-02` Mở lượt khám mới | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `GET /api/emr/bac-si` + autocomplete NB `>=2` ký tự + nhánh lỗi BHYT/VNeID; E2E `lt01` Test 1 & Test 3 pass (`0` lỗi `403/500`), trình duyệt `lt01` xác nhận modal căn giữa. |
| `UC-EMR-03` Cập nhật trạng thái lượt khám | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã có đủ `VANG`, `Gọi khám`, `Hủy` + check `phienBan` (`409`); E2E Test 1 (`dd01` `CHO_KHAM -> VANG -> DANG_KHAM` + reload) pass. |
| `UC-EMR-04` Ghi sinh hiệu | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã đủ `nhipTho`, `canNang`, `chieuCao`, nguồn thiết bị, thay thế sinh hiệu sai (`lyDoNhapLai`); E2E Test 2 (`dd01` ghi sinh hiệu bất thường + reload) pass. |
| `UC-EMR-05` Xem diễn biến sinh hiệu | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Bảng hiển thị `hopLe = false` (`Đã thay thế`) và lý do; `EmrModuleIntegrationTest` + `remediation-e2e` Test 2 pass. |
| `UC-EMR-06` Ghi bệnh sử & khám lâm sàng | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đủ `lyDoVaoVien`, `tienSuBanThan`, `tienSuGiaDinh`, `tomTatLamSang`, hiển thị phiên bản cấu trúc sạch; E2E Test 3 pass. |
| `UC-EMR-07` Ghi chẩn đoán ICD-10 | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã bổ sung kiểm tra `DA_KHOA`/`DA_HUY` + CCHN bác sĩ (`rv006` pass) + autocomplete `minChars=2, maxResults=15`. |
| `UC-EMR-08` Xác nhận chẩn đoán | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Chặn khi `BenhAn == DA_KHOA`; E2E Test 3 (`bs02` xác nhận chẩn đoán từ AI) pass. |
| `UC-EMR-09` Xem lịch sử khám NB | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã lọc `lichSuTruoc` theo phạm vi `R/K/V/T` chống IDOR (`rv006` pass) và hiển thị bảng `UC-EMR-09` kèm nút làm mới trên `EncounterDetailPage`; kiểm tra trình duyệt `bs01` (`LK-13CC3650`) hiển thị đúng 2 lượt trước. |
| `UC-EMR-10` Tạo chỉ định CLS | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Chặn `DA_KHOA` (`rv006`), có mô phỏng `THAT_BAI` + fallback thủ công (`rv004Rv007` JUnit pass); UI đầy đủ trên tab CLS. |
| `UC-EMR-11` Hủy chỉ định CLS | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Chặn hủy sau khi hoàn thành/đã khóa; `CrossModuleAndRiskTest` pass; nút UI hoạt động theo `NHAP/DA_GUI`. |
| `UC-EMR-12` Cập nhật tiến độ CLS | `FULLY_IMPLEMENTED` | **`PARTIALLY_IMPLEMENTED`** | Đã phát hiện **`NRV-001` (`MEDIUM`)**: `capNhatTienDoCls` chưa gọi `kiemTraBenhAnChuaKhoaVaChuaHuy` và chưa chặn chuyển ngược trạng thái sau `HOAN_THANH` (Probe B trả `200 OK` trên `DA_KHOA`). |
| `UC-EMR-13` Trả kết quả CLS | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã chặn `DA_KHOA`, có `LIS` mô phỏng vs `NHAP_TAY` fallback (`ClsAlertsQueuePage:467`) và tự phát cảnh báo nguy kịch; `rv005` & `EmrModuleIntegrationTest` pass (nhánh UI KTV gửi kết quả đưa vào Checklist UAT). |
| `UC-EMR-14` Xem kết quả CLS | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đánh dấu `Đã đọc` / `Mới`, hiện nguồn `LIS` / `NHAP_TAY`; `EmrModuleIntegrationTest` & `m4-emr.spec.ts` pass. |
| `UC-EMR-15` *(M)* Cảnh báo kết quả nguy kịch (30p) | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đọc hạn `30` phút từ `tblThamSo`, tự chuyển `QUA_HAN` + tạo `tblThongBao` gửi `ROLE_TK` chống trùng qua unique index (`rv005` `Clock` `29p59s/30p01s` pass), hiển thị trên `ClsAlertsQueuePage`. |
| `UC-EMR-16` Lập đơn thuốc | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Hỗ trợ thêm nhiều dòng thuốc/đơn, hiển thị & kiểm tra tồn kho `tblLoThuoc`, dị ứng `tblDiUng`, chặn `DA_KHOA` (`rv006`, `rv004Rv007`, E2E Test 3 pass). *(Ghi nhận `LOW` `NRV-004`: khi tồn kho `= 0` cho kê fallback kèm cảnh báo chữ đỏ trên autocomplete).* |
| `UC-EMR-17` Phát hành đơn thuốc | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Lưu SHA-256 `hashNoiDung` 64 ký tự, hỗ trợ mô phỏng lỗi QG `THAT_BAI` + fallback phát hành thủ công (`rv004Rv007` + E2E Test 3 pass). |
| `UC-EMR-18` Hủy đơn thuốc | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Chặn hủy khi `DA_CAP_PHAT` hoặc `DA_KHOA`; `CrossModuleAndRiskTest` pass. |
| `UC-EMR-19` Kết thúc lượt khám ngoại trú | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã siết bắt buộc chẩn đoán chính `XAC_DINH` (`rv006` chặn `SO_BO` trả `400`). |
| `UC-EMR-20` Chỉ định nhập viện | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã tách quy trình `CHO_TIEP_NHAN -> DA_TIEP_NHAN` (`NOI-EMR-ADM-01` / `/nhap-vien/{id}/tiep-nhan`) có UI trên tab Nội trú (`EncounterDetailPage:1255-1284`). *(Ghi nhận `LOW` `NRV-004`: `tiepNhanNhapVienMoPhong` chưa kiểm tra `DA_KHOA`).* |
| `UC-EMR-21` Ra y lệnh nội trú | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã chặn `DA_KHOA`, UI đủ chọn thuốc PHA, tần suất, số lần/giờ, diễn biến, checkbox `kyNgay` (`EncounterDetailPage:1286-1338`). |
| `UC-EMR-22` Hội chẩn ca bệnh | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã dựng form + bảng + ký SHA-256 trên tab `Y lệnh & Chăm sóc · Hội chẩn`; E2E Test 3 (`bs02`) & kiểm tra trình duyệt `bs01` pass. |
| `UC-EMR-23` Xác nhận thực hiện y lệnh | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đủ cả 2 nút `Đã làm` và `Không làm` + modal nhập lý do (`EncounterDetailPage:1355-1364`), chặn khi `DA_KHOA`. |
| `UC-EMR-24` Ghi phiếu chăm sóc | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đủ dropdown chọn `CAP_1 / CAP_2 / CAP_3` + bảng `data.phieuChamSoc` (`EncounterDetailPage:1431-1470`), chặn `DA_KHOA` (`rv006`). *(Form ẩn với `bs01` theo đúng RBAC `ĐD (P)`).* |
| `UC-EMR-25` *(M)* Xử lý cảnh báo sinh hiệu (10p) | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đọc `10` phút từ `tblThamSo`, `Clock` tự chuyển `QUA_HAN` + tạo `tblThongBao` chống trùng (`rv005` `9p59s/10p01s` pass), UI có checkbox `daBaoBacSiTruc` thực (E2E Test 2 pass). |
| `UC-EMR-26` Giao ca điều dưỡng | `PARTIALLY_IMPLEMENTED` | **`PARTIALLY_IMPLEMENTED`** | UI `NursingShiftPage` đã hỗ trợ thêm nhiều bệnh nhân trong một biên bản (E2E Test 2 pass). **Tuy nhiên**, phát hiện **`NRV-002` (`MEDIUM`)**: backend cho phép gửi `luotKhamId` của khoa khác vào biên bản giao ca khoa hiện tại (Probe C2 = `200 OK`), và `NRV-003` (`LOW` `canHoiLai` omitted → `500`). |
| `UC-EMR-27` Lập giấy ra viện | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã dựng đầy đủ UI trong tab `Bệnh án`, có re-auth ký & SHA-256 `hashNoiDung`; E2E Test 3 (`bs02`) & trình duyệt `bs01` pass. |
| `UC-EMR-28` Lập giấy chuyển tuyến | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã dựng form chọn Cơ sở KCB (`SYS-16`), bảng & nút `Duyệt V4 / Từ chối` kèm SHA-256; JUnit `rv004Rv007` & E2E Test 3 (`bs02` lập, `bs01` duyệt V4) pass. *(Ghi nhận `LOW` UX `NRV-004` nút chưa ẩn trên UI của chính người lập).* |
| `UC-EMR-29` Trình ký bệnh án | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Có SHA-256 `hashNoiDung`, kiểm tra `phienBan` (`RV-018`) & CCHN (`rv006` JUnit pass). |
| `UC-EMR-30` Duyệt và khóa bệnh án (V4) | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Có SHA-256 `hashNoiDung`, kiểm tra `V4`, khóa toàn bộ API ghi (trừ `capNhatTienDoCls` đã tách sang `UC-EMR-12`/`NRV-001`), và đã bổ sung UI modal **`Trả lại sửa`** (`RETURN_BA`) kèm ý kiến. |
| `UC-EMR-31` Lập bổ sung bệnh án | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `EmrModuleIntegrationTest` & UI modal `Bản bổ sung` hoạt động đúng quy chuẩn TT 13/2025. |
| `UC-EMR-32` Xác nhận bổ sung (V4) | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã bổ sung nút/modal **`Từ chối V4`** (`TU_CHOI` + lý do) song song `Xác nhận V4` (`EncounterDetailPage:1542-1551`). |
| `UC-EMR-33` Tra cứu, cho mượn bệnh án | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | API lookup `/benh-an/tra-cuu-muon` truyền từ khóa thực, state machine `CHO_DUYET -> DANG_MUON/TU_CHOI -> DA_THU_HOI` & ghi `ngayTra` (`rv004Rv007` pass). |
| `UC-EMR-34` *(M)* Mở hồ sơ khẩn cấp (4h) | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | API `/quyen-khan-cap/tim-ho-so` (>=2 ký tự, metadata tối thiểu, audit) giúp `bs02` tìm được hồ sơ ngoài khoa trên UI (E2E Test 3 pass); Probe D xác nhận `bs02` chuyển từ `403 -> 200` sau khi cấp quyền `T` (và `CrossModuleAndRiskTest` xác nhận hết hạn 4h → `403`). |
| `UC-EMR-35` Xem nhật ký truy cập | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` (`qlhs01`) pass; UI CSS chuẩn. |
| `UC-EMR-36` *(M)* Gợi ý ICD-10 tất định | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Thống nhất thang `0..1`, đọc `DO_TIN_CAY_AI_TOI_THIEU`, trả rỗng khi không khớp (`rv004Rv007` JUnit pass), UI hiện `79%` xác nhận trên trình duyệt `bs01` (`LK-2026-000058`) & E2E Test 3 pass. |

---

## 3. Module HR (`19` UC)

| Mã UC | Trước Remediation | Hậu kiểm Hiện tại | Bằng chứng & Nhận xét Hậu kiểm |
|---|---|---|---|
| `UC-HR-01` Tìm, lọc DS nhân viên | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `HrModuleIntegrationTest`, `m3-hr.spec.ts`, `lt01 -> 403` (`rv002`). |
| `UC-HR-02` Thêm hồ sơ nhân viên | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `HrModuleIntegrationTest`, `RemediationRegressionTest` (`rv009`) pass. |
| `UC-HR-03` Cập nhật hồ sơ nhân viên | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | UI `openEdit` tải `chiTietNhanVien` giữ `diaChi` & khóa `Khoa/Phòng`; backend chặn đổi khoa trái quy trình `400` (`rv004Rv007` JUnit, E2E Test 4, trình duyệt `qlns01` `final_step_84.png` đều PASS). *(Ghi nhận `LOW` thao tác click chuột nút bút chì trên viewport hẹp `NRV-004`).* |
| `UC-HR-04` Xóa hồ sơ nhập nhầm | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `HrModuleIntegrationTest` pass, ConfirmModal hoạt động. |
| `UC-HR-05` Xem hồ sơ & quá trình công tác | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `HrModuleIntegrationTest`, `m3-hr.spec.ts`, trình duyệt `qlns01` (`NV0001`), E2E Test 4 xác minh `0912345678` & `diaChi`. |
| `UC-HR-06` Quản lý hợp đồng lao động | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã sửa CSS modal/bảng (`RV-011`); `HrModuleIntegrationTest` & `m3-hr.spec.ts` pass. |
| `UC-HR-07` Thêm, sửa khoa phòng | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Bổ sung check `phienBan` trả `409 Conflict` (`rv004Rv007` JUnit pass). |
| `UC-HR-08` Ngừng hoạt động khoa phòng | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `HrModuleIntegrationTest` pass. |
| `UC-HR-09` Quản lý vị trí việc làm | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Bổ sung check `phienBan` (`RV-018`); `HrModuleIntegrationTest` & `m3-hr.spec.ts` pass. |
| `UC-HR-10` Ghi giấy phép hành nghề | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã sửa CSS modal (`RV-011`); E2E Test 3 (`qlns01` ghi giấy phép mới cho `NV0004`) pass. |
| `UC-HR-11` Xác minh, từ chối, thu hồi GPHN | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã phân trang `danhSachTatCaGiayPhep` & hỗ trợ `HR-11/12` (`RV-014`), hỗ trợ `TU_CHOI`/`THU_HOI`; E2E Test 3 (`qlns01` xác minh `NV0004`) pass. |
| `UC-HR-12` Xem GPHN sắp hết hạn (90/30/7) | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Thêm lọc mặc định `chiSapHetHan = true` ẩn 25 GPHN hết hạn 2020–2023; xác minh trực quan trên trình duyệt `qlns01` tại `28080` & E2E Test 4. |
| `UC-HR-13` Ghi đào tạo liên tục (CME) | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã sửa CSS modal/tab (`RV-011`); `HrModuleIntegrationTest` & `m3-hr.spec.ts` pass. |
| `UC-HR-14` Soạn quyết định nhân sự | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Autocomplete `minChars=2`, CSS chuẩn (`RV-011`, `RV-015`), `HrModuleIntegrationTest` & `rv009` pass. |
| `UC-HR-15` Duyệt quyết định nhân sự (V4) | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Tách đồng bộ `HR -> SYS` bằng `afterCommit` + `REQUIRES_NEW`; `rv009` trigger DB thật chứng minh khi SYS lỗi, HR vẫn commit `DA_AP_DUNG` còn SYS lưu trạng thái `LOI` và thu hồi phiên khi thành công. |
| `UC-HR-16` Thu hồi quyết định nhân sự | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Siết `V4` và chặn `DA_AP_DUNG` (`400`), ẩn nút trên UI (`HrDecisionsReportPage:324`); xác minh bằng Probe A (`400`), `rv004Rv007` (`403` tự thu hồi, `200` `DU_THAO`), E2E Test 4. |
| `UC-HR-17` Ghi khen thưởng, kỷ luật | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã sửa CSS modal/bảng (`RV-011`); `HrModuleIntegrationTest` & `m3-hr.spec.ts` pass. |
| `UC-HR-18` Điều chuyển công tác | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Dùng chung cơ chế `afterCommit` + `REQUIRES_NEW` (`rv009` pass) và khóa đổi khoa qua `UC-HR-03` (`rv004Rv007` pass). |
| `UC-HR-19` Xem báo cáo nhân lực | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã sửa CSS bảng (`RV-011`); `HrModuleIntegrationTest` & `m3-hr.spec.ts` pass. |

---

## 4. Module SYS (`16` UC trong phạm vi)

| Mã UC | Trước Remediation | Hậu kiểm Hiện tại | Bằng chứng & Nhận xét Hậu kiểm |
|---|---|---|---|
| `UC-SYS-01` Đăng nhập | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã sửa nhãn khoa demo trên `LoginPage` (`RV-016`); `SysModuleIntegrationTest`, `ProdProfileSecurityTest`, 11 E2E & trình duyệt pass. |
| `UC-SYS-02` Đăng xuất, đổi mật khẩu | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `SysModuleIntegrationTest` & `m2-sys.spec.ts` pass. *(Ghi nhận `LOW` nút Đăng xuất ở `/tai-khoan/cua-toi` trên trình duyệt `NRV-004`).* |
| `UC-SYS-03` Lấy lại mật khẩu | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `application.yml` & `application-prod.yml` đặt `demo-otp-preview: false`; `ProdProfileSecurityTest` (`1/1` PASS) chứng minh ẩn OTP trong `prod`. |
| `UC-SYS-04` Xem tài khoản của tôi | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `SysModuleIntegrationTest` & kiểm tra trình duyệt pass. |
| `UC-SYS-05` Tạo tài khoản từ hồ sơ NS | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `SysModuleIntegrationTest` & `rv009` pass. |
| `UC-SYS-06` Quản lý vai trò | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Bổ sung check `phienBan` (`RV-018`); `SysModuleIntegrationTest` & `m2-sys.spec.ts` pass. |
| `UC-SYS-07` Phân quyền cho vai trò | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Guard `PQ-04` sửa chặt cả đa vai trò (`KiemTraQuyenService:115` + `PhienXacThucService:148, 161`); `rv004Rv007` chứng minh `qtht01` gán thêm `ROLE_BS` vẫn bị chặn `403` khỏi EMR. |
| `UC-SYS-08` Gán vai trò cho tài khoản | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `ganVaiTro` sửa dùng truy vấn đối khớp mã quyền + hạn hiệu lực trực tiếp thay `findAll()`, chặn `ROLE_QTHT` nhận role ngoài SYS; `SysModuleIntegrationTest` pass. |
| `UC-SYS-09` Đề nghị quyền nhạy cảm | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Bổ sung `GET /api/sys/yeu-cau-quyen/nhan-su` + chặn đề nghị quyền ngoài SYS cho `ROLE_QTHT`; E2E Test 3 & trình duyệt `bs01` tại `28080` pass (`0` lỗi `403`). |
| `UC-SYS-10` Duyệt quyền nhạy cảm (V4) | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `SysModuleIntegrationTest` & `m2-sys.spec.ts` pass. |
| `UC-SYS-11` Khóa, mở tài khoản | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `SysModuleIntegrationTest` pass (hủy phiên tức thời). |
| `UC-SYS-12` Xử lý sự kiện nhân sự lỗi | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `rv009` kích hoạt lỗi DB thật bằng trigger, kiểm tra `SuKienNhanSu = LOI` giữ nguyên trong DB rồi `qtht01` chạy lại `POST /ap-dung` thành công `DA_GUI`; Flyway V5 seed 1 mẫu `LOI` thật cho demo/UAT. |
| `UC-SYS-13` Tra cứu, xuất nhật ký | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã xóa hàm chết `traCuuNhatKyChoEmr` (`RV-014`); `SysModuleIntegrationTest` & `m2-sys.spec.ts` pass. |
| `UC-SYS-15` Cấu hình tham số chung | `PARTIALLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | Đã bổ sung validate thập phân, khung giờ `HH:mm`, tập mốc ngày (`7,30,90`), và dọn 2 tham số cũ ở Flyway V5 (`tblThamSo = 26`). |
| `UC-SYS-16` Quản lý danh mục dùng chung | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `SysModuleIntegrationTest` & `m2-sys.spec.ts` pass; dùng thực tế tại `UC-EMR-28`. |
| `UC-SYS-20` Rà soát quyền định kỳ | `FULLY_IMPLEMENTED` | **`FULLY_IMPLEMENTED`** | `SysModuleIntegrationTest` pass. |
