# TEST_COVERAGE_REVIEW — Đánh giá Chất lượng Bộ Kiểm thử SmartHMS V2

Tài liệu này đánh giá độc lập toàn bộ bộ kiểm thử hiện có (**11** backend integration tests + **7** Playwright E2E tests) cùng kết quả chạy lại thực tế và các phép kiểm chứng trực tiếp trên môi trường Docker Compose (`http://127.0.0.1:8080`).

---

## 1. Kết quả Chạy lại Bộ Kiểm thử Thực tế trong Phiên Review

| Bộ kiểm thử | Lệnh thực thi | Kết quả chạy lại | Môi trường | Nhận xét tổng quát |
|---|---|---|---|---|
| **Backend Integration Suite** | `.\mvnw.cmd test` *(tại `backend/`)* | **11 run, 0 failures, 0 errors, 0 skipped** (`01:05 min`, `BUILD SUCCESS`) | Testcontainers `postgres:17.2-alpine` + Flyway V1–V4 | Các test chạy sạch trên PostgreSQL 17 thật qua `MockMvc`, nhưng dồn nhiều UC vào 11 hàm lớn, thiên về happy-path và bỏ sót nhiều nhánh ngoại lệ/bảo mật. |
| **Frontend Playwright E2E** | `npx playwright test --reporter=list` *(tại `frontend/`)* | **7 passed** (`5.4s`) | Chromium headless nhắm `http://127.0.0.1:8080` | Chỉ kiểm tra đăng nhập, điều hướng menu, hiển thị bảng/tab và ẩn menu không có quyền; **0/7 kịch bản thực hiện submit form/modal hay gọi thao tác ghi dữ liệu thực tế**. |

---

## 2. Phân tích Chi tiết 5 File Kiểm thử Backend (`11` Test Methods)

### 2.1. `FoundationSmokeTest` (`1` method — `7.728 s` lớp / `0.096 s` hàm)
- **Method:** `shouldMigrateAll122TablesAndVerifySeedAndBcrypt`
- **Phạm vi kiểm tra thực tế:** Chạy Flyway V1–V4 trên Testcontainers PostgreSQL 17, xác nhận đủ 122 bảng nghiệp vụ, kiểm tra seed và hash BCrypt tài khoản demo.
- **Đánh giá:** Đạt mục tiêu kiểm chứng tầng migration/seed cơ bản; chưa kiểm tra xem seed `tblThamSo` có còn tham số cũ dư thừa (`RV-017`) hay dữ liệu `tblGoiYMaICD` có lệch thang điểm với service AI hay không (`RV-013`).

### 2.2. `SysModuleIntegrationTest` (`3` methods — `9.664 s` tổng)
1. `shouldManageAccountsRolesAndEnforcePq04Safeguard` (`0.720 s`)
   - **UC phủ:** `UC-SYS-05, 06, 07, 08, 15, 16`.
   - **Điểm đạt:** Kiểm tra tạo tài khoản, quản lý vai trò, phân quyền/gán vai trò và chặn guard `PQ-04` cơ bản trên vai trò `ROLE_QTHT`.
   - **Điểm hổng:**
     - Chưa kiểm thử trường hợp tài khoản vừa có `ROLE_QTHT` vừa có thêm vai trò khác (`roleCodes.size() > 1`) hoặc cấp quyền ngoài `SYS` qua `YeuCauQuyen` (`RV-014`).
     - `UC-SYS-15` chưa test nhập sai định dạng/ngưỡng của tham số thập phân (`DO_TIN_CAY_AI_TOI_THIEU`), danh sách (`7,30,90`) hoặc khung giờ (`GIO_SAO_LUU_DAY_DU`) (`RV-014`).
2. `shouldEnforceAuthLockoutCsrfAndPasswordRecoveryFlows` (`0.638 s`)
   - **UC phủ:** `UC-SYS-01, 02, 03, 04, 11`.
   - **Điểm đạt:** Kiểm tra BCrypt, khóa tài khoản sau 5 lần sai, CSRF + cookie, đổi mật khẩu, lấy lại mật khẩu và khóa/mở tài khoản hủy phiên.
   - **Điểm hổng:** Chưa có kiểm thử xác thực cấu hình với profile `prod` — do đó không phát hiện `application-prod.yml` không tắt `demo-otp-preview`, làm lộ mã OTP qua API `UC-SYS-03` (`RV-008`).
