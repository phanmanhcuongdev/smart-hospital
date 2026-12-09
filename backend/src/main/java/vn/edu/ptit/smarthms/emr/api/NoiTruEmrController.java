package vn.edu.ptit.smarthms.emr.api;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.ptit.smarthms.common.api.ApiPhanHoi;
import vn.edu.ptit.smarthms.emr.api.dto.EmrPhanHoiDto;
import vn.edu.ptit.smarthms.emr.api.dto.EmrYeuCauDto;
import vn.edu.ptit.smarthms.emr.service.NoiTruDieuTriService;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Controller điều trị nội trú, y lệnh, hội chẩn, chăm sóc, giao ca và giấy ra viện/chuyển tuyến (UC-EMR-20..24, 26..28)
 */
@RestController
@RequestMapping("/api/emr")
public class NoiTruEmrController {

    private final NoiTruDieuTriService noiTruService;

    public NoiTruEmrController(NoiTruDieuTriService noiTruService) {
        this.noiTruService = noiTruService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Chỉ định nhập viện và chuyển thông tin sang khoa nội trú (UC-EMR-20)
     */
    @PostMapping("/luot-kham/{id}/nhap-vien")
    public ApiPhanHoi<EmrPhanHoiDto.YeuCauNhapVienPhanHoi> chiDinhNhapVien(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.ChiDinhNhapVienYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Chỉ định nhập viện thành công.", noiTruService.chiDinhNhapVien(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận tiếp nhận nhập viện tối thiểu từ hàng đợi ADM (NOI-ADM-EMR-01, UC-EMR-20)
     */
    @PostMapping("/nhap-vien/{id}/tiep-nhan")
    public ApiPhanHoi<EmrPhanHoiDto.YeuCauNhapVienPhanHoi> tiepNhanNhapVien(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong(
            "Xác nhận tiếp nhận nội trú thành công.",
            noiTruService.tiepNhanNhapVienMoPhong(id)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Bác sĩ ra y lệnh điều trị nội trú (UC-EMR-21)
     */
    @PostMapping("/luot-kham/{id}/y-lenh")
    public ApiPhanHoi<EmrPhanHoiDto.YLenhPhanHoi> raYLenh(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.RaYLenhYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Ra y lệnh nội trú thành công.", noiTruService.raYLenh(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo hoặc ký hội chẩn ca bệnh khó (UC-EMR-22)
     */
    @PostMapping("/luot-kham/{id}/hoi-chan")
    public ApiPhanHoi<EmrPhanHoiDto.HoiChanPhanHoi> taoHoiChan(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.HoiChanYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lưu phiếu hội chẩn thành công.", noiTruService.taoHoiChan(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Điều dưỡng xác nhận thực hiện y lệnh theo giờ (UC-EMR-23)
     */
    @PostMapping("/lan-thuc-hien/{id}/xac-nhan")
    public ApiPhanHoi<EmrPhanHoiDto.LanThucHienYLenhPhanHoi> xacNhanYLenh(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.XacNhanYLenhYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Xác nhận thực hiện y lệnh thành công.", noiTruService.xacNhanThucHienYLenh(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Điều dưỡng ghi phiếu chăm sóc người bệnh (UC-EMR-24)
     */
    @PostMapping("/luot-kham/{id}/phieu-cham-soc")
    public ApiPhanHoi<EmrPhanHoiDto.PhieuChamSocPhanHoi> ghiPhieuChamSoc(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.GhiPhieuChamSocYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Ghi phiếu chăm sóc thành công.", noiTruService.ghiPhieuChamSoc(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem danh sách biên bản giao ca điều dưỡng theo khoa (UC-EMR-26)
     */
    @GetMapping("/giao-ca")
    public ApiPhanHoi<List<EmrPhanHoiDto.BienBanGiaoCaPhanHoi>> danhSachGiaoCa(
        @RequestParam(required = false) UUID khoaId
    ) {
        return ApiPhanHoi.thanhCong("Tải danh sách biên bản giao ca thành công.", noiTruService.danhSachGiaoCa(khoaId));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập biên bản giao ca điều dưỡng (UC-EMR-26)
     */
    @PostMapping("/giao-ca")
    public ApiPhanHoi<EmrPhanHoiDto.BienBanGiaoCaPhanHoi> lapGiaoCa(
        @Valid @RequestBody EmrYeuCauDto.LapGiaoCaYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lập biên bản giao ca thành công.", noiTruService.lapGiaoCa(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận nhận ca từ biên bản giao ca điều dưỡng (UC-EMR-26)
     */
    @PostMapping("/giao-ca/{id}/nhan")
    public ApiPhanHoi<EmrPhanHoiDto.BienBanGiaoCaPhanHoi> nhanGiaoCa(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Xác nhận nhận ca thành công.", noiTruService.nhanGiaoCa(id));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập và ký giấy ra viện kèm tóm tắt bệnh án (UC-EMR-27)
     */
    @PostMapping("/luot-kham/{id}/giay-ra-vien")
    public ApiPhanHoi<EmrPhanHoiDto.GiayRaVienPhanHoi> lapGiayRaVien(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.LapGiayRaVienYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lưu giấy ra viện thành công.", noiTruService.lapGiayRaVien(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập giấy chuyển tuyến tới cơ sở KCB khác (UC-EMR-28)
     */
    @PostMapping("/luot-kham/{id}/giay-chuyen-tuyen")
    public ApiPhanHoi<EmrPhanHoiDto.GiayChuyenTuyenPhanHoi> lapGiayChuyenTuyen(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.LapGiayChuyenTuyenYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lưu giấy chuyển tuyến thành công.", noiTruService.lapGiayChuyenTuyen(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Trưởng khoa duyệt giấy chuyển tuyến theo nguyên tắc V4 (UC-EMR-28)
     */
    @PostMapping("/giay-chuyen-tuyen/{id}/duyet")
    public ApiPhanHoi<EmrPhanHoiDto.GiayChuyenTuyenPhanHoi> duyetGiayChuyenTuyen(
        @PathVariable UUID id,
        @RequestParam(defaultValue = "true") boolean pheDuyet
    ) {
        return ApiPhanHoi.thanhCong("Cập nhật phê duyệt giấy chuyển tuyến thành công.", noiTruService.duyetGiayChuyenTuyen(id, pheDuyet));
    }
}
