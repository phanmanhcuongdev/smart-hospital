# PROJECT_SCOPE — Tổng hợp phạm vi lập trình đã xác minh (SmartHMS V2)

Mọi thông tin dưới đây được tổng hợp trực tiếp từ bộ tài liệu V2 đã kiểm tra tại `D:\QLDAPM\Vinh_version\QLDAPM_Nhom_10_V2\2.San_pham\Thực hiện dự án theo Phân công`.

---

## 1. Phạm vi sản phẩm và phạm vi lập trình

- **Bối cảnh tổng thể dự án:** Phần mềm quản lý bệnh viện thông minh **SmartHMS** cho Bệnh viện Quang Mạnh (đơn vị thực hiện: Công ty RomaLP), quy mô tổng thiết kế gồm **10 module**, **190 use case**, **13 vai trò đăng nhập + nhóm Người dùng (`ND`)**, **124 lớp thực thể**, **122 bảng CSDL** và **142 màn hình** (`I.1` Bảng 2.1, `IV.5` Bảng 4.1).
- **Quyết định khoanh vùng lập trình đã chốt (xem [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md)):**
  - **`FULL_IMPLEMENTATION` (Triển khai đầy đủ):** **EMR** (`UC-EMR-01..36`, giữ nguyên cả 4 UC mức `M`) và **HR** (`UC-HR-01..19`).
  - **`COMMON_INFRASTRUCTURE` (Hạ tầng dùng chung):** `common` + **`SYS`** gồm **`UC-SYS-01..13`, `UC-SYS-15`, `UC-SYS-16`, `UC-SYS-20`**. **Không triển khai** `UC-SYS-14`, `UC-SYS-17`, `UC-SYS-18`, `UC-SYS-19` trong baseline hiện tại (trừ trường hợp phát hiện thành phần tối thiểu là phụ thuộc bắt buộc cho bảo mật hoặc EMR/HR và được ghi nhận tại `TECHNICAL_DECISIONS.md`).
  - **`MINIMAL_DEPENDENCY` & `OUT_OF_SCOPE` (7 module còn lại: `PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT`):** Giữ toàn bộ 122 bảng + dữ liệu mẫu trong PostgreSQL; chỉ triển khai tầng đọc/tra cứu/adapter tối thiểu ở các điểm phụ thuộc bắt buộc của EMR/HR; **không triển khai đầy đủ chức năng/quy trình** của 7 module này.
- **Lịch sử Git:** Repo V2 trên nhánh `main` (`e1f72ba Initial commit - SmartHMS V2`), không kế thừa mã nguồn, kiến trúc hay giao diện V1.

### 1.1. Phân loại Phạm vi 5 Mức (`TD-ISS-02`)

| Phân loại | Phạm vi áp dụng | Ghi chú triển khai |
|---|---|---|
| `FULL_IMPLEMENTATION` | `EMR` (`UC-EMR-01..36`), `HR` (`UC-HR-01..19`) | Đầy đủ UI, API, nghiệp vụ, RBAC/Scope/Context, audit, test |
| `COMMON_INFRASTRUCTURE` | `common` + `SYS` (`UC-SYS-01..13, 15, 16, 20`) | Xác thực, RBAC/Scope, sự kiện nhân sự, `tblNhatKy`, `tblThamSo`, `tblDanhMucDungChung` |
| `MINIMAL_DEPENDENCY` | Schema/Seed 122 bảng + lớp tra cứu/adapter/FK tối thiểu cho `PAT`, `PHA`, `BIL` (và `APT`, `ADM`, `SCH`, `IOT` ở điểm nối bắt buộc) | Chỉ đọc/tra cứu/ghi tối thiểu phục vụ EMR/HR; không dựng màn hình/quy trình đầy đủ của module nguồn |
| `SIMULATED_INTEGRATION` | `UC-EMR-36` (AI ICD-10 tất định), `LIS/PACS`, `BHXH/BHYT`, `VNeID`, Payment/IoT/Đơn thuốc QG, chữ ký điện tử re-auth | Hiển thị trạng thái rõ ràng (`Chưa kết nối`, `Đang chờ xử lý`, `Đã nhận kết quả mô phỏng`, `Thất bại`) + fallback thủ công |
| `OUT_OF_SCOPE` | Toàn bộ quy trình đầy đủ của `PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT` và `UC-SYS-14, 17, 18, 19` | Hoãn khỏi baseline (`DEFERRED`); không hiển thị như module đã hoàn thiện |

---

## 2. Tech stack và kiến trúc hệ thống đã thiết kế

