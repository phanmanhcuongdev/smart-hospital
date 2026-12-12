-- =====================================================================
-- Flyway V6: Chuẩn hóa dữ liệu mẫu sau đợt UAT 10/12/2026
-- Sửa các bản ghi seed V2 mâu thuẫn nghiệp vụ (BR-EMR-02/03/05/13, BR-HR-04/09/16,
-- PQ V4). Chỉ chạy 1 lần; mọi câu lệnh dùng điều kiện tổng quát nên chạy được cả trên
-- DB mới (V1..V5) lẫn DB đã có dữ liệu UAT.
-- =====================================================================
SET search_path TO smarthms, public;

-- ---------------------------------------------------------------------
-- 1. SYS: 5 quyền nhạy cảm của Ban Giám đốc bị kẹt CHO_DUYET → BGĐ không duyệt được
--    quyết định nhân sự (HR-15/16), quyền nhạy cảm (SYS-10), nhật ký (SYS-13, EMR-35).
-- ---------------------------------------------------------------------
UPDATE "tblQuyenCuaVaiTro" x
   SET "trangThaiDuyet" = 'DA_DUYET', "ngaySua" = now()
  FROM "tblVaiTro" v
 WHERE v.id = x."tblVaiTroId" AND v."maVaiTro" = 'ROLE_BGD' AND x."trangThaiDuyet" = 'CHO_DUYET';

-- ---------------------------------------------------------------------
-- 2. HR: Giấy phép hành nghề – seed dồn 45/50 giấy phép cho 2 chuyên viên tổ chức
--    (NV0053, NV0054, vị trí không cần giấy phép). Chia lại cho nhân viên vị trí cần
--    giấy phép; giữ NV0004 (bs02) chưa có giấy phép hợp lệ theo DEMO_ACCOUNTS.
-- ---------------------------------------------------------------------
WITH gp AS (
    SELECT g.id, row_number() OVER (ORDER BY g."soGiayPhep") rn
      FROM "tblGiayPhepHanhNghe" g
      JOIN "tblNhanVien" nv ON nv.id = g."tblNhanVienId"
      JOIN "tblViTriViecLam" vt ON vt.id = nv."tblViTriViecLamId"
     WHERE NOT vt."canGiayPhep"
), nvc AS (
    SELECT nv.id, row_number() OVER (ORDER BY nv."maNhanVien") rn, count(*) OVER () n
      FROM "tblNhanVien" nv
      JOIN "tblViTriViecLam" vt ON vt.id = nv."tblViTriViecLamId"
     WHERE vt."canGiayPhep" AND nv."maNhanVien" <> 'NV0004'
)
UPDATE "tblGiayPhepHanhNghe" g
   SET "tblNhanVienId" = nvc.id, "ngaySua" = now()
  FROM gp JOIN nvc ON nvc.rn = ((gp.rn - 1) % nvc.n) + 1
 WHERE g.id = gp.id;

-- Mỗi nhân viên vị trí cần giấy phép (trừ NV0004) phải có ít nhất 1 giấy phép đã xác minh,
-- còn hạn trên 120 ngày (không gây nhiễu danh sách cảnh báo 90/30/7 ngày).
INSERT INTO "tblGiayPhepHanhNghe" ("id", "soGiayPhep", "tblNhanVienId", "phamViHanhNghe", "noiCap",
                                   "ngayCap", "ngayHetHan", "trangThaiXacMinh", "ngayTao")
