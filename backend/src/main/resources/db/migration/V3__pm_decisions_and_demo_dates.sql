-- =====================================================================
-- Flyway V3: Áp dụng các quyết định PM (TD-ISS-04, TD-CON-03, TD-PS-CON-02)
-- Chỉ chạy một lần khi khởi tạo DB; tuyệt đối không đột biến khi restart.
-- =====================================================================

SET search_path TO smarthms, public;

-- 1. TD-ISS-04 (DEV-001): Bổ sung trạng thái TU_CHOI cho giấy phép hành nghề (UC-HR-11)
ALTER TABLE "tblGiayPhepHanhNghe"
    DROP CONSTRAINT "ck_tblGiayPhepHanhNghe_trangThaiXacMinh";

ALTER TABLE "tblGiayPhepHanhNghe"
    ADD CONSTRAINT "ck_tblGiayPhepHanhNghe_trangThaiXacMinh"
    CHECK ("trangThaiXacMinh" IN ('CHO_XAC_MINH', 'DA_XAC_MINH', 'TU_CHOI', 'THU_HOI'));

-- 2. TD-CON-03 (DEV-003): Chuẩn hóa & tách tham số cảnh báo trong tblThamSo
INSERT INTO "tblThamSo" ("id", "ten", "giaTri", "gioiHan", "nguoiSuaId", "thoiGianSua", "lyDoSua")
VALUES
    ('a8c4e120-7f32-4c11-9d21-100000000001', 'CANH_BAO_GIAY_PHEP_MOC_NGAY', '90,30,7', '7,30,90', 'abe02ab6-c2ad-5f9c-9c2d-5c0728b79750', '2026-12-09 00:00:00+07', 'Chuẩn hóa mốc cảnh báo hết hạn giấy phép theo BR-HR-05 / TD-CON-03'),
    ('a8c4e120-7f32-4c11-9d21-100000000002', 'HAN_XAC_NHAN_CANH_BAO_CLS_PHUT', '30', '15–60', 'abe02ab6-c2ad-5f9c-9c2d-5c0728b79750', '2026-12-09 00:00:00+07', 'Chuẩn hóa hạn xác nhận cảnh báo kết quả CLS nguy kịch 30 phút theo UC-EMR-15 / BR-EMR-09'),
    ('a8c4e120-7f32-4c11-9d21-100000000003', 'HAN_XAC_NHAN_CANH_BAO_SINH_HIEU_PHUT', '10', '5–30', 'abe02ab6-c2ad-5f9c-9c2d-5c0728b79750', '2026-12-09 00:00:00+07', 'Chuẩn hóa hạn xác nhận cảnh báo sinh hiệu bất thường 10 phút theo UC-EMR-25')
ON CONFLICT ("ten") DO NOTHING;