Nguồn: `IV.0` mục 1–4; `IV.1` mục 1–2; `IV.3` mục 1, 8.

### 2.1. Mô hình kiến trúc & công nghệ
- **Kiến trúc:** Web **nguyên khối chia module (Modular Monolith)** gồm các module trong cùng ứng dụng máy chủ Spring Boot, dùng chung một CSDL PostgreSQL (`schema smarthms`). Các module giao tiếp nội bộ qua tầng `service`, **không gọi vượt tầng sang `repository` của module khác** (`IV.1` mục 1.2).
- **Backend:** **Java 21 (LTS)**, **Spring Boot 4** (Spring Web, Spring Security, Spring Data JPA).
- **Database:** **PostgreSQL 17 trở lên** (trong `IV.3` Bảng 8.2 đã kiểm thử chạy SQL trên PostgreSQL 18.4), một schema duy nhất `smarthms`.
- **Database Migration & API Docs (theo [PRODUCT_STANDARDS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/PRODUCT_STANDARDS.md)):** **Flyway** (khởi tạo schema 122 bảng + seed có kiểm soát; cấm Hibernate `ddl-auto=create/create-drop/update`) và **OpenAPI/Swagger**.
- **Frontend:** **React + TypeScript + Vite**, giao tiếp API REST JSON qua Nginx reverse proxy (`/api`).
- **Web server / Hạ tầng đóng gói:** **Nginx**, **Docker / Docker Compose** (3 service chính: Frontend Nginx, Backend Spring Boot, Database PostgreSQL; one-command deployment `docker compose up -d --build` tại `http://localhost:8080`).
- **Kiểm thử tự động:** **JUnit + Testcontainers** (backend) và **Playwright** (frontend E2E).

### 2.2. Kiến trúc 5 gói bắt buộc cho mỗi module
Nguồn: `IV.0` mục 1–2.

- Package backend: `vn.edu.ptit.smarthms.<mod>` (với `common` chứa xác thực, kiểm quyền, nhật ký, xử lý lỗi dùng chung).
- Thư mục frontend: `src/modules/<mod>`.
- Luồng gọi một chiều nghiêm ngặt: **`giaodien` → `api` → `service` → `repository` → `domain`** (gói trên chỉ gọi gói ngay dưới nó).

| Gói | Vai trò | Quy ước đặt tên |
|---|---|---|
| `giaodien` | Màn hình React, gọi API, ẩn nút không có quyền | `Gd<DongTu><DoiTuong>` (ví dụ: `GdLapBenhAn`), mã màn hình `MH-<MOD>-nn` |
| `api` | Controller nhận HTTP, kiểm tra `@PreAuthorize`/mã quyền và input | `<ThucThe>Controller`, DTO `<DongTu><ThucThe>YeuCau` / `<ThucThe>PhanHoi`, đường dẫn `/api/<mod>/<tai-nguyen>` |
| `service` | Quy tắc nghiệp vụ `BR-*`, lọc phạm vi `R/K/V/V4/T`, transaction, ghi nhật ký, gọi service module khác | `<ThucThe>Service` |
| `repository` | Truy vấn Spring Data JPA, không chứa business rule | `<ThucThe>Repository` |
| `domain` | Ánh xạ 1-1 với bảng trong `smarthms` | `<ThucThe>` (không có tiền tố `tbl` trong Java) |

### 2.3. Quy ước CSDL & Hibernate bắt buộc
Nguồn: `IV.0` mục 3; `IV.3` mục 1, 5, 8; `SmartHMS_schema.sql`.
- Mọi tên bảng (`tbl<TenLop>`) và tên cột (`tenThuocTinh`) giữ nguyên **camelCase tiếng Việt không dấu** bằng dấu ngoặc kép trong SQL và cấu hình Spring:
  - `spring.jpa.properties.hibernate.default_schema=smarthms`
  - `spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl`
  - `spring.jpa.properties.hibernate.globally_quoted_identifiers=true`
- **6 cột bắt buộc ở mọi bảng:** `id uuid PRIMARY KEY DEFAULT gen_random_uuid()`, `ngayTao timestamptz NOT NULL DEFAULT now()`, `nguoiTao uuid`, `ngaySua timestamptz`, `nguoiSua uuid`, `phienBan integer NOT NULL DEFAULT 0` (khóa lạc quan chống ghi đè).
- **Không xóa cứng dữ liệu nghiệp vụ:** hủy qua `trangThai` (`DA_HUY`), ngừng danh mục qua `dangDung = false` / `dangHoatDong = false`, khóa ngoại mặc định không `ON DELETE CASCADE`.
- **Chuẩn UI bắt buộc (`IV.0` mục 4, `IV.4`):** chọn người bệnh, nhân viên, thuốc, dịch vụ, ICD-10, khoa, giường phải dùng **ô tìm kiếm có gợi ý** (gõ từ 2 ký tự, tối đa 10 kết quả; riêng ICD-10 `UC-EMR-07` ghi tối đa 15 mã), **không dùng dropdown dài**; nút không có quyền phải **ẩn hẳn**; thao tác không hoàn tác phải có hộp thoại xác nhận; thông báo tiếng Việt rõ ràng không lộ mã lỗi kỹ thuật.

