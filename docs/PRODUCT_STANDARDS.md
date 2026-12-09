# PRODUCT_STANDARDS — Tiêu chuẩn Kỹ thuật và Chất lượng Sản phẩm SmartHMS V2

Tài liệu này quy định các tiêu chuẩn kỹ thuật, trải nghiệm người dùng, bảo mật, mã nguồn, kiểm thử và bàn giao bắt buộc áp dụng trong suốt quá trình lập trình và kiểm thử SmartHMS V2. Mọi Coding Agent và thành viên nhóm phải tuân thủ đầy đủ, không được tự ý loại bỏ hoặc hạ thấp tiêu chuẩn vì áp lực tiến độ.

---

## 1. Định hướng sản phẩm & Phạm vi lập trình

- **Mục tiêu chất lượng:** Tạo ra phần mềm hợp lý, dễ sử dụng, có khả năng vận hành và bàn giao thực tế trong phạm vi đồ án — không chấp nhận implementation chỉ nhằm đối phó với checklist chức năng mà bỏ qua UX, quy mô dữ liệu, bảo mật và tính toàn vẹn nghiệp vụ.
- **Phạm vi triển khai giữ nguyên (chi tiết 5 mức xem [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md)):**
  - **EMR** (Khám bệnh và bệnh án điện tử): **36 use case** (`UC-EMR-01..36`, giữ nguyên cả 4 UC mức `M`).
  - **HR** (Quản lý nhân sự): **19 use case** (`UC-HR-01..19`).
  - **Hạ tầng dùng chung (`common` + `SYS`):** Triển khai `UC-SYS-01..13`, `UC-SYS-15`, `UC-SYS-16`, `UC-SYS-20`; **không triển khai** `UC-SYS-14`, `UC-SYS-17`, `UC-SYS-18`, `UC-SYS-19` trừ phụ thuộc tối thiểu bắt buộc (phải ghi nhận lý do).
  - **7 module còn lại (`PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT`):** Giữ toàn bộ 122 bảng + dữ liệu mẫu trong PostgreSQL và chỉ làm lớp đọc/tra cứu/adapter tối thiểu tại điểm nối EMR/HR; **không triển khai đầy đủ**.
  - **Tích hợp ngoài & AI (`TD-ISS-05`):** `UC-EMR-36` dùng bộ luật tất định trên ICD-10 (không gọi LLM không ổn định); `LIS/PACS`, `BHXH/BHYT`, `VNeID`, Payment/IoT/Đơn thuốc QG dùng adapter mô phỏng hiển thị trạng thái rõ ràng (`Chưa kết nối`, `Đang chờ xử lý`, `Đã nhận kết quả mô phỏng`, `Thất bại`) + fallback thủ công; ký điện tử dùng xác thực lại mô phỏng + audit.

---

## 2. Kiến trúc và Tech Stack thống nhất

Tuân thủ kiến trúc và quy ước đặt tên, tổ chức package, DTO, entity, API trong bộ tài liệu thiết kế V2 (`IV.0`, `IV.1`, `IV.2.2`, `IV.2.5`, `IV.2.10`, `IV.3`).

| Thành phần | Tiêu chuẩn bắt buộc | Ghi chú |
|---|---|---|
| **Kiến trúc** | Modular Monolith | 5 gói `giaodien -> api -> service -> repository -> domain`, không microservices/K8s/Kafka/Redis |
| **Backend** | Java 21, Spring Boot 4 (Spring Web, Spring Security, Spring Data JPA) | Package `vn.edu.ptit.smarthms.<mod>` và `common` |
| **Frontend** | React, TypeScript, Vite | Mã nguồn đặt tại `src/modules/<mod>` |
| **Database** | PostgreSQL 17, schema `smarthms` | Giữ nguyên cấu trúc 122 bảng |
| **Migration** | Flyway | Quản lý schema và seed có phiên bản |
| **Web server / Proxy** | Nginx | Phục vụ frontend và reverse proxy `/api` → backend |
| **API Docs** | OpenAPI / Swagger | Tài liệu hóa REST API |
| **Deployment** | Docker Compose | 3 service chính: Frontend (Nginx), Backend, PostgreSQL |
| **Backend Testing** | JUnit, Testcontainers | Unit + Integration test trên PostgreSQL thật |
| **Frontend E2E Testing** | Playwright | Kiểm thử luồng nghiệp vụ trên trình duyệt thật |

- **Khóa phiên bản dependency:** Chủ động chọn phiên bản tương thích, ổn định và khóa rõ phiên bản trong build manifest.
- **Không kế thừa V1:** Tuyệt đối không sử dụng source code V1.

