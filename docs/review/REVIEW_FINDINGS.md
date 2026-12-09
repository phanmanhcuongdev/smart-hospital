# REVIEW_FINDINGS — Danh sách Sai sót & Vấn đề Độc lập SmartHMS V2

Mỗi finding dưới đây được xác minh trực tiếp từ mã nguồn, cấu hình, dữ liệu PostgreSQL 17, kết quả kiểm thử tự động và kiểm tra thực tế trên `http://127.0.0.1:8080`. Mọi file nguồn ngoài `docs/review/` đều giữ nguyên không chỉnh sửa.

---

## Tổng hợp Số lượng Finding theo Mức độ Nghiêm trọng

| Mức độ (Severity) | Số lượng | Danh sách mã |
|---|---:|---|
| **CRITICAL** | **0** | *(Không có)* |
| **HIGH** | **8** | `RV-001` .. `RV-008` |
| **MEDIUM** | **7** | `RV-009` .. `RV-015` |
| **LOW** | **4** | `RV-016` .. `RV-019` |
| **INFO** | **2** | `RV-020` .. `RV-021` |
| **Tổng cộng** | **21** | |

---

## Chi tiết các Finding Mức `HIGH`

### RV-001: 3 Use Case EMR (`UC-EMR-22, 27, 28`) hoàn toàn không có giao diện người dùng (UI)
- **ID:** `RV-001`
- **Severity:** `HIGH`
- **Tiêu đề:** 3 Use Case EMR (`UC-EMR-22` Hội chẩn, `UC-EMR-27` Giấy ra viện, `UC-EMR-28` Giấy chuyển tuyến) hoàn toàn thiếu màn hình & thao tác UI
- **Module và UC liên quan:** `EMR` — `UC-EMR-22` (`MH-EMR-14`), `UC-EMR-27` (`MH-EMR-18`), `UC-EMR-28` (`MH-EMR-19`)
- **Mô tả vấn đề:** Trong `USE_CASE_MATRIX.md` và `IMPLEMENTATION_STATUS.md`, cả 3 UC đều được báo cáo `IMPLEMENTED` và `PASSED`. Tuy nhiên toàn bộ 5 page EMR (`EncounterListPage`, `EncounterDetailPage`, `ClsAlertsQueuePage`, `NursingShiftPage`, `MedicalRecordsArchivePage`) không có bất kỳ form, tab hay nút bấm nào cho 3 nghiệp vụ này.
- **Hành vi mong đợi:** Bác sĩ/Trưởng khoa có thể lập & ký hội chẩn ca bệnh khó (`UC-EMR-22`), lập & ký giấy ra viện kèm tóm tắt bệnh án (`UC-EMR-27`), lập và Trưởng khoa duyệt V4 giấy chuyển tuyến (`UC-EMR-28`) ngay trên hồ sơ lượt khám (`MH-EMR-14, 18, 19`).
- **Hành vi thực tế:** Backend `NoiTruEmrController.java` (`dòng 61, 128, 140, 152`) và client `emrApi.ts` (`dòng 331, 375, 393, 409`) có hàm API, nhưng **không có component `.tsx` nào gọi hoặc hiển thị** 4 hàm này (`taoHoiChan`, `lapGiayRaVien`, `lapGiayChuyenTuyen`, `duyetGiayChuyenTuyen`).
- **Nguồn đặc tả:** `PROJECT_SCOPE.md` (bảng EMR `UC-EMR-22, 27, 28`), `USE_CASE_MATRIX.md` (dòng 50, 55, 56), `PRODUCT_STANDARDS.md` mục 11.1 (DoD tiêu chí 2).
- **File và dòng code liên quan:**
  - `frontend/src/modules/emr/emrApi.ts:331-411`
  - `frontend/src/modules/emr/EncounterDetailPage.tsx:1-1041` (vắng bóng hoàn toàn)
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/api/NoiTruEmrController.java:61-67, 128-158`
- **Bằng chứng:** Tìm kiếm trên toàn bộ `frontend/src/**/*.ts,*.tsx` xác nhận `taoHoiChan`, `lapGiayRaVien`, `lapGiayChuyenTuyen`, `duyetGiayChuyenTuyen` chỉ xuất hiện duy nhất tại `emrApi.ts`; kiểm tra trình duyệt tài khoản `bs01` trên lượt khám ngoại trú và nội trú (`LK-2026-000122`, `LK-2026-000058`) không thấy bất kỳ mục/nút nào cho 3 UC này.
- **Cách tái hiện:** Đăng nhập `bs01` → Mở chi tiết bất kỳ lượt khám nào → Kiểm tra tất cả 5 tab (`Sinh hiệu, Khám & Chẩn đoán`, `Cận lâm sàng`, `Đơn thuốc`, `Y lệnh & Chăm sóc`, `Bệnh án`) và thanh header.
- **Ảnh hưởng:** Người dùng cuối không thể thực hiện hội chẩn, ra viện hay chuyển tuyến trên hệ thống web dù tài liệu báo cáo đã xong.
- **Đề xuất sửa:** Bổ sung khu vực/modal/tab thực hiện Hội chẩn, Giấy ra viện (kèm re-auth), Giấy chuyển tuyến (kèm danh mục cơ sở KCB từ `SYS-16` và nút duyệt V4 cho `ROLE_TK`) trong `EncounterDetailPage.tsx`.
- **Kiểm thử cần thực hiện sau khi sửa:** Viết Playwright E2E cho tạo/ký hội chẩn, ký giấy ra viện (đổi trạng thái lượt khám sang `DA_RA_VIEN`), lập & duyệt V4 giấy chuyển tuyến (và kiểm tra chặn tự duyệt).

---

### RV-002: Luồng mở lượt khám mới (`UC-EMR-02`) bị chặn `HTTP 403` trên UI đối với Lễ tân (`lt01`), Bác sĩ (`bs02`) và Điều dưỡng (`dd01`)
- **ID:** `RV-002`
- **Severity:** `HIGH`
- **Tiêu đề:** `UC-EMR-02` lỗi `403` khi chọn bác sĩ phụ trách (và khi Lễ tân mở màn hình Lượt khám)
- **Module và UC liên quan:** `EMR` / `HR` — `UC-EMR-02` (`MH-EMR-02`), `UC-EMR-01`
- **Mô tả vấn đề:** Lễ tân (`lt01` — tác nhân chính của `UC-EMR-02`), Bác sĩ (`bs02`) và Điều dưỡng (`dd01`) đều được cấp `EMR-02`, nhưng màn hình `EncounterListPage.tsx` gọi các API thuộc quyền `HR-01` và `EMR-01` mà các vai trò này không sở hữu.
- **Hành vi mong đợi:** `lt01`, `bs02`, `dd01` mở modal "Mở lượt khám mới", tìm và chọn bác sĩ phụ trách bình thường; khi `lt01` vào `/emr/luot-kham`, trang không báo lỗi `403` ngay khi tải.
- **Hành vi thực tế:**
  1. `EncounterListPage.tsx:87-90` (`searchBacSi`) gọi `GET /api/hr/nhan-vien`, endpoint này đòi quyền `HR-01` (`HoSoNhanSuService.java:107`), nhưng trong `tblQuyenCuaVaiTro` chỉ `ROLE_BGD`, `ROLE_QLNS`, `ROLE_TK` có `HR-01`. Kết quả `lt01`, `bs02`, `dd01` nhận **`403 Forbidden`** ngay trong dropdown autocomplete ("Bạn không có quyền thực hiện chức năng (HR-01).").
  2. Ngoài ra, `EncounterListPage.tsx:58` tự động gọi `GET /api/emr/luot-kham` (`EMR-01`) ngay khi mount, nên `lt01` (`ROLE_LT` chỉ có `EMR-02`, không có `EMR-01`) thấy banner/card lỗi `403` trên màn hình chính.
- **Nguồn đặc tả:** `IV.1` Phụ lục A & `USE_CASE_MATRIX.md` (`UC-EMR-02`: `LT (X), BS (P), ĐD (P)`), `TECHNICAL_DECISIONS.md` (`TD-ISS-03` / `DEV-005`).
- **File và dòng code liên quan:**
  - `frontend/src/modules/emr/EncounterListPage.tsx:53-71, 87-90`
  - `backend/src/main/java/vn/edu/ptit/smarthms/hr/service/HoSoNhanSuService.java:104-107`
- **Bằng chứng:** Probe trực tiếp trên `http://127.0.0.1:8080` bằng session `lt01`:
  - `GET /api/emr/luot-kham?trang=0&kichThuoc=12` → `403 {"thongBao":"Bạn không có quyền thực hiện chức năng (EMR-01)."}`
  - `GET /api/hr/nhan-vien?trangThai=DANG_LAM_VIEC&trang=0&kichThuoc=20` → `403 {"thongBao":"Bạn không có quyền thực hiện chức năng (HR-01)."}`
  *(Playwright chỉ test bằng `bs01` kiêm `ROLE_TK` nên không phát hiện lỗi này).*
- **Cách tái hiện:** Đăng nhập `lt01` / `SmartHMS@2026` → Vào "Khám bệnh & Bệnh án" → Thấy card lỗi `403` (`EMR-01`) → Bấm "Mở lượt khám mới" → Bấm ô "Bác sĩ phụ trách" → Thấy lỗi `403` (`HR-01`) trong dropdown, không thể mở lượt khám.
- **Ảnh hưởng:** Tác nhân Lễ tân (`lt01`) bị liệt hoàn toàn chức năng mở lượt khám trên giao diện web.
- **Đề xuất sửa:** Tạo API lookup phụ trợ `/api/emr/bac-si` (dùng `NhanSuNenTangService.traCuuNhanVien` qua kiểm tra quyền EMR `yeuCauQuyenEmrBatKy`, chỉ trả danh sách tối thiểu phục vụ chọn bác sĩ không lộ CCCD/dữ liệu HR nhạy cảm), và trên `EncounterListPage.tsx` chỉ gọi `danhSachLuotKham` khi `hasPerm('EMR-01')`.
- **Kiểm thử cần thực hiện sau khi sửa:** E2E đăng nhập `lt01`, `bs02`, `dd01` mở mới lượt khám thành công trên trình duyệt thật; kiểm tra `ROLE_QTHT` gọi `/api/emr/bac-si` vẫn bị `403`.

