# DOCUMENT_SCOPE — Phạm vi tài liệu tham chiếu đề xuất cho Coding Agent

Tài liệu này phân loại toàn bộ **561 file** trong kho tài liệu V2 (`D:\QLDAPM\Vinh_version\QLDAPM_Nhom_10_V2\2.San_pham\Thực hiện dự án theo Phân công`) thành 4 nhóm để các Coding Agent chỉ đọc đúng tài liệu cần thiết, tránh đọc trùng lặp và giảm tiêu tốn context/token.

## Tổng hợp số lượng phân loại

| Nhóm | Số lượng file | Tỷ lệ | Nguyên tắc sử dụng |
|---|---:|---:|---|
| `REQUIRED` | 13 | 2.3% | Bắt buộc đọc/tham chiếu trong mọi phiên lập trình EMR, HR và hạ tầng dùng chung |
| `ON_DEMAND` | 41 | 7.3% | Chỉ đọc khi xử lý đúng nghiệp vụ, tích hợp, giao diện, NFR, pháp lý hoặc kiểm thử liên quan |
| `EXCLUDED` | 122 | 21.7% | Đã kiểm tra nội dung và loại trừ (bản sao trùng SHA-256, template rỗng, tài liệu PM, module ngoài phạm vi) |
| `UNVERIFIED` | 385 | 68.6% | Chưa đọc toàn văn hoặc chưa kiểm tra trực quan đầy đủ (15 file PDF/ZIP luật & chuẩn gốc + 370 ảnh `.png` chưa mở) |
| **Tổng** | **561** | **100.0%** | **Không bỏ sót file nào; không xếp file chưa đọc vào `EXCLUDED`** |

> **Lưu ý về file `<MOD>.json`:** Tài liệu `IV.0` (mục 7) và `IV.5` (mục 1) nêu rằng mỗi module có file `<MOD>.json` làm nguồn duy nhất sinh ra tài liệu thiết kế, SQL và mockup, đồng thời `IV.5` (mục 8) nhắc tới "tài liệu cho đội lập trình". Qua rà soát toàn bộ cây thư mục `QLDAPM_Nhom_10_V2`, **không có file `.json` nào tồn tại**. Do đó, các file trong nhóm `REQUIRED` dưới đây đóng vai trò nguồn sự thật thay thế trực tiếp.

---

## 1. REQUIRED (13 file — Bắt buộc tham chiếu)