---

## 3. One-command Deployment

Sau khi clone repository, người dùng chỉ cần cài sẵn **Docker** và **Docker Compose**, chạy lệnh duy nhất:

```bash
docker compose up -d --build
```

Hệ thống phải tự động khởi tạo hoàn chỉnh và phục vụ mặc định tại `http://localhost:8080` (hỗ trợ HTTPS phù hợp khi triển khai qua mạng hoặc môi trường thực tế).

### Yêu cầu triển khai bắt buộc
1. **Không cài đặt thủ công:** Không yêu cầu người dùng cài Java, Maven, Node.js, PostgreSQL trực tiếp trên máy; không yêu cầu tạo database hoặc import SQL thủ công; không yêu cầu chỉnh sửa `.env` để chạy cấu hình demo mặc định.
2. **Kiến trúc 3 service Docker Compose (`TD-PS-CON-03`):**
   - Chỉ triển khai đúng 3 service cho môi trường demo local (không đưa hạ tầng phần cứng bệnh viện vào Compose baseline):
     - **Frontend:** React build qua **multi-stage Docker build**, phục vụ tĩnh bằng Nginx và reverse proxy `/api` sang Backend.
     - **Backend:** Spring Boot build qua **multi-stage Docker build**.
     - **Database:** PostgreSQL 17.
3. **Health check, OpenAPI/Swagger & Actuator (`TD-PS-CON-05`):**
   - Có `healthcheck` và cơ chế chờ service phụ thuộc (`depends_on` với `condition: service_healthy`).
   - **Actuator policy:** Chỉ mở công khai `/actuator/health` phục vụ Docker healthcheck (không lộ chi tiết nhạy cảm); chặn hoặc yêu cầu bảo mật với toàn bộ actuator endpoint còn lại.
   - **OpenAPI/Swagger policy:** Bật Swagger UI ở profile `dev`/`demo` phục vụ kiểm thử và nghiệm thu; tắt hoặc bảo vệ truy cập ở profile `prod`.
4. **Lưu trữ bền vững & Bảo mật mạng:**
   - Có persistent volume cho PostgreSQL và dữ liệu nghiệp vụ cần lưu dài hạn (bao gồm file đính kèm nếu có).
   - Mặc định **chỉ expose cổng Frontend (`8080`)** ra host; Backend và PostgreSQL chỉ giao tiếp qua Docker internal network.
   - Không dùng image tag `latest` trong `Dockerfile` / `compose.yaml`.
   - Không commit secret hoặc thông tin xác thực của môi trường thực tế.
   - Không phụ thuộc đường dẫn tuyệt đối trên máy cá nhân hoặc thư mục tài liệu ngoài repository khi build và chạy.

---

## 4. Database Migration & Seed Data

Lấy `SmartHMS_schema.sql` và `SmartHMS_du_lieu_mau.sql` trong bộ tài liệu thiết kế V2 làm cơ sở; **giữ nguyên schema tổng thể 122 bảng** (và kiểm tra toàn vẹn 270 FK, 37.962 dòng seed theo `TD-CON-06`) để bảo toàn quan hệ và phụ thuộc liên module.

1. **Quản lý bằng Flyway (`TD-PS-CON-04`):**
   - Đóng gói schema gốc (`V1`), seed gốc (`V2`) và migration hiệu chỉnh đã duyệt (`V3`: bổ sung `'TU_CHOI'` vào `ck_tblGiayPhepHanhNghe_trangThaiXacMinh` theo `TD-ISS-04`; chuẩn hóa/tách `tblThamSo` cho ngưỡng cảnh báo giấy phép `90,30,7` ngày và hạn xác nhận **cảnh báo kết quả CLS nguy kịch `30` phút** vs **cảnh báo sinh hiệu `10` phút** theo `TD-CON-03`; căn chỉnh mốc ngày demo ban đầu theo `TD-PS-CON-02`) tự động chạy khi CSDL khởi tạo lần đầu.
   - Mọi thay đổi schema (nếu có) phải qua migration có phiên bản; kiểm tra tương thích BCrypt của seed `tblTaiKhoan` với mật khẩu đăng nhập tài khoản mẫu trước khi bàn giao.
   - **Cấm** dùng `spring.jpa.hibernate.ddl-auto` với `create`, `create-drop` hoặc `update` (chỉ dùng `validate` hoặc `none`).
2. **Tính an toàn & Không trùng lặp:**
   - Seed tự động chỉ chạy khi khởi tạo lần đầu hoặc bảo đảm idempotent, **không tạo dữ liệu trùng lặp**.
   - Restart hoặc rebuild container **không làm mất dữ liệu**. Không tự động reset DB khi cập nhật code.
   - Migration hoặc seed lỗi phải fail-fast và báo lỗi rõ ràng, không được giả vờ khởi động thành công.
