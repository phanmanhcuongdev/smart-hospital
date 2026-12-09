# TESTING — Chiến lược và Báo cáo Kết quả Kiểm thử SmartHMS V2

Tài liệu này là kế hoạch và kết quả kiểm thử tổng hợp cho **71 Use Case** thuộc phạm vi SmartHMS V2.  
- **Đã triển khai (`IMPLEMENTED`):** **`71/71` UC** (`36` EMR, `19` HR, `16` SYS).
- **Đã tự kiểm thử tự động (`PASSED`):** **`18/18` Backend Integration & Regression Tests** trên Testcontainers PostgreSQL 17 + Flyway `V1..V5`, **`npm run build`**, **`11/11` Playwright E2E** trên stack Docker cô lập, kiểm thử trình duyệt thật và clean Docker deployment + persistence.
- **Đã review độc lập:** Đợt hậu kiểm độc lập ([REGRESSION_REPORT.md](regression-review/REGRESSION_REPORT.md)) xác minh **`69/71` UC** đạt `FULLY_IMPLEMENTED` và `20/21` finding ban đầu `VERIFIED_FIXED`; `2` UC còn lại (`UC-EMR-12`, `UC-EMR-26`) cùng `NRV-001..NRV-005` được Agent vá và tự kiểm chứng sau đó ([FINAL_FIX_STATUS.md](final-fix/FINAL_FIX_STATUS.md)).
- **UAT độc lập của thành viên nhóm (Mục 2 tầng 10):** **`Chờ thành viên nhóm review/UAT`** theo [TEAM_UAT_CHECKLIST.md](regression-review/TEAM_UAT_CHECKLIST.md) (giữ nguyên chưa điền kết quả UAT).

---

## 1. Nguyên tắc Kiểm thử & Tính độc lập Môi trường

1. **Không thay thế tiêu chí chấp nhận từng UC:** Các ca kiểm thử rủi ro cao ở mục 3 là lớp kiểm soát bổ sung, **không** thay thế tiêu chí nghiệp vụ (`BR-*`), luồng chính/thay thế/ngoại lệ của từng Use Case trong `71` UC.
2. **Cách ly môi trường dữ liệu:** Kiểm thử tự động (Integration với Testcontainers, API tests và Playwright E2E) **phải chạy trên database test / Docker project name độc lập**, tuyệt đối không xóa hoặc làm nhiễm bẩn volume database demo đang phục vụ trình diễn cho người dùng.
3. **Kiểm thử tích hợp mô phỏng (`TD-ISS-05`):** Với `UC-EMR-36` (AI ICD-10 tất định), `LIS/PACS`, `BHYT/BHXH`, `VNeID` và chữ ký điện tử re-auth, phải kiểm thử đủ **cả 3 nhánh**: kết quả mô phỏng thành công, mô phỏng thất bại/timeout (hiển thị trạng thái rõ ràng), và luồng fallback nhập/xác nhận thủ công.
4. **Trung thực ghi nhận bằng chứng:** Phân biệt rạch ròi 4 trạng thái báo cáo kết quả:
   - `Đã kiểm thử tự động` (JUnit / Testcontainers / Playwright chạy sau bản sửa cuối)
   - `Đã kiểm thử thủ công` (có kịch bản & ảnh/log xác minh)
   - `Chờ thành viên nhóm review/UAT` (bắt buộc không tự điền hộ thành viên khác)
   - `Chưa kiểm thử` (`NOT_RUN`)

---

## 2. Chiến lược 10 Tầng Kiểm thử

