-- =====================================================================
-- SmartHMS - Hệ thống quản lý bệnh viện thông minh
-- Bệnh viện Quang Mạnh - Công ty RomaLP
-- File: SmartHMS_schema.sql - tạo cấu trúc CSDL toàn hệ thống
-- 122 bảng, 270 khóa ngoại, 270 chỉ mục khóa ngoại, 1 schema smarthms
-- Yêu cầu: PostgreSQL 17 trở lên (gen_random_uuid có sẵn trong lõi)
-- Chạy:  psql -U smarthms -d smarthms -v ON_ERROR_STOP=1 -f SmartHMS_schema.sql
-- Thứ tự bảng đã sắp theo khóa ngoại: bảng được tham chiếu tạo trước.
-- =====================================================================

-- [Flyway wrapper] removed outer BEGIN;
CREATE SCHEMA IF NOT EXISTS smarthms;
SET search_path TO smarthms, public;

-- ---------------------------------------------------------------------
-- Module HR - Quản lý nhân sự
-- ---------------------------------------------------------------------

CREATE TABLE "tblKhoaPhong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maKhoa" varchar(20) NOT NULL UNIQUE,
  "tenKhoa" varchar(200) NOT NULL,
  "loaiKhoa" varchar(30) NOT NULL,
  "dangHoatDong" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblKhoaPhong_loaiKhoa" CHECK ("loaiKhoa" IN ('LAM_SANG', 'CAN_LAM_SANG', 'HANH_CHINH'))
);
COMMENT ON TABLE "tblKhoaPhong" IS 'Khoa, phòng của bệnh viện; danh mục dùng chung toàn hệ thống.';

CREATE TABLE "tblViTriViecLam" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maViTri" varchar(20) NOT NULL UNIQUE,
  "tenViTri" varchar(200) NOT NULL,
  "canGiayPhep" boolean NOT NULL,
  "vaiTroMacDinh" varchar(50),
  "dangDung" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
COMMENT ON TABLE "tblViTriViecLam" IS 'Chức danh, vị trí việc làm và yêu cầu giấy phép.';

CREATE TABLE "tblNhanVien" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maNhanVien" varchar(20) NOT NULL UNIQUE,
  "hoTen" varchar(200) NOT NULL,
  "ngaySinh" date NOT NULL,
  "gioiTinh" varchar(30) NOT NULL,
  "soCanCuoc" varchar(12) NOT NULL UNIQUE,
  "email" varchar(200) UNIQUE,
  "soDienThoai" varchar(15),
  "diaChi" varchar(300),
  "ngayVaoLam" date,
  "tblKhoaPhongId" uuid REFERENCES "tblKhoaPhong"("id"),
  "tblViTriViecLamId" uuid REFERENCES "tblViTriViecLam"("id"),
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblNhanVien_gioiTinh" CHECK ("gioiTinh" IN ('NAM', 'NU')),
  CONSTRAINT "ck_tblNhanVien_trangThai" CHECK ("trangThai" IN ('CHO_NHAN_VIEC', 'DANG_LAM_VIEC', 'TAM_DINH_CHI', 'DA_NGHI_VIEC'))
);
CREATE INDEX "ix_tblNhanVien_tblKhoaPhongId" ON "tblNhanVien"("tblKhoaPhongId");
CREATE INDEX "ix_tblNhanVien_tblViTriViecLamId" ON "tblNhanVien"("tblViTriViecLamId");
COMMENT ON TABLE "tblNhanVien" IS 'Hồ sơ một nhân viên bệnh viện.';

CREATE TABLE "tblQuyetDinhNhanSu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soQuyetDinh" varchar(30) NOT NULL UNIQUE,
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "loaiQuyetDinh" varchar(30) NOT NULL,
  "ngayHieuLuc" date NOT NULL,
  "lyDo" text NOT NULL,
  "khoaMoiId" uuid REFERENCES "tblKhoaPhong"("id"),
  "viTriMoiId" uuid REFERENCES "tblViTriViecLam"("id"),
  "trangThai" varchar(30) NOT NULL,
  "nguoiSoanId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "lyDoThuHoi" text,
  "daApDung" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblQuyetDinhNhanSu_loaiQuyetDinh" CHECK ("loaiQuyetDinh" IN ('TIEP_NHAN', 'DINH_CHI', 'CHO_TRO_LAI', 'NGHI_VIEC', 'DIEU_CHUYEN')),
  CONSTRAINT "ck_tblQuyetDinhNhanSu_trangThai" CHECK ("trangThai" IN ('DU_THAO', 'DA_DUYET', 'DA_AP_DUNG', 'DA_THU_HOI'))
);
CREATE INDEX "ix_tblQuyetDinhNhanSu_tblNhanVienId" ON "tblQuyetDinhNhanSu"("tblNhanVienId");
CREATE INDEX "ix_tblQuyetDinhNhanSu_khoaMoiId" ON "tblQuyetDinhNhanSu"("khoaMoiId");
CREATE INDEX "ix_tblQuyetDinhNhanSu_viTriMoiId" ON "tblQuyetDinhNhanSu"("viTriMoiId");
CREATE INDEX "ix_tblQuyetDinhNhanSu_nguoiSoanId" ON "tblQuyetDinhNhanSu"("nguoiSoanId");
CREATE INDEX "ix_tblQuyetDinhNhanSu_nguoiDuyetId" ON "tblQuyetDinhNhanSu"("nguoiDuyetId");
COMMENT ON TABLE "tblQuyetDinhNhanSu" IS 'Quyết định tiếp nhận, đình chỉ, cho trở lại, nghỉ việc, điều chuyển.';

CREATE TABLE "tblQuaTrinhCongTac" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "tblViTriViecLamId" uuid NOT NULL REFERENCES "tblViTriViecLam"("id"),
  "tuNgay" date NOT NULL,
  "denNgay" date,
  "tblQuyetDinhNhanSuId" uuid REFERENCES "tblQuyetDinhNhanSu"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblQuaTrinhCongTac_tblNhanVienId" ON "tblQuaTrinhCongTac"("tblNhanVienId");
CREATE INDEX "ix_tblQuaTrinhCongTac_tblKhoaPhongId" ON "tblQuaTrinhCongTac"("tblKhoaPhongId");
CREATE INDEX "ix_tblQuaTrinhCongTac_tblViTriViecLamId" ON "tblQuaTrinhCongTac"("tblViTriViecLamId");
CREATE INDEX "ix_tblQuaTrinhCongTac_tblQuyetDinhNhanSuId" ON "tblQuaTrinhCongTac"("tblQuyetDinhNhanSuId");
COMMENT ON TABLE "tblQuaTrinhCongTac" IS 'Một giai đoạn nhân viên làm ở một khoa, một vị trí (lớp trung gian Nhân viên – Khoa phòng).';

CREATE TABLE "tblGiayPhepHanhNghe" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soGiayPhep" varchar(30) NOT NULL UNIQUE,
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "phamViHanhNghe" varchar(300) NOT NULL,
  "noiCap" varchar(200),
  "ngayCap" date NOT NULL,
  "ngayHetHan" date,
  "trangThaiXacMinh" varchar(30) NOT NULL,
  "lyDoThuHoi" text,
  "fileScan" varchar(500),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGiayPhepHanhNghe_trangThaiXacMinh" CHECK ("trangThaiXacMinh" IN ('CHO_XAC_MINH', 'DA_XAC_MINH', 'THU_HOI'))
);
CREATE INDEX "ix_tblGiayPhepHanhNghe_tblNhanVienId" ON "tblGiayPhepHanhNghe"("tblNhanVienId");
COMMENT ON TABLE "tblGiayPhepHanhNghe" IS 'Giấy phép hành nghề của bác sĩ, điều dưỡng, dược sĩ.';

CREATE TABLE "tblThongBao" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblGiayPhepHanhNgheId" uuid NOT NULL REFERENCES "tblGiayPhepHanhNghe"("id"),
  "mocNgay" integer NOT NULL,
  "nguoiNhanId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "thoiGianGui" timestamptz NOT NULL,
  "daDoc" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblThongBao_tblGiayPhepHanhNgheId" ON "tblThongBao"("tblGiayPhepHanhNgheId");
CREATE INDEX "ix_tblThongBao_nguoiNhanId" ON "tblThongBao"("nguoiNhanId");
COMMENT ON TABLE "tblThongBao" IS 'Thông báo nhắc giấy phép sắp hết hạn.';

CREATE TABLE "tblLichSuTrangThai" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "tblQuyetDinhNhanSuId" uuid REFERENCES "tblQuyetDinhNhanSu"("id"),
  "trangThaiCu" varchar(30) NOT NULL,
  "trangThaiMoi" varchar(30) NOT NULL,
  "thoiDiem" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblLichSuTrangThai_tblNhanVienId" ON "tblLichSuTrangThai"("tblNhanVienId");
CREATE INDEX "ix_tblLichSuTrangThai_tblQuyetDinhNhanSuId" ON "tblLichSuTrangThai"("tblQuyetDinhNhanSuId");
COMMENT ON TABLE "tblLichSuTrangThai" IS 'Một lần đổi trạng thái nhân viên.';

CREATE TABLE "tblSuKienNhanSu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "tblQuyetDinhNhanSuId" uuid REFERENCES "tblQuyetDinhNhanSu"("id"),
  "loaiSuKien" varchar(30) NOT NULL,
  "ngayHieuLuc" date NOT NULL,
  "noiDung" jsonb,
  "trangThaiGui" varchar(30) NOT NULL,
  "soLanThu" integer NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblSuKienNhanSu_loaiSuKien" CHECK ("loaiSuKien" IN ('TIEP_NHAN', 'DINH_CHI', 'CHO_TRO_LAI', 'NGHI_VIEC', 'DIEU_CHUYEN')),
  CONSTRAINT "ck_tblSuKienNhanSu_trangThaiGui" CHECK ("trangThaiGui" IN ('CHO_GUI', 'DA_GUI', 'LOI'))
);
CREATE INDEX "ix_tblSuKienNhanSu_tblNhanVienId" ON "tblSuKienNhanSu"("tblNhanVienId");
CREATE INDEX "ix_tblSuKienNhanSu_tblQuyetDinhNhanSuId" ON "tblSuKienNhanSu"("tblQuyetDinhNhanSuId");
COMMENT ON TABLE "tblSuKienNhanSu" IS 'Sự kiện thay đổi nhân sự gửi SCH và SYS.';

CREATE TABLE "tblHopDongLaoDong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soHopDong" varchar(30) NOT NULL UNIQUE,
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "loaiHopDong" varchar(30) NOT NULL,
  "ngayKy" date NOT NULL,
  "tuNgay" date NOT NULL,
  "denNgay" date,
  "trangThai" varchar(30) NOT NULL,
  "lyDoChamDut" text,
  "hopDongGocId" uuid REFERENCES "tblHopDongLaoDong"("id"),
  "fileScan" varchar(500),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblHopDongLaoDong_loaiHopDong" CHECK ("loaiHopDong" IN ('XAC_DINH_THOI_HAN', 'KHONG_XAC_DINH_THOI_HAN')),
  CONSTRAINT "ck_tblHopDongLaoDong_trangThai" CHECK ("trangThai" IN ('HIEU_LUC', 'HET_HAN', 'CHAM_DUT'))
);
CREATE INDEX "ix_tblHopDongLaoDong_tblNhanVienId" ON "tblHopDongLaoDong"("tblNhanVienId");
CREATE INDEX "ix_tblHopDongLaoDong_hopDongGocId" ON "tblHopDongLaoDong"("hopDongGocId");
COMMENT ON TABLE "tblHopDongLaoDong" IS 'Hợp đồng lao động của nhân viên; gia hạn là thêm phụ lục, chấm dứt ghi lý do.';

CREATE TABLE "tblDaoTaoLienTuc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "tenKhoaHoc" varchar(300) NOT NULL,
  "donViToChuc" varchar(200),
  "tuNgay" date NOT NULL,
  "denNgay" date,
  "soTiet" integer NOT NULL,
  "soChungChi" varchar(50),
  "fileScan" varchar(500),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblDaoTaoLienTuc_tblNhanVienId" ON "tblDaoTaoLienTuc"("tblNhanVienId");
COMMENT ON TABLE "tblDaoTaoLienTuc" IS 'Một khóa đào tạo liên tục của nhân viên y tế.';

CREATE TABLE "tblKhenThuongKyLuat" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "loai" varchar(30) NOT NULL,
  "hinhThuc" varchar(100) NOT NULL,
  "soQuyetDinh" varchar(30) NOT NULL,
  "ngayQuyetDinh" date NOT NULL,
  "lyDo" text NOT NULL,
  "nguoiKyId" uuid REFERENCES "tblNhanVien"("id"),
  "fileScan" varchar(500),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblKhenThuongKyLuat_loai" CHECK ("loai" IN ('KHEN_THUONG', 'KY_LUAT'))
);
CREATE INDEX "ix_tblKhenThuongKyLuat_tblNhanVienId" ON "tblKhenThuongKyLuat"("tblNhanVienId");
CREATE INDEX "ix_tblKhenThuongKyLuat_nguoiKyId" ON "tblKhenThuongKyLuat"("nguoiKyId");
COMMENT ON TABLE "tblKhenThuongKyLuat" IS 'Quyết định khen thưởng hoặc kỷ luật đã được Ban Giám đốc ký.';

-- ---------------------------------------------------------------------
-- Module PAT - Quản lý người bệnh
-- ---------------------------------------------------------------------

CREATE TABLE "tblNguoiBenh" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maNguoiBenh" varchar(20) NOT NULL UNIQUE,
  "hoTen" varchar(200) NOT NULL,
  "ngaySinh" date NOT NULL,
  "gioiTinh" varchar(30) NOT NULL,
  "soDinhDanh" varchar(12) UNIQUE,
  "diaChi" varchar(300) NOT NULL,
  "soDienThoai" varchar(15) NOT NULL,
  "ngheNghiep" varchar(100),
  "danToc" varchar(50),
  "trangThai" varchar(30) NOT NULL,
  "hoSoGiuLaiId" uuid REFERENCES "tblNguoiBenh"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblNguoiBenh_gioiTinh" CHECK ("gioiTinh" IN ('NAM', 'NU')),
  CONSTRAINT "ck_tblNguoiBenh_trangThai" CHECK ("trangThai" IN ('HOAT_DONG', 'DA_GOP', 'DA_TU_VONG'))
);
CREATE INDEX "ix_tblNguoiBenh_hoSoGiuLaiId" ON "tblNguoiBenh"("hoSoGiuLaiId");
COMMENT ON TABLE "tblNguoiBenh" IS 'Hồ sơ gốc của một người bệnh; mã dùng chung cho cả hệ thống.';

CREATE TABLE "tblTheBHYT" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maThe" varchar(15) NOT NULL,
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "noiDangKyBanDau" varchar(10) NOT NULL,
  "mucHuong" integer NOT NULL,
  "tuNgay" date NOT NULL,
  "denNgay" date,
  "trangThai" varchar(30) NOT NULL,
  "ketQuaTraCuu" varchar(30),
  "thoiGianTraCuu" timestamptz,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblTheBHYT_trangThai" CHECK ("trangThai" IN ('DANG_DUNG', 'HET_HAN', 'DA_THAY')),
  CONSTRAINT "ck_tblTheBHYT_ketQuaTraCuu" CHECK ("ketQuaTraCuu" IN ('HOP_LE', 'LECH_THONG_TIN', 'HET_HAN', 'KHONG_TRA_DUOC'))
);
CREATE INDEX "ix_tblTheBHYT_tblNguoiBenhId" ON "tblTheBHYT"("tblNguoiBenhId");
COMMENT ON TABLE "tblTheBHYT" IS 'Một thẻ BHYT của người bệnh; thẻ cũ giữ trong lịch sử.';