3. **Kiểm tra tính nhất quán:** Kiểm tra khớp hoàn toàn giữa JPA entity và schema thực tế (`PhysicalNamingStrategyStandardImpl`, `globally_quoted_identifiers=true`), foreign key, unique constraint, check constraint và dữ liệu mẫu.
4. **Quy định bảo toàn dữ liệu & Hướng dẫn `README.md`:**
   - Tài liệu SQL gốc ngoài repository phải giữ nguyên; mọi điều chỉnh dùng bản sao triển khai hoặc migration/seed trong repo.
   - Phải hướng dẫn rõ trong `README.md`:
     - `docker compose down`: Dừng hệ thống và **giữ nguyên dữ liệu**.
     - `docker compose down -v && docker compose up -d --build`: Xóa toàn bộ dữ liệu trong volume dự án và khởi tạo lại môi trường demo.
   - Không tự ý xóa volume hoặc reset CSDL đang chứa dữ liệu người dùng.

---

## 5. Tiêu chuẩn chất lượng dữ liệu mẫu

Dữ liệu mẫu phải tạo cảm giác một bệnh viện đang hoạt động thật (tổng hợp giả lập, tuyệt đối không dùng dữ liệu người thật), không chấp nhận dữ liệu đối phó CRUD.

- **Tên người:** Sử dụng họ tên tiếng Việt đầy đủ, tự nhiên, đa dạng (ví dụ: *Nguyễn Minh Hoàng*, *Trần Thị Ngọc Anh*, *Phạm Đức Huy*, *Lê Hoàng Thu Hà*); **cấm** tên placeholder như *Nguyễn Văn A*, *Trần Thị B*, *Bệnh nhân 001*, *Bác sĩ Test*, *User Demo*, *Nhân viên ABC* hoặc `Lorem ipsum`. Cho phép trùng họ tên hợp lý để kiểm thử phân biệt bằng mã định danh.
- **Chất lượng dữ liệu nghiệp vụ:**
  - Khoa phòng, chức danh, vị trí việc làm, chuyên môn có ý nghĩa thực tế; danh mục thuốc, dịch vụ, ICD-10 bám theo nguồn thiết kế V2.
  - Nhất quán giữa người bệnh, lượt khám, bệnh án, nhân viên, giấy phép hành nghề và khoa phòng.
  - Phủ đủ các trạng thái nghiệp vụ, đủ lớn để test tìm kiếm/lọc/phân trang, phục vụ được luồng chính, luồng thay thế, ngoại lệ và kiểm thử phân quyền theo vai trò & phạm vi.
  - **Tính thời sự cho ngày demo (`TD-PS-CON-02`):** Hệ thống sử dụng múi giờ chuẩn **`Asia/Ho_Chi_Minh`**. Khi khởi tạo/seed lần đầu, dữ liệu lượt khám, lịch hẹn, cảnh báo, chấm công phải có mốc ngày hợp lý quanh ngày khởi tạo để màn hình "trong ngày" có dữ liệu hoạt động thật, tái tạo được khi reset volume demo; **tuyệt đối không tự sửa/đột biến dữ liệu mỗi lần restart container**.

---

## 6. Tiêu chuẩn UX — Usability First

Đánh giá giao diện ở quy mô bệnh viện thật (hàng trăm lượt khám/ngày, nhiều khoa phòng, nhiều người dùng đồng thời):

1. **Tìm kiếm và lựa chọn dữ liệu:**
   - **Tuyệt đối không** dùng dropdown tải toàn bộ danh sách bệnh nhân, nhân viên, thuốc, dịch vụ hoặc danh mục lớn.
   - Sử dụng searchable autocomplete / selector với: **server-side search**, **server-side pagination/filtering/sorting**, **debounce**, giới hạn số kết quả theo thiết kế.
   - Hỗ trợ tìm kiếm **tiếng Việt có dấu và không dấu**, tìm theo mã định danh và trường nghiệp vụ phù hợp; hiển thị đủ thông tin phụ (năm sinh, khoa, SĐT/CCCD che bớt…) để phân biệt người trùng tên.
   - Chỉ trả về dữ liệu trong phạm vi quyền người dùng; không tải cả bảng lớn về frontend rồi mới lọc/phân trang.
2. **Thiết kế theo ngữ cảnh người dùng:**
   - Hiển thị ưu tiên thông tin cần thiết cho tác vụ (ví dụ bác sĩ ưu tiên thấy lượt khám của khoa/phòng/ca mình phụ trách), giảm thao tác thừa, đặt mặc định hợp lý, tránh chọn nhầm đối tượng.
