package vn.edu.ptit.smarthms.emr.api.dto;

import vn.edu.ptit.smarthms.emr.domain.BanBoSung;
import vn.edu.ptit.smarthms.emr.domain.BenhAn;
import vn.edu.ptit.smarthms.emr.domain.BienBanGiaoCa;
import vn.edu.ptit.smarthms.emr.domain.CanhBao;
import vn.edu.ptit.smarthms.emr.domain.ChanDoan;
import vn.edu.ptit.smarthms.emr.domain.ChiDinhCLS;
import vn.edu.ptit.smarthms.emr.domain.DichVu;
import vn.edu.ptit.smarthms.emr.domain.DonThuoc;
import vn.edu.ptit.smarthms.emr.domain.GiayChuyenTuyen;
import vn.edu.ptit.smarthms.emr.domain.GiayRaVien;
import vn.edu.ptit.smarthms.emr.domain.HoiChan;
import vn.edu.ptit.smarthms.emr.domain.KetQuaCLS;
import vn.edu.ptit.smarthms.emr.domain.LanThucHienYLenh;
import vn.edu.ptit.smarthms.emr.domain.LuotKham;
import vn.edu.ptit.smarthms.emr.domain.NguoiBenh;
import vn.edu.ptit.smarthms.emr.domain.PhieuChamSoc;
import vn.edu.ptit.smarthms.emr.domain.PhieuMuonBenhAn;
import vn.edu.ptit.smarthms.emr.domain.SinhHieu;
import vn.edu.ptit.smarthms.emr.domain.Thuoc;
import vn.edu.ptit.smarthms.emr.domain.YLenh;
import vn.edu.ptit.smarthms.emr.domain.YeuCauNhapVien;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Tập hợp các DTO *PhanHoi cho 36 Use Case module EMR và các tra cứu tích hợp tối thiểu
 */
public final class EmrPhanHoiDto {

    private EmrPhanHoiDto() {}

    public record BacSiTraCuuPhanHoi(
        UUID id,
        String maNhanVien,
        String hoTen,
        String tenKhoaPhong,
        String tenViTri,
        boolean coGiayPhepHopLe
    ) {}

    public record HoSoKhanCapTraCuuPhanHoi(
        UUID luotKhamId,
        String maLuotKham,
        String maNguoiBenh,
        String hoTenNguoiBenh,
        String tenKhoaPhong,
        LuotKham.TrangThai trangThai,
        OffsetDateTime thoiGianVao
    ) {}

    public record BenhAnTraCuuMuonPhanHoi(
        UUID benhAnId,
        String maBenhAn,
        String maLuotKham,
        String maNguoiBenh,
        String hoTenNguoiBenh,
        String tenKhoaPhong,
        BenhAn.TrangThai trangThai
    ) {}

    public record ThongBaoCanhBaoPhanHoi(
        UUID id,
        UUID canhBaoId,
        String maLuotKham,
        String loaiThongBao,
        String noiDung,
        OffsetDateTime thoiGianGui,
        boolean daDoc
    ) {}

    public record NguoiBenhTomTatPhanHoi(
        UUID id,
        String maNguoiBenh,
        String hoTen,
        LocalDate ngaySinh,
        NguoiBenh.GioiTinh gioiTinh,
        String soDinhDanh,
        String diaChi,
        String soDienThoai,
        String maTheBHYT,
        Integer mucHuongBHYT,
        List<String> canhBaoDiUng
    ) {}

    public record Icd10PhanHoi(
        UUID id,
        String maICD,
        String tenBenh,
        String chuong
    ) {}

    public record DichVuPhanHoi(
        UUID id,
        String maDichVu,
        String tenDichVu,
        DichVu.NhomDichVu nhomDichVu,
        boolean thuocDanhMucBHYT
    ) {}