3. `shouldEnforceFourEyesSensitivePermissionAuditAndOptimisticLock` (`0.590 s`)
   - **UC phủ:** `UC-SYS-09, 10, 12, 13, 20` + một phần optimistic locking.
   - **Điểm đạt:** Kiểm tra tạo & duyệt bốn mắt `V4` quyền nhạy cảm (`UC-SYS-09, 10`), tra cứu `tblNhatKy` (`UC-SYS-13`), rà soát quyền (`UC-SYS-20`) và optimistic lock cho tham số (`UC-SYS-15`).
   - **Điểm hổng:**
     - **Tạo dữ liệu giả để test `UC-SYS-12` (`dòng 409`):** Test dùng JDBC `INSERT` trực tiếp một dòng `LOI` vào `tblSuKienNhanSu` thay vì kích hoạt lỗi thật từ luồng `HR -> SYS`. Vì vậy test không phát hiện lỗi dùng chung transaction `REQUIRED` trong `xuLySuKienTuDong` khiến lỗi DB làm rollback luôn cả `SuKienNhanSu` (`RV-009`).
     - Chỉ test optimistic lock `phienBan` ở `ThamSo` mà không test trên `KhoaPhong`, `ViTri`, `VaiTro` (`RV-018`).

### 2.3. `HrModuleIntegrationTest` (`3` methods — `9.629 s` tổng)
1. `shouldManageOrganizationAndEmployeeProfilesWithScopeAndMasking` (`0.712 s`)
   - **UC phủ:** `UC-HR-01, 02, 03, 04, 05, 07, 08, 09, 17`.
   - **Điểm đạt:** Kiểm tra thêm/sửa/xóa hồ sơ nhân viên, chặn xóa khi đã có dữ liệu phát sinh, khoa phòng/vị trí, che một phần CCCD với `ROLE_TK` theo phạm vi `K`, khen thưởng kỷ luật.
   - **Điểm hổng:** Không test trường hợp gửi thiếu `diaChi` khi sửa `UC-HR-03` (trên UI làm mất trắng `diaChi`) và không kiểm tra `PUT /api/hr/nhan-vien/{id}` có chặn đổi khoa phòng trực tiếp bỏ qua `DIEU_CHUYEN` hay không (`RV-010`).
2. `shouldManageContractsLicensesWithTuChoiAndExpiryThresholds` (`0.314 s`)
   - **UC phủ:** `UC-HR-06, 10, 11, 12, 13`.
   - **Điểm đạt:** Kiểm tra hợp đồng, ghi/xác minh/từ chối (`TU_CHOI`)/thu hồi (`THU_HOI`) giấy phép, đọc ngưỡng `90/30/7` ngày từ `tblThamSo`, ghi CME.
   - **Điểm hổng:** Không kiểm tra `lt01`/`bs02` gọi tra cứu nhân viên hay không kiểm tra phân trang của `danhSachTatCaGiayPhep` (`RV-014`).
3. `shouldEnforceFourEyesDecisionsSyncEventsToSysAndGenerateReport` (`0.626 s`)
   - **UC phủ:** `UC-HR-14, 15, 16, 18, 19`.
   - **Điểm đạt:** Kiểm tra soạn quyết định, duyệt bốn mắt `V4`, đồng bộ `HR -> SYS` khi `NGHI_VIEC`/`DINH_CHI`/`DIEU_CHUYEN`, báo cáo nhân lực.
   - **Điểm hổng:** `dòng 378` chỉ test thu hồi (`UC-HR-16`) quyết định còn ở trạng thái `DU_THAO`, **bỏ qua nhánh thu hồi quyết định đã `DA_AP_DUNG`** (`RV-012`), và không test kịch bản lỗi DB từ phía `SYS` để kiểm tra cách ly transaction (`RV-009`).