| # | Đường dẫn tương đối | Vai trò đối với Coding Agent | Lý do phân loại (dựa trên nội dung thực tế) |
|---|---|---|---|
| 1 | `IV_Thiet_ke/IV.0_Khung_chung/IV.0_Khung_chung_pha_thiet_ke.docx` | Quy ước kiến trúc & code | Quy định bắt buộc kiến trúc 5 gói (`giaodien -> api -> service -> repository -> domain`), tên gói Java `vn.edu.ptit.smarthms.<mod>` và `common`, quy ước đặt tên lớp/bảng/cột/DTO/enum/API, 6 cột kiểm toán bắt buộc, cấu hình Hibernate giữ nguyên tên hoa-thường, quy tắc UI tìm kiếm có gợi ý (không dropdown). |
| 2 | `IV_Thiet_ke/IV.1_Kien_truc/IV.1_Kien_truc_Phan_quyen_Bao_mat.docx` | Kiến trúc, RBAC & bảo mật | Chốt tech stack, mô hình monolithic modular, 13 vai trò + `ND`, 5 phạm vi (`R, K, V, V4, T`), 8 quy tắc phân quyền `PQ-01..08`, kiểm soát bảo mật theo `NFR`, và **Phụ lục A** (ma trận 190 UC × 13 vai trò) để cấu hình RBAC và sinh kiểm thử phân quyền. |
| 3 | `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.5_EMR_Thiet_ke.docx` | Thiết kế chi tiết EMR | Nguồn thiết kế trực tiếp của 36 UC EMR: 25 lớp thực thể, 25 enum, phương thức 5 gói, 23 bảng, 36 API, 24 màn hình `MH-EMR-01..24`, phân quyền, truy vết và 16 điểm nối `NOI-*`. |
| 4 | `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.2_HR_Thiet_ke.docx` | Thiết kế chi tiết HR | Nguồn thiết kế trực tiếp của 19 UC HR: 12 lớp thực thể, 11 enum, phương thức 5 gói, 12 bảng, 19 API, 13 màn hình `MH-HR-01..13`, phân quyền, truy vết và 3 điểm nối `NOI-*`. |
| 5 | `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.10_SYS_Thiet_ke.docx` | Thiết kế hạ tầng dùng chung SYS | Nguồn thiết kế xác thực (`UC-SYS-01..04`), tạo/khóa tài khoản & sự kiện nhân sự (`UC-SYS-05, 11, 12`), vai trò/phân quyền (`UC-SYS-06..10, 20`), nhật ký `tblNhatKy` (`UC-SYS-13`), tham số `tblThamSo` (`UC-SYS-15`), danh mục dùng chung (`UC-SYS-16`). |
| 6 | `IV_Thiet_ke/IV.3_CSDL/SmartHMS_schema.sql` | Schema PostgreSQL chính thức | DDL chạy được trực tiếp trên PostgreSQL 17+: 122 bảng, 270 FK, 270 index FK, 129 ràng buộc `CHECK`, 122 `COMMENT`. Là nguồn chuẩn nhất để kiểm tra tên bảng/cột/kiểu/enum khớp với `IV.2.*`. |
| 7 | `IV_Thiet_ke/IV.3_CSDL/SmartHMS_du_lieu_mau.sql` | Dữ liệu mẫu chuẩn | Chứa 37.962 dòng dữ liệu mẫu cho toàn bộ 122 bảng, 190 `tblQuyen`, 261 `tblQuyenCuaVaiTro`, 25 `tblThamSo`, 200 mã ICD-10, 209 thuốc, 221 dịch vụ và tài khoản mẫu 13 vai trò (`bs01`, `dd01`, `qlns01`, `qtht01`… mật khẩu `SmartHMS@2026`). |
| 8 | `IV_Thiet_ke/IV.4_Mockup/IV.4_Mockup_SmartHMS.html` | Chuẩn hành vi UI | Mockup tương tác 142 màn hình theo 13 vai trò: xác định layout, menu theo vai trò, nút gắn mã quyền, ô tìm kiếm có gợi ý thay cho dropdown. |
| 9 | `III_Phan_tich/III.2_Phan_tich_10_module/III.2.5_EMR_Phan_tich.docx` | Đặc tả UC & BR của EMR | Chứa kịch bản chuẩn, kịch bản ngoại lệ, tiền/hậu điều kiện của 36 UC EMR và chi tiết 21 quy tắc `BR-EMR-01..21` mà `IV.2.5` chỉ tham chiếu theo mã. |
| 10 | `III_Phan_tich/III.2_Phan_tich_10_module/III.2.2_HR_Phan_tich.docx` | Đặc tả UC & BR của HR | Chứa kịch bản chuẩn, kịch bản ngoại lệ của 19 UC HR và chi tiết 16 quy tắc `BR-HR-01..16` (ví dụ che một phần CCCD với Trưởng khoa, luồng chuyển trạng thái nhân viên) mà `IV.2.2` chỉ tham chiếu theo mã. |
| 11 | `III_Phan_tich/III.2_Phan_tich_10_module/III.2.10_SYS_Phan_tich.docx` | Đặc tả UC & BR của SYS | Chứa kịch bản chuẩn, ngoại lệ của các UC `SYS` và chi tiết 16 quy tắc `BR-SYS-01..16` (mật khẩu, khóa tài khoản 5 lần sai, phiên 30 phút, `tblNhatKy`); áp dụng đúng phạm vi UC đã chốt tại `TD-ISS-02`. |
| 12 | `III_Phan_tich/III.3_Yeu_cau_phi_chuc_nang/III.3_Yeu_cau_phi_chuc_nang.docx` | Yêu cầu phi chức năng NFR | Nguồn chuẩn cho 20 yêu cầu `NFR-01..20` về bảo mật, hiệu năng, khả năng thao tác điều dưỡng ca đêm và tiêu chí kiểm thử phi chức năng. |
| 13 | `III_Phan_tich/III.4_Luong_lien_module/III.4_Luong_nghiep_vu_lien_module.docx` | Luồng nghiệp vụ liên module | Nguồn chuẩn mô tả chi tiết các điểm nối `NOI-*` (đặc biệt `NOI-HR-EMR-01`, `NOI-HR-SYS-01`, `NOI-SYS-EMR-01` và tương tác `PAT`/`PHA`/`BIL`/`ADM`) cùng cơ chế xử lý lỗi và fallback. |