---

## 3. Danh sách Use Case thuộc phạm vi lập trình

### 3.1. Module EMR — Khám bệnh và bệnh án điện tử (36 Use Case)
Nguồn: `III.2.5`, `IV.2.5`, `IV.1` Phụ lục A. (32 mức `B`, 4 mức `M`: `UC-EMR-15, 25, 34, 36`; 25 lớp thực thể / 23 bảng; 36 API; 24 màn hình `MH-EMR-01..24`).

| Nhóm | Mã UC | Tên Use Case | Vai trò được cấp (`IV.1` Phụ lục A) |
|---|---|---|---|
| **Tiếp nhận & Khám ngoại trú** | `UC-EMR-01` | Xem danh sách lượt khám của khoa/phòng | `BS (P), ĐD (P), TK (P)` |
| | `UC-EMR-02` | Mở lượt khám cho người bệnh | `LT (X), BS (P), ĐD (P)` |
| | `UC-EMR-03` | Cập nhật trạng thái lượt khám (gọi vào, vắng, hủy) | `BS (P), ĐD (P)` |
| | `UC-EMR-04` | Ghi sinh hiệu | `BS (P), ĐD (P)` |
| | `UC-EMR-05` | Xem diễn biến sinh hiệu | `BS (P), ĐD (P), TK (P)` |
| | `UC-EMR-06` | Ghi bệnh sử và kết quả khám | `BS (P), TK (P)` |
| | `UC-EMR-07` | Ghi chẩn đoán theo ICD-10 | `BS (P)` |
| | `UC-EMR-08` | Xác nhận chẩn đoán | `BS (P)` |
| | `UC-EMR-09` | Xem lịch sử khám của người bệnh | `BS (P), TK (P)` |
| | `UC-EMR-19` | Kết thúc lượt khám ngoại trú | `BS (P)` |
| | `UC-EMR-36` *(M)* | Gợi ý mã ICD-10 từ bệnh sử *(AI)* | `BS (P)` |
| **Cận lâm sàng, Đơn thuốc & Cảnh báo** | `UC-EMR-10` | Tạo chỉ định cận lâm sàng | `BS (P)` |
| | `UC-EMR-11` | Hủy chỉ định cận lâm sàng | `BS (P)` |
| | `UC-EMR-12` | Cập nhật tiến độ chỉ định | `KTV (P)` |
| | `UC-EMR-13` | Trả kết quả cận lâm sàng | `KTV (P)` |
| | `UC-EMR-14` | Xem kết quả cận lâm sàng | `BS (P), ĐD (P), TK (P)` |
| | `UC-EMR-15` *(M)* | Xác nhận cảnh báo kết quả nguy kịch | `BS (P), TK (P)` |
| | `UC-EMR-16` | Lập đơn thuốc | `BS (P)` |
| | `UC-EMR-17` | Phát hành đơn thuốc | `BS (P)` |
| | `UC-EMR-18` | Hủy đơn thuốc | `BS (P)` |
| | `UC-EMR-25` *(M)* | Xử lý cảnh báo sinh hiệu bất thường | `BS (P), ĐD (P)` |
| **Điều trị nội trú** | `UC-EMR-20` | Chỉ định nhập viện, chuyển thông tin sang bệnh án nội trú | `BS (P), ĐD (P)` |
| | `UC-EMR-21` | Ra y lệnh nội trú | `BS (P), TK (P)` |
| | `UC-EMR-22` | Hội chẩn ca bệnh | `BS (P), TK (P)` |
| | `UC-EMR-23` | Xác nhận thực hiện y lệnh | `ĐD (P)` |
| | `UC-EMR-24` | Ghi phiếu chăm sóc | `ĐD (P)` |
| | `UC-EMR-26` | Giao ca điều dưỡng | `ĐD (P), TK (P)` |
| | `UC-EMR-27` | Lập giấy ra viện và tóm tắt bệnh án | `BS (P)` |
| | `UC-EMR-28` | Lập giấy chuyển tuyến | `BS (P), TK (D)` |
| **Bệnh án & Quản lý hồ sơ** | `UC-EMR-29` | Trình ký bệnh án | `BS (P)` |
| | `UC-EMR-30` | Duyệt và khóa bệnh án | `TK (D)` |
| | `UC-EMR-31` | Lập bổ sung bệnh án đã khóa | `BS (P)` |
| | `UC-EMR-32` | Xác nhận bổ sung bệnh án | `TK (D), QLHS (D)` |
| | `UC-EMR-33` | Tra cứu, cho mượn bệnh án | `BS (P), TK (P), QLHS (D)` |
| | `UC-EMR-34` *(M)* | Mở hồ sơ khẩn cấp | `BS (T), TK (P)` *(phạm vi `T` — tạm thời 4h theo `TD-CON-04`)* |
| | `UC-EMR-35` | Xem nhật ký truy cập bệnh án | `BGĐ (X), QLHS (X)` |

