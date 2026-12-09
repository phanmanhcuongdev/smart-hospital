# REMEDIATION_PLAN — Kế hoạch Khắc phục & Hoàn thiện SmartHMS V2

Kế hoạch này tổ chức thực hiện toàn bộ **21 finding** (`RV-001`..`RV-021`) và hoàn thiện **44/71 UC** còn ở trạng thái `PARTIALLY_IMPLEMENTED` theo đúng thứ tự ưu tiên PM đã phê duyệt (`P0 -> P1 -> P2 -> Kiểm thử hồi quy -> Docker & Bàn giao`).

---

## Nguyên tắc Thực thi
- **Tôn trọng toàn bộ chuẩn hệ thống:** Không vô hiệu hóa RBAC, CSRF, data scope (`R/K/V/V4/T`) hay validation; không cấp dư quyền quản lý HR/SYS cho vai trò chỉ cần tra cứu; tuân thủ `TD-ISS-03` (API lookup riêng có kiểm quyền/scope phù hợp), `TD-ISS-05` (hash SHA-256 + trạng thái `Thất bại` + fallback), `Controlled Engineering Autonomy` (ghi vào `docs/DESIGN_DEVIATIONS.md`), và quy ước comment 2 thông tin (`Người thực hiện` + `Mục đích`).
- **Migration & Seed:** Không sửa các migration V1–V4 đã áp dụng; nếu cần chỉnh tham số/dữ liệu demo/schema mới sẽ thêm migration Flyway `V5__...`.
- **Bảo vệ dữ liệu & tài liệu:** Không sửa `docs/review/*` và tài liệu thiết kế gốc; không dùng DB demo đang chạy cho test ghi/xóa phá hủy (test backend dùng Testcontainers PostgreSQL 17 độc lập; test E2E chạy trên container/project Docker riêng hoặc tạo/dọn dữ liệu hợp lệ tách biệt); không commit/push Git.

---

## Lộ trình Thực hiện theo 4 Đợt

### Đợt 1 — Nhóm P0: Bảo mật & Toàn vẹn Nghiệp vụ (`RV-006`, `RV-008`, `RV-009`, `RV-004`, `RV-014`)
1. **`RV-008` (HIGH):** Đặt mặc định `app.security.demo-otp-preview: false` trong `application.yml` và `application-prod.yml`, chỉ bật `true` ở `application-demo.yml` (và không log OTP nhạy cảm ở `prod`).
2. **`RV-006` (HIGH):**
   - Trong `BenhAnHoSoBaoMatService.chiTietHoSoLuotKham`: lọc `lichSuTruoc` cùng quy tắc phạm vi `R/K/V/T` như `xemLichSuKhamNguoiBenh` (chống IDOR liên khoa).
   - Tạo helper kiểm tra thống nhất trên mọi service ghi lâm sàng EMR (`ghiChanDoan`, `xacNhanChanDoan`, `taoChiDinh`, `lapDonThuoc`, `phatHanhDonThuoc`, `raYLenh`, `taoHoiChan`, `ghiPhieuChamSoc`, `luuBenhSuKham`, `ghiSinhHieu`...): chặn khi `BenhAn.trangThai == DA_KHOA` hoặc `LuotKham.trangThai` là `DA_HUY` / đã kết thúc (trừ bổ sung/hồ sơ được phép sau khóa theo thiết kế).
   - Bổ sung kiểm tra điều kiện hành nghề (`kiemTraDuDieuKienHanhNghe`) vào `ghiChanDoan` (và rà soát toàn bộ endpoint hành nghề tương tự).
   - Siết `ketThucLuotKham` (`UC-EMR-19`): bắt buộc có ít nhất 1 chẩn đoán chính ở trạng thái `XAC_DINH` (`DA_XAC_DINH`), không cho kết thúc với chẩn đoán `SO_BO`.
