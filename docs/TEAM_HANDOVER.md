# TEAM_HANDOVER — Hướng dẫn Nhận bàn giao & Thực hiện Kiểm thử UAT cho Nhóm Dự án

Tài liệu này hướng dẫn các thành viên nhóm tiếp nhận phiên bản **SmartHMS V2 trên nhánh `main`**, chạy kiểm thử chấp nhận độc lập và đóng góp sửa lỗi (nếu phát hiện trong UAT).

---

## 1. Bước 1 — Clone & Khởi chạy Hệ thống

1. Bảo đảm máy đã cài **Docker** và **Docker Compose** (không cần cài Java, Maven, Node.js hay PostgreSQL để chạy UAT).
2. Clone repository và khởi chạy toàn bộ 3 service (`frontend`, `backend`, `postgres`):
   ```bash
   git clone --branch main https://github.com/phanmanhcuongdev/smart-hospital.git
   cd smart-hospital
   docker compose up -d --build
   ```
3. Kiểm tra trạng thái container:
   ```bash
   docker compose ps
   ```
   Cả ba container phải đạt `(healthy)`. Giao diện mở ở `http://localhost:8080`. Lần đầu trên DB trống, Flyway tự chạy V1–V8 và nạp dữ liệu mẫu.

---

## 2. Bước 2 — Nhận Vai trò & Chuẩn bị Kiểm thử

1. Mở [DEMO_ACCOUNTS.md](DEMO_ACCOUNTS.md) để chọn đúng tài khoản mẫu (`qtht01`, `bgd01`, `qlns01`, `lt01`, `dd01`, `dd02`, `ktv01`, `bs01`, `bs02`, `qlhs01` — mật khẩu chung `SmartHMS@2026`).
2. Đọc đặc tả nghiệp vụ (`UC-*`, `BR-*`) và ma trận phạm vi quyền tương ứng với phân hệ mình phụ trách trong [USE_CASE_MATRIX.md](USE_CASE_MATRIX.md) và [KNOWN_ISSUES.md](KNOWN_ISSUES.md) (lưu ý ranh giới 71 UC và các adapter mô phỏng `TD-ISS-05`).
3. Đối chiếu tài liệu tiêu chuẩn giao diện/bảo mật tại [PRODUCT_STANDARDS.md](PRODUCT_STANDARDS.md).

---

## 3. Bước 3 — Thực hiện Checklist UAT Độc lập (`22` Kịch bản)

Mở [regression-review/TEAM_UAT_CHECKLIST.md](regression-review/TEAM_UAT_CHECKLIST.md) (toàn bộ trường kết quả hiện đang để trống cho nhóm tự điền):
1. Điền **Đợt UAT / Ngày thực hiện**, **Trình duyệt & Độ phân giải** (khuyến nghị kiểm thử trên desktop `≥ 1280×900` và kiểm tra thêm responsive tablet `~800px`) cùng tên thành viên thực hiện ở phần đầu bảng.
2. Thực hiện lần lượt từng kịch bản (`UAT-SYS-01..05`, `UAT-HR-01..05`, `UAT-EMR-01..09`, `UAT-OPS-01..03`):
   - Kiểm tra cả luồng chính, thao tác `F5` tải lại trang để xác minh lưu PostgreSQL thật, lẫn các trường hợp âm bản (bị chặn `403`/`400`).
   - Ghi trung thực vào cột **Kết quả thực tế**, đánh dấu **Đạt / Không đạt**, ghi rõ **Người test & Ngày**, và đính kèm **Bằng chứng / Mã lỗi** (ảnh chụp màn hình, URL, request ID/mã HTTP nếu lỗi).
   - **Lưu ý dữ liệu UAT:** Dùng `docker compose down` khi dừng máy để giữ lại dữ liệu đã test; chỉ dùng `docker compose down -v` khi thực sự muốn xóa sạch volume để khởi tạo lại dữ liệu gốc.

---

## 4. Bước 4 — Báo cáo Lỗi Phát hiện trong UAT

Khi phát hiện kịch bản `Không đạt` hoặc bất thường giao diện/nghiệp vụ, ghi nhận đầy đủ tối thiểu 6 mục (trong Issue hoặc phần tổng kết cuối checklist):
1. **Mã kịch bản (`UAT-*`) & UC liên quan (`UC-*`).**
2. **Tài khoản / Vai trò thực hiện & Dữ liệu đầu vào** (ví dụ mã lượt khám, mã nhân viên, thuốc).
3. **Các bước tái hiện chi tiết.**
4. **Kết quả mong đợi vs Kết quả thực tế** (kèm thông báo lỗi trên UI, HTTP status ở Network tab hoặc log từ `docker compose logs backend`).
5. **Ảnh chụp màn hình hoặc độ phân giải trình duyệt.**

---

## 5. Bước 5 — Quy trình Sửa lỗi, Kiểm thử Hồi quy & Tạo Pull Request

Thành viên nhóm được phân công xử lý lỗi làm việc theo đúng quy trình Git:
1. Tạo nhánh mới từ `main` mới nhất (không sửa trực tiếp lên `main` hoặc nhánh `v1`):
   ```bash
   git checkout main
   git pull origin main
   git checkout -b fix/<ma-uc-hoac-ten-loi>
   ```
2. Tuân thủ quy ước mã nguồn trong [PRODUCT_STANDARDS.md](PRODUCT_STANDARDS.md) mục 10 (kiến trúc 5 gói, không gọi chéo repository module khác, mọi hàm/method mới hoặc sửa có comment 2 thông tin: `Người thực hiện` và `Mục đích`).
3. Bổ sung **kiểm thử hồi quy** (backend JUnit/Testcontainers hoặc Playwright E2E) bao phủ chính lỗi vừa sửa; không làm yếu các assertion cũ.
4. Chạy xác minh bắt buộc trước khi đẩy code:
   ```bash
   cd backend && .\mvnw.cmd test
   cd ../frontend && npm run build
   # Kiểm chứng Docker sạch trên cổng cô lập hoặc stack test
   ```
5. Push nhánh `fix/...` lên `origin` và mở **Pull Request** vào `main` (đính kèm mô tả nguyên nhân gốc, file đã sửa và kết quả chạy test) để PM review trước khi merge.
