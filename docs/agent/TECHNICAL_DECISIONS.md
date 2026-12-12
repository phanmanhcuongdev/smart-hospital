# TECHNICAL_DECISIONS — Sổ Quyết định Kỹ thuật SmartHMS V2

Tài liệu này là **nguồn chuẩn duy nhất (Single Source of Truth)** ghi nhận toàn bộ quyết định kỹ thuật và xử lý điểm mở do PM phê duyệt trước khi lập kế hoạch và triển khai SmartHMS V2.

---

## 1. Quy ước Trạng thái Quyết định

| Trạng thái | Ý nghĩa | Quy tắc áp dụng |
|---|---|---|
| `DECIDED` | PM đã chốt hướng giải quyết chính thức ở mức thiết kế/kế hoạch | Được phép đưa vào kế hoạch lập trình; **chưa** đồng nghĩa đã triển khai hoặc kiểm thử |
| `VERIFIED` | Đã triển khai trong mã nguồn/CSDL và xác minh bằng kiểm thử thực tế | **Chỉ** được chuyển từ `DECIDED` sang `VERIFIED` sau khi có code, build và kết quả test chạy thực tế sau chỉnh sửa cuối |
| `DEFERRED` | Tạm hoãn khỏi baseline lập trình hiện tại | Giữ trong tài liệu tham chiếu/tài liệu bệnh viện, không đưa vào sprint triển khai EMR/HR |
| `OPEN` | Chưa có quyết định cuối cùng nhưng không chặn khởi động kế hoạch chung | Cần chốt trước khi lập trình hạng mục phụ thuộc trực tiếp |
| `BLOCKED` | Bị chặn, không thể tiếp tục hạng mục liên quan | Phải báo cáo rõ điểm chặn và dừng phần việc bị ảnh hưởng |

> **Lưu ý kiểm soát:** Mọi quyết định dưới đây đang ở trạng thái **`DECIDED`** (chưa khởi tạo code, Docker hay CSDL). Không được đánh dấu `VERIFIED` khi chưa có bằng chứng thực thi.

---

## 2. Ma trận Phạm vi Triển khai (5 mức)

| Mức phạm vi | Ký hiệu | Thành phần thuộc phạm vi | Quy tắc triển khai |
|---|---|---|---|
| Triển khai đầy đủ | `FULL_IMPLEMENTATION` | `EMR` (`UC-EMR-01..36`, bao gồm cả 4 UC mức `M`), `HR` (`UC-HR-01..19`) | Triển khai đầy đủ UI, API, nghiệp vụ, phân quyền RBAC/Scope/Context, audit, test |
| Hạ tầng dùng chung | `COMMON_INFRASTRUCTURE` | `common` (bảo mật, exception, audit, i18n/config, JPA/Flyway, health) + `SYS` (`UC-SYS-01..13`, `UC-SYS-15`, `UC-SYS-16`, `UC-SYS-20`) | Triển khai đầy đủ để vận hành hệ thống, bảo mật, người dùng, cấu hình, nhật ký |
| Phụ thuộc tối thiểu | `MINIMAL_DEPENDENCY` | Lược đồ + seed đầy đủ 122 bảng của cả 10 module trong PostgreSQL; lớp đọc/tra cứu/adapter/FK tối thiểu cho `PAT`, `PHA`, `BIL` (và `APT`, `ADM`, `SCH`, `IOT` chỉ ở điểm nối bắt buộc của EMR/HR) | Chỉ tạo entity/repository/service tra cứu tối thiểu hoặc API phụ trợ phục vụ FK & luồng EMR/HR; **không** xây dựng quy trình/UI đầy đủ của các module đó |
| Tích hợp mô phỏng | `SIMULATED_INTEGRATION` | `UC-EMR-36` (AI gợi ý ICD-10 tất định), `LIS/PACS`, `BHXH/BHYT`, `VNeID`, cổng thanh toán/IoT/Đơn thuốc quốc gia, ký điện tử xác thực lại (`re-auth`) | Mô phỏng có cấu trúc, trạng thái rõ ràng (`Chưa kết nối`, `Đang chờ xử lý`, `Đã nhận kết quả mô phỏng`, `Thất bại`) và luồng nhập/xác nhận thủ công fallback; không giả lập thành công ngầm |
| Ngoài phạm vi | `OUT_OF_SCOPE` | Triển khai đầy đủ 7 module (`PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT`) và `UC-SYS-14`, `UC-SYS-17`, `UC-SYS-18`, `UC-SYS-19` | Không triển khai trong baseline; ngoại lệ duy nhất là phần tử tối thiểu nếu là phụ thuộc bắt buộc về bảo mật hoặc nghiệp vụ EMR/HR (phải ghi nhận lý do tại đây) |