3. **`RV-009` (MEDIUM):** Tách đồng bộ tự động `HR -> SYS` (`QuanTriTaiKhoanService.xuLySuKienTuDong`) chạy trong transaction `REQUIRES_NEW` sau khi `SuKienNhanSu` (`CHO_GUI`) đã được commit (hoặc qua `afterCommit` / facade `REQUIRES_NEW`), bắt lỗi ghi lại trạng thái `LOI` trong transaction riêng để không rollback quyết định HR và giữ nguyên audit log `REQUIRES_NEW`.
4. **`RV-004` (HIGH):**
   - Tạo API tra cứu định danh tối thiểu phục vụ `UC-EMR-34` (Mở khẩn cấp 4h `T`) và `UC-EMR-33` (Mượn bệnh án) qua quyền `EMR-34`/`EMR-33`, chỉ trả thông tin định danh tối thiểu (`id, maLuotKham/maBenhAn, maNguoiBenh, hoTenNguoiBenh, tenKhoaPhong`), yêu cầu từ khóa tìm kiếm và ghi audit tra cứu.
   - Sửa `MedicalRecordsArchivePage.tsx` gọi đúng API tra cứu mới (truyền tham số `q` thực tế).
   - Chuẩn hóa state transition trong `BenhAnHoSoBaoMatService.xuLyPhieuMuon` (`CHO_DUYET -> DANG_MUON | TU_CHOI`, `DANG_MUON -> DA_THU_HOI`), ghi nhận `ngayTra` và validate không chuyển ngược trạng thái.
5. **`RV-014` (MEDIUM):**
   - Sửa guard `PQ-04`: `KiemTraQuyenService` chặn quyền ngoài `SYS` nếu tài khoản có `ROLE_QTHT` bất kể có nhiều vai trò, và `PhienXacThucService` lọc quyền ngoài `SYS` cả ở nhánh `YeuCauQuyen`.
   - Sửa `PhanQuyenQuanTriService.ganVaiTro`: truy vấn `YeuCauQuyen` hợp lệ trực tiếp (không `findAll()`), khớp đúng quyền nhạy cảm và còn hiệu lực.
   - Hoàn thiện `NhatKyThamSoDanhMucService.kiemTraGioiHanThamSo`: validate số thập phân (`0.50-0.95`), danh sách mốc ngày (`7,30,90`), khung giờ (`HH:mm-HH:mm` / `00:00-05:00`) và xóa method chết `traCuuNhatKyChoEmr`.
   - Bổ sung phân trang thực sự cho `GiayPhepDaoTaoService.danhSachTatCaGiayPhep` và cho phép cả quyền `HR-11` / `HR-12`.
   - Rà soát lại `NoiTruDieuTriService.chiDinhNhapVien` (`UC-EMR-20`): ghi nhận chuyển giao/hàng chờ `ADM` (`NOI-EMR-ADM-01`) hợp lý trước khi tiếp nhận nội trú hoặc làm rõ cơ chế fallback tối thiểu trong phạm vi không triển khai full `ADM`.

### Đợt 2 — Nhóm P1: Hoàn thiện Chức năng Chính & UI/Adapter (`RV-002`, `RV-003`, `RV-001`, `RV-005`, `RV-007`)
1. **`RV-002` & `RV-003` (HIGH):**
   - `RV-002`: Tạo `GET /api/emr/bac-si` (kiểm tra quyền EMR gồm `EMR-02`, chỉ trả danh sách bác sĩ đang làm việc tối thiểu từ `NhanSuNenTangService` không lộ CCCD/dữ liệu HR). Cập nhật `EncounterListPage.tsx` dùng API này và chỉ tự load `danhSachLuotKham` khi `hasPerm('EMR-01')`.
   - `RV-003`: Tạo `GET /api/sys/yeu-cau-quyen/nhan-su` (yêu cầu `SYS-09`, bắt buộc lọc trong phạm vi khoa `user.khoaPhongId()` với `ROLE_TK`). Cập nhật `SensitivePermissionPage.tsx` gọi đúng API này.
2. **`RV-001` (HIGH):** Dựng đầy đủ giao diện & luồng thao tác trong `EncounterDetailPage.tsx` (hoặc component con gọn dưới `src/modules/emr/`) cho:
   - `UC-EMR-22`: Hội chẩn ca bệnh (`taoHoiChan`, danh sách biên bản hội chẩn).
   - `UC-EMR-27`: Lập & ký giấy ra viện + tóm tắt bệnh án (`lapGiayRaVien`, re-auth mật khẩu).
   - `UC-EMR-28`: Lập giấy chuyển tuyến (chọn cơ sở KCB từ danh mục dùng chung `SYS-16`) + nút Trưởng khoa duyệt `V4` (`duyetGiayChuyenTuyen`, có kiểm tra bốn mắt).