CREATE TABLE "tblTienSu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "loaiTienSu" varchar(30) NOT NULL,
  "noiDung" text NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiGhiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "thoiGianGhi" timestamptz NOT NULL,
  "lyDoNgung" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblTienSu_loaiTienSu" CHECK ("loaiTienSu" IN ('BAN_THAN', 'GIA_DINH')),
  CONSTRAINT "ck_tblTienSu_trangThai" CHECK ("trangThai" IN ('DANG_GHI_NHAN', 'NGUNG_GHI_NHAN'))
);
CREATE INDEX "ix_tblTienSu_tblNguoiBenhId" ON "tblTienSu"("tblNguoiBenhId");
CREATE INDEX "ix_tblTienSu_nguoiGhiId" ON "tblTienSu"("nguoiGhiId");
COMMENT ON TABLE "tblTienSu" IS 'Tiền sử bệnh bản thân, gia đình.';

CREATE TABLE "tblDiUng" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "tacNhan" varchar(200) NOT NULL,
  "loaiTacNhan" varchar(30) NOT NULL,
  "maHoatChat" varchar(20),
  "mucDo" varchar(30) NOT NULL,
  "bieuHien" text,
  "trangThai" varchar(30) NOT NULL,
  "nguoiGhiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "lyDoNgung" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDiUng_loaiTacNhan" CHECK ("loaiTacNhan" IN ('THUOC', 'THUC_AN', 'KHAC')),
  CONSTRAINT "ck_tblDiUng_mucDo" CHECK ("mucDo" IN ('NHE', 'TRUNG_BINH', 'NANG', 'PHAN_VE')),
  CONSTRAINT "ck_tblDiUng_trangThai" CHECK ("trangThai" IN ('DANG_GHI_NHAN', 'NGUNG_GHI_NHAN'))
);
CREATE INDEX "ix_tblDiUng_tblNguoiBenhId" ON "tblDiUng"("tblNguoiBenhId");
CREATE INDEX "ix_tblDiUng_nguoiGhiId" ON "tblDiUng"("nguoiGhiId");
COMMENT ON TABLE "tblDiUng" IS 'Một dị ứng của người bệnh; EMR, PHA đọc chung.';

CREATE TABLE "tblNguoiDaiDien" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "hoTen" varchar(200) NOT NULL,
  "quanHe" varchar(50) NOT NULL,
  "soDinhDanh" varchar(12) NOT NULL,
  "soDienThoai" varchar(15) NOT NULL,
  "phamViThayMat" varchar(200) NOT NULL,
  "tuNgay" date NOT NULL,
  "denNgay" date,
  "cachXacThuc" varchar(30) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblNguoiDaiDien_cachXacThuc" CHECK ("cachXacThuc" IN ('GIAY_UY_QUYEN', 'QUAN_HE_GIA_DINH', 'GIAM_HO')),
  CONSTRAINT "ck_tblNguoiDaiDien_trangThai" CHECK ("trangThai" IN ('HIEU_LUC', 'DA_NGUNG'))
);
CREATE INDEX "ix_tblNguoiDaiDien_tblNguoiBenhId" ON "tblNguoiDaiDien"("tblNguoiBenhId");
COMMENT ON TABLE "tblNguoiDaiDien" IS 'Người nhà, người được ủy quyền thay mặt người bệnh.';

CREATE TABLE "tblGiayTo" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "loaiGiayTo" varchar(30) NOT NULL,
  "noiCap" varchar(200),
  "ngayGiayTo" date,
  "fileScan" varchar(500) NOT NULL,
  "noiDungOCR" jsonb,
  "daXacNhan" boolean NOT NULL,
  "nguoiTaiLenId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "thoiGianTaiLen" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGiayTo_loaiGiayTo" CHECK ("loaiGiayTo" IN ('CAN_CUOC', 'THE_BHYT', 'GIAY_CHUYEN_TUYEN', 'KET_QUA_NOI_KHAC', 'KHAC'))
);
CREATE INDEX "ix_tblGiayTo_tblNguoiBenhId" ON "tblGiayTo"("tblNguoiBenhId");
CREATE INDEX "ix_tblGiayTo_nguoiTaiLenId" ON "tblGiayTo"("nguoiTaiLenId");
COMMENT ON TABLE "tblGiayTo" IS 'Bản số giấy tờ: căn cước, thẻ, giấy chuyển tuyến, kết quả nơi khác.';

CREATE TABLE "tblYeuCauGopHoSo" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "hoSoGiuLaiId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "hoSoBiGopId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "lyDo" text NOT NULL,
  "nguoiDeNghiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "lyDoTuChoi" text,
  "thoiGianGop" timestamptz,
  "dauVetDuLieu" jsonb,
  "lyDoTach" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblYeuCauGopHoSo_trangThai" CHECK ("trangThai" IN ('CHO_DUYET', 'DA_GOP', 'TU_CHOI', 'DA_TACH'))
);
CREATE INDEX "ix_tblYeuCauGopHoSo_hoSoGiuLaiId" ON "tblYeuCauGopHoSo"("hoSoGiuLaiId");
CREATE INDEX "ix_tblYeuCauGopHoSo_hoSoBiGopId" ON "tblYeuCauGopHoSo"("hoSoBiGopId");
CREATE INDEX "ix_tblYeuCauGopHoSo_nguoiDeNghiId" ON "tblYeuCauGopHoSo"("nguoiDeNghiId");
CREATE INDEX "ix_tblYeuCauGopHoSo_nguoiDuyetId" ON "tblYeuCauGopHoSo"("nguoiDuyetId");
COMMENT ON TABLE "tblYeuCauGopHoSo" IS 'Đề nghị gộp hai hồ sơ trùng và dấu vết gộp, tách.';

CREATE TABLE "tblLichSuThayDoi" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "truong" varchar(100) NOT NULL,
  "giaTriCu" text,
  "giaTriMoi" text,
  "nguoiSuaId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "noiSua" varchar(100),
  "thoiGian" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblLichSuThayDoi_tblNguoiBenhId" ON "tblLichSuThayDoi"("tblNguoiBenhId");
CREATE INDEX "ix_tblLichSuThayDoi_nguoiSuaId" ON "tblLichSuThayDoi"("nguoiSuaId");
COMMENT ON TABLE "tblLichSuThayDoi" IS 'Một lần sửa thông tin người bệnh.';

CREATE TABLE "tblLanInPhieu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "loaiPhieu" varchar(30) NOT NULL,
  "lyDoIn" varchar(300),
  "nguoiInId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "thoiGian" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblLanInPhieu_loaiPhieu" CHECK ("loaiPhieu" IN ('PHIEU_NGUOI_BENH', 'VONG_TAY'))
);
CREATE INDEX "ix_tblLanInPhieu_tblNguoiBenhId" ON "tblLanInPhieu"("tblNguoiBenhId");
CREATE INDEX "ix_tblLanInPhieu_nguoiInId" ON "tblLanInPhieu"("nguoiInId");
COMMENT ON TABLE "tblLanInPhieu" IS 'Một lần in lại phiếu người bệnh hoặc vòng tay nhận dạng.';

-- ---------------------------------------------------------------------
-- Module PHA - Quản lý dược
-- ---------------------------------------------------------------------

CREATE TABLE "tblThuoc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maThuoc" varchar(20) NOT NULL UNIQUE,
  "hoatChat" varchar(200) NOT NULL,
  "maHoatChat" varchar(20),
  "tenThuongMai" varchar(200) NOT NULL,
  "hamLuong" varchar(50) NOT NULL,
  "donViTinh" varchar(30) NOT NULL,
  "duongDung" varchar(50) NOT NULL,
  "nhomKiemSoat" varchar(30) NOT NULL,
  "nhinGiongDocGiong" boolean NOT NULL,
  "mucTonToiThieu" integer NOT NULL,
  "dangDung" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblThuoc_nhomKiemSoat" CHECK ("nhomKiemSoat" IN ('THONG_THUONG', 'GAY_NGHIEN', 'HUONG_THAN', 'TIEN_CHAT'))
);
COMMENT ON TABLE "tblThuoc" IS 'Thuốc trong danh mục bệnh viện; dùng chung cho EMR, BIL.';

CREATE TABLE "tblGiaThuoc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblThuocId" uuid NOT NULL REFERENCES "tblThuoc"("id"),
  "giaBan" numeric(14,2) NOT NULL,
  "giaBHYT" numeric(14,2),
  "tuNgay" date NOT NULL,
  "soQuyetDinh" varchar(50),
  "nguoiCapNhatId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblGiaThuoc_tblThuocId" ON "tblGiaThuoc"("tblThuocId");
CREATE INDEX "ix_tblGiaThuoc_nguoiCapNhatId" ON "tblGiaThuoc"("nguoiCapNhatId");
COMMENT ON TABLE "tblGiaThuoc" IS 'Giá bán, giá BHYT của thuốc theo ngày hiệu lực.';

CREATE TABLE "tblPhieuNhap" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soPhieu" varchar(20) NOT NULL UNIQUE,
  "nhaCungCap" varchar(200) NOT NULL,
  "soHoaDon" varchar(50) NOT NULL,
  "ngayNhap" date NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiNhapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblPhieuNhap_trangThai" CHECK ("trangThai" IN ('DANG_NHAP', 'DA_KIEM_NHAP'))
);
CREATE INDEX "ix_tblPhieuNhap_nguoiNhapId" ON "tblPhieuNhap"("nguoiNhapId");
COMMENT ON TABLE "tblPhieuNhap" IS 'Phiếu nhập kho theo hóa đơn.';

CREATE TABLE "tblLoThuoc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblThuocId" uuid NOT NULL REFERENCES "tblThuoc"("id"),
  "tblPhieuNhapId" uuid REFERENCES "tblPhieuNhap"("id"),
  "soLo" varchar(50) NOT NULL,
  "hanDung" date NOT NULL,
  "soLuongNhap" integer NOT NULL,
  "soLuongTon" integer NOT NULL,
  "donGiaNhap" numeric(14,2) NOT NULL,
  "khuChoHuy" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblLoThuoc_tblThuocId" ON "tblLoThuoc"("tblThuocId");
CREATE INDEX "ix_tblLoThuoc_tblPhieuNhapId" ON "tblLoThuoc"("tblPhieuNhapId");
COMMENT ON TABLE "tblLoThuoc" IS 'Một lô thuốc trong kho.';

-- ---------------------------------------------------------------------
-- Module EMR - Khám bệnh và bệnh án điện tử
-- ---------------------------------------------------------------------

CREATE TABLE "tblLuotKham" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maLuotKham" varchar(20) NOT NULL UNIQUE,
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "bacSiPhuTrachId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "luotKhamGocId" uuid REFERENCES "tblLuotKham"("id"),
  "loaiLuotKham" varchar(30) NOT NULL,
  "lyDoDenKham" text,
  "thoiGianVao" timestamptz NOT NULL,
  "thoiGianKetThuc" timestamptz,
  "trangThai" varchar(30) NOT NULL,
  "ketLuan" text,
  "henTaiKham" date,
  "lyDoHuy" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblLuotKham_loaiLuotKham" CHECK ("loaiLuotKham" IN ('NGOAI_TRU', 'NOI_TRU')),
  CONSTRAINT "ck_tblLuotKham_trangThai" CHECK ("trangThai" IN ('CHO_KHAM', 'DANG_KHAM', 'CHO_CLS', 'DA_CHAN_DOAN', 'HOAN_THANH', 'DANG_DIEU_TRI', 'DA_RA_VIEN', 'VANG', 'DA_HUY'))
);
CREATE INDEX "ix_tblLuotKham_tblNguoiBenhId" ON "tblLuotKham"("tblNguoiBenhId");
CREATE INDEX "ix_tblLuotKham_tblKhoaPhongId" ON "tblLuotKham"("tblKhoaPhongId");
CREATE INDEX "ix_tblLuotKham_bacSiPhuTrachId" ON "tblLuotKham"("bacSiPhuTrachId");
CREATE INDEX "ix_tblLuotKham_luotKhamGocId" ON "tblLuotKham"("luotKhamGocId");
COMMENT ON TABLE "tblLuotKham" IS 'Một lần người bệnh đến khám hoặc một đợt nằm viện.';

CREATE TABLE "tblDonThuoc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maDon" varchar(20) NOT NULL UNIQUE,
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "trangThai" varchar(30) NOT NULL,
  "thoiGianPhatHanh" timestamptz,
  "nguoiKyId" uuid REFERENCES "tblNhanVien"("id"),
  "lyDoHuy" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDonThuoc_trangThai" CHECK ("trangThai" IN ('NHAP', 'DA_PHAT_HANH', 'DA_CAP_PHAT', 'DA_HUY'))
);
CREATE INDEX "ix_tblDonThuoc_tblLuotKhamId" ON "tblDonThuoc"("tblLuotKhamId");
CREATE INDEX "ix_tblDonThuoc_nguoiKyId" ON "tblDonThuoc"("nguoiKyId");
COMMENT ON TABLE "tblDonThuoc" IS 'Đơn thuốc ngoại trú của một lượt khám.';

-- ---------------------------------------------------------------------
-- Module PHA - Quản lý dược
-- ---------------------------------------------------------------------

CREATE TABLE "tblDuyetDon" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblDonThuocId" uuid NOT NULL REFERENCES "tblDonThuoc"("id"),
  "ketQua" varchar(30) NOT NULL,
  "lyDoTra" text,
  "nguoiDuyetId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "thoiGian" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDuyetDon_ketQua" CHECK ("ketQua" IN ('DA_DUYET', 'TRA_DON'))
);
CREATE INDEX "ix_tblDuyetDon_tblDonThuocId" ON "tblDuyetDon"("tblDonThuocId");
CREATE INDEX "ix_tblDuyetDon_nguoiDuyetId" ON "tblDuyetDon"("nguoiDuyetId");
COMMENT ON TABLE "tblDuyetDon" IS 'Một lần dược sĩ duyệt hoặc trả đơn thuốc.';

CREATE TABLE "tblPhieuLinh" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soPhieu" varchar(20) NOT NULL UNIQUE,
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "ngay" date NOT NULL,
  "buoi" varchar(30) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiLapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblPhieuLinh_buoi" CHECK ("buoi" IN ('SANG', 'CHIEU', 'TOI')),
  CONSTRAINT "ck_tblPhieuLinh_trangThai" CHECK ("trangThai" IN ('DU_THAO', 'CHO_DUYET', 'DA_CAP', 'DA_NHAN'))
);
CREATE INDEX "ix_tblPhieuLinh_tblKhoaPhongId" ON "tblPhieuLinh"("tblKhoaPhongId");
CREATE INDEX "ix_tblPhieuLinh_nguoiLapId" ON "tblPhieuLinh"("nguoiLapId");
CREATE INDEX "ix_tblPhieuLinh_nguoiDuyetId" ON "tblPhieuLinh"("nguoiDuyetId");
COMMENT ON TABLE "tblPhieuLinh" IS 'Phiếu lĩnh thuốc nội trú của khoa.';

CREATE TABLE "tblPhieuCapPhat" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "loaiCap" varchar(30) NOT NULL,
  "tblDonThuocId" uuid REFERENCES "tblDonThuoc"("id"),
  "tblPhieuLinhId" uuid REFERENCES "tblPhieuLinh"("id"),
  "nguoiCapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiXacNhanThuHaiId" uuid REFERENCES "tblNhanVien"("id"),
  "thoiGianGiao" timestamptz,
  "nguoiNhan" varchar(200),
  "dieuDuongNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "daLienThong" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblPhieuCapPhat_loaiCap" CHECK ("loaiCap" IN ('NGOAI_TRU', 'NOI_TRU'))
);
CREATE INDEX "ix_tblPhieuCapPhat_tblDonThuocId" ON "tblPhieuCapPhat"("tblDonThuocId");
CREATE INDEX "ix_tblPhieuCapPhat_tblPhieuLinhId" ON "tblPhieuCapPhat"("tblPhieuLinhId");
CREATE INDEX "ix_tblPhieuCapPhat_nguoiCapId" ON "tblPhieuCapPhat"("nguoiCapId");
CREATE INDEX "ix_tblPhieuCapPhat_nguoiXacNhanThuHaiId" ON "tblPhieuCapPhat"("nguoiXacNhanThuHaiId");
CREATE INDEX "ix_tblPhieuCapPhat_dieuDuongNhanId" ON "tblPhieuCapPhat"("dieuDuongNhanId");
COMMENT ON TABLE "tblPhieuCapPhat" IS 'Một lần cấp thuốc ngoại trú hoặc nội trú.';