### 3.2. Module HR — Quản lý nhân sự (19 Use Case)
Nguồn: `III.2.2`, `IV.2.2`, `IV.1` Phụ lục A. (19 mức `B`; 12 lớp thực thể / 12 bảng; 19 API; 13 màn hình `MH-HR-01..13`).

| Nhóm | Mã UC | Tên Use Case | Vai trò được cấp (`IV.1` Phụ lục A) |
|---|---|---|---|
| **Hồ sơ nhân viên & Tổ chức** | `UC-HR-01` | Tìm, lọc danh sách nhân viên | `TK (P), BGĐ (X), QLNS (X)` |
| | `UC-HR-02` | Thêm hồ sơ nhân viên | `QLNS (X)` |
| | `UC-HR-03` | Cập nhật hồ sơ nhân viên | `QLNS (X)` |
| | `UC-HR-04` | Xóa hồ sơ nhập nhầm | `QLNS (X)` |
| | `UC-HR-05` | Xem hồ sơ, quá trình công tác, lịch sử trạng thái | `TK (P), BGĐ (X), QLNS (X)` |
| | `UC-HR-06` | Quản lý hợp đồng lao động | `QLNS (X)` |
| | `UC-HR-07` | Thêm, sửa khoa phòng | `QLNS (X)` |
| | `UC-HR-08` | Ngừng hoạt động khoa phòng | `QLNS (X)` |
| | `UC-HR-09` | Quản lý vị trí việc làm | `QLNS (X)` |
| **Giấy phép hành nghề & Đào tạo** | `UC-HR-10` | Ghi giấy phép hành nghề | `QLNS (X)` |
| | `UC-HR-11` | Xác minh, thu hồi giấy phép hành nghề | `QLNS (X)` |
| | `UC-HR-12` | Xem giấy phép sắp hết hạn | `TK (P), QLNS (X)` |
| | `UC-HR-13` | Ghi đào tạo liên tục | `QLNS (X)` |
| **Quyết định nhân sự & Báo cáo** | `UC-HR-14` | Soạn quyết định nhân sự | `QLNS (X)` |
| | `UC-HR-15` | Duyệt quyết định nhân sự | `BGĐ (D)` |
| | `UC-HR-16` | Thu hồi quyết định nhân sự | `BGĐ (D)` |
| | `UC-HR-17` | Ghi khen thưởng, kỷ luật | `BGĐ (X), QLNS (X)` |
| | `UC-HR-18` | Điều chuyển công tác | `QLNS (X)` |
| | `UC-HR-19` | Xem báo cáo nhân lực | `BGĐ (X), QLNS (X)` |

---

## 4. Hạ tầng dùng chung cần thiết (`common` + `SYS`)

Nguồn: `I.7` mục 3, `IV.1` mục 4–5, `IV.2.10`, `V.1`, `V.2`, `SmartHMS_schema.sql`.