---

### RV-003: Luồng đề nghị quyền nhạy cảm (`UC-SYS-09`) bị chặn `HTTP 403` trên UI với Trưởng khoa (`bs01`)
- **ID:** `RV-003`
- **Severity:** `HIGH`
- **Tiêu đề:** Trưởng khoa (`ROLE_TK`) không thể chọn nhân viên để đề nghị quyền nhạy cảm (`UC-SYS-09`) do UI gọi API đòi quyền `SYS-05`
- **Module và UC liên quan:** `SYS` — `UC-SYS-09` (`MH-SYS-08`)
- **Mô tả vấn đề:** `ROLE_TK` (`bs01`) là vai trò duy nhất được phân quyền `SYS-09` ("Đề nghị quyền nhạy cảm"), nhưng `SensitivePermissionPage.tsx` dùng API danh sách tài khoản của Quản trị hệ thống (`SYS-05`) cho ô autocomplete chọn nhân viên.
- **Hành vi mong đợi:** Trưởng khoa tìm được danh sách tài khoản/nhân viên thuộc khoa mình phụ trách (phạm vi `K`) để gửi đề nghị quyền nhạy cảm lên Ban Giám đốc.
- **Hành vi thực tế:** `SensitivePermissionPage.tsx:75-78` gọi `sysApi.danhSachTaiKhoan` (`GET /api/sys/tai-khoan`), endpoint này kiểm tra `yeuCauQuyen("SYS-05", ...)` (`QuanTriTaiKhoanService.java:88`) mà `ROLE_TK` không có → trả **`403 Forbidden`**.
- **Nguồn đặc tả:** `USE_CASE_MATRIX.md` (`UC-SYS-09`: `TK (P)`), `IV.2.10_SYS_Thiet_ke.docx`.
- **File và dòng code liên quan:**
  - `frontend/src/modules/sys/SensitivePermissionPage.tsx:75-78`
  - `backend/src/main/java/vn/edu/ptit/smarthms/sys/service/QuanTriTaiKhoanService.java:85-88`
- **Bằng chứng:** Probe `bs01` trên `http://127.0.0.1:8080`: `GET /api/sys/tai-khoan?trangThai=HOAT_DONG&trang=0&kichThuoc=10` → `403 {"thongBao":"Bạn không có quyền thực hiện chức năng (SYS-05)."}`; đồng thời kiểm tra trực quan trình duyệt xác nhận dropdown hiện thông báo lỗi đỏ.
- **Cách tái hiện:** Đăng nhập `bs01` → Vào "Đề nghị quyền nhạy cảm" → Bấm "Tạo đề nghị quyền" → Bấm vào ô chọn tài khoản → Hiện lỗi `403`.
- **Ảnh hưởng:** Chức năng `UC-SYS-09` hoàn toàn không thể thao tác qua giao diện web.
- **Đề xuất sửa:** Bổ sung endpoint tra cứu tài khoản hoạt động trong khoa dành cho người có quyền `SYS-09` (lọc bắt buộc theo `user.khoaPhongId()` khi chỉ có phạm vi `K`, chặn IDOR) và cập nhật `SensitivePermissionPage.tsx`.
- **Kiểm thử cần thực hiện sau khi sửa:** E2E đăng nhập `bs01` tạo đề nghị quyền cho `bs02` trên UI, sau đó `bgd01` duyệt V4; test `bs01` không tìm/gửi được cho nhân viên khoa khác.

---

### RV-004: Mở hồ sơ khẩn cấp (`UC-EMR-34`) và Cho mượn bệnh án (`UC-EMR-33`) không tìm được hồ sơ ngoài phạm vi trên UI
- **ID:** `RV-004`
- **Severity:** `HIGH`
- **Tiêu đề:** `UC-EMR-34` và `UC-EMR-33` không thể tìm kiếm hồ sơ ngoài phạm vi phụ trách trên UI để mở khẩn cấp 4 giờ hoặc mượn bệnh án
- **Module và UC liên quan:** `EMR` — `UC-EMR-34` (`MH-EMR-23`), `UC-EMR-33` (`MH-EMR-22`)
- **Mô tả vấn đề:**
  1. Ở `MedicalRecordsArchivePage.tsx:96-99`, modal "Mở hồ sơ khẩn cấp 4 giờ — Phạm vi T" dùng `emrApi.danhSachLuotKham` (`GET /api/emr/luot-kham`). Với Bác sĩ điều trị (`ROLE_BS`, ví dụ `bs02`), quyền `EMR-01` chỉ có phạm vi **`R`** (`bacSiPhuTrach == bs02`), nên API chỉ trả về đúng các lượt khám do chính `bs02` phụ trách (`16` lượt trong DB), **không trả về lượt khám của bác sĩ/khoa khác cần mở khẩn cấp**.
  2. Tương tự ở modal "Đề nghị mượn hồ sơ bệnh án" (`MedicalRecordsArchivePage.tsx:91-94`), `searchBenhAn` bỏ qua tham số từ khóa `q` (`() => emrApi.danhSachBenhAn('', 0, 20)`), và backend `danhSachBenhAn` (`BenhAnHoSoBaoMatService.java:281`) lọc `nguoiLap == user.nhanVienId()` khi vai trò có phạm vi `R` (`ROLE_BS` có `EMR-33` phạm vi `R`), khiến bác sĩ không tìm/mượn được bệnh án của đồng nghiệp; ngoài ra `xuLyPhieuMuon` (`BenhAnHoSoBaoMatService.java:486-507`) không kiểm tra trạng thái hiện tại trước khi chuyển (`CHO_DUYET` → `DANG_MUON`/`TU_CHOI`, `DANG_MUON` → `DA_THU_HOI`) và không ghi `ngayTra` / theo dõi quá hạn trả.
- **Hành vi mong đợi:** Bác sĩ trực cấp cứu có thể tra cứu theo mã người bệnh / mã lượt khám tối thiểu để yêu cầu mở khẩn cấp `T` cho ca ngoài phạm vi khoa/phụ trách; người cần mượn tìm đúng bệnh án theo từ khóa và phiếu mượn kiểm soát chặt chuyển trạng thái hợp lệ.
- **Hành vi thực tế:** `bs02` chỉ chọn được lượt khám mình vốn đã có quyền xem, làm mất ý nghĩa nghiệp vụ cốt lõi của `UC-EMR-34`.
- **Nguồn đặc tả:** `III.2.5_EMR_Phan_tich.docx` (`UC-EMR-33, 34`), `TECHNICAL_DECISIONS.md` (`TD-CON-04`, `DEV-004`).
- **File và dòng code liên quan:**
  - `frontend/src/modules/emr/MedicalRecordsArchivePage.tsx:91-99`
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/KhamBenhChanDoanService.java:124-137`
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/BenhAnHoSoBaoMatService.java:267-293, 486-507`
- **Bằng chứng:** Đối chiếu trực tiếp truy vấn `tblLuotKham` & `tblQuyenCuaVaiTro` cho `bs02` (`EMR-01 = R`, `EMR-33 = R`, `EMR-34 = T`) với `KhamBenhChanDoanService.java:135` và `MedicalRecordsArchivePage.tsx:96-99`.
- **Cách tái hiện:** Đăng nhập `bs02` → Lưu trữ, Mượn & Khẩn cấp → Tab "Mở khẩn cấp T (4h)" → Bấm "Mở khẩn cấp 4 giờ" → Gõ mã lượt khám `LK-2026-000122` (do `bs01` phụ trách) → Không có kết quả nào xuất hiện.
- **Ảnh hưởng:** Luồng UI chính của `UC-EMR-34` (mở hồ sơ ngoài khoa) và tra cứu mượn `UC-EMR-33` không sử dụng được trên thực tế.
- **Đề xuất sửa:** Bổ sung API tra cứu định danh lượt khám/bệnh án tối thiểu (chỉ trả `id, maLuotKham/maBenhAn, maNguoiBenh, hoTenNguoiBenh, tenKhoaPhong`, không lộ bệnh sử/chẩn đoán) yêu cầu `EMR-34` hoặc `EMR-33`, có ghi audit và đòi nhập từ khóa tìm kiếm; siết chuyển trạng thái hợp lệ trong `xuLyPhieuMuon`.
- **Kiểm thử cần thực hiện sau khi sửa:** Playwright E2E `bs02` mở khẩn cấp thành công cho lượt khám ngoài khoa, xem được hồ sơ rồi bị chặn khi hết hạn `4` giờ.

---

