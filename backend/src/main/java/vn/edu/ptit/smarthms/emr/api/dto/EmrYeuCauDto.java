package vn.edu.ptit.smarthms.emr.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.edu.ptit.smarthms.emr.domain.BienBanGiaoCa;
import vn.edu.ptit.smarthms.emr.domain.ChanDoan;
import vn.edu.ptit.smarthms.emr.domain.ChiDinhCLS;
import vn.edu.ptit.smarthms.emr.domain.KetQuaCLS;
import vn.edu.ptit.smarthms.emr.domain.LuotKham;
import vn.edu.ptit.smarthms.emr.domain.PhieuChamSoc;
import vn.edu.ptit.smarthms.emr.domain.SinhHieu;
import vn.edu.ptit.smarthms.emr.domain.YLenh;
import vn.edu.ptit.smarthms.emr.domain.YeuCauNhapVien;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Tập hợp các DTO *YeuCau cho toàn bộ 36 Use Case của module EMR
 */
public final class EmrYeuCauDto {

    private EmrYeuCauDto() {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu mở lượt khám cho người bệnh (UC-EMR-02)
     */
    public record MoLuotKhamYeuCau(
        @NotNull(message = "Vui lòng chọn người bệnh") UUID nguoiBenhId,
        @NotNull(message = "Vui lòng chọn khoa/phòng tiếp nhận") UUID khoaPhongId,
        @NotNull(message = "Vui lòng chọn bác sĩ phụ trách") UUID bacSiPhuTrachId,
        @NotNull(message = "Vui lòng chọn loại lượt khám") LuotKham.LoaiLuotKham loaiLuotKham,
        @NotBlank(message = "Vui lòng nhập lý do đến khám") String lyDoDenKham,
        Boolean moPhongLoiBhytVneId
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu cập nhật trạng thái lượt khám: gọi vào, hoàn tất CLS, vắng, hủy (UC-EMR-03)
     */
    public record CapNhatTrangThaiLuotKhamYeuCau(
        @NotNull(message = "Vui lòng chọn trạng thái mới") LuotKham.TrangThai trangThaiMoi,
        String lyDoHuy,
        Integer phienBan
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu ghi sinh hiệu mới hoặc đánh dấu nhập lại (UC-EMR-04)
     */
    public record GhiSinhHieuYeuCau(
        Integer mach,
        BigDecimal nhietDo,
        Integer huyetApTamThu,
        Integer huyetApTamTruong,
        Integer nhipTho,
        Integer spO2,
        BigDecimal canNang,
        BigDecimal chieuCao,
        SinhHieu.Nguon nguon,
        UUID thayTheSinhHieuId,
        String lyDoNhapLai
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu lưu bệnh sử, khám lâm sàng thành phiên bản bệnh án mới (UC-EMR-06)
     */
    public record LuuBenhSuKhamYeuCau(
        String lyDoVaoVien,
        @NotBlank(message = "Vui lòng nhập bệnh sử") String benhSu,
        String tienSuBanThan,
        String tienSuGiaDinh,
        String khamToanThan,
        String khamBoPhan,
        String tomTatLamSang
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu ghi chẩn đoán gắn mã ICD-10 (UC-EMR-07)
     */
    public record GhiChanDoanYeuCau(
        @NotNull(message = "Vui lòng chọn mã ICD-10") UUID icd10Id,
        @NotNull(message = "Vui lòng chọn loại chẩn đoán") ChanDoan.LoaiChanDoan loaiChanDoan,
        String ghiChu
    ) {}

    public record HuyChanDoanYeuCau(
        @NotBlank(message = "Vui lòng nhập lý do hủy chẩn đoán") String lyDo
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu gợi ý mã ICD-10 tất định từ bệnh sử và chọn mã (UC-EMR-36)
     */
    public record GoiYIcdYeuCau(
        @NotBlank(message = "Vui lòng nhập nội dung bệnh sử / triệu chứng để gợi ý ICD-10") String vanBanLamSang
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu tạo chỉ định cận lâm sàng (UC-EMR-10)
     */
    public record TaoChiDinhClsYeuCau(
        @NotNull(message = "Vui lòng chọn dịch vụ kỹ thuật") UUID dichVuId,
        @NotNull(message = "Vui lòng chọn khoa thực hiện") UUID khoaThucHienId,
        @NotNull(message = "Vui lòng chọn loại chỉ định") ChiDinhCLS.LoaiChiDinh loaiChiDinh,
        Boolean guiNgay,
        Boolean moPhongLoiKetNoi
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu hủy chỉ định cận lâm sàng khi chưa thực hiện (UC-EMR-11)
     */
    public record HuyChiDinhClsYeuCau(
        @NotBlank(message = "Vui lòng nhập lý do hủy chỉ định") String lyDoHuy
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu cập nhật tiến độ thực hiện CLS tại khoa Cận lâm sàng (UC-EMR-12)
     */
    public record CapNhatTienDoClsYeuCau(
        @NotNull(message = "Vui lòng chọn trạng thái tiến độ") ChiDinhCLS.TrangThai trangThaiMoi
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu trả kết quả cận lâm sàng hoặc đính chính tạo phiên bản mới (UC-EMR-13)
     */
    public record TraKetQuaClsYeuCau(
        Map<String, Object> chiSo,
        @NotBlank(message = "Vui lòng nhập kết luận cận lâm sàng") String ketLuan,
        String fileDinhKem,
        KetQuaCLS.Nguon nguon,
        Boolean ketQuaNguyKich,
        String chiSoNguyKich,
        String nguongNguyKich,
        String lyDoSua,
        Boolean moPhongLoiKetNoi
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: DTO xác nhận cảnh báo kết quả CLS nguy kịch tách biệt theo DEV-002 (UC-EMR-15)
     */
    public record XacNhanCanhBaoKetQuaYeuCau(
        @NotBlank(message = "Vui lòng nhập hướng xử trí cảnh báo CLS nguy kịch") String huongXuTriKetQua
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: DTO xử lý cảnh báo sinh hiệu bất thường hạn 10 phút (UC-EMR-25, DEV-002)
     */
    public record XuLyCanhBaoSinhHieuYeuCau(
        @NotBlank(message = "Vui lòng nhập đánh giá và cách xử lý sinh hiệu bất thường") String cachXuLySinhHieu,
        Boolean daBaoBacSiTruc
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu lập đơn thuốc gồm danh sách dòng thuốc (UC-EMR-16)
     */
    public record DongThuocYeuCau(
        @NotNull(message = "Vui lòng chọn thuốc") UUID thuocId,
        @NotBlank(message = "Vui lòng nhập liều mỗi lần") String lieuMoiLan,
        @NotNull(message = "Vui lòng nhập số lần mỗi ngày") @Min(value = 1, message = "Số lần mỗi ngày phải >= 1") Integer soLanMoiNgay,
        @NotNull(message = "Vui lòng nhập số ngày dùng thuốc") @Min(value = 1, message = "Số ngày phải >= 1") Integer soNgay,
        @NotBlank(message = "Vui lòng nhập cách dùng") String cachDung,
        @NotNull(message = "Vui lòng nhập số lượng thuốc") @Min(value = 1, message = "Số lượng phải >= 1") Integer soLuong,
        String lyDoGiuDiUng
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu lập đơn thuốc ngoại trú (UC-EMR-16)
     */
    public record LapDonThuocYeuCau(
        @NotEmpty(message = "Đơn thuốc phải có ít nhất 1 thuốc") @Valid List<DongThuocYeuCau> danhSachThuoc
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu ký phát hành đơn thuốc kèm re-auth mô phỏng ký điện tử (UC-EMR-17)
     */
    public record PhatHanhDonThuocYeuCau(
        @NotBlank(message = "Vui lòng nhập mật khẩu xác nhận chữ ký điện tử") String matKhauXacNhan,
        Boolean moPhongLoiLienThong,
        Boolean dungFallbackThuCong
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu hủy đơn thuốc kèm lý do (UC-EMR-18)
     */
    public record HuyDonThuocYeuCau(
        @NotBlank(message = "Vui lòng nhập lý do hủy đơn thuốc") String lyDoHuy
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu kết thúc lượt khám ngoại trú (UC-EMR-19)
     */
    public record KetThucLuotKhamYeuCau(
        @NotBlank(message = "Vui lòng nhập kết luận khám bệnh") String ketLuan,
        LocalDate henTaiKham
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu chỉ định nhập viện, chuyển thông tin sang khoa nội trú (UC-EMR-20)
     */
    public record ChiDinhNhapVienYeuCau(
        @NotNull(message = "Vui lòng chọn khoa tiếp nhận nội trú") UUID khoaNoiTruId,
        @NotNull(message = "Vui lòng chọn mức độ nhập viện") YeuCauNhapVien.MucDo mucDo,
        @NotBlank(message = "Vui lòng nhập chẩn đoán sơ bộ khi nhập viện") String chanDoanSoBo
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu ra y lệnh điều trị nội trú và tự sinh lịch thực hiện (UC-EMR-21)
     */
    public record RaYLenhYeuCau(
        @NotNull(message = "Vui lòng chọn loại y lệnh") YLenh.LoaiYLenh loaiYLenh,
        UUID thuocId,
        @NotBlank(message = "Vui lòng nhập nội dung y lệnh") String noiDung,
        @NotBlank(message = "Vui lòng nhập tần suất thực hiện") String tanSuat,
        String dienBien,
        @NotNull(message = "Vui lòng nhập số lần dự kiến") @Min(value = 1, message = "Số lần dự kiến phải >= 1") Integer soLanDuKien,
        @NotNull(message = "Vui lòng nhập khoảng cách giờ") @Min(value = 1, message = "Khoảng cách giờ phải >= 1") Integer khoangCachGio,
        Boolean kyNgay
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu tạo hoặc ký hội chẩn ca bệnh khó (UC-EMR-22)
     */
    public record HoiChanYeuCau(
        @NotBlank(message = "Vui lòng nhập lý do hội chẩn") String lyDoHoiChan,
        String thanhPhan,
        String ketLuan,
        String huongXuTri,
        Boolean kyKetLuan
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu điều dưỡng xác nhận thực hiện y lệnh theo giờ (UC-EMR-23)
     */
    public record XacNhanYLenhYeuCau(
        @NotNull(message = "Vui lòng xác định đã thực hiện y lệnh hay không") Boolean daThucHien,
        String lyDoKhongThucHien
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu điều dưỡng ghi phiếu chăm sóc theo Thông tư 32/2023 (UC-EMR-24)
     */
    public record GhiPhieuChamSocYeuCau(
        @NotNull(message = "Vui lòng chọn cấp chăm sóc") PhieuChamSoc.CapChamSoc capChamSoc,
        @NotBlank(message = "Vui lòng nhập nhận định") String nhanDinh,
        @NotBlank(message = "Vui lòng nhập can thiệp điều dưỡng") String canThiep,
        @NotBlank(message = "Vui lòng nhập đánh giá đáp ứng") String danhGia
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu lập biên bản giao ca điều dưỡng (UC-EMR-26)
     */
    public record DongGiaoCaYeuCau(
        @NotNull(message = "Vui lòng chọn lượt khám người bệnh") UUID luotKhamId,
        String tinhTrang,
        String luuY,
        Boolean canHoiLai
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu tạo biên bản giao ca theo khoa và ca trực (UC-EMR-26)
     */
    public record LapGiaoCaYeuCau(
        @NotNull(message = "Vui lòng chọn khoa/phòng giao ca") UUID khoaPhongId,
        @NotNull(message = "Vui lòng chọn ca trực") BienBanGiaoCa.CaTruc caTruc,
        LocalDate ngay,
        Boolean guiBanGiao,
        @Valid List<DongGiaoCaYeuCau> danhSachNguoiBenh
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu lập giấy ra viện và tóm tắt bệnh án (UC-EMR-27)
     */
    public record LapGiayRaVienYeuCau(
        LocalDate ngayRaVien,
        @NotBlank(message = "Vui lòng nhập chẩn đoán ra viện") String chanDoanRaVien,
        @NotBlank(message = "Vui lòng nhập tóm tắt quá trình bệnh lý và diễn biến lâm sàng") String tomTatBenhAn,
        @NotBlank(message = "Vui lòng nhập phương pháp điều trị") String phuongPhapDieuTri,
        String loiDan,
        Boolean kyPhatHanh,
        String matKhauXacNhan
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu lập hoặc duyệt giấy chuyển tuyến cơ sở KCB (UC-EMR-28)
     */
    public record LapGiayChuyenTuyenYeuCau(
        @NotBlank(message = "Vui lòng nhập cơ sở KCB chuyển đến") String noiChuyenDen,
        @NotBlank(message = "Vui lòng nhập lý do chuyển tuyến") String lyDoChuyen,
        String tinhTrangKhiChuyen,
        String phuongTien,
        Boolean trinhDuyetNgay
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu trình ký hoặc duyệt/khóa bệnh án kèm re-auth ký điện tử (UC-EMR-29, 30)
     */
    public record KyDuyetBenhAnYeuCau(
        @NotNull(message = "Vui lòng chọn phê duyệt hoặc trả lại") Boolean pheDuyet,
        String yKienTraLai,
        @NotBlank(message = "Vui lòng nhập mật khẩu xác nhận chữ ký điện tử") String matKhauXacNhan,
        Integer phienBan
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu lập bản bổ sung sau khi bệnh án đã khóa (UC-EMR-31)
     */
    public record LapBanBoSungYeuCau(
        @NotBlank(message = "Vui lòng nhập nội dung bổ sung") String noiDung,
        @NotBlank(message = "Vui lòng nhập lý do lập bản bổ sung") String lyDo
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu xác nhận hoặc từ chối bản bổ sung bệnh án theo nguyên tắc bốn mắt V4 (UC-EMR-32)
     */
    public record XacNhanBanBoSungYeuCau(
        @NotNull(message = "Vui lòng chọn xác nhận hoặc từ chối bản bổ sung") Boolean pheDuyet,
        String lyDoTuChoi
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu đề nghị hoặc duyệt/thu hồi phiếu mượn hồ sơ bệnh án (UC-EMR-33)
     */
    public record TaoPhieuMuonYeuCau(
        @NotNull(message = "Vui lòng chọn bệnh án") UUID benhAnId,
        @NotBlank(message = "Vui lòng nhập lý do mượn bệnh án") String lyDoMuon,
        LocalDate hanTraDeNghi
    ) {}

    public record DeNghiGiaHanPhieuMuonYeuCau(
        @NotNull(message = "Vui lòng chọn hạn trả mới") LocalDate hanTraMoi,
        @NotBlank(message = "Vui lòng nhập lý do gia hạn") String lyDo
    ) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Yêu cầu mở hồ sơ khẩn cấp tạm thời T trong 4 giờ kèm re-auth (UC-EMR-34, DEV-004)
     */
    public record MoKhanCapYeuCau(
        @NotNull(message = "Vui lòng chọn lượt khám cần mở khẩn cấp") UUID luotKhamId,
        @NotBlank(message = "Vui lòng nhập lý do mở khẩn cấp")
        @Size(min = 10, message = "Lý do mở hồ sơ khẩn cấp phải từ 10 ký tự trở lên") String lyDo,
        @NotBlank(message = "Vui lòng nhập mật khẩu xác nhận") String matKhauXacNhan
    ) {}
}