---

## 3. Quyết định Xử lý Các Vấn đề Cốt lõi (`ISS-01..05`)

### TD-ISS-01 (`ISS-01`) — Nguồn thiết kế chuẩn
- **Trạng thái:** `DECIDED`
- **Quyết định:** Chấp nhận việc kho tài liệu V2 không có các file `<MOD>.json` hay bộ tài liệu tách riêng cho lập trình. Sử dụng trực tiếp 4 nguồn chuẩn hiện có: Pha III (nghiệp vụ/UC/BR), Pha IV (kiến trúc/API/RBAC/lớp/màn hình), SQL (schema/ràng buộc/seed), và HTML mockup (giao diện/tương tác). Không khôi phục hay tái tạo hàng loạt `<MOD>.json`.
- **Thứ tự ưu tiên khi có mâu thuẫn:**
  1. Quyết định đã được PM xác nhận (`TECHNICAL_DECISIONS.md`).
  2. Đặc tả nghiệp vụ Pha III khi xác định hành vi hệ thống.
  3. Thiết kế chi tiết Pha IV khi xác định cấu trúc mã nguồn.
  4. Schema SQL khi xác định cấu trúc CSDL thực tế (trừ lỗi thiết kế đã xác nhận cần sửa như `ISS-04`).
  5. *Controlled Engineering Autonomy* cho các bất hợp lý thuần túy về UI/UX và kỹ thuật (phải ghi vào `docs/DESIGN_DEVIATIONS.md`).
- **Tài liệu ảnh hưởng:** `docs/agent/DOCUMENT_SCOPE.md`, `docs/agent/PROJECT_SCOPE.md`, `docs/PRODUCT_STANDARDS.md`.

### TD-ISS-02 (`ISS-02`) — Ranh giới triển khai EMR, HR, SYS và 7 module còn lại
- **Trạng thái:** `DECIDED`
- **Quyết định:**
  - **EMR:** Triển khai đầy đủ `UC-EMR-01..36` (không loại bỏ 4 UC mức mong muốn `M`).
  - **HR:** Triển khai đầy đủ `UC-HR-01..19`.
  - **SYS:** Triển khai `UC-SYS-01..13`, `UC-SYS-15`, `UC-SYS-16`, `UC-SYS-20`. Loại khỏi baseline các UC `UC-SYS-14`, `UC-SYS-17`, `UC-SYS-18`, `UC-SYS-19` (trừ trường hợp phát hiện thành phần phụ thuộc bắt buộc cho bảo mật hoặc EMR/HR thì được làm tối thiểu và ghi rõ lý do).
  - **7 module còn lại (`PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT`):** Giữ toàn bộ 122 bảng + dữ liệu mẫu trong PostgreSQL để bảo toàn khóa ngoại; chỉ triển khai tầng đọc/tra cứu/adapter/fallback tối thiểu ở những điểm nối mà EMR hoặc HR sử dụng trực tiếp.
- **Tài liệu ảnh hưởng:** `docs/agent/PROJECT_SCOPE.md`, `docs/agent/OPEN_ISSUES.md`.

### TD-ISS-03 (`ISS-03`) — API và màn hình phụ trợ chưa liệt kê tường minh trong IV.2.*
- **Trạng thái:** `DECIDED`
- **Quyết định:** Cho phép bổ sung các API tra cứu danh mục, chi tiết bản ghi, hỗ trợ phân trang/tìm kiếm và thành phần UI phụ trợ còn thiếu (ví dụ chi tiết khoa/phòng/giường, tra cứu nhân viên/bệnh nhân/thuốc/dịch vụ cho màn hình EMR/HR) để luồng UI trong mockup hoạt động thông suốt.
- **Ràng buộc:** Tuân thủ quy ước đặt tên API/DTO trong `IV.0`, bắt buộc đi qua cơ chế phân quyền `IV.1` (Role + Scope + Context) và audit; không mở rộng sang quy trình nghiệp vụ đầy đủ của 7 module ngoài phạm vi; ghi nhận các endpoint bổ sung vào `docs/DESIGN_DEVIATIONS.md`.
- **Tài liệu ảnh hưởng:** `docs/DESIGN_DEVIATIONS.md`, `docs/PRODUCT_STANDARDS.md`, `docs/agent/PROJECT_SCOPE.md`.