### RV-005: Nhiều UC EMR đã đánh dấu `IMPLEMENTED / PASSED` nhưng thiếu phần nghiệp vụ hoặc thao tác UI quan trọng
- **ID:** `RV-005`
- **Severity:** `HIGH`
- **Tiêu đề:** Thiếu luồng phụ/ngoại lệ và trường dữ liệu cốt lõi ở hàng loạt UC EMR (`EMR-03, 04, 05, 06, 09, 15, 16, 21, 23, 24, 25, 26, 30, 32`)
- **Module và UC liên quan:** `EMR` — `UC-EMR-03, 04, 05, 06, 09, 15, 16, 21, 23, 24, 25, 26, 30, 32`
- **Mô tả vấn đề:** Giao diện 5 trang EMR và một số service chỉ cài đặt đường đi chính rút gọn (happy-path) hoặc bỏ sót các chức năng bắt buộc trong đặc tả:
  1. `UC-EMR-09`: `EncounterDetailPage.tsx` **không hiển thị `data.lichSuTruoc`** và không gọi `GET /api/emr/nguoi-benh/{id}/lich-su`.
  2. `UC-EMR-03`: `EncounterListPage.tsx` thiếu nút cập nhật trạng thái **`VANG`** (vắng mặt).
  3. `UC-EMR-04` & `05`: `EncounterDetailPage.tsx:504-534` thiếu ô nhập `nhipTho`, `canNang`, `chieuCao`, nguồn thiết bị; thiếu thao tác đánh dấu nhập lại sinh hiệu sai (`thayTheSinhHieuId`, `lyDoNhapLai`); bảng không hiển thị `hopLe = false` hay `lyDoNhapLai`.
  4. `UC-EMR-06`: thiếu trường `lyDoVaoVien`, `tienSuBanThan`, `tienSuGiaDinh`, `tomTatLamSang` trên UI; lịch sử phiên bản bệnh án in raw `JSON.stringify(pb.noiDung)` (`dòng 906`).
  5. `UC-EMR-16`: form đơn thuốc (`dòng 269-279`) chỉ cho phép kê **1 thuốc / đơn**, không thêm được nhiều dòng thuốc vào một đơn; không kiểm tra tồn kho khả dụng (`loThuocRepository`) khi lưu/phát hành.
  6. `UC-EMR-21`, `23`, `24`, `26`: UI y lệnh không cho chọn `thuocId`, không có ô `dienBien`, hardcode `soLanDuKien=3, khoangCachGio=6, kyNgay=true`; Điều dưỡng chỉ có nút `"Xác nhận đã làm"`, **không có nút `KHONG_LAM` + lý do** (`dòng 844`); Phiếu chăm sóc hardcode `capChamSoc='CAP_2'` và **không hiển thị danh sách `data.phieuChamSoc` đã ghi**; Giao ca `NursingShiftPage` chỉ cho thêm 1 bệnh nhân mỗi biên bản.
  7. `UC-EMR-30` & `32`: UI bệnh án chỉ có nút duyệt/khóa (`pheDuyet=true`) và xác nhận bổ sung (`pheDuyet=true`), **thiếu luồng trả lại bệnh án (`pheDuyet=false` + `yKienTraLai`) và từ chối bản bổ sung (`TU_CHOI`)**.
  8. `UC-EMR-15` & `25` *(mức `M`)*: khi cảnh báo CLS 30 phút hoặc sinh hiệu 10 phút quá hạn, hệ thống **không tự chuyển `CanhBao.TrangThai` sang `QUA_HAN` và không phát cảnh báo/thông báo tới Trưởng khoa / Bác sĩ trực** (`tblThongBao` không được sử dụng); backend chỉ nối thêm chuỗi text `[Xác nhận sau hạn ...]` tại thời điểm có người bấm xác nhận muộn (`CanLamSangDonThuocService.java:372, 403`). Ngoài ra UI hardcode `daBaoBacSiTruc = true` (`ClsAlertsQueuePage.tsx:80`).
- **Hành vi mong đợi:** Đầy đủ trường dữ liệu, luồng thay thế, ngoại lệ và xử lý quá hạn theo đặc tả `III.2.5`, không giữ tham số/chức năng cứng một nhánh.
- **Hành vi thực tế:** Người dùng thao tác qua UI không thể thực hiện các luồng trên; backend bỏ qua chuyển trạng thái tự động quá hạn của 2 UC mức `M` (`EMR-15`, `EMR-25`).
- **Nguồn đặc tả:** `III.2.5_EMR_Phan_tich.docx`, `USE_CASE_MATRIX.md`, `PRODUCT_STANDARDS.md` mục 11.1.
- **File và dòng code liên quan:**
  - `frontend/src/modules/emr/EncounterListPage.tsx:263-273`
  - `frontend/src/modules/emr/EncounterDetailPage.tsx:261-335, 504-563, 804-931`
  - `frontend/src/modules/emr/ClsAlertsQueuePage.tsx:77-81`
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java:365-408, 430-467`
- **Bằng chứng:** Kiểm tra đọc 100% mã nguồn TSX và Java; xác nhận trực quan trên `http://127.0.0.1:8080` bằng tài khoản `bs01`.
- **Cách tái hiện:** Mở chi tiết lượt khám với `bs01`, kiểm tra từng tab (Sinh hiệu, Đơn thuốc, Y lệnh & Chăm sóc, Bệnh án) và mở danh sách lượt khám với `bs01`.
- **Ảnh hưởng:** Dù backend có một phần API, người dùng bệnh viện không thể vận hành đầy đủ các nghiệp vụ lâm sàng thiết yếu như kê nhiều thuốc, báo không thực hiện y lệnh, trả lại bệnh án sai, xem lịch sử khám hay leo thang cảnh báo quá hạn thực sự.
- **Đề xuất sửa:** Hoàn thiện UI cho các luồng còn thiếu trên `EncounterDetailPage`, `EncounterListPage`, `ClsAlertsQueuePage`, `NursingShiftPage`; bổ sung tác vụ định kỳ/truy vấn đánh dấu `QUA_HAN` và tạo bản ghi `tblThongBao` cho Trưởng khoa / Bác sĩ trực khi vượt ngưỡng `30` / `10` phút.
- **Kiểm thử cần thực hiện sau khi sửa:** Integration test + Playwright E2E bao phủ đủ luồng thay thế (`VANG`, nhập lại sinh hiệu, kê ≥ 2 thuốc, `KHONG_LAM`, trả lại bệnh án, `TU_CHOI` bổ sung, leo thang `QUA_HAN`).

---

### RV-006: Lỗ hổng bảo mật & toàn vẹn dữ liệu EMR — Lọt phạm vi `lichSuTruoc` (IDOR) và không chặn ghi lâm sàng trên bệnh án `DA_KHOA`
- **ID:** `RV-006`
- **Severity:** `HIGH`
- **Tiêu đề:** `chiTietHoSoLuotKham` rò rỉ lịch sử khám ngoài phạm vi (IDOR) và thiếu chặn sửa chẩn đoán/CLS/đơn thuốc/y lệnh khi bệnh án đã khóa hoặc lượt khám kết thúc
- **Module và UC liên quan:** `EMR` — `UC-EMR-01, 07, 08, 09, 10, 16, 21, 30`
- **Mô tả vấn đề:**
  1. **Rò rỉ `lichSuTruoc` qua `GET /api/emr/luot-kham/{id}` (`BenhAnHoSoBaoMatService.java:251-253`):** Khi bác sĩ mở chi tiết một lượt khám thuộc phạm vi mình phụ trách, service tải toàn bộ `luotKhamRepository.findByNguoiBenhIdOrderByThoiGianVaoDesc(...)` mà **không kiểm tra phạm vi `R/K/V/T`** như `xemLichSuKhamNguoiBenh` (`UC-EMR-09`). Nhờ đó bác sĩ phạm vi `R` xem được các lượt khám ở khoa/bác sĩ khác mà không cần mở khẩn cấp `T` (`UC-EMR-34`).
  2. **Không khóa nghiệp vụ lâm sàng khi bệnh án đã khóa (`DA_KHOA`) hoặc lượt khám đã `HOAN_THANH`/`DA_RA_VIEN`/`DA_HUY`:** Chỉ `luuBenhSuKham` kiểm tra `ba.getTrangThai() == DA_KHOA`. Các thao tác `ghiChanDoan` (`EMR-07`), `xacNhanChanDoan` (`EMR-08`), `taoChiDinh` (`EMR-10`), `lapDonThuoc` (`EMR-16`), `raYLenh` (`EMR-21`) **không kiểm tra trạng thái khóa của `BenhAn` và không chặn lượt khám đã hủy/hoàn thành**. Ngoài ra `ghiChanDoan` (`KhamBenhChanDoanService.java:342`) cũng bỏ qua `nhanSuService.kiemTraDuDieuKienHanhNghe(...)`.
  3. **Kết thúc ngoại trú với chẩn đoán sơ bộ:** `ketThucLuotKham` (`dòng 420`) dùng `existsByLuotKhamIdAndLoaiChanDoanAndTrangThaiNot(..., DA_HUY)` nên cho phép đóng lượt khám khi chẩn đoán chính mới chỉ ở trạng thái `SO_BO` (chưa `XAC_DINH`).
- **Hành vi mong đợi:** `lichSuTruoc` trong `chiTietHoSoLuotKham` phải lọc cùng quy tắc phạm vi `EMR-09` (`R/K/V/T`); mọi thao tác ghi chuyên môn vào lượt khám có `BenhAn.trangThai == DA_KHOA` (hoặc lượt `DA_HUY`) phải bị chặn bắt buộc lập bản bổ sung (`BR-EMR-14`).
- **Hành vi thực tế:** API chi tiết trả không lọc `lichSuTruoc`; API chẩn đoán/CLS/đơn thuốc/y lệnh vẫn cho phép ghi thêm vào bệnh án đã khóa.
- **Nguồn đặc tả:** `III.2.5_EMR_Phan_tich.docx` (`BR-EMR-01, 03, 05, 14, 15`), `IV.1_Kien_truc_Phan_quyen_Bao_mat.docx`.
- **File và dòng code liên quan:**
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/BenhAnHoSoBaoMatService.java:251-254`
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/KhamBenhChanDoanService.java:342-385, 414-425`
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java:113-145, 416-468`
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/NoiTruDieuTriService.java:173-211`
- **Bằng chứng:** Đọc đối chiếu trực tiếp code 4 service trên; trong `EmrModuleIntegrationTest.java:518`, kiểm thử `RISK-08` chỉ gọi `POST /benh-su` sau khi khóa chứ không thử gọi `chan-doan`, `chi-dinh-cls`, `don-thuoc`, `y-lenh`.
- **Cách tái hiện:** Khóa bệnh án qua `POST /api/emr/benh-an/{id}/khoa`, sau đó gọi `POST /api/emr/luot-kham/{lkId}/chan-doan` hoặc `/don-thuoc` → vẫn trả `200 OK` và ghi dữ liệu mới vào bệnh án đã khóa.
- **Ảnh hưởng:** Vi phạm quy tắc bất biến bệnh án sau khi khóa (Thông tư 13/2025/TT-BYT) và làm lọt dữ liệu lượt khám liên khoa.
- **Đề xuất sửa:** Tạo helper dùng chung kiểm tra `BenhAn != DA_KHOA` & `LuotKham` còn hiệu lực ghi trong mọi service ghi EMR; lọc `lichSuTruoc` theo phạm vi `EMR-09`; bổ sung check `CCHN` ở `ghiChanDoan`.
- **Kiểm thử cần thực hiện sau khi sửa:** Mở rộng `EmrModuleIntegrationTest` xác minh cả 5 API bị `400` khi `BenhAn` đã `DA_KHOA` và kiểm tra bác sĩ phạm vi `R` không thấy lượt khám của BS khác trong `lichSuTruoc`.