1. **Khởi tạo CSDL & Migration/Seed:** Tạo database `smarthms` từ `SmartHMS_schema.sql` (122 bảng) và nạp `SmartHMS_du_lieu_mau.sql` (37.962 dòng, gồm 13 vai trò, 190 `tblQuyen`, 261 `tblQuyenCuaVaiTro`, 25 `tblThamSo`, 281 `tblDanhMucDungChung`, 60 nhân viên/tài khoản).
2. **Xác thực & Phiên đăng nhập (`UC-SYS-01..04`):**
   - Đăng nhập bằng `tenDangNhap` + mật khẩu BCrypt; bắt buộc đổi mật khẩu nếu `phaiDoiMatKhau = true`; khóa tạm 15 phút khi sai 5 lần liên tiếp (`SO_LAN_SAI_TOI_DA`, `THOI_GIAN_KHOA_TAM_PHUT`); phiên hết hạn sau 30 phút (`PHIEN_HET_HAN_PHUT`), cookie `HttpOnly`, `SameSite=Strict` (profile demo local `http://localhost:8080` dùng `Secure=false` + bảo vệ CSRF; triển khai HTTPS thực tế bắt buộc `Secure=true` theo `TD-PS-CON-01`).
   - Cung cấp 13 tài khoản mẫu (`bgd01`, `bs01`, `dd01`, `ktv01`, `ds01`, `lt01`, `tn01`, `kt01`, `qlns01`, `qlhs01`, `qtht01`, `ktyt01`… mật khẩu `SmartHMS@2026`, lưu ý `bs01` có cả `ROLE_TK` và `ROLE_BS` theo `IV.3` Bảng 7.2).
3. **Phân quyền RBAC & Lọc phạm vi (`UC-SYS-05..12, 20`):**
   - Mặc định từ chối (`PQ-01`); mỗi API khai báo mã quyền trùng mã UC (`EMR-07`, `HR-15`, `SYS-01`…); lọc phạm vi `R` (riêng phụ trách), `K` (khoa phòng), `V` (toàn viện), `V4` (bốn mắt: người lập ≠ người duyệt), `T` (tạm thời 4h cho `EMR-34`) ngay ở tầng `service` (`IV.1` mục 4.3–4.5).
   - `ROLE_QTHT` chỉ có quyền thuộc `SYS`, không có quyền nghiệp vụ EMR/HR và không được tự gán vai trò cho mình (`PQ-04`).
   - Xử lý đồng bộ sự kiện nhân sự từ HR (`UC-SYS-05, 11, 12`, `NOI-HR-SYS-01`): khóa tài khoản & hủy phiên khi nghỉ việc/đình chỉ; thu hồi vai trò khoa cũ khi điều chuyển.
4. **Nhật ký thao tác bất biến (`tblNhatKy`, `UC-SYS-13`):**
   - Chỉ ghi thêm (append-only, không `UPDATE`/`DELETE`) mọi thao tác xem/thêm/sửa/xóa/xuất/đăng nhập/từ chối quyền với 5 thành phần: ai, lúc nào, thao tác gì, trên hồ sơ nào, kết quả (`NFR-04`, `BR-EMR-15`).
5. **Xử lý lỗi thống nhất, Khóa lạc quan & Tham số/Danh mục dùng chung (`common`, `UC-SYS-15, 16`):**
   - Chuẩn hóa response lỗi tiếng Việt không lộ stacktrace/mã kỹ thuật (`IV.0` mục 4, `V.2`).
   - Khóa lạc quan theo cột `phienBan` trên toàn bộ entity (`NFR-09`, `BR-HR-13`, `BR-EMR-06`).
   - Đọc/cấu hình tham số hệ thống từ `tblThamSo` (gồm các tham số chuẩn hóa theo `TD-CON-03`: ngưỡng cảnh báo giấy phép `90,30,7` ngày và tách thời hạn xác nhận **cảnh báo kết quả CLS nguy kịch `30` phút** vs **cảnh báo sinh hiệu `10` phút**) và danh mục dùng chung từ `tblDanhMucDungChung` (`UC-SYS-15, 16`).
   - **Ranh giới `SYS` đã chốt (`TD-ISS-02`):** Thuộc phạm vi triển khai gồm `UC-SYS-01..13`, `UC-SYS-15`, `UC-SYS-16`, `UC-SYS-20`. Loại khỏi baseline `UC-SYS-14`, `UC-SYS-17`, `UC-SYS-18`, `UC-SYS-19` (trừ phụ thuộc tối thiểu cho bảo mật hoặc EMR/HR nếu phát sinh và có ghi nhận tại `TECHNICAL_DECISIONS.md`).

---

## 5. Phụ thuộc liên module của EMR và HR