SELECT gen_random_uuid(),
       lpad((3000 + row_number() OVER (ORDER BY nv."maNhanVien"))::text, 4, '0') || '/HNO-CCHN-26',
       nv.id,
       CASE vt."maViTri"
            WHEN 'DD' THEN 'Điều dưỡng'
            WHEN 'HS' THEN 'Hộ sinh'
            WHEN 'KTVXN' THEN 'Kỹ thuật y – Xét nghiệm y học'
            WHEN 'KTVHA' THEN 'Kỹ thuật y – Hình ảnh y học'
            WHEN 'DS' THEN 'Dược sĩ'
            ELSE 'Khám bệnh, chữa bệnh đa khoa' END,
       'Sở Y tế Hà Nội',
       GREATEST(COALESCE(nv."ngayVaoLam", DATE '2022-01-01'), (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date - 1460),
       GREATEST(COALESCE(nv."ngayVaoLam", DATE '2022-01-01'), (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date - 1460) + interval '5 years' - interval '1 day',
       'DA_XAC_MINH', now()
  FROM "tblNhanVien" nv
  JOIN "tblViTriViecLam" vt ON vt.id = nv."tblViTriViecLamId"
 WHERE vt."canGiayPhep" AND nv."trangThai" = 'DANG_LAM_VIEC' AND nv."maNhanVien" <> 'NV0004'
   AND NOT EXISTS (SELECT 1 FROM "tblGiayPhepHanhNghe" g
                    WHERE g."tblNhanVienId" = nv.id AND g."trangThaiXacMinh" = 'DA_XAC_MINH'
                      AND (g."ngayHetHan" IS NULL OR g."ngayHetHan" >= (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date));

-- ---------------------------------------------------------------------
-- 3. HR: Hợp đồng lao động – seed dồn toàn bộ 60 hợp đồng cho NV0053/NV0054 (một người
--    có 2 hợp đồng HIEU_LUC, 57 người không có hợp đồng). BR-HR-16: mỗi nhân viên đúng
--    1 hợp đồng hiệu lực.
-- ---------------------------------------------------------------------
-- 3a. Hợp đồng HIEU_LUC: mỗi nhân viên 1 bản, hiệu lực từ ngày vào làm.
WITH hd AS (
    SELECT h.id, row_number() OVER (ORDER BY h."soHopDong") rn
      FROM "tblHopDongLaoDong" h
     WHERE h."trangThai" = 'HIEU_LUC'
       AND h."tblNhanVienId" IN (SELECT "tblNhanVienId" FROM "tblHopDongLaoDong" GROUP BY 1 HAVING count(*) > 3)
), nvc AS (
    SELECT nv.id, nv."ngayVaoLam", row_number() OVER (ORDER BY nv."maNhanVien") rn
      FROM "tblNhanVien" nv
     WHERE nv."trangThai" <> 'DA_NGHI_VIEC'
       AND NOT EXISTS (SELECT 1 FROM "tblHopDongLaoDong" h2
                        WHERE h2."tblNhanVienId" = nv.id AND h2."trangThai" = 'HIEU_LUC'
                          AND h2."tblNhanVienId" NOT IN (SELECT "tblNhanVienId" FROM "tblHopDongLaoDong" GROUP BY 1 HAVING count(*) > 3))
)
UPDATE "tblHopDongLaoDong" h
   SET "tblNhanVienId" = nvc.id,
       "loaiHopDong"   = 'KHONG_XAC_DINH_THOI_HAN',
       "ngayKy"        = COALESCE(nvc."ngayVaoLam", h."ngayKy") + 365,
       "tuNgay"        = COALESCE(nvc."ngayVaoLam", h."tuNgay") + 365,
       "denNgay"       = NULL,
       "hopDongGocId"  = NULL,
       "ngaySua"       = now()
  FROM hd JOIN nvc ON nvc.rn = hd.rn
 WHERE h.id = hd.id;

-- 3b. Hợp đồng HIEU_LUC còn thừa (nếu có) sau khi đã chia đủ → chuyển HET_HAN.
UPDATE "tblHopDongLaoDong" h
   SET "trangThai" = 'HET_HAN', "ngaySua" = now()
 WHERE h."trangThai" = 'HIEU_LUC'
   AND h.id IN (SELECT id FROM (SELECT id, row_number() OVER (PARTITION BY "tblNhanVienId" ORDER BY "tuNgay" DESC, "soHopDong") rn
                                  FROM "tblHopDongLaoDong" WHERE "trangThai" = 'HIEU_LUC') t WHERE rn > 1);

-- 3c. Hợp đồng đã kết thúc (HET_HAN/CHAM_DUT) còn dồn ở NV0053/54 → làm hợp đồng thử việc
--     cũ (1 năm đầu) của các nhân viên đã có hợp đồng hiệu lực.
WITH hd AS (
    SELECT h.id, row_number() OVER (ORDER BY h."soHopDong") rn
      FROM "tblHopDongLaoDong" h
     WHERE h."trangThai" <> 'HIEU_LUC'
       AND h."tblNhanVienId" IN (SELECT "tblNhanVienId" FROM "tblHopDongLaoDong" GROUP BY 1 HAVING count(*) > 3)
), nvc AS (
    SELECT nv.id, nv."ngayVaoLam", h."id" hd_hieu_luc, row_number() OVER (ORDER BY nv."maNhanVien" DESC) rn
      FROM "tblNhanVien" nv
      JOIN "tblHopDongLaoDong" h ON h."tblNhanVienId" = nv.id AND h."trangThai" = 'HIEU_LUC'
     WHERE nv."ngayVaoLam" IS NOT NULL
       AND NOT EXISTS (SELECT 1 FROM "tblHopDongLaoDong" h3 WHERE h3."tblNhanVienId" = nv.id AND h3."trangThai" <> 'HIEU_LUC')
)
UPDATE "tblHopDongLaoDong" h
   SET "tblNhanVienId" = nvc.id,
       "loaiHopDong"   = 'XAC_DINH_THOI_HAN',
       "ngayKy"        = nvc."ngayVaoLam",
       "tuNgay"        = nvc."ngayVaoLam",
       "denNgay"       = nvc."ngayVaoLam" + 364,
       "trangThai"     = 'HET_HAN',
       "lyDoChamDut"   = NULL,
       "hopDongGocId"  = NULL,
       "ngaySua"       = now()
  FROM hd JOIN nvc ON nvc.rn = hd.rn
 WHERE h.id = hd.id;

-- 3d. Nhân viên đang làm việc còn thiếu hợp đồng hiệu lực → bổ sung.
INSERT INTO "tblHopDongLaoDong" ("id", "soHopDong", "tblNhanVienId", "loaiHopDong", "ngayKy", "tuNgay",
                                 "denNgay", "trangThai", "ngayTao")
SELECT gen_random_uuid(),
       lpad((500 + row_number() OVER (ORDER BY nv."maNhanVien"))::text, 3, '0') || '/2026/HĐLĐ-BVQM',
       nv.id, 'XAC_DINH_THOI_HAN',
       COALESCE(nv."ngayVaoLam", (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date),
       COALESCE(nv."ngayVaoLam", (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date),
       GREATEST(COALESCE(nv."ngayVaoLam", (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date) + 1095,
                (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date + 20 + (row_number() OVER (ORDER BY nv."maNhanVien"))::int * 30),
       'HIEU_LUC', now()
  FROM "tblNhanVien" nv
 WHERE nv."trangThai" IN ('DANG_LAM_VIEC', 'TAM_DINH_CHI')
   AND NOT EXISTS (SELECT 1 FROM "tblHopDongLaoDong" h WHERE h."tblNhanVienId" = nv.id AND h."trangThai" = 'HIEU_LUC');

-- ---------------------------------------------------------------------
-- 4. HR: Quyết định đã duyệt nhưng ngày hiệu lực đã qua mà chưa áp dụng (BR-HR-09)
--    → dời ngày hiệu lực sang tương lai gần để đúng trạng thái "chờ áp dụng".
-- ---------------------------------------------------------------------
WITH q AS (
    SELECT id, row_number() OVER (ORDER BY "soQuyetDinh") rn FROM "tblQuyetDinhNhanSu"
     WHERE "trangThai" = 'DA_DUYET' AND NOT "daApDung"
       AND "ngayHieuLuc" <= (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date
)
UPDATE "tblQuyetDinhNhanSu" d
   SET "ngayHieuLuc" = (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date + 3 + (q.rn % 25)::int, "ngaySua" = now()
  FROM q WHERE d.id = q.id;

-- Sự kiện nhân sự CHO_GUI đã quá ngày hiệu lực (tồn đọng giả) → coi như đã gửi.
UPDATE "tblSuKienNhanSu"
   SET "trangThaiGui" = 'DA_GUI', "ngaySua" = now()
 WHERE "trangThaiGui" = 'CHO_GUI' AND "ngayHieuLuc" < (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date;

-- ---------------------------------------------------------------------
-- 5. EMR: Lượt khám chưa kết thúc – chuẩn hóa trạng thái theo dữ liệu đã có (BR-EMR-03)
-- ---------------------------------------------------------------------
-- 5a. Lượt nội trú còn mở luôn là DANG_DIEU_TRI.
UPDATE "tblLuotKham"
   SET "trangThai" = 'DANG_DIEU_TRI', "ngaySua" = now()
 WHERE "loaiLuotKham" = 'NOI_TRU' AND "trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'VANG');

-- 5b. Lượt ngoại trú CHO_KHAM/VANG nhưng đã có chẩn đoán/chỉ định/đơn thuốc → đang khám.
UPDATE "tblLuotKham" lk
   SET "trangThai" = 'DANG_KHAM', "ngaySua" = now()
 WHERE lk."loaiLuotKham" = 'NGOAI_TRU' AND lk."trangThai" IN ('CHO_KHAM', 'VANG')
   AND (EXISTS (SELECT 1 FROM "tblChanDoan" c WHERE c."tblLuotKhamId" = lk.id)
     OR EXISTS (SELECT 1 FROM "tblChiDinhCLS" c WHERE c."tblLuotKhamId" = lk.id)
     OR EXISTS (SELECT 1 FROM "tblDonThuoc" d WHERE d."tblLuotKhamId" = lk.id));

-- 5c. Lượt còn mở không được có kết luận / hẹn tái khám (chỉ ghi khi kết thúc).
UPDATE "tblLuotKham"
   SET "ketLuan" = NULL, "henTaiKham" = NULL, "ngaySua" = now()
 WHERE "trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'VANG', 'DANG_DIEU_TRI')
   AND ("ketLuan" IS NOT NULL OR "henTaiKham" IS NOT NULL);

-- 5d. Giờ vào không được ở tương lai so với thời điểm khởi tạo.
WITH f AS (SELECT id, row_number() OVER (ORDER BY "thoiGianVao") rn FROM "tblLuotKham" WHERE "thoiGianVao" > now())
UPDATE "tblLuotKham" lk
   SET "thoiGianVao" = date_trunc('minute', now()) - (f.rn * interval '7 minutes'), "ngaySua" = now()
  FROM f WHERE lk.id = f.id;

-- 5e. Bác sĩ phụ trách phải cùng khoa với lượt khám và có giấy phép hợp lệ (BR-EMR-02).
WITH bs AS (
    SELECT nv.id, nv."tblKhoaPhongId" khoa, row_number() OVER (PARTITION BY nv."tblKhoaPhongId" ORDER BY nv."maNhanVien") rn,
           count(*) OVER (PARTITION BY nv."tblKhoaPhongId") n
      FROM "tblNhanVien" nv
      JOIN "tblViTriViecLam" vt ON vt.id = nv."tblViTriViecLamId" AND vt."maViTri" IN ('BS', 'BSCK')
     WHERE nv."trangThai" = 'DANG_LAM_VIEC'
       AND EXISTS (SELECT 1 FROM "tblGiayPhepHanhNghe" g WHERE g."tblNhanVienId" = nv.id AND g."trangThaiXacMinh" = 'DA_XAC_MINH'
                     AND (g."ngayHetHan" IS NULL OR g."ngayHetHan" >= (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date))
), lk AS (
    SELECT l.id, l."tblKhoaPhongId" khoa, row_number() OVER (PARTITION BY l."tblKhoaPhongId" ORDER BY l."maLuotKham") rn
      FROM "tblLuotKham" l
      JOIN "tblNhanVien" nv ON nv.id = l."bacSiPhuTrachId"
     WHERE nv."tblKhoaPhongId" <> l."tblKhoaPhongId"
        OR NOT EXISTS (SELECT 1 FROM "tblGiayPhepHanhNghe" g WHERE g."tblNhanVienId" = nv.id AND g."trangThaiXacMinh" = 'DA_XAC_MINH'
                         AND (g."ngayHetHan" IS NULL OR g."ngayHetHan" >= (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date))
)
UPDATE "tblLuotKham" l
   SET "bacSiPhuTrachId" = bs.id, "ngaySua" = now()
  FROM lk JOIN bs ON bs.khoa = lk.khoa AND bs.rn = ((lk.rn - 1) % bs.n) + 1
 WHERE l.id = lk.id;

-- ---------------------------------------------------------------------
-- 6. EMR: Bệnh án của lượt chưa kết thúc không được ở DA_KHOA/CHO_DUYET
--    (lỗi "Bệnh án đã khóa… lập bản bổ sung" khi điều dưỡng bấm Gọi khám).
-- ---------------------------------------------------------------------
-- 6a. Bản bổ sung / phiếu mượn gắn với các bệnh án này là dữ liệu sai (chỉ có sau khi khóa) → xóa.
DELETE FROM "tblBanBoSung" b USING "tblBenhAn" ba, "tblLuotKham" lk
 WHERE b."tblBenhAnId" = ba.id AND lk.id = ba."tblLuotKhamId"
   AND (lk."trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'VANG', 'DANG_DIEU_TRI') OR ba."trangThai" <> 'DA_KHOA');
DELETE FROM "tblPhieuMuonBenhAn" p USING "tblBenhAn" ba, "tblLuotKham" lk
 WHERE p."tblBenhAnId" = ba.id AND lk.id = ba."tblLuotKhamId"
   AND (lk."trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'VANG', 'DANG_DIEU_TRI') OR ba."trangThai" <> 'DA_KHOA');
-- 6b. Đưa bệnh án về NHAP.
UPDATE "tblBenhAn" ba
   SET "trangThai" = 'NHAP', "nguoiDuyetId" = NULL, "thoiGianTrinh" = NULL, "thoiGianKhoa" = NULL,
       "yKienTraLai" = NULL, "hashNoiDung" = NULL, "ngaySua" = now()
  FROM "tblLuotKham" lk
 WHERE lk.id = ba."tblLuotKhamId" AND ba."trangThai" IN ('DA_KHOA', 'CHO_DUYET')
   AND lk."trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'VANG', 'DANG_DIEU_TRI');

-- 6c. Phiếu mượn đã thu hồi phải có ngày trả.
UPDATE "tblPhieuMuonBenhAn"
   SET "ngayTra" = LEAST(COALESCE("hanTra", ("ngayMuon" + interval '7 days')::date), (now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date), "ngaySua" = now()
 WHERE "trangThai" = 'DA_THU_HOI' AND "ngayTra" IS NULL;

-- 6d. Bệnh án DA_KHOA có người duyệt = người lập (vi phạm bốn mắt BR-EMR-13)
--     → người duyệt là Trưởng khoa của khoa lượt khám (khác người lập), dự phòng Giám đốc.
UPDATE "tblBenhAn" ba
   SET "nguoiDuyetId" = COALESCE(
         (SELECT t."tblNhanVienId" FROM "tblGanVaiTro" g
            JOIN "tblVaiTro" v ON v.id = g."tblVaiTroId" AND v."maVaiTro" = 'ROLE_TK'
            JOIN "tblTaiKhoan" t ON t.id = g."tblTaiKhoanId"
           WHERE g."trangThai" = 'HIEU_LUC' AND g."khoaApDungId" = lk."tblKhoaPhongId" AND t."tblNhanVienId" <> ba."nguoiLapId"
           LIMIT 1),
         (SELECT id FROM "tblNhanVien" WHERE "maNhanVien" = 'NV0001')),
       "ngaySua" = now()
  FROM "tblLuotKham" lk
 WHERE lk.id = ba."tblLuotKhamId" AND ba."trangThai" = 'DA_KHOA' AND ba."nguoiDuyetId" = ba."nguoiLapId";

-- ---------------------------------------------------------------------
-- 7. EMR: Chẩn đoán chính – mỗi lượt đúng 1 chẩn đoán chính (BR-EMR-05); lượt đã kết thúc
--    phải có chẩn đoán chính XAC_DINH.
-- ---------------------------------------------------------------------
-- 7a. Thừa chẩn đoán chính còn hiệu lực → giữ 1 (ưu tiên XAC_DINH, ghi sớm nhất), còn lại KEM_THEO.
UPDATE "tblChanDoan" c
   SET "loaiChanDoan" = 'KEM_THEO', "ngaySua" = now()
  FROM (SELECT id, row_number() OVER (PARTITION BY "tblLuotKhamId"
                                      ORDER BY ("trangThai" = 'XAC_DINH') DESC, "thoiGianGhi", id) rn
          FROM "tblChanDoan" WHERE "loaiChanDoan" = 'CHINH' AND "trangThai" <> 'DA_HUY') t
 WHERE c.id = t.id AND t.rn > 1;

-- 7b. Lượt đã kết thúc: chẩn đoán chính SO_BO → XAC_DINH.
UPDATE "tblChanDoan" c
   SET "trangThai" = 'XAC_DINH', "ngaySua" = now()
  FROM "tblLuotKham" lk
 WHERE lk.id = c."tblLuotKhamId" AND lk."trangThai" IN ('HOAN_THANH', 'DA_RA_VIEN')
   AND c."loaiChanDoan" = 'CHINH' AND c."trangThai" = 'SO_BO';

-- 7c. Lượt đã kết thúc chưa có chẩn đoán chính: nâng 1 chẩn đoán kèm theo (hoặc chẩn đoán chính đã hủy) lên chính.
UPDATE "tblChanDoan" c
   SET "loaiChanDoan" = 'CHINH', "trangThai" = 'XAC_DINH', "ngaySua" = now()
  FROM (SELECT c2.id, row_number() OVER (PARTITION BY c2."tblLuotKhamId" ORDER BY (c2."trangThai" = 'XAC_DINH') DESC, c2."thoiGianGhi", c2.id) rn
          FROM "tblChanDoan" c2 JOIN "tblLuotKham" lk ON lk.id = c2."tblLuotKhamId"
         WHERE lk."trangThai" IN ('HOAN_THANH', 'DA_RA_VIEN')
           AND NOT EXISTS (SELECT 1 FROM "tblChanDoan" c3 WHERE c3."tblLuotKhamId" = lk.id AND c3."loaiChanDoan" = 'CHINH' AND c3."trangThai" <> 'DA_HUY')) t
 WHERE c.id = t.id AND t.rn = 1;

-- 7d. Lượt đã kết thúc không có dòng chẩn đoán nào → bổ sung 1 chẩn đoán chính XAC_DINH
--     (mã ICD lấy theo mã đang dùng nhiều nhất của cùng khoa).
INSERT INTO "tblChanDoan" ("id", "tblLuotKhamId", "tblDanhMucICD10Id", "loaiChanDoan", "trangThai", "ghiChu", "thoiGianGhi", "bacSiId", "ngayTao")
SELECT gen_random_uuid(), lk.id,
       COALESCE(
         (SELECT c."tblDanhMucICD10Id" FROM "tblChanDoan" c JOIN "tblLuotKham" l2 ON l2.id = c."tblLuotKhamId"
           WHERE l2."tblKhoaPhongId" = lk."tblKhoaPhongId" AND c."loaiChanDoan" = 'CHINH'
           GROUP BY 1 ORDER BY count(*) DESC, 1 LIMIT 1),
         (SELECT "tblDanhMucICD10Id" FROM "tblChanDoan" GROUP BY 1 ORDER BY count(*) DESC LIMIT 1)),
       'CHINH', 'XAC_DINH', 'Chẩn đoán ra viện/kết thúc lượt', COALESCE(lk."thoiGianKetThuc", lk."thoiGianVao"), lk."bacSiPhuTrachId", now()
  FROM "tblLuotKham" lk
 WHERE lk."trangThai" IN ('HOAN_THANH', 'DA_RA_VIEN')
   AND NOT EXISTS (SELECT 1 FROM "tblChanDoan" c WHERE c."tblLuotKhamId" = lk.id AND c."loaiChanDoan" = 'CHINH' AND c."trangThai" <> 'DA_HUY');

-- ---------------------------------------------------------------------
-- 8. EMR: Giấy ra viện
-- ---------------------------------------------------------------------
-- 8a. Giấy ra viện đã ký trên lượt chưa kết thúc → về nháp.
UPDATE "tblGiayRaVien" g
   SET "trangThai" = 'NHAP', "nguoiKyId" = NULL, "hashNoiDung" = NULL, "ngaySua" = now()
  FROM "tblLuotKham" lk
 WHERE lk.id = g."tblLuotKhamId" AND g."trangThai" = 'DA_KY' AND lk."trangThai" NOT IN ('DA_RA_VIEN', 'HOAN_THANH');
-- 8b. Lượt DA_RA_VIEN có giấy ra viện nháp → ký (người ký = bác sĩ phụ trách).
UPDATE "tblGiayRaVien" g
   SET "trangThai" = 'DA_KY', "nguoiKyId" = COALESCE(g."nguoiKyId", lk."bacSiPhuTrachId"),
       "ngayRaVien" = COALESCE(g."ngayRaVien", lk."thoiGianKetThuc"),
       "hashNoiDung" = encode(sha256(convert_to(g.id::text || coalesce(g."soGiay", '') || coalesce(g."chanDoanRaVien", ''), 'UTF8')), 'hex'),
       "ngaySua" = now()
  FROM "tblLuotKham" lk
 WHERE lk.id = g."tblLuotKhamId" AND lk."trangThai" = 'DA_RA_VIEN' AND g."trangThai" = 'NHAP'
   AND NOT EXISTS (SELECT 1 FROM "tblGiayRaVien" g2 WHERE g2."tblLuotKhamId" = lk.id AND g2."trangThai" = 'DA_KY');

-- ---------------------------------------------------------------------
-- 9. EMR: Đơn thuốc đã phát hành thiếu người ký / mã băm toàn vẹn (UC-EMR-17)
-- ---------------------------------------------------------------------
UPDATE "tblDonThuoc" d
   SET "nguoiKyId" = COALESCE(d."nguoiKyId", lk."bacSiPhuTrachId"),
       "hashNoiDung" = COALESCE(d."hashNoiDung", encode(sha256(convert_to(d.id::text || d."maDon", 'UTF8')), 'hex')),
       "ngaySua" = now()
  FROM "tblLuotKham" lk
 WHERE lk.id = d."tblLuotKhamId" AND d."trangThai" IN ('DA_PHAT_HANH', 'DA_CAP_PHAT')
   AND (d."nguoiKyId" IS NULL OR d."hashNoiDung" IS NULL);

-- ---------------------------------------------------------------------
-- 10. EMR: Chỉ định CLS – trạng thái khớp với kết quả
-- ---------------------------------------------------------------------
-- 10a. Có kết quả hiệu lực nhưng chỉ định chưa HOAN_THANH → HOAN_THANH.
UPDATE "tblChiDinhCLS" c
   SET "trangThai" = 'HOAN_THANH', "ngaySua" = now()
 WHERE c."trangThai" NOT IN ('HOAN_THANH', 'DA_HUY')
   AND EXISTS (SELECT 1 FROM "tblKetQuaCLS" k WHERE k."tblChiDinhCLSId" = c.id AND k."trangThai" = 'HIEU_LUC');
-- 10b. HOAN_THANH mà không có kết quả: lượt còn mở → đang thực hiện; lượt đã kết thúc → hủy có lý do.
UPDATE "tblChiDinhCLS" c
   SET "trangThai" = CASE WHEN lk."trangThai" IN ('HOAN_THANH', 'DA_RA_VIEN', 'DA_HUY') THEN 'DA_HUY' ELSE 'DANG_THUC_HIEN' END,
       "lyDoHuy"   = CASE WHEN lk."trangThai" IN ('HOAN_THANH', 'DA_RA_VIEN', 'DA_HUY') THEN 'Người bệnh không thực hiện chỉ định trước khi kết thúc lượt khám' ELSE c."lyDoHuy" END,
       "ngaySua"   = now()
  FROM "tblLuotKham" lk
 WHERE lk.id = c."tblLuotKhamId" AND c."trangThai" = 'HOAN_THANH'
   AND NOT EXISTS (SELECT 1 FROM "tblKetQuaCLS" k WHERE k."tblChiDinhCLSId" = c.id AND k."trangThai" = 'HIEU_LUC');
-- 10c. Trạng thái liên thông còn trống.
UPDATE "tblChiDinhCLS" SET "trangThaiLienThong" = CASE WHEN "trangThai" = 'NHAP' THEN 'CHUA_KET_NOI' ELSE 'DANG_CHO_XU_LY' END
 WHERE "trangThaiLienThong" IS NULL;
UPDATE "tblDonThuoc" SET "trangThaiLienThong" = 'CHUA_KET_NOI' WHERE "trangThaiLienThong" IS NULL;