---

### RV-007: Chưa đáp ứng yêu cầu hash nội dung ký điện tử và trạng thái `Thất bại` + fallback của tích hợp mô phỏng (`TD-ISS-05`)
- **ID:** `RV-007`
- **Severity:** `HIGH`
- **Tiêu đề:** Thiếu hash nội dung khi ký điện tử và thiếu nhánh mô phỏng trạng thái `Thất bại` cho tích hợp ngoài (`TD-ISS-05`)
- **Module và UC liên quan:** `EMR` — `UC-EMR-10..14, 17, 27, 29, 30, 34`
- **Mô tả vấn đề:**
  1. `TECHNICAL_DECISIONS.md` (`TD-ISS-05`) quy định: *"ký điện tử dùng xác thực lại mô phỏng kết hợp ghi nhận **người ký, thời gian ký, hash nội dung** và audit bất biến"*. Thực tế `phatHanhDonThuoc`, `lapGiayRaVien`, `trinhKyBenhAn`, `duyetKhoaBenhAn` chỉ gọi `xacThucLaiMatKhau` và lưu text audit, **không tính và lưu hash nội dung** (`SHA-256`) của đơn thuốc/bệnh án tại thời điểm ký.
  2. `PRODUCT_STANDARDS.md` mục 1 (`dòng 15`) và `TESTING.md` mục 1.3 (`dòng 13`) bắt buộc adapter mô phỏng (`LIS/PACS`, `BHYT`, `VNeID`, `Đơn thuốc QG`) phải có đủ trạng thái (`Chưa kết nối`, `Đang chờ xử lý`, `Đã nhận kết quả mô phỏng`, **`Thất bại`**) và kiểm thử cả nhánh mô phỏng lỗi + fallback thủ công. Thực tế chỉ định CLS và đơn thuốc chỉ có chuỗi mô tả cứng không có trạng thái `Thất bại` hay thao tác kích hoạt/xử lý lỗi kết nối + fallback trên UI.
