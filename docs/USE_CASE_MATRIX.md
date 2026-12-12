# USE_CASE_MATRIX — Ma trận Theo dõi 71 Use Case SmartHMS V2

Tài liệu này theo dõi trạng thái triển khai và kiểm thử của đúng **71 Use Case** thuộc phạm vi lập trình (`36` EMR + `19` HR + `16` SYS). Các API `GET` tra cứu/chi tiết phụ trợ theo `TD-ISS-03` (`DEV-005`) phục vụ hiển thị/autocomplete không được tính thêm thành UC mới.

---

## 1. Tổng hợp Trạng thái (Release V2 Sau Final Targeted Fix · `71/71` UC)

> **Phân biệt rõ trạng thái kiểm chứng (Trung thực, không gộp):**
> - **Đã triển khai (`IMPLEMENTED`):** **`71 / 71`** (`36` EMR + `19` HR + `16` SYS).
> - **Đã tự kiểm thử tự động (`PASSED`):** **`18/18` Backend Integration & Regression Tests** (Testcontainers PostgreSQL 17.2 + Flyway `V1..V5`), **`npm run build`**, **`11/11` Playwright E2E** trên stack Docker cô lập.
> - **Đã review độc lập (`docs/regression-review/`):** **`69/71` UC** đạt `FULLY_IMPLEMENTED` tại đợt hậu kiểm độc lập; riêng **`UC-EMR-12`** và **`UC-EMR-26`** (cùng `NRV-001..NRV-005`) được khắc phục bổ sung ở đợt [FINAL_FIX_STATUS.md](final-fix/FINAL_FIX_STATUS.md) và đã qua tự kiểm thử hồi quy của Coding Agent, **chưa** mở vòng review độc lập thứ ba.
> - **UAT của thành viên nhóm:** **Chưa thực hiện** — giữ trống tại [TEAM_UAT_CHECKLIST.md](regression-review/TEAM_UAT_CHECKLIST.md).
> - **Tích hợp mô phỏng (`TD-ISS-05`):** Gợi ý ICD-10 tất định (`UC-EMR-36`), `LIS/PACS`, `Đơn thuốc QG`, `BHYT/VNeID`, `ADM` tiếp nhận tối thiểu, tồn kho `PHA` fallback `"Chưa rõ tồn"`, chữ ký re-auth + SHA-256, OTP `UC-SYS-03` (`prod` ẩn preview).

| Module | Tổng UC | `NOT_STARTED` | `IN_PROGRESS` | `IMPLEMENTED` | `BLOCKED` | Kiểm thử `PASSED` |
|---|---:|---:|---:|---:|---:|---:|
| **EMR** (`UC-EMR-01..36`) | **36** | 0 | 0 | 36 | 0 | 36 |
| **HR** (`UC-HR-01..19`) | **19** | 0 | 0 | 19 | 0 | 19 |
| **SYS** (`UC-SYS-01..13, 15, 16, 20`) | **16** | 0 | 0 | 16 | 0 | 16 |
| **Tổng cộng** | **71** | **0** | **0** | **71** | **0** | **71** |

> **Quy ước trạng thái:**
> - **Implementation:** `NOT_STARTED` | `IN_PROGRESS` | `IMPLEMENTED` | `BLOCKED`
> - **Kiểm thử:** `NOT_RUN` | `PASSED` | `FAILED` | `BLOCKED`
> - **Phạm vi vai trò (`IV.1`):** `R` (Riêng/Phụ trách), `K` (Khoa/Phòng), `V` (Toàn viện), `V4` (Bốn mắt), `T` (Tạm thời 4h), `P` (Theo phân công/tài khoản riêng trong bảng `IV.2.*`), `X` (Toàn quyền theo vai trò trong bảng `IV.2.*`), `D` (Duyệt bốn mắt).

---

## 2. Module EMR — Khám bệnh và Bệnh án Điện tử (`36` UC)

Nguồn: `III.2.5_EMR_Phan_tich.docx`, `IV.2.5_EMR_Thiet_ke.docx`, `IV.1` Phụ lục A, `TECHNICAL_DECISIONS.md`.