### 2.4. `EmrModuleIntegrationTest` (`3` methods — `11.680 s` tổng)
1. `slice4AOutpatientExamVitalsDeterministicIcd10AndCloseEncounter` (`0.779 s`)
   - **UC phủ:** `UC-EMR-01, 02, 03, 04, 05, 06, 07, 08, 09, 19, 36`.
   - **Điểm đạt:** Kiểm tra luồng khám ngoại trú từ mở lượt đến kết thúc, sinh hiệu, bệnh sử, chẩn đoán, gợi ý ICD-10, lịch sử khám.
   - **Điểm hổng:** Không test đóng lượt khám khi chẩn đoán mới ở trạng thái `SO_BO` (chưa `XAC_DINH` — `RV-006`); không test xem `chiTietHoSoLuotKham` (`GET /api/emr/luot-kham/{id}`) có lọc `lichSuTruoc` theo phạm vi `R` hay đang rò rỉ IDOR (`RV-006`); không đối chiếu thang điểm `0..1` vs `0..100` ở `UC-EMR-36` (`RV-013`).
2. `slice4BClsWorkflowCriticalAlerts30MinAnd10MinAndPrescriptionAllergyReauth` (`1.077 s`)
   - **UC phủ:** `UC-EMR-10, 12, 13, 14, 15, 16, 17, 25`.
   - **Điểm đạt:** Kiểm tra chỉ định CLS, tiến độ KTV, trả kết quả nguy kịch, phát sinh cảnh báo `30` phút và sinh hiệu `10` phút, kiểm tra dị ứng thuốc, phát hành đơn với re-auth.
   - **Điểm hổng:**
     - **Chưa kiểm chứng leo thang tự động quá hạn (`UC-EMR-15, 25` mức `M`):** Không mô phỏng cảnh báo quá 30/10 phút để xác nhận hệ thống có chuyển `QUA_HAN` và phát thông báo `tblThongBao` lên Trưởng khoa/Bác sĩ trực hay không (`RV-005`).
     - Không kiểm tra nhánh trạng thái `Thất bại` + fallback của adapter mô phỏng LIS/Đơn thuốc QG, và không kiểm tra `hashNoiDung` SHA-256 khi ký đơn thuốc (`RV-007`).
3. `slice4CAnd4DInpatientVitalAlertRecordLockV4SupplementLoanEmergencyScopeTAndAudit` (`1.743 s`)
   - **UC phủ:** `UC-EMR-21, 22, 23, 24, 26, 29, 30, 31, 32, 33, 34, 35`.
   - **Điểm đạt:** Kiểm tra y lệnh nội trú, hội chẩn, thực hiện y lệnh, chăm sóc, giao ca, trình ký, khóa bệnh án `V4`, lập/xác nhận bổ sung, mượn bệnh án, mở khẩn cấp `T` (`4` giờ) và nhật ký truy cập.
   - **Điểm hổng:** Tại `dòng 518`, kiểm thử khóa bệnh án (`DA_KHOA`) chỉ gọi lại `POST /benh-su` chứ **không gọi `chan-doan`, `chi-dinh-cls`, `don-thuoc`, `y-lenh`** nên không phát hiện toàn bộ các endpoint ghi lâm sàng này vẫn trả `200 OK` sau khi khóa (`RV-006`). Đồng thời không kiểm chứng hash nội dung khi trình ký/khóa (`RV-007`) và không test trả lại bệnh án / từ chối bổ sung (`pheDuyet = false`) hay chuyển trạng thái sai ở phiếu mượn (`RV-004`).