### 5.1. Phụ thuộc ở tầng Cơ sở dữ liệu (`SmartHMS_schema.sql`)
- **Module HR (12 bảng):** **0 khóa ngoại đi ra** module khác (tự chủ hoàn toàn ở DB). Ngược lại, **93 khóa ngoại** từ 9 module khác trỏ vào `tblNhanVien`, **18 FK** trỏ vào `tblKhoaPhong`, **2 FK** trỏ vào `tblSuKienNhanSu`, **1 FK** trỏ vào `tblViTriViecLam` (`IV.3` Bảng 2.1 và kết quả phân tích DDL).
- **Module SYS (15 bảng):** Chỉ có khóa ngoại đi ra tới `HR` (`tblNhanVien`, `tblKhoaPhong`, `tblSuKienNhanSu`).
- **Module EMR (23 bảng):** Có khóa ngoại đi ra tới **4 module**:
  - `HR`: `tblNhanVien` (20 cột FK ở 18 bảng EMR), `tblKhoaPhong` (`tblLuotKham`, `tblChiDinhCLS`, `tblBienBanGiaoCa`).
  - `PAT`: `tblNguoiBenh` (`tblLuotKham`).
  - `BIL`: `tblDichVu` (`tblChiDinhCLS`).
  - `PHA`: `tblThuoc` (`tblDongThuoc`, `tblYLenh`).
  - *(EMR không có khóa ngoại sang `SCH`, `APT`, `ADM`, `IOT`; các module đó giữ FK trỏ vào `tblLuotKham`, `tblSinhHieu`, `tblCanhBao`, `tblDonThuoc`, `tblYLenh` của EMR).*

### 5.2. Phụ thuộc ở tầng Nghiệp vụ & Giao diện (`III.4`, `IV.2.2`, `IV.2.5`, `IV.1` Bảng 1.3)
- **Điểm nối cốt lõi giữa 3 module trong phạm vi (`V.5`):**
  1. `NOI-HR-EMR-01` (HR → EMR): Kiểm tra bác sĩ còn làm việc và có `GiayPhepHanhNghe` đã xác minh, còn hạn trước khi mở lượt khám (`UC-EMR-02`), chẩn đoán (`UC-EMR-07`), chỉ định (`UC-EMR-10`), ký đơn (`UC-EMR-17`), ra y lệnh (`UC-EMR-21`), trình ký bệnh án (`UC-EMR-29`); dùng chung `tblKhoaPhong`.
  2. `NOI-HR-SYS-01` (HR → SYS): Phát sự kiện `tblSuKienNhanSu` (`TIEP_NHAN`, `DINH_CHI`, `CHO_TRO_LAI`, `NGHI_VIEC`, `DIEU_CHUYEN`) để SYS tạo/khóa tài khoản, hủy phiên hoặc thu hồi vai trò khoa cũ.
  3. `NOI-SYS-EMR-01` (SYS ↔ EMR): Cung cấp thông tin tài khoản, vai trò, khoa phụ trách khi đăng nhập/kiểm quyền và nhận nhật ký thao tác `tblNhatKy`.
- **Phụ thuộc của EMR/HR vào API tra cứu phụ trợ & 7 module ngoài phạm vi (`TD-ISS-03`, `TD-ISS-05`):**
  - **API & màn hình phụ trợ (`TD-ISS-03`):** Được phép bổ sung API `GET` tra cứu/chi tiết cần thiết (khoa phòng, vị trí việc làm, ICD-10, thuốc, dịch vụ, danh mục, chi tiết hồ sơ) theo quy ước `IV.0`, bắt buộc đi qua kiểm tra quyền + phạm vi `IV.1` và ghi nhận vào `DESIGN_DEVIATIONS.md`.
  - **Dữ liệu tra cứu tối thiểu từ `PAT`, `PHA`, `BIL` (`MINIMAL_DEPENDENCY`):**
    - `PAT`: Đọc `tblNguoiBenh` (`UC-EMR-02`, `MH-EMR-02`), đọc `tblDiUng` kiểm tra dị ứng hoạt chất khi kê đơn (`NOI-PAT-EMR-01`, `UC-EMR-16`, `BR-EMR-11`).
    - `PHA`: Tìm `tblThuoc` + xem tồn kho `tblLoThuoc` khi kê đơn (`NOI-PHA-EMR-01`, `UC-EMR-16`), gửi đơn phát hành (`NOI-EMR-PHA-01`, `UC-EMR-17`).
    - `BIL`: Tìm `tblDichVu` khi tạo chỉ định CLS (`UC-EMR-10`), ghi nhận dịch vụ khi kết thúc khám (`NOI-EMR-BIL-01`).
  - **Điểm nối luồng với `APT`, `ADM`, `SCH`, `IOT`:** `NOI-APT-EMR-01`, `NOI-EMR-APT-01/02`, `NOI-EMR-ADM-01`, `NOI-ADM-EMR-01`, `NOI-IOT-EMR-01`, `NOI-SCH-ALL-01`, `NOI-HR-SCH-01`, `NOI-PAT-ALL-01`, `NOI-BIL-ALL-01`. Chỉ cài đặt adapter/fallback tối thiểu ở điểm nối trực tiếp của EMR/HR (ví dụ: không lấy được tồn kho → hiện "Chưa rõ tồn" và vẫn kê được; mất kết nối IoT → điều dưỡng nhập sinh hiệu tay).
  - **Hệ thống ngoài & tích hợp mô phỏng (`SIMULATED_INTEGRATION`, `TD-ISS-05`):** `UC-EMR-36` dùng bộ luật tất định gợi ý mã ICD-10 từ danh mục ICD-10 CSDL (luôn bắt buộc bác sĩ xác nhận); `LIS/PACS`, `BHXH/BHYT`, `VNeID`, cổng thanh toán/IoT/Đơn thuốc QG dùng adapter mô phỏng hiển thị rõ trạng thái (`Chưa kết nối`, `Đang chờ xử lý`, `Đã nhận kết quả mô phỏng`, `Thất bại`) + luồng nhập tay fallback; ký điện tử dùng xác thực lại + audit; đồng bộ bổ sung trạng thái `TU_CHOI` cho `tblGiayPhepHanhNghe` (`TD-ISS-04`).