| Mã & Tên UC | Vai trò / Quyền (`IV.2.5`) | Màn hình | API chính (`IV.2.5`) | Business Rule | Milestone | Trạng thái Code | Trạng thái Test | Test / Bằng chứng | Ghi chú phụ thuộc / Mô phỏng |
|---|---|---|---|---|---|---|---|---|---|
| `UC-EMR-01` Xem danh sách lượt khám của khoa/phòng | `BS (P), ĐD (P), TK (P)` | `MH-EMR-01` | `GET /api/emr/luot-kham` | `BR-EMR-01, 15` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` | Lọc theo phạm vi `R/K`; tra cứu `PAT` |
| `UC-EMR-02` Mở lượt khám cho người bệnh | `LT (X), BS (P), ĐD (P)` | `MH-EMR-02` | `POST /api/emr/luot-kham` | `BR-EMR-02, 15` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `CrossModuleAndRiskTest` | `NOI-HR-EMR-01` (check giấy phép BS); `NOI-PAT-EMR-01`; `NOI-APT-EMR-01` fallback |
| `UC-EMR-03` Cập nhật trạng thái lượt khám (gọi vào, vắng, hủy) | `BS (P), ĐD (P)` | `MH-EMR-01` | `PATCH /api/emr/luot-kham/{id}/trang-thai` | `BR-EMR-01, 03` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | `NOI-EMR-APT-01` adapter tối thiểu/hàng chờ |
| `UC-EMR-04` Ghi sinh hiệu | `BS (P), ĐD (P)` | `MH-EMR-03` | `POST /api/emr/luot-kham/{id}/sinh-hieu` | `BR-EMR-04, 15` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | `NOI-IOT-EMR-01` fallback nhập tay; tự phát cảnh báo `EMR-25` |
| `UC-EMR-05` Xem diễn biến sinh hiệu | `BS (P), ĐD (P), TK (P)` | `MH-EMR-03` | `GET /api/emr/luot-kham/{id}/sinh-hieu` | `BR-EMR-01, 15` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` | Bao gồm bản đã thay thế đánh dấu xem lại |
| `UC-EMR-06` Ghi bệnh sử và kết quả khám | `BS (P), TK (P)` | `MH-EMR-04` | `POST /api/emr/luot-kham/{id}/benh-su` | `BR-EMR-01, 14, 18` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | Tạo phiên bản mới bất biến khi sửa; chặn sửa khi bệnh án đã khóa |
| `UC-EMR-07` Ghi chẩn đoán theo ICD-10 | `BS (P)` | `MH-EMR-05` | `POST /api/emr/luot-kham/{id}/chan-doan`; đổi chẩn đoán chính qua `POST /api/emr/chan-doan/{id}/huy` kèm lý do rồi tạo bản chính thay thế | `BR-EMR-05, 06` | `M4-4A` | `IMPLEMENTED` | `PENDING ACCEPTANCE` | `EmrModuleIntegrationTest` | `NOI-HR-EMR-01`; chẩn đoán kèm; một chẩn đoán chính còn hiệu lực; tìm ICD-10 gợi ý |
| `UC-EMR-08` Xác nhận chẩn đoán | `BS (P)` | `MH-EMR-05` | `POST /api/emr/chan-doan/{id}/xac-nhan` | `BR-EMR-03, 05` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | Bắt buộc có chẩn đoán chính ICD-10 |
| `UC-EMR-09` Xem lịch sử khám của người bệnh | `BS (P), TK (P)` | `MH-EMR-06` | `GET /api/emr/nguoi-benh/{id}/lich-su` | `BR-EMR-01, 15` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | Đọc `tblNguoiBenh`, `tblChanDoan`, `tblDonThuoc` + ghi `tblNhatKy` |
| `UC-EMR-10` Tạo chỉ định cận lâm sàng | `BS (P)` | `MH-EMR-07` | `POST /api/emr/luot-kham/{id}/chi-dinh-cls` | `BR-EMR-03, 06` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `CrossModuleAndRiskTest` | `NOI-HR-EMR-01`; đọc `tblDichVu` (`BIL`); `NOI-EMR-LIS-01` hàng chờ mô phỏng |
| `UC-EMR-11` Hủy chỉ định cận lâm sàng | `BS (P)` | `MH-EMR-07` | `POST /api/emr/chi-dinh/{id}/huy` | `BR-EMR-07` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `CrossModuleAndRiskTest` | Chỉ hủy trước khi hoàn thành; ghi lý do |
| `UC-EMR-12` Cập nhật tiến độ chỉ định | `KTV (P)` | `MH-EMR-08` | `PATCH /api/emr/chi-dinh/{id}/tien-do` | `BR-EMR-07` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `RemediationRegressionTest`, `m4-emr.spec.ts` | Phạm vi khoa thực hiện CLS; chặn sửa trên `DA_KHOA`/`DA_HUY` và chặn chuyển ngược sau `HOAN_THANH` (`NRV-001`) |
| `UC-EMR-13` Trả kết quả cận lâm sàng | `KTV (P)` | `MH-EMR-09` | `POST /api/emr/chi-dinh/{id}/ket-qua` | `BR-EMR-08, 09` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` | `NOI-LIS-EMR-01` mô phỏng + nhập tay fallback; tự tạo cảnh báo `EMR-15` |
| `UC-EMR-14` Xem kết quả cận lâm sàng | `BS (P), ĐD (P), TK (P)` | `MH-EMR-07` | `GET /api/emr/luot-kham/{id}/ket-qua` | `BR-EMR-01, 08, 15` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` | Đánh dấu kết quả mới/đã đọc |
| `UC-EMR-15` *(M)* Xác nhận cảnh báo kết quả nguy kịch | `BS (P), TK (P)` | `MH-EMR-10` | `POST /api/emr/canh-bao/{id}/xac-nhan` | `BR-EMR-09` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `RemediationRegressionTest`, `m4-emr.spec.ts` | **Hạn `30` phút** (`TD-CON-03` / `DEV-003`); quá hạn phát `tblThongBao` chống trùng; dùng DTO CLS riêng (`DEV-002`) |
| `UC-EMR-16` Lập đơn thuốc | `BS (P)` | `MH-EMR-11` | `POST /api/emr/luot-kham/{id}/don-thuoc` | `BR-EMR-06, 10, 11` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` | `NOI-PAT-EMR-01` check `tblDiUng`; `NOI-PHA-EMR-01` tra `tblThuoc`/`tblLoThuoc` |
| `UC-EMR-17` Phát hành đơn thuốc | `BS (P)` | `MH-EMR-11` | `POST /api/emr/don-thuoc/{id}/phat-hanh` | `BR-EMR-10, 11, 18` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | `NOI-HR-EMR-01`; `NOI-EMR-PHA-01` + Đơn thuốc QG mô phỏng (`TD-ISS-05`) |
| `UC-EMR-18` Hủy đơn thuốc | `BS (P)` | `MH-EMR-11` | `POST /api/emr/don-thuoc/{id}/huy` | `BR-EMR-12` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `CrossModuleAndRiskTest` | Ghi lý do, đánh dấu hủy mềm (`DA_HUY`) |
| `UC-EMR-19` Kết thúc lượt khám ngoại trú | `BS (P)` | `MH-EMR-12` | `POST /api/emr/luot-kham/{id}/ket-thuc` | `BR-EMR-03, 05` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | Kiểm tra đủ chẩn đoán; lặp thao tác trên lượt `HOAN_THANH` trả snapshot đã lưu, không sửa kết luận hoặc tạo lại event ID BIL/APT; `NOI-EMR-BIL-01` / `NOI-EMR-APT-02` adapter tối thiểu |
| `UC-EMR-20` Chỉ định nhập viện, chuyển thông tin sang bệnh án nội trú | `BS (P), ĐD (P)` | `MH-EMR-12` | `POST /api/emr/luot-kham/{id}/nhap-vien` | `BR-EMR-02, 06` | `M4-4C` | `IMPLEMENTED` | `PASSED` | `CrossModuleAndRiskTest` | `NOI-EMR-ADM-01` hàng chờ/adapter tối thiểu tới `ADM` |
| `UC-EMR-21` Ra y lệnh nội trú | `BS (P), TK (P)` | `MH-EMR-13` | `POST /api/emr/luot-kham/{id}/y-lenh` | `BR-EMR-06, 17, 18` | `M4-4C` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` | `NOI-HR-EMR-01`; sinh lịch `tblLanThucHienYLenh` |
| `UC-EMR-22` Hội chẩn ca bệnh | `BS (P), TK (P)` | `MH-EMR-14` | `POST /api/emr/luot-kham/{id}/hoi-chan` | `BR-EMR-13, 18` | `M4-4C` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `remediation-e2e.spec.ts` | Ghi phiếu, chữ ký re-auth SHA-256 & kết luận hội chẩn trên UI |
| `UC-EMR-23` Xác nhận thực hiện y lệnh | `ĐD (P)` | `MH-EMR-15` | `POST /api/emr/lan-thuc-hien/{id}/xac-nhan` | `BR-EMR-01, 17` | `M4-4C` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` | Theo giờ/giường/khoa của ĐD |
| `UC-EMR-24` Ghi phiếu chăm sóc | `ĐD (P)` | `MH-EMR-16` | `POST /api/emr/luot-kham/{id}/phieu-cham-soc` | `BR-EMR-01, 15` | `M4-4C` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | Nhận định, can thiệp, đánh giá |
| `UC-EMR-25` *(M)* Xử lý cảnh báo sinh hiệu bất thường | `BS (P), ĐD (P)` | `MH-EMR-10` | `POST /api/emr/canh-bao/{id}/xu-ly` | `BR-EMR-04` | `M4-4B` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `RemediationRegressionTest`, `m4-emr.spec.ts`, `remediation-e2e.spec.ts` | **Hạn `10` phút** (`TD-CON-03` / `DEV-003`); quá hạn phát `tblThongBao` báo BS trực; modal chọn thực tế |
| `UC-EMR-26` Giao ca điều dưỡng | `ĐD (P), TK (P)` | `MH-EMR-17` | `POST /api/emr/giao-ca` | `BR-EMR-01` | `M4-4C` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `RemediationRegressionTest`, `remediation-e2e.spec.ts` | Lập & xác nhận nhận ca theo khoa; xác thực toàn bộ lượt khám thuộc khoa giao ca & rollback nếu sai (`NRV-002`) |
| `UC-EMR-27` Lập giấy ra viện và tóm tắt bệnh án | `BS (P)` | `MH-EMR-18` | `POST /api/emr/luot-kham/{id}/giay-ra-vien` | `BR-EMR-13, 18` | `M4-4C` | `IMPLEMENTED` | `PASSED` | `CrossModuleAndRiskTest`, `RemediationRegressionTest`, `remediation-e2e.spec.ts` | `NOI-ADM-EMR-01` adapter tối thiểu; ký re-auth SHA-256 trên UI |
| `UC-EMR-28` Lập giấy chuyển tuyến | `BS (P), TK (D)` | `MH-EMR-19` | `POST /api/emr/luot-kham/{id}/giay-chuyen-tuyen` | `BR-EMR-06, 18` | `M4-4C` | `IMPLEMENTED` | `PASSED` | `CrossModuleAndRiskTest`, `RemediationRegressionTest`, `remediation-e2e.spec.ts` | Tra cơ sở KCB từ `SYS-16`; `TK (D)` duyệt V4 trên UI |
| `UC-EMR-29` Trình ký bệnh án | `BS (P)` | `MH-EMR-20` | `POST /api/emr/benh-an/{id}/trinh-ky` | `BR-EMR-13, 18` | `M4-4D` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | `NOI-HR-EMR-01`; ký điện tử re-auth mô phỏng (`TD-ISS-05`) |
| `UC-EMR-30` Duyệt và khóa bệnh án | `TK (D)` | `MH-EMR-20` | `POST /api/emr/benh-an/{id}/khoa` | `BR-EMR-13, 14, 18` | `M4-4D` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | Bốn mắt `V4` (TK ≠ BS lập); ký re-auth mô phỏng; khóa sửa |
| `UC-EMR-31` Lập bổ sung bệnh án đã khóa | `BS (P)` | `MH-EMR-21` | `POST /api/emr/benh-an/{id}/ban-bo-sung` | `BR-EMR-14` | `M4-4D` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | Không sửa trực tiếp bản đã khóa (`TT 13/2025`) |
| `UC-EMR-32` Xác nhận bổ sung bệnh án | `TK (D), QLHS (D)` | `MH-EMR-21` | `POST /api/emr/ban-bo-sung/{id}/xac-nhan` | `BR-EMR-14` | `M4-4D` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | Bốn mắt `V4` với người lập bổ sung |
| `UC-EMR-33` Tra cứu, cho mượn bệnh án | `BS (P), TK (P), QLHS (D)` | `MH-EMR-22` | `POST /api/emr/phieu-muon` | `BR-EMR-15, 19` | `M4-4D` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` | Theo dõi hạn trả, duyệt V4, thu hồi, ghi audit |
| `UC-EMR-34` *(M)* Mở hồ sơ khẩn cấp | `BS (T), TK (P)` | `MH-EMR-23` | `POST /api/emr/quyen-khan-cap` | `BR-EMR-15, 16` | `M4-4D` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `CrossModuleAndRiskTest` | Phạm vi **`T` (4 giờ)** (`TD-CON-04` / `DEV-004`), lý do ≥ 10 ký tự + re-auth |
| `UC-EMR-35` Xem nhật ký truy cập bệnh án | `BGĐ (X), QLHS (X)` | `MH-EMR-24` | `GET /api/emr/nhat-ky-truy-cap` | `BR-EMR-15` | `M4-4D` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest`, `m4-emr.spec.ts` | Thống nhất trả `Trang<NhatKyPhanHoi>` (`DEV-002`); `NOI-SYS-EMR-01` |
| `UC-EMR-36` *(M)* Gợi ý mã ICD-10 từ bệnh sử | `BS (P)` | `MH-EMR-05` | `POST /api/emr/luot-kham/{id}/goi-y-icd` | `BR-EMR-05, 21` | `M4-4A` | `IMPLEMENTED` | `PASSED` | `EmrModuleIntegrationTest` | **AI tất định mô phỏng** (`TD-ISS-05`): rule/keyword ICD-10, bắt buộc BS chọn/xác nhận |

---

## 3. Module HR — Quản lý Nhân sự (`19` UC)

Nguồn: `III.2.2_HR_Phan_tich.docx`, `IV.2.2_HR_Thiet_ke.docx`, `IV.1` Phụ lục A, `TECHNICAL_DECISIONS.md`.

| Mã & Tên UC | Vai trò / Quyền (`IV.2.2`) | Màn hình | API chính (`IV.2.2`) | Business Rule | Milestone | Trạng thái Code | Trạng thái Test | Test / Bằng chứng | Ghi chú phụ thuộc / Quyết định |
|---|---|---|---|---|---|---|---|---|---|
| `UC-HR-01` Tìm, lọc danh sách nhân viên | `TK (P), BGĐ (X), QLNS (X)` | `MH-HR-01` | `GET /api/hr/nhan-vien` | `BR-HR-12, 15` | `M3-3A` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Che một phần CCCD với `TK`; tìm có dấu/không dấu |
| `UC-HR-02` Thêm hồ sơ nhân viên | `QLNS (X)` | `MH-HR-02` | `POST /api/hr/nhan-vien` | `BR-HR-01, 13` | `M3-3A` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest` | Tạo đồng thời `tblQuaTrinhCongTac` ban đầu |
| `UC-HR-03` Cập nhật hồ sơ nhân viên | `QLNS (X)` | `MH-HR-02` | `PUT /api/hr/nhan-vien/{id}` | `BR-HR-01, 08, 13` | `M3-3A` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest` | Optimistic locking `phienBan` |
| `UC-HR-04` Xóa hồ sơ nhập nhầm | `QLNS (X)` | `MH-HR-02` | `DELETE /api/hr/nhan-vien/{id}` | `BR-HR-02` | `M3-3A` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest` | Chặn xóa nếu đã có tài khoản/hồ sơ/dữ liệu phát sinh |
| `UC-HR-05` Xem hồ sơ, quá trình công tác, lịch sử trạng thái | `TK (P), BGĐ (X), QLNS (X)` | `MH-HR-03` | `GET /api/hr/nhan-vien/{id}` | `BR-HR-12` | `M3-3A` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Tổng hợp quá trình công tác, hợp đồng, giấy phép, đào tạo |
| `UC-HR-06` Quản lý hợp đồng lao động | `QLNS (X)` | `MH-HR-04` | `POST /api/hr/nhan-vien/{id}/hop-dong` | `BR-HR-13, 16` | `M3-3B` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Hỗ trợ lưu, gia hạn, chấm dứt hợp đồng |
| `UC-HR-07` Thêm, sửa khoa phòng | `QLNS (X)` | `MH-HR-05` | `POST /api/hr/khoa-phong` | `BR-HR-03, 13` | `M3-3A` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Bảng dùng chung bởi `EMR` và `SYS` |
| `UC-HR-08` Ngừng hoạt động khoa phòng | `QLNS (X)` | `MH-HR-05` | `POST /api/hr/khoa-phong/{id}/ngung` | `BR-HR-03` | `M3-3A` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest` | Kiểm tra còn nhân viên đang làm trước khi ngừng |
| `UC-HR-09` Quản lý vị trí việc làm | `QLNS (X)` | `MH-HR-06` | `POST /api/hr/vi-tri` | `BR-HR-14` | `M3-3A` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Gắn cờ `canGiayPhep` và vai trò mặc định |
| `UC-HR-10` Ghi giấy phép hành nghề | `QLNS (X)` | `MH-HR-07` | `POST /api/hr/nhan-vien/{id}/giay-phep` | `BR-HR-04` | `M3-3B` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest` | Trạng thái khởi tạo `CHO_XAC_MINH` |
| `UC-HR-11` Xác minh, thu hồi giấy phép hành nghề | `QLNS (X)` | `MH-HR-07` | `POST /api/hr/giay-phep/{id}/xac-minh` | `BR-HR-04, 05` | `M3-3B` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Hỗ trợ `DA_XAC_MINH`, **`TU_CHOI`** (`TD-ISS-04`/`DEV-001`), `THU_HOI`; `NOI-HR-EMR-01` |
| `UC-HR-12` Xem giấy phép sắp hết hạn | `TK (P), QLNS (X)` | `MH-HR-08` | `GET /api/hr/giay-phep/sap-het-han` | `BR-HR-05` | `M3-3B` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Đọc ngưỡng **`90, 30, 7` ngày** từ `tblThamSo` (`DEV-003`) |
| `UC-HR-13` Ghi đào tạo liên tục | `QLNS (X)` | `MH-HR-09` | `POST /api/hr/nhan-vien/{id}/dao-tao` | `BR-HR-04, 13` | `M3-3B` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Cộng dồn số tiết CME theo kỳ |
| `UC-HR-14` Soạn quyết định nhân sự | `QLNS (X)` | `MH-HR-10` | `POST /api/hr/quyet-dinh` | `BR-HR-07, 08` | `M3-3C` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Trạng thái chờ duyệt |
| `UC-HR-15` Duyệt quyết định nhân sự | `BGĐ (D)` | `MH-HR-10` | `POST /api/hr/quyet-dinh/{id}/duyet` | `BR-HR-06, 08, 09, 11` | `M3-3C` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest` | Bốn mắt `V4`; cập nhật trạng thái nhân sự + phát `tblSuKienNhanSu` (`NOI-HR-SYS-01`) |
| `UC-HR-16` Thu hồi quyết định nhân sự | `BGĐ (D)` | `MH-HR-10` | `POST /api/hr/quyet-dinh/{id}/thu-hoi` | `BR-HR-07` | `M3-3C` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest` | Ghi lý do thu hồi |
| `UC-HR-17` Ghi khen thưởng, kỷ luật | `BGĐ (X), QLNS (X)` | `MH-HR-11` | `POST /api/hr/nhan-vien/{id}/khen-thuong-ky-luat` | `BR-HR-13` | `M3-3C` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Lưu quyết định & tệp đính kèm |
| `UC-HR-18` Điều chuyển công tác | `QLNS (X)` | `MH-HR-12` | `POST /api/hr/nhan-vien/{id}/dieu-chuyen` | `BR-HR-10, 11` | `M3-3C` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest` | Cập nhật `tblQuaTrinhCongTac` + phát sự kiện `DIEU_CHUYEN` (`NOI-HR-SYS-01`, `NOI-HR-SCH-01`) |
| `UC-HR-19` Xem báo cáo nhân lực | `BGĐ (X), QLNS (X)` | `MH-HR-13` | `GET /api/hr/bao-cao/nhan-luc` | `BR-HR-12, 15` | `M3-3C` | `IMPLEMENTED` | `PASSED` | `HrModuleIntegrationTest`, `m3-hr.spec.ts` | Thống kê theo khoa, vị trí, trạng thái, xuất báo cáo |

---

## 4. Module SYS — Quản trị Hệ thống & Hạ tầng Dùng chung (`16` UC trong phạm vi)

Nguồn: `III.2.10_SYS_Phan_tich.docx`, `IV.2.10_SYS_Thiet_ke.docx`, `IV.1` Phụ lục A, `TECHNICAL_DECISIONS.md`.  
*(Các UC `UC-SYS-14, 17, 18, 19` thuộc `OUT_OF_SCOPE` / `DEFERRED` theo `TD-ISS-02`, không đưa vào 71 UC).*

| Mã & Tên UC | Vai trò / Quyền (`IV.2.10`) | Màn hình | API chính (`IV.2.10`) | Business Rule | Milestone | Trạng thái Code | Trạng thái Test | Test / Bằng chứng | Ghi chú phụ thuộc / Quyết định |
|---|---|---|---|---|---|---|---|---|---|
| `UC-SYS-01` Đăng nhập | `ND (P)` | `MH-SYS-01` | `POST /api/sys/dang-nhap` | `BR-SYS-02, 03, 10` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | BCrypt; khóa 5 lần sai; cookie `HttpOnly`+`SameSite=Strict`+CSRF (`TD-PS-CON-01/04`) |
| `UC-SYS-02` Đăng xuất, đổi mật khẩu | `ND (P)` | `MH-SYS-02` | `POST /api/sys/tai-khoan/doi-mat-khau` | `BR-SYS-02, 10` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | Hủy phiên hiện tại/cũ và cập nhật `phaiDoiMatKhau = false` |
| `UC-SYS-03` Lấy lại mật khẩu | `ND (P)` | `MH-SYS-03` | `POST /api/sys/lay-lai-mat-khau` | `BR-SYS-02, 04` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `ProdProfileSecurityTest` | OTP mô phỏng/audit nội bộ trong `demo`; ẩn hoàn toàn trong profile `prod` (`RV-008`) |
| `UC-SYS-04` Xem tài khoản của tôi | `ND (P)` | `MH-SYS-02` | `GET /api/sys/tai-khoan/cua-toi` | `BR-SYS-03, 10` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest` | Xem vai trò, khoa phụ trách, phiên đang mở (hạn 30 phút) |
| `UC-SYS-05` Tạo tài khoản từ hồ sơ nhân sự | `QTHT (X)` | `MH-SYS-04` | `POST /api/sys/tai-khoan` | `BR-SYS-01, 02, 07` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | Gắn 1-1 `tblNhanVien`; `NOI-HR-SYS-01` |
| `UC-SYS-06` Quản lý vai trò | `QTHT (X)` | `MH-SYS-05` | `POST /api/sys/vai-tro` | `BR-SYS-05` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | Chặn `ROLE_QTHT` mở rộng sang nghiệp vụ EMR/HR (`PQ-04`) |
| `UC-SYS-07` Phân quyền cho vai trò | `QTHT (X)` | `MH-SYS-06` | `PUT /api/sys/vai-tro/{id}/quyen` | `BR-SYS-05, 06` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | Lưới mã quyền × phạm vi `R, K, V, V4, T` |
| `UC-SYS-08` Gán vai trò cho tài khoản | `QTHT (X)` | `MH-SYS-07` | `POST /api/sys/tai-khoan/{id}/vai-tro` | `BR-SYS-05, 06, 07` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | Kèm `tblKhoaPhong`, từ ngày/đến ngày, lý do thu hồi |
| `UC-SYS-09` Đề nghị quyền nhạy cảm | `TK (P)` | `MH-SYS-08` | `POST /api/sys/yeu-cau-quyen` | `BR-SYS-06` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | Nêu nhân viên, mã quyền, phạm vi, thời hạn, lý do |
| `UC-SYS-10` Duyệt quyền nhạy cảm | `BGĐ (D), QTHT (X)` | `MH-SYS-08` | `POST /api/sys/yeu-cau-quyen/{id}/duyet` | `BR-SYS-06, 07` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | Bốn mắt `V4`; duyệt tự động kích hoạt `tblGanVaiTro` |
| `UC-SYS-11` Khóa, mở tài khoản | `QTHT (X)` | `MH-SYS-04` | `POST /api/sys/tai-khoan/{id}/khoa` | `BR-SYS-08, 10` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest` | Khóa lập tức hủy toàn bộ phiên đang mở |
| `UC-SYS-12` Xử lý sự kiện nhân sự gửi lỗi | `QTHT (X)` | `MH-SYS-09` | `POST /api/sys/su-kien-nhan-su/{id}/ap-dung` | `BR-SYS-08, 09` | `M2` *(nối M3)* | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest` | Xử lý tay sự kiện HR→SYS lỗi (`NOI-HR-SYS-01`; kiểm chứng nối HR tại M3) |
| `UC-SYS-13` Tra cứu, xuất nhật ký thao tác | `BGĐ (X)` | `MH-SYS-10` | `GET /api/sys/nhat-ky` | `BR-SYS-10, 11, 12` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | `tblNhatKy` bất biến (append-only); `NOI-SYS-EMR-01` |
| `UC-SYS-15` Cấu hình tham số chung | `QTHT (X)` | `MH-SYS-12` | `PUT /api/sys/tham-so/{id}` | `BR-SYS-02, 03` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | Gồm giới hạn hợp lệ, người sửa, lý do & các tham số `DEV-003` |
| `UC-SYS-16` Quản lý danh mục dùng chung | `QTHT (X)` | `MH-SYS-13` | `POST /api/sys/danh-muc/nhap` | `BR-SYS-07, 10` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`, `m2-sys.spec.ts` | Cơ sở KCB, dân tộc, nghề nghiệp... phục vụ `EMR` và `HR` |
| `UC-SYS-20` Rà soát quyền định kỳ | `BGĐ (X), QTHT (X)` | `MH-SYS-17` | `POST /api/sys/ra-soat-quyen` | `BR-SYS-06, 16` | `M2` | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest` | Đánh dấu thu hồi quyền nhạy cảm / tài khoản lâu không dùng |

## 5. Kiểm thử hồi quy UAT A2 / V6-V7 (2026-12-12)

| Phạm vi | Implementation | Kiểm thử lượt này | Bằng chứng / giới hạn |
|---|---|---|---|
| `UC-SYS-07` / A2 | `IMPLEMENTED` | `PASSED` | `SysModuleIntegrationTest`: ma trận BGĐ giữ DA_DUYET/ID/audit/version; thêm hoặc đổi phạm vi nhạy cảm chờ duyệt; xóa theo chênh lệch. |
| Seed A1–A10 / Flyway V1–V7 | `IMPLEMENTED` cho fixture seed | `PASSED` trên DB sạch; V7/restart `PASSED` trên clone sau V6 | `EmrModuleIntegrationTest` kiểm tra A1–A10 và hash Java/SQL A9; V7 sửa giờ tương lai của 10 UUID V3, giữ 7 sự kiện `CHO_GUI`, clone giữ checksum V6 và không chạy lại V7. Chưa có bản sao V1–V5 có UAT để so toàn bộ trước/sau V6. |
