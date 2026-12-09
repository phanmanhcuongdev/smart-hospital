# DEMO_ACCOUNTS — Danh sách Tài khoản Demo đã Kiểm chứng Thực tế

Toàn bộ tài khoản bên dưới đã được đối chiếu trực tiếp trong bảng `smarthms."tblTaiKhoan"`, `tblNhanVien`, `tblKhoaPhong`, `tblGanVaiTro`, `tblGiayPhepHanhNghe` (seed `V2` + `V3..V5`) và kiểm chứng đăng nhập thực tế qua `/api/sys/dang-nhap` (`FoundationSmokeTest`, `18/18` backend tests, `11/11` Playwright E2E, và trình duyệt thật).

- **Mật khẩu chung cho toàn bộ tài khoản demo:** `SmartHMS@2026`

| Tên đăng nhập | Mã NV / Họ tên | Vai trò | Đơn vị / Phạm vi chính | Tình trạng CCHN ban đầu | Chức năng kiểm thử trọng tâm |
|---|---|---|---|---|---|
| `qtht01` | `NV0057` — Nguyễn Mạnh Dũng | `ROLE_QTHT` | `PKHTH` — Phòng Kế hoạch tổng hợp (`SYS`) | — | Quản lý tài khoản, vai trò, lưới quyền `PQ-04`, xử lý sự kiện lỗi `SYS-12`, tham số `SYS-15`, danh mục `SYS-16`, rà soát `SYS-20`; bị chặn `403` khỏi EMR/HR |
| `bgd01` | `NV0001` — Nguyễn Ngọc Trâm | `ROLE_BGD` | `PKHTH` — Phòng Kế hoạch tổng hợp (Toàn viện `V`, duyệt `V4`) | — | Duyệt quyền nhạy cảm `V4` (`SYS-10`), duyệt/thu hồi dự thảo quyết định nhân sự `V4` (`HR-15`, `HR-16`), tra cứu nhật ký (`SYS-13`), báo cáo nhân lực (`HR-19`) |
| `qlns01` | `NV0053` — Hoàng Minh Liên | `ROLE_QLNS` | `PTCCB` — Phòng Tổ chức cán bộ (`HR`) | Có (`DA_XAC_MINH`) | Hồ sơ nhân viên (`HR-01..05`), tổ chức & vị trí (`HR-07..09`), hợp đồng, GPHN (`CHO_XAC_MINH`, `TU_CHOI`, `THU_HOI`, lọc `90/30/7`), CME, soạn quyết định & điều chuyển |
| `bs01` | `NV0003` — Lý Đức Phong | `ROLE_BS`, `ROLE_TK` | `KKB` — Khoa Khám bệnh (Trưởng khoa & BS) | Có (`DA_XAC_MINH`) | Xem DS & khám KKB, chẩn đoán & AI ICD-10 (`EMR-36`), chỉ định CLS, kê/phát hành đơn, xác nhận cảnh báo CLS 30p (`EMR-15`), duyệt/khóa bệnh án `V4` (`EMR-30`), duyệt V4 giấy chuyển tuyến/bổ sung, đề nghị quyền `SYS-09` |
| `bs02` | `NV0004` — Trần Văn Kiên | `ROLE_BS` | `KKB` — Khoa Khám bệnh (Bác sĩ điều trị) | Chưa có CCHN `DA_XAC_MINH` ở seed gốc *(xem lưu ý)* | Thử nghiệm luồng chặn khi thiếu CCHN hợp lệ; sau khi `qlns01` ghi/xác minh CCHN (`HR-10, 11`), kiểm thử khám, hội chẩn (`EMR-22`), giấy ra viện (`EMR-27`), chuyển tuyến (`EMR-28`), trình ký (`EMR-29`), mở khẩn cấp 4h (`EMR-34`) |
| `dd01` | `NV0020` — Huỳnh Thành Đông | `ROLE_DD` | `KKB` — Khoa Khám bệnh (Điều dưỡng) | — | Chuyển `CHO_KHAM -> VANG -> DANG_KHAM` (`EMR-03`), ghi & thay thế sinh hiệu (`EMR-04, 05`), xử lý cảnh báo sinh hiệu 10p (`EMR-25`), xác nhận y lệnh (`EMR-23`), phiếu chăm sóc (`EMR-24`), lập giao ca (`EMR-26`) |
| `dd02` | `NV0021` — Nguyễn Mạnh Hải | `ROLE_DD` | `KKB` — Khoa Khám bệnh (Điều dưỡng) | — | Nhận bàn giao ca điều dưỡng từ `dd01` (`EMR-26`, kiểm tra khác người lập giao ca) |
| `ktv01` | `NV0036` — Nguyễn Xuân An | `ROLE_KTV` | `KXN` — Khoa Xét nghiệm | Có (`DA_XAC_MINH`) | Xem hàng đợi CLS khoa XN, cập nhật tiến độ `DA_NHAN -> DANG_THUC_HIEN` (`EMR-12`), trả kết quả LIS mô phỏng hoặc nhập tay fallback & phát cảnh báo nguy kịch (`EMR-13`) |
| `lt01` | `NV0044` — Nguyễn Phương Mai | `ROLE_LT` | `KKB` — Khoa Khám bệnh (Tiếp đón) | — | Tra cứu người bệnh (`PAT`), tra cứu bác sĩ qua API chuyên biệt (`DEV-007`), mở lượt khám mới (`EMR-02`) |
| `qlhs01` | `NV0055` — Dương Tuấn Phúc | `ROLE_QLHS` | `PKHTH` — Phòng Kế hoạch tổng hợp (Lưu trữ toàn viện `V`) | — | Tra cứu bệnh án toàn viện, duyệt/thu hồi cho mượn bệnh án `V4` (`EMR-33`), hậu kiểm mở hồ sơ khẩn cấp (`EMR-34`), xem nhật ký truy cập EMR (`EMR-35`) |

> **Lưu ý kiểm thử thực tế với `bs02` (`NV0004`):** Trong dữ liệu seed gốc, `NV0004` không có chứng chỉ hành nghề `DA_XAC_MINH` còn hạn (để phục vụ kiểm thử nghiệp vụ bắt buộc có CCHN). Khi UAT các luồng lập hồ sơ của bác sĩ thứ hai để tách vai trò bốn mắt `V4` với `bs01`, kiểm thử viên dùng `qlns01` vào `Giấy phép & Hết hạn` (hoặc chi tiết nhân viên `NV0004`) ghi & xác minh CCHN trước khi `bs02` thực hiện chẩn đoán/kê đơn/trình ký (`UAT-HR-03` → `UAT-EMR-03..08`).