- **Hành vi mong đợi:** Mỗi thao tác ký điện tử lưu `hashNoiDung` (SHA-256 trên payload chuẩn hóa) vào `tblNhatKy` / trường liên quan; các tích hợp mô phỏng có đủ trạng thái `Thất bại` và cơ chế thử lại / chuyển fallback thủ công rõ ràng.
- **Hành vi thực tế:** Thiếu hoàn toàn `hashNoiDung` khi ký và thiếu nhánh `Thất bại` ở `mapChiDinh`/`mapDonThuoc`/BHYT.
- **Nguồn đặc tả:** `TECHNICAL_DECISIONS.md` (`TD-ISS-05`), `PRODUCT_STANDARDS.md` mục 1 (`dòng 15`), `TESTING.md` mục 1.3.
- **File và dòng code liên quan:**
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/CanLamSangDonThuocService.java:475-495, 539-546, 589-594`
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/BenhAnHoSoBaoMatService.java:300-360`
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/NoiTruDieuTriService.java:410-425`
- **Bằng chứng:** Tìm toàn văn `hash` / `SHA` / `Thất bại` trong `backend/src/main/java/vn/edu/ptit/smarthms/emr/` xác nhận không có hàm băm nội dung và không có trạng thái `Thất bại` cho adapter ngoài.
- **Cách tái hiện:** Đọc trực tiếp `trinhKyBenhAn`, `duyetKhoaBenhAn`, `phatHanhDonThuoc`, `mapChiDinh`, `mapDonThuoc`.
- **Ảnh hưởng:** Không bảo đảm toàn vẹn nội dung tại thời điểm ký theo `TD-ISS-05` và không chứng minh được kịch bản fallback khi hệ thống ngoài lỗi.
- **Đề xuất sửa:** Bổ sung hàm tính `SHA-256` cho nội dung đơn thuốc / hồ sơ bệnh án / giấy ra viện khi ký và ghi vào `tblNhatKy.giaTriMoi`; bổ sung trạng thái `Thất bại` có thể kiểm chứng cho LIS/Đơn thuốc QG/BHYT kèm nút nhập tay fallback.
- **Kiểm thử cần thực hiện sau khi sửa:** Integration test kiểm tra `hashNoiDung` khớp SHA-256 lưu trong `tblNhatKy` và test cả 3 nhánh adapter (thành công, thất bại, fallback thủ công).

---

### RV-008: Profile `prod` không tắt `app.security.demo-otp-preview`, lộ mã OTP khôi phục mật khẩu qua HTTP (`UC-SYS-03`)
- **ID:** `RV-008`
- **Severity:** `HIGH`
- **Tiêu đề:** Cấu hình `application-prod.yml` không ghi đè `app.security.demo-otp-preview=false`, dẫn tới trả thẳng mã OTP trong API công khai khi chạy production
- **Module và UC liên quan:** `SYS` — `UC-SYS-03` (`POST /api/sys/lay-lai-mat-khau`)
- **Mô tả vấn đề:** `XacThucService.java:66` khai báo `@Value("${app.security.demo-otp-preview:true}") private boolean demoOtpPreview;` mặc định `true`. Trong `application-prod.yml`, chỉ có `springdoc` bị tắt và `app.security.cookie-secure: true`, hoàn toàn không đặt `demo-otp-preview: false`.
- **Hành vi mong đợi:** Ở profile `prod`, `demo-otp-preview` phải là `false` (`maOtpMoPhong: null` trong JSON response), không trả mã OTP trực tiếp về cho client chưa xác thực.
- **Hành vi thực tế:** Khi chạy `SPRING_PROFILES_ACTIVE=prod`, bất kỳ ai biết `tenDangNhap` (`qtht01`, `bgd01`, `bs01`...) gọi `POST /api/sys/lay-lai-mat-khau` đều nhận lại OTP 6 chữ số trong trường `duLieu.maOtpMoPhong` và đặt lại mật khẩu chiếm quyền tài khoản đó.
- **Nguồn đặc tả:** `PRODUCT_STANDARDS.md` mục 9, `III.2.10_SYS_Phan_tich.docx` (`UC-SYS-03`, `BR-SYS-04`).
- **File và dòng code liên quan:**
  - `backend/src/main/java/vn/edu/ptit/smarthms/sys/service/XacThucService.java:66-67, 273-277`
  - `backend/src/main/resources/application-prod.yml:1-9`
  - `backend/src/main/resources/application.yml:48-52`
- **Bằng chứng:** Đọc toàn bộ `application-prod.yml` (9 dòng) và `XacThucService.java:66, 276`.
- **Cách tái hiện:** Khởi chạy backend với `--spring.profiles.active=prod` và gửi `POST /api/sys/lay-lai-mat-khau` với `{"tenDangNhap":"qtht01"}` → phản hồi vẫn chứa `maOtpMoPhong`.
- **Ảnh hưởng:** Lỗ hổng chiếm đoạt tài khoản toàn hệ thống nếu triển khai profile `prod`.
- **Đề xuất sửa:** Đặt mặc định `demo-otp-preview: false` trong `application.yml` và chỉ bật `true` ở `application-demo.yml` (cũng đặt rõ `false` ở `application-prod.yml`).
- **Kiểm thử cần thực hiện sau khi sửa:** Integration test verify profile `prod` trả `maOtpMoPhong == null`, profile `demo` trả OTP 6 số.

---

## Chi tiết các Finding Mức `MEDIUM`

### RV-009: Đồng bộ tự động `HR -> SYS` (`xuLySuKienTuDong`) không cách ly `REQUIRES_NEW` khi lỗi DB (`NOI-HR-SYS-01` / `UC-SYS-12`)
- **ID:** `RV-009`
- **Severity:** `MEDIUM`
- **Tiêu đề:** `QuanTriTaiKhoanService.xuLySuKienTuDong` dùng transaction `REQUIRED` dùng chung với HR, khiến lỗi DB làm rollback cả quyết định nhân sự và không lưu được trạng thái `LOI` cho `UC-SYS-12`
- **Module và UC liên quan:** `SYS` / `HR` — `UC-HR-15, 18`, `UC-SYS-12`, `NOI-HR-SYS-01`
- **Mô tả vấn đề:** `QuyetDinhDieuChuyenService.duyetQuyetDinh` / `dieuChuyenNhanVien` (`@Transactional`) lưu `SuKienNhanSu` mới và gọi `quanTriTaiKhoanService.xuLySuKienTuDong(sk, ...)`. Hàm `xuLySuKienTuDong` dùng `@Transactional` mặc định `REQUIRED`, nên tham gia **cùng physical transaction & PersistenceContext** của HR. Nếu `xuLySuKienNoiBo` ném `PersistenceException`/`DataAccessException`, Hibernate/Spring đánh dấu transaction chung `rollback-only`. Dù khối `try/catch` bắt ngoại lệ và lưu `sk.setTrangThaiGui(LOI)` (`dòng 255-256`), lệnh `suKienRepository.save(sk)` nằm trong cùng transaction đã bị đánh dấu `rollback-only`, nên khi kết thúc `duyetQuyetDinh` sẽ ném `UnexpectedRollbackException` làm rollback cả quyết định HR lẫn bản ghi `SuKienNhanSu` trạng thái `LOI` (chỉ có `nhatKyService.ghiDocLap` dùng `REQUIRES_NEW` là thoát được).
- **Hành vi mong đợi:** Nếu bước đồng bộ sang SYS thất bại, quyết định HR vẫn hoàn thành và `tblSuKienNhanSu` giữ được bản ghi trạng thái `LOI` để Quản trị hệ thống xử lý tay tại `UC-SYS-12`.
- **Hành vi thực tế:** Chỉ test được `UC-SYS-12` bằng cách `INSERT` tay vào CSDL trong `SysModuleIntegrationTest:409`; chưa có cơ chế tách commit sự kiện `CHO_GUI` rồi đồng bộ trong transaction `REQUIRES_NEW` độc lập.
- **Nguồn đặc tả:** `III.2.10` (`UC-SYS-12`, `BR-SYS-08/09`), `III.4` (`NOI-HR-SYS-01`), `AGENTS.md` (yêu cầu transaction & audit).
- **File và dòng code liên quan:**
  - `backend/src/main/java/vn/edu/ptit/smarthms/sys/service/QuanTriTaiKhoanService.java:248-260`
  - `backend/src/main/java/vn/edu/ptit/smarthms/hr/service/QuyetDinhDieuChuyenService.java:239-242, 341-343`
- **Bằng chứng:** Phân tích transaction boundary của `duyetQuyetDinh` (`REQUIRED`) → `xuLySuKienTuDong` (`REQUIRED`), cộng với việc seed `tblSuKienNhanSu` không có dòng `LOI` và test chỉ tự `INSERT` JDBC.
- **Cách tái hiện:** Kích hoạt lỗi ràng buộc/CSDL bên trong `xuLySuKienNoiBo` khi gọi từ `duyetQuyetDinh` → giao dịch ngoài bị `UnexpectedRollbackException`.
- **Ảnh hưởng:** Cơ chế hàng đợi lỗi `UC-SYS-12` không vận hành được khi phát sinh lỗi JPA thật từ luồng HR.
- **Đề xuất sửa:** Đăng ký đồng bộ `xuLySuKienTuDong` qua `TransactionSynchronizationManager.registerSynchronization(... afterCommit)` hoặc chạy đồng bộ trong `@Transactional(propagation = Propagation.REQUIRES_NEW)` sau khi `SuKienNhanSu` đã được commit bằng transaction riêng, cập nhật trạng thái `LOI` trong `REQUIRES_NEW` nếu lỗi.
- **Kiểm thử cần thực hiện sau khi sửa:** Integration test mô phỏng lỗi ở bước đồng bộ SYS khi duyệt quyết định HR và xác nhận bản ghi `tblSuKienNhanSu` có `trangThaiGui = LOI` trong DB để `UC-SYS-12` xử lý.

---

### RV-010: Sửa hồ sơ nhân viên (`UC-HR-03`) làm mất trắng `diaChi` trên UI và cho đổi khoa bỏ qua `QuaTrinhCongTac` / `DIEU_CHUYEN`
- **ID:** `RV-010`
- **Severity:** `MEDIUM`
- **Tiêu đề:** `EmployeeListPage` xóa trắng trường `diaChi` khi sửa nhân viên và `suaNhanVien` cho phép đổi khoa/vị trí trực tiếp vi phạm `BR-HR-10`
- **Module và UC liên quan:** `HR` — `UC-HR-03`, `UC-HR-18`, `BR-HR-10`
- **Mô tả vấn đề:**
  1. `EmployeeListPage.tsx:110-147` (`openEdit`) mở form sửa trực tiếp từ `NhanVienTomTatPhanHoi` vốn **không chứa trường `diaChi`** và đặt cứng `setDiaChi('')`. Khi lưu, frontend gửi `diaChi: undefined` lên backend, và `HoSoNhanSuService.suaNhanVien:218` gán `nv.setDiaChi(null)`, **xóa mất địa chỉ cũ trong PostgreSQL**.
  2. `HoSoNhanSuService.suaNhanVien:222-223` cho phép thay đổi trực tiếp `nv.setKhoaPhong(khoa)` và `nv.setViTriViecLam(viTri)` mà không tạo bản ghi mới trong `tblQuaTrinhCongTac` và không phát sự kiện `DIEU_CHUYEN` sang `SYS` để thu hồi quyền khoa cũ (`BR-HR-10`).
- **Hành vi mong đợi:** Khi mở modal sửa, tải chi tiết nhân viên (gồm `diaChi`, `maKhoa`, `maViTri`) hoặc giữ nguyên `diaChi` nếu không sửa; việc đổi khoa phòng phải đi qua luồng điều chuyển (`UC-HR-18` / `UC-HR-14..15`) để cập nhật quá trình công tác và đồng bộ quyền SYS.
- **Hành vi thực tế:** Kiểm tra trực quan bằng `qlns01` khi bấm Sửa `NV0001` cho thấy ô `Địa chỉ` trống rỗng dù chi tiết hồ sơ đang có `"Số 74 đường Kim Mã, phường Phú Thượng, thành phố Hà Nội"`.
- **Nguồn đặc tả:** `III.2.2_HR_Phan_tich.docx` (`UC-HR-03`, `UC-HR-18`, `BR-HR-10`).
- **File và dòng code liên quan:**
  - `frontend/src/modules/hr/EmployeeListPage.tsx:110-147, 166`
  - `backend/src/main/java/vn/edu/ptit/smarthms/hr/service/HoSoNhanSuService.java:218-224`
- **Bằng chứng:** Quan sát live browser với `qlns01` trên `NV0001` (`chiTietNhanVien` trả `diaChi` đầy đủ, nhưng modal sửa hiển thị trống) và đọc `HoSoNhanSuService.java:218-224`.
- **Cách tái hiện:** Đăng nhập `qlns01` → Hồ sơ nhân viên → Bấm nút Sửa (bút chì) trên `NV0001` → Kiểm tra ô Địa chỉ → Nếu bấm Lưu, địa chỉ cũ bị xóa sạch.
- **Ảnh hưởng:** Mất dữ liệu địa chỉ nhân viên mỗi lần chỉnh sửa và có nguy cơ đổi khoa phòng nhân viên mà không thu hồi quyền `SYS` của khoa cũ.
- **Đề xuất sửa:** Trong `openEdit`, gọi `hrApi.chiTietNhanVien(nv.id)` để nạp đầy đủ `diaChi`, `khoaPhong`, `viTriViecLam`; ở `suaNhanVien`, không cho sửa trực tiếp `khoaPhongId` (hoặc yêu cầu đi qua `UC-HR-18` nếu thay đổi khoa).
- **Kiểm thử cần thực hiện sau khi sửa:** E2E sửa SĐT nhân viên kiểm tra `diaChi` được giữ nguyên; test đổi khoa trên `PUT /api/hr/nhan-vien/{id}` bị từ chối hoặc phát sự kiện `DIEU_CHUYEN`.

---

### RV-011: Lỗi CSS thiếu class khiến toàn bộ modal EMR bị trượt xuống đáy trang và tab/bảng mất định dạng
- **ID:** `RV-011`
- **Severity:** `MEDIUM`
- **Tiêu đề:** `index.css` thiếu định nghĩa `.modal-overlay`, `.tabs`, `.tab-btn`, `.data-table`, `.inline-actions`, `.danger-text`
- **Module và UC liên quan:** Toàn hệ thống UI (`EMR` & một phần `HR`)
- **Mô tả vấn đề:** `frontend/src/index.css` chỉ định nghĩa `.modal-backdrop` (`dòng 866`), `.table` (`dòng 635`), `.text-danger` (`dòng 940`), `.row-actions` (`dòng 655`). Trong khi đó tất cả 5 trang EMR và 2 trang HR (`EmployeeDetailPage`, `HrDecisionsReportPage`) dùng `.modal-overlay`, `.tabs`, `.tab-btn`, `.data-table`, `.inline-actions`, `.danger-text`.
- **Hành vi mong đợi:** Mọi modal mở giữa màn hình kèm nền mờ; các tab và bảng dữ liệu đồng nhất với giao diện `SYS` và `EmployeeListPage`.
- **Hành vi thực tế:** Khi bấm "Mở lượt khám mới", "Mở khẩn cấp 4 giờ", "Trả kết quả CLS"... form modal bị đẩy xuống phía dưới bảng chính (`inline`), các tab hiển thị như nút `<button>` mặc định của trình duyệt sát nhau không rõ tab active, bảng mất border/padding.
- **Nguồn đặc tả:** `PRODUCT_STANDARDS.md` mục 6–7 (Usability First).
- **File và dòng code liên quan:**
  - `frontend/src/index.css:635-950`
  - `frontend/src/modules/emr/EncounterListPage.tsx:291` (`modal-overlay`), `EncounterDetailPage.tsx` (19 dòng), `MedicalRecordsArchivePage.tsx` (13 dòng), `ClsAlertsQueuePage.tsx` (6 dòng), `NursingShiftPage.tsx` (2 dòng), `EmployeeDetailPage.tsx` (19 dòng), `HrDecisionsReportPage.tsx` (9 dòng).
- **Bằng chứng:** Kiểm tra grep TSX + đối chiếu `index.css` + quan sát trình duyệt thật trên `lt01`, `bs01`, `bs02`.
- **Cách tái hiện:** Đăng nhập `bs01` → Mở chi tiết lượt khám → Quan sát thanh tab và bảng dữ liệu; hoặc bấm mở modal ở `/emr/luot-kham`.
- **Ảnh hưởng:** Suy giảm rõ rệt UX bệnh viện và gây nhầm lẫn trên màn hình nhiều dữ liệu/modal.
- **Đề xuất sửa:** Đồng bộ tên class về `.modal-backdrop`, `.table`, `.text-danger`, `.row-actions` hoặc bổ sung alias/style đầy đủ cho `.tabs`, `.tab-btn`, `.data-table`, `.inline-actions`, `.modal-overlay`, `.danger-text` trong `index.css`.
- **Kiểm thử cần thực hiện sau khi sửa:** Chụp screenshot kiểm tra hiển thị desktop & tablet sau khi build.

---

### RV-012: Thu hồi quyết định nhân sự (`UC-HR-16`) cho phép thu hồi quyết định `DA_AP_DUNG` mà không hoàn tác nhân sự/tài khoản và thiếu `V4`
- **ID:** `RV-012`
- **Severity:** `MEDIUM`
- **Tiêu đề:** `thuHoiQuyetDinh` (`UC-HR-16`) cập nhật `DA_THU_HOI` nhưng không hoàn tác nhân viên/tài khoản nếu quyết định đã `DA_AP_DUNG`
- **Module và UC liên quan:** `HR` — `UC-HR-16`
- **Mô tả vấn đề:** Trong `HrDecisionsReportPage.tsx:324` và `QuyetDinhDieuChuyenService.java:253-268`, BGĐ được phép bấm "Thu hồi" đối với quyết định đã ở trạng thái `DA_AP_DUNG` (tức đã khóa tài khoản khi nghỉ việc/đình chỉ hoặc đã chuyển khoa). Tuy nhiên `thuHoiQuyetDinh` chỉ đổi `qd.trangThai = DA_THU_HOI` và ghi log, hoàn toàn không hoàn tác trạng thái `NhanVien` hay phát sự kiện mở lại tài khoản sang `SYS`, và cũng không gọi `kiemTraBonMat`.
- **Hành vi mong đợi:** Chỉ cho phép thu hồi khi còn `DU_THAO` hoặc nếu thu hồi `DA_AP_DUNG` thì phải khôi phục trạng thái nhân viên trước đó / phát sự kiện `CHO_TRO_LAI` sang `SYS` và kiểm tra bốn mắt nếu đặc tả yêu cầu (`BGĐ (D)`).
- **Hành vi thực tế:** Thu hồi một quyết định `NGHI_VIEC` đã áp dụng khiến quyết định mang trạng thái `DA_THU_HOI` nhưng nhân viên vẫn `DA_NGHI_VIEC` và tài khoản vẫn bị khóa vĩnh viễn.
- **Nguồn đặc tả:** `III.2.2_HR_Phan_tich.docx` (`UC-HR-16`, `BR-HR-07`), `USE_CASE_MATRIX.md` (`BGĐ (D)`).
- **File và dòng code liên quan:**
  - `backend/src/main/java/vn/edu/ptit/smarthms/hr/service/QuyetDinhDieuChuyenService.java:253-268`
  - `frontend/src/modules/hr/HrDecisionsReportPage.tsx:324-331`
- **Bằng chứng:** Đọc trực tiếp `QuyetDinhDieuChuyenService.java:253-268`; `HrModuleIntegrationTest.java:378` chỉ test thu hồi quyết định còn ở trạng thái `DU_THAO`.
- **Cách tái hiện:** BGĐ duyệt 1 quyết định `NGHI_VIEC` (`DA_AP_DUNG`) rồi bấm "Thu hồi" → Quyết định chuyển `DA_THU_HOI`, tài khoản nhân viên vẫn `DA_KHOA`.
- **Ảnh hưởng:** Dữ liệu quyết định HR và trạng thái thực tế của nhân viên/tài khoản bị bất nhất.
- **Đề xuất sửa:** Chặn thu hồi quyết định đã `DA_AP_DUNG` (yêu cầu lập quyết định `CHO_TRO_LAI` hoặc hủy hiệu lực có hoàn tác đầy đủ), hoặc cài đặt hoàn tác đồng bộ HR–SYS + kiểm tra bốn mắt `V4`.
- **Kiểm thử cần thực hiện sau khi sửa:** Test thu hồi cả 2 trạng thái `DU_THAO` và `DA_AP_DUNG`.

---

### RV-013: Bất nhất thang điểm gợi ý ICD-10 (`0..1` vs `0..100`), fallback ngẫu nhiên khi không khớp và bỏ qua ngưỡng `DO_TIN_CAY_AI_TOI_THIEU` (`UC-EMR-36`)
- **ID:** `RV-013`
- **Severity:** `MEDIUM`
- **Tiêu đề:** Thang điểm `mucTinCay` trong `UC-EMR-36` lệch x100 so với dữ liệu mẫu `V2`, fallback trả 3 mã không liên quan và không đọc tham số `DO_TIN_CAY_AI_TOI_THIEU`
- **Module và UC liên quan:** `EMR` — `UC-EMR-36` *(Mức M)*
- **Mô tả vấn đề:**
  1. Dữ liệu seed `tblGoiYMaICD` trong `V2` lưu `mucTinCay` ở thang `0.00..1.00` (ví dụ `0.62..0.79`), khớp với `DO_TIN_CAY_AI_TOI_THIEU = 0.70` trong `tblThamSo`. Trong khi đó `KhamBenhChanDoanService.goiYIcd10:453-475` tính `score` ở thang `0..100` (`28.0`, `55.0..99.0`), rồi UI `EncounterDetailPage.tsx:578` render thẳng `{g.mucTinCay}%` — làm dữ liệu mẫu hiện `0.79%`, còn gợi ý mới hiện `84%`.
  2. Khi không khớp từ khóa nào (`scored.isEmpty()`), `dòng 458-463` lấy bừa 3 mã đầu tiên trong `tblDanhMucICD10` gán điểm giả `55%, 50%, 45%` dù không liên quan triệu chứng, và không đọc `DO_TIN_CAY_AI_TOI_THIEU`.
- **Hành vi mong đợi:** Thống nhất một thang độ tin cậy (`0..1` hoặc `0..100`), đọc ngưỡng `DO_TIN_CAY_AI_TOI_THIEU` từ `tblThamSo`, và báo rõ không tìm thấy gợi ý phù hợp khi không có mã nào đạt ngưỡng thay vì gán mã bất kỳ.
- **Hành vi thực tế:** Trình duyệt hiển thị `0.75%`, `0.79%` ở lượt khám seed cũ; văn bản vô nghĩa vẫn nhận 3 mã gợi ý `55%`.
- **Nguồn đặc tả:** `TECHNICAL_DECISIONS.md` (`TD-ISS-05`), `SmartHMS_du_lieu_mau.sql` (`tblThamSo`, `tblGoiYMaICD`).
- **File và dòng code liên quan:**
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/KhamBenhChanDoanService.java:442-489`
  - `frontend/src/modules/emr/EncounterDetailPage.tsx:578`