| Tầng / Loại kiểm thử | Công cụ / Môi trường | Phạm vi áp dụng | Thời điểm thực hiện |
|---|---|---|---|
| **1. Unit Test** | JUnit 5, Mockito | Business rule `BR-EMR-*`, `BR-HR-*`, `BR-SYS-*`, logic tính cảnh báo/mask CCCD/gợi ý ICD-10 tất định | Ngay trong mỗi slice M2–M4 |
| **2. Migration, Seed & Persistence Test** | Flyway + PostgreSQL 17 container | `V1` (122 bảng), `V2` (37.962 dòng seed), `V3` (`TU_CHOI`, `tblThamSo`, neo ngày demo `Asia/Ho_Chi_Minh`); restart/rebuild không seed trùng, không tự đột biến ngày, không mất dữ liệu | M1 và tái xác minh ở M6–M7 |
| **3. Integration Test (DB thật)** | JUnit + **Testcontainers PostgreSQL 17** | Truy vấn JPA camelCase có dấu ngoặc kép, khóa ngoại 122 bảng, `@Transactional`, optimistic locking `phienBan`, `tblNhatKy` append-only | Song song từng slice M2–M5 |
| **4. API Contract Test** | Spring `MockMvc` / REST Assured | Validation đầu vào, DTO `*YeuCau`/`*PhanHoi`, mã HTTP (`200/201/400/401/403/404/409`), thông báo lỗi tiếng Việt không lộ stacktrace | Song song từng slice M2–M5 |
| **5. RBAC & Data Scope Test** | JUnit Integration + API suite sinh từ Phụ lục A `IV.1` | 100% endpoint (kể cả API `GET` lookup phụ trợ `DEV-005`) với 13 vai trò, phạm vi `R/K/V/V4/T`, chống IDOR, ghi audit `TU_CHOI` | M2, M3, M4 và tổng rà soát M6 |
| **6. E2E Browser Test** | **Playwright** (trên trình duyệt thật) | Luồng người dùng đầy đủ qua Nginx `http://localhost:8080`: auth/CSRF/cookie, tìm kiếm autocomplete, cảnh báo, khóa bệnh án, HR–EMR–SYS | Theo vertical slice M2–M4 & full suite M6 |
| **7. System Test (Liên module)** | Playwright + Multi-actor test | 3 điểm nối `NOI-HR-EMR-01`, `NOI-HR-SYS-01`, `NOI-SYS-EMR-01` + lookup `PAT/PHA/BIL` + mock adapters/fallback | M5 |
| **8. Regression Test** | Full JUnit + Testcontainers + Playwright CI/CLI | Chạy lại toàn bộ suite mỗi khi sửa lỗi hoặc chỉnh UI/API giữa M3–M6 | Sau mỗi slice lớn và M6 |
| **9. Deployment Test** | `docker compose down -v && up -d --build` & `down && up -d` | Clean clone / clean volume trên đúng 3 service (`frontend`, `backend`, `postgres`), healthcheck `service_healthy`, `http://localhost:8080`, Swagger theo profile, `/actuator/health` | M1, M6 và kiểm chứng cuối M7 |
| **10. Independent UAT & Review** | Kịch bản `VI.1..VI.5` + môi trường sạch | Thành viên nhóm khác thực hiện review code độc lập & chạy UAT 71 UC theo từng vai trò | **M7** *(Ghi rõ "Chờ thành viên nhóm review/UAT" cho đến khi diễn ra thật)* |

---

## 3. Danh mục Tình huống Rủi ro Cao Bắt buộc Kiểm thử (`16` Hạng mục)

