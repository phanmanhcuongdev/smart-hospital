package vn.edu.ptit.smarthms.emr.api;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.ptit.smarthms.common.api.ApiPhanHoi;
import vn.edu.ptit.smarthms.common.api.TrangPhanHoi;
import vn.edu.ptit.smarthms.emr.api.dto.EmrPhanHoiDto;
import vn.edu.ptit.smarthms.emr.api.dto.EmrYeuCauDto;
import vn.edu.ptit.smarthms.emr.domain.CanhBao;
import vn.edu.ptit.smarthms.emr.domain.ChiDinhCLS;
import vn.edu.ptit.smarthms.emr.service.CanLamSangDonThuocService;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Controller chỉ định & kết quả CLS, cảnh báo nguy kịch 30p/sinh hiệu 10p và đơn thuốc ngoại trú (UC-EMR-10..18, 25)
 */
@RestController
@RequestMapping("/api/emr")
public class CanLamSangDonThuocEmrController {

    private final CanLamSangDonThuocService clsDonThuocService;

    public CanLamSangDonThuocEmrController(CanLamSangDonThuocService clsDonThuocService) {
        this.clsDonThuocService = clsDonThuocService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo chỉ định cận lâm sàng (UC-EMR-10)
     */
    @PostMapping("/luot-kham/{id}/chi-dinh-cls")
    public ApiPhanHoi<EmrPhanHoiDto.ChiDinhClsPhanHoi> taoChiDinh(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.TaoChiDinhClsYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Tạo chỉ định cận lâm sàng thành công.", clsDonThuocService.taoChiDinh(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kích hoạt luồng nhập tay fallback khi chỉ định CLS lỗi kết nối LIS/PACS (UC-EMR-10, TD-ISS-05)
     */
    @PostMapping("/chi-dinh/{id}/fallback")
    public ApiPhanHoi<EmrPhanHoiDto.ChiDinhClsPhanHoi> chuyenFallbackChiDinh(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong(
            "Đã kích hoạt luồng nhập tay fallback cho chỉ định CLS.",
            clsDonThuocService.chuyenFallbackChiDinh(id)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Hủy chỉ định cận lâm sàng (UC-EMR-11)
     */
    @PostMapping("/chi-dinh/{id}/huy")
    public ApiPhanHoi<EmrPhanHoiDto.ChiDinhClsPhanHoi> huyChiDinh(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.HuyChiDinhClsYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Hủy chỉ định cận lâm sàng thành công.", clsDonThuocService.huyChiDinh(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem hàng đợi chỉ định CLS thuộc khoa thực hiện của kỹ thuật viên (UC-EMR-12)
     */
    @GetMapping("/chi-dinh/hang-doi")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.ChiDinhClsPhanHoi>> hangDoiCls(
        @RequestParam(required = false) ChiDinhCLS.TrangThai trangThai,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "15") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong("Tải hàng đợi cận lâm sàng thành công.", clsDonThuocService.danhSachHangDoiCls(trangThai, trang, kichThuoc));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kỹ thuật viên cập nhật tiến độ thực hiện chỉ định CLS (UC-EMR-12)
     */
    @PatchMapping("/chi-dinh/{id}/tien-do")
    public ApiPhanHoi<EmrPhanHoiDto.ChiDinhClsPhanHoi> capNhatTienDo(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.CapNhatTienDoClsYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Cập nhật tiến độ CLS thành công.", clsDonThuocService.capNhatTienDoCls(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kỹ thuật viên trả kết quả cận lâm sàng (UC-EMR-13)
     */
    @PostMapping("/chi-dinh/{id}/ket-qua")
    public ApiPhanHoi<EmrPhanHoiDto.KetQuaClsPhanHoi> traKetQua(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.TraKetQuaClsYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Trả kết quả cận lâm sàng thành công.", clsDonThuocService.traKetQuaCls(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem kết quả cận lâm sàng và đánh dấu đã đọc (UC-EMR-14)
     */
    @GetMapping("/luot-kham/{id}/ket-qua")
    public ApiPhanHoi<List<EmrPhanHoiDto.KetQuaClsPhanHoi>> xemKetQua(
        @PathVariable UUID id,
        @RequestParam(defaultValue = "true") boolean danhDauDaDoc
    ) {
        return ApiPhanHoi.thanhCong("Tải kết quả cận lâm sàng thành công.", clsDonThuocService.xemVaDanhDauDaDocKetQua(id, danhDauDaDoc));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê cảnh báo y khoa (CLS nguy kịch & sinh hiệu bất thường) theo phạm vi quyền (UC-EMR-15, 25)
     */
    @GetMapping("/canh-bao")
    public ApiPhanHoi<List<EmrPhanHoiDto.CanhBaoPhanHoi>> danhSachCanhBao(
        @RequestParam(required = false) CanhBao.LoaiCanhBao loai,
        @RequestParam(required = false) CanhBao.TrangThai trangThai
    ) {
        return ApiPhanHoi.thanhCong("Tải danh sách cảnh báo y khoa thành công.", clsDonThuocService.danhSachCanhBao(loai, trangThai));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem danh sách thông báo cảnh báo quá hạn 30p/10p gửi tới Trưởng khoa và Bác sĩ trực (UC-EMR-15, 25)
     */
    @GetMapping("/canh-bao/thong-bao")
    public ApiPhanHoi<List<EmrPhanHoiDto.ThongBaoCanhBaoPhanHoi>> danhSachThongBaoCanhBao() {
        return ApiPhanHoi.thanhCong("Tải thông báo cảnh báo quá hạn thành công.", clsDonThuocService.danhSachThongBaoCanhBao());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đánh dấu đã đọc thông báo cảnh báo quá hạn (UC-EMR-15, 25)
     */
    @PostMapping("/canh-bao/thong-bao/{id}/da-doc")
    public ApiPhanHoi<EmrPhanHoiDto.ThongBaoCanhBaoPhanHoi> danhDauDaDocThongBao(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Đã đánh dấu đọc thông báo cảnh báo.", clsDonThuocService.danhDauDaDocThongBao(id));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận cảnh báo kết quả CLS nguy kịch hạn 30 phút bằng DTO CLS riêng (UC-EMR-15, DEV-002)
     */
    @PostMapping("/canh-bao/{id}/xac-nhan")
    public ApiPhanHoi<EmrPhanHoiDto.CanhBaoPhanHoi> xacNhanCanhBaoKetQua(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.XacNhanCanhBaoKetQuaYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Xác nhận cảnh báo kết quả CLS nguy kịch thành công.", clsDonThuocService.xacNhanCanhBaoKetQua(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý cảnh báo sinh hiệu bất thường hạn 10 phút (UC-EMR-25)
     */
    @PostMapping("/canh-bao/{id}/xu-ly")
    public ApiPhanHoi<EmrPhanHoiDto.CanhBaoPhanHoi> xuLyCanhBaoSinhHieu(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.XuLyCanhBaoSinhHieuYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Xử lý cảnh báo sinh hiệu bất thường thành công.", clsDonThuocService.xuLyCanhBaoSinhHieu(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập đơn thuốc ngoại trú kèm kiểm tra dị ứng người bệnh (UC-EMR-16)
     */
    @PostMapping("/luot-kham/{id}/don-thuoc")
    public ApiPhanHoi<EmrPhanHoiDto.DonThuocPhanHoi> lapDonThuoc(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.LapDonThuocYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lập đơn thuốc nháp thành công.", clsDonThuocService.lapDonThuoc(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Phát hành đơn thuốc với kiểm tra CCHN và re-auth ký điện tử (UC-EMR-17)
     */
    @PostMapping("/don-thuoc/{id}/phat-hanh")
    public ApiPhanHoi<EmrPhanHoiDto.DonThuocPhanHoi> phatHanhDonThuoc(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.PhatHanhDonThuocYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Phát hành đơn thuốc thành công.", clsDonThuocService.phatHanhDonThuoc(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Hủy đơn thuốc mềm kèm lý do (UC-EMR-18)
     */
    @PostMapping("/don-thuoc/{id}/huy")
    public ApiPhanHoi<EmrPhanHoiDto.DonThuocPhanHoi> huyDonThuoc(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.HuyDonThuocYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Hủy đơn thuốc thành công.", clsDonThuocService.huyDonThuoc(id, yeuCau));
    }
}