### TD-ISS-04 (`ISS-04`) — Đồng bộ trạng thái `TU_CHOI` cho giấy phép hành nghề
- **Trạng thái:** `DECIDED`
- **Quyết định:** Chính thức bổ sung giá trị `'TU_CHOI'` vào miền giá trị của `tblGiayPhepHanhNghe.trangThaiXacMinh` (cùng `'CHO_XAC_MINH'`, `'DA_XAC_MINH'`, `'THU_HOI'`) để khớp quy trình từ chối xác minh trong `UC-HR-11`.
- **Phạm vi đồng bộ bắt buộc:** Flyway migration sửa `CHECK` constraint trên CSDL (`ck_tblGiayPhepHanhNghe_trangThaiXacMinh`), Enum/Entity backend, logic chuyển trạng thái & lý do từ chối ở `UC-HR-11`, OpenAPI schema, nhãn/màu UI frontend và test tích hợp.
- **Tài liệu ảnh hưởng:** `docs/DESIGN_DEVIATIONS.md`, `docs/PRODUCT_STANDARDS.md`, `docs/agent/PROJECT_SCOPE.md`.

### TD-ISS-05 (`ISS-05`) — Mức độ mô phỏng tích hợp ngoài và ký điện tử
- **Trạng thái:** `DECIDED`
- **Quyết định:**
  - Các tích hợp ngoài không có hạ tầng thật trong môi trường đồ án (`UC-EMR-36` AI gợi ý ICD-10, `LIS/PACS`, `BHXH/BHYT`, `VNeID`, cổng thanh toán/IoT/Đơn thuốc quốc gia) được triển khai qua cổng adapter mô phỏng có cấu trúc:
    - `UC-EMR-36`: Dùng thuật toán/bộ luật tất định (rule-based/keyword mapping trên danh mục ICD-10 trong CSDL) trả về gợi ý có độ tin cậy giải thích được; không phụ thuộc LLM API bên ngoài thiếu ổn định.
    - Tất cả tích hợp ngoài phải hiển thị rõ trạng thái xử lý (`Chưa kết nối`, `Đang chờ xử lý`, `Đã nhận kết quả mô phỏng`, `Thất bại`), có nhật ký audit và có luồng nhập/xác nhận thủ công (manual fallback) để bác sĩ/nhân sự hoàn thành nghiệp vụ.
  - Ký điện tử bệnh án/đơn/tài liệu sử dụng cơ chế xác thực lại (re-authentication mật khẩu/PIN mô phỏng) + lưu dấu vết người ký, thời gian ký, hash nội dung; ghi rõ đây là mô phỏng chữ ký số trong phạm vi đồ án, chưa tích hợp USB Token/CA thật.
- **Tài liệu ảnh hưởng:** `docs/PRODUCT_STANDARDS.md`, `docs/agent/PROJECT_SCOPE.md`, `docs/DESIGN_DEVIATIONS.md`.

---

## 4. Quyết định Xử lý Mâu thuẫn Kỹ thuật Tài liệu V2 (`CON-01..07`) & Phân loại Tài liệu