    public record ThuocTraCuuPhanHoi(
        UUID id,
        String maThuoc,
        String hoatChat,
        String maHoatChat,
        String tenThuongMai,
        String hamLuong,
        String donViTinh,
        String duongDung,
        Thuoc.NhomKiemSoat nhomKiemSoat,
        Integer tonKhoKhaDung,
        String trangThaiTonKho
    ) {}

    public record LuotKhamTomTatPhanHoi(
        UUID id,
        String maLuotKham,
        UUID nguoiBenhId,
        String maNguoiBenh,
        String hoTenNguoiBenh,
        LocalDate ngaySinhNguoiBenh,
        UUID khoaPhongId,
        String tenKhoaPhong,
        UUID bacSiPhuTrachId,
        String tenBacSiPhuTrach,
        LuotKham.LoaiLuotKham loaiLuotKham,
        String lyDoDenKham,
        OffsetDateTime thoiGianVao,
        OffsetDateTime thoiGianKetThuc,
        LuotKham.TrangThai trangThai,
        String ketLuan,
        LocalDate henTaiKham,
        Integer phienBan
    ) {}

    public record SinhHieuPhanHoi(
        UUID id,
        OffsetDateTime thoiGianDo,
        Integer mach,
        BigDecimal nhietDo,
        Integer huyetApTamThu,
        Integer huyetApTamTruong,
        Integer nhipTho,
        Integer spO2,
        BigDecimal canNang,
        BigDecimal chieuCao,
        String tenNguoiDo,
        SinhHieu.Nguon nguon,
        boolean hopLe,
        String lyDoNhapLai
    ) {}

    public record ChanDoanPhanHoi(
        UUID id,
        UUID icd10Id,
        String maICD,
        String tenBenh,
        ChanDoan.LoaiChanDoan loaiChanDoan,
        ChanDoan.TrangThai trangThai,
        String ghiChu,
        OffsetDateTime thoiGianGhi,
        String tenBacSi
    ) {}

    public record GoiYIcdPhanHoi(
        UUID id,
        UUID icd10Id,
        String maICD,
        String tenBenh,
        int thuTu,
        BigDecimal mucTinCay,
        boolean duocChon,
        String ghiChuNguonMoPhong
    ) {}

    public record ChiDinhClsPhanHoi(
        UUID id,
        String maChiDinh,
        UUID luotKhamId,
        String maLuotKham,
        String hoTenNguoiBenh,
        UUID dichVuId,
        String maDichVu,
        String tenDichVu,
        UUID khoaThucHienId,
        String tenKhoaThucHien,
        ChiDinhCLS.LoaiChiDinh loaiChiDinh,
        ChiDinhCLS.TrangThai trangThai,
        String lyDoHuy,
        OffsetDateTime thoiGianGui,
        String tenBacSiChiDinh,
        String trangThaiKetNoiLisPacs
    ) {}

    public record KetQuaClsPhanHoi(
        UUID id,
        UUID chiDinhCLSId,
        String maChiDinh,
        String tenDichVu,
        int soPhienBan,
        Map<String, Object> chiSo,
        String ketLuan,
        String fileDinhKem,
        KetQuaCLS.TrangThai trangThai,
        String lyDoSua,
        OffsetDateTime thoiGianTra,
        String tenKyThuatVien,
        KetQuaCLS.Nguon nguon,
        boolean daDoc,
        String trangThaiKetNoiLis
    ) {}

    public record CanhBaoPhanHoi(
        UUID id,
        UUID luotKhamId,
        String maLuotKham,
        String hoTenNguoiBenh,
        String tenKhoaPhong,
        CanhBao.LoaiCanhBao loaiCanhBao,
        CanhBao.MucDo mucDo,
        String chiSoVuotNguong,
        String nguongCanhBao,
        String nguongNguyKich,
        OffsetDateTime thoiGianPhat,
        OffsetDateTime hanXacNhan,
        boolean quaHan,
        CanhBao.TrangThai trangThai,
        String tenNguoiXacNhan,
        String cachXuLy,
        OffsetDateTime thoiGianXacNhan,
        Boolean canBacSi
    ) {}