CREATE TABLE "tblDongCapPhat" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblPhieuCapPhatId" uuid NOT NULL REFERENCES "tblPhieuCapPhat"("id"),
  "tblLoThuocId" uuid NOT NULL REFERENCES "tblLoThuoc"("id"),
  "soLuong" integer NOT NULL,
  "daQuetMa" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblDongCapPhat_tblPhieuCapPhatId" ON "tblDongCapPhat"("tblPhieuCapPhatId");
CREATE INDEX "ix_tblDongCapPhat_tblLoThuocId" ON "tblDongCapPhat"("tblLoThuocId");
COMMENT ON TABLE "tblDongCapPhat" IS 'Số lượng cấp từ một lô (lớp trung gian Phiếu cấp phát – Lô thuốc).';

-- ---------------------------------------------------------------------
-- Module EMR - Khám bệnh và bệnh án điện tử
-- ---------------------------------------------------------------------

CREATE TABLE "tblYLenh" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "loaiYLenh" varchar(30) NOT NULL,
  "tblThuocId" uuid REFERENCES "tblThuoc"("id"),
  "noiDung" text NOT NULL,
  "tanSuat" varchar(100),
  "dienBien" text,
  "trangThai" varchar(30) NOT NULL,
  "thoiGianKy" timestamptz,
  "bacSiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "lyDoNgung" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblYLenh_loaiYLenh" CHECK ("loaiYLenh" IN ('THUOC', 'CHAM_SOC', 'THEO_DOI')),
  CONSTRAINT "ck_tblYLenh_trangThai" CHECK ("trangThai" IN ('NHAP', 'DA_KY', 'DA_NGUNG'))
);
CREATE INDEX "ix_tblYLenh_tblLuotKhamId" ON "tblYLenh"("tblLuotKhamId");
CREATE INDEX "ix_tblYLenh_tblThuocId" ON "tblYLenh"("tblThuocId");
CREATE INDEX "ix_tblYLenh_bacSiId" ON "tblYLenh"("bacSiId");
COMMENT ON TABLE "tblYLenh" IS 'Y lệnh thuốc, chăm sóc, theo dõi của bác sĩ điều trị nội trú.';

-- ---------------------------------------------------------------------
-- Module PHA - Quản lý dược
-- ---------------------------------------------------------------------

CREATE TABLE "tblDongPhieuLinh" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblPhieuLinhId" uuid NOT NULL REFERENCES "tblPhieuLinh"("id"),
  "tblYLenhId" uuid NOT NULL REFERENCES "tblYLenh"("id"),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "tblThuocId" uuid NOT NULL REFERENCES "tblThuoc"("id"),
  "soLuong" integer NOT NULL,
  "soLuongDuyet" integer,
  "lyDoSua" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblDongPhieuLinh_tblPhieuLinhId" ON "tblDongPhieuLinh"("tblPhieuLinhId");
CREATE INDEX "ix_tblDongPhieuLinh_tblYLenhId" ON "tblDongPhieuLinh"("tblYLenhId");
CREATE INDEX "ix_tblDongPhieuLinh_tblNguoiBenhId" ON "tblDongPhieuLinh"("tblNguoiBenhId");
CREATE INDEX "ix_tblDongPhieuLinh_tblThuocId" ON "tblDongPhieuLinh"("tblThuocId");
COMMENT ON TABLE "tblDongPhieuLinh" IS 'Thuốc lĩnh cho một người bệnh theo một y lệnh.';

CREATE TABLE "tblPhieuTra" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soPhieu" varchar(20) NOT NULL UNIQUE,
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "lyDoTra" text NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiLapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblPhieuTra_trangThai" CHECK ("trangThai" IN ('CHO_NHAN', 'DA_NHAN'))
);
CREATE INDEX "ix_tblPhieuTra_tblNguoiBenhId" ON "tblPhieuTra"("tblNguoiBenhId");
CREATE INDEX "ix_tblPhieuTra_tblKhoaPhongId" ON "tblPhieuTra"("tblKhoaPhongId");
CREATE INDEX "ix_tblPhieuTra_nguoiLapId" ON "tblPhieuTra"("nguoiLapId");
CREATE INDEX "ix_tblPhieuTra_nguoiNhanId" ON "tblPhieuTra"("nguoiNhanId");
COMMENT ON TABLE "tblPhieuTra" IS 'Phiếu trả thuốc thừa về kho.';

CREATE TABLE "tblDongPhieuTra" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblPhieuTraId" uuid NOT NULL REFERENCES "tblPhieuTra"("id"),
  "tblLoThuocId" uuid NOT NULL REFERENCES "tblLoThuoc"("id"),
  "soLuong" integer NOT NULL,
  "ketQuaKiem" varchar(30),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDongPhieuTra_ketQuaKiem" CHECK ("ketQuaKiem" IN ('DAT', 'KHONG_DAT'))
);
CREATE INDEX "ix_tblDongPhieuTra_tblPhieuTraId" ON "tblDongPhieuTra"("tblPhieuTraId");
CREATE INDEX "ix_tblDongPhieuTra_tblLoThuocId" ON "tblDongPhieuTra"("tblLoThuocId");
COMMENT ON TABLE "tblDongPhieuTra" IS 'Một thuốc trả lại từ một lô.';

CREATE TABLE "tblKiemKe" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "ky" varchar(20) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiKiemId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "thoiDiemChot" timestamptz,
  "fileBienBan" varchar(500),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblKiemKe_trangThai" CHECK ("trangThai" IN ('DANG_KIEM', 'DA_CHOT'))
);
CREATE INDEX "ix_tblKiemKe_nguoiKiemId" ON "tblKiemKe"("nguoiKiemId");
COMMENT ON TABLE "tblKiemKe" IS 'Một kỳ kiểm kê kho.';

CREATE TABLE "tblDieuChinhTon" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblKiemKeId" uuid REFERENCES "tblKiemKe"("id"),
  "tblLoThuocId" uuid NOT NULL REFERENCES "tblLoThuoc"("id"),
  "soLuongChenh" integer NOT NULL,
  "lyDo" text NOT NULL,
  "nguoiDeNghiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiXacNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDieuChinhTon_trangThai" CHECK ("trangThai" IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'TU_CHOI'))
);
CREATE INDEX "ix_tblDieuChinhTon_tblKiemKeId" ON "tblDieuChinhTon"("tblKiemKeId");
CREATE INDEX "ix_tblDieuChinhTon_tblLoThuocId" ON "tblDieuChinhTon"("tblLoThuocId");
CREATE INDEX "ix_tblDieuChinhTon_nguoiDeNghiId" ON "tblDieuChinhTon"("nguoiDeNghiId");
CREATE INDEX "ix_tblDieuChinhTon_nguoiXacNhanId" ON "tblDieuChinhTon"("nguoiXacNhanId");
COMMENT ON TABLE "tblDieuChinhTon" IS 'Đề nghị điều chỉnh tồn một lô theo biên bản.';

CREATE TABLE "tblDuTruThuoc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soPhieu" varchar(20) NOT NULL UNIQUE,
  "ky" varchar(20) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiLapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiTiepNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "thoiGianGui" timestamptz,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDuTruThuoc_trangThai" CHECK ("trangThai" IN ('DU_THAO', 'DA_GUI', 'DA_TIEP_NHAN'))
);
CREATE INDEX "ix_tblDuTruThuoc_nguoiLapId" ON "tblDuTruThuoc"("nguoiLapId");
CREATE INDEX "ix_tblDuTruThuoc_nguoiTiepNhanId" ON "tblDuTruThuoc"("nguoiTiepNhanId");
COMMENT ON TABLE "tblDuTruThuoc" IS 'Phiếu dự trù thuốc gửi Phòng Tài chính – Kế toán.';

CREATE TABLE "tblDongDuTru" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblDuTruThuocId" uuid NOT NULL REFERENCES "tblDuTruThuoc"("id"),
  "tblThuocId" uuid NOT NULL REFERENCES "tblThuoc"("id"),
  "tonHienTai" integer NOT NULL,
  "tieuThuBinhQuan" numeric(12,2),
  "soLuongDeNghi" integer NOT NULL,
  "ghiChu" varchar(300),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblDongDuTru_tblDuTruThuocId" ON "tblDongDuTru"("tblDuTruThuocId");
CREATE INDEX "ix_tblDongDuTru_tblThuocId" ON "tblDongDuTru"("tblThuocId");
COMMENT ON TABLE "tblDongDuTru" IS 'Một thuốc trong phiếu dự trù.';

CREATE TABLE "tblPhieuHuyThuoc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soPhieu" varchar(20) NOT NULL UNIQUE,
  "lyDoHuy" text NOT NULL,
  "hinhThucHuy" varchar(100) NOT NULL,
  "hoiDongHuy" varchar(500),
  "ngayHuy" date NOT NULL,
  "nguoiLapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiXacNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblPhieuHuyThuoc_trangThai" CHECK ("trangThai" IN ('DU_THAO', 'DA_XAC_NHAN'))
);
CREATE INDEX "ix_tblPhieuHuyThuoc_nguoiLapId" ON "tblPhieuHuyThuoc"("nguoiLapId");
CREATE INDEX "ix_tblPhieuHuyThuoc_nguoiXacNhanId" ON "tblPhieuHuyThuoc"("nguoiXacNhanId");
COMMENT ON TABLE "tblPhieuHuyThuoc" IS 'Phiếu hủy thuốc hết hạn, hỏng, trả lại không đạt.';

CREATE TABLE "tblDongPhieuHuy" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblPhieuHuyThuocId" uuid NOT NULL REFERENCES "tblPhieuHuyThuoc"("id"),
  "tblLoThuocId" uuid NOT NULL REFERENCES "tblLoThuoc"("id"),
  "soLuong" integer NOT NULL,
  "giaTri" numeric(14,2) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblDongPhieuHuy_tblPhieuHuyThuocId" ON "tblDongPhieuHuy"("tblPhieuHuyThuocId");
CREATE INDEX "ix_tblDongPhieuHuy_tblLoThuocId" ON "tblDongPhieuHuy"("tblLoThuocId");
COMMENT ON TABLE "tblDongPhieuHuy" IS 'Số lượng hủy của một lô.';

-- ---------------------------------------------------------------------
-- Module BIL - Viện phí và thanh toán
-- ---------------------------------------------------------------------

CREATE TABLE "tblDichVu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maDichVu" varchar(20) NOT NULL UNIQUE,
  "tenDichVu" varchar(300) NOT NULL,
  "nhomDichVu" varchar(30) NOT NULL,
  "thuocDanhMucBHYT" boolean NOT NULL,
  "dangDung" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDichVu_nhomDichVu" CHECK ("nhomDichVu" IN ('KHAM', 'XET_NGHIEM', 'CHAN_DOAN_HINH_ANH', 'THU_THUAT', 'PHAU_THUAT', 'GIUONG', 'KHAC'))
);
COMMENT ON TABLE "tblDichVu" IS 'Dịch vụ kỹ thuật, khám, giường trong bảng giá.';

CREATE TABLE "tblGiaDichVu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblDichVuId" uuid NOT NULL REFERENCES "tblDichVu"("id"),
  "giaThuPhi" numeric(14,2) NOT NULL,
  "giaBHYT" numeric(14,2),
  "tuNgay" date NOT NULL,
  "soVanBan" varchar(50),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblGiaDichVu_tblDichVuId" ON "tblGiaDichVu"("tblDichVuId");
COMMENT ON TABLE "tblGiaDichVu" IS 'Giá thu phí, giá BHYT của dịch vụ theo ngày hiệu lực.';

CREATE TABLE "tblHoSoVienPhi" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maHoSo" varchar(20) NOT NULL UNIQUE,
  "tblLuotKhamId" uuid NOT NULL UNIQUE REFERENCES "tblLuotKham"("id"),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "tblTheBHYTId" uuid REFERENCES "tblTheBHYT"("id"),
  "doiTuong" varchar(30) NOT NULL,
  "mucHuong" integer,
  "dungTuyen" boolean,
  "trangThai" varchar(30) NOT NULL,
  "thoiGianChot" timestamptz,
  "soTienConNo" numeric(14,2) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblHoSoVienPhi_doiTuong" CHECK ("doiTuong" IN ('BHYT', 'THU_PHI')),
  CONSTRAINT "ck_tblHoSoVienPhi_trangThai" CHECK ("trangThai" IN ('DANG_MO', 'DA_CHOT', 'DA_THANH_TOAN', 'CON_NO'))
);
CREATE INDEX "ix_tblHoSoVienPhi_tblLuotKhamId" ON "tblHoSoVienPhi"("tblLuotKhamId");
CREATE INDEX "ix_tblHoSoVienPhi_tblNguoiBenhId" ON "tblHoSoVienPhi"("tblNguoiBenhId");
CREATE INDEX "ix_tblHoSoVienPhi_tblTheBHYTId" ON "tblHoSoVienPhi"("tblTheBHYTId");
COMMENT ON TABLE "tblHoSoVienPhi" IS 'Hồ sơ chi phí của một lượt khám hoặc đợt nằm viện.';

CREATE TABLE "tblKhoanPhi" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblHoSoVienPhiId" uuid NOT NULL REFERENCES "tblHoSoVienPhi"("id"),
  "tblDichVuId" uuid REFERENCES "tblDichVu"("id"),
  "tblThuocId" uuid REFERENCES "tblThuoc"("id"),
  "nguon" varchar(30) NOT NULL,
  "maNguon" varchar(50),
  "soLuong" numeric(10,2) NOT NULL,
  "donGia" numeric(14,2) NOT NULL,
  "phanBHYT" numeric(14,2) NOT NULL,
  "phanNguoiBenh" numeric(14,2) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "lyDoThemTay" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblKhoanPhi_nguon" CHECK ("nguon" IN ('EMR', 'PHA', 'ADM', 'THU_NGAN')),
  CONSTRAINT "ck_tblKhoanPhi_trangThai" CHECK ("trangThai" IN ('CHUA_THU', 'DA_THU', 'DA_HUY', 'CHO_HOAN'))
);
CREATE INDEX "ix_tblKhoanPhi_tblHoSoVienPhiId" ON "tblKhoanPhi"("tblHoSoVienPhiId");
CREATE INDEX "ix_tblKhoanPhi_tblDichVuId" ON "tblKhoanPhi"("tblDichVuId");
CREATE INDEX "ix_tblKhoanPhi_tblThuocId" ON "tblKhoanPhi"("tblThuocId");
COMMENT ON TABLE "tblKhoanPhi" IS 'Một khoản phí: dịch vụ, thuốc, ngày giường, khoản thêm tay.';

CREATE TABLE "tblCaThuNgan" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "batDau" timestamptz NOT NULL,
  "ketThuc" timestamptz,
  "tienMatThucDem" numeric(14,2),
  "chenhLech" numeric(14,2),
  "lyDoChenh" text,
  "trangThai" varchar(30) NOT NULL,
  "nguoiXacNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblCaThuNgan_trangThai" CHECK ("trangThai" IN ('DANG_MO', 'DA_CHOT'))
);
CREATE INDEX "ix_tblCaThuNgan_tblNhanVienId" ON "tblCaThuNgan"("tblNhanVienId");
CREATE INDEX "ix_tblCaThuNgan_nguoiXacNhanId" ON "tblCaThuNgan"("nguoiXacNhanId");
COMMENT ON TABLE "tblCaThuNgan" IS 'Một ca làm việc của thu ngân.';