- **Bằng chứng:** `SELECT DISTINCT "mucTinCay" FROM "tblGoiYMaICD"` trả `0.62..0.71`; kết quả trình duyệt của `bs01` trên `LK-2026-000122` hiển thị `0.75%`, `0.76%`, `0.84%`, `0.79%`.
- **Cách tái hiện:** Mở hồ sơ `LK-2026-000122` với `bs01`, xem bảng "Kết quả Gợi ý ICD-10 tất định".
- **Ảnh hưởng:** Hiển thị sai lệch số liệu chuyên môn gây hiểu nhầm cho bác sĩ khi tham chiếu độ tin cậy gợi ý.
- **Đề xuất sửa:** Chuẩn hóa `goiYIcd10` dùng thang `0.00..1.00` (hoặc đồng bộ seed + UI nhân 100 khi `<= 1`), lọc theo `DO_TIN_CAY_AI_TOI_THIEU` và trả danh sách rỗng kèm thông báo rõ khi không khớp triệu chứng.
- **Kiểm thử cần thực hiện sau khi sửa:** Unit/Integration test cho cả case khớp triệu chứng (≥ ngưỡng), case không khớp (không gán bừa) và hiển thị `%` đúng trên UI.

---

### RV-014: Lọt biên `PQ-04` qua `YeuCauQuyen`, kiểm tra giới hạn `tblThamSo` bỏ sót thập phân/danh sách/giờ, `ganVaiTro` quét `findAll()`, `chiDinhNhapVien` bỏ qua chờ tiếp nhận `ADM`
- **ID:** `RV-014`
- **Severity:** `MEDIUM`
- **Tiêu đề:** Một số khiếm khuyết logic phòng thủ ở tầng `SYS` & `EMR` (`PQ-04` qua `YeuCauQuyen`, `kiemTraGioiHanThamSo`, `ganVaiTro`, `chiDinhNhapVien`, `goiYIcd` / `danhSachTatCaGiayPhep`)
- **Module và UC liên quan:** `SYS`, `HR`, `EMR` — `UC-SYS-07, 08, 09, 13, 15`, `UC-HR-11`, `UC-EMR-20`
- **Mô tả vấn đề:**
  1. `PhienXacThucService.java:148` lọc quyền ngoài `SYS` của `ROLE_QTHT` trong `QuyenCuaVaiTro`, nhưng không lọc ở nhánh `YeuCauQuyen` (`dòng 159-162`), và `KiemTraQuyenService.laQthtVuotPhamVi:115` chỉ chặn khi `roleCodes.size() == 1`.
  2. `PhanQuyenQuanTriService.ganVaiTro:248-253` gọi `yeuCauQuyenRepository.findAll()` nạp toàn bộ bảng vào bộ nhớ và chỉ kiểm tra có bất kỳ `YeuCauQuyen` `DA_DUYET` nào mà không khớp mã quyền hoặc hạn hiệu lực.
  3. `NhatKyThamSoDanhMucService.kiemTraGioiHanThamSo:225` chỉ kiểm tra chuỗi `^\d+-\d+$`, bỏ qua không kiểm tra giới hạn cho `0.50–0.95` (`DO_TIN_CAY_AI_TOI_THIEU`), `7,30,90` (`CANH_BAO_GIAY_PHEP_MOC_NGAY`), `00:00–05:00` (`GIO_SAO_LUU_DAY_DU`), và có method chết `traCuuNhatKyChoEmr` (`dòng 213`) không kiểm quyền.
  4. `GiayPhepDaoTaoService.danhSachTatCaGiayPhep:204` gọi `giayPhepRepository.findAll()` không phân trang và đòi `HR-12` thay vì `HR-11`/`HR-12`.
  5. `NoiTruDieuTriService.chiDinhNhapVien:134-158` (`UC-EMR-20`) tự động chuyển lượt khám ngoại trú sang `HOAN_THANH` và tạo luôn lượt `NOI_TRU` + `BenhAn` mới ngay lúc bác sĩ chỉ định, không chờ trạng thái tiếp nhận từ `ADM`.
