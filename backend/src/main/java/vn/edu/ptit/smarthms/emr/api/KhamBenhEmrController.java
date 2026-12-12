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
import vn.edu.ptit.smarthms.emr.domain.DichVu;
import vn.edu.ptit.smarthms.emr.domain.LuotKham;
import vn.edu.ptit.smarthms.emr.service.BenhAnHoSoBaoMatService;
import vn.edu.ptit.smarthms.emr.service.EmrTraCuuNenTangService;
import vn.edu.ptit.smarthms.emr.service.KhamBenhChanDoanService;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Controller khám bệnh, tra cứu tích hợp PAT/PHA/ICD10, sinh hiệu, chẩn đoán, kết thúc ngoại trú và gợi ý ICD-10 (UC-EMR-01..09, 19, 36)
 */
@RestController
@RequestMapping("/api/emr")
public class KhamBenhEmrController {

    private final EmrTraCuuNenTangService traCuuService;
    private final KhamBenhChanDoanService khamBenhService;
    private final BenhAnHoSoBaoMatService hoSoService;

    public KhamBenhEmrController(
        EmrTraCuuNenTangService traCuuService,
        KhamBenhChanDoanService khamBenhService,
        BenhAnHoSoBaoMatService hoSoService
    ) {
        this.traCuuService = traCuuService;
        this.khamBenhService = khamBenhService;
        this.hoSoService = hoSoService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu bác sĩ đang làm việc cho màn hình mở lượt khám EMR mà không cần quyền HR-01 (TD-ISS-03, RV-002)
     */
    @GetMapping("/bac-si")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.BacSiTraCuuPhanHoi>> traCuuBacSi(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(required = false) UUID khoaId,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu bác sĩ phụ trách thành công.",
            traCuuService.traCuuBacSiChoEmr(tuKhoa, khoaId, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu hồ sơ người bệnh từ PAT cho autocomplete EMR (NOI-PAT-EMR-01)
     */
    @GetMapping("/nguoi-benh")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.NguoiBenhTomTatPhanHoi>> traCuuNguoiBenh(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "15") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu người bệnh thành công.",
            traCuuService.traCuuNguoiBenh(tuKhoa, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh mục ICD-10 cho autocomplete chẩn đoán (UC-EMR-07)
     */
    @GetMapping("/icd10")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.Icd10PhanHoi>> traCuuIcd10(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu ICD-10 thành công.",
            traCuuService.traCuuIcd10(tuKhoa, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh mục dịch vụ kỹ thuật CLS cho autocomplete (UC-EMR-10)
     */
    @GetMapping("/dich-vu")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.DichVuPhanHoi>> traCuuDichVu(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(required = false) DichVu.NhomDichVu nhomDichVu,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu dịch vụ kỹ thuật thành công.",
            traCuuService.traCuuDichVuCls(tuKhoa, nhomDichVu, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh mục thuốc kèm tồn kho dự kiến cho kê đơn và y lệnh (NOI-PHA-EMR-01)
     */
    @GetMapping("/thuoc")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.ThuocTraCuuPhanHoi>> traCuuThuoc(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu danh mục thuốc thành công.",
            traCuuService.traCuuThuoc(tuKhoa, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem danh sách lượt khám theo phạm vi quyền R/K/V (UC-EMR-01)
     */
    @GetMapping("/luot-kham")
    public ApiPhanHoi<TrangPhanHoi<EmrPhanHoiDto.LuotKhamTomTatPhanHoi>> danhSachLuotKham(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(required = false) UUID khoaId,
        @RequestParam(required = false) LuotKham.LoaiLuotKham loai,
        @RequestParam(required = false) LuotKham.TrangThai trangThai,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "12") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách lượt khám thành công.",
            khamBenhService.danhSachLuotKham(tuKhoa, khoaId, loai, trangThai, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Mở lượt khám cho người bệnh (UC-EMR-02)
     */
    @PostMapping("/luot-kham")
    public ApiPhanHoi<EmrPhanHoiDto.LuotKhamTomTatPhanHoi> moLuotKham(
        @Valid @RequestBody EmrYeuCauDto.MoLuotKhamYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Mở lượt khám mới thành công.", khamBenhService.moLuotKham(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem toàn bộ hồ sơ chi tiết của một lượt khám (API phụ trợ EMR, hỗ trợ quyền T)
     */
    @GetMapping("/luot-kham/{id}")
    public ApiPhanHoi<EmrPhanHoiDto.LuotKhamHoSoChiTietPhanHoi> chiTietLuotKham(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Tải hồ sơ lượt khám thành công.", hoSoService.chiTietHoSoLuotKham(id));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cập nhật trạng thái lượt khám: gọi vào, vắng, hủy (UC-EMR-03)
     */
    @PatchMapping("/luot-kham/{id}/trang-thai")
    public ApiPhanHoi<EmrPhanHoiDto.LuotKhamTomTatPhanHoi> capNhatTrangThai(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.CapNhatTrangThaiLuotKhamYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Cập nhật trạng thái lượt khám thành công.", khamBenhService.capNhatTrangThai(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ghi sinh hiệu mới cho lượt khám (UC-EMR-04)
     */
    @PostMapping("/luot-kham/{id}/sinh-hieu")
    public ApiPhanHoi<EmrPhanHoiDto.SinhHieuPhanHoi> ghiSinhHieu(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.GhiSinhHieuYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Ghi nhận sinh hiệu thành công.", khamBenhService.ghiSinhHieu(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem diễn biến sinh hiệu theo lượt khám (UC-EMR-05)
     */
    @GetMapping("/luot-kham/{id}/sinh-hieu")
    public ApiPhanHoi<List<EmrPhanHoiDto.SinhHieuPhanHoi>> xemSinhHieu(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Tải diễn biến sinh hiệu thành công.", khamBenhService.xemDienBienSinhHieu(id));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lưu bệnh sử và kết quả khám lâm sàng vào phiên bản bệnh án mới (UC-EMR-06)
     */
    @PostMapping("/luot-kham/{id}/benh-su")
    public ApiPhanHoi<EmrPhanHoiDto.PhienBanBenhAnPhanHoi> luuBenhSu(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.LuuBenhSuKhamYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lưu phiên bản bệnh sử & khám bệnh thành công.", khamBenhService.luuBenhSuKham(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ghi chẩn đoán theo mã ICD-10 (UC-EMR-07)
     */
    @PostMapping("/luot-kham/{id}/chan-doan")
    public ApiPhanHoi<EmrPhanHoiDto.ChanDoanPhanHoi> ghiChanDoan(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.GhiChanDoanYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Ghi chẩn đoán thành công.", khamBenhService.ghiChanDoan(id, yeuCau));
    }

    @PostMapping("/chan-doan/{id}/huy")
    public ApiPhanHoi<EmrPhanHoiDto.ChanDoanPhanHoi> huyChanDoan(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.HuyChanDoanYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Hủy chẩn đoán chính thành công.", khamBenhService.huyChanDoan(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận chẩn đoán chính thức (UC-EMR-08)
     */
    @PostMapping("/chan-doan/{id}/xac-nhan")
    public ApiPhanHoi<EmrPhanHoiDto.ChanDoanPhanHoi> xacNhanChanDoan(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Xác nhận chẩn đoán chính thức thành công.", khamBenhService.xacNhanChanDoan(id));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem lịch sử khám của người bệnh theo phạm vi và quyền khẩn cấp T (UC-EMR-09)
     */
    @GetMapping("/nguoi-benh/{id}/lich-su")
    public ApiPhanHoi<List<EmrPhanHoiDto.LuotKhamTomTatPhanHoi>> xemLichSuKham(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Tải lịch sử khám người bệnh thành công.", khamBenhService.xemLichSuKhamNguoiBenh(id));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kết thúc lượt khám ngoại trú (UC-EMR-19)
     */
    @PostMapping("/luot-kham/{id}/ket-thuc")
    public ApiPhanHoi<EmrPhanHoiDto.LuotKhamTomTatPhanHoi> ketThucLuotKham(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.KetThucLuotKhamYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Kết thúc lượt khám ngoại trú thành công.", khamBenhService.ketThucLuotKham(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gợi ý mã ICD-10 tất định từ bệnh sử lâm sàng (UC-EMR-36)
     */
    @PostMapping("/luot-kham/{id}/goi-y-icd")
    public ApiPhanHoi<List<EmrPhanHoiDto.GoiYIcdPhanHoi>> goiYIcd(
        @PathVariable UUID id,
        @Valid @RequestBody EmrYeuCauDto.GoiYIcdYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Gợi ý mã ICD-10 tất định thành công.", khamBenhService.goiYIcd10(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Bác sĩ xác nhận chọn một mã ICD-10 gợi ý đưa vào chẩn đoán (UC-EMR-36)
     */
    @PostMapping("/goi-y-icd/{id}/chon")
    public ApiPhanHoi<EmrPhanHoiDto.ChanDoanPhanHoi> chonGoiYIcd(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Đã chọn mã ICD-10 gợi ý làm chẩn đoán.", khamBenhService.chonGoiYIcd10(id));
    }
}
