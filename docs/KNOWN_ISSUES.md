# KNOWN_ISSUES — Giới hạn Phạm vi & Điểm Mô phỏng Tích hợp Ngoài

## 1. Các Phân hệ Ngoài Phạm vi (`OUT_OF_SCOPE` / `DEFERRED`)

Theo quyết định phạm vi dự án (`PROJECT_SCOPE.md` và `TECHNICAL_DECISIONS.md`):
- Các phân hệ **`PAT`, `SCH`, `APT`, `PHA`, `ADM`, `BIL`, `IOT`** không dựng giao diện/quy trình độc lập đầy đủ; toàn bộ 122 bảng và 37.962 dòng dữ liệu seed của chúng được bảo toàn trong PostgreSQL `smarthms`.
- Trong **SYS**, 4 Use Case `UC-SYS-14` (sao lưu/diễn tập CSDL), `UC-SYS-17` (giám sát tải phòng khám), `UC-SYS-18` (giám sát thiết bị/IoT cảnh báo đăng nhập mở rộng), `UC-SYS-19` (tích hợp quản trị hạ tầng ngoài) nằm ngoài phạm vi triển khai (`TD-ISS-02`).

## 2. Tích hợp Ngoài Dùng Adapter Mô phỏng (`TD-ISS-05`)

Do môi trường đồ án không có kết nối thiết bị/cổng quốc gia thật, các điểm tích hợp ngoài sau sử dụng adapter mô phỏng có hiển thị trạng thái rõ ràng và fallback thủ công:
1. **`UC-EMR-36` (Gợi ý mã ICD-10 từ bệnh sử):** Dùng bộ luật so khớp từ khóa lâm sàng tất định trên `tblDanhMucICD10` (không gọi LLM ngoài); bác sĩ bắt buộc tự kiểm tra và chọn xác nhận trước khi lưu vào chẩn đoán.
2. **`LIS / PACS` (`UC-EMR-10..14`):** Mô phỏng hàng đợi gửi/nhận kết quả cận lâm sàng kèm chế độ nhập tay fallback cho kỹ thuật viên.
3. **`Ký điện tử / Đơn thuốc QG` (`UC-EMR-17, 27, 29, 30, 34`):** Dùng cơ chế xác thực lại mật khẩu người dùng (`xacThucLaiMatKhau`) kết hợp nhật ký `tblNhatKy` thay cho USB Token / HSM / Cổng Đơn thuốc Quốc gia thật.
4. **`ADM / BIL / APT / BHYT / OTP SYS-03`:** Dùng trạng thái mô phỏng và nhật ký nội bộ (`NOI-EMR-ADM-01` ghi nhận vào `tblYeuCauNhapVien`).
5. **Tồn kho kê đơn (`NOI-PHA-EMR-01` & `UC-EMR-16`):** Phân biệt rạch ròi thuốc có tồn kho bằng `0` (`tonKhoKhaDung = 0`, hiển thị đỏ `"Hết tồn kho dự kiến"`, vẫn cho bác sĩ kê đơn ngoại trú mua ngoài/chờ nhập theo đặc tả) với trường hợp không truy vấn được tồn kho từ `PHA` (`tonKhoKhaDung = null`, hiển thị `"Chưa rõ tồn"`, fallback vẫn kê được).

## 3. Trạng thái Review Độc lập & Hạng mục Chờ Thành viên Nhóm UAT

- **Kết quả kiểm định độc lập & khắc phục sau đó:** Đợt hậu kiểm độc lập gần nhất xác minh `69/71` UC đầy đủ và `20/21` finding ban đầu `VERIFIED_FIXED`; riêng `UC-EMR-12` (`NRV-001`) và `UC-EMR-26` (`NRV-002`, `NRV-003`) cùng `NRV-004`, `NRV-005` đã được Coding Agent khắc phục bổ sung ở [FINAL_FIX_STATUS.md](final-fix/FINAL_FIX_STATUS.md) (tổng `18/18` test Backend, `11/11` Playwright E2E PASS), chưa mở thêm vòng review độc lập thứ ba cho 2 UC này.
- **UAT độc lập theo `VI.1..VI.5`:** `22` kịch bản trên `71` UC chưa được thành viên nhóm thực hiện (giữ nguyên trống tại [TEAM_UAT_CHECKLIST.md](regression-review/TEAM_UAT_CHECKLIST.md) và trạng thái `Chờ thành viên nhóm review/UAT` tại [TESTING.md](TESTING.md)).
- **Giới hạn môi trường & hiệu năng:** Các hạng mục hạ tầng bệnh viện thực tế (`GAP-NFR-01..03`, `ORG-01..06`, kiểm thử tải 100–150 người dùng đồng thời / 800 lượt/ngày, HTTPS CA thật) nằm ở trạng thái `DEFERRED` theo `TECHNICAL_DECISIONS.md` và `OPEN_ISSUES.md`.