3. **Phản hồi tương tác bắt buộc trên mọi màn hình:**
   - Đầy đủ: **Loading state**, **Empty state** có ý nghĩa, **Error state** + nút thử lại khi phù hợp.
   - Validation tại trường nhập liệu; thông báo thành công/thất bại rõ ràng bằng tiếng Việt.
   - Hộp thoại xác nhận trước thao tác nguy hiểm hoặc không thể hoàn tác.
   - Chống gửi trùng request (double-submit) khi đang xử lý; giữ bộ lọc/ngữ cảnh khi quay lại danh sách khi phù hợp.
   - **Cấm** dùng `window.alert` / `window.confirm` mặc định của trình duyệt làm giải pháp chung.

---

## 7. Tiêu chuẩn giao diện

Sử dụng mockup V2 (`IV.4_Mockup_SmartHMS.html`) làm căn cứ triển khai:
- Tiếng Việt nhất quán theo thuật ngữ y tế/bệnh viện trong tài liệu V2.
- Design system thống nhất (màu sắc, typography, spacing, button, form, table, modal); ưu tiên component dùng chung.
- Tối ưu sử dụng trên **desktop và tablet**; mật độ thông tin hợp lý, dễ đọc, độ tương phản tốt; hạn chế animation trang trí thừa.
- Không tràn nội dung/chồng lấn component; không có nút chết; không có màn hình placeholder giả làm chức năng hoàn chỉnh; không hiển thị 8 module ngoài phạm vi như thể đã triển khai đầy đủ.
- Không hardcode dữ liệu nghiệp vụ trong frontend; không dùng `localStorage` thay thế database/backend nghiệp vụ.

---

## 8. Controlled Engineering Autonomy — Trao quyền kỹ thuật

Coding Agent được trao quyền **chủ động** giải quyết các bất hợp lý trong mockup và thiết kế triển khai với tư duy kỹ sư phần mềm, không sao chép máy móc nếu thiết kế gây khó dùng.

- **Phạm vi được phép chủ động (không cần PM duyệt trước):**
  - Cải thiện tìm kiếm, lọc, phân trang, cơ chế chọn đối tượng.
  - Cải thiện bố cục, trình bày thông tin, giảm thao tác thừa.
  - Bổ sung API phụ trợ cần thiết (`TD-ISS-03`, ví dụ API `GET` lookup/detail theo chuẩn `IV.0`; bắt buộc kiểm tra RBAC/Scope `IV.1` + ghi audit, không mở rộng sang quy trình đầy đủ của 7 module ngoài phạm vi).
  - Tối ưu truy vấn, hiệu năng, validation, phản hồi tương tác và refactor component.
- **Điều kiện giới hạn bắt buộc:**
  - Có lý do kỹ thuật/nghiệp vụ rõ ràng và giải quyết vấn đề thực tế.
  - Không thay đổi mục tiêu và kết quả use case; không làm sai business rule.
  - Không mở rộng quyền truy cập actor; không mở rộng phạm vi sản phẩm sang 8 module ngoài phạm vi.
  - Không cắt bỏ chức năng chỉ để giảm công sức lập trình.
- **Thẩm quyền PM:** Mọi thay đổi ảnh hưởng đến nghiệp vụ, phân quyền, phạm vi sản phẩm hoặc quyết định thiết kế cốt lõi chưa được trao quyền **phải ghi nhận để PM xác nhận**.
- **Ghi nhận sai khác:** Mọi khác biệt có ý nghĩa so với mockup/thiết kế gốc phải ghi vào `docs/DESIGN_DEVIATIONS.md` đủ 9 mục bắt buộc; không chỉnh sửa tài liệu/mockup gốc để hợp thức hóa sai khác.

---

## 9. Tiêu chuẩn bảo mật và tính toàn vẹn

