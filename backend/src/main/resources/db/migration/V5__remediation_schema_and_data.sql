-- =====================================================================
-- Flyway V5: Khắc phục cấu trúc cảnh báo quá hạn, thu hồi/mượn hồ sơ,
-- hash ký điện tử (TD-ISS-05), trạng thái liên thông mô phỏng và dọn tham số cũ
-- Giữ nguyên tổng số 122 bảng theo PROJECT_SCOPE.md
-- =====================================================================

SET search_path TO smarthms, public;

-- 1. Mở rộng tblCanhBao & tblThongBao cho phát hiện quá hạn 30p/10p và thông báo chống trùng lặp (RV-005)
ALTER TABLE "tblCanhBao"
    ADD COLUMN IF NOT EXISTS "thoiGianQuaHan" timestamptz,
    ADD COLUMN IF NOT EXISTS "daGuiThongBaoQuaHan" boolean NOT NULL DEFAULT false;

ALTER TABLE "tblThongBao"
    ALTER COLUMN "tblGiayPhepHanhNgheId" DROP NOT NULL;

ALTER TABLE "tblThongBao"
    ADD COLUMN IF NOT EXISTS "tblCanhBaoId" uuid REFERENCES "tblCanhBao"("id"),
    ADD COLUMN IF NOT EXISTS "loaiThongBao" varchar(30) NOT NULL DEFAULT 'GIAY_PHEP',
    ADD COLUMN IF NOT EXISTS "noiDung" text;

CREATE UNIQUE INDEX IF NOT EXISTS "ux_tblThongBao_canhBao_nguoiNhan"
    ON "tblThongBao"("tblCanhBaoId", "nguoiNhanId")
    WHERE "tblCanhBaoId" IS NOT NULL;

-- 2. Bổ sung ngày trả thực tế cho tblPhieuMuonBenhAn (RV-004)
ALTER TABLE "tblPhieuMuonBenhAn"
    ADD COLUMN IF NOT EXISTS "ngayTra" date;

-- 3. Bổ sung cột SHA-256 hash nội dung khi ký điện tử và trạng thái liên thông mô phỏng (RV-007, TD-ISS-05)
ALTER TABLE "tblBenhAn"
    ADD COLUMN IF NOT EXISTS "hashNoiDung" varchar(64);

ALTER TABLE "tblDonThuoc"
    ADD COLUMN IF NOT EXISTS "hashNoiDung" varchar(64),
    ADD COLUMN IF NOT EXISTS "trangThaiLienThong" varchar(40);

ALTER TABLE "tblGiayRaVien"
    ADD COLUMN IF NOT EXISTS "hashNoiDung" varchar(64);

ALTER TABLE "tblHoiChan"
    ADD COLUMN IF NOT EXISTS "hashNoiDung" varchar(64);

ALTER TABLE "tblGiayChuyenTuyen"
    ADD COLUMN IF NOT EXISTS "hashNoiDung" varchar(64);

ALTER TABLE "tblChiDinhCLS"
    ADD COLUMN IF NOT EXISTS "trangThaiLienThong" varchar(40);

-- 4. Dọn 2 tham số cũ đã được thay thế bởi V3 (RV-017)
DELETE FROM "tblThamSo"
 WHERE "ten" IN ('HAN_XAC_NHAN_CANH_BAO_PHUT', 'CANH_BAO_GIAY_PHEP_TRUOC_NGAY');

-- 5. Bổ sung 1 bản ghi mẫu sự kiện nhân sự LOI có thời điểm cũ hơn hiện tại để demo UC-SYS-12
INSERT INTO "tblSuKienNhanSu" (
    "id", "tblNhanVienId", "loaiSuKien", "ngayHieuLuc", "noiDung", "trangThaiGui", "soLanThu", "ngayTao"
)
SELECT
    'e9b1d400-0005-4c00-9000-000000000001'::uuid,
    nv."id",
    'DIEU_CHUYEN',
    CURRENT_DATE - 1,
    '{"ghiChu":"Sự kiện mẫu đồng bộ lỗi để quản trị hệ thống xử lý tại UC-SYS-12"}'::jsonb,
    'LOI',
    1,
    now() - interval '2 hours'
FROM "tblNhanVien" nv
WHERE nv."maNhanVien" = 'NV0008'
  AND NOT EXISTS (
      SELECT 1 FROM "tblSuKienNhanSu" sk WHERE sk."id" = 'e9b1d400-0005-4c00-9000-000000000001'::uuid
  );
