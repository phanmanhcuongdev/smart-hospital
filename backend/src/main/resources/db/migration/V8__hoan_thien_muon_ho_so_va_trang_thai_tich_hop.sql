-- Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
-- Mục đích: Bổ sung vòng đời mượn hồ sơ và trạng thái tích hợp BIL/APT/SCH trên các bảng hiện có (Prompt 5–6)
ALTER TABLE smarthms."tblPhieuMuonBenhAn"
    ADD COLUMN "lyDoTuChoi" text,
    ADD COLUMN "hanTraGiaHanDeNghi" date,
    ADD COLUMN "lyDoGiaHan" text,
    ADD COLUMN "trangThaiGiaHan" varchar(20);

ALTER TABLE smarthms."tblLuotKham"
    ADD COLUMN "bilTrangThaiDongBo" varchar(20) NOT NULL DEFAULT 'CHUA_TAO',
    ADD COLUMN "bilPayload" jsonb,
    ADD COLUMN "bilSoLanThu" integer NOT NULL DEFAULT 0,
    ADD COLUMN "aptTrangThaiDongBo" varchar(20) NOT NULL DEFAULT 'CHUA_TAO',
    ADD COLUMN "aptPayload" jsonb,
    ADD COLUMN "aptSoLanThu" integer NOT NULL DEFAULT 0;

ALTER TABLE smarthms."tblSuKienNhanSu"
    ADD COLUMN "schTrangThaiGui" varchar(20) NOT NULL DEFAULT 'CHO_GUI',
    ADD COLUMN "schNoiDung" jsonb,
    ADD COLUMN "schSoLanThu" integer NOT NULL DEFAULT 0;