- Authentication & Authorization thực sự (Spring Security), **Deny by default**.
- **Chính sách Cookie & CSRF (`TD-PS-CON-01`):** Phiên đăng nhập sử dụng cookie **`HttpOnly` + `SameSite=Strict`**. Ở profile demo local (`http://localhost:8080`), cho phép `Secure=false` đi kèm **bảo vệ CSRF** và giới hạn cấu hình loopback/env; ở profile triển khai HTTPS thực tế, bắt buộc bật **`Secure=true`**.
- Kiểm tra mã quyền **và** phạm vi truy cập dữ liệu (`R/K/V/V4/T`, trong đó `UC-EMR-34` dùng phạm vi **`T` — 4 giờ** theo `TD-CON-04`) ở backend; kiểm tra quyền từng đối tượng để chống IDOR; không chỉ ẩn nút trên UI.
- Không lưu mật khẩu plaintext; không trả mật khẩu, `matKhauBam` hoặc dữ liệu nhạy cảm dư thừa qua API.
- Ghi nhật ký bất biến (`tblNhatKy`) theo thiết kế.
- `@Transactional` cho thao tác nghiệp vụ đa bước; **optimistic locking** qua cột `phienBan`.
- Validation ở cả frontend và backend; không xóa cứng dữ liệu nghiệp vụ trái thiết kế.
- Chuẩn hóa lỗi API, không trả stack trace cho người dùng; không tắt cơ chế bảo mật để test/demo pass.
- Chỉ sử dụng dữ liệu giả lập và tài khoản demo; không tuyên bố sản phẩm đạt chuẩn triển khai bệnh viện thật khi chưa qua kiểm định thực tế.

---

## 10. Tiêu chuẩn source code

- Tuân thủ kiến trúc 5 gói và ranh giới module; không dồn nghiệp vụ vào Controller hoặc React component; không trùng lặp logic; không tạo abstraction quá mức.
- Không tạo implementation giả để build/test pass; không nuốt exception im lặng; không để lại code chết, dependency thừa hoặc `TODO` thay cho chức năng bắt buộc.
- **Quy ước comment đầu mọi function/method do đội dự án viết** — gồm **đúng 2 thông tin** (không thêm trường thứ ba):
  1. **Người thực hiện** (đúng phân công/trách nhiệm thực tế được PM xác nhận, không tự ý gán tên thành viên chưa tham gia).
  2. **Mục đích của function/method**.

---

## 11. Kiểm thử và Definition of Done

### 11.1. Definition of Done (DoD) của một Use Case
Một use case chỉ được đánh dấu hoàn thành khi đạt đủ 10 điều kiện:
1. Đáp ứng đặc tả và toàn bộ `BR-*` liên quan.
2. Giao diện hoạt động đầy đủ trên trình duyệt thực tế.
3. Backend thực hiện nghiệp vụ thực tế.
4. Dữ liệu lưu trữ đúng trong PostgreSQL.
5. Kiểm tra quyền và phạm vi dữ liệu đầy đủ.
6. Xử lý luồng chính, luồng thay thế và ngoại lệ.
7. Validation và thông báo lỗi đầy đủ.
8. UX phù hợp quy mô dữ liệu bệnh viện.
9. Tuân thủ quy ước source code (5 gói, comment 2 thông tin).
10. Có kết quả kiểm thử thực tế.

### 11.2. Chiến lược & Trạng thái kiểm thử
- **Các loại kiểm thử ưu tiên:** Unit test (`BR-*` quan trọng), Integration test (PostgreSQL thật qua Testcontainers/Docker), kiểm thử phân quyền & truy cập trái phép, kiểm thử toàn vẹn & transaction, E2E test trên trình duyệt thật bằng **Playwright**, kiểm thử tìm kiếm/lọc/phân trang trên dữ liệu lớn, kiểm thử `docker compose up -d --build` từ sạch và restart/rebuild không mất dữ liệu.
- **Trung thực kết quả:** Không báo cáo `PASS` nếu chưa chạy thực tế. Phân biệt rạch ròi 5 trạng thái: `Implemented`, `Tested`, `Failed`, `Blocked`, `Not Implemented`.

---

## 12. Tiêu chuẩn bàn giao

Sản phẩm bàn giao cuối cùng tại repository phải có tối thiểu:
- `README.md`: Hướng dẫn khởi chạy, cấu hình và reset môi trường demo (`down` vs `down -v`).
- `AGENTS.md`: Quy tắc bắt buộc dành cho Coding Agent.
- `compose.yaml`: Cấu hình triển khai toàn bộ hệ thống.
- `.env.example`: Các biến môi trường có thể cấu hình.
- `docs/PRODUCT_STANDARDS.md`: Tài liệu này.
- `docs/DESIGN_DEVIATIONS.md`: Sổ ghi nhận sai khác với thiết kế/mockup gốc.
- `docs/DEMO_ACCOUNTS.md`: Danh sách tài khoản demo và vai trò.
- `docs/USE_CASE_MATRIX.md`: Tiến độ triển khai và kiểm thử từng use case.
- `docs/TESTING.md`: Hướng dẫn kiểm thử.
- `docs/KNOWN_ISSUES.md`: Lỗi và giới hạn còn tồn tại.
- `docs/ARCHITECTURE.md`: Kiến trúc implementation thực tế.