    public record DongThuocPhanHoi(
        UUID id,
        UUID thuocId,
        String maThuoc,
        String tenThuongMai,
        String hoatChat,
        String hamLuong,
        String donViTinh,
        String lieuMoiLan,
        int soLanMoiNgay,
        int soNgay,
        String cachDung,
        int soLuong,
        String lyDoGiuDiUng
    ) {}

    public record DonThuocPhanHoi(
        UUID id,
        String maDon,
        DonThuoc.TrangThai trangThai,
        OffsetDateTime thoiGianPhatHanh,
        String tenNguoiKy,
        String lyDoHuy,
        String trangThaiLienThongQuocGia,
        List<DongThuocPhanHoi> danhSachThuoc,
        String hashNoiDung
    ) {}

    public record YeuCauNhapVienPhanHoi(
        UUID id,
        String tenKhoaPhong,
        YeuCauNhapVien.MucDo mucDo,
        String chanDoanSoBo,
        YeuCauNhapVien.TrangThai trangThai,
        OffsetDateTime thoiGianChiDinh,
        String trangThaiDongBoAdm
    ) {}

    public record LanThucHienYLenhPhanHoi(
        UUID id,
        UUID yLenhId,
        String noiDungYLenh,
        OffsetDateTime gioDuKien,
        OffsetDateTime gioThucHien,
        String tenNguoiThucHien,
        LanThucHienYLenh.KetQua ketQua,
        String lyDoKhongThucHien
    ) {}

    public record YLenhPhanHoi(
        UUID id,
        YLenh.LoaiYLenh loaiYLenh,
        String tenThuoc,
        String noiDung,
        String tanSuat,
        String dienBien,
        YLenh.TrangThai trangThai,
        OffsetDateTime thoiGianKy,
        String tenBacSi,
        String lyDoNgung
    ) {}

    public record HoiChanPhanHoi(
        UUID id,
        String lyDoHoiChan,
        OffsetDateTime thoiGian,
        String thanhPhan,
        String ketLuan,
        String huongXuTri,
        String tenNguoiDeNghi,
        String tenNguoiChuTri,
        HoiChan.TrangThai trangThai,
        String hashNoiDung
    ) {}

    public record PhieuChamSocPhanHoi(
        UUID id,
        OffsetDateTime thoiGian,
        PhieuChamSoc.CapChamSoc capChamSoc,
        String nhanDinh,
        String canThiep,
        String danhGia,
        String tenNguoiGhi
    ) {}

    public record DongGiaoCaPhanHoi(
        UUID id,
        UUID luotKhamId,
        String maLuotKham,
        String hoTenNguoiBenh,
        String tinhTrang,
        String luuY,
        boolean canHoiLai
    ) {}

    public record BienBanGiaoCaPhanHoi(
        UUID id,
        UUID khoaPhongId,
        String tenKhoaPhong,
        BienBanGiaoCa.CaTruc caTruc,
        LocalDate ngay,
        String tenNguoiGiao,
        String tenNguoiNhan,
        BienBanGiaoCa.TrangThai trangThai,
        OffsetDateTime thoiGianNhan,
        List<DongGiaoCaPhanHoi> danhSachNguoiBenh
    ) {}

    public record GiayRaVienPhanHoi(
        UUID id,
        String soGiay,
        LocalDate ngayRaVien,
        String chanDoanRaVien,
        String tomTatBenhAn,
        String phuongPhapDieuTri,
        String loiDan,
        String tenNguoiKy,
        GiayRaVien.TrangThai trangThai,
        String hashNoiDung
    ) {}