---

## 2. ON_DEMAND (41 file — Đọc khi phát sinh nhu cầu cụ thể)

### 2.1. Tổng hợp kiến trúc, CSDL & pháp lý (7 file)
- `IV_Thiet_ke/IV.3_CSDL/IV.3_Thiet_ke_CSDL.docx` — Đọc khi cài đặt PostgreSQL, cấu hình `PhysicalNamingStrategyStandardImpl` + `globally_quoted_identifiers`, tra bảng dùng chung và danh sách tài khoản mẫu.
- `IV_Thiet_ke/IV.5_Tong_hop/IV.5_SmartHMS_Tong_hop_pha_thiet_ke.docx` — Đọc để tra cứu nhanh bảng truy vết 190 UC (Phụ lục A) và danh sách điểm chờ `GAP-*`.
- `III_Phan_tich/III.6_Tong_hop/III.6_SmartHMS_Tong_hop_pha_phan_tich.docx` — Đọc để đối chiếu nhanh danh mục 190 UC và rà soát tổng thể pha phân tích.
- `XI_Tai_lieu/XI.6_Can_cu_phap_ly/XI.6_Can_cu_phap_ly_SmartHMS.docx` — Đọc khi cần kiểm tra 36 yêu cầu pháp lý bắt buộc `YC-PL-01..36` (đặc biệt về bệnh án điện tử TT 13/2025, đơn thuốc TT 26/2025, bảo vệ dữ liệu cá nhân Luật 91/2025, hành nghề Luật 15/2023).
- `I_Lap_ke_hoach/I.1_Muc_tieu_pham_vi_san_pham.docx` — Đọc khi cần đối chiếu phạm vi gốc theo Charter v2.1 và ưu tiên MoSCoW.
- `I_Lap_ke_hoach/I.2_Mo_hinh_va_quy_trinh.docx` — Đọc để kiểm tra Definition of Done (DoD) mã nguồn và quy tắc review.
- `I_Lap_ke_hoach/I.7_Ke_hoach_thuc_hien_cua_nhom.docx` — Đọc để đối chiếu phạm vi Nhóm 10 (chỉ lập trình EMR, HR và dịch vụ dùng chung tối thiểu) và danh mục công cụ.

### 2.2. Thiết kế 7 module có FK hoặc điểm nối với EMR/HR (7 file)
- `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.1_PAT_Thiet_ke.docx` — Đọc khi EMR cần tra cứu/đọc `tblNguoiBenh`, `tblDiUng`, `tblTheBHYT` (`NOI-PAT-EMR-01`, `UC-EMR-02`, `UC-EMR-16`).
- `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.6_PHA_Thiet_ke.docx` — Đọc khi EMR kê đơn cần tra thuốc `tblThuoc`, tồn kho `tblLoThuoc`, gửi/hủy đơn (`NOI-EMR-PHA-01`, `NOI-PHA-EMR-01`).
- `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.8_BIL_Thiet_ke.docx` — Đọc khi EMR chỉ định CLS cần đọc `tblDichVu` (`UC-EMR-10`) hoặc phát sinh phí (`NOI-EMR-BIL-01`).
- `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.3_SCH_Thiet_ke.docx` — Đọc nếu triển khai điểm nối `NOI-HR-SCH-01` (HR báo SCH khi nhân sự đổi khoa/nghỉ) hoặc `NOI-SCH-ALL-01` (lấy bác sĩ/điều dưỡng đang trực cho cảnh báo EMR).
- `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.4_APT_Thiet_ke.docx` — Đọc nếu cần mô phỏng/nối `NOI-APT-EMR-01`, `NOI-EMR-APT-01/02`.
- `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.7_ADM_Thiet_ke.docx` — Đọc khi triển khai `UC-EMR-20` (chỉ định nhập viện `NOI-EMR-ADM-01`) hoặc `UC-EMR-27` (giấy ra viện `NOI-ADM-EMR-01`).
- `IV_Thiet_ke/IV.2_Thiet_ke_10_module/IV.2.9_IOT_Thiet_ke.docx` — Đọc khi xử lý luồng nhận sinh hiệu từ thiết bị (`NOI-IOT-EMR-01`).