3. **`RV-005` (HIGH):**
   - Triển khai phát hiện quá hạn thực sự cho **`UC-EMR-15` (CLS nguy kịch — `30` phút)** và **`UC-EMR-25` (Sinh hiệu bất thường — `10` phút)**: đọc tham số từ `tblThamSo` (`HAN_XAC_NHAN_CANH_BAO_CLS_PHUT`, `HAN_XAC_NHAN_CANH_BAO_SINH_HIEU_PHUT`), dùng injectable `Clock` để kiểm soát thời gian test biên, tự động chuyển `CanhBao.trangThai -> QUA_HAN` và tạo thông báo trong `tblThongBao` (gửi Trưởng khoa / Bác sĩ trực khoa không trùng lặp nhờ kiểm tra đã phát cảnh báo quá hạn hay chưa), có scheduler + đồng bộ trước khi truy vấn hàng đợi; bỏ hardcode `daBaoBacSiTruc = true` trên `ClsAlertsQueuePage.tsx` và bổ sung hiển thị thông báo quá hạn.
   - Hoàn thiện các phần UI/nghiệp vụ EMR thiếu:
     - `UC-EMR-03`: Thêm nút trạng thái `VANG` trên `EncounterListPage`.
     - `UC-EMR-04, 05`: Bổ sung `nhipTho`, `canNang`, `chieuCao`, `nguonDuLieu` (IoT fallback nhập tay), thao tác nhập lại/thay thế sinh hiệu sai (`thayTheSinhHieuId`, `lyDoNhapLai`) và hiển thị nhãn `Đã thay thế (không hợp lệ)` + lý do trên bảng.
     - `UC-EMR-06`: Bổ sung `lyDoVaoVien`, `tienSuBanThan`, `tienSuGiaDinh`, `tomTatLamSang`; định dạng lịch sử phiên bản dễ đọc thay `JSON.stringify` thô.
     - `UC-EMR-09`: Hiển thị `lichSuTruoc` (đã lọc scope) trên `EncounterDetailPage` + nút xem chi tiết lịch sử người bệnh (`GET /api/emr/nguoi-benh/{id}/lich-su`).
     - `UC-EMR-16`: Cho phép thêm nhiều dòng thuốc trên 1 đơn thuốc; kiểm tra tồn kho khả dụng `tblLoThuoc` (hoặc hiển thị `"Chưa rõ tồn"` nếu fallback) và cảnh báo rõ cho bác sĩ.
     - `UC-EMR-21, 23, 24, 26`: Form y lệnh đầy đủ (`thuocId`, `dienBien`, số lần/khoảng cách giờ/`kyNgay` người dùng chọn); Điều dưỡng có cả `DA_LAM` và `KHONG_LAM` + lý do; Phiếu chăm sóc cho chọn `capChamSoc` và hiển thị bảng `phieuChamSoc` đã ghi; Giao ca `NursingShiftPage` hỗ trợ thêm nhiều bệnh nhân trong một biên bản.
     - `UC-EMR-30, 32`: Thêm nút/modal trả lại bệnh án (`pheDuyet=false` + `yKienTraLai`) và từ chối bản bổ sung (`TU_CHOI`).
4. **`RV-007` (HIGH):**
   - Bổ sung tiện ích tính `SHA-256` chuẩn hóa nội dung khi ký điện tử (`phatHanhDonThuoc`, `lapGiayRaVien`, `trinhKyBenhAn`, `duyetKhoaBenhAn`, `taoHoiChan` nếu ký) lưu vào `tblNhatKy` / trường chữ ký số mô phỏng.
   - Bổ sung trạng thái đầy đủ của adapter mô phỏng theo `TD-ISS-05` (`Chưa kết nối`, `Đang chờ xử lý`, `Đã nhận kết quả mô phỏng`, `Thất bại`) cho LIS/PACS (`UC-EMR-10, 13`), Đơn thuốc QG (`UC-EMR-17`), BHYT/VNeID (`UC-EMR-02`), cho phép mô phỏng lỗi kết nối trên UI/API để kích hoạt và hoàn thành bằng luồng nhập tay fallback.