-- 3. TD-PS-CON-02 (DEV-006): Neo mốc ngày demo quanh ngày khởi tạo theo múi giờ Asia/Ho_Chi_Minh
DO $$
DECLARE
    v_today      date := (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date;
    v_base_date  date := DATE '2026-12-08';
    v_shift_days integer := v_today - v_base_date;
    v_shift_int  interval := make_interval(days => v_shift_days);
BEGIN
    -- Dịch chuyển dữ liệu vận hành nếu ngày khởi tạo khác mốc seed 2026-12-08
    IF v_shift_days <> 0 THEN
        UPDATE "tblLuotKham"
           SET "thoiGianVao" = "thoiGianVao" + v_shift_int,
               "thoiGianKetThuc" = CASE WHEN "thoiGianKetThuc" IS NOT NULL THEN "thoiGianKetThuc" + v_shift_int ELSE NULL END,
               "henTaiKham" = CASE WHEN "henTaiKham" IS NOT NULL THEN "henTaiKham" + v_shift_days ELSE NULL END;

        UPDATE "tblSinhHieu"
           SET "thoiGianDo" = "thoiGianDo" + v_shift_int;

        UPDATE "tblCanhBao"
           SET "thoiGianPhat" = "thoiGianPhat" + v_shift_int,
               "thoiGianXacNhan" = CASE WHEN "thoiGianXacNhan" IS NOT NULL THEN "thoiGianXacNhan" + v_shift_int ELSE NULL END;

        UPDATE "tblChiDinhCLS"
           SET "thoiGianGui" = CASE WHEN "thoiGianGui" IS NOT NULL THEN "thoiGianGui" + v_shift_int ELSE NULL END;

        UPDATE "tblKetQuaCLS"
           SET "thoiGianTra" = "thoiGianTra" + v_shift_int;

        UPDATE "tblDonThuoc"
           SET "thoiGianPhatHanh" = CASE WHEN "thoiGianPhatHanh" IS NOT NULL THEN "thoiGianPhatHanh" + v_shift_int ELSE NULL END;

        UPDATE "tblBenhAn"
           SET "thoiGianTrinh" = CASE WHEN "thoiGianTrinh" IS NOT NULL THEN "thoiGianTrinh" + v_shift_int ELSE NULL END,
               "thoiGianKhoa" = CASE WHEN "thoiGianKhoa" IS NOT NULL THEN "thoiGianKhoa" + v_shift_int ELSE NULL END;

        UPDATE "tblNhatKy"
           SET "thoiDiem" = "thoiDiem" + v_shift_int;
    END IF;

    -- Bảo đảm danh sách lượt khám hoạt động trong ngày hôm nay (Asia/Ho_Chi_Minh) luôn có dữ liệu hợp lý
    WITH top_active AS (
        SELECT "id", row_number() OVER (ORDER BY "thoiGianVao" DESC) AS rn
          FROM "tblLuotKham"
         WHERE "trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DANG_DIEU_TRI')
         LIMIT 10
    )
    UPDATE "tblLuotKham" lk
       SET "thoiGianVao" = ((v_today::timestamp + time '07:30:00' + (ta.rn * interval '15 minutes')) AT TIME ZONE 'Asia/Ho_Chi_Minh')
      FROM top_active ta
     WHERE lk."id" = ta."id";

    -- Bảo đảm các cảnh báo chưa xác nhận xuất hiện hợp lý quanh thời điểm khởi tạo
    WITH active_cb AS (
        SELECT "id", row_number() OVER (ORDER BY "thoiGianPhat" DESC) AS rn
          FROM "tblCanhBao"
         WHERE "trangThai" = 'CHO_XAC_NHAN'
         LIMIT 5
    )
    UPDATE "tblCanhBao" cb
       SET "thoiGianPhat" = now() - (ac.rn * interval '4 minutes')
      FROM active_cb ac
     WHERE cb."id" = ac."id";

    -- Bảo đảm 3 mốc cảnh báo giấy phép sắp hết hạn (<=7, <=30, <=90 ngày) có dữ liệu demo minh họa
    INSERT INTO "tblGiayPhepHanhNghe"
        ("id", "soGiayPhep", "tblNhanVienId", "phamViHanhNghe", "noiCap", "ngayCap", "ngayHetHan", "trangThaiXacMinh", "lyDoThuHoi", "fileScan")
    VALUES
        ('b1000000-0000-4000-8000-000000000001', '9001/HNO-CCHN-DEMO', 'a5ead8f5-c48f-54eb-9429-f5cabc1f60ca', 'Khám bệnh, chữa bệnh Nội khoa & Hồi sức', 'Bộ Y tế', v_today - 1460, v_today + 730, 'DA_XAC_MINH', NULL, '/luu-tru/giayphephanhnghe/demo-bs01.pdf'),
        ('b1000000-0000-4000-8000-000000000002', '9002/HNO-CCHN-DEMO', 'd46716b5-a91b-5a11-bbc3-79bcbfe06c98', 'Khám bệnh, chữa bệnh đa khoa', 'Sở Y tế Hà Nội', v_today - 1820, v_today + 5, 'DA_XAC_MINH', NULL, '/luu-tru/giayphephanhnghe/demo-exp7.pdf'),
        ('b1000000-0000-4000-8000-000000000003', '9003/HNO-CCHN-DEMO', '34efbbe6-b2e8-57f9-90bb-e7bf1751b461', 'Khám bệnh, chữa bệnh Nội tổng hợp', 'Sở Y tế Hà Nội', v_today - 1795, v_today + 25, 'DA_XAC_MINH', NULL, '/luu-tru/giayphephanhnghe/demo-exp30.pdf'),
        ('b1000000-0000-4000-8000-000000000004', '9004/HNO-CCHN-DEMO', '88356dc7-45b0-5e30-a01c-8d9b6ffb6aa5', 'Khám bệnh, chữa bệnh Ngoại khoa', 'Bộ Y tế', v_today - 1745, v_today + 75, 'DA_XAC_MINH', NULL, '/luu-tru/giayphephanhnghe/demo-exp90.pdf'),
        ('b1000000-0000-4000-8000-000000000005', '9005/HNO-CCHN-DEMO', '94c004ea-481a-52b7-854e-f1309c296ab8', 'Kỹ thuật xét nghiệm y học', 'Bộ Y tế', v_today - 1095, v_today + 730, 'DA_XAC_MINH', NULL, '/luu-tru/giayphephanhnghe/demo-ktv01.pdf')
    ON CONFLICT ("soGiayPhep") DO NOTHING;
END $$;
