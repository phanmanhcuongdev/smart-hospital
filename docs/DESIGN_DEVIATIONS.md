# DESIGN_DEVIATIONS — Sổ ghi nhận khác biệt so với Thiết kế và Mockup V2

Tài liệu này ghi nhận mọi khác biệt có ý nghĩa giữa implementation/baseline kỹ thuật và tài liệu thiết kế / mockup V2 gốc theo cơ chế **Controlled Engineering Autonomy** và các quyết định đã được PM phê duyệt (xem [PRODUCT_STANDARDS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/PRODUCT_STANDARDS.md) và [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md)).

## Quy tắc ghi nhận

1. Chỉ ghi các sai khác đã được PM phê duyệt (`APPROVED / PLANNED`) hoặc đã thực sự áp dụng trong quá trình triển khai (`IMPLEMENTED / VERIFIED`); không tạo quyết định giả hay kết quả kiểm thử giả.
2. Không ghi lý do chung chung (như *"tối ưu UX"*, *"dễ lập trình"*). Lý do phải cụ thể, logic, đủ để giải thích khi bảo vệ đồ án.
3. Không sửa tài liệu hoặc mockup gốc để hợp thức hóa sai khác.
4. Mọi thay đổi ảnh hưởng đến nghiệp vụ, phân quyền, phạm vi sản phẩm hoặc quyết định thiết kế cốt lõi chưa được trao quyền phải xin xác nhận của PM trước khi thực hiện.

## Khuôn mẫu ghi nhận bắt buộc

Mỗi mục khác biệt sử dụng đúng cấu trúc 9 trường sau:

```markdown
### DEV-NNN: <Tiêu đề ngắn gọn>

1. **Mã quyết định:** DEV-NNN
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** <ví dụ: IV.4_Mockup_SmartHMS.html, IV.2.5_EMR_Thiet_ke.docx | MH-EMR-XX | UC-EMR-XX>
3. **Thiết kế ban đầu:** <Mô tả chính xác thiết kế hoặc mockup gốc quy định gì>
4. **Vấn đề phát hiện:** <Mô tả cụ thể bất hợp lý kỹ thuật, UX hoặc thiếu sót gặp phải khi triển khai>
5. **Giải pháp triển khai thực tế:** <Mô tả giải pháp đã cài đặt trong mã nguồn>
6. **Lý do lựa chọn giải pháp:** <Phân tích kỹ thuật/nghiệp vụ cụ thể cho giải pháp>
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** <Xác nhận không làm sai UC/BR/phân quyền/phạm vi; nêu tác động lên API/UI/CSDL nếu có>
8. **Đường dẫn các file source code liên quan:** <Danh sách đường dẫn file trong repo>
9. **Cách kiểm thử và kết quả xác minh:** <Lệnh test/kịch bản trình duyệt đã chạy và kết quả thực tế>
```

---

## Danh sách sai khác đã ghi nhận

> **Lưu ý trạng thái hiện tại:** Ghi nhận `DEV-001`..`DEV-010` theo cơ chế Controlled Engineering Autonomy (`VERIFIED`); `EmrPhanHoiDto.ThuocTraCuuPhanHoi.tonKhoKhaDung` và `GiayChuyenTuyenPhanHoi.nguoiLapId` được cập nhật bổ sung trong đợt Final Targeted Fix (`NRV-004`) và kiểm chứng trong `18/18` Maven + `11/11` Playwright E2E.

---

### DEV-001: Bổ sung trạng thái `TU_CHOI` cho `tblGiayPhepHanhNghe.trangThaiXacMinh` (`VERIFIED`)

