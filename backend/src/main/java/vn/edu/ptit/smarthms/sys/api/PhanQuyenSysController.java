package vn.edu.ptit.smarthms.sys.api;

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
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.api.dto.SysYeuCauDto;
import vn.edu.ptit.smarthms.sys.domain.YeuCauQuyen;
import vn.edu.ptit.smarthms.sys.service.PhanQuyenQuanTriService;

import java.util.List;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Controller quản lý vai trò, phân quyền ma trận, gán vai trò, đề nghị/duyệt quyền nhạy cảm và rà soát quyền (UC-SYS-06..10, 20)
 */
@RestController
@RequestMapping("/api/sys")
public class PhanQuyenSysController {

    private final PhanQuyenQuanTriService phanQuyenService;

    public PhanQuyenSysController(PhanQuyenQuanTriService phanQuyenService) {
        this.phanQuyenService = phanQuyenService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy danh sách vai trò hệ thống kèm số tài khoản đang gán (API phụ trợ UC-SYS-06)
     */
    @GetMapping("/vai-tro")
    public ApiPhanHoi<List<SysPhanHoiDto.VaiTroPhanHoi>> danhSachVaiTro() {
        return ApiPhanHoi.thanhCong("Tải danh sách vai trò thành công.", phanQuyenService.danhSachVaiTro());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Thêm mới hoặc cập nhật thông tin vai trò hệ thống (UC-SYS-06)
     */
    @PostMapping("/vai-tro")
    public ApiPhanHoi<SysPhanHoiDto.VaiTroPhanHoi> taoVaiTro(
        @Valid @RequestBody SysYeuCauDto.LuuVaiTroYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lưu vai trò thành công.", phanQuyenService.luuVaiTro(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cập nhật vai trò hệ thống theo UUID (UC-SYS-06)
     */
    @PutMapping("/vai-tro/{id}")
    public ApiPhanHoi<SysPhanHoiDto.VaiTroPhanHoi> suaVaiTro(
        @PathVariable UUID id,
        @Valid @RequestBody SysYeuCauDto.LuuVaiTroYeuCau yeuCau
    ) {
        SysYeuCauDto.LuuVaiTroYeuCau req = new SysYeuCauDto.LuuVaiTroYeuCau(
            id, yeuCau.maVaiTro(), yeuCau.tenVaiTro(), yeuCau.module(), yeuCau.dangDung(), yeuCau.phienBan()
        );
        return ApiPhanHoi.thanhCong("Cập nhật vai trò thành công.", phanQuyenService.luuVaiTro(req));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy danh mục mã quyền phục vụ lưới phân quyền và đề nghị quyền nhạy cảm (API phụ trợ UC-SYS-07, 09)
     */
    @GetMapping("/quyen")
    public ApiPhanHoi<List<SysPhanHoiDto.QuyenPhanHoi>> danhSachQuyen() {
        return ApiPhanHoi.thanhCong("Tải danh mục mã quyền thành công.", phanQuyenService.danhSachQuyen());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem ma trận quyền hiện tại của một vai trò (API phụ trợ UC-SYS-07)
     */
    @GetMapping("/vai-tro/{id}/quyen")
    public ApiPhanHoi<List<SysPhanHoiDto.QuyenCuaVaiTroPhanHoi>> xemQuyenCuaVaiTro(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong("Tải phân quyền vai trò thành công.", phanQuyenService.xemQuyenCuaVaiTro(id));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lưu ma trận quyền theo phạm vi R/K/V/V4/T cho một vai trò (UC-SYS-07)
     */
    @PutMapping("/vai-tro/{id}/quyen")
    public ApiPhanHoi<List<SysPhanHoiDto.QuyenCuaVaiTroPhanHoi>> phanQuyen(
        @PathVariable UUID id,
        @Valid @RequestBody SysYeuCauDto.PhanQuyenYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Cập nhật phân quyền cho vai trò thành công.", phanQuyenService.phanQuyen(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem danh sách vai trò đã gán cho một tài khoản (API phụ trợ UC-SYS-08)
     */
    @GetMapping("/tai-khoan/{id}/vai-tro")
    public ApiPhanHoi<List<SysPhanHoiDto.GanVaiTroPhanHoi>> danhSachVaiTroCuaTaiKhoan(@PathVariable UUID id) {
        return ApiPhanHoi.thanhCong(
            "Tải vai trò được gán thành công.",
            phanQuyenService.danhSachVaiTroCuaTaiKhoan(id)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gán vai trò kèm khoa áp dụng và thời hạn hiệu lực cho tài khoản (UC-SYS-08)
     */
    @PostMapping("/tai-khoan/{id}/vai-tro")
    public ApiPhanHoi<SysPhanHoiDto.GanVaiTroPhanHoi> ganVaiTro(
        @PathVariable UUID id,
        @Valid @RequestBody SysYeuCauDto.GanVaiTroYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Gán vai trò cho tài khoản thành công.", phanQuyenService.ganVaiTro(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Thu hồi vai trò đang gán và hủy phiên hiện tại của tài khoản (UC-SYS-08)
     */
    @PostMapping("/gan-vai-tro/{id}/thu-hoi")
    public ApiPhanHoi<SysPhanHoiDto.GanVaiTroPhanHoi> thuHoiVaiTro(
        @PathVariable UUID id,
        @Valid @RequestBody SysYeuCauDto.ThuHoiVaiTroYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Thu hồi vai trò thành công.", phanQuyenService.thuHoiVaiTro(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu nhân sự trong khoa cho màn hình đề nghị quyền nhạy cảm của Trưởng khoa mà không cần SYS-05 (UC-SYS-09, RV-003)
     */
    @GetMapping("/yeu-cau-quyen/nhan-su")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.TaiKhoanPhanHoi>> traCuuNhanSuDeNghiQuyen(
        @RequestParam(required = false) String tuKhoa,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tra cứu nhân sự thuộc phạm vi đề nghị quyền thành công.",
            phanQuyenService.traCuuNhanSuDeNghiQuyen(tuKhoa, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh sách đề nghị quyền nhạy cảm theo phạm vi khoa/toàn viện (API phụ trợ UC-SYS-09, 10)
     */
    @GetMapping("/yeu-cau-quyen")
    public ApiPhanHoi<TrangPhanHoi<SysPhanHoiDto.YeuCauQuyenPhanHoi>> danhSachYeuCauQuyen(
        @RequestParam(required = false) YeuCauQuyen.TrangThai trangThai,
        @RequestParam(defaultValue = "0") int trang,
        @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return ApiPhanHoi.thanhCong(
            "Tải danh sách đề nghị quyền nhạy cảm thành công.",
            phanQuyenService.danhSachYeuCauQuyen(trangThai, trang, kichThuoc)
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Trưởng khoa gửi đề nghị cấp quyền nhạy cảm cho nhân viên khoa mình (UC-SYS-09)
     */
    @PostMapping("/yeu-cau-quyen")
    public ApiPhanHoi<SysPhanHoiDto.YeuCauQuyenPhanHoi> deNghiQuyen(
        @Valid @RequestBody SysYeuCauDto.DeNghiQuyenYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Gửi đề nghị cấp quyền nhạy cảm thành công.", phanQuyenService.deNghiQuyen(yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ban Giám đốc duyệt hoặc từ chối đề nghị quyền nhạy cảm theo quy tắc bốn mắt V4 (UC-SYS-10)
     */
    @PostMapping("/yeu-cau-quyen/{id}/duyet")
    public ApiPhanHoi<SysPhanHoiDto.YeuCauQuyenPhanHoi> duyetQuyen(
        @PathVariable UUID id,
        @Valid @RequestBody SysYeuCauDto.DuyetQuyenYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Xử lý đề nghị quyền nhạy cảm thành công.", phanQuyenService.duyetQuyen(id, yeuCau));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy danh sách đề xuất tài khoản không hoạt động và quyền nhạy cảm phục vụ rà soát (API phụ trợ UC-SYS-20)
     */
    @GetMapping("/ra-soat-quyen/de-xuat")
    public ApiPhanHoi<SysPhanHoiDto.DeXuatRaSoatPhanHoi> layDeXuatRaSoat() {
        return ApiPhanHoi.thanhCong("Tải dữ liệu rà soát quyền thành công.", phanQuyenService.layDeXuatRaSoat());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem lịch sử các kỳ rà soát quyền định kỳ đã thực hiện (API phụ trợ UC-SYS-20)
     */
    @GetMapping("/ra-soat-quyen")
    public ApiPhanHoi<List<SysPhanHoiDto.RaSoatQuyenPhanHoi>> lichSuRaSoat() {
        return ApiPhanHoi.thanhCong("Tải lịch sử rà soát quyền thành công.", phanQuyenService.lichSuRaSoat());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lưu biên bản rà soát quyền định kỳ và thu hồi các quyền được đánh dấu (UC-SYS-20)
     */
    @PostMapping("/ra-soat-quyen")
    public ApiPhanHoi<SysPhanHoiDto.RaSoatQuyenPhanHoi> luuRaSoat(
        @Valid @RequestBody SysYeuCauDto.LuuRaSoatYeuCau yeuCau
    ) {
        return ApiPhanHoi.thanhCong("Lưu kết quả rà soát quyền định kỳ thành công.", phanQuyenService.luuRaSoat(yeuCau));
    }
}