- **Hành vi mong đợi:** `PQ-04` chặn triệt để ở mọi đường cấp quyền; `kiemTraGioiHanThamSo` kiểm đúng mọi kiểu giới hạn; không dùng `findAll()` không phân trang trong danh sách nghiệp vụ; bỏ code chết không kiểm quyền.
- **Hành vi thực tế:** Tồn tại các khe hở logic nêu trên trong các service.
- **Nguồn đặc tả:** `IV.1` (`PQ-04`), `PRODUCT_STANDARDS.md` mục 6 & 9–10, `III.2.5`/`III.2.10`.
- **File và dòng code liên quan:**
  - `backend/src/main/java/vn/edu/ptit/smarthms/common/security/PhienXacThucService.java:148-162`
  - `backend/src/main/java/vn/edu/ptit/smarthms/common/security/KiemTraQuyenService.java:111-116`
  - `backend/src/main/java/vn/edu/ptit/smarthms/sys/service/PhanQuyenQuanTriService.java:248-253`
  - `backend/src/main/java/vn/edu/ptit/smarthms/sys/service/NhatKyThamSoDanhMucService.java:213-238`
  - `backend/src/main/java/vn/edu/ptit/smarthms/hr/service/GiayPhepDaoTaoService.java:199-210`
  - `backend/src/main/java/vn/edu/ptit/smarthms/emr/service/NoiTruDieuTriService.java:134-158`
- **Bằng chứng:** Đọc đối chiếu trực tiếp mã nguồn Java các file trên.
- **Cách tái hiện:** Kiểm tra từng nhánh điều kiện trong mã nguồn (ví dụ sửa `DO_TIN_CAY_AI_TOI_THIEU` thành `"abc"` qua `UC-SYS-15` → vẫn trả `200 OK` vì regex `^\d+-\d+$` bỏ qua).
- **Ảnh hưởng:** Giảm độ tin cậy của kiểm soát dữ liệu, phân quyền và hiệu năng khi dữ liệu lớn.
- **Đề xuất sửa:** Vá đồng bộ 5 điểm trên; xóa hàm chết `traCuuNhatKyChoEmr`.
- **Kiểm thử cần thực hiện sau khi sửa:** Unit/Integration test cho nhập sai giới hạn thập phân/giờ, chặn `deNghiQuyen` cho tài khoản có `ROLE_QTHT`, kiểm tra phân trang danh sách giấy phép.

---

### RV-015: `SearchableAutocomplete` truy vấn ngay từ 0 ký tự và vượt giới hạn 10/15 kết quả ở một số màn hình; URL Swagger trong `README.md` không khớp thực tế
- **ID:** `RV-015`
- **Severity:** `MEDIUM`
- **Tiêu đề:** `SearchableAutocomplete` tải ngay 15–20 dòng khi mới focus (0 ký tự) trái quy tắc `PROJECT_SCOPE.md`, và URL Swagger tại `README.md:23` trả `401`
- **Module và UC liên quan:** Hạ tầng dùng chung / Triển khai — `PRODUCT_STANDARDS.md`, `PROJECT_SCOPE.md`, `README.md`
- **Mô tả vấn đề:**
  1. `PROJECT_SCOPE.md` (dòng 64) quy định autocomplete *"Chỉ truy vấn khi gõ từ 2 ký tự trở lên"* và *"hiển thị tối đa 10 kết quả (15 cho ICD-10)"*. Thực tế `SearchableAutocomplete.tsx:53-75` gọi `onSearch` ngay khi focus (chuỗi rỗng `""`), và nhiều chỗ gọi với `kichThuoc: 20` (`EncounterDetailPage`, `EmployeeDetailPage`, `HrDecisionsReportPage`).
  2. `README.md:23` ghi Swagger tại `http://localhost:8080/api/swagger-ui/index.html`, nhưng URL này khớp `/api/**` đòi xác thực → trả `HTTP 401`. Trong khi đó `nginx/nginx.conf:20-36` và `SecurityConfig.java:64` lại mở công khai `/swagger-ui/` (`302`) và `/v3/api-docs` (`200`) ở đường dẫn gốc không có `/api`.
- **Hành vi mong đợi:** Autocomplete tối ưu ngưỡng gõ tối thiểu (hoặc ghi rõ sai khác nếu muốn mở ngay khi focus để hỗ trợ chọn nhanh) và giới hạn đúng `10`/`15` dòng; `README.md` và Nginx khớp 1 URL Swagger duy nhất ở profile `demo`.
- **Hành vi thực tế:** Gửi request ngay khi focus với `kichThuoc=20`; URL trong `README.md` trả `401`.
- **Nguồn đặc tả:** `PROJECT_SCOPE.md` (dòng 64), `README.md` (dòng 23), `PRODUCT_STANDARDS.md` mục 3.
- **File và dòng code liên quan:**
  - `frontend/src/common/components/SearchableAutocomplete.tsx:53-75`
  - `frontend/src/modules/emr/EncounterDetailPage.tsx:127-132`
  - `README.md:23`, `nginx/nginx.conf:20-36`, `SecurityConfig.java:64`
- **Bằng chứng:** Probe `http://127.0.0.1:8080/api/swagger-ui/index.html` → `401`; `/v3/api-docs` → `200`; `/swagger-ui/index.html` → `302`.
- **Cách tái hiện:** Truy cập URL ghi trong `README.md:23` hoặc focus ô autocomplete ICD-10/Thuốc mà chưa nhập ký tự.
- **Ảnh hưởng:** Tài liệu hướng dẫn khiến người nghiệm thu mở Swagger bị `401`; query ngay từ 0 ký tự gây tải thừa khi bảng lớn.
- **Đề xuất sửa:** Sửa URL Swagger trong `README.md` (hoặc route qua `/swagger-ui/index.html` đồng nhất), chuẩn hóa `kichThuoc` 10 (15 cho ICD-10) và cân nhắc ngưỡng 2 ký tự (hoặc ghi sai khác có kiểm soát nếu giữ gợi ý mặc định khi focus).
- **Kiểm thử cần thực hiện sau khi sửa:** Mở đúng link Swagger trên profile `demo` trả `200` và kiểm tra bị tắt trên profile `prod`.

---

## Chi tiết các Finding Mức `LOW` & `INFO`

### RV-016: Sai tên khoa demo trên `LoginPage.tsx` và thiếu `lt01` trong danh sách tài khoản gợi ý
- **ID:** `RV-016`
- **Severity:** `LOW`
- **Tiêu đề:** `LoginPage.tsx:15-17` ghi nhầm `bs01/bs02/dd01` thuộc "Khoa Nội" và thiếu tài khoản `lt01`, `qlhs01`, `dd02`
- **Module và UC liên quan:** `SYS` — `UC-SYS-01` (`MH-SYS-01`)
- **Mô tả vấn đề:** `LoginPage.tsx:15-17` ghi `bs01` ("Trưởng khoa Nội"), `bs02` ("Bác sĩ Khoa Nội"), `dd01` ("Điều dưỡng Khoa Nội"), nhưng trong PostgreSQL và `DEMO_ACCOUNTS.md`, cả 3 tài khoản đều thuộc **Khoa Khám bệnh (`KKB`)**; danh sách gợi ý cũng thiếu `lt01`, `qlhs01`.
- **Hành vi mong đợi:** Gợi ý đăng nhập khớp chính xác dữ liệu DB và `DEMO_ACCOUNTS.md`.
- **Hành vi thực tế:** Hiện sai tên khoa của 3 tài khoản demo lâm sàng.
- **Nguồn đặc tả:** `DEMO_ACCOUNTS.md`, `tblNhanVien` / `tblKhoaPhong`.
- **File và dòng code liên quan:** `frontend/src/modules/sys/LoginPage.tsx:11-19`
- **Bằng chứng:** Kết quả SQL `tblTaiKhoan JOIN tblKhoaPhong`: `bs01, bs02, dd01` đều `nv_khoa = KKB`.
- **Cách tái hiện:** Mở `/dang-nhap` → Mở "Danh sách tài khoản mẫu môi trường Demo".
- **Ảnh hưởng:** Gây nhầm lẫn nhẹ cho người kiểm thử thủ công khi tìm dữ liệu theo khoa.
- **Đề xuất sửa:** Sửa thành `Khoa Khám bệnh (KKB)` và bổ sung `lt01`, `qlhs01`.
- **Kiểm thử cần thực hiện sau khi sửa:** Kiểm tra trực quan `/dang-nhap`.

---

### RV-017: Dữ liệu demo tồn dư tham số cũ trong `tblThamSo`, 25 giấy phép hết hạn lẫn trong màn hình "Sắp hết hạn" và thiếu sự kiện `LOI` mẫu cho `UC-SYS-12`
- **ID:** `RV-017`
- **Severity:** `LOW`
- **Tiêu đề:** Bảng `tblThamSo` còn 2 tham số cũ không dùng, màn hình sắp hết hạn hiển thị 25 giấy phép hết hạn từ 2020–2023 và thiếu bản ghi `LOI` mẫu ở `tblSuKienNhanSu`
- **Module và UC liên quan:** `SYS`, `HR` — `UC-SYS-12, 15`, `UC-HR-12`
- **Mô tả vấn đề:**
  1. `tblThamSo` vẫn còn `HAN_XAC_NHAN_CANH_BAO_PHUT=5` và `CANH_BAO_GIAY_PHEP_TRUOC_NGAY=60` song song với các tham số mới ở `V3`.
  2. `giayPhepSapHetHan` dùng `ngayHetHan <= denNgay` nên trộn cả 25 giấy phép đã hết hạn từ 2020–2023 trong `V2` lên đầu tab `90 / 30 / 7 ngày`.
  3. `tblSuKienNhanSu` chỉ có `DA_GUI` (23) và `CHO_GUI` (7), không có bản ghi `LOI` mẫu để demo `UC-SYS-12`.