1. **Mã quyết định:** `DEV-001` (Tham chiếu `TD-ISS-04`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `III.2.2_HR_Phan_tich.docx`, `IV.2.2_HR_Thiet_ke.docx`, `SmartHMS_schema.sql` | `MH-HR-07` / `MH-HR-08` | `UC-HR-11`
3. **Thiết kế ban đầu:** `IV.2.2` Bảng 3.2 và `SmartHMS_schema.sql` (`ck_tblGiayPhepHanhNghe_trangThaiXacMinh`) chỉ định nghĩa 3 giá trị: `CHO_XAC_MINH`, `DA_XAC_MINH`, `THU_HOI`.
4. **Vấn đề phát hiện:** Đặc tả `III.2.2` (`UC-HR-11`, ngoại lệ 3.1) yêu cầu khi hồ sơ không khớp bản gốc thì bấm *Từ chối*, ghi lý do và chuyển sang trạng thái *Bị từ chối*; schema SQL hiện tại sẽ chặn việc lưu trạng thái này.
5. **Giải pháp triển khai thực tế:** Bổ sung `'TU_CHOI'` qua Flyway migration `V3` sửa `CHECK` constraint và đồng bộ enum `GiayPhepHanhNghe.TrangThaiXacMinh`, logic `GiayPhepDaoTaoService` (`UC-HR-11`), UI `LicenseAlertsPage`/`EmployeeDetailPage` và test tích hợp.
6. **Lý do lựa chọn giải pháp:** Phải phản ánh đúng luồng nghiệp vụ xác minh/từ chối giấy phép hành nghề theo `III.2.2` mà không nhầm lẫn với thu hồi (`THU_HOI`) hoặc giữ nguyên `CHO_XAC_MINH`.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Bám sát đúng nghiệp vụ `UC-HR-11` và tăng tính chính xác dữ liệu; đã cập nhật DDL qua Flyway và đồng bộ toàn chuỗi Backend–Frontend–Test.
8. **Đường dẫn các file source code liên quan:**
   - `backend/src/main/resources/db/migration/V3__pm_decisions_and_demo_dates.sql`
   - `backend/src/main/java/vn/edu/ptit/smarthms/hr/domain/GiayPhepHanhNghe.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/hr/service/GiayPhepDaoTaoService.java`
   - `frontend/src/modules/hr/LicenseAlertsPage.tsx`, `EmployeeDetailPage.tsx`
9. **Cách kiểm thử và kết quả xác minh:** `HrModuleIntegrationTest` (`mvnw test` 7/7 PASS, kiểm tra chuyển trạng thái `TU_CHOI` bắt buộc lý do trên PostgreSQL 17 Testcontainers) và Playwright `m3-hr.spec.ts` (`4 passed`).

---

### DEV-002: Chuẩn hóa kiểu `UUID`, DTO `*YeuCau`/`*PhanHoi` và sửa lỗi kiểu DTO trong `IV.2.5` (`VERIFIED`)

1. **Mã quyết định:** `DEV-002` (Tham chiếu `TD-CON-01`, `TD-CON-02`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `IV.0_Khung_chung_pha_thiet_ke.docx`, `IV.2.2_HR_Thiet_ke.docx`, `IV.2.5_EMR_Thiet_ke.docx`, `IV.2.10_SYS_Thiet_ke.docx`, `SmartHMS_schema.sql` | `UC-EMR-15`, `UC-EMR-35` và các API `EMR/HR/SYS`
3. **Thiết kế ban đầu:** Một số bảng phương thức `3.xb` / sơ đồ tĩnh ghi `id: int` và hàm trả `: boolean`; riêng `IV.2.5` mục `3.4b` ghi `CanhBaoController.xacNhanCanhBaoKetQua` nhận `CanhBaoSinhHieu`, còn `UC-EMR-35` ghi `Trang BenhAnPhanHoi` (Bảng 3.30) vs `NhatKy[]` (Bảng 3.6b).
4. **Vấn đề phát hiện:** Mâu thuẫn trực tiếp với `IV.0` và `SmartHMS_schema.sql` (dùng `uuid` và DTO `*YeuCau`/`*PhanHoi`), đồng thời lỗi copy/sinh kiểu dữ liệu ở `xacNhanCanhBaoKetQua` và `UC-EMR-35` sẽ gây sai payload API và lỗi biên dịch.
5. **Giải pháp triển khai thực tế:** Thống nhất dùng `UUID` cho ID thực thể theo SQL & `IV.0`, dùng DTO `*YeuCau`/`*PhanHoi` + `ApiPhanHoi<T>`, tách DTO `XacNhanCanhBaoKetQuaYeuCau` riêng cho `xacNhanCanhBaoKetQua` (`UC-EMR-15`) và thống nhất `UC-EMR-35` trả `TrangPhanHoi<NhatKyPhanHoi>`.
6. **Lý do lựa chọn giải pháp:** Bảo đảm khớp 1-1 với kiểu `uuid` trong PostgreSQL và quy chuẩn REST/OOP của `IV.0`, loại bỏ sai sót kiểu trả về khi phân trang nhật ký audit.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Không làm sai nghiệp vụ UC hay phân quyền; chuẩn hóa hợp đồng API Backend–Frontend–OpenAPI.
8. **Đường dẫn các file source code liên quan:**
   - `backend/src/main/java/vn/edu/ptit/smarthms/sys/api/dto/SysYeuCauDto.java`, `SysPhanHoiDto.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/emr/api/dto/EmrYeuCauDto.java`, `EmrPhanHoiDto.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java`, `BenhAnHoSoBaoMatService.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/common/api/ApiPhanHoi.java`, `TrangPhanHoi.java`
   - `frontend/src/modules/emr/emrTypes.ts`, `frontend/src/modules/sys/sysTypes.ts`
9. **Cách kiểm thử và kết quả xác minh:** `SysModuleIntegrationTest`, `HrModuleIntegrationTest`, `EmrModuleIntegrationTest` (`mvnw test` 11/11 PASS) và Playwright (`7 passed`).

---

### DEV-003: Chuẩn hóa & tách tham số ngưỡng cảnh báo trong `tblThamSo` (`VERIFIED`)

1. **Mã quyết định:** `DEV-003` (Tham chiếu `TD-CON-03`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `III.2.2` (`BR-HR-05`), `III.2.5` (`BR-EMR-09`), `SmartHMS_du_lieu_mau.sql` | `UC-HR-12`, `UC-EMR-15`, `UC-EMR-25`
3. **Thiết kế ban đầu:** Seed `tblThamSo` chỉ có `CANH_BAO_GIAY_PHEP_TRUOC_NGAY = '60'` và gộp `HAN_XAC_NHAN_CANH_BAO_PHUT = '5'` (giới hạn `1–15`).
4. **Vấn đề phát hiện:** `BR-HR-05` yêu cầu nhắc hết hạn giấy phép tại `90, 30, 7` ngày; `UC-EMR-15` (`BR-EMR-09`) yêu cầu hạn xác nhận kết quả CLS nguy kịch là **`30` phút**, còn `UC-EMR-25` yêu cầu hạn xác nhận cảnh báo sinh hiệu bất thường là **`10` phút**.
5. **Giải pháp triển khai thực tế:** Bổ sung/chuẩn hóa tham số trong Flyway migration (`V3`) hỗ trợ 3 mốc `90,30,7` ngày cho giấy phép và tách riêng thời hạn xác nhận CLS nguy kịch (`HAN_XAC_NHAN_CANH_BAO_CLS_PHUT = 30`) vs sinh hiệu bất thường (`HAN_XAC_NHAN_CANH_BAO_SINH_HIEU_PHUT = 10`).
6. **Lý do lựa chọn giải pháp:** Đáp ứng chính xác nghiệp vụ `BR-HR-05`, `UC-EMR-15`, `UC-EMR-25` nhưng vẫn giữ khả năng cấu hình tham số qua `UC-SYS-15`.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Khớp đặc tả Pha III mà không hardcode trong mã Java.
8. **Đường dẫn các file source code liên quan:**
   - `backend/src/main/resources/db/migration/V3__pm_decisions_and_demo_dates.sql`
   - `backend/src/main/java/vn/edu/ptit/smarthms/hr/service/GiayPhepDaoTaoService.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java`
   - `frontend/src/modules/emr/ClsAlertsQueuePage.tsx`, `frontend/src/modules/hr/LicenseAlertsPage.tsx`
9. **Cách kiểm thử và kết quả xác minh:** Xác minh đủ 3 tham số qua `FoundationSmokeTest`, `HrModuleIntegrationTest`, `EmrModuleIntegrationTest` (`mvnw test` 11/11 PASS) và Playwright (`7 passed`).

---

### DEV-004: Thống nhất phạm vi quyền `T` (Tạm thời 4 giờ) cho `UC-EMR-34` (`VERIFIED`)

1. **Mã quyết định:** `DEV-004` (Tham chiếu `TD-CON-04`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `III.2.5_EMR_Phan_tich.docx`, `IV.1_Kien_truc_Phan_quyen_Bao_mat.docx` (Bảng 4.3, `PQ-06`, Phụ lục A), `IV.2.5_EMR_Thiet_ke.docx` | `UC-EMR-34`
3. **Thiết kế ban đầu:** Có sai lệch ký hiệu giữa `V4` (`III.2.5`), `X` (`IV.1` Phụ lục A / `IV.2.5` Bảng 3.32) và `T` (`IV.1` quy tắc `PQ-06`).
4. **Vấn đề phát hiện:** Nếu cấp quyền `X` (vĩnh viễn) cho mở hồ sơ khẩn cấp sẽ vi phạm nguyên tắc bảo mật dữ liệu bệnh án nhạy cảm và sai mục tiêu truy cập khẩn cấp có thời hạn.
5. **Giải pháp triển khai thực tế:** Cập nhật `V4__emr_scope_t.sql` (đặt `phamVi = 'T'` và tham số `QUYEN_KHAN_CAP_GIO = 4`), triển khai `PhienXacThucService` nạp động `emergencyPatientIds` còn hiệu lực từ `tblQuyenKhanCap` kết hợp `HmsUserPrincipal.coQuyenKhanCap`, bắt buộc lý do ≥ 10 ký tự + re-auth và ghi `tblNhatKy`.
6. **Lý do lựa chọn giải pháp:** Tuân thủ đúng `PQ-06` và yêu cầu bảo vệ dữ liệu cá nhân/bệnh án (`NFR-01..05`).
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Tăng an toàn bảo mật đúng nghiệp vụ `UC-EMR-34` và tự động hết hạn quyền tạm sau 4 giờ.
8. **Đường dẫn các file source code liên quan:**
   - `backend/src/main/resources/db/migration/V4__emr_scope_t.sql`
   - `backend/src/main/java/vn/edu/ptit/smarthms/common/security/PhienXacThucService.java`, `HmsUserPrincipal.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/BenhAnHoSoBaoMatService.java`
   - `frontend/src/modules/emr/MedicalRecordsArchivePage.tsx`
9. **Cách kiểm thử và kết quả xác minh:** `EmrModuleIntegrationTest` (cấp quyền `T` mở hồ sơ ngoài khoa từ 403 -> 200 OK) và `CrossModuleAndRiskTest` (`RISK-09`: tự động chặn 403 sau khi hết hạn 4 giờ), `mvnw test` 11/11 PASS.

---

### DEV-005: API tra cứu/chi tiết phụ trợ & Adapter mô phỏng tích hợp ngoài (`VERIFIED`)

1. **Mã quyết định:** `DEV-005` (Tham chiếu `TD-ISS-03`, `TD-ISS-05`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `IV.0`, `IV.1` mục 1.1, `IV.2.2`, `IV.2.5`, `IV.2.10`, `III.4` | Màn hình tìm kiếm/chi tiết EMR & HR; `UC-EMR-12..14`, `UC-EMR-16..17`, `UC-EMR-29..30`, `UC-EMR-36`
3. **Thiết kế ban đầu:** Bảng API `IV.2.*` liệt kê 190 API chính (1 UC = 1 API); tài liệu giả định tích hợp AI, LIS/PACS, BHYT, VNeID và chữ ký số nhưng bệnh viện chưa có hạ tầng kết nối thật.
4. **Vấn đề phát hiện:** Không có các endpoint `GET` tra cứu danh mục/chi tiết thì giao diện autocomplete & xem chi tiết ở mockup `IV.4` không thể vận hành; đồng thời môi trường đồ án không có thiết bị/dịch vụ ngoài thật.
5. **Giải pháp triển khai thực tế:** Bổ sung các API `GET` tra cứu/chi tiết phụ trợ (`/api/emr/nguoi-benh`, `/icd10`, `/dich-vu`, `/thuoc`, `/luot-kham/{id}`, `/canh-bao`, `/chi-dinh/hang-doi`, `/benh-an`, `/quyen-khan-cap`, `/api/hr/quyet-dinh`, `/api/hr/giay-phep`) đi qua kiểm tra quyền/scope; triển khai `UC-EMR-36` tất định trên `tblDanhMucICD10` và adapter mô phỏng rõ trạng thái + re-auth ký số.
6. **Lý do lựa chọn giải pháp:** Bảo đảm luồng UI EMR/HR hoạt động trọn vẹn trên PostgreSQL thật mà không vượt ranh giới `PROJECT_SCOPE.md`.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Không vượt phạm vi; mọi endpoint lookup đều chặn `ROLE_QTHT` (`PQ-04`) và giữ toàn vẹn phạm vi dữ liệu.
8. **Đường dẫn các file source code liên quan:**
   - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/EmrTraCuuNenTangService.java`, `KhamBenhChanDoanService.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/emr/api/KhamBenhEmrController.java`
   - `frontend/src/modules/emr/emrApi.ts`, `frontend/src/modules/hr/hrApi.ts`
9. **Cách kiểm thử và kết quả xác minh:** `CrossModuleAndRiskTest` (`RISK-05`: chặn `ROLE_QTHT` 403 trên API lookup EMR), `EmrModuleIntegrationTest` (`UC-EMR-36`, `LIS/PACS`, `re-auth`) — `mvnw test` 11/11 PASS và Playwright `7 passed`.

---

### DEV-006: Thích ứng Cookie demo HTTP, Mốc ngày `Asia/Ho_Chi_Minh`, Flyway & Docker Compose 3 service (`VERIFIED`)

1. **Mã quyết định:** `DEV-006` (Tham chiếu `TD-PS-CON-01..05`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `IV.1` Bảng 5.1–5.2, `IV.3`, `SmartHMS_schema.sql`, `SmartHMS_du_lieu_mau.sql` | Toàn hệ thống (`UC-SYS-01..04`, khởi tạo `docker compose up -d --build`)
3. **Thiết kế ban đầu:** `IV.1` ghi cookie `HttpOnly, Secure` gắn HTTPS; `SmartHMS_du_lieu_mau.sql` đặt mốc ngày tĩnh (`2026-09-02..2027-01-03`) ở dạng file SQL thô chưa bọc Flyway.
4. **Vấn đề phát hiện:** Demo one-command mặc định chạy tại `http://localhost:8080` (HTTP), trình duyệt sẽ từ chối gửi cookie `Secure=true` qua HTTP; mốc ngày tĩnh trong quá khứ/tương lai làm trống màn hình hoạt động trong ngày khi demo; file SQL thô cần cơ chế chạy tự động idempotent.
5. **Giải pháp triển khai thực tế:** (a) Tách profile cấu hình cookie (`Secure=false` + `HttpOnly` + `SameSite=Strict` + CSRF protection cho demo `localhost` HTTP; `Secure=true` bắt buộc cho HTTPS prod); (b) Chuẩn hóa múi giờ `Asia/Ho_Chi_Minh` và neo mốc ngày demo hợp lý lúc khởi tạo seed ban đầu (không đột biến dữ liệu khi restart); (c) Bọc DDL/seed/delta dưới Flyway + kiểm tra BCrypt seed; (d) Đóng gói 3 service Docker Compose (`frontend`, `backend`, `postgres`) với `/actuator/health` công khai và Swagger theo profile.
6. **Lý do lựa chọn giải pháp:** Bảo đảm yêu cầu bắt buộc `docker compose up -d --build` tại `http://localhost:8080` hoạt động ngay sau khi clone mà vẫn giữ an toàn bảo mật và tính tái tạo dữ liệu.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Không làm sai logic xác thực/phân quyền hay toàn vẹn 122 bảng SQL; giữ nguyên tùy chọn bật HTTPS + `Secure=true` khi triển khai thực tế.
8. **Đường dẫn các file source code liên quan:**
   - `backend/src/main/resources/db/migration/V1__init_smarthms_schema.sql`, `V2__seed_smarthms_data.sql`, `V3__pm_decisions_and_demo_dates.sql`
   - `backend/src/main/resources/application.yml`, `application-demo.yml`, `application-prod.yml`
   - `backend/src/main/java/vn/edu/ptit/smarthms/common/security/SecurityConfig.java`, `PhienXacThucService.java`, `SessionCookieAuthenticationFilter.java`
   - `compose.yaml`, `nginx/nginx.conf`, `frontend/Dockerfile`, `backend/Dockerfile`
9. **Cách kiểm thử và kết quả xác minh:** `FoundationSmokeTest` (122 bảng, V3, BCrypt `SmartHMS@2026`), `SysModuleIntegrationTest` (Cookie `HttpOnly` + CSRF Double-Submit), `docker compose up -d --build` (3 service healthy tại `http://127.0.0.1:8080`) và `npx playwright test` (`2 passed`) đều `PASSED`.

---

### DEV-007: API tra cứu chuyên biệt theo Use Case thay vì dùng chung endpoint quản trị HR/SYS (`VERIFIED`)

1. **Mã quyết định:** `DEV-007` (Tham chiếu `TD-ISS-03`, khắc phục `RV-002`, `RV-003`, `RV-004`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `IV.1`, `IV.2.5`, `IV.2.10` | `MH-EMR-02, 22, 24`, `MH-SYS-08` | `UC-EMR-02, 33, 34`, `UC-SYS-09`
3. **Thiết kế ban đầu:** Tài liệu thiết kế chỉ liệt kê API quản trị nhân viên `/api/hr/nhan-vien`, API quản trị tài khoản `/api/sys/tai-khoan` và danh sách lượt khám `/api/emr/luot-kham`, giả định frontend chọn được dữ liệu từ các ô tìm kiếm mà không đặc tả API tra cứu tách biệt.
4. **Vấn đề phát hiện:** Khi `lt01` mở lượt khám (`EMR-02`), `bs01` đề nghị quyền nhạy cảm (`SYS-09`), hoặc `bs02`/`qlhs01` chọn hồ sơ mở khẩn cấp 4 giờ (`EMR-34`) hay mượn hồ sơ (`EMR-33`), việc gọi thẳng API danh sách chính của HR/SYS/EMR bị chặn `403` hoặc giới hạn phạm vi khoa (`K`), hoặc trả về dữ liệu nhạy cảm thừa (`CCCD`, vai trò hệ thống).
5. **Giải pháp triển khai thực tế:** Bổ sung 4 API tra cứu phụ trợ gắn đúng quyền nghiệp vụ nguồn và giảm tối đa dữ liệu trả về:
   - `GET /api/emr/bac-si` (kiểm tra `EMR-02`, trả `id, maNhanVien, hoTen, tenKhoaPhong, tenViTri, coGiayPhepHopLe`),
   - `GET /api/sys/yeu-cau-quyen/nhan-su` (kiểm tra `SYS-09`, tự động lọc nhân sự hoạt động cùng khoa của Trưởng khoa, loại trừ `ROLE_QTHT`),
   - `GET /api/emr/quyen-khan-cap/tim-ho-so` (kiểm tra `EMR-34`, yêu cầu từ khóa ≥ 2 ký tự, chỉ trả metadata định danh tối thiểu phục vụ cấp quyền tạm `T`),
   - `GET /api/emr/benh-an/tra-cuu-muon` (kiểm tra `EMR-33`, phục vụ tra cứu bệnh án đề nghị mượn ngoài khoa).
6. **Lý do lựa chọn giải pháp:** Tuân thủ nghiêm nguyên tắc *Least Privilege* (`PQ-04`, chống IDOR) — không cấp thêm quyền quản trị `HR-01`/`SYS-04` cho lễ tân hay trưởng khoa chỉ để chạy ô tìm kiếm gợi ý.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Không làm mở rộng trái phép dữ liệu y khoa chi tiết (bệnh sử, chẩn đoán, đơn thuốc vẫn bị khóa cho tới khi có quyền `T` hoặc phiếu mượn duyệt `V4`).
8. **Đường dẫn các file source code liên quan:**
   - `backend/src/main/java/vn/edu/ptit/smarthms/emr/api/KhamBenhEmrController.java`, `BenhAnBaoMatEmrController.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/EmrTraCuuNenTangService.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/sys/api/PhanQuyenSysController.java`, `PhanQuyenQuanTriService.java`
   - `frontend/src/modules/emr/EncounterListPage.tsx`, `MedicalRecordsArchivePage.tsx`, `frontend/src/modules/sys/SensitivePermissionPage.tsx`
9. **Cách kiểm thử và kết quả xác minh:** `RemediationRegressionTest.rv002Rv003Rv004SpecializedLookupsShouldSucceedWithoutBroadAdminPerms` (`.\mvnw.cmd test` `17/17` PASS trên PostgreSQL 17) và Playwright `remediation-e2e.spec.ts` (`11/11` PASS đa vai trò `lt01`, `bs01`, `bs02`, `qlhs01`).

---

### DEV-008: Hợp nhất 24 màn hình thiết kế EMR thành 5 trang theo luồng công việc lâm sàng (`VERIFIED`)

1. **Mã quyết định:** `DEV-008` (Tham chiếu `IV.4_Mockup_SmartHMS.html`, khắc phục `RV-001`, `RV-019`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `IV.2.5_EMR_Thiet_ke.docx` | `MH-EMR-01..24` | `UC-EMR-01..36`
3. **Thiết kế ban đầu:** Tài liệu thiết kế chia nhỏ EMR thành 24 màn hình (`MH-EMR-01..24`), tách riêng từng màn hình cho sinh hiệu, bệnh sử, ICD-10, CLS, đơn thuốc, y lệnh, hội chẩn, chăm sóc, ra viện, chuyển tuyến và lưu trữ.
4. **Vấn đề phát hiện:** Trong thực tế vận hành tại phòng khám và buồng bệnh, bác sĩ/điều dưỡng cần xem xuyên suốt thông tin sinh hiệu, chẩn đoán, kết quả CLS, đơn thuốc, hội chẩn, ra viện, chuyển tuyến và khóa bệnh án trên cùng một hồ sơ lượt khám mà không phải chuyển route 10–15 lần.
5. **Giải pháp triển khai thực tế:** Tổ chức UI EMR thành 5 page component hợp nhất (`EncounterListPage`, `EncounterDetailPage` với 5 tab chuyên sâu, `ClsAlertsQueuePage` 2 tab, `NursingShiftPage`, `MedicalRecordsArchivePage` 4 tab), bổ sung đầy đủ UI cho toàn bộ 36 UC kể cả `UC-EMR-22` (Hội chẩn), `UC-EMR-27` (Giấy ra viện), `UC-EMR-28` (Giấy chuyển tuyến), `UC-EMR-20` (hàng đợi tiếp nhận ADM tối thiểu) và `UC-EMR-09` (lịch sử khám trước).
6. **Lý do lựa chọn giải pháp:** Tăng tốc độ thao tác lâm sàng và bảo đảm 100% chức năng của 24 màn hình thiết kế đều có điểm kích hoạt rõ ràng trên giao diện theo đúng RBAC.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Mọi tab, nút bấm, form và modal đều kiểm tra mã quyền thực tế (`hasPerm`), không bỏ sót nghiệp vụ của bất kỳ UC nào trong `UC-EMR-01..36`.
8. **Đường dẫn các file source code liên quan:** `frontend/src/modules/emr/*.tsx`, `frontend/src/App.tsx`.
9. **Cách kiểm thử và kết quả xác minh:** `npm run build` (`tsc -b && vite build` PASS) và Playwright `m4-emr.spec.ts` + `remediation-e2e.spec.ts` (`11/11` PASS xác minh thao tác trực tiếp trên từng tab/modal và reload giữ DB).

---

### DEV-009: Bổ sung cột toàn vẹn SHA-256, lịch sử quá hạn 30p/10p (`tblThongBao`) và bước tiếp nhận `ADM` (`VERIFIED`)

1. **Mã quyết định:** `DEV-009` (Tham chiếu `TD-ISS-05`, `PROJECT_SCOPE.md`, khắc phục `RV-004`, `RV-005`, `RV-007`, `RV-014`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `III.2.5`, `IV.2.5`, `SmartHMS_schema.sql` | `UC-EMR-10, 13, 15, 17, 20, 22, 25, 27, 28, 30, 33`
3. **Thiết kế ban đầu:** Schema gốc `V1` tạo `tblThongBao` chỉ cho `tblGiayPhepHanhNgheId` (`NOT NULL`), thiếu cột `ngayTra` cho phiếu mượn, thiếu cột `hashNoiDung` cho các chứng từ ký số và chưa tách trạng thái liên thông mô phỏng khi xảy ra lỗi kết nối.
4. **Vấn đề phát hiện:** Không thể lưu thông báo leo thang cảnh báo y khoa quá hạn 30p/10p chống trùng, không phân biệt được lượt chuyển nhập viện chờ khoa nội trú/ADM tiếp nhận (`CHO_TIEP_NHAN` -> `DA_TIEP_NHAN`), và không xác minh được tính toàn vẹn nội dung sau ký.
5. **Giải pháp triển khai thực tế:** Ban hành Flyway `V5__remediation_schema_and_data.sql` (`ALTER` bổ sung cột/index, giữ nguyên đúng **122 bảng**): mở rộng `tblThongBao` (thêm `tblCanhBaoId`, `loaiThongBao`, `noiDung`, unique index chống phát trùng), thêm `thoiGianQuaHan`/`daGuiThongBaoQuaHan` cho `tblCanhBao`, `ngayTra` cho `tblPhieuMuonBenhAn`, `hashNoiDung` (`SHA-256`) cho 5 thực thể chứng từ ký số, `trangThaiLienThong` cho CLS & Đơn thuốc, đồng thời tách `NOI-ADM-EMR-01` (`/nhap-vien/{id}/tiep-nhan`) khỏi bước chỉ định nhập viện.
6. **Lý do lựa chọn giải pháp:** Đáp ứng đầy đủ kiểm thử biên thời gian bằng `Clock` có thể điều khiển (`30` phút / `10` phút đọc từ `tblThamSo`), toàn vẹn dữ liệu ký và fallback tích hợp ngoài thực tế mà không sửa migration `V1`–`V4` đã áp dụng.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Tương thích hoàn toàn với 122 bảng SQL gốc và dữ liệu demo hiện có; dọn 2 tham số dư thừa cũ và bổ sung mẫu sự kiện `LOI` cho `UC-SYS-12`.
8. **Đường dẫn các file source code liên quan:**
   - `backend/src/main/resources/db/migration/V5__remediation_schema_and_data.sql`
   - `backend/src/main/java/vn/edu/ptit/smarthms/common/domain/ThongBao.java`, `BaoMatHashUtil.java`, `AppTimeConfig.java`
   - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java`, `NoiTruDieuTriService.java`, `BenhAnHoSoBaoMatService.java`
9. **Cách kiểm thử và kết quả xác minh:** `RemediationRegressionTest` (`Clock` biên `29p59s`/`30p01s` & `9p59s`/`10p01s`, hash SHA-256, fallback LIS/Đơn thuốc QG, tiếp nhận `ADM` trên PostgreSQL 17 — `17/17` PASS) và `remediation-e2e.spec.ts` Test 2–3 (`11/11` PASS).

---

### DEV-010: Phân tầng ngưỡng tìm kiếm Autocomplete (`0` vs `2` ký tự) và đồng nhất Swagger `demo`/`prod` (`VERIFIED`)

1. **Mã quyết định:** `DEV-010` (Tham chiếu `PROJECT_SCOPE.md` dòng 64, `README.md` dòng 23, khắc phục `RV-015`)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `PROJECT_SCOPE.md` | Toàn hệ thống (`SearchableAutocomplete`, OpenAPI/Swagger)
3. **Thiết kế ban đầu:** `PROJECT_SCOPE.md` yêu cầu autocomplete gõ từ `2` ký tự trở lên và tối đa `10` kết quả (`15` cho ICD-10). `README.md` ghi link Swagger `/api/swagger-ui/index.html` trong khi Nginx route ở `/swagger-ui/index.html`.
4. **Vấn đề phát hiện:** Nếu ép gõ 2 ký tự cả cho danh mục nhỏ ít biến động như Khoa/Phòng (~10 dòng) hoặc Vị trí việc làm gây bất tiện cho thao tác chọn nhanh; ngược lại mở ngay từ 0 ký tự cho Bệnh nhân/Thuốc/ICD-10 gây truy vấn thừa khi dữ liệu lớn. Đồng thời URL Swagger cũ trả `401`.
5. **Giải pháp triển khai thực tế:** Tham số hóa `SearchableAutocomplete` (`minChars`, `maxResults`): áp dụng `minChars={2}` và giới hạn `10` dòng (`15` cho ICD-10) đối với toàn bộ danh mục lớn (Người bệnh, Nhân viên, Tài khoản, ICD-10, Dịch vụ, Thuốc, Cơ sở KCB, Hồ sơ khẩn cấp, Bệnh án mượn); giữ `minChars={0}` và giới hạn `10` dòng cho danh mục nhỏ (Khoa/Phòng, Vị trí, Bác sĩ trong khoa). Cập nhật `README.md` sang `http://localhost:8080/swagger-ui/index.html` và khóa `.permitAll()` Swagger trong `SecurityConfig` theo cờ `springdoc.swagger-ui.enabled` (tắt ở `prod`).
6. **Lý do lựa chọn giải pháp:** Cân bằng hiệu năng truy vấn trên bảng lớn và trải nghiệm chọn nhanh trên danh mục tổ chức nhỏ, đồng thời bảo đảm tài liệu Swagger khớp 100% cấu hình Nginx/Security.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Giảm tải truy vấn dư thừa ở frontend và khắc phục lỗi `401` khi mở Swagger ở profile `demo`, đồng thời vô hiệu hóa ở `prod`.
8. **Đường dẫn các file source code liên quan:**
   - `frontend/src/common/components/SearchableAutocomplete.tsx`
   - `backend/src/main/java/vn/edu/ptit/smarthms/common/security/SecurityConfig.java`
   - `README.md`
9. **Cách kiểm thử và kết quả xác minh:** `npm run build` PASS, probe `http://127.0.0.1:8080/swagger-ui/index.html` (`200` trong `demo`), `ProdProfileSecurityTest` (`1/1` PASS kiểm tra `prod` chặn Swagger & ẩn OTP) và `remediation-e2e.spec.ts` Test 1 & 3 (`11/11` PASS).

---

### DEV-011: Hợp nhất màn hình và lớp xử lý HR theo luồng nghiệp vụ (`VERIFIED`)

1. **Mã quyết định:** `DEV-011` (khắc phục `BUG-HR-23`, đối chiếu audit HR AUD-16/AUD-17)
2. **Tài liệu gốc, mã màn hình và mã use case liên quan:** `IV.2.2_HR_Thiet_ke.docx`, `IV.0_Khung_chung_pha_thiet_ke.docx` | `MH-HR-01..13` | `UC-HR-01..19`
3. **Thiết kế ban đầu:** Kiến trúc 5 gói với lớp giao diện riêng, controller/service tách theo từng thực thể và 13 màn hình HR riêng lẻ.
4. **Vấn đề phát hiện:** Tách nhỏ theo thực thể làm một luồng nghiệp vụ nhân sự phải qua nhiều màn hình/lớp trung gian, trong khi các nghiệp vụ hồ sơ, giấy phép, quyết định và báo cáo dùng chung dữ liệu nhân viên và kiểm tra quyền HR.
5. **Giải pháp triển khai thực tế:** Backend giữ 4 gói `api/service/repository/domain` với 3 controller và 4 service gộp theo nhóm nghiệp vụ, repository vẫn tách 1-1 theo thực thể; frontend hợp nhất thành 5 trang theo luồng (`EmployeeListPage`, `EmployeeDetailPage`, `OrganizationPage`, `LicenseAlertsPage`, `HrDecisionsReportPage`). DTO yêu cầu/phản hồi đặt tại `hr.api.dto` làm hợp đồng dùng chung giữa controller và service. Nhãn trạng thái trên giao diện hiển thị tiếng Việt thay mã enum kỹ thuật.
6. **Lý do lựa chọn giải pháp:** Giữ nguyên ranh giới module HR, kiểm tra quyền tại service và truy vết đủ 19 UC, đồng thời giảm chuyển màn hình khi xử lý một hồ sơ nhân viên.
7. **Ảnh hưởng đến nghiệp vụ và hệ thống:** Không đổi API nghiệp vụ, cơ sở dữ liệu hay phạm vi quyền; chỉ khác cách tổ chức lớp và màn hình so với thiết kế chi tiết.
8. **Đường dẫn các file source code liên quan:** `backend/src/main/java/vn/edu/ptit/smarthms/hr/`, `frontend/src/modules/hr/`.
9. **Cách kiểm thử và kết quả xác minh:** Đối chiếu truy vết 19 UC trong báo cáo audit HR, UAT-HR-01..05 đạt 5/5 sau sửa, backend test và frontend build kiểm chứng ở đợt sửa BUG-HR-20..23.
