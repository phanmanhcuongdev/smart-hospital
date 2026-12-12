package vn.edu.ptit.smarthms.emr.api;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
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
import vn.edu.ptit.smarthms.emr.domain.BenhAn;
import vn.edu.ptit.smarthms.emr.domain.PhieuMuonBenhAn;
import vn.edu.ptit.smarthms.emr.service.BenhAnHoSoBaoMatService;
import vn.edu.ptit.smarthms.emr.service.EmrTraCuuNenTangService;
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Controller quản lý bệnh án (trình ký, duyệt/khóa V4, bổ sung, cho mượn, mở khẩn cấp T 4h, nhật ký truy cập) - UC-EMR-29..35
 */
@RestController
@RequestMapping("/api/emr")
public class BenhAnBaoMatEmrController {

    private final BenhAnHoSoBaoMatService hoSoService;
    private final EmrTraCuuNenTangService traCuuService;

    public BenhAnBaoMatEmrController(
        BenhAnHoSoBaoMatService hoSoService,
        EmrTraCuuNenTangService traCuuService
    ) {
        this.hoSoService = hoSoService;
        this.traCuuService = traCuuService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu bệnh án toàn viện theo từ khóa để lập phiếu mượn (UC-EMR-33, RV-004)
     */
    @GetMapping("/benh-an/tra-cuu-muon")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.BenhAnTraCuuMuonPhanHoi>> traCuuBenhAnMuon(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu bệnh án mượn thành công.",
            traCuuService.traCuuBenhAnChoMuon(tuKhoa, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu định danh lượt khám tối thiểu ngoài phạm vi phục vụ mở hồ sơ khẩn cấp 4 giờ (UC-EMR-34, RV-004)
     */
    @GetMapping("/quyen-khan-cap/tim-ho-so")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.HoSoKhanCapTraCuuPhanHoi>> timHoSoKhanCap(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu hồ sơ mở khẩn cấp thành công.",
            traCuuService.timHoSoMoKhanCap(tuKhoa, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê danh sách bệnh án theo phạm vi quyền (UC-EMR-29..33)
     */
    @GetMapping("/benh-an")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.BenhAnChiTietPhanHoi>> danhSachBenhAn(
        @RequestParam(required = false) BenhAn.TrangThai trangThai,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "12") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong("Tải danh sách bệnh án thành công.", hoSoService.danhSachBenhAn(trangThai, trang, kichThuoc));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Bác sĩ trình ký bệnh án (UC-EMR-29)
     */
    @PostMapping("/benh-an/{id}/trinh-ky")
    public ApiPhanHoi<EmrPhanHoiDto.BenhAnChiTietPhanHoi> trinhKyBenhAn(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.KyDuyetBenhAnYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Trình ký bệnh án thành công.", hoSoService.trinhKyBenhAn(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Trưởng khoa duyệt và khóa bệnh án theo nguyên tắc V4 (UC-EMR-30)
     */
    @PostMapping("/benh-an/{id}/khoa")
    public ApiPhanHoi<EmrPhanHoiDto.BenhAnChiTietPhanHoi> duyetKhoaBenhAn(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.KyDuyetBenhAnYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Xử lý duyệt/khóa bệnh án thành công.", hoSoService.duyetKhoaBenhAn(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập bản bổ sung cho bệnh án đã khóa (UC-EMR-31)
     */
    @PostMapping("/benh-an/{id}/ban-bo-sung")
    public ApiPhanHoi<EmrPhanHoiDto.BanBoSungPhanHoi> lapBanBoSung(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.LapBanBoSungYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lập bản bổ sung bệnh án thành công.", hoSoService.lapBanBoSung(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận bản bổ sung bệnh án theo nguyên tắc V4 (UC-EMR-32)
     */
    @PostMapping("/ban-bo-sung/{id}/xac-nhan")
    public ApiPhanHoi<EmrPhanHoiDto.BanBoSungPhanHoi> xacNhanBanBoSung(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.XacNhanBanBoSungYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Cập nhật xác nhận bản bổ sung thành công.", hoSoService.xacNhanBanBoSung(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê phiếu mượn hồ sơ bệnh án (UC-EMR-33)
     */
    @GetMapping("/phieu-muon")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.PhieuMuonPhanHoi>> danhSachPhieuMuon(
        @RequestParam(required = false) PhieuMuonBenhAn.TrangThai trangThai,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "12") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong("Tải danh sách phiếu mượn bệnh án thành công.", hoSoService.danhSachPhieuMuon(trangThai, trang, kichThuoc));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đề nghị mượn hồ sơ bệnh án có thời hạn (UC-EMR-33)
     */
    @PostMapping("/phieu-muon")
    public ApiPhanHoi<EmrPhanHoiDto.PhieuMuonPhanHoi> taoPhieuMuon(
        @Valid @RequestBody EmrYeuCauDto.TaoPhieuMuonYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Tạo phiếu mượn bệnh án thành công.", hoSoService.taoPhieuMuon(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Duyệt, từ chối hoặc thu hồi phiếu mượn bệnh án (UC-EMR-33)
     */
    @PostMapping("/phieu-muon/{id}/xu-ly")
    public ApiPhanHoi<EmrPhanHoiDto.PhieuMuonPhanHoi> xuLyPhieuMuon(
        @PathVariable UUID id,
        @RequestParam PhieuMuonBenhAn.TrangThai trangThaiMoi,
        @RequestParam(required = false) LocalDate hanTra,
        @RequestParam(required = false) String lyDoTuChoi
    ) {
        return ApiPhanHoi.thanhCong("Xử lý phiếu mượn bệnh án thành công.", hoSoService.xuLyPhieuMuon(id, trangThaiMoi, hanTra, lyDoTuChoi));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Nhận đề nghị gia hạn hồ sơ mượn của đúng người mượn (UC-EMR-33)
     */
    @PostMapping("/phieu-muon/{id}/gia-han")
    public ApiPhanHoi<EmrPhanHoiDto.PhieuMuonPhanHoi> deNghiGiaHanPhieuMuon(
        @PathVariable UUID id, @Valid @RequestBody EmrYeuCauDto.DeNghiGiaHanPhieuMuonYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Gửi đề nghị gia hạn phiếu mượn thành công.", hoSoService.deNghiGiaHanPhieuMuon(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Duyệt hoặc từ chối gia hạn theo nguyên tắc bốn mắt V4 (UC-EMR-33)
     */
    @PostMapping("/phieu-muon/{id}/gia-han/xu-ly")
    public ApiPhanHoi<EmrPhanHoiDto.PhieuMuonPhanHoi> xuLyGiaHanPhieuMuon(
        @PathVariable UUID id, @RequestParam boolean pheDuyet, @RequestParam(required = false) String lyDoTuChoi
    ) {
        return ApiPhanHoi.thanhCong("Xử lý đề nghị gia hạn thành công.", hoSoService.xuLyGiaHanPhieuMuon(id, pheDuyet, lyDoTuChoi));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê các lượt mở hồ sơ khẩn cấp phục vụ hậu kiểm (UC-EMR-34)
     */
    @GetMapping("/quyen-khan-cap")
    public ApiPhanHoi<List<EmrPhanHoiDto.QuyenKhanCapPhanHoi>> danhSachKhanCap() {
        return ApiPhanHoi.thanhCong("Tải danh sách mở hồ sơ khẩn cấp thành công.", hoSoService.danhSachQuyenKhanCap());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Mở hồ sơ khẩn cấp tạm thời T trong 4 giờ kèm re-auth (UC-EMR-34, DEV-004)
     */
    @PostMapping("/quyen-khan-cap")
    public ApiPhanHoi<EmrPhanHoiDto.QuyenKhanCapPhanHoi> moHoSoKhanCap(
        @Valid @RequestBody EmrYeuCauDto.MoKhanCapYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Mở quyền xem hồ sơ khẩn cấp 4 giờ thành công.", hoSoService.moHoSoKhanCap(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Hậu kiểm lượt mở hồ sơ khẩn cấp (UC-EMR-34)
     */
    @PostMapping("/quyen-khan-cap/{id}/hau-kiem")
    public ApiPhanHoi<EmrPhanHoiDto.QuyenKhanCapPhanHoi> hauKiemKhanCap(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Xác nhận hậu kiểm truy cập khẩn cấp thành công.", hoSoService.hauKiemQuyenKhanCap(id));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem nhật ký truy cập bệnh án (UC-EMR-35, DEV-002)
     */
    @GetMapping("/nhat-ky-truy-cap")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.NhatKyPhanHoi>> xemNhatKyTruyCap(
        @RequestParam(required = false) UUID taiKhoanId,
        @RequestParam(required = false) NhatKy.KetQua ketQua,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime tuLuc,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime denLuc,
        @RequestParam(required = false) String maDoiTuong,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải nhật ký truy cập bệnh án thành công.",
            hoSoService.xemNhatKyTruyCapEmr(taiKhoanId, ketQua, tuLuc, denLuc, maDoiTuong, trang, kichThuoc)
        );
    }
}