### 2.5. `CrossModuleAndRiskTest` (`1` method — `23.630 s`)
- **Method:** `shouldVerifyCrossModuleRisksAndRemainingEmrUcs` (`2.099 s` hàm)
- **UC phủ bổ sung:** `UC-EMR-11, 18, 20, 27, 28` và kiểm chứng liên module (`HR -> EMR` không CCHN, `QTHT` bị chặn ở EMR, quyền khẩn cấp `T` hết hạn sau 4h, hủy chỉ định, hủy đơn thuốc, nhập viện, giấy ra viện, giấy chuyển tuyến).
- **Điểm hổng:** Chưa test `duyetGiayChuyenTuyen` (duyệt V4 của Trưởng khoa trên `UC-EMR-28`), chưa test ghi chẩn đoán khi thiếu CCHN (`ghiChanDoan` thực tế đang bỏ sót check này — `RV-006`), và chưa verify cơ chế bước chờ tiếp nhận `ADM` cho `UC-EMR-20` (`RV-014`).

---

## 3. Phân tích Chi tiết 3 File Playwright E2E (`7` Test Cases)

Kết quả thực thi tại `frontend/`: **`7 passed (5.4s)`**:

1. `e2e/m2-sys.spec.ts` (`2` cases):
   - `qtht01 đăng nhập, điều hướng các màn hình quản trị SYS và đăng xuất` (`2.4s`)
   - `bgd01 đăng nhập, tra cứu nhật ký thao tác và màn hình duyệt quyền nhạy cảm` (`1.3s`)
2. `e2e/m3-hr.spec.ts` (`2` cases):
   - `qlns01 duyệt toàn bộ các màn hình nghiệp vụ HR và chi tiết hồ sơ nhân viên` (`2.8s`)
   - `bs01 (Trưởng khoa) chỉ thấy danh sách khoa Nội được phân công với CCCD che một phần và không thấy menu Tổ chức QLNS` (`1.2s`)
3. `e2e/m4-emr.spec.ts` (`3` cases):
   - `bs01 truy cập lượt khám, hồ sơ chi tiết, cảnh báo y khoa và lưu trữ bệnh án` (`2.0s`)
   - `ktv01 xem hàng đợi cận lâm sàng và không thấy menu Quản trị SYS` (`882ms`)
   - `qlhs01 truy cập Lưu trữ Bệnh án, Cho mượn và Nhật ký Truy cập EMR (UC-EMR-33, 35)` (`851ms`)

**Vì sao `7/7 PASSED` nhưng sản phẩm vẫn mắc nhiều lỗi `HIGH` trên UI?**
- **Chỉ là smoke test điều hướng (Navigation & Read Smoke Test):** Cả 7 kịch bản chỉ thực hiện `login` → bấm menu → đợi trang/bảng tải → khẳng định chữ xuất hiện trên DOM (`expect(...).toBeVisible()`). **Không có bất kỳ kịch bản nào bấm nút mở modal thao tác nghiệp vụ, chọn autocomplete, điền form và submit lưu dữ liệu.**
- **Chọn sai tập tài khoản đại diện:** E2E chủ yếu dùng `bs01` (vốn vừa là `ROLE_BS` vừa là `ROLE_TK` phạm vi `K`, có `EMR-01`, `HR-01`...) và bỏ qua hoàn toàn **`lt01` (Lễ tân)**, **`bs02` (Bác sĩ điều trị phạm vi `R`)**, **`dd01`/`dd02` (Điều dưỡng)**. Hệ quả:
  - Không phát hiện `lt01`/`bs02`/`dd01` dính `403` ngay khi chọn bác sĩ ở `UC-EMR-02` (`RV-002`).
  - Không phát hiện `bs01` dính `403` khi mở autocomplete `UC-SYS-09` (`RV-003`).
  - Không phát hiện `bs02` không tìm được hồ sơ ngoài phạm vi cho `UC-EMR-34` (`RV-004`).
  - Không phát hiện `UC-EMR-22, 27, 28` vắng mặt 100% khỏi giao diện (`RV-001`).
  - Không phát hiện `EmployeeListPage` xóa trắng `diaChi` khi sửa nhân viên (`RV-010`) và modal/tab EMR bị vỡ bố cục do thiếu CSS (`RV-011`).
- *(Ghi chú phụ trong tên test E2E)*: Test 2 trong `m3-hr.spec.ts` đặt tên là *"chỉ thấy danh sách khoa Nội được phân công"*, trong khi dữ liệu thực tế trong PostgreSQL gán `bs01` phụ trách **Khoa Khám bệnh (`KKB`)** (`RV-016`).