---

## 6. Ràng buộc và Yêu cầu phi chức năng chính

### 6.1. Ràng buộc triển khai, Trao quyền kỹ thuật & Quy tắc lập trình
1. **Tuân thủ đặc tả & thiết kế V2** (`IV.0`–`IV.5`, `III.2.2`, `III.2.5`, `III.3`, `III.4`) và **[PRODUCT_STANDARDS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/PRODUCT_STANDARDS.md)**; **không dùng source code V1**; **không tự ý thay đổi** mục tiêu UC, business rule, phân quyền, phạm vi sản phẩm hoặc CSDL cốt lõi.
2. **Controlled Engineering Autonomy (Trao quyền cải thiện UI/UX & kỹ thuật):** Mockup `IV.4` là căn cứ triển khai nhưng không bắt buộc sao chép máy móc nếu gây bất hợp lý khi sử dụng ở quy mô bệnh viện. Coding Agent được chủ động cải thiện tìm kiếm/lọc/phân trang server-side, cơ chế chọn đối tượng, bố cục/mật độ thông tin, giảm thao tác thừa, bổ sung API phụ trợ cần thiết, tối ưu truy vấn/hiệu năng, validation, phản hồi tương tác (loading/empty/error/confirm/anti-double-submit) và refactor component — với điều kiện có lý do kỹ thuật/nghiệp vụ rõ ràng, không làm sai UC/BR/quyền/phạm vi và **ghi nhận đầy đủ 9 trường vào [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md)**. Các thay đổi ảnh hưởng nghiệp vụ, phân quyền, phạm vi hoặc quyết định thiết kế cốt lõi chưa được trao quyền phải trình PM xác nhận.
3. **Giới hạn phạm vi:** Chỉ triển khai đầy đủ EMR (36 UC) và HR (19 UC) cùng hạ tầng dùng chung cần thiết; không tự ý triển khai đầy đủ 8 module còn lại; không hiển thị module ngoài phạm vi như đã hoàn chỉnh; không thêm microservices, Kubernetes, Kafka hay Redis.
4. **Bảo vệ dữ liệu thật & chất lượng dữ liệu mẫu (`G1-02`, `G2-02`, `I.1` RB-04, `PRODUCT_STANDARDS` mục 5):** Nghiêm cấm dùng dữ liệu định danh người bệnh thật; sử dụng dữ liệu tổng hợp giả lập tự nhiên (không dùng tên placeholder như *Nguyễn Văn A*, *Bác sĩ Test*, `Lorem ipsum`), đồng thời đảm bảo có dữ liệu hợp lý cho ngày demo và có thể tái tạo qua Flyway.
5. **Quy ước comment code dự án:** Mọi function/method do đội dự án viết phải có comment ở đầu gồm đúng 2 thông tin (không thêm trường thứ ba): **(1) Người thực hiện** (phản ánh đúng trách nhiệm thực tế được PM xác nhận, không tự ý gán tên thành viên) và **(2) Mô tả ngắn gọn mục đích của function/method**.
6. **Kiểm thử thực tế & bảo toàn tài liệu gốc:** Không báo cáo `PASS` nếu chưa chạy kiểm thử thực tế; phân biệt rõ 5 trạng thái (`Implemented`, `Tested`, `Failed`, `Blocked`, `Not Implemented`); không sửa, di chuyển hoặc xóa tài liệu nguồn V2.

