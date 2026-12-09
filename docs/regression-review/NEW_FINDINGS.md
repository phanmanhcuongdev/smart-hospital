# NEW_FINDINGS — Lỗi Mới & Phần Chưa Hoàn Thiện Độc lập Phát hiện Trong Hậu kiểm

Tài liệu này tổng hợp các lỗi mới phát sinh sau bản vá hoặc khe hở kỹ thuật còn sót lại được phát hiện trực tiếp qua đọc mã nguồn, chạy probe HTTP/DB trên stack cô lập `smarthms_regrev` (`http://127.0.0.1:28080`) và kiểm tra trình duyệt thật.

---

## Tổng hợp theo Mức độ Nghiêm trọng

| Severity | Số lượng | Danh sách mã |
|---|---:|---|
| `CRITICAL` | 0 | — |
| `HIGH` | 0 | — |
| `MEDIUM` | 2 | `NRV-001`, `NRV-002` |
| `LOW` | 3 | `NRV-003`, `NRV-004`, `NRV-005` |
| **Tổng cộng** | **5** | |

---

## Chi tiết Từng Finding Mới

### `NRV-001` (`MEDIUM`): `CanLamSangDonThuocService.capNhatTienDoCls` chưa chặn bệnh án `DA_KHOA` và thiếu khóa chuyển ngược trạng thái (`RV-006` / `UC-EMR-12`)
- **Module / UC liên quan:** `EMR` — `UC-EMR-12`, liên quan trực tiếp phần sót của `RV-006`.
- **Mô tả vấn đề:** Trong quá trình vá `RV-006`, các thao tác ghi lâm sàng chính đều đã gọi `traCuuService.kiemTraHoSoMoDeGhi(lk)` hoặc `traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(lk)` (kể cả `traKetQuaCls` và `huyChiDinh`). Tuy nhiên, `capNhatTienDoCls` (`PATCH /api/emr/chi-dinh/{id}/tien-do`) chỉ kiểm tra `cd.getTrangThai() == DA_HUY`, **bỏ sót** kiểm tra `BenhAn == DA_KHOA` / `LuotKham` đã kết thúc, đồng thời cho phép cập nhật ngược từ `HOAN_THANH` về `DA_NHAN` / `NHAP`.
- **File & dòng code:** `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java:259-275`.
- **Bằng chứng kiểm chứng thực tế (Probe B trên `smarthms_regrev:28080`):**
  - Tạo lượt khám `LK-PROBE-LOCK` (`trangThai = DA_RA_VIEN`), bệnh án `BA-PROBE-LOCK` (`trangThai = DA_KHOA`), chỉ định `CLS-PROBE-LOCK` (`trangThai = DA_GUI`).
  - Đăng nhập `ktv01` gửi `PATCH /api/emr/chi-dinh/{id}/tien-do` với `{"trangThaiMoi":"DA_NHAN"}`.
  - Kết quả thực tế: **`HTTP 200 OK`** (`"Cập nhật tiến độ CLS thành công."`) thay vì bị chặn `400 Bad Request`.
- **Đề xuất sửa:** Gọi `traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(cd.getLuotKham())` và chặn cập nhật khi `cd.getTrangThai() == ChiDinhCLS.TrangThai.HOAN_THANH` (hoặc ép đúng luồng `NHAP/DA_GUI -> DA_NHAN -> DANG_THUC_HIEN -> HOAN_THANH`).
- **Kiểm thử cần bổ sung:** Thêm ca test `ktv01` gọi `PATCH /api/emr/chi-dinh/{id}/tien-do` trên bệnh án `DA_KHOA` và khi `cd` đã `HOAN_THANH` phải trả `400` trong `RemediationRegressionTest`.

---

