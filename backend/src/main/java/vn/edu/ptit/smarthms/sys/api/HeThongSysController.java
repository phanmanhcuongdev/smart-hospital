package vn.edu.ptit.smarthms.sys.api;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.api.dto.SysYeuCauDto;
import vn.edu.ptit.smarthms.sys.domain.DanhMucDungChung;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.service.NhatKyThamSoDanhMucService;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Controller tra cứu/xuất nhật ký thao tác, cấu hình tham số và danh mục dùng chung (UC-SYS-13, 15, 16)
 */
@RestController
@RequestMapping("/api/sys")
public class HeThongSysController {

    private final NhatKyThamSoDanhMucService service;

    public HeThongSysController(NhatKyThamSoDanhMucService service) {
        this.service = service;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu nhật ký thao tác bất biến theo bộ lọc (UC-SYS-13)
     */
    @GetMapping("/nhat-ky")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.NhatKyPhanHoi>> traCuuNhatKy(
        @RequestParam(required = false) String module,
        @RequestParam(required = false) UUID taiKhoanId,
        @RequestParam(required = false) NhatKy.KetQua ketQua,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime tuLuc,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime denLuc,
        @RequestParam(required = false) String maDoiTuong,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu nhật ký thao tác thành công.",
            service.traCuuNhatKy(module, taiKhoanId, ketQua, tuLuc, denLuc, maDoiTuong, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xuất nhật ký thao tác dạng tệp CSV UTF-8 có ghi nhận audit (UC-SYS-13)
     */
    @GetMapping("/nhat-ky/xuat")
    public ResponseEntity<byte[]> xuatNhatKyCsv(
        @RequestParam(required = false) String module,
        @RequestParam(required = false) UUID taiKhoanId,
        @RequestParam(required = false) NhatKy.KetQua ketQua,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime tuLuc,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime denLuc
    ) {
        byte[] csv = service.xuatNhatKyCsv(module, taiKhoanId, ketQua, tuLuc, denLuc);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"nhat-ky-he-thong.csv\"")
            .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
            .body(csv);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy danh sách tham số cấu hình hệ thống (API phụ trợ UC-SYS-15)
     */
    @GetMapping("/tham-so")
    public ApiPhanHoi<List<SysPhanHoiDto.ThamSoPhanHoi>> danhSachThamSo() {
        return ApiPhanHoi.thanhCong("Tải danh sách tham số hệ thống thành công.", service.danhSachThamSo());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cập nhật giá trị tham số hệ thống có kiểm tra giới hạn và khóa lạc quan phienBan (UC-SYS-15)
     */
    @PutMapping("/tham-so/{id}")
    public ApiPhanHoi<SysPhanHoiDto.ThamSoPhanHoi> suaThamSo(
        @PathVariable UUID id,
        @Valid @RequestBody SysYeuCauDto.SuaThamSoYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Cập nhật tham số hệ thống thành công.", service.suaThamSo(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh mục dùng chung theo loại và từ khóa tiếng Việt không dấu (API phụ trợ UC-SYS-16 & liên module)
     */
    @GetMapping("/danh-muc")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.DanhMucDungChungPhanHoi>> timDanhMuc(
        @RequestParam(required = false) DanhMucDungChung.LoaiDanhMuc loaiDanhMuc,
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(defaultValue = "false") boolean chiDangDung,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu danh mục dùng chung thành công.",
            service.timDanhMuc(loaiDanhMuc, tuKhoa, chiDangDung, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Nhập hoặc cập nhật hàng loạt danh mục dùng chung (UC-SYS-16)
     */
    @PostMapping("/danh-muc/nhap")
    public ApiPhanHoi<List<SysPhanHoiDto.DanhMucDungChungPhanHoi>> apDungDanhMuc(
        @Valid @RequestBody SysYeuCauDto.ApDungDanhMucYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Cập nhật danh mục dùng chung thành công.", service.apDungDanhMuc(yeuCau));
    }
}