---

## 4. Các Phép Kiểm chứng Độc lập đã Thực hiện Trong Phiên Review

1. **Kiểm tra trực tiếp PostgreSQL 17 trên Docker Compose (`SELECT` read-only):**
   - Xác nhận đủ `122` bảng (`tbl%`), `270` ràng buộc khóa ngoại, Flyway `4`.
   - Kiểm tra dữ liệu thực tế: `28` dòng `tblThamSo`, `11` lượt khám ngày hôm nay, `190` quyền `tblQuyen`, `261` bản ghi `tblQuyenCuaVaiTro`, phân bổ `tblGiayPhepHanhNghe` (`CHO_XAC_MINH=4, THU_HOI=6, DA_XAC_MINH=40`, gồm `exp_7d=1, exp_30d=1, exp_90d=1, expired=25`), `tblSuKienNhanSu` (`DA_GUI=23, CHO_GUI=7, LOI=0`), `tblGoiYMaICD` (`mucTinCay` từ `0.62..0.71`).
2. **Kiểm tra trực tiếp HTTP Endpoint trên `http://127.0.0.1:8080`:**
   - `/api/actuator/health` → `200`, `/api/actuator/env` → `401`.
   - `/api/v3/api-docs` → `401`, `/api/swagger-ui/index.html` → `401` (trái với URL ghi trong `README.md:23`), trong khi `/v3/api-docs` → `200`, `/swagger-ui/index.html` → `302` (`RV-015`).
   - Session `lt01`: `GET /api/emr/luot-kham` → `403 (EMR-01)`, `GET /api/hr/nhan-vien` → `403 (HR-01)` (`RV-002`).
   - Session `bs01`: `GET /api/sys/tai-khoan` → `403 (SYS-05)` (`RV-003`).
   - Session `qlns01`: `GET /api/hr/giay-phep/sap-het-han?mocNgay=90` → `200`.
3. **Kiểm tra trình duyệt thật (`browser` subagent trên `http://127.0.0.1:8080`):**
   - Đăng nhập lần lượt `lt01`, `bs01`, `bs02`, `qlns01`.
   - Xác nhận trực quan: `lt01` gặp lỗi `403` trên trang Lượt khám và autocomplete bác sĩ; `bs01` gặp lỗi `403` trong dropdown đề nghị quyền nhạy cảm; `EncounterDetailPage` không có UI cho `EMR-22, 27, 28`, ẩn `lichSuTruoc`, gán cứng đơn thuốc 1 dòng, modal/tab mất CSS (`RV-011`) và hiện `0.75%..0.79%` ở bảng gợi ý ICD-10 (`RV-013`); `qlns01` mở modal sửa `NV0001` thấy `diaChi` bị xóa trắng (`RV-010`).

---

## 5. Kết luận về Độ Tin cậy Kiểm thử

| Chỉ số | Báo cáo Agent trước | Thực tế kiểm chứng độc lập |
|---|---|---|
| Test tự động chạy xanh | `11/11` backend + `7/7` E2E | Xác nhận chạy xanh (`11/11` & `7/7`), **0 fail**. |
| Mức độ bao phủ thực chất `71` UC | Tuyên bố `71/71 PASSED` | **Phóng đại quá mức.** E2E `7/7` chỉ mở trang xem (không thao tác ghi), còn backend gộp 71 UC vào 11 hàm happy-path nên lọt **8 lỗi `HIGH`** và nhiều thiếu sót luồng phụ/ngoại lệ. |
| Cần làm tiếp | Chưa đủ làm bằng chứng UAT | Phải mở rộng backend negative tests (`DA_KHOA`, `REQUIRES_NEW` HR→SYS lỗi thật, `QUA_HAN` 30p/10p, `prod` profile, SHA-256) và viết Playwright E2E **thực sự bấm submit** cho từng vai trò (`lt01`, `bs02`, `dd01`, `ktv01`, `bs01`, `bgd01`, `qlns01`, `qlhs01`, `qtht01`). |