### `NRV-002` (`MEDIUM`): `NoiTruDieuTriService.lapGiaoCa` chưa kiểm tra `luotKhamId` có thuộc `khoaPhongId` của biên bản giao ca (`UC-EMR-26`)
- **Module / UC liên quan:** `EMR` — `UC-EMR-26` (Giao ca điều dưỡng).
- **Mô tả vấn đề:** Sau khi `lapGiaoCa` mở rộng hỗ trợ danh sách nhiều người bệnh (`dongGiaoCa`), service kiểm tra quyền `EMR-26` trên `yeuCau.khoaPhongId()` (`line 373`), nhưng ở vòng lặp dòng người bệnh (`lines 387-399`) chỉ gọi `luotKhamRepository.findById(dong.luotKhamId())` mà không kiểm tra `lk.getKhoaPhong().getId().equals(khoa.getId())`. Điều dưỡng ở Khoa Khám bệnh có thể gửi `luotKhamId` thuộc Khoa Phụ sản hoặc Khoa Nội vào biên bản giao ca của KKB.
- **File & dòng code:** `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/NoiTruDieuTriService.java:371-399`.
- **Bằng chứng kiểm chứng thực tế (Probe C2 trên `smarthms_regrev:28080`):**
  - `dd01` (KKB) gửi `POST /api/emr/giao-ca` với `khoaPhongId = KKB` và `danhSachNguoiBenh` chứa `luotKhamId = ca494bb3-...` (`LK-2026-000263`, thuộc **Khoa Phụ sản**).
  - Kết quả thực tế: **`HTTP 200 OK`** (`"Lập biên bản giao ca thành công."`) và lưu dòng `LK-2026-000263` vào biên bản giao ca của KKB.
- **Đề xuất sửa:** Trong `lapGiaoCa`, xác thực `!lk.getKhoaPhong().getId().equals(khoa.getId())` → ném `NgoaiLeHeThong.khongCoQuyen` / `loiNghiepVu`.
- **Kiểm thử cần bổ sung:** Test `dd01` lập giao ca KKB truyền kèm lượt khám của khoa khác phải bị từ chối (`400`/`403`).

---

### `NRV-003` (`LOW`): Thiếu xử lý `HttpMessageNotReadableException` trong `GlobalExceptionHandler` gây HTTP `500` khi client gửi thiếu trường `boolean` nguyên thủy
- **Module / UC liên quan:** Hạ tầng `common` & DTO có field primitive `boolean` (ví dụ `DongGiaoCaYeuCau.canHoiLai` trong `UC-EMR-26`).
- **Mô tả vấn đề:** Khi gọi `POST /api/emr/giao-ca` với `danhSachNguoiBenh` bỏ trống trường `canHoiLai` (hoặc tương tự ở các record dùng `boolean` nguyên thủy), Jackson ném `MismatchedInputException` (`HttpMessageNotReadableException`). Vì `GlobalExceptionHandler` chưa có handler riêng cho `HttpMessageNotReadableException`, exception rơi xuống nhánh `Exception` chung và trả về **`HTTP 500`** (`"Hệ thống gặp sự cố tạm thời..."`).
- **File & dòng code:** `backend/src/main/java/vn/edu/ptit/smarthms/emr/api/dto/EmrYeuCauDto.java` (`DongGiaoCaYeuCau`), `backend/src/main/java/vn/edu/ptit/smarthms/common/api/GlobalExceptionHandler.java`.
- **Bằng chứng kiểm chứng thực tế (Probe C1 trên `smarthms_regrev:28080` + `docker logs`):**
  - Gửi payload thiếu `"canHoiLai"` trả **`HTTP 500`** kèm stacktrace Jackson `Cannot map null into type boolean (...DongGiaoCaYeuCau["canHoiLai"])` trong log backend. *(Lưu ý: UI luôn truyền rõ `boolean` nên không gặp qua trình duyệt, chỉ xảy ra khi gọi API trực tiếp).*
- **Đề xuất sửa:** Bổ sung `@ExceptionHandler(HttpMessageNotReadableException.class)` trả `400 Bad Request` trong `GlobalExceptionHandler` và dùng `Boolean` wrapper (hoặc mặc định `false`) cho các field boolean tùy chọn trong DTO.

---