- **Hành vi mong đợi:** Tách rõ hoặc ưu tiên hiển thị sắp hết hạn vs đã hết hạn; dọn/ghi chú tham số cũ; có dữ liệu mẫu cho `UC-SYS-12`.
- **Hành vi thực tế:** Quản trị viên thấy hai cặp tham số trùng ngữ nghĩa trong `SystemParamsPage`; tab 90/30/7 ngày tràn ngập giấy phép cũ hết hạn nhiều năm.
- **Nguồn đặc tả:** `PRODUCT_STANDARDS.md` mục 4–5, `TECHNICAL_DECISIONS.md` (`TD-CON-03`).
- **File và dòng code liên quan:** `V3__pm_decisions_and_demo_dates.sql`, `GiayPhepDaoTaoService.java:227-229`
- **Bằng chứng:** Truy vấn SQL trực tiếp trên `smarthms` (`28` dòng `tblThamSo`, `expired=25`, `LOI=0`); live browser `qlns01` tab 90/30/7 ngày hiện 28/27/26 bản ghi phần lớn là `"Đã hết hạn"`.
- **Cách tái hiện:** Đăng nhập `qtht01` → Tham số hệ thống; đăng nhập `qlns01` → Giấy phép & Hết hạn.
- **Ảnh hưởng:** Khó theo dõi 3 ca giấy phép sắp hết hạn thực sự (`<=7, <=30, <=90` ngày) trong demo/UAT.
- **Đề xuất sửa:** Cập nhật query hoặc sắp xếp đưa giấy phép còn hạn sắp hết (`0..mocNgay`) lên trước hoặc tách bộ lọc "Đã hết hạn" vs "Sắp hết hạn"; dọn 2 tham số cũ nếu không còn module nào đọc.
- **Kiểm thử cần thực hiện sau khi sửa:** Kiểm tra filter trên `LicenseAlertsPage` và `HrEventsSyncPage`.

---

### RV-018: Kiểm tra `phienBan` optimistic locking từ UI mới áp dụng ở 2 thực thể (`NhanVien`, `ThamSo`)
- **ID:** `RV-018`
- **Severity:** `LOW`
- **Tiêu đề:** `phienBan` chưa được truyền và kiểm tra từ DTO client ở các API sửa `KhoaPhong`, `ViTriViecLam`, `VaiTro` và chuyển trạng thái `LuotKham`/`BenhAn`
- **Module và UC liên quan:** `SYS`, `HR`, `EMR` — `UC-SYS-06`, `UC-HR-07, 09`, `UC-EMR-03, 30`
- **Mô tả vấn đề:** `CoSoThucThe` khai báo `@Version Integer phienBan` cho mọi entity, nhưng ngoài `SuaThamSoYeuCau` (`UC-SYS-15`) và `LuuNhanVienYeuCau` (`UC-HR-03`), các DTO cập nhật khác (`LuuKhoaPhongYeuCau`, `LuuViTriYeuCau`, `LuuVaiTroYeuCau`, `CapNhatTrangThaiLuotKhamYeuCau`...) không nhận `phienBan` từ client nên không phát hiện được lost-update giữa 2 người cùng mở form sửa.
- **Hành vi mong đợi:** Các API `PUT/PATCH` sửa bản ghi chính kiểm tra `phienBan` từ client trả `409 Conflict` khi xung đột.
- **Hành vi thực tế:** Chỉ `UC-SYS-15` và `UC-HR-03` kiểm tra `phienBan` từ DTO; các API khác ghi đè theo bản ghi mới nhất đọc từ DB trong request.
- **Nguồn đặc tả:** `PRODUCT_STANDARDS.md` mục 9 (`dòng 163`).
- **File và dòng code liên quan:**
  - `backend/src/main/java/vn/edu/ptit/smarthms/hr/api/dto/HrYeuCauDto.java`
  - `backend/src/main/java/vn/edu/ptit/smarthms/sys/api/dto/SysYeuCauDto.java`
- **Bằng chứng:** Đọc trực tiếp `HoSoNhanSuService.luuKhoaPhong/luuViTri` và `PhanQuyenQuanTriService.luuVaiTro` (không kiểm tra `phienBan`).
- **Cách tái hiện:** Hai người cùng mở sửa một khoa phòng và lần lượt lưu → người thứ hai ghi đè thay vì nhận `409`.
- **Ảnh hưởng:** Rủi ro ghi đè khi hai quản trị viên sửa cùng danh mục/tổ chức đồng thời.
- **Đề xuất sửa:** Bổ sung trường `phienBan` vào DTO sửa khoa phòng, vị trí, vai trò và kiểm tra trước khi lưu.
- **Kiểm thử cần thực hiện sau khi sửa:** Integration test trả `409` khi gửi `phienBan` cũ.

---

### RV-019: `DESIGN_DEVIATIONS.md` chưa ghi nhận đầy đủ các endpoint/luồng sai khác so với tài liệu thiết kế gốc
- **ID:** `RV-019`
- **Severity:** `LOW`
- **Tiêu đề:** Một số sai khác đường dẫn API, gộp 24 màn hình EMR thành 5 trang và hành vi autocomplete chưa được ghi nhận vào `DESIGN_DEVIATIONS.md`
- **Module và UC liên quan:** Toàn hệ thống — `AGENTS.md` mục 3, `PRODUCT_STANDARDS.md` mục 8
- **Mô tả vấn đề:** Thực tế UI gộp `24` màn hình thiết kế EMR (`MH-EMR-01..24`) vào `5` component chính (chưa đủ 24 màn hình), `SearchableAutocomplete` query ngay từ `0` ký tự thay vì `2` ký tự, và một vài URL phụ khác nhẹ (`POST /api/emr/phieu-muon/{id}/xu-ly?trangThaiMoi=...` thay vì tách duyệt/trả; `POST /api/emr/luot-kham/{id}/chi-dinh-cls` vs `/chi-dinh/...`), nhưng chưa được ghi chú bổ sung tại `DESIGN_DEVIATIONS.md`.
- **Hành vi mong đợi:** Mọi sai khác có ý nghĩa về màn hình, API contract hoặc UX phải được ghi đủ 9 trường tại `docs/DESIGN_DEVIATIONS.md`.
- **Hành vi thực tế:** `DESIGN_DEVIATIONS.md` mới ghi `DEV-001..006`.
- **Nguồn đặc tả:** `PRODUCT_STANDARDS.md` mục 8 (`dòng 152`), `PROJECT_SCOPE.md` (`dòng 64`).
- **File và dòng code liên quan:** `docs/DESIGN_DEVIATIONS.md`, `frontend/src/modules/emr/*.tsx`, `BenhAnBaoMatEmrController.java:129`
- **Bằng chứng:** Đối chiếu `DESIGN_DEVIATIONS.md` với mã nguồn thực tế.
- **Cách tái hiện:** So sánh số lượng màn hình và API URL trong `USE_CASE_MATRIX.md` / `PROJECT_SCOPE.md` với implementation.
- **Ảnh hưởng:** Giảm tính truy vết khi bảo vệ đồ án và đối chiếu tài liệu thiết kế V2.
- **Đề xuất sửa:** Hoặc bổ sung các màn hình/chức năng thiếu, hoặc ghi rõ lý do gộp màn hình & API path hợp lệ (đã được phép theo `Controlled Engineering Autonomy`) vào `DESIGN_DEVIATIONS.md`.
- **Kiểm thử cần thực hiện sau khi sửa:** Rà soát đối chiếu 9 trường bắt buộc.

---

### RV-020 (INFO): Quy ước comment 2 thông tin (`Người thực hiện` + `Mục đích`)
- **ID:** `RV-020`
- **Severity:** `INFO`
- **Tiêu đề:** Nhận xét tuân thủ quy ước comment 2 thông tin trên backend và frontend
- **Module và UC liên quan:** Toàn hệ thống (`common`, `sys`, `hr`, `emr`, `frontend`)
- **Mô tả vấn đề:** Hầu hết file Java (controller, service, DTO, entity) và file TS/TSX có header 2 thông tin (`Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)` + `Mục đích: ...`) ở cấp class và các method public chính. Tuy nhiên `frontend/src/main.tsx`, các hàm handler nội bộ trong React TSX, một số helper `private` và interface `Repository` mới có comment cấp file/class.
- **Đề xuất:** Bổ sung comment 2 thông tin cho `main.tsx` và các hàm/method mới khi phát triển tiếp, đồng thời cập nhật tên thành viên thực tế khi PM chốt phân công.

---

### RV-021 (INFO): Thiếu kịch bản E2E kiểm chứng thao tác ghi dữ liệu thực tế & chất lượng assertion trong bộ test bàn giao
- **ID:** `RV-021`
- **Severity:** `INFO`
- **Tiêu đề:** Bộ Playwright E2E hiện tại (`7 passed`) chỉ kiểm tra điều hướng/hiển thị, chưa bao phủ thao tác submit nghiệp vụ và 11 backend tests còn bỏ trống nhiều luồng phụ/ngoại lệ
- **Module và UC liên quan:** Toàn bộ `71` UC — `TEST_COVERAGE_REVIEW.md`
- **Mô tả vấn đề:** Xem chi tiết đầy đủ tại [TEST_COVERAGE_REVIEW.md](file:///D:/QLDAPM/SmartHMS_V2/docs/review/TEST_COVERAGE_REVIEW.md). Chính vì Playwright chỉ duyệt menu/tab mà không mở modal thao tác nên các lỗi `403` thực tế của `UC-EMR-02` (`lt01`) và `UC-SYS-09` (`bs01`) không bị phát hiện trước khi báo cáo `71/71 PASSED`.
- **Đề xuất:** Bổ sung Playwright E2E trên môi trường Docker cô lập có submit form thực tế theo từng vai trò (đặc biệt `lt01`, `bs01`, `bs02`, `dd01`, `ktv01`, `bgd01`, `qlhs01`).