CREATE TABLE "tblGiaoDichNganHang" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maGiaoDich" varchar(50) NOT NULL UNIQUE,
  "soTien" numeric(14,2) NOT NULL,
  "thoiGian" timestamptz NOT NULL,
  "ngayDoiSoat" date,
  "ketQuaDoiSoat" varchar(30),
  "cachXuLy" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGiaoDichNganHang_ketQuaDoiSoat" CHECK ("ketQuaDoiSoat" IN ('KHOP', 'LECH', 'CHUA_GHEP', 'GHEP_TAY'))
);
COMMENT ON TABLE "tblGiaoDichNganHang" IS 'Một dòng sao kê ngân hàng dùng để đối soát.';

CREATE TABLE "tblGiaoDichThu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblHoSoVienPhiId" uuid NOT NULL REFERENCES "tblHoSoVienPhi"("id"),
  "tblCaThuNganId" uuid NOT NULL REFERENCES "tblCaThuNgan"("id"),
  "tblGiaoDichNganHangId" uuid REFERENCES "tblGiaoDichNganHang"("id"),
  "soTien" numeric(14,2) NOT NULL,
  "hinhThuc" varchar(30) NOT NULL,
  "maGiaoDich" varchar(50),
  "trangThai" varchar(30) NOT NULL,
  "thoiGian" timestamptz NOT NULL,
  "nguoiThuId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGiaoDichThu_hinhThuc" CHECK ("hinhThuc" IN ('TIEN_MAT', 'CHUYEN_KHOAN', 'QR', 'THE')),
  CONSTRAINT "ck_tblGiaoDichThu_trangThai" CHECK ("trangThai" IN ('CHO_XAC_NHAN', 'THANH_CONG', 'GHI_NHAN_TAM', 'DA_HUY'))
);
CREATE INDEX "ix_tblGiaoDichThu_tblHoSoVienPhiId" ON "tblGiaoDichThu"("tblHoSoVienPhiId");
CREATE INDEX "ix_tblGiaoDichThu_tblCaThuNganId" ON "tblGiaoDichThu"("tblCaThuNganId");
CREATE INDEX "ix_tblGiaoDichThu_tblGiaoDichNganHangId" ON "tblGiaoDichThu"("tblGiaoDichNganHangId");
CREATE INDEX "ix_tblGiaoDichThu_nguoiThuId" ON "tblGiaoDichThu"("nguoiThuId");
COMMENT ON TABLE "tblGiaoDichThu" IS 'Một lần thu tiền tại quầy: tiền mặt, chuyển khoản, quét mã.';

CREATE TABLE "tblTamUng" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblHoSoVienPhiId" uuid NOT NULL REFERENCES "tblHoSoVienPhi"("id"),
  "tblGiaoDichThuId" uuid NOT NULL REFERENCES "tblGiaoDichThu"("id"),
  "soTien" numeric(14,2) NOT NULL,
  "thoiGian" timestamptz NOT NULL,
  "nguoiThuId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblTamUng_tblHoSoVienPhiId" ON "tblTamUng"("tblHoSoVienPhiId");
CREATE INDEX "ix_tblTamUng_tblGiaoDichThuId" ON "tblTamUng"("tblGiaoDichThuId");
CREATE INDEX "ix_tblTamUng_nguoiThuId" ON "tblTamUng"("nguoiThuId");
COMMENT ON TABLE "tblTamUng" IS 'Một lần nộp tạm ứng nội trú.';

CREATE TABLE "tblBienLai" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soBienLai" varchar(20) NOT NULL UNIQUE,
  "tblGiaoDichThuId" uuid NOT NULL REFERENCES "tblGiaoDichThu"("id"),
  "loai" varchar(30) NOT NULL,
  "ngayPhatHanh" timestamptz NOT NULL,
  "chuKySo" text,
  "trangThai" varchar(30) NOT NULL,
  "soLanIn" integer NOT NULL,
  "lyDoHuy" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblBienLai_loai" CHECK ("loai" IN ('BIEN_LAI_THU', 'PHIEU_TAM_UNG', 'PHIEU_CHI')),
  CONSTRAINT "ck_tblBienLai_trangThai" CHECK ("trangThai" IN ('DA_PHAT_HANH', 'DA_HUY'))
);
CREATE INDEX "ix_tblBienLai_tblGiaoDichThuId" ON "tblBienLai"("tblGiaoDichThuId");
COMMENT ON TABLE "tblBienLai" IS 'Biên lai, bảng kê, phiếu chi điện tử.';

CREATE TABLE "tblYeuCauHoan" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblHoSoVienPhiId" uuid NOT NULL REFERENCES "tblHoSoVienPhi"("id"),
  "tblKhoanPhiId" uuid REFERENCES "tblKhoanPhi"("id"),
  "soTien" numeric(14,2) NOT NULL,
  "lyDo" text NOT NULL,
  "kenhHoan" varchar(30) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiDeNghiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblYeuCauHoan_kenhHoan" CHECK ("kenhHoan" IN ('TIEN_MAT', 'CHUYEN_KHOAN')),
  CONSTRAINT "ck_tblYeuCauHoan_trangThai" CHECK ("trangThai" IN ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'DA_CHI'))
);
CREATE INDEX "ix_tblYeuCauHoan_tblHoSoVienPhiId" ON "tblYeuCauHoan"("tblHoSoVienPhiId");
CREATE INDEX "ix_tblYeuCauHoan_tblKhoanPhiId" ON "tblYeuCauHoan"("tblKhoanPhiId");
CREATE INDEX "ix_tblYeuCauHoan_nguoiDeNghiId" ON "tblYeuCauHoan"("nguoiDeNghiId");
CREATE INDEX "ix_tblYeuCauHoan_nguoiDuyetId" ON "tblYeuCauHoan"("nguoiDuyetId");
COMMENT ON TABLE "tblYeuCauHoan" IS 'Đề nghị hoàn tiền.';

CREATE TABLE "tblHoSoBHYT" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblHoSoVienPhiId" uuid NOT NULL REFERENCES "tblHoSoVienPhi"("id"),
  "kyGui" varchar(20) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "maTiepNhan" varchar(50),
  "lyDoTuChoi" text,
  "soTienXuatToan" numeric(14,2),
  "fileXML" varchar(500),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblHoSoBHYT_trangThai" CHECK ("trangThai" IN ('CHO_GUI', 'DA_GUI', 'DA_TIEP_NHAN', 'BI_TRA_VE', 'DA_GUI_LAI'))
);
CREATE INDEX "ix_tblHoSoBHYT_tblHoSoVienPhiId" ON "tblHoSoBHYT"("tblHoSoVienPhiId");
COMMENT ON TABLE "tblHoSoBHYT" IS 'Hồ sơ đề nghị thanh toán gửi cổng giám định BHYT.';

-- ---------------------------------------------------------------------
-- Module SYS - Quản trị hệ thống
-- ---------------------------------------------------------------------

CREATE TABLE "tblTaiKhoan" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNhanVienId" uuid NOT NULL UNIQUE REFERENCES "tblNhanVien"("id"),
  "tenDangNhap" varchar(50) NOT NULL UNIQUE,
  "matKhauBam" varchar(100) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "phaiDoiMatKhau" boolean NOT NULL,
  "soLanSai" integer NOT NULL,
  "khoaDen" timestamptz,
  "lanDangNhapCuoi" timestamptz,
  "lyDoKhoa" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblTaiKhoan_trangThai" CHECK ("trangThai" IN ('HOAT_DONG', 'KHOA_TAM', 'DA_KHOA'))
);
CREATE INDEX "ix_tblTaiKhoan_tblNhanVienId" ON "tblTaiKhoan"("tblNhanVienId");
COMMENT ON TABLE "tblTaiKhoan" IS 'Tài khoản đăng nhập của một nhân viên, dùng cho mọi phân hệ.';

CREATE TABLE "tblVaiTro" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maVaiTro" varchar(30) NOT NULL UNIQUE,
  "tenVaiTro" varchar(100) NOT NULL,
  "module" varchar(10),
  "dangDung" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
COMMENT ON TABLE "tblVaiTro" IS 'Nhóm mã quyền gán cho người dùng.';

CREATE TABLE "tblQuyen" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maQuyen" varchar(20) NOT NULL UNIQUE,
  "tenQuyen" varchar(200) NOT NULL,
  "module" varchar(10) NOT NULL,
  "nhayCam" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
COMMENT ON TABLE "tblQuyen" IS 'Mã quyền, trùng mã use case.';

CREATE TABLE "tblQuyenCuaVaiTro" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblVaiTroId" uuid NOT NULL REFERENCES "tblVaiTro"("id"),
  "tblQuyenId" uuid NOT NULL REFERENCES "tblQuyen"("id"),
  "phamVi" varchar(30) NOT NULL,
  "trangThaiDuyet" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblQuyenCuaVaiTro_phamVi" CHECK ("phamVi" IN ('R', 'K', 'V', 'V4', 'T')),
  CONSTRAINT "ck_tblQuyenCuaVaiTro_trangThaiDuyet" CHECK ("trangThaiDuyet" IN ('KHONG_CAN_DUYET', 'CHO_DUYET', 'DA_DUYET', 'TU_CHOI'))
);
CREATE INDEX "ix_tblQuyenCuaVaiTro_tblVaiTroId" ON "tblQuyenCuaVaiTro"("tblVaiTroId");
CREATE INDEX "ix_tblQuyenCuaVaiTro_tblQuyenId" ON "tblQuyenCuaVaiTro"("tblQuyenId");
COMMENT ON TABLE "tblQuyenCuaVaiTro" IS 'Một mã quyền trong vai trò kèm phạm vi (lớp trung gian Vai trò – Quyền).';

CREATE TABLE "tblRaSoatQuyen" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "ky" varchar(20) NOT NULL,
  "nguoiRaSoatId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ketQua" text,
  "thoiGian" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblRaSoatQuyen_nguoiRaSoatId" ON "tblRaSoatQuyen"("nguoiRaSoatId");
COMMENT ON TABLE "tblRaSoatQuyen" IS 'Một kỳ rà soát quyền nhạy cảm.';

CREATE TABLE "tblGanVaiTro" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblTaiKhoanId" uuid NOT NULL REFERENCES "tblTaiKhoan"("id"),
  "tblVaiTroId" uuid NOT NULL REFERENCES "tblVaiTro"("id"),
  "khoaApDungId" uuid REFERENCES "tblKhoaPhong"("id"),
  "tuNgay" date NOT NULL,
  "denNgay" date,
  "nguoiGanId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "tblRaSoatQuyenId" uuid REFERENCES "tblRaSoatQuyen"("id"),
  "lyDoThuHoi" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGanVaiTro_trangThai" CHECK ("trangThai" IN ('HIEU_LUC', 'DA_THU_HOI'))
);
CREATE INDEX "ix_tblGanVaiTro_tblTaiKhoanId" ON "tblGanVaiTro"("tblTaiKhoanId");
CREATE INDEX "ix_tblGanVaiTro_tblVaiTroId" ON "tblGanVaiTro"("tblVaiTroId");
CREATE INDEX "ix_tblGanVaiTro_khoaApDungId" ON "tblGanVaiTro"("khoaApDungId");
CREATE INDEX "ix_tblGanVaiTro_nguoiGanId" ON "tblGanVaiTro"("nguoiGanId");
CREATE INDEX "ix_tblGanVaiTro_tblRaSoatQuyenId" ON "tblGanVaiTro"("tblRaSoatQuyenId");
COMMENT ON TABLE "tblGanVaiTro" IS 'Một lần gán vai trò cho tài khoản (lớp trung gian Tài khoản – Vai trò).';

CREATE TABLE "tblPhienDangNhap" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblTaiKhoanId" uuid NOT NULL REFERENCES "tblTaiKhoan"("id"),
  "maPhien" varchar(100) NOT NULL UNIQUE,
  "batDau" timestamptz NOT NULL,
  "hetHan" timestamptz NOT NULL,
  "mayTram" varchar(100),
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblPhienDangNhap_trangThai" CHECK ("trangThai" IN ('DANG_MO', 'DA_DANG_XUAT', 'HET_HAN', 'BI_HUY'))
);
CREATE INDEX "ix_tblPhienDangNhap_tblTaiKhoanId" ON "tblPhienDangNhap"("tblTaiKhoanId");
COMMENT ON TABLE "tblPhienDangNhap" IS 'Một phiên làm việc sau khi đăng nhập.';

CREATE TABLE "tblYeuCauQuyen" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblTaiKhoanId" uuid NOT NULL REFERENCES "tblTaiKhoan"("id"),
  "tblQuyenId" uuid NOT NULL REFERENCES "tblQuyen"("id"),
  "phamVi" varchar(30) NOT NULL,
  "thoiHan" date NOT NULL,
  "lyDo" text NOT NULL,
  "nguoiDeNghiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "lyDoTuChoi" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblYeuCauQuyen_phamVi" CHECK ("phamVi" IN ('R', 'K', 'V', 'V4', 'T')),
  CONSTRAINT "ck_tblYeuCauQuyen_trangThai" CHECK ("trangThai" IN ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'HET_HAN'))
);
CREATE INDEX "ix_tblYeuCauQuyen_tblTaiKhoanId" ON "tblYeuCauQuyen"("tblTaiKhoanId");
CREATE INDEX "ix_tblYeuCauQuyen_tblQuyenId" ON "tblYeuCauQuyen"("tblQuyenId");
CREATE INDEX "ix_tblYeuCauQuyen_nguoiDeNghiId" ON "tblYeuCauQuyen"("nguoiDeNghiId");
CREATE INDEX "ix_tblYeuCauQuyen_nguoiDuyetId" ON "tblYeuCauQuyen"("nguoiDuyetId");
COMMENT ON TABLE "tblYeuCauQuyen" IS 'Đề nghị cấp quyền nhạy cảm.';

CREATE TABLE "tblNhatKy" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "thoiDiem" timestamptz NOT NULL,
  "tblTaiKhoanId" uuid REFERENCES "tblTaiKhoan"("id"),
  "tblSuKienNhanSuId" uuid REFERENCES "tblSuKienNhanSu"("id"),
  "module" varchar(10) NOT NULL,
  "thaoTac" varchar(30) NOT NULL,
  "doiTuong" varchar(100) NOT NULL,
  "maDoiTuong" varchar(50),
  "giaTriCu" jsonb,
  "giaTriMoi" jsonb,
  "mayTram" varchar(100),
  "ketQua" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblNhatKy_thaoTac" CHECK ("thaoTac" IN ('DANG_NHAP', 'DANG_XUAT', 'XEM', 'THEM', 'SUA', 'XOA', 'XUAT')),
  CONSTRAINT "ck_tblNhatKy_ketQua" CHECK ("ketQua" IN ('THANH_CONG', 'TU_CHOI', 'LOI'))
);
CREATE INDEX "ix_tblNhatKy_tblTaiKhoanId" ON "tblNhatKy"("tblTaiKhoanId");
CREATE INDEX "ix_tblNhatKy_tblSuKienNhanSuId" ON "tblNhatKy"("tblSuKienNhanSuId");
COMMENT ON TABLE "tblNhatKy" IS 'Một sự kiện thao tác của mọi module; chỉ ghi thêm.';

CREATE TABLE "tblThamSo" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "ten" varchar(100) NOT NULL UNIQUE,
  "giaTri" varchar(200) NOT NULL,
  "gioiHan" varchar(200),
  "nguoiSuaId" uuid REFERENCES "tblNhanVien"("id"),
  "thoiGianSua" timestamptz,
  "lyDoSua" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblThamSo_nguoiSuaId" ON "tblThamSo"("nguoiSuaId");