| Mã | Vấn đề gốc | Quyết định của PM | Trạng thái | Nơi áp dụng |
|---|---|---|---|---|
| `TD-CON-01` | `CON-01`: Bảng phương thức `3.xb` / sơ đồ tĩnh ghi `id: int` và trả `: boolean` trái với `IV.0` & SQL | Lấy SQL & `IV.0` làm chuẩn: toàn bộ ID thực thể dùng **`UUID`** (trừ trường hợp bảng tham số/danh mục trong SQL quy định kiểu khác); API mutation & Service chuẩn hóa nhận/trả **DTO `*YeuCau`/`*PhanHoi`** (và `ApiPhanHoi<T>`), không dùng `int` hay trả `boolean` thô | `DECIDED` | `docs/DESIGN_DEVIATIONS.md`, Backend EMR/HR/SYS |
| `TD-CON-02` | `CON-02`: `IV.2.5` ghi `CanhBaoController.xacNhanCanhBaoKetQua` nhận `CanhBaoSinhHieu`; `UC-EMR-35` ghi `Trang BenhAnPhanHoi` (3.30) vs `NhatKy[]` (3.6b) | Sửa `xacNhanCanhBaoKetQua` dùng DTO xác nhận cảnh báo kết quả CLS riêng; thống nhất `UC-EMR-35` (`GET /api/emr/nhat-ky-truy-cap`) trả về `Trang<NhatKyPhanHoi>` (phân trang chuẩn) | `DECIDED` | `docs/DESIGN_DEVIATIONS.md`, Backend EMR |
| `TD-CON-03` | `CON-03`: `tblThamSo` chỉ có `CANH_BAO_GIAY_PHEP_TRUOC_NGAY='60'` (lệch `BR-HR-05`: `90, 30, 7` ngày) và gộp `HAN_XAC_NHAN_CANH_BAO_PHUT='5'` (lệch `UC-EMR-15`: `30` phút và `UC-EMR-25`: `10` phút) | Chuẩn hóa tham số qua Flyway migration: hỗ trợ đủ 3 mốc cảnh báo giấy phép `90,30,7` ngày theo `BR-HR-05` (`UC-HR-12`) và tách riêng thời hạn xác nhận **cảnh báo kết quả nguy kịch CLS (`30` phút — `UC-EMR-15`)** vs **cảnh báo sinh hiệu bất thường (`10` phút — `UC-EMR-25`)**, cho phép cấu hình trong `tblThamSo` | `DECIDED` | `docs/DESIGN_DEVIATIONS.md`, `docs/PRODUCT_STANDARDS.md` |
| `TD-CON-04` | `CON-04`: Phạm vi quyền `UC-EMR-34` mâu thuẫn giữa `III.2.5` (`V4`), `IV.1` Phụ lục A (`X`) và `IV.1` quy tắc `PQ-06` (`T`) | Áp dụng phạm vi **`T` (Tạm thời — hiệu lực tối đa 4 giờ, bắt buộc nhập lý do khẩn cấp và ghi audit)** theo `PQ-06` để bảo vệ hồ sơ `EMR` | `DECIDED` | `docs/DESIGN_DEVIATIONS.md`, Security/EMR |
| `TD-CON-05` | `CON-05`: Chú thích bảng `4.1` trong `IV.2.2`/`IV.2.10` mô tả ngược chiều gọi service ở `NOI-HR-EMR-01` & `NOI-SYS-EMR-01` | Chuẩn hóa chiều gọi theo `III.4`, `IV.1` Bảng 1.3 và `V.5`: **EMR gọi Service/Adapter của HR** (kiểm tra giấy phép/trạng thái bác sĩ) và **EMR gọi Service/common của SYS** (kiểm quyền, ghi nhật ký) | `DECIDED` | `docs/agent/PROJECT_SCOPE.md`, Backend |
| `TD-CON-06` | `CON-06`: PostgreSQL 17 vs 18.4, đếm thực tế `37.962` dòng seed vs `37.931` ghi trong tài liệu, và câu sót V1 ở cuối `III.6` mục 10 | Chuẩn hóa runtime **PostgreSQL 17** theo `PRODUCT_STANDARDS.md`; nạp nguyên vẹn 122 bảng và 37.962 dòng seed thực tế (bảo toàn 270 FK); bỏ qua câu sót V1 trong `III.6` vì V2 triển khai lại hoàn toàn | `DECIDED` | `docs/PRODUCT_STANDARDS.md`, Database |
| `TD-CON-07` | `CON-07`: Thiếu file nguồn sơ đồ `.vpp` trong `Hinh_ve/_Nguon_VP` | Chấp nhận sử dụng 377 ảnh `.png` hiện có kết hợp đặc tả text/Markdown; các bổ sung/hiệu chỉnh thiết kế mới được ghi bằng Markdown/Mermaid trong `docs/` | `DECIDED` | `docs/agent/DOCUMENT_SCOPE.md`, `docs/agent/OPEN_ISSUES.md` |
| `TD-DOC-01` | Cập nhật phân loại tài liệu `REQUIRED` phục vụ lập trình EMR, HR và hạ tầng dùng chung | Chuyển `III.3_Yeu_cau_phi_chuc_nang.docx`, `III.4_Luong_nghiep_vu_lien_module.docx` và `III.2.10_SYS_Phan_tich.docx` từ `ON_DEMAND` lên `REQUIRED` (`13 REQUIRED`, `41 ON_DEMAND`, `122 EXCLUDED`, `385 UNVERIFIED`, tổng `561`) | `DECIDED` | `docs/agent/DOCUMENT_SCOPE.md` |

