package vn.edu.ptit.smarthms.hr.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.ptit.smarthms.common.api.ApiPhanHoi;
import vn.edu.ptit.smarthms.common.api.TrangPhanHoi;
import vn.edu.ptit.smarthms.hr.api.dto.HrPhanHoiDto;
import vn.edu.ptit.smarthms.hr.api.dto.HrYeuCauDto;
import vn.edu.ptit.smarthms.hr.domain.QuyetDinhNhanSu;
import vn.edu.ptit.smarthms.hr.service.QuyetDinhDieuChuyenService;

import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Controller quyết định nhân sự (soạn, duyệt V4, thu hồi) và báo cáo nhân lực (UC-HR-14..16, 19)
 */
@RestController
@RequestMapping("/api/hr")
public class QuyetDinhBaoCaoHrController {

    private final QuyetDinhDieuChuyenService quyetDinhService;

    public QuyetDinhBaoCaoHrController(QuyetDinhDieuChuyenService quyetDinhService) {
        this.quyetDinhService = quyetDinhService;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xem danh sách quyết định nhân sự theo bộ lọc (API phụ trợ UC-HR-14..16)
     */
    @GetMapping("/quyet-dinh")
    public ApiPhanHoi<TrangPhanHoi<HrPhanHoiDto.QuyetDinhNhanSuPhanHoi>> danhSachQuyetDinh(
        @RequestParam(required = false) QuyetDinhNhanSu.TrangThai trangThai,
        @RequestParam(required = false) QuyetDinhNhanSu.LoaiQuyetDinh loaiQuyetDinh,
        @RequestParam(required = false) UUID nhanVienId,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách quyết định nhân sự thành công.",
            quyetDinhService.danhSachQuyetDinh(trangThai, loaiQuyetDinh, nhanVienId, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Soạn quyết định nhân sự chờ phê duyệt (UC-HR-14)
     */
    @PostMapping("/quyet-dinh")
    public ApiPhanHoi<HrPhanHoiDto.QuyetDinhNhanSuPhanHoi> soanQuyetDinh(
        @Valid @RequestBody HrYeuCauDto.SoanQuyetDinhYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Soạn quyết định nhân sự thành công.", quyetDinhService.soanQuyetDinh(yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Sửa quyết định còn Dự thảo của chính người soạn (UC-HR-14, BR-HR-07)
     */
    @PutMapping("/quyet-dinh/{id}")
    public ApiPhanHoi<HrPhanHoiDto.QuyetDinhNhanSuPhanHoi> suaQuyetDinhDuThao(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.SoanQuyetDinhYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Sửa dự thảo quyết định nhân sự thành công.",
            quyetDinhService.suaQuyetDinhDuThao(id, yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xóa quyết định còn Dự thảo của chính người soạn (UC-HR-14, BR-HR-07)
     */
    @DeleteMapping("/quyet-dinh/{id}")
    public ApiPhanHoi<Void> xoaQuyetDinhDuThao(@PathVariable UUID id) {
        quyetDinhService.xoaQuyetDinhDuThao(id);
        return ApiPhanHoi.thanhCong("Xóa dự thảo quyết định nhân sự thành công.", null);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ban Giám đốc duyệt bốn mắt (V4) quyết định nhân sự và kích hoạt đồng bộ SYS (UC-HR-15)
     */
    @PostMapping("/quyet-dinh/{id}/duyet")
    public ApiPhanHoi<HrPhanHoiDto.QuyetDinhNhanSuPhanHoi> duyetQuyetDinh(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.DuyetQuyetDinhYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Xử lý quyết định nhân sự thành công.", quyetDinhService.duyetQuyetDinh(id, yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Thu hồi quyết định nhân sự (UC-HR-16)
     */
    @PostMapping("/quyet-dinh/{id}/thu-hoi")
    public ApiPhanHoi<HrPhanHoiDto.QuyetDinhNhanSuPhanHoi> thuHoiQuyetDinh(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.ThuHoiQuyetDinhYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Thu hồi quyết định nhân sự thành công.", quyetDinhService.thuHoiQuyetDinh(id, yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ban Giám đốc duyệt bốn mắt (V4) hoặc từ chối khen thưởng/kỷ luật đang Chờ duyệt (UC-HR-17)
     */
    @PostMapping("/khen-thuong-ky-luat/{id}/duyet")
    public ApiPhanHoi<HrPhanHoiDto.KhenThuongKyLuatPhanHoi> duyetKhenThuongKyLuat(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.DuyetKhenThuongKyLuatYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Xử lý duyệt khen thưởng/kỷ luật thành công.",
            quyetDinhService.duyetKhenThuongKyLuat(id, yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xem báo cáo thống kê nhân lực theo khoa, vị trí và trạng thái (UC-HR-19)
     */
    @GetMapping("/bao-cao/nhan-luc")
    public ApiPhanHoi<HrPhanHoiDto.BaoCaoNhanLucPhanHoi> baoCaoNhanLuc() {
        return ApiPhanHoi.thanhCong("Tải báo cáo nhân lực thành công.", quyetDinhService.baoCaoNhanLuc());
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xuất báo cáo nhân lực dạng tệp CSV UTF-8 hoặc XLSX theo tham số dinhDang (UC-HR-19)
     */
    @GetMapping("/bao-cao/nhan-luc/xuat")
    public ResponseEntity<byte[]> xuatBaoCaoNhanLuc(
        @RequestParam(required = false, defaultValue = "csv") String dinhDang
    ) {
        if ("xlsx".equalsIgnoreCase(dinhDang)) {
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bao-cao-nhan-luc.xlsx\"")
                .contentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(quyetDinhService.xuatBaoCaoNhanLucXlsx());
        }
        if (!"csv".equalsIgnoreCase(dinhDang)) {
            throw vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong.loiNghiepVu(
                "Định dạng xuất báo cáo chỉ hỗ trợ csv hoặc xlsx.");
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bao-cao-nhan-luc.csv\"")
            .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
            .body(quyetDinhService.xuatBaoCaoNhanLucCsv());
    }
}