    public record GiayChuyenTuyenPhanHoi(
        UUID id,
        String soGiay,
        String noiChuyenDen,
        String lyDoChuyen,
        String tinhTrangKhiChuyen,
        String phuongTien,
        UUID nguoiLapId,
        String tenNguoiLap,
        String tenNguoiDuyet,
        GiayChuyenTuyen.TrangThai trangThai,
        String hashNoiDung
    ) {}

    public record PhienBanBenhAnPhanHoi(
        UUID id,
        int soPhienBan,
        Map<String, Object> noiDung,
        String tenNguoiLuu,
        OffsetDateTime thoiGianLuu
    ) {}

    public record BanBoSungPhanHoi(
        UUID id,
        String noiDung,
        String lyDo,
        UUID nguoiLapId,
        String tenNguoiLap,
        BanBoSung.TrangThai trangThai,
        String tenNguoiXacNhan,
        OffsetDateTime thoiGianXacNhan,
        String lyDoTuChoi
    ) {}

    public record BenhAnChiTietPhanHoi(
        UUID id,
        String maBenhAn,
        UUID luotKhamId,
        String maLuotKham,
        String hoTenNguoiBenh,
        String tenKhoaPhong,
        BenhAn.TrangThai trangThai,
        UUID nguoiLapId,
        String tenNguoiLap,
        String tenNguoiDuyet,
        OffsetDateTime thoiGianTrinh,
        OffsetDateTime thoiGianKhoa,
        String yKienTraLai,
        List<PhienBanBenhAnPhanHoi> phienBan,
        List<BanBoSungPhanHoi> banBoSung,
        String hashNoiDung,
        Integer phienBanKhoa
    ) {}

    public record PhieuMuonPhanHoi(
        UUID id,
        UUID benhAnId,
        String maBenhAn,
        String hoTenNguoiBenh,
        UUID nguoiMuonId,
        String tenNguoiMuon,
        String lyDoMuon,
        LocalDate ngayMuon,
        LocalDate hanTra,
        LocalDate ngayTra,
        boolean quaHanTra,
        PhieuMuonBenhAn.TrangThai trangThai,
        String tenNguoiDuyet,
        String lyDoTuChoi,
        LocalDate hanTraGiaHanDeNghi,
        String lyDoGiaHan,
        String trangThaiGiaHan
    ) {}

    public record QuyenKhanCapPhanHoi(
        UUID id,
        UUID luotKhamId,
        String maLuotKham,
        UUID nguoiBenhId,
        String hoTenNguoiBenh,
        String tenBacSi,
        String lyDo,
        OffsetDateTime thoiGianCap,
        OffsetDateTime thoiGianHetHan,
        boolean conHieuLuc,
        boolean daHauKiem,
        String tenNguoiHauKiem
    ) {}

    public record LuotKhamHoSoChiTietPhanHoi(
        LuotKhamTomTatPhanHoi luotKham,
        NguoiBenhTomTatPhanHoi nguoiBenh,
        List<SinhHieuPhanHoi> sinhHieu,
        List<ChanDoanPhanHoi> chanDoan,
        List<GoiYIcdPhanHoi> goiYIcd,
        List<ChiDinhClsPhanHoi> chiDinhCls,
        List<KetQuaClsPhanHoi> ketQuaCls,
        List<CanhBaoPhanHoi> canhBao,
        List<DonThuocPhanHoi> donThuoc,
        List<YLenhPhanHoi> yLenh,
        List<LanThucHienYLenhPhanHoi> lichThucHienYLenh,
        List<HoiChanPhanHoi> hoiChan,
        List<PhieuChamSocPhanHoi> phieuChamSoc,
        List<YeuCauNhapVienPhanHoi> yeuCauNhapVien,
        GiayRaVienPhanHoi giayRaVien,
        List<GiayChuyenTuyenPhanHoi> giayChuyenTuyen,
        BenhAnChiTietPhanHoi benhAn,
        List<LuotKhamTomTatPhanHoi> lichSuKhamTruoc
    ) {}
}
