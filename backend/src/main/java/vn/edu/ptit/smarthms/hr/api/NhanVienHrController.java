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
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.service.GiayPhepDaoTaoService;
import vn.edu.ptit.smarthms.hr.service.HoSoNhanSuService;
import vn.edu.ptit.smarthms.hr.service.QuyetDinhDieuChuyenService;

import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Controller hồ sơ nhân viên và các tác vụ gắn trực tiếp trên nhân viên (UC-HR-01..06, 10, 13, 17, 18)
 */
@RestController
@RequestMapping("/api/hr")
public class NhanVienHrController {

    private final HoSoNhanSuService hoSoService;
    private final GiayPhepDaoTaoService giayPhepDaoTaoService;
    private final QuyetDinhDieuChuyenService quyetDinhService;

    public NhanVienHrController(
        HoSoNhanSuService hoSoService,
        GiayPhepDaoTaoService giayPhepDaoTaoService,
        QuyetDinhDieuChuyenService quyetDinhService
    ) {
        this.hoSoService = hoSoService;
        this.giayPhepDaoTaoService = giayPhepDaoTaoService;
        this.quyetDinhService = quyetDinhService;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tìm, lọc danh sách nhân viên theo khoa, vị trí, trạng thái (UC-HR-01)
     */
    @GetMapping("/nhan-vien")
    public ApiPhanHoi<TrangPhanHoi<HrPhanHoiDto.NhanVienTomTatPhanHoi>> danhSachNhanVien(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(required = false) UUID khoaId,
        @RequestParam(required = false) UUID viTriId,
        @RequestParam(required = false) NhanVien.TrangThai trangThai,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách nhân viên thành công.",
            hoSoService.timDanhSachNhanVien(tuKhoa, khoaId, viTriId, trangThai, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xuất danh sách nhân viên theo bộ lọc hiện tại dạng CSV/XLSX theo tham số dinhDang (UC-HR-01, BUG-HR-21)
     */
    @GetMapping("/nhan-vien/xuat")
    public ResponseEntity<byte[]> xuatDanhSachNhanVien(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(required = false) UUID khoaId,
        @RequestParam(required = false) UUID viTriId,
        @RequestParam(required = false) NhanVien.TrangThai trangThai,
        @RequestParam(required = false, defaultValue = "csv") String dinhDang
    ) {
        if ("xlsx".equalsIgnoreCase(dinhDang)) {
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"danh-sach-nhan-vien.xlsx\"")
                .contentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(hoSoService.xuatDanhSachNhanVienXlsx(tuKhoa, khoaId, viTriId, trangThai));
        }
        if (!"csv".equalsIgnoreCase(dinhDang)) {
            throw vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong.loiNghiepVu(
                "Định dạng xuất danh sách nhân viên chỉ hỗ trợ csv hoặc xlsx.");
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"danh-sach-nhan-vien.csv\"")
            .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
            .body(hoSoService.xuatDanhSachNhanVienCsv(tuKhoa, khoaId, viTriId, trangThai));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Thêm hồ sơ nhân viên mới (UC-HR-02)
     */
    @PostMapping("/nhan-vien")
    public ApiPhanHoi<HrPhanHoiDto.NhanVienTomTatPhanHoi> themNhanVien(
        @Valid @RequestBody HrYeuCauDto.LuuNhanVienYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Thêm hồ sơ nhân viên thành công.", hoSoService.themNhanVien(yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Cập nhật hồ sơ nhân viên có khóa lạc quan phienBan (UC-HR-03)
     */
    @PutMapping("/nhan-vien/{id}")
    public ApiPhanHoi<HrPhanHoiDto.NhanVienTomTatPhanHoi> suaNhanVien(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.LuuNhanVienYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Cập nhật hồ sơ nhân viên thành công.", hoSoService.suaNhanVien(id, yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xóa hồ sơ nhân viên nhập nhầm (UC-HR-04)
     */
    @DeleteMapping("/nhan-vien/{id}")
    public ApiPhanHoi<Void> xoaNhanVien(@PathVariable UUID id) {
        hoSoService.xoaNhanVien(id);
        return ApiPhanHoi.thanhCong("Đã xóa hồ sơ nhân viên nhập nhầm.");
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xem chi tiết hồ sơ, quá trình công tác, hợp đồng, giấy phép, đào tạo và khen thưởng (UC-HR-05)
     */
    @GetMapping("/nhan-vien/{id}")
    public ApiPhanHoi<HrPhanHoiDto.NhanVienChiTietPhanHoi> chiTietNhanVien(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Tải chi tiết hồ sơ nhân viên thành công.", hoSoService.xemChiTietNhanVien(id));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tải dữ liệu gốc cho biểu mẫu sửa sau kiểm tra HR-03, tách khỏi DTO chi tiết đã che theo HR-05 (B6)
     */
    @GetMapping("/nhan-vien/{id}/chinh-sua")
    public ApiPhanHoi<HrPhanHoiDto.NhanVienChinhSuaPhanHoi> duLieuChinhSuaNhanVien(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Tải dữ liệu sửa hồ sơ thành công.", hoSoService.xemDuLieuChinhSua(id));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Lưu hoặc gia hạn hợp đồng lao động cho nhân viên (UC-HR-06)
     */
    @PostMapping("/nhan-vien/{id}/hop-dong")
    public ApiPhanHoi<HrPhanHoiDto.HopDongPhanHoi> luuHopDong(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.LuuHopDongYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lưu hợp đồng lao động thành công.", giayPhepDaoTaoService.luuHopDong(id, yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Chấm dứt hợp đồng lao động (UC-HR-06)
     */
    @PostMapping("/hop-dong/{id}/cham-dut")
    public ApiPhanHoi<HrPhanHoiDto.HopDongPhanHoi> chamDutHopDong(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.ChamDutHopDongYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Chấm dứt hợp đồng lao động thành công.", giayPhepDaoTaoService.chamDutHopDong(id, yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi nhận giấy phép hành nghề mới (UC-HR-10)
     */
    @PostMapping("/nhan-vien/{id}/giay-phep")
    public ApiPhanHoi<HrPhanHoiDto.GiayPhepPhanHoi> ghiGiayPhep(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.GhiGiayPhepYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Ghi giấy phép hành nghề thành công.", giayPhepDaoTaoService.ghiGiayPhep(id, yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi nhận khóa đào tạo liên tục CME cho nhân viên (UC-HR-13)
     */
    @PostMapping("/nhan-vien/{id}/dao-tao")
    public ApiPhanHoi<HrPhanHoiDto.DaoTaoPhanHoi> ghiDaoTao(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.GhiDaoTaoYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Ghi nhận đào tạo liên tục thành công.", giayPhepDaoTaoService.ghiDaoTao(id, yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi đào tạo liên tục CME theo lớp cho nhiều nhân viên một lần (UC-HR-13, BUG-HR-21)
     */
    @PostMapping("/dao-tao/theo-lop")
    public ApiPhanHoi<HrPhanHoiDto.DaoTaoTheoLopPhanHoi> ghiDaoTaoTheoLop(
        @Valid @RequestBody HrYeuCauDto.GhiDaoTaoTheoLopYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong(
            "Ghi nhận đào tạo liên tục theo lớp thành công.", giayPhepDaoTaoService.ghiDaoTaoTheoLop(yeuCau));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi quyết định khen thưởng hoặc kỷ luật cho nhân viên (UC-HR-17)
     */
    @PostMapping("/nhan-vien/{id}/khen-thuong-ky-luat")
    public ApiPhanHoi<HrPhanHoiDto.KhenThuongKyLuatPhanHoi> ghiKhenThuongKyLuat(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.GhiKhenThuongKyLuatYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong(
            "Ghi nhận khen thưởng / kỷ luật thành công.",
            quyetDinhService.ghiKhenThuongKyLuat(id, yeuCau)
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Điều chuyển công tác nhân viên và đồng bộ SYS (UC-HR-18)
     */
    @PostMapping("/nhan-vien/{id}/dieu-chuyen")
    public ApiPhanHoi<HrPhanHoiDto.QuaTrinhCongTacPhanHoi> dieuChuyenNhanVien(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.DieuChuyenNhanVienYeuCau yeuCau
    ) {
        HrPhanHoiDto.QuaTrinhCongTacPhanHoi ketQua = quyetDinhService.dieuChuyenNhanVien(id, yeuCau);
        return ApiPhanHoi.thanhCong(
            ketQua.daApDung()
                ? "Điều chuyển công tác thành công."
                : "Đã ghi nhận yêu cầu điều chuyển, chờ áp dụng đến ngày hiệu lực.",
            ketQua
        );
    }
}