COMMENT ON TABLE "tblThamSo" IS 'Tham số cấu hình chung.';

CREATE TABLE "tblLanSaoLuu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "thoiDiem" timestamptz NOT NULL,
  "loai" varchar(30) NOT NULL,
  "dungLuong" numeric(14,2),
  "ketQua" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblLanSaoLuu_loai" CHECK ("loai" IN ('DAY_DU', 'TANG_DAN')),
  CONSTRAINT "ck_tblLanSaoLuu_ketQua" CHECK ("ketQua" IN ('THANH_CONG', 'LOI'))
);
COMMENT ON TABLE "tblLanSaoLuu" IS 'Một lần sao lưu dữ liệu.';

CREATE TABLE "tblDienTapPhucHoi" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLanSaoLuuId" uuid NOT NULL REFERENCES "tblLanSaoLuu"("id"),
  "ngay" date NOT NULL,
  "duLieuPhucHoi" varchar(300) NOT NULL,
  "thoiGianPhucHoi" integer,
  "ketQua" varchar(30) NOT NULL,
  "nguoiThamGia" varchar(500),
  "fileBienBan" varchar(500),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDienTapPhucHoi_ketQua" CHECK ("ketQua" IN ('DAT', 'KHONG_DAT'))
);
CREATE INDEX "ix_tblDienTapPhucHoi_tblLanSaoLuuId" ON "tblDienTapPhucHoi"("tblLanSaoLuuId");
COMMENT ON TABLE "tblDienTapPhucHoi" IS 'Biên bản một lần diễn tập phục hồi.';

CREATE TABLE "tblDuBaoLuotKham" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "ngay" date NOT NULL,
  "khungGio" varchar(20) NOT NULL,
  "soDuBao" integer NOT NULL,
  "canDuoi" integer,
  "canTren" integer,
  "soThucTe" integer,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblDuBaoLuotKham_tblKhoaPhongId" ON "tblDuBaoLuotKham"("tblKhoaPhongId");
COMMENT ON TABLE "tblDuBaoLuotKham" IS 'Số lượt khám dự báo theo ngày, khung giờ, khoa.';

CREATE TABLE "tblCanhBaoDangNhap" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblTaiKhoanId" uuid NOT NULL REFERENCES "tblTaiKhoan"("id"),
  "tblPhienDangNhapId" uuid REFERENCES "tblPhienDangNhap"("id"),
  "thoiDiem" timestamptz NOT NULL,
  "loaiBatThuong" varchar(30) NOT NULL,
  "mayTram" varchar(100),
  "mucDo" varchar(30) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiXuLyId" uuid REFERENCES "tblNhanVien"("id"),
  "cachXuLy" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblCanhBaoDangNhap_loaiBatThuong" CHECK ("loaiBatThuong" IN ('SAI_NHIEU_LAN', 'MAY_LA', 'NGOAI_GIO', 'NHIEU_NOI')),
  CONSTRAINT "ck_tblCanhBaoDangNhap_mucDo" CHECK ("mucDo" IN ('THAP', 'TRUNG_BINH', 'CAO')),
  CONSTRAINT "ck_tblCanhBaoDangNhap_trangThai" CHECK ("trangThai" IN ('MOI', 'DA_XU_LY'))
);
CREATE INDEX "ix_tblCanhBaoDangNhap_tblTaiKhoanId" ON "tblCanhBaoDangNhap"("tblTaiKhoanId");
CREATE INDEX "ix_tblCanhBaoDangNhap_tblPhienDangNhapId" ON "tblCanhBaoDangNhap"("tblPhienDangNhapId");
CREATE INDEX "ix_tblCanhBaoDangNhap_nguoiXuLyId" ON "tblCanhBaoDangNhap"("nguoiXuLyId");
COMMENT ON TABLE "tblCanhBaoDangNhap" IS 'Một lần đăng nhập bất thường cần xử lý.';

CREATE TABLE "tblDanhMucDungChung" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "loaiDanhMuc" varchar(30) NOT NULL,
  "ma" varchar(20) NOT NULL,
  "ten" varchar(300) NOT NULL,
  "danhMucChaId" uuid REFERENCES "tblDanhMucDungChung"("id"),
  "ngayHieuLuc" date NOT NULL,
  "dangDung" boolean NOT NULL,
  "nguoiSuaId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDanhMucDungChung_loaiDanhMuc" CHECK ("loaiDanhMuc" IN ('DAN_TOC', 'NGHE_NGHIEP', 'DON_VI_HANH_CHINH', 'CO_SO_KCB'))
);
CREATE INDEX "ix_tblDanhMucDungChung_danhMucChaId" ON "tblDanhMucDungChung"("danhMucChaId");
CREATE INDEX "ix_tblDanhMucDungChung_nguoiSuaId" ON "tblDanhMucDungChung"("nguoiSuaId");
COMMENT ON TABLE "tblDanhMucDungChung" IS 'Một mục trong danh mục dùng chung theo văn bản Bộ Y tế: dân tộc, nghề nghiệp, đơn vị hành chính, cơ sở khám bệnh, chữa bệnh.';

-- ---------------------------------------------------------------------
-- Module SCH - Lịch trực và lịch khám
-- ---------------------------------------------------------------------

CREATE TABLE "tblLoaiCa" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "tenCa" varchar(100) NOT NULL,
  "gioBatDau" time NOT NULL,
  "gioKetThuc" time NOT NULL,
  "quaDem" boolean NOT NULL,
  "kieuCa" varchar(30) NOT NULL,
  "dangDung" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblLoaiCa_kieuCa" CHECK ("kieuCa" IN ('CA_TRUC', 'CA_KHAM'))
);
CREATE INDEX "ix_tblLoaiCa_tblKhoaPhongId" ON "tblLoaiCa"("tblKhoaPhongId");
COMMENT ON TABLE "tblLoaiCa" IS 'Loại ca của khoa: ca trực, ca khám.';

CREATE TABLE "tblDinhMucCa" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLoaiCaId" uuid NOT NULL REFERENCES "tblLoaiCa"("id"),
  "tblViTriViecLamId" uuid NOT NULL REFERENCES "tblViTriViecLam"("id"),
  "soNguoiToiThieu" integer NOT NULL,
  "soNguoiCoGiayPhep" integer NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiXacNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDinhMucCa_trangThai" CHECK ("trangThai" IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN'))
);
CREATE INDEX "ix_tblDinhMucCa_tblLoaiCaId" ON "tblDinhMucCa"("tblLoaiCaId");
CREATE INDEX "ix_tblDinhMucCa_tblViTriViecLamId" ON "tblDinhMucCa"("tblViTriViecLamId");
CREATE INDEX "ix_tblDinhMucCa_nguoiXacNhanId" ON "tblDinhMucCa"("nguoiXacNhanId");
COMMENT ON TABLE "tblDinhMucCa" IS 'Số người tối thiểu của một loại ca theo chức danh.';

CREATE TABLE "tblLichTruc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "kyLich" varchar(20) NOT NULL,
  "loaiLich" varchar(30) NOT NULL,
  "tuNgay" date NOT NULL,
  "denNgay" date NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiLapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "yKienTraLai" text,
  "thoiGianCongBo" timestamptz,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblLichTruc_loaiLich" CHECK ("loaiLich" IN ('TRUC_THANG', 'KHAM_TUAN')),
  CONSTRAINT "ck_tblLichTruc_trangThai" CHECK ("trangThai" IN ('DU_THAO', 'CHO_DUYET', 'DA_CONG_BO'))
);
CREATE INDEX "ix_tblLichTruc_tblKhoaPhongId" ON "tblLichTruc"("tblKhoaPhongId");
CREATE INDEX "ix_tblLichTruc_nguoiLapId" ON "tblLichTruc"("nguoiLapId");
CREATE INDEX "ix_tblLichTruc_nguoiDuyetId" ON "tblLichTruc"("nguoiDuyetId");
COMMENT ON TABLE "tblLichTruc" IS 'Lịch trực tháng của khoa hoặc lịch khám tuần của phòng khám.';

CREATE TABLE "tblCaTruc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLichTrucId" uuid NOT NULL REFERENCES "tblLichTruc"("id"),
  "tblLoaiCaId" uuid NOT NULL REFERENCES "tblLoaiCa"("id"),
  "ngay" date NOT NULL,
  "phongKham" varchar(50),
  "soChoHen" integer,
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblCaTruc_trangThai" CHECK ("trangThai" IN ('DU_NGUOI', 'THIEU_NGUOI', 'DA_BO'))
);
CREATE INDEX "ix_tblCaTruc_tblLichTrucId" ON "tblCaTruc"("tblLichTrucId");
CREATE INDEX "ix_tblCaTruc_tblLoaiCaId" ON "tblCaTruc"("tblLoaiCaId");
COMMENT ON TABLE "tblCaTruc" IS 'Một ca cụ thể trong lịch: ngày, loại ca, phòng.';

CREATE TABLE "tblPhanCong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblCaTrucId" uuid NOT NULL REFERENCES "tblCaTruc"("id"),
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "coViPham" boolean NOT NULL,
  "lyDoGiuViPham" text,
  "laNguoiThay" boolean NOT NULL,
  "daVang" boolean NOT NULL,
  "lyDoVang" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblPhanCong_tblCaTrucId" ON "tblPhanCong"("tblCaTrucId");
CREATE INDEX "ix_tblPhanCong_tblNhanVienId" ON "tblPhanCong"("tblNhanVienId");
COMMENT ON TABLE "tblPhanCong" IS 'Một nhân viên được xếp vào một ca (lớp trung gian Nhân viên – Ca trực).';

CREATE TABLE "tblNgayNghi" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNhanVienId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngay" date NOT NULL,
  "loai" varchar(30) NOT NULL,
  "lyDo" varchar(300),
  "nguoiGhiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblNgayNghi_loai" CHECK ("loai" IN ('NGHI_PHEP', 'BAN'))
);
CREATE INDEX "ix_tblNgayNghi_tblNhanVienId" ON "tblNgayNghi"("tblNhanVienId");
CREATE INDEX "ix_tblNgayNghi_nguoiGhiId" ON "tblNgayNghi"("nguoiGhiId");
COMMENT ON TABLE "tblNgayNghi" IS 'Ngày nghỉ phép, ngày bận của nhân viên.';

CREATE TABLE "tblYeuCauDoiCa" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblPhanCongId" uuid NOT NULL REFERENCES "tblPhanCong"("id"),
  "nguoiDeNghiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiNhanId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "lyDo" text NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "thoiGianNhan" timestamptz,
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "lyDoTuChoi" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblYeuCauDoiCa_trangThai" CHECK ("trangThai" IN ('CHO_NHAN', 'CHO_DUYET', 'DA_DUYET', 'TU_CHOI'))
);
CREATE INDEX "ix_tblYeuCauDoiCa_tblPhanCongId" ON "tblYeuCauDoiCa"("tblPhanCongId");
CREATE INDEX "ix_tblYeuCauDoiCa_nguoiDeNghiId" ON "tblYeuCauDoiCa"("nguoiDeNghiId");
CREATE INDEX "ix_tblYeuCauDoiCa_nguoiNhanId" ON "tblYeuCauDoiCa"("nguoiNhanId");
CREATE INDEX "ix_tblYeuCauDoiCa_nguoiDuyetId" ON "tblYeuCauDoiCa"("nguoiDuyetId");
COMMENT ON TABLE "tblYeuCauDoiCa" IS 'Đề nghị đổi ca giữa hai nhân viên.';

CREATE TABLE "tblLichSuSuaLich" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblCaTrucId" uuid NOT NULL REFERENCES "tblCaTruc"("id"),
  "tblSuKienNhanSuId" uuid REFERENCES "tblSuKienNhanSu"("id"),
  "noiDungCu" text NOT NULL,
  "noiDungMoi" text NOT NULL,
  "lyDo" text NOT NULL,
  "nguoiSuaId" uuid REFERENCES "tblNhanVien"("id"),
  "thoiGian" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblLichSuSuaLich_tblCaTrucId" ON "tblLichSuSuaLich"("tblCaTrucId");
CREATE INDEX "ix_tblLichSuSuaLich_tblSuKienNhanSuId" ON "tblLichSuSuaLich"("tblSuKienNhanSuId");
CREATE INDEX "ix_tblLichSuSuaLich_nguoiSuaId" ON "tblLichSuSuaLich"("nguoiSuaId");
COMMENT ON TABLE "tblLichSuSuaLich" IS 'Một lần sửa ca đã công bố.';

-- ---------------------------------------------------------------------
-- Module APT - Đặt lịch hẹn và tiếp đón
-- ---------------------------------------------------------------------

CREATE TABLE "tblKhungGioKham" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblCaTrucId" uuid REFERENCES "tblCaTruc"("id"),
  "bacSiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "ngay" date NOT NULL,
  "gioBatDau" time NOT NULL,
  "gioKetThuc" time NOT NULL,
  "phongKham" varchar(50) NOT NULL,
  "chuyenKhoa" varchar(100) NOT NULL,
  "soChoToiDa" integer NOT NULL,
  "soChoDaDat" integer NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblKhungGioKham_trangThai" CHECK ("trangThai" IN ('MO', 'DA_DAY', 'DA_BO'))
);
CREATE INDEX "ix_tblKhungGioKham_tblCaTrucId" ON "tblKhungGioKham"("tblCaTrucId");
CREATE INDEX "ix_tblKhungGioKham_bacSiId" ON "tblKhungGioKham"("bacSiId");
CREATE INDEX "ix_tblKhungGioKham_tblKhoaPhongId" ON "tblKhungGioKham"("tblKhoaPhongId");
COMMENT ON TABLE "tblKhungGioKham" IS 'Khung giờ khám của một bác sĩ ở một phòng, sinh từ lịch trực.';

CREATE TABLE "tblLichHen" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maLichHen" varchar(20) NOT NULL UNIQUE,
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "tblKhungGioKhamId" uuid NOT NULL REFERENCES "tblKhungGioKham"("id"),
  "kenhDat" varchar(30) NOT NULL,
  "lyDoKham" varchar(300),
  "trangThai" varchar(30) NOT NULL,
  "nguoiDatId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "lyDoHuy" text,
  "soLanDoi" integer NOT NULL,
  "daVangHen" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblLichHen_kenhDat" CHECK ("kenhDat" IN ('TAI_QUAY', 'DIEN_THOAI', 'TAI_KHAM')),
  CONSTRAINT "ck_tblLichHen_trangThai" CHECK ("trangThai" IN ('DA_DAT', 'CAN_XEP_LAI', 'DA_DEN', 'DA_HUY', 'VANG_HEN'))
);
CREATE INDEX "ix_tblLichHen_tblNguoiBenhId" ON "tblLichHen"("tblNguoiBenhId");
CREATE INDEX "ix_tblLichHen_tblKhungGioKhamId" ON "tblLichHen"("tblKhungGioKhamId");
CREATE INDEX "ix_tblLichHen_nguoiDatId" ON "tblLichHen"("nguoiDatId");
COMMENT ON TABLE "tblLichHen" IS 'Một lần đặt hẹn khám.';

CREATE TABLE "tblTinNhanHen" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLichHenId" uuid NOT NULL REFERENCES "tblLichHen"("id"),
  "loaiTinNhan" varchar(30) NOT NULL,
  "soDienThoai" varchar(15) NOT NULL,
  "thoiGianGui" timestamptz,
  "trangThaiGui" varchar(30) NOT NULL,
  "soLanThu" integer NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblTinNhanHen_loaiTinNhan" CHECK ("loaiTinNhan" IN ('XAC_NHAN', 'NHAC_HEN', 'DOI_HEN', 'HUY_HEN')),
  CONSTRAINT "ck_tblTinNhanHen_trangThaiGui" CHECK ("trangThaiGui" IN ('CHO_GUI', 'DA_GUI', 'LOI', 'DA_GOI_DIEN'))
);
CREATE INDEX "ix_tblTinNhanHen_tblLichHenId" ON "tblTinNhanHen"("tblLichHenId");
COMMENT ON TABLE "tblTinNhanHen" IS 'Tin nhắn xác nhận, nhắc, báo đổi hẹn.';