### 2.3. Phân tích bổ sung & nguồn khảo sát gốc (9 file)
- `III_Phan_tich/III.1_Use_case_va_Du_toan/SmartHMS_Use_case_va_Du_toan_UCP.xlsx` — Tra cứu sheet `4.1 Diem noi` (26 điểm nối) và `1.2 UC TBF` khi cần.
- `III_Phan_tich/III.2_Phan_tich_10_module/III.2_Phan_tich_chung_he_thong.docx` — Tra cứu 13 tiêu chí thành công và vai trò tác nhân phụ.
- `III_Phan_tich/III.5_So_do_lop/III.5_So_do_lop_phan_tich.docx` — Tham khảo quan hệ giữa 124 lớp phân tích.
- `II_Khao_sat/II.2_Khao_sat_10_module/II.2.2_HR_Khao_sat.docx` — Tra cứu bối cảnh điểm nghẽn `NG-HR-*` khi cần hiểu ngữ cảnh nghiệp vụ HR.
- `II_Khao_sat/II.2_Khao_sat_10_module/II.2.5_EMR_Khao_sat.docx` — Tra cứu bối cảnh điểm nghẽn `NG-EMR-*` khi cần hiểu ngữ cảnh nghiệp vụ EMR.
- `II_Khao_sat/II.3_Khao_sat_tich_hop/II.3_Khao_sat_tich_hop.docx` — Tra cứu bối cảnh tích hợp giả định (`INT-01..07`, `GAP-INT-01..04`).
- `II_Khao_sat/II.4_Tong_hop/II.4_SmartHMS_Tong_hop_pha_khao_sat.docx` — Tra cứu nguồn gốc các điểm mở `ORG-*`, `GAP-*`, `CONFLICT-BASE-*`.
- `II_Khao_sat/II.1_Nguon_khao_sat/Công văn và phỏng vấn/G2_02_Cong_van_Benh_vien_Quang_Manh_phan_hoi_RomaLP.docx` — Tra cứu điều kiện Gate G2 và lệnh cấm dùng dữ liệu người bệnh thật.
- `II_Khao_sat/II.1_Nguon_khao_sat/Công văn và phỏng vấn/Phieu_phong_van_19-09-2026.docx` — Tra cứu nguồn phát biểu gốc của Sponsor và Business Owner (`BB01`, `BB02`).

### 2.4. Checklist hướng dẫn pha V & VI (11 file `.md`)
- `V_Lap_trinh/V.1_Khoi_tao_project/V.1_Khoi_tao_project.md` đến `V.5_Tich_hop_EMR_HR/V.5_Tich_hop_EMR_HR.md` (5 file) — Đọc khi thực hiện từng gói việc lập trình để nắm đầu vào và bảng kiểm tra báo cáo đầu ra (chú ý các biểu mẫu này hiện chưa điền nội dung thực thi).
- `VI_Kiem_thu/VI.1_Ke_hoach_kiem_thu/VI.1_Ke_hoach_kiem_thu.md` đến `VI.5_UAT_theo_use_case/VI.5_UAT_theo_use_case.md` (6 file) — Đọc khi lập test case, kiểm thử phân quyền, hồi quy và UAT cho 55 UC EMR+HR.

### 2.5. Hình vẽ trực quan đã xác minh (7 file `.png`)
- `Hinh_ve/00_Chung/IV_Thiet_ke/Kien_truc/IV1-01.png`, `IV1-02.png`
- `Hinh_ve/00_Chung/IV_Thiet_ke/ERD/IV3-ERD-1.png`, `IV3-ERD-4.png`
- `Hinh_ve/00_Chung/IV_Thiet_ke/Mockup/IV5-BS-0-trang-chu.png`
- `Hinh_ve/EMR/IV_Thiet_ke/Thiet_ke_tinh/EMR-TK-TINH-1.png`
- `Hinh_ve/HR/IV_Thiet_ke/Thiet_ke_tinh/HR-TK-TINH-1.png`

---

## 3. EXCLUDED (122 file — Loại trừ khỏi ngữ cảnh lập trình)

Mọi file trong nhóm này **đều đã được trích xuất/kiểm tra thực tế** trước khi loại trừ:

| Nhóm con bị loại trừ | Số lượng | Lý do loại trừ |
|---|---:|---|
| Bản sao trùng lặp byte-for-byte (SHA-256) | 27 | Trùng 100% nội dung với bản chính ưu tiên (`XI.1..XI.3` trùng `II.4/III.6/IV.5`; `XI.5/I.1..I.7` trùng `I_Lap_ke_hoach/I.1..I.7`; `I_Lap_ke_hoach/SmartHMS_Use_case_va_Du_toan_UCP.xlsx` trùng `III.1`; `II_Khao_sat/.../Căn cứ pháp lý/` có 16 file gồm `XI.6.docx` + 14 PDF + 1 ZIP trùng hoàn toàn với `XI_Tai_lieu/XI.6_Can_cu_phap_ly/`). |
| Bản `.docx` trùng nội dung `.md` ở `V_Lap_trinh` & `VI_Kiem_thu` | 11 | Cùng là biểu mẫu trống chưa điền, nội dung cấu trúc trùng với 11 file `.md` đã đưa vào `ON_DEMAND`. |
| Biểu mẫu rỗng ở các pha `VII`, `VIII`, `IX`, `X`, `XI.4`, `XII`, `XIII`, `XIV` | 46 | Cả 23 cặp `.md` + `.docx` đều chỉ chứa khung sườn hướng dẫn và `[Điền nội dung]` / `☐`, không có thông tin kỹ thuật phục vụ code EMR/HR. |
| Tài liệu quản lý dự án thuần túy (lập kế hoạch, chi phí, RACI, phân công Sprint, khung khảo sát/phân tích) | 16 | `Gia_thiet_bi...`, `I.0`, `I.3`, `I.4`, `I.5`, `I.6` (6 `.docx`), `III.0` (1 `.docx`), `Nhom_10_Phan_cong.xlsx` và 8 file Sprint `.xlsx` (9 `.xlsx`) chỉ phục vụ quản trị tiến độ/chi phí/nhân lực của nhóm. |
| Hồ sơ khảo sát & phân tích của 8 module ngoài phạm vi + nguồn thô khảo sát | 22 | 7 file `III.2.<k>` phân tích chi tiết của `PAT, SCH, APT, PHA, ADM, BIL, IOT`; 8 file `II.2.<k>` khảo sát của `PAT, SCH, APT, PHA, ADM, BIL, IOT, SYS`; `II.0`, `II.1_Nguon_khao_sat.docx`; `G1_01`, `G1_02`, `G2_01`; và 2 file `.xlsx` câu trả lời khảo sát thô đã tổng hợp xong vào pha III/IV. |
| **Tổng EXCLUDED** | **122** | |

---

## 4. UNVERIFIED (385 file — Chưa xác minh toàn bộ nội dung)

Tuân thủ nguyên tắc không xếp tài liệu chưa đọc toàn văn vào `EXCLUDED`:

1. **15 file văn bản pháp lý & chuẩn kỹ thuật gốc tại `XI_Tai_lieu/XI.6_Can_cu_phap_ly/`** (`14 PDF`: `L01..L07`, `L08a/b/c`, `L09`, `L13`, `ICD-10`, `DICOM`; và `1 ZIP`: `HL7 FHIR (chuẩn kỹ thuật).zip` gồm 35.698 file):
   - *Hiện trạng kiểm tra:* Đã kiểm tra tính hợp lệ header `%PDF-` / danh sách thư mục `.zip` và đọc 34 trang đầu `DICOM (chuẩn kỹ thuật).pdf`; chưa đọc toàn văn từng văn bản.
   - *Cách xử lý:* Coding Agent dùng tài liệu trích xuất chính thức `XI.6_Can_cu_phap_ly_SmartHMS.docx` (`ON_DEMAND`) và dữ liệu ICD-10 đã nạp trong `SmartHMS_du_lieu_mau.sql` (`REQUIRED`); chỉ mở file PDF/ZIP gốc khi cần tra cứu điều khoản cụ thể chưa có trong `XI.6`.
2. **370 file ảnh sơ đồ `.png` trong `Hinh_ve/`** (trên tổng số 377 ảnh, trừ 7 ảnh đã kiểm tra trực quan ở mục 2.5):
   - *Hiện trạng kiểm tra:* Đã kiểm kê đầy đủ đường dẫn và kích thước; chưa mở từng ảnh để kiểm tra trực quan.
   - *Cách xử lý:* Nội dung thiết kế của `EMR`, `HR`, `SYS` đã được đọc trực tiếp từ bảng dữ liệu/phương thức trong `IV.2.5`, `IV.2.2`, `IV.2.10`. Chỉ mở trực quan thêm các ảnh `EMR-TK-TINH-2..4`, `HR-TK-TINH-2..3`, `SYS-TK-TINH-1..3`, `IV1-03`, `IV3-ERD-2/3` khi cần đối chiếu trực quan.