| Mã rủi ro | Kịch bản kiểm thử ưu tiên | Mức kiểm thử bắt buộc | Kết quả kỳ vọng |
|---|---|---|---|
| `RISK-01` | Bác sĩ có giấy phép hành nghề **hết hạn**, **`TU_CHOI`** (`DEV-001`) hoặc **`THU_HOI`** | `Đã kiểm thử tự động` (`CrossModuleAndRiskTest`, `HrModuleIntegrationTest`) | EMR chặn mở lượt khám (`EMR-02`), chẩn đoán (`EMR-08`), chỉ định (`EMR-10`), ký đơn (`EMR-17`), ra y lệnh (`EMR-21`), trình ký (`EMR-29`) qua `NOI-HR-EMR-01` |
| `RISK-02` | Nhân viên chuyển trạng thái **nghỉ việc** hoặc **đình chỉ** qua `UC-HR-15` | `Đã kiểm thử tự động` (`HrModuleIntegrationTest`) | `HR` phát `tblSuKienNhanSu` (`NOI-HR-SYS-01`); `SYS` tự động khóa tài khoản |
| `RISK-03` | Phiên đăng nhập đang mở bị **thu hồi ngay** sau thay đổi nhân sự (nghỉ việc/đình chỉ/điều chuyển khoa) | `Đã kiểm thử tự động` (`HrModuleIntegrationTest`) | Request kế tiếp của phiên cũ bị từ chối (`401`/`403`), vai trò khoa cũ bị thu hồi khi điều chuyển (`UC-HR-18`) |
| `RISK-04` | Truy cập/sửa bệnh án, lượt khám, nhân sự **ngoài phạm vi `R/K`** hoặc đoán `UUID` (IDOR) | `Đã kiểm thử tự động` (`SysModuleIntegrationTest`, `HrModuleIntegrationTest`, `EmrModuleIntegrationTest`) | Trả HTTP `403`, không rò dữ liệu và ghi bản ghi `TU_CHOI` vào `tblNhatKy` |
| `RISK-05` | Lợi dụng **API `GET` lookup phụ trợ** (`TD-ISS-03` / `DEV-005`) để đọc vượt quyền danh sách người bệnh/nhân viên/hồ sơ | `Đã kiểm thử tự động` (`SysModuleIntegrationTest`, `CrossModuleAndRiskTest`) | Mọi endpoint phụ trợ bắt buộc kiểm tra mã quyền + phạm vi; `ROLE_QTHT` bị chặn khỏi dữ liệu nghiệp vụ EMR/HR (`PQ-04`) |
| `RISK-06` | Kê đơn thuốc khi người bệnh có **dị ứng hoạt chất** (`tblDiUng`, `BR-EMR-11`) | `Đã kiểm thử tự động` (`EmrModuleIntegrationTest`) | Chặn HTTP `400` nếu thiếu lý do giữ thuốc dị ứng (`UC-EMR-16`) |
| `RISK-07` | **Người lập tự duyệt** (`V4` bốn mắt) ở quyết định nhân sự (`HR-15`), khóa bệnh án (`EMR-30`), bổ sung (`EMR-32`), chuyển tuyến (`EMR-28`), quyền nhạy cảm (`SYS-10`) | `Đã kiểm thử tự động` (`SysModuleIntegrationTest`, `HrModuleIntegrationTest`, `EmrModuleIntegrationTest`) | Hệ thống từ chối HTTP `403` khi người duyệt trùng người lập |
| `RISK-08` | Cố tình **sửa trực tiếp bệnh án đã khóa** sau `UC-EMR-30` | `Đã kiểm thử tự động` (`EmrModuleIntegrationTest`) | Chặn sửa trực tiếp (`400`), bắt buộc tạo bản bổ sung `UC-EMR-31` & xác nhận `UC-EMR-32` |
| `RISK-09` | **Mở hồ sơ khẩn cấp (`UC-EMR-34`)** và tự hết hạn quyền phạm vi `T` sau **4 giờ** | `Đã kiểm thử tự động` (`EmrModuleIntegrationTest`, `CrossModuleAndRiskTest`) | Bắt buộc lý do ≥ 10 ký tự + re-auth; xem được trong 4h và tự chặn `403` khi hết hạn + ghi `tblNhatKy` |
| `RISK-10` | Ngưỡng cảnh báo theo đúng **`90 / 30 / 7` ngày** (`UC-HR-12`/`BR-HR-05`), **`30` phút** CLS nguy kịch (`UC-EMR-15`), **`10` phút** sinh hiệu (`UC-EMR-25`) | `Đã kiểm thử tự động` (`FoundationSmokeTest`, `HrModuleIntegrationTest`, `EmrModuleIntegrationTest`, `m3-hr.spec.ts`, `m4-emr.spec.ts`) | Nhắc đúng mốc từ `tblThamSo`; hiển thị trạng thái quá hạn và tách riêng 2 DTO xác nhận |
| `RISK-11` | **Hai người dùng đồng thời sửa** một bản ghi hồ sơ/nhân viên/tham số | `Đã kiểm thử tự động` (`SysModuleIntegrationTest`, `HrModuleIntegrationTest`) | Giao dịch đến sau nhận `409 Conflict` (`phienBan`) |
| `RISK-12` | **Gửi trùng yêu cầu (double-submit)** trên form tạo đơn/chỉ định/duyệt/quyết định | `Đã kiểm thử tự động` (khóa nút submit trên UI + trạng thái hợp lệ phía backend) | Nút bị `disabled` khi `submitting`, backend chặn chuyển trạng thái lặp |
| `RISK-13` | Tìm kiếm **bệnh nhân/nhân viên trùng tên** (tiếng Việt có dấu & không dấu, phân trang dữ liệu lớn) | `Đã kiểm thử tự động` (`SysModuleIntegrationTest`, `HrModuleIntegrationTest`, `m2-sys.spec.ts`, `m3-hr.spec.ts`) | Autocomplete server-side + `translate(...)` không dấu PostgreSQL, che CCCD với TK |
| `RISK-14` | **Khởi động Docker lần đầu** trên máy sạch (`docker compose down -v && up -d --build`) | `Đã kiểm thử tự động` | 3 container lên Healthy; Flyway `V1..V5` chạy sạch; phục vụ tại `http://localhost:8080` |
| `RISK-15` | **Restart / Rebuild** container nhiều lần (`docker compose down && up -d`) | `Đã kiểm thử tự động` | Giữ nguyên dữ liệu và không seed trùng/tự đột biến ngày |
| `RISK-16` | **Kiểm chứng tài khoản demo & BCrypt** (`tblTaiKhoan`) + Cookie/CSRF trên `http://localhost:8080` | `Đã kiểm thử tự động` (`FoundationSmokeTest`, `SysModuleIntegrationTest`, `m2-sys/m3-hr/m4-emr.spec.ts`) | Cookie `HttpOnly`+`SameSite=Strict`; CSRF Double-Submit; 10 tài khoản đại diện các vai trò đăng nhập thực tế |

---

## 4. Tiêu chí Đạt Chuẩn Kiểm thử Trước Bàn giao (`Exit Criteria`)

- `71/71` UC đã đạt kết quả kiểm thử `PASSED` ở tầng Backend Integration (Testcontainers PostgreSQL 17: `11/11` test methods) và Playwright E2E trên trình duyệt thật (`7/7` spec tests); **0** test `FAILED` hoặc skip giả.
- `16/16` tình huống rủi ro cao ở mục 3 đạt `Đã kiểm thử tự động`.
- Phần việc độc lập (**Review code độc lập** và **UAT độc lập theo `VI.1..VI.5`**) giữ trạng thái **`Chờ thành viên nhóm review/UAT`** cho đến khi thành viên khác thực hiện thực tế.