---

## 5. Quyết định Xử lý Mâu thuẫn Tiêu chuẩn Sản phẩm (`PS-CON-01..05`)

| Mã | Mâu thuẫn giữa V2 và Tiêu chuẩn bàn giao | Quyết định của PM | Trạng thái | Nơi áp dụng |
|---|---|---|---|---|
| `TD-PS-CON-01` | `IV.1` yêu cầu cookie `HttpOnly, Secure` + HTTPS, nhưng demo mặc định chạy HTTP tại `http://localhost:8080` | Hỗ trợ 2 profile cấu hình cookie rõ ràng: (1) Profile demo local (`http://localhost:8080`) dùng `HttpOnly` + `SameSite=Strict` + `Secure=false` kết hợp bảo vệ CSRF và ràng buộc host loopback/env cho phép; (2) Profile triển khai HTTPS/production bắt buộc `Secure=true` | `DECIDED` | `docs/PRODUCT_STANDARDS.md`, `docs/DESIGN_DEVIATIONS.md` |
| `TD-PS-CON-02` | Dữ liệu mẫu `SmartHMS_du_lieu_mau.sql` có mốc ngày cố định (`2026-09-02..2027-01-03`), không khớp ngày demo hiện tại | Khởi tạo dữ liệu demo theo múi giờ chuẩn `Asia/Ho_Chi_Minh`, dịch chuyển/khởi tạo mốc ngày lịch hẹn/lượt khám/chấm công demo quanh ngày khởi tạo ban đầu để màn hình hôm nay có dữ liệu hợp lý, và **tuyệt đối không** tự thay đổi/đột biến dữ liệu mỗi lần restart container | `DECIDED` | `docs/PRODUCT_STANDARDS.md`, `docs/DESIGN_DEVIATIONS.md` |
| `TD-PS-CON-03` | Tài liệu hạ tầng gốc nhắc tới phần cứng/môi trường bệnh viện đầy đủ không phù hợp demo 1 lệnh | Chốt kiến trúc Docker Compose đúng 3 service (`frontend`/Nginx, `backend`, `postgres`) phục vụ tại `http://localhost:8080` sau `docker compose up -d --build`; tách các hạng mục phần cứng bệnh viện (`GAP-NFR-01..03`, `ORG-01..06`) sang trạng thái `DEFERRED` | `DECIDED` | `docs/PRODUCT_STANDARDS.md`, `docs/agent/PROJECT_SCOPE.md` |
| `TD-PS-CON-04` | V2 cung cấp file SQL thô (`SmartHMS_schema.sql`, `SmartHMS_du_lieu_mau.sql`) cần tích hợp vào Flyway và xác minh đăng nhập tài khoản mẫu | Đóng gói schema gốc (`V1`) + seed gốc (`V2`) + migration sửa lỗi/bổ sung (`V3`: `TU_CHOI`, tách `tblThamSo`, điều chỉnh ngày demo nếu tách script) dưới Flyway tự chạy idempotent khi boot; kiểm tra tương thích BCrypt của seed `tblTaiKhoan` với mật khẩu demo thực tế trước khi bàn giao | `DECIDED` | `docs/PRODUCT_STANDARDS.md`, `docs/DESIGN_DEVIATIONS.md` |
| `TD-PS-CON-05` | Cân bằng giữa tiện ích kiểm tra API (Swagger/Actuator) và bảo mật | Bật OpenAPI/Swagger UI ở profile dev/demo phục vụ kiểm thử & nghiệm thu, cấu hình tắt hoặc yêu cầu xác thực ở profile prod; Spring Actuator chỉ mở công khai `/actuator/health` cho Docker healthcheck, chặn hoặc bảo vệ toàn bộ endpoint quản trị khác | `DECIDED` | `docs/PRODUCT_STANDARDS.md` |