---

## 5. Quy tắc ưu tiên khi có tài liệu trùng lặp & quy tắc mở rộng phạm vi

### 5.1. Thứ tự ưu tiên nguồn thông tin
1. **Giữa tài liệu chi tiết và tài liệu tổng hợp:** Ưu tiên tài liệu thiết kế chi tiết (`IV.0`, `IV.1`, `IV.2.*`, `SmartHMS_schema.sql`, `SmartHMS_du_lieu_mau.sql`, `IV.4_Mockup_SmartHMS.html`), sau đó mới tới bản tổng hợp (`IV.5`, `IV.3`, `III.6`, `II.4`).
2. **Khi có mâu thuẫn giữa các tài liệu:** Áp dụng thứ tự ưu tiên theo quyết định `TD-ISS-01`: (1) Quyết định PM trong `TECHNICAL_DECISIONS.md` → (2) Pha III cho hành vi nghiệp vụ (`III.2.5`, `III.2.2`, `III.2.10`, `III.3`, `III.4`) → (3) Pha IV cho cấu trúc mã nguồn & API (`IV.0`, `IV.1`, `IV.2.*`) → (4) `SmartHMS_schema.sql` cho CSDL thực tế (trừ các sửa lỗi đã phê duyệt như `TD-ISS-04` thêm `TU_CHOI` và `TD-CON-03` tách `tblThamSo`) → (5) *Controlled Engineering Autonomy* cho UI/UX & kỹ thuật (ghi nhận tại `docs/DESIGN_DEVIATIONS.md`).
3. **Giữa hai bản sao trùng SHA-256:** Luôn dùng bản chính được chỉ định trong `REQUIRED` / `ON_DEMAND` (không đọc bản sao trong `XI.1`, `XI.2`, `XI.3`, `XI.5`, hoặc thư mục `Căn cứ pháp lý` dưới `II_Khao_sat`).
4. **Theo dõi mâu thuẫn & sai khác đã chốt:** Xem [TECHNICAL_DECISIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/TECHNICAL_DECISIONS.md), [OPEN_ISSUES.md](file:///D:/QLDAPM/SmartHMS_V2/docs/agent/OPEN_ISSUES.md) và [DESIGN_DEVIATIONS.md](file:///D:/QLDAPM/SmartHMS_V2/docs/DESIGN_DEVIATIONS.md).

### 5.2. Quy tắc mở rộng phạm vi tham chiếu (`ON_DEMAND`, `EXCLUDED`, `UNVERIFIED`)
1. Coding Agent **chỉ** đọc các file thuộc `REQUIRED` (13 file) trước khi lập kế hoạch/viết code.
2. Khi cần triển khai một điểm nối (`NOI-*`) hoặc lớp tra cứu tối thiểu từ module ngoài phạm vi (`PAT`, `PHA`, `BIL`, `SCH`, `APT`, `ADM`, `IOT`), Agent được phép đọc **đúng file `IV.2.<k>_<MOD>_Thiet_ke.docx`** trong nhóm `ON_DEMAND` — **không** tự ý mở rộng sang triển khai đầy đủ module đó.
3. **Quy tắc mở lại `EXCLUDED`:** Không mở đọc mặc định 122 file `EXCLUDED`; chỉ được phép mở lại có chọn lọc nếu phát hiện một phụ thuộc kỹ thuật/nghiệp vụ bắt buộc của EMR/HR chưa được phản ánh trong tài liệu `REQUIRED`/`ON_DEMAND` hoặc khi có quyết định thay đổi phạm vi mới từ PM (phải ghi rõ tên file mở lại và lý do).
4. **Quy tắc đọc theo nhu cầu `UNVERIFIED`:** Với 15 file PDF/ZIP pháp lý gốc và 370 ảnh `.png` thuộc `UNVERIFIED`, chỉ mở đọc đúng điều khoản/mục hoặc đúng ảnh liên quan trực tiếp tới màn hình/quy định đang triển khai và ghi nhận phần đã mở đọc.
5. Mọi phát hiện mâu thuẫn hoặc thiếu đặc tả mới chưa có trong `TECHNICAL_DECISIONS.md` phải ghi nhận vào `OPEN_ISSUES.md` để PM xác nhận, không tự ý sửa đổi tài liệu gốc V2.