### 6.2. Yêu cầu phi chức năng cốt lõi (`III.3`, `XI.6`)
- **Bảo mật (`NFR-01..05`, `YC-PL-26..33`):** Tài khoản gắn 1-1 `tblNhanVien`, BCrypt, khóa tạm 5 lần sai, timeout phiên 30 phút, phân quyền mặc định từ chối + lọc phạm vi tại backend, mở hồ sơ khẩn cấp (`EMR-34`) phải nhập lý do ≥ 10 ký tự và hết hạn sau 4 giờ + báo Trưởng khoa hậu kiểm, nhật ký bất biến, bảo vệ dữ liệu nhạy cảm theo Luật 91/2025/QH15.
- **Độ tin cậy (`NFR-06..09`):** Sẵn sàng 24/7, khóa lạc quan `phienBan`, idempotency cho bản tin tích hợp, sao lưu/phục hồi định kỳ.
- **Hiệu năng & Trải nghiệm (`NFR-10..13`, `I.1` Bảng 6.2):** Đáp ứng 100–150 người dùng đồng thời, 800 lượt khám/ngày; tra cứu ≤ 3 giây ở giờ cao điểm *(ngưỡng p95/SLA bệnh viện đang ở trạng thái `DEFERRED` trong `OPEN_ISSUES.md`)*; giao diện web dùng được trên máy trạm và máy tính bảng (`NFR-13`); chọn đối tượng bằng ô tìm kiếm gợi ý (`NFR-12`).
- **Chuẩn lâm sàng & Pháp lý (`NFR-14..20`, `YC-PL-07..19, 34..36`):** Mã chẩn đoán ICD-10 bắt buộc; kê đơn kiểm tra dị ứng & đủ trường theo TT 26/2025/TT-BYT; quy trình bệnh án Nháp → Chờ duyệt → Đã khóa (bốn mắt: người lập ≠ người duyệt) và bản bổ sung theo TT 13/2025/TT-BYT; chặn ký/kê đơn khi giấy phép hành nghề hết hạn theo Luật 15/2023/QH15; AI chỉ gợi ý và bắt buộc người dùng xác nhận.

---

## 7. Tiêu chí hoàn thành và kiểm thử

Nguồn: `I.2` Bảng 7.1 (DoD), `IV.1` mục 6, `IV.5` mục 8, `VI.1`–`VI.5`.

1. **Definition of Done (DoD) mức module & code (`I.2`, `IV.5`, `PRODUCT_STANDARDS` mục 11):**
   - Đáp ứng đủ 10 điều kiện DoD cho từng UC trong phạm vi (36 EMR + 19 HR + hạ tầng dùng chung): đúng đặc tả & `BR-*`, UI hoạt động trên trình duyệt thật, backend + PostgreSQL xử lý thực tế, kiểm tra quyền & phạm vi `R/K/V/V4/T`, xử lý luồng chính/thay thế/ngoại lệ, validation & thông báo lỗi đầy đủ, UX phù hợp quy mô dữ liệu, đúng chuẩn source code, và có kết quả kiểm thử thực tế.
   - Dữ liệu mẫu nạp tự động qua Flyway không lỗi; khởi chạy trọn hệ thống bằng `docker compose up -d --build` tại `http://localhost:8080`, restart/rebuild không mất dữ liệu.
   - Đã qua review độc lập giữa 2 thành viên khác nhau và đầy đủ tài liệu bàn giao theo `PRODUCT_STANDARDS` mục 12.
2. **Kiểm thử bắt buộc (`IV.1` mục 6, `VI.1`–`VI.5`, `XI.6`, `PRODUCT_STANDARDS` mục 11):**
   - **4 mức kiểm thử & công cụ:** Unit test (`JUnit`), Integration test với PostgreSQL thật (`Testcontainers` hoặc Docker test độc lập), Hệ thống/E2E trên trình duyệt thật (`Playwright`), và UAT theo từng tác nhân trên 55 UC; kiểm thử tìm kiếm/lọc/phân trang trên dữ liệu lớn và kiểm thử cài đặt mới/restart/rebuild Docker Compose.
   - **Kiểm thử phân quyền tự động (`IV.1` Bảng 6.1):** Sinh từ ma trận Phụ lục A — 100% API khai báo mã quyền; gọi API không có quyền hoặc vượt phạm vi `R/K` phải trả HTTP `403` và ghi nhật ký `TU_CHOI`; người lập tự duyệt phiếu phải bị chặn; `qtht01` không truy cập được nghiệp vụ EMR/HR.
   - **Kiểm thử yêu cầu pháp lý (`XI.6`):** Đạt toàn bộ các ca kiểm tra `YC-PL` ưu tiên Cao liên quan đến EMR, HR, SYS (hành nghề, bệnh án điện tử, đơn thuốc điện tử, bảo vệ dữ liệu cá nhân).