## 6. Khắc phục UAT A2 và migration dữ liệu V6

- **Trạng thái:** `DECIDED`; A2, V1–V7 clean DB, và V7 clone UAT sau V6 đã được kiểm thử tích hợp.
- Bản dump UAT Vinh gửi ghi V6 đã áp dụng với checksum Flyway `1979997091`. Vì vậy `V6__chuan_hoa_du_lieu_mau_uat.sql` được lưu nguyên byte theo file gốc; mọi hiệu chỉnh sau V6 dùng số migration kế tiếp `V7`.
- `PhanQuyenQuanTriService.phanQuyen` chỉ xóa cặp quyền/phạm vi bị gỡ, giữ entity khi cặp không đổi và tạo entity mới khi thêm/đổi phạm vi. Quyền nhạy cảm thêm/đổi phạm vi tiếp tục `CHO_DUYET`.
- V7 chỉ thao tác UUID đã trích từ V2 trên đúng bảng đích: sửa 10 lượt V3 còn giờ vào tương lai, giữ dòng có `nguoiSua` hoặc `nguoiTao` khác `NULL`, sửa trạng thái sự kiện seed không đồng nghĩa với đã đồng bộ và tính lại hash A9 theo payload Java. Thứ tự dòng đơn thuốc được chốt `ngayTao, id` để SQL và Java thống nhất.
- **Bằng chứng:** DB sạch chạy V1–V7; test A1–A10 và hash A9 qua. Clone sau V6 giữ checksum V6, áp V7 một lần; restart Flyway không chạy lại. Snapshot 15 dòng có actor không đổi.
- **Giới hạn:** không có bản sao V1–V5 có UAT trước V6 để đối chiếu toàn bộ ID/dữ liệu qua migration gốc. V6 gốc chứa cập nhật tổng quát, giữ checksum đã áp dụng; V7 không thể đảo tác động cũ không rõ trên các bản ghi không có audit actor. Không chạy trên volume đang dùng.
- Bằng chứng và trạng thái kiểm thử theo lượt xem `docs/regression-review/A2_V6_STATUS.md`.

## 6. Prompt 2–7 contract and verification notes

- HR decisions effective in the future remain `DA_DUYET` and unapplied until the Vietnam-date worker applies them under lock; HR-18 remains immediate for effective-today transfers. Actual application is the boundary for SYS and SCH events.
- Borrowed EMR access is read-only and scoped to the exact encounter linked by the loan, the borrower, `DANG_MUON`, start date reached, and expiry not passed in `Asia/Ho_Chi_Minh`.
- UC-EMR-19 records distinct BIL and APT handoffs. HR application records SCH separately from SYS. No receiver is configured in this implementation, so outgoing states remain pending instead of reporting successful delivery.
- V8 is additive against existing tables to preserve the 122-table design and V1–V7 history. Its execution and restart behavior have not been verified in this turn.
- Full API/payload notes and acceptance cases: [PROMPT2_7_HANDOVER.md](../regression-review/PROMPT2_7_HANDOVER.md).
- Acceptance found that B2 described a valid cancellation path but the API had no operation to reach `DA_HUY`. Added `POST /api/emr/chan-doan/{id}/huy` with a required reason; it locks and validates the open encounter, requires an authorized licensed clinician, only cancels a primary diagnosis, preserves the row, and records the reason and audit transition. No schema migration is required.
- UC-EMR-19 completion is idempotent for an already `HOAN_THANH` encounter: the service takes a pessimistic lock and returns the saved encounter without changing its conclusion or recreating BIL/APT handoffs. Each destination retains its stable `<luotKhamId>:BIL` or `<luotKhamId>:APT` event ID and pending state; no receiver/retry worker is implied by this behavior.

## Prompt 3 vital-sign validation bounds

The incoming measurement plausibility checks currently reject: pulse outside 25–250 bpm, temperature outside 25–45 °C, incomplete systolic/diastolic pairs or values outside 40–300/20–200 mmHg and systolic ≤ diastolic, respiratory rate outside 4–80/min, SpO₂ outside 50–100%, weight outside 0.2–500 kg, and height outside 20–250 cm. These are implementation plausibility limits; clinical abnormal-but-plausible measurements continue through the existing alert workflow. They have not been clinically validated or runtime-tested in this turn.