### `NRV-004` (`LOW`): Một số điểm biên phòng thủ & UX nhỏ ở `UC-EMR-16`, `UC-EMR-20`, `UC-EMR-28` và thao tác click UI trên viewport nhỏ
- **Module / UC liên quan:** `EMR` (`UC-EMR-16, 20, 28`) & `HR` (`UC-HR-03`).
- **Chi tiết các quan sát thực tế đã xác minh:**
  1. `NoiTruDieuTriService.tiepNhanNhapVienMoPhong:156` (`UC-EMR-20`): Chưa gọi `traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(lk)` trước khi chuyển lượt ngoại trú sang `HOAN_THANH` và tạo lượt `NOI_TRU`.
  2. `CanLamSangDonThuocService.lapDonThuoc:638` (`UC-EMR-16`): Điều kiện `ton != null && ton > 0 && item.soLuong() > ton` chỉ chặn vượt tồn khi `ton > 0`, còn với `14/208` thuốc đang có tồn kho `= 0` trong DB thì backend cho phép kê fallback (dù UI hiển thị chữ đỏ `"Hết tồn kho dự kiến"`). Đội dự án cần chốt rõ đây là fallback mong muốn khi chưa bật full PHA hay cần chặn cứng khi `ton == 0`.
  3. `EncounterDetailPage.tsx:1686` (`UC-EMR-28`): Nút `Duyệt V4` / `Từ chối` trên bảng `Giấy chuyển tuyến` vẫn hiện với bác sĩ tự lập (`g.nguoiLap`), dù backend `duyetGiayChuyenTuyen` vẫn chặn đúng `403`. Nên disable/ẩn như `EMR-30/32` để UX nhất quán.
  4. Quan sát từ kiểm tra trình duyệt thật (`browser` subagent trên `28080`):
     - Tại `EmployeeListPage`, thao tác chuột vào nút bút chì của `NV0001` trên viewport mặc định có thể điều hướng nhầm sang trang chi tiết trong khi focus + `Enter` mở đúng modal Sửa; nút `"Đăng xuất"` trên `/tai-khoan/cua-toi` và nút mở `"Danh sách tài khoản mẫu"` ở `/dang-nhap` cũng ổn định hơn khi đủ viewport `1280×900` hoặc dùng `Enter`. (Nguyên nhân có thể do bố cục scroll/overflow hoặc hit-box nhỏ khi nút cạnh link; cần lưu ý kiểm tra thêm trong UAT desktop).

---

### `NRV-005` (`LOW`): Một số thiếu sót nhẹ về bao phủ test hồi quy và đồng bộ `README.md`
- **Mô tả vấn đề:**
  1. `RemediationRegressionTest.java:896` ghi chú kiểm thử chặn thu hồi quyết định `DA_AP_DUNG` (`RV-012`), nhưng code test dòng `897–928` chỉ gọi `/thu-hoi` lên `qdDraftId` (`DU_THAO`), chưa gọi lên quyết định `DA_AP_DUNG` (đã được hậu kiểm xác minh bổ sung bằng Probe A → `400`).
  2. `RemediationRegressionTest.java:325–445` (`rv006`) kiểm tra `chan-doan`, `chi-dinh-cls`, `don-thuoc`, `phieu-cham-soc` sau `DA_KHOA`, chưa gọi `y-lenh` và `chi-dinh/{id}/tien-do` (nên bỏ sót `NRV-001`).
  3. Bộ Playwright E2E `11/11` đã phủ tốt các luồng chính và sửa lỗi (`RV-001..005, 007, 010, 012, 013, 015, 017`), nhưng một số thao tác nút bấm UI chưa được E2E tự động chạy trực tiếp (`KTV` trả kết quả CLS & xác nhận cảnh báo CLS `30p`, nút `Tiếp nhận nội trú ADM`, `KHONG_LAM` y lệnh, `Trả lại sửa` bệnh án, `Từ chối V4` bản bổ sung, `Mượn/Trả` hồ sơ `qlhs01`, `bgd01` duyệt `SYS-10`, `qtht01` chạy lại `LOI` `SYS-12`) → đã được đưa vào **Checklist UAT độc lập cho thành viên nhóm**.
  4. `README.md:73` vẫn ghi `DEV-001..006` dù `DESIGN_DEVIATIONS.md` đã bổ sung đến `DEV-010`.
