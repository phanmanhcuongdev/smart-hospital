-- =====================================================================
-- Flyway V4: Thống nhất phạm vi T (4 giờ) cho UC-EMR-34 (TD-CON-04 / DEV-004)
-- =====================================================================

SET search_path TO smarthms, public;

UPDATE "tblQuyenCuaVaiTro"
   SET "phamVi" = 'T'
 WHERE "tblVaiTroId" = '042c751a-e994-568e-b31f-4bb6ecb03a2f'
   AND "tblQuyenId" = '3622959a-1eb9-57a1-a6a7-c106309ef82c';

INSERT INTO "tblThamSo" ("id", "ten", "giaTri", "gioiHan", "nguoiSuaId", "thoiGianSua", "lyDoSua")
VALUES (
    'a8c4e120-7f32-4c11-9d21-100000000004',
    'QUYEN_KHAN_CAP_GIO',
    '4',
    '1–12',
    'abe02ab6-c2ad-5f9c-9c2d-5c0728b79750',
    '2026-12-09 00:00:00+07',
    'Chuẩn hóa thời hạn mở hồ sơ khẩn cấp tạm thời T là 4 giờ theo TD-CON-04 / DEV-004'
)
ON CONFLICT ("ten") DO NOTHING;