### Đợt 3 — Nhóm P2: Hoàn thiện HR, UX/CSS, ICD-10, Swagger & Tài liệu (`RV-010`..`RV-021`)
- **`RV-010`:** Sửa `EmployeeListPage.tsx` gọi `hrApi.chiTietNhanVien(nv.id)` khi mở sửa để bảo toàn `diaChi`; ở `HoSoNhanSuService.suaNhanVien` không cho đổi khoa trái quy trình điều chuyển (yêu cầu đi qua `UC-HR-18`).
- **`RV-011`:** Bổ sung đầy đủ CSS trong `frontend/src/index.css` cho `.modal-overlay`, `.tabs`, `.tab-btn`, `.data-table`, `.inline-actions`, `.danger-text` (hoặc đồng nhất class).
- **`RV-012`:** Sửa `QuyetDinhDieuChuyenService.thuHoiQuyetDinh` (`UC-HR-16`): bắt buộc kiểm tra bốn mắt `V4` và chặn thu hồi quyết định đã `DA_AP_DUNG` (hoặc hoàn tác đầy đủ trạng thái nhân sự + phát sự kiện khôi phục sang `SYS`).
- **`RV-013`:** Chuẩn hóa thang điểm `UC-EMR-36` thống nhất (`0..1` trong CSDL hiển thị `0–100%` trên UI), đọc `DO_TIN_CAY_AI_TOI_THIEU` từ `tblThamSo`, trả rỗng kèm thông báo rõ nếu không khớp từ khóa (không gán bừa 3 mã đầu bảng).
- **`RV-015`:** Cấu hình `SearchableAutocomplete` theo chuẩn `PROJECT_SCOPE.md` (ngưỡng gõ từ 2 ký tự hoặc đồng bộ tối đa `10`/`15` dòng + cập nhật `DESIGN_DEVIATIONS.md` nếu giữ gợi ý nhanh có lý do kỹ thuật rõ); đồng bộ URL Swagger UI giữa `README.md`, `nginx/nginx.conf` và `SecurityConfig`.
- **`RV-016`..`RV-019`:** Sửa tên khoa tài khoản mẫu trên `LoginPage.tsx` (`KKB`, thêm `lt01`, `qlhs01`, `dd02`); thêm migration `V5` dọn hoặc tách rõ tham số & thêm dữ liệu mẫu hợp lý nếu cần; bổ sung kiểm tra `phienBan` từ client ở cập nhật `KhoaPhong`, `ViTriViecLam`, `VaiTro`, `LuotKham`, `BenhAn`; cập nhật `DESIGN_DEVIATIONS.md` ghi đủ các sai khác hợp lý.
- **`RV-020`, `RV-021`:** Rà soát quy ước comment 2 thông tin cho toàn bộ code mới/sửa (`main.tsx` và các helper/handler chạm tới) và hoàn thiện bộ test hồi quy.

### Đợt 4 — Kiểm thử Hồi quy & Bàn giao (`Bước 5–7`)
- Mở rộng test backend PostgreSQL thật (Testcontainers) cho toàn bộ 13 kịch bản rủi ro bắt buộc (IDOR, ngoài khoa, bệnh án khóa, GPHN hết hạn/từ chối, bốn mắt, quyền khẩn cấp hết hạn, thu hồi phiên, rollback `HR->SYS`, audit log, chuyển trạng thái sai, cảnh báo quá hạn 30p/10p với `Clock`, dị ứng thuốc, OTP profile `prod`).
- Viết mới/mở rộng Playwright E2E tương tác thực tế đa vai trò (`lt01`, `bs02`, `dd01`, `ktv01`, `bs01`, `bgd01`, `qlns01`, `qlhs01`, `qtht01`) chạy trên môi trường Docker Compose độc lập (tách project/volume riêng để không làm bẩn DB demo).
- Build lại stack Docker Compose chính, chạy lại toàn bộ kiểm thử và cập nhật `USE_CASE_MATRIX.md`, `IMPLEMENTATION_STATUS.md`, `REMEDIATION_*`.