CREATE TABLE "tblLuotTiepDon" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maTiepDon" varchar(20) NOT NULL UNIQUE,
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "tblLichHenId" uuid UNIQUE REFERENCES "tblLichHen"("id"),
  "coHen" boolean NOT NULL,
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "phongKham" varchar(50) NOT NULL,
  "doiTuong" varchar(30) NOT NULL,
  "giayChuyenTuyen" varchar(100),
  "tblLuotKhamId" uuid REFERENCES "tblLuotKham"("id"),
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblLuotTiepDon_doiTuong" CHECK ("doiTuong" IN ('BHYT', 'THU_PHI')),
  CONSTRAINT "ck_tblLuotTiepDon_trangThai" CHECK ("trangThai" IN ('DANG_CHO', 'DANG_KHAM', 'DA_KHAM', 'BO_VE'))
);
CREATE INDEX "ix_tblLuotTiepDon_tblNguoiBenhId" ON "tblLuotTiepDon"("tblNguoiBenhId");
CREATE INDEX "ix_tblLuotTiepDon_tblLichHenId" ON "tblLuotTiepDon"("tblLichHenId");
CREATE INDEX "ix_tblLuotTiepDon_tblKhoaPhongId" ON "tblLuotTiepDon"("tblKhoaPhongId");
CREATE INDEX "ix_tblLuotTiepDon_tblLuotKhamId" ON "tblLuotTiepDon"("tblLuotKhamId");
COMMENT ON TABLE "tblLuotTiepDon" IS 'Một lần tiếp đón tại quầy hoặc kiosk.';

CREATE TABLE "tblSoThuTu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotTiepDonId" uuid NOT NULL REFERENCES "tblLuotTiepDon"("id"),
  "soThuTu" integer NOT NULL,
  "uuTien" boolean NOT NULL,
  "phongKham" varchar(50) NOT NULL,
  "soLanGoi" integer NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblSoThuTu_trangThai" CHECK ("trangThai" IN ('DANG_CHO', 'DA_GOI', 'DA_VAO_PHONG', 'DA_CHUYEN', 'BO_LUOT'))
);
CREATE INDEX "ix_tblSoThuTu_tblLuotTiepDonId" ON "tblSoThuTu"("tblLuotTiepDonId");
COMMENT ON TABLE "tblSoThuTu" IS 'Số thứ tự của một lượt tiếp đón trong hàng chờ phòng khám.';

CREATE TABLE "tblMocThoiGian" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotTiepDonId" uuid NOT NULL REFERENCES "tblLuotTiepDon"("id"),
  "loaiMoc" varchar(30) NOT NULL,
  "thoiDiem" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblMocThoiGian_loaiMoc" CHECK ("loaiMoc" IN ('CHECK_IN', 'GOI_SO', 'VAO_PHONG', 'KET_THUC'))
);
CREATE INDEX "ix_tblMocThoiGian_tblLuotTiepDonId" ON "tblMocThoiGian"("tblLuotTiepDonId");
COMMENT ON TABLE "tblMocThoiGian" IS 'Thời điểm một khâu của lượt tiếp đón (check-in, gọi số, vào phòng, kết thúc).';

-- ---------------------------------------------------------------------
-- Module EMR - Khám bệnh và bệnh án điện tử
-- ---------------------------------------------------------------------

CREATE TABLE "tblSinhHieu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "thoiGianDo" timestamptz NOT NULL,
  "mach" integer,
  "nhietDo" numeric(4,1),
  "huyetApTamThu" integer,
  "huyetApTamTruong" integer,
  "nhipTho" integer,
  "spO2" integer,
  "canNang" numeric(5,1),
  "chieuCao" numeric(5,1),
  "nguoiDoId" uuid REFERENCES "tblNhanVien"("id"),
  "nguon" varchar(30) NOT NULL,
  "hopLe" boolean NOT NULL,
  "lyDoNhapLai" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblSinhHieu_nguon" CHECK ("nguon" IN ('NHAP_TAY', 'THIET_BI'))
);
CREATE INDEX "ix_tblSinhHieu_tblLuotKhamId" ON "tblSinhHieu"("tblLuotKhamId");
CREATE INDEX "ix_tblSinhHieu_nguoiDoId" ON "tblSinhHieu"("nguoiDoId");
COMMENT ON TABLE "tblSinhHieu" IS 'Một bộ số đo sinh hiệu tại một thời điểm.';

CREATE TABLE "tblDanhMucICD10" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maICD" varchar(10) NOT NULL UNIQUE,
  "tenBenh" varchar(300) NOT NULL,
  "chuong" varchar(100),
  "dangDung" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
COMMENT ON TABLE "tblDanhMucICD10" IS 'Danh mục mã bệnh ICD-10 của Bộ Y tế.';

CREATE TABLE "tblChanDoan" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "tblDanhMucICD10Id" uuid NOT NULL REFERENCES "tblDanhMucICD10"("id"),
  "loaiChanDoan" varchar(30) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "ghiChu" text,
  "thoiGianGhi" timestamptz NOT NULL,
  "bacSiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblChanDoan_loaiChanDoan" CHECK ("loaiChanDoan" IN ('CHINH', 'KEM_THEO')),
  CONSTRAINT "ck_tblChanDoan_trangThai" CHECK ("trangThai" IN ('SO_BO', 'XAC_DINH', 'DA_HUY'))
);
CREATE INDEX "ix_tblChanDoan_tblLuotKhamId" ON "tblChanDoan"("tblLuotKhamId");
CREATE INDEX "ix_tblChanDoan_tblDanhMucICD10Id" ON "tblChanDoan"("tblDanhMucICD10Id");
CREATE INDEX "ix_tblChanDoan_bacSiId" ON "tblChanDoan"("bacSiId");
COMMENT ON TABLE "tblChanDoan" IS 'Chẩn đoán gắn mã ICD-10 của một lượt khám.';

CREATE TABLE "tblChiDinhCLS" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maChiDinh" varchar(20) NOT NULL UNIQUE,
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "tblDichVuId" uuid NOT NULL REFERENCES "tblDichVu"("id"),
  "khoaThucHienId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "loaiChiDinh" varchar(30) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "lyDoHuy" text,
  "thoiGianGui" timestamptz,
  "bacSiChiDinhId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblChiDinhCLS_loaiChiDinh" CHECK ("loaiChiDinh" IN ('XET_NGHIEM', 'CHAN_DOAN_HINH_ANH', 'THAM_DO_CHUC_NANG')),
  CONSTRAINT "ck_tblChiDinhCLS_trangThai" CHECK ("trangThai" IN ('NHAP', 'DA_GUI', 'DA_NHAN', 'DANG_THUC_HIEN', 'HOAN_THANH', 'DA_HUY'))
);
CREATE INDEX "ix_tblChiDinhCLS_tblLuotKhamId" ON "tblChiDinhCLS"("tblLuotKhamId");
CREATE INDEX "ix_tblChiDinhCLS_tblDichVuId" ON "tblChiDinhCLS"("tblDichVuId");
CREATE INDEX "ix_tblChiDinhCLS_khoaThucHienId" ON "tblChiDinhCLS"("khoaThucHienId");
CREATE INDEX "ix_tblChiDinhCLS_bacSiChiDinhId" ON "tblChiDinhCLS"("bacSiChiDinhId");
COMMENT ON TABLE "tblChiDinhCLS" IS 'Chỉ định xét nghiệm, chẩn đoán hình ảnh gửi khoa cận lâm sàng.';

CREATE TABLE "tblKetQuaCLS" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblChiDinhCLSId" uuid NOT NULL REFERENCES "tblChiDinhCLS"("id"),
  "soPhienBan" integer NOT NULL,
  "chiSo" jsonb,
  "ketLuan" text,
  "fileDinhKem" varchar(500),
  "trangThai" varchar(30) NOT NULL,
  "lyDoSua" text,
  "thoiGianTra" timestamptz NOT NULL,
  "kyThuatVienId" uuid REFERENCES "tblNhanVien"("id"),
  "nguon" varchar(30) NOT NULL,
  "daDoc" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblKetQuaCLS_trangThai" CHECK ("trangThai" IN ('HIEU_LUC', 'DA_THAY_THE')),
  CONSTRAINT "ck_tblKetQuaCLS_nguon" CHECK ("nguon" IN ('NHAP_TAY', 'LIS'))
);
CREATE INDEX "ix_tblKetQuaCLS_tblChiDinhCLSId" ON "tblKetQuaCLS"("tblChiDinhCLSId");
CREATE INDEX "ix_tblKetQuaCLS_kyThuatVienId" ON "tblKetQuaCLS"("kyThuatVienId");
COMMENT ON TABLE "tblKetQuaCLS" IS 'Kết quả của một chỉ định; sửa kết quả là tạo bản mới.';

CREATE TABLE "tblDongThuoc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblDonThuocId" uuid NOT NULL REFERENCES "tblDonThuoc"("id"),
  "tblThuocId" uuid NOT NULL REFERENCES "tblThuoc"("id"),
  "lieuMoiLan" varchar(50) NOT NULL,
  "soLanMoiNgay" integer NOT NULL,
  "soNgay" integer NOT NULL,
  "cachDung" varchar(200) NOT NULL,
  "soLuong" integer NOT NULL,
  "lyDoGiuDiUng" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblDongThuoc_tblDonThuocId" ON "tblDongThuoc"("tblDonThuocId");
CREATE INDEX "ix_tblDongThuoc_tblThuocId" ON "tblDongThuoc"("tblThuocId");
COMMENT ON TABLE "tblDongThuoc" IS 'Một thuốc trong đơn (lớp trung gian Đơn thuốc – Thuốc).';

CREATE TABLE "tblLanThucHienYLenh" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblYLenhId" uuid NOT NULL REFERENCES "tblYLenh"("id"),
  "gioDuKien" timestamptz NOT NULL,
  "gioThucHien" timestamptz,
  "nguoiThucHienId" uuid REFERENCES "tblNhanVien"("id"),
  "ketQua" varchar(30) NOT NULL,
  "lyDoKhongThucHien" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblLanThucHienYLenh_ketQua" CHECK ("ketQua" IN ('CHUA_LAM', 'DA_LAM', 'KHONG_LAM'))
);
CREATE INDEX "ix_tblLanThucHienYLenh_tblYLenhId" ON "tblLanThucHienYLenh"("tblYLenhId");
CREATE INDEX "ix_tblLanThucHienYLenh_nguoiThucHienId" ON "tblLanThucHienYLenh"("nguoiThucHienId");
COMMENT ON TABLE "tblLanThucHienYLenh" IS 'Một lần điều dưỡng thực hiện y lệnh theo giờ.';

CREATE TABLE "tblCanhBao" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "loaiCanhBao" varchar(30) NOT NULL,
  "mucDo" varchar(30) NOT NULL,
  "chiSoVuotNguong" varchar(100) NOT NULL,
  "thoiGianPhat" timestamptz NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiXacNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "cachXuLy" text,
  "thoiGianXacNhan" timestamptz,
  "tblKetQuaCLSId" uuid REFERENCES "tblKetQuaCLS"("id"),
  "nguongNguyKich" varchar(100),
  "tblSinhHieuId" uuid REFERENCES "tblSinhHieu"("id"),
  "nguongCanhBao" varchar(100),
  "canBacSi" boolean,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblCanhBao_loaiCanhBao" CHECK ("loaiCanhBao" IN ('KET_QUA', 'SINH_HIEU')),
  CONSTRAINT "ck_tblCanhBao_mucDo" CHECK ("mucDo" IN ('CAO', 'NGUY_KICH')),
  CONSTRAINT "ck_tblCanhBao_trangThai" CHECK ("trangThai" IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'QUA_HAN'))
);
CREATE INDEX "ix_tblCanhBao_tblLuotKhamId" ON "tblCanhBao"("tblLuotKhamId");
CREATE INDEX "ix_tblCanhBao_nguoiXacNhanId" ON "tblCanhBao"("nguoiXacNhanId");
CREATE INDEX "ix_tblCanhBao_tblKetQuaCLSId" ON "tblCanhBao"("tblKetQuaCLSId");
CREATE INDEX "ix_tblCanhBao_tblSinhHieuId" ON "tblCanhBao"("tblSinhHieuId");
COMMENT ON TABLE "tblCanhBao" IS 'Cảnh báo số đo sinh hiệu vượt ngưỡng.';

CREATE TABLE "tblBienBanGiaoCa" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "caTruc" varchar(30) NOT NULL,
  "ngay" date NOT NULL,
  "nguoiGiaoId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "thoiGianNhan" timestamptz,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblBienBanGiaoCa_caTruc" CHECK ("caTruc" IN ('SANG', 'CHIEU', 'DEM')),
  CONSTRAINT "ck_tblBienBanGiaoCa_trangThai" CHECK ("trangThai" IN ('NHAP', 'CHO_NHAN', 'DA_NHAN'))
);
CREATE INDEX "ix_tblBienBanGiaoCa_tblKhoaPhongId" ON "tblBienBanGiaoCa"("tblKhoaPhongId");
CREATE INDEX "ix_tblBienBanGiaoCa_nguoiGiaoId" ON "tblBienBanGiaoCa"("nguoiGiaoId");
CREATE INDEX "ix_tblBienBanGiaoCa_nguoiNhanId" ON "tblBienBanGiaoCa"("nguoiNhanId");
COMMENT ON TABLE "tblBienBanGiaoCa" IS 'Biên bản giao ca điều dưỡng của khoa.';

CREATE TABLE "tblDongGiaoCa" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblBienBanGiaoCaId" uuid NOT NULL REFERENCES "tblBienBanGiaoCa"("id"),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "tinhTrang" text,
  "luuY" text,
  "canHoiLai" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblDongGiaoCa_tblBienBanGiaoCaId" ON "tblDongGiaoCa"("tblBienBanGiaoCaId");
CREATE INDEX "ix_tblDongGiaoCa_tblLuotKhamId" ON "tblDongGiaoCa"("tblLuotKhamId");
COMMENT ON TABLE "tblDongGiaoCa" IS 'Lưu ý về một người bệnh trong biên bản (lớp trung gian Biên bản – Lượt khám).';

CREATE TABLE "tblBenhAn" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maBenhAn" varchar(20) NOT NULL UNIQUE,
  "tblLuotKhamId" uuid NOT NULL UNIQUE REFERENCES "tblLuotKham"("id"),
  "trangThai" varchar(30) NOT NULL,
  "nguoiLapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "thoiGianTrinh" timestamptz,
  "thoiGianKhoa" timestamptz,
  "yKienTraLai" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblBenhAn_trangThai" CHECK ("trangThai" IN ('NHAP', 'CHO_DUYET', 'DA_KHOA'))
);
CREATE INDEX "ix_tblBenhAn_tblLuotKhamId" ON "tblBenhAn"("tblLuotKhamId");
CREATE INDEX "ix_tblBenhAn_nguoiLapId" ON "tblBenhAn"("nguoiLapId");
CREATE INDEX "ix_tblBenhAn_nguoiDuyetId" ON "tblBenhAn"("nguoiDuyetId");
COMMENT ON TABLE "tblBenhAn" IS 'Bệnh án điện tử của một lượt khám.';

CREATE TABLE "tblPhienBanBenhAn" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblBenhAnId" uuid NOT NULL REFERENCES "tblBenhAn"("id"),
  "soPhienBan" integer NOT NULL,
  "noiDung" jsonb NOT NULL,
  "nguoiLuuId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "thoiGianLuu" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblPhienBanBenhAn_tblBenhAnId" ON "tblPhienBanBenhAn"("tblBenhAnId");
