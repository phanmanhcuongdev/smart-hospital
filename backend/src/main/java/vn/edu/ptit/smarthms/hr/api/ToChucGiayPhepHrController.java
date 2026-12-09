package vn.edu.ptit.smarthms.hr.api;

import jakarta.validation.Valid;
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
import vn.edu.ptit.smarthms.hr.domain.GiayPhepHanhNghe;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.service.GiayPhepDaoTaoService;
import vn.edu.ptit.smarthms.hr.service.HoSoNhanSuService;

import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Controller quản lý khoa phòng, vị trí việc làm và xác minh/cảnh báo giấy phép hành nghề (UC-HR-07..09, 11, 12)
 */
@RestController
@RequestMapping("/api/hr")
public class ToChucGiayPhepHrController {

    private final HoSoNhanSuService hoSoService;
    private final GiayPhepDaoTaoService giayPhepDaoTaoService;

    public ToChucGiayPhepHrController(HoSoNhanSuService hoSoService, GiayPhepDaoTaoService giayPhepDaoTaoService) {
        this.hoSoService = hoSoService;
        this.giayPhepDaoTaoService = giayPhepDaoTaoService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh sách khoa phòng (API phụ trợ UC-HR-07, 08)
     */
    @GetMapping("/khoa-phong")
    public ApiPhanHoi<TrangPhanHoi<HrPhanHoiDto.KhoaPhongPhanHoi>> danhSachKhoaPhong(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(required = false) KhoaPhong.LoaiKhoa loaiKhoa,
        @RequestParam(defaultValue = "false") boolean chiHoatDong,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách khoa phòng thành công.",
            hoSoService.danhSachKhoaPhong(tuKhoa, loaiKhoa, chiHoatDong, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Thêm hoặc sửa khoa phòng (UC-HR-07)
     */
    @PostMapping("/khoa-phong")
    public ApiPhanHoi<HrPhanHoiDto.KhoaPhongPhanHoi> taoKhoaPhong(
        @Valid @RequestBody HrYeuCauDto.LuuKhoaPhongYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lưu khoa phòng thành công.", hoSoService.luuKhoaPhong(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cập nhật thông tin khoa phòng theo UUID (UC-HR-07)
     */
    @PutMapping("/khoa-phong/{id}")
    public ApiPhanHoi<HrPhanHoiDto.KhoaPhongPhanHoi> suaKhoaPhong(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.LuuKhoaPhongYeuCau yeuCau
    ) {
        var req = new HrYeuCauDto.LuuKhoaPhongYeuCau(id, yeuCau.maKhoa(), yeuCau.tenKhoa(), yeuCau.loaiKhoa(), yeuCau.dangHoatDong(), yeuCau.phienBan());
        return ApiPhanHoi.thanhCong("Cập nhật khoa phòng thành công.", hoSoService.luuKhoaPhong(req));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ngừng hoạt động khoa phòng (UC-HR-08)
     */
    @PostMapping("/khoa-phong/{id}/ngung")
    public ApiPhanHoi<HrPhanHoiDto.KhoaPhongPhanHoi> ngungKhoaPhong(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Đã ngừng hoạt động khoa phòng.", hoSoService.ngungKhoaPhong(id));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh sách vị trí việc làm (API phụ trợ UC-HR-09)
     */
    @GetMapping("/vi-tri")
    public ApiPhanHoi<TrangPhanHoi<HrPhanHoiDto.ViTriViecLamPhanHoi>> danhSachViTri(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(defaultValue = "false") boolean chiDangDung,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách vị trí việc làm thành công.",
            hoSoService.danhSachViTri(tuKhoa, chiDangDung, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Thêm vị trí việc làm mới (UC-HR-09)
     */
    @PostMapping("/vi-tri")
    public ApiPhanHoi<HrPhanHoiDto.ViTriViecLamPhanHoi> taoViTri(
        @Valid @RequestBody HrYeuCauDto.LuuViTriYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lưu vị trí việc làm thành công.", hoSoService.luuViTri(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cập nhật vị trí việc làm theo UUID (UC-HR-09)
     */
    @PutMapping("/vi-tri/{id}")
    public ApiPhanHoi<HrPhanHoiDto.ViTriViecLamPhanHoi> suaViTri(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.LuuViTriYeuCau yeuCau
    ) {
        var req = new HrYeuCauDto.LuuViTriYeuCau(id, yeuCau.maViTri(), yeuCau.tenViTri(), yeuCau.canGiayPhep(), yeuCau.vaiTroMacDinh(), yeuCau.dangDung(), yeuCau.phienBan());
        return ApiPhanHoi.thanhCong("Cập nhật vị trí việc làm thành công.", hoSoService.luuViTri(req));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem danh sách giấy phép hành nghề có phân trang theo trạng thái xác minh (API phụ trợ UC-HR-10, 11)
     */
    @GetMapping("/giay-phep")
    public ApiPhanHoi<TrangPhanHoi<HrPhanHoiDto.GiayPhepPhanHoi>> danhSachGiayPhep(
        @RequestParam(required = false) GiayPhepHanhNghe.TrangThaiXacMinh trangThai,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách giấy phép hành nghề thành công.",
            giayPhepDaoTaoService.danhSachTatCaGiayPhep(trangThai, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác minh, từ chối (TU_CHOI) hoặc thu hồi giấy phép hành nghề (UC-HR-11)
     */
    @PostMapping("/giay-phep/{id}/xac-minh")
    public ApiPhanHoi<HrPhanHoiDto.GiayPhepPhanHoi> xacMinhGiayPhep(
        @PathVariable UUID id,
        @Valid @RequestBody HrYeuCauDto.XacMinhGiayPhepYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong(
            "Cập nhật trạng thái giấy phép hành nghề thành công.",
            giayPhepDaoTaoService.xacMinhGiayPhep(id, yeuCau)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem danh sách giấy phép sắp hết hạn theo các mốc 90, 30, 7 ngày (UC-HR-12)
     */
    @GetMapping("/giay-phep/sap-het-han")
    public ApiPhanHoi<TrangPhanHoi<HrPhanHoiDto.GiayPhepPhanHoi>> giayPhepSapHetHan(
        @RequestParam(required = false) Integer mocNgay,
        @RequestParam(defaultValue = "false") boolean chiSapHetHan,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "20") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách giấy phép sắp hết hạn thành công.",
            giayPhepDaoTaoService.giayPhepSapHetHan(mocNgay, chiSapHetHan, trang, kichThuoc)
        );
    }
}
