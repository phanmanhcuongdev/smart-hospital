-- =====================================================================
-- Flyway V6: Bổ sung luồng duyệt khen thưởng/kỷ luật (UC-HR-17)
-- Bản ghi cũ là quyết định đã ký nên mặc định DA_DUYET khi thêm cột;
-- bản ghi tạo mới qua API bắt đầu ở CHO_DUYET chờ Ban Giám đốc duyệt V4.
-- =====================================================================

SET search_path TO smarthms, public;

ALTER TABLE "tblKhenThuongKyLuat"
    ADD COLUMN IF NOT EXISTS "trangThai" varchar(30) NOT NULL DEFAULT 'DA_DUYET',
    ADD COLUMN IF NOT EXISTS "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
    ADD COLUMN IF NOT EXISTS "ngayDuyet" timestamptz,
    ADD COLUMN IF NOT EXISTS "lyDoTuChoi" text;

ALTER TABLE "tblKhenThuongKyLuat"
    ALTER COLUMN "trangThai" SET DEFAULT 'CHO_DUYET';

ALTER TABLE "tblKhenThuongKyLuat"
    ADD CONSTRAINT "ck_tblKhenThuongKyLuat_trangThai"
    CHECK ("trangThai" IN ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI'));

CREATE INDEX IF NOT EXISTS "ix_tblKhenThuongKyLuat_nguoiDuyetId"
    ON "tblKhenThuongKyLuat"("nguoiDuyetId");