CREATE INDEX "ix_tblPhienBanBenhAn_nguoiLuuId" ON "tblPhienBanBenhAn"("nguoiLuuId");
COMMENT ON TABLE "tblPhienBanBenhAn" IS 'Một lần lưu nội dung bệnh án.';

CREATE TABLE "tblBanBoSung" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblBenhAnId" uuid NOT NULL REFERENCES "tblBenhAn"("id"),
  "noiDung" text NOT NULL,
  "lyDo" text NOT NULL,
  "nguoiLapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "nguoiXacNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "thoiGianXacNhan" timestamptz,
  "lyDoTuChoi" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblBanBoSung_trangThai" CHECK ("trangThai" IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'TU_CHOI'))
);
CREATE INDEX "ix_tblBanBoSung_tblBenhAnId" ON "tblBanBoSung"("tblBenhAnId");
CREATE INDEX "ix_tblBanBoSung_nguoiLapId" ON "tblBanBoSung"("nguoiLapId");
CREATE INDEX "ix_tblBanBoSung_nguoiXacNhanId" ON "tblBanBoSung"("nguoiXacNhanId");
COMMENT ON TABLE "tblBanBoSung" IS 'Bản bổ sung sau khi bệnh án đã khóa.';

CREATE TABLE "tblPhieuMuonBenhAn" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblBenhAnId" uuid NOT NULL REFERENCES "tblBenhAn"("id"),
  "nguoiMuonId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "lyDoMuon" text NOT NULL,
  "ngayMuon" date,
  "hanTra" date,
  "trangThai" varchar(30) NOT NULL,
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblPhieuMuonBenhAn_trangThai" CHECK ("trangThai" IN ('CHO_DUYET', 'DANG_MUON', 'TU_CHOI', 'DA_THU_HOI'))
);
CREATE INDEX "ix_tblPhieuMuonBenhAn_tblBenhAnId" ON "tblPhieuMuonBenhAn"("tblBenhAnId");
CREATE INDEX "ix_tblPhieuMuonBenhAn_nguoiMuonId" ON "tblPhieuMuonBenhAn"("nguoiMuonId");
CREATE INDEX "ix_tblPhieuMuonBenhAn_nguoiDuyetId" ON "tblPhieuMuonBenhAn"("nguoiDuyetId");
COMMENT ON TABLE "tblPhieuMuonBenhAn" IS 'Đề nghị và lần cho mượn bệnh án có thời hạn.';

CREATE TABLE "tblQuyenKhanCap" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "bacSiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "lyDo" text NOT NULL,
  "thoiGianCap" timestamptz NOT NULL,
  "thoiGianHetHan" timestamptz NOT NULL,
  "daHauKiem" boolean NOT NULL,
  "nguoiHauKiemId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblQuyenKhanCap_tblLuotKhamId" ON "tblQuyenKhanCap"("tblLuotKhamId");
CREATE INDEX "ix_tblQuyenKhanCap_bacSiId" ON "tblQuyenKhanCap"("bacSiId");
CREATE INDEX "ix_tblQuyenKhanCap_nguoiHauKiemId" ON "tblQuyenKhanCap"("nguoiHauKiemId");
COMMENT ON TABLE "tblQuyenKhanCap" IS 'Quyền xem hồ sơ tạm 4 giờ khi cấp cứu.';

CREATE TABLE "tblHoiChan" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "lyDoHoiChan" text NOT NULL,
  "thoiGian" timestamptz,
  "thanhPhan" text,
  "ketLuan" text,
  "huongXuTri" text,
  "nguoiDeNghiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiChuTriId" uuid REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblHoiChan_trangThai" CHECK ("trangThai" IN ('DE_NGHI', 'DA_KY'))
);
CREATE INDEX "ix_tblHoiChan_tblLuotKhamId" ON "tblHoiChan"("tblLuotKhamId");
CREATE INDEX "ix_tblHoiChan_nguoiDeNghiId" ON "tblHoiChan"("nguoiDeNghiId");
CREATE INDEX "ix_tblHoiChan_nguoiChuTriId" ON "tblHoiChan"("nguoiChuTriId");
COMMENT ON TABLE "tblHoiChan" IS 'Một lần hội chẩn ca bệnh khó do trưởng khoa chủ trì.';

CREATE TABLE "tblPhieuChamSoc" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "thoiGian" timestamptz NOT NULL,
  "capChamSoc" varchar(30) NOT NULL,
  "nhanDinh" text,
  "canThiep" text,
  "danhGia" text,
  "nguoiGhiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblPhieuChamSoc_capChamSoc" CHECK ("capChamSoc" IN ('CAP_1', 'CAP_2', 'CAP_3'))
);
CREATE INDEX "ix_tblPhieuChamSoc_tblLuotKhamId" ON "tblPhieuChamSoc"("tblLuotKhamId");
CREATE INDEX "ix_tblPhieuChamSoc_nguoiGhiId" ON "tblPhieuChamSoc"("nguoiGhiId");
COMMENT ON TABLE "tblPhieuChamSoc" IS 'Một lần điều dưỡng ghi phiếu chăm sóc theo cấp chăm sóc.';

CREATE TABLE "tblGiayRaVien" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soGiay" varchar(20) NOT NULL UNIQUE,
  "tblLuotKhamId" uuid NOT NULL UNIQUE REFERENCES "tblLuotKham"("id"),
  "ngayRaVien" date NOT NULL,
  "chanDoanRaVien" text NOT NULL,
  "tomTatBenhAn" text,
  "phuongPhapDieuTri" text,
  "loiDan" text,
  "nguoiKyId" uuid REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGiayRaVien_trangThai" CHECK ("trangThai" IN ('NHAP', 'DA_KY'))
);
CREATE INDEX "ix_tblGiayRaVien_tblLuotKhamId" ON "tblGiayRaVien"("tblLuotKhamId");
CREATE INDEX "ix_tblGiayRaVien_nguoiKyId" ON "tblGiayRaVien"("nguoiKyId");
COMMENT ON TABLE "tblGiayRaVien" IS 'Giấy ra viện kèm tóm tắt bệnh án theo Thông tư 32/2023/TT-BYT.';

CREATE TABLE "tblGiayChuyenTuyen" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "soGiay" varchar(20) NOT NULL UNIQUE,
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "noiChuyenDen" varchar(200) NOT NULL,
  "lyDoChuyen" text NOT NULL,
  "tinhTrangKhiChuyen" text,
  "phuongTien" varchar(100),
  "nguoiLapId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiDuyetId" uuid REFERENCES "tblNhanVien"("id"),
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGiayChuyenTuyen_trangThai" CHECK ("trangThai" IN ('NHAP', 'CHO_DUYET', 'DA_DUYET', 'DA_HUY'))
);
CREATE INDEX "ix_tblGiayChuyenTuyen_tblLuotKhamId" ON "tblGiayChuyenTuyen"("tblLuotKhamId");
CREATE INDEX "ix_tblGiayChuyenTuyen_nguoiLapId" ON "tblGiayChuyenTuyen"("nguoiLapId");
CREATE INDEX "ix_tblGiayChuyenTuyen_nguoiDuyetId" ON "tblGiayChuyenTuyen"("nguoiDuyetId");
COMMENT ON TABLE "tblGiayChuyenTuyen" IS 'Giấy chuyển người bệnh sang cơ sở khám bệnh, chữa bệnh khác.';

CREATE TABLE "tblGoiYMaICD" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "tblDanhMucICD10Id" uuid NOT NULL REFERENCES "tblDanhMucICD10"("id"),
  "thuTu" integer NOT NULL,
  "mucTinCay" numeric(5,2) NOT NULL,
  "duocChon" boolean NOT NULL,
  "nguoiXacNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "thoiGian" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblGoiYMaICD_tblLuotKhamId" ON "tblGoiYMaICD"("tblLuotKhamId");
CREATE INDEX "ix_tblGoiYMaICD_tblDanhMucICD10Id" ON "tblGoiYMaICD"("tblDanhMucICD10Id");
CREATE INDEX "ix_tblGoiYMaICD_nguoiXacNhanId" ON "tblGoiYMaICD"("nguoiXacNhanId");
COMMENT ON TABLE "tblGoiYMaICD" IS 'Một mã ICD-10 do Dịch vụ AI gợi ý từ bệnh sử.';

-- ---------------------------------------------------------------------
-- Module ADM - Nhập viện, giường bệnh và ra viện
-- ---------------------------------------------------------------------

CREATE TABLE "tblBuong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maBuong" varchar(20) NOT NULL UNIQUE,
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "tenBuong" varchar(100) NOT NULL,
  "tang" varchar(20),
  "dangDung" boolean NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblBuong_tblKhoaPhongId" ON "tblBuong"("tblKhoaPhongId");
COMMENT ON TABLE "tblBuong" IS 'Buồng bệnh của khoa.';

CREATE TABLE "tblLoaiGiuong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maLoai" varchar(20) NOT NULL UNIQUE,
  "tenLoai" varchar(100) NOT NULL,
  "tblDichVuId" uuid REFERENCES "tblDichVu"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblLoaiGiuong_tblDichVuId" ON "tblLoaiGiuong"("tblDichVuId");
COMMENT ON TABLE "tblLoaiGiuong" IS 'Loại giường dùng để tính giá ngày giường.';

CREATE TABLE "tblGiuong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maGiuong" varchar(20) NOT NULL UNIQUE,
  "tblBuongId" uuid NOT NULL REFERENCES "tblBuong"("id"),
  "tblLoaiGiuongId" uuid NOT NULL REFERENCES "tblLoaiGiuong"("id"),
  "trangThai" varchar(30) NOT NULL,
  "dangDung" boolean NOT NULL,
  "thoiGianDoiTrangThai" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGiuong_trangThai" CHECK ("trangThai" IN ('TRONG', 'DA_GIU', 'CO_NGUOI', 'CHO_RA_VIEN', 'CHO_VE_SINH', 'BAO_TRI'))
);
CREATE INDEX "ix_tblGiuong_tblBuongId" ON "tblGiuong"("tblBuongId");
CREATE INDEX "ix_tblGiuong_tblLoaiGiuongId" ON "tblGiuong"("tblLoaiGiuongId");
COMMENT ON TABLE "tblGiuong" IS 'Giường bệnh, mã duy nhất toàn viện.';

CREATE TABLE "tblYeuCauNhapVien" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "mucDo" varchar(30) NOT NULL,
  "chanDoanSoBo" varchar(300) NOT NULL,
  "tblLoaiGiuongId" uuid REFERENCES "tblLoaiGiuong"("id"),
  "trangThai" varchar(30) NOT NULL,
  "thoiGianChiDinh" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblYeuCauNhapVien_mucDo" CHECK ("mucDo" IN ('THUONG', 'UU_TIEN', 'CAP_CUU')),
  CONSTRAINT "ck_tblYeuCauNhapVien_trangThai" CHECK ("trangThai" IN ('CHO_TIEP_NHAN', 'DA_GIU_GIUONG', 'DA_TIEP_NHAN', 'DA_HUY'))
);
CREATE INDEX "ix_tblYeuCauNhapVien_tblLuotKhamId" ON "tblYeuCauNhapVien"("tblLuotKhamId");
CREATE INDEX "ix_tblYeuCauNhapVien_tblKhoaPhongId" ON "tblYeuCauNhapVien"("tblKhoaPhongId");
CREATE INDEX "ix_tblYeuCauNhapVien_tblLoaiGiuongId" ON "tblYeuCauNhapVien"("tblLoaiGiuongId");
COMMENT ON TABLE "tblYeuCauNhapVien" IS 'Chỉ định nhập viện EMR gửi sang khoa nhận.';

CREATE TABLE "tblDotNamKhoa" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "tblLuotKhamId" uuid NOT NULL REFERENCES "tblLuotKham"("id"),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "tblYeuCauNhapVienId" uuid REFERENCES "tblYeuCauNhapVien"("id"),
  "gioVaoKhoa" timestamptz NOT NULL,
  "gioRaKhoa" timestamptz,
  "gioRaVienDuKien" timestamptz,
  "trangThai" varchar(30) NOT NULL,
  "loaiRaVien" varchar(30),
  "nguoiTiepNhanId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblDotNamKhoa_trangThai" CHECK ("trangThai" IN ('DANG_DIEU_TRI', 'CHO_CHUYEN_KHOA', 'CHO_RA_VIEN', 'DA_RA_KHOA')),
  CONSTRAINT "ck_tblDotNamKhoa_loaiRaVien" CHECK ("loaiRaVien" IN ('RA_VIEN', 'CHUYEN_VIEN', 'TU_XIN_VE', 'TU_VONG', 'CHUYEN_KHOA'))
);
CREATE INDEX "ix_tblDotNamKhoa_tblNguoiBenhId" ON "tblDotNamKhoa"("tblNguoiBenhId");
CREATE INDEX "ix_tblDotNamKhoa_tblLuotKhamId" ON "tblDotNamKhoa"("tblLuotKhamId");
CREATE INDEX "ix_tblDotNamKhoa_tblKhoaPhongId" ON "tblDotNamKhoa"("tblKhoaPhongId");
CREATE INDEX "ix_tblDotNamKhoa_tblYeuCauNhapVienId" ON "tblDotNamKhoa"("tblYeuCauNhapVienId");
CREATE INDEX "ix_tblDotNamKhoa_nguoiTiepNhanId" ON "tblDotNamKhoa"("nguoiTiepNhanId");
COMMENT ON TABLE "tblDotNamKhoa" IS 'Một giai đoạn người bệnh điều trị ở một khoa.';

CREATE TABLE "tblLuotNamGiuong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblDotNamKhoaId" uuid NOT NULL REFERENCES "tblDotNamKhoa"("id"),
  "tblGiuongId" uuid NOT NULL REFERENCES "tblGiuong"("id"),
  "gioVao" timestamptz NOT NULL,
  "gioRa" timestamptz,
  "namGhep" boolean NOT NULL,
  "lyDoNamGhep" text,
  "soNgayGiuong" numeric(6,2),
  "lyDoSuaMoc" text,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblLuotNamGiuong_tblDotNamKhoaId" ON "tblLuotNamGiuong"("tblDotNamKhoaId");
CREATE INDEX "ix_tblLuotNamGiuong_tblGiuongId" ON "tblLuotNamGiuong"("tblGiuongId");
COMMENT ON TABLE "tblLuotNamGiuong" IS 'Một lần người bệnh nằm một giường (lớp trung gian Đợt nằm khoa – Giường).';

CREATE TABLE "tblYeuCauChuyenKhoa" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblDotNamKhoaId" uuid NOT NULL REFERENCES "tblDotNamKhoa"("id"),
  "khoaDenId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "lyDo" text NOT NULL,
  "tinhTrang" text NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "nguoiChiDinhId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "thoiGianNhan" timestamptz,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblYeuCauChuyenKhoa_trangThai" CHECK ("trangThai" IN ('CHO_NHAN', 'DA_NHAN', 'DA_HUY'))
);
CREATE INDEX "ix_tblYeuCauChuyenKhoa_tblDotNamKhoaId" ON "tblYeuCauChuyenKhoa"("tblDotNamKhoaId");
CREATE INDEX "ix_tblYeuCauChuyenKhoa_khoaDenId" ON "tblYeuCauChuyenKhoa"("khoaDenId");
CREATE INDEX "ix_tblYeuCauChuyenKhoa_nguoiChiDinhId" ON "tblYeuCauChuyenKhoa"("nguoiChiDinhId");
CREATE INDEX "ix_tblYeuCauChuyenKhoa_nguoiNhanId" ON "tblYeuCauChuyenKhoa"("nguoiNhanId");
COMMENT ON TABLE "tblYeuCauChuyenKhoa" IS 'Chỉ định chuyển khoa và việc khoa đến nhận.';

