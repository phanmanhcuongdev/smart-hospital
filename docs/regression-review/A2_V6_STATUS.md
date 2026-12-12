# Trạng thái triển khai A2 và V6

> Hồ sơ lịch sử theo đợt. Kết quả nghiệm thu mới nhất xem tại [Trạng thái triển khai](../agent/IMPLEMENTATION_STATUS.md#1-tổng-quan-tiến-độ-hiện-tại).

Ngày cập nhật: 2026-12-12

Phạm vi phiên này chỉ gồm A2 và dữ liệu V6, không bao gồm B1–B13, C1–C4 hoặc X1–X3.

## A2 — Đã chạy test tích hợp

- `PhanQuyenQuanTriService.phanQuyen` cập nhật theo cặp `(tblQuyenId, phamVi)`. Dòng giữ lại bảo toàn ID, audit, `phienBan` và `trangThaiDuyet`; dòng bị gỡ mới xóa; quyền mới/đổi phạm vi được thêm mới và quyền nhạy cảm vẫn `CHO_DUYET`.
- `SysModuleIntegrationTest.shouldPreserveApprovedPermissionsOnDiffRoleMatrixUpdateA2` lưu ma trận giống hệt, kiểm tra năm quyền BGĐ `HR-15`, `HR-16`, `SYS-10`, `SYS-13`, `EMR-35` giữ `DA_DUYET`, thử quyền nhạy cảm mới/đổi phạm vi và thử gỡ quyền.
- Lệnh `cd backend; .\mvnw.cmd '-Dtest=SysModuleIntegrationTest,EmrModuleIntegrationTest' test` chạy trên PostgreSQL 17.2 cô lập: `9 tests, 0 failures, 0 errors`. Ma trận A2 xác nhận năm quyền BGĐ giữ `DA_DUYET` và giữ ID/audit/version; quyền nhạy cảm thêm/đổi phạm vi ở trạng thái chờ duyệt; quyền bị gỡ mới bị xóa.

## V6 — Migration kế tiếp và giới hạn dữ liệu

- Dump `SmartHMS_V2_CSDL_sau_V6.sql` ghi Flyway version `6`, checksum `1979997091`, success `true`. File V6 trong repo được sao nguyên byte từ Vinh gửi (SHA-256 `F90ED45DDD78E293B042787938F45EB03FA952622F9E822412B81F7CA3D6A988`); không thay đổi V1–V6. Hiệu chỉnh mới nằm ở V7.
- V7 giới hạn cập nhật cho UUID seed xác minh từ V2, trên bảng đích tương ứng. A6 sửa đúng 10 UUID lượt khám được V3 tái tạo nếu giờ vào vẫn ở tương lai; các trường audit không đổi. Dữ liệu có `nguoiTao`/`nguoiSua` khác `NULL` được giữ lại. A10 phục hồi 7 sự kiện seed vốn `CHO_GUI`, không tuyên bố đã gửi khi chưa có xác nhận đồng bộ. A9 tính lại payload đơn thuốc và giấy ra viện theo công thức Java; dòng thuốc được sắp ổn định theo `ngayTao, id` ở cả Java và SQL.
- Test `EmrModuleIntegrationTest` bao gồm kiểm tra các điều kiện A1–A10 trên seed DB sạch và kiểm tra hash A9 cho đơn thuốc nhiều dòng/giấy ra viện so với Java. Migration V1–V7 đã chạy trên DB sạch cô lập.
- Trên clone dump Vinh sau V6, Flyway giữ nguyên V6 checksum `1979997091` và áp V7 checksum `312629040`. Đặt thử giờ 10 UUID A6 về năm 2030 trước migration: sau V7 còn `0/10` lượt tương lai, ID và audit giữ nguyên (`a6_ids_audit_changed=0`). Snapshot JSON của 15 dòng UAT có audit người tạo/sửa không đổi (`changed_or_missing_actor_rows=0`). Cả 7 sự kiện seed còn `CHO_GUI`. Sau restart, lịch sử vẫn có đúng 2 dòng V6/V7, version hiện tại là 7.
- Clone nhận được là dump **sau V6**, không có bản sao đầu vào V1–V5 chứa UAT. Vì vậy chưa thể chứng minh bằng đối chiếu trước/sau đầy đủ rằng toàn bộ V6 cũ giữ mọi ID và bảo vệ mọi bản ghi UAT không có audit actor. V6 nguyên bản có các cập nhật tổng quát (bao gồm sửa giờ tương lai theo điều kiện toàn bảng); được giữ nguyên để không làm sai checksum đã áp dụng. A1–A10 được xác minh bằng fixture seed sạch và các sửa chữa V7 trên clone sau V6, nhưng đây không thay thế kiểm thử nâng cấp V6 từ bản sao UAT trước migration.
- V6 gốc chứa một số cập nhật tổng quát. Giữ nguyên nội dung là cần thiết để Flyway checksum khớp với DB đã áp dụng V6; không chạy file này lên volume đang dùng trong phiên này. Việc kiểm tra nâng cấp DB cần môi trường cô lập có thể truy cập PostgreSQL.

## Lệnh và kết quả thực tế

| Lệnh | Kết quả |
|---|---|
| `cd backend; .\mvnw.cmd -o test-compile` | `PASSED`: compile 153 source + 7 test classes. |
| `cd backend; .\mvnw.cmd '-Dtest=SysModuleIntegrationTest,EmrModuleIntegrationTest' test` | `PASSED`: 9 tests, 0 failures/errors trên PostgreSQL 17.2 cô lập. |
| Flyway V1–V7 trên DB sạch cô lập | `PASSED`; test fixture A1–A10 và hash A9 chạy qua. |
| Flyway V7 trên clone dump UAT sau V6, rồi restart app | `PASSED`; checksum V6 giữ nguyên, V7 áp một lần (checksum V7 `312629040`), restart không thêm migration; 10 lượt seed được đặt tương lai trước áp dụng thì còn 0; 10 ID/audit A6 và 15 dòng actor giữ nguyên; 7 sự kiện vẫn `CHO_GUI`. |
| Đối chiếu toàn bộ dữ liệu từ clone V1–V5 trước/sau V6 | `NOT_RUN`: không có fixture UAT trước V6. |
| `git diff --check` | `PASSED` (chỉ cảnh báo chuẩn hóa LF/CRLF của Git trên Windows). |

Không chạm DB/volume đang dùng hoặc tài liệu gốc; hai PostgreSQL dùng nghiệm thu là container clone cô lập và đã dừng. Không tạo commit, push hoặc merge.