CREATE TABLE "tblLanVeSinh" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblGiuongId" uuid NOT NULL REFERENCES "tblGiuong"("id"),
  "batDau" timestamptz NOT NULL,
  "ketThuc" timestamptz,
  "nguoiLam" varchar(200),
  "nguoiGhiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ghiChu" varchar(300),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblLanVeSinh_tblGiuongId" ON "tblLanVeSinh"("tblGiuongId");
CREATE INDEX "ix_tblLanVeSinh_nguoiGhiId" ON "tblLanVeSinh"("nguoiGhiId");
COMMENT ON TABLE "tblLanVeSinh" IS 'Một lần vệ sinh giường.';

CREATE TABLE "tblLanBaoTriGiuong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblGiuongId" uuid NOT NULL REFERENCES "tblGiuong"("id"),
  "lyDo" text NOT NULL,
  "batDau" timestamptz NOT NULL,
  "ngayDuKienXong" date,
  "ketThuc" timestamptz,
  "nguoiKhoaId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiMoId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblLanBaoTriGiuong_tblGiuongId" ON "tblLanBaoTriGiuong"("tblGiuongId");
CREATE INDEX "ix_tblLanBaoTriGiuong_nguoiKhoaId" ON "tblLanBaoTriGiuong"("nguoiKhoaId");
CREATE INDEX "ix_tblLanBaoTriGiuong_nguoiMoId" ON "tblLanBaoTriGiuong"("nguoiMoId");
COMMENT ON TABLE "tblLanBaoTriGiuong" IS 'Một lần khóa giường để sửa, khử khuẩn và mở lại.';

CREATE TABLE "tblGiuGiuong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblGiuongId" uuid NOT NULL REFERENCES "tblGiuong"("id"),
  "tblYeuCauNhapVienId" uuid REFERENCES "tblYeuCauNhapVien"("id"),
  "tblYeuCauChuyenKhoaId" uuid REFERENCES "tblYeuCauChuyenKhoa"("id"),
  "thoiGianGiu" timestamptz NOT NULL,
  "hanGiu" timestamptz NOT NULL,
  "lyDo" varchar(300),
  "trangThai" varchar(30) NOT NULL,
  "nguoiGiuId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGiuGiuong_trangThai" CHECK ("trangThai" IN ('DANG_GIU', 'DA_DUNG', 'HET_HAN', 'DA_HUY'))
);
CREATE INDEX "ix_tblGiuGiuong_tblGiuongId" ON "tblGiuGiuong"("tblGiuongId");
CREATE INDEX "ix_tblGiuGiuong_tblYeuCauNhapVienId" ON "tblGiuGiuong"("tblYeuCauNhapVienId");
CREATE INDEX "ix_tblGiuGiuong_tblYeuCauChuyenKhoaId" ON "tblGiuGiuong"("tblYeuCauChuyenKhoaId");
CREATE INDEX "ix_tblGiuGiuong_nguoiGiuId" ON "tblGiuGiuong"("nguoiGiuId");
COMMENT ON TABLE "tblGiuGiuong" IS 'Một lần giữ giường cho người bệnh sắp vào khoa.';

CREATE TABLE "tblDuBaoGiuongTrong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblKhoaPhongId" uuid NOT NULL REFERENCES "tblKhoaPhong"("id"),
  "tblLoaiGiuongId" uuid NOT NULL REFERENCES "tblLoaiGiuong"("id"),
  "ngayDuBao" date NOT NULL,
  "khoangDuBao" varchar(20) NOT NULL,
  "soGiuongTrong" integer NOT NULL,
  "canDuoi" integer,
  "canTren" integer,
  "soThucTe" integer,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblDuBaoGiuongTrong_tblKhoaPhongId" ON "tblDuBaoGiuongTrong"("tblKhoaPhongId");
CREATE INDEX "ix_tblDuBaoGiuongTrong_tblLoaiGiuongId" ON "tblDuBaoGiuongTrong"("tblLoaiGiuongId");
COMMENT ON TABLE "tblDuBaoGiuongTrong" IS 'Số giường dự kiến trống theo khoa, loại giường do Dịch vụ AI tính.';

-- ---------------------------------------------------------------------
-- Module IOT - Theo dõi sinh hiệu qua thiết bị
-- ---------------------------------------------------------------------

CREATE TABLE "tblThietBi" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "maThietBi" varchar(20) NOT NULL UNIQUE,
  "soSeri" varchar(50) NOT NULL UNIQUE,
  "loai" varchar(30) NOT NULL,
  "hang" varchar(100),
  "chuanKetNoi" varchar(30) NOT NULL,
  "tblKhoaPhongId" uuid REFERENCES "tblKhoaPhong"("id"),
  "trangThai" varchar(30) NOT NULL,
  "lanTinHieuCuoi" timestamptz,
  "hanKiemDinh" date,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblThietBi_loai" CHECK ("loai" IN ('MONITOR', 'SPO2', 'HUYET_AP', 'NHIET_DO', 'KHAC')),
  CONSTRAINT "ck_tblThietBi_chuanKetNoi" CHECK ("chuanKetNoi" IN ('HL7_FHIR', 'HL7_V2', 'RIENG')),
  CONSTRAINT "ck_tblThietBi_trangThai" CHECK ("trangThai" IN ('SAN_SANG', 'DANG_GAN', 'HONG', 'BAO_TRI', 'NGUNG_DUNG'))
);
CREATE INDEX "ix_tblThietBi_tblKhoaPhongId" ON "tblThietBi"("tblKhoaPhongId");
COMMENT ON TABLE "tblThietBi" IS 'Máy theo dõi đầu giường.';

CREATE TABLE "tblGanThietBi" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblThietBiId" uuid NOT NULL REFERENCES "tblThietBi"("id"),
  "tblGiuongId" uuid NOT NULL REFERENCES "tblGiuong"("id"),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "batDau" timestamptz NOT NULL,
  "ketThuc" timestamptz,
  "nguoiGanId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "lyDoGo" varchar(300),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblGanThietBi_tblThietBiId" ON "tblGanThietBi"("tblThietBiId");
CREATE INDEX "ix_tblGanThietBi_tblGiuongId" ON "tblGanThietBi"("tblGiuongId");
CREATE INDEX "ix_tblGanThietBi_tblNguoiBenhId" ON "tblGanThietBi"("tblNguoiBenhId");
CREATE INDEX "ix_tblGanThietBi_nguoiGanId" ON "tblGanThietBi"("nguoiGanId");
COMMENT ON TABLE "tblGanThietBi" IS 'Một lần gán thiết bị cho giường, người bệnh.';

CREATE TABLE "tblSoDo" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblGanThietBiId" uuid NOT NULL REFERENCES "tblGanThietBi"("id"),
  "thoiDiem" timestamptz NOT NULL,
  "chiSo" varchar(30) NOT NULL,
  "giaTri" numeric(8,2) NOT NULL,
  "donVi" varchar(20) NOT NULL,
  "trangThai" varchar(30) NOT NULL,
  "daXacNhan" boolean NOT NULL,
  "nguoiXacNhanId" uuid REFERENCES "tblNhanVien"("id"),
  "tblSinhHieuId" uuid UNIQUE REFERENCES "tblSinhHieu"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblSoDo_chiSo" CHECK ("chiSo" IN ('NHIP_TIM', 'SPO2', 'HUYET_AP_TAM_THU', 'HUYET_AP_TAM_TRUONG', 'NHIET_DO', 'NHIP_THO')),
  CONSTRAINT "ck_tblSoDo_trangThai" CHECK ("trangThai" IN ('HOP_LE', 'LOI', 'MAT_TIN_HIEU'))
);
CREATE INDEX "ix_tblSoDo_tblGanThietBiId" ON "tblSoDo"("tblGanThietBiId");
CREATE INDEX "ix_tblSoDo_nguoiXacNhanId" ON "tblSoDo"("nguoiXacNhanId");
CREATE INDEX "ix_tblSoDo_tblSinhHieuId" ON "tblSoDo"("tblSinhHieuId");
COMMENT ON TABLE "tblSoDo" IS 'Một số đo thiết bị gửi về.';

CREATE TABLE "tblBoNguong" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblKhoaPhongId" uuid REFERENCES "tblKhoaPhong"("id"),
  "nhomNguoiBenh" varchar(100) NOT NULL,
  "chiSo" varchar(30) NOT NULL,
  "nguongThap" numeric(8,2),
  "nguongCao" numeric(8,2),
  "thoiGianCho" integer NOT NULL,
  "soQuyetDinh" varchar(50) NOT NULL,
  "ngayHieuLuc" date NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblBoNguong_chiSo" CHECK ("chiSo" IN ('NHIP_TIM', 'SPO2', 'HUYET_AP_TAM_THU', 'HUYET_AP_TAM_TRUONG', 'NHIET_DO', 'NHIP_THO'))
);
CREATE INDEX "ix_tblBoNguong_tblKhoaPhongId" ON "tblBoNguong"("tblKhoaPhongId");
COMMENT ON TABLE "tblBoNguong" IS 'Bộ ngưỡng cảnh báo theo nhóm người bệnh đã được duyệt.';

CREATE TABLE "tblNguongRieng" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblGanThietBiId" uuid NOT NULL REFERENCES "tblGanThietBi"("id"),
  "chiSo" varchar(30) NOT NULL,
  "nguongThap" numeric(8,2),
  "nguongCao" numeric(8,2),
  "lyDo" text NOT NULL,
  "denNgay" date,
  "nguoiChinhId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblNguongRieng_chiSo" CHECK ("chiSo" IN ('NHIP_TIM', 'SPO2', 'HUYET_AP_TAM_THU', 'HUYET_AP_TAM_TRUONG', 'NHIET_DO', 'NHIP_THO'))
);
CREATE INDEX "ix_tblNguongRieng_tblGanThietBiId" ON "tblNguongRieng"("tblGanThietBiId");
CREATE INDEX "ix_tblNguongRieng_nguoiChinhId" ON "tblNguongRieng"("nguoiChinhId");
COMMENT ON TABLE "tblNguongRieng" IS 'Ngưỡng bác sĩ chỉnh cho một người bệnh.';

CREATE TABLE "tblLuotPhatCanhBao" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblCanhBaoId" uuid NOT NULL REFERENCES "tblCanhBao"("id"),
  "capNhan" varchar(30) NOT NULL,
  "nguoiNhanId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "thoiGianGui" timestamptz NOT NULL,
  "thoiGianNhan" timestamptz,
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblLuotPhatCanhBao_capNhan" CHECK ("capNhan" IN ('DIEU_DUONG', 'BAC_SI_TRUC', 'TRUONG_KHOA')),
  CONSTRAINT "ck_tblLuotPhatCanhBao_trangThai" CHECK ("trangThai" IN ('DA_GUI', 'DA_NHAN', 'QUA_HAN'))
);
CREATE INDEX "ix_tblLuotPhatCanhBao_tblCanhBaoId" ON "tblLuotPhatCanhBao"("tblCanhBaoId");
CREATE INDEX "ix_tblLuotPhatCanhBao_nguoiNhanId" ON "tblLuotPhatCanhBao"("nguoiNhanId");
COMMENT ON TABLE "tblLuotPhatCanhBao" IS 'Một lần phát, chuyển cấp, nhận cảnh báo.';

CREATE TABLE "tblSuCoTinHieu" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblThietBiId" uuid NOT NULL REFERENCES "tblThietBi"("id"),
  "batDau" timestamptz NOT NULL,
  "ketThuc" timestamptz,
  "nguyenNhan" varchar(300),
  "nguoiXuLyId" uuid REFERENCES "tblNhanVien"("id"),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0
);
CREATE INDEX "ix_tblSuCoTinHieu_tblThietBiId" ON "tblSuCoTinHieu"("tblThietBiId");
CREATE INDEX "ix_tblSuCoTinHieu_nguoiXuLyId" ON "tblSuCoTinHieu"("nguoiXuLyId");
COMMENT ON TABLE "tblSuCoTinHieu" IS 'Một lần mất tín hiệu hoặc số đo lỗi.';

CREATE TABLE "tblGoiYAI" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblNguoiBenhId" uuid NOT NULL REFERENCES "tblNguoiBenh"("id"),
  "xuHuong" text NOT NULL,
  "mucTinCay" numeric(5,2) NOT NULL,
  "ketQuaXem" varchar(30),
  "nguoiXemId" uuid REFERENCES "tblNhanVien"("id"),
  "thoiGian" timestamptz NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblGoiYAI_ketQuaXem" CHECK ("ketQuaXem" IN ('XAC_NHAN', 'BO_QUA'))
);
CREATE INDEX "ix_tblGoiYAI_tblNguoiBenhId" ON "tblGoiYAI"("tblNguoiBenhId");
CREATE INDEX "ix_tblGoiYAI_nguoiXemId" ON "tblGoiYAI"("nguoiXemId");
COMMENT ON TABLE "tblGoiYAI" IS 'Gợi ý bất thường của AI cho một người bệnh.';

CREATE TABLE "tblPhieuBaoTri" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblThietBiId" uuid NOT NULL REFERENCES "tblThietBi"("id"),
  "loai" varchar(30) NOT NULL,
  "moTa" text NOT NULL,
  "nguoiBaoId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "nguoiSuaId" uuid REFERENCES "tblNhanVien"("id"),
  "ketQua" text,
  "thoiGianXong" timestamptz,
  "trangThai" varchar(30) NOT NULL,
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblPhieuBaoTri_loai" CHECK ("loai" IN ('BAO_HONG', 'BAO_TRI_DINH_KY')),
  CONSTRAINT "ck_tblPhieuBaoTri_trangThai" CHECK ("trangThai" IN ('MOI', 'DANG_SUA', 'DA_XONG'))
);
CREATE INDEX "ix_tblPhieuBaoTri_tblThietBiId" ON "tblPhieuBaoTri"("tblThietBiId");
CREATE INDEX "ix_tblPhieuBaoTri_nguoiBaoId" ON "tblPhieuBaoTri"("nguoiBaoId");
CREATE INDEX "ix_tblPhieuBaoTri_nguoiSuaId" ON "tblPhieuBaoTri"("nguoiSuaId");
COMMENT ON TABLE "tblPhieuBaoTri" IS 'Báo hỏng và kết quả bảo trì thiết bị.';

CREATE TABLE "tblKiemDinhThietBi" (
  "id" uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  "tblThietBiId" uuid NOT NULL REFERENCES "tblThietBi"("id"),
  "loai" varchar(30) NOT NULL,
  "ngayThucHien" date NOT NULL,
  "donViThucHien" varchar(200) NOT NULL,
  "soBienBan" varchar(50) NOT NULL,
  "ketQua" varchar(30) NOT NULL,
  "hanTiepTheo" date NOT NULL,
  "nguoiGhiId" uuid NOT NULL REFERENCES "tblNhanVien"("id"),
  "fileChungNhan" varchar(500),
  "ngayTao" timestamptz NOT NULL DEFAULT now(),
  "nguoiTao" uuid,
  "ngaySua" timestamptz,
  "nguoiSua" uuid,
  "phienBan" integer NOT NULL DEFAULT 0,
  CONSTRAINT "ck_tblKiemDinhThietBi_loai" CHECK ("loai" IN ('KIEM_DINH', 'HIEU_CHUAN')),
  CONSTRAINT "ck_tblKiemDinhThietBi_ketQua" CHECK ("ketQua" IN ('DAT', 'KHONG_DAT'))
);
CREATE INDEX "ix_tblKiemDinhThietBi_tblThietBiId" ON "tblKiemDinhThietBi"("tblThietBiId");
CREATE INDEX "ix_tblKiemDinhThietBi_nguoiGhiId" ON "tblKiemDinhThietBi"("nguoiGhiId");
COMMENT ON TABLE "tblKiemDinhThietBi" IS 'Một lần kiểm định, hiệu chuẩn định kỳ thiết bị.';

-- [Flyway wrapper] removed outer COMMIT;
