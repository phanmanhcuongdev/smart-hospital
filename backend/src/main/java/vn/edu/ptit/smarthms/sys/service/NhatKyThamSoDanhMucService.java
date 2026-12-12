package vn.edu.ptit.smarthms.sys.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.api.TrangPhanHoi;
import vn.edu.ptit.smarthms.common.audit.NhatKyHoatDongService;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.service.NhanSuNenTangService;
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.api.dto.SysYeuCauDto;
import vn.edu.ptit.smarthms.sys.domain.DanhMucDungChung;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.domain.ThamSo;
import vn.edu.ptit.smarthms.sys.repository.DanhMucDungChungRepository;
import vn.edu.ptit.smarthms.sys.repository.NhatKyRepository;
import vn.edu.ptit.smarthms.sys.repository.ThamSoRepository;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Dịch vụ tra cứu/xuất nhật ký thao tác, cấu hình tham số chung và quản lý danh mục dùng chung (UC-SYS-13, 15, 16)
 */
@Service
public class NhatKyThamSoDanhMucService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final NhatKyRepository nhatKyRepository;
    private final ThamSoRepository thamSoRepository;
    private final DanhMucDungChungRepository danhMucRepository;
    private final NhanSuNenTangService nhanSuService;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Khởi tạo NhatKyThamSoDanhMucService và tiêm các phụ thuộc cần thiết qua constructor injection
     */
    public NhatKyThamSoDanhMucService(
        NhatKyRepository nhatKyRepository,
        ThamSoRepository thamSoRepository,
        DanhMucDungChungRepository danhMucRepository,
        NhanSuNenTangService nhanSuService,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService
    ) {
        this.nhatKyRepository = nhatKyRepository;
        this.thamSoRepository = thamSoRepository;
        this.danhMucRepository = danhMucRepository;
        this.nhanSuService = nhanSuService;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tra cứu nhật ký thao tác bất biến theo bộ lọc dành cho Ban Giám đốc (UC-SYS-13, BR-SYS-12)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<SysPhanHoiDto.NhatKyPhanHoi> traCuuNhatKy(
        String module, UUID taiKhoanId, NhatKy.KetQua ketQua,
        OffsetDateTime tuLuc, OffsetDateTime denLuc, String maDoiTuong, int trang, int kichThuoc
    ) {
        kiemTraQuyenService.yeuCauQuyen("SYS-13", "NhatKy", null);
        String modFilter = module != null && !module.isBlank() ? module.trim().toUpperCase() : null;
        String maDtFilter = maDoiTuong != null && !maDoiTuong.isBlank() ? maDoiTuong.trim() : null;
        Page<NhatKy> page = nhatKyRepository.timTheoBoLoc(
            modFilter, taiKhoanId, ketQua, tuLuc, denLuc, maDtFilter,
            PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 100))
        );
        return TrangPhanHoi.tuPage(page.map(this::mapNhatKy));
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Xuất nhật ký thao tác dạng CSV UTF-8 và ghi nhận bản ghi xuất nhật ký theo BR-SYS-12 (UC-SYS-13)
     */
    @Transactional
    public byte[] xuatNhatKyCsv(
        String module, UUID taiKhoanId, NhatKy.KetQua ketQua, OffsetDateTime tuLuc, OffsetDateTime denLuc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-13", "NhatKy", "EXPORT");
        String modFilter = module != null && !module.isBlank() ? module.trim().toUpperCase() : null;
        Page<NhatKy> page = nhatKyRepository.timTheoBoLoc(
            modFilter, taiKhoanId, ketQua, tuLuc, denLuc, null, PageRequest.of(0, 1000)
        );

        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("ThoiDiem,TaiKhoan,NhanVien,Module,ThaoTac,DoiTuong,MaDoiTuong,MayTram,KetQua\n");
        for (NhatKy n : page.getContent()) {
            sb.append(csvEscape(n.getThoiDiem().toString())).append(',')
              .append(csvEscape(n.getTaiKhoan() != null ? n.getTaiKhoan().getTenDangNhap() : "")).append(',')
              .append(csvEscape(n.getTaiKhoan() != null && n.getTaiKhoan().getNhanVien() != null ? n.getTaiKhoan().getNhanVien().getHoTen() : "")).append(',')
              .append(csvEscape(n.getModule())).append(',')
              .append(csvEscape(n.getThaoTac().name())).append(',')
              .append(csvEscape(n.getDoiTuong())).append(',')
              .append(csvEscape(n.getMaDoiTuong() != null ? n.getMaDoiTuong() : "")).append(',')
              .append(csvEscape(n.getMayTram() != null ? n.getMayTram() : "")).append(',')
              .append(csvEscape(n.getKetQua().name())).append('\n');
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.XUAT, "NhatKy", "CSV",
            null, Map.of("soDong", page.getNumberOfElements()));
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Liệt kê toàn bộ tham số cấu hình hệ thống (UC-SYS-15)
     */
    @Transactional(readOnly = true)
    public List<SysPhanHoiDto.ThamSoPhanHoi> danhSachThamSo() {
        kiemTraQuyenService.yeuCauQuyen("SYS-15", "ThamSo", null);
        return thamSoRepository.findAllByOrderByTenAsc().stream()
            .map(this::mapThamSo)
            .toList();
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Cập nhật giá trị tham số hệ thống, kiểm tra giới hạn hợp lệ và khóa lạc quan phienBan (UC-SYS-15)
     */
    @Transactional
    public SysPhanHoiDto.ThamSoPhanHoi suaThamSo(UUID id, SysYeuCauDto.SuaThamSoYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-15", "ThamSo", id.toString());
        ThamSo ts = thamSoRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy tham số hệ thống."));

        if (!yeuCau.phienBan().equals(ts.getPhienBan())) {
            throw NgoaiLeHeThong.xungDot("Tham số đã được cập nhật bởi người khác. Vui lòng tải lại trước khi lưu.");
        }

        kiemTraGioiHanThamSo(ts.getGioiHan(), yeuCau.giaTri().trim());

        String giaTriCu = ts.getGiaTri();
        NhanVien nguoiSua = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        ts.setGiaTri(yeuCau.giaTri().trim());
        ts.setNguoiCapNhatThamSo(nguoiSua);
        ts.setThoiGianSua(OffsetDateTime.now(VN_ZONE));
        ts.setLyDoSua(yeuCau.lyDoSua().trim());
        ts = thamSoRepository.save(ts);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.SUA, "ThamSo", ts.getTen(),
            Map.of("giaTri", giaTriCu),
            Map.of("giaTri", ts.getGiaTri(), "lyDoSua", ts.getLyDoSua()));
        return mapThamSo(ts);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tra cứu danh mục dùng chung theo loại và từ khóa tiếng Việt không dấu (UC-SYS-16 & lookup liên module)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<SysPhanHoiDto.DanhMucDungChungPhanHoi> timDanhMuc(
        DanhMucDungChung.LoaiDanhMuc loaiDanhMuc, String tuKhoa, boolean chiDangDung, int trang, int kichThuoc
    ) {
        kiemTraQuyenService.nguoiDungHienTai();
        Page<DanhMucDungChung> page = danhMucRepository.timKiem(
            loaiDanhMuc,
            ChuanHoaChuoi.khongDau(tuKhoa),
            chiDangDung,
            PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 100))
        );
        return TrangPhanHoi.tuPage(page.map(this::mapDanhMuc));
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Nhập hoặc cập nhật hàng loạt mục danh mục dùng chung (UC-SYS-16)
     */
    @Transactional
    public List<SysPhanHoiDto.DanhMucDungChungPhanHoi> apDungDanhMuc(SysYeuCauDto.ApDungDanhMucYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-16", "DanhMucDungChung", null);
        NhanVien nguoiSua = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        List<DanhMucDungChung> ketQua = new ArrayList<>();

        for (SysYeuCauDto.MucDanhMucYeuCau muc : yeuCau.danhSachMuc()) {
            String ma = muc.ma().trim();
            DanhMucDungChung dm = danhMucRepository.findByLoaiDanhMucAndMa(muc.loaiDanhMuc(), ma)
                .orElseGet(DanhMucDungChung::new);
            dm.setLoaiDanhMuc(muc.loaiDanhMuc());
            dm.setMa(ma);
            dm.setTen(muc.ten().trim());
            dm.setNgayHieuLuc(muc.ngayHieuLuc());
            dm.setDangDung(muc.dangDung() == null || muc.dangDung());
            dm.setNguoiCapNhatDanhMuc(nguoiSua);
            if (muc.danhMucChaId() != null) {
                dm.setDanhMucCha(danhMucRepository.findById(muc.danhMucChaId())
                    .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy danh mục cha.")));
            }
            ketQua.add(danhMucRepository.save(dm));
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.SUA, "DanhMucDungChung", "BATCH",
            null, Map.of("soMucApDung", ketQua.size()));
        return ketQua.stream().map(this::mapDanhMuc).toList();
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra giá trị mới của tham số hệ thống theo quy tắc giới hạn số, giờ hoặc tập mốc
     */
    private void kiemTraGioiHanThamSo(String gioiHan, String giaTriMoi) {
        if (giaTriMoi == null || giaTriMoi.isBlank()) {
            throw NgoaiLeHeThong.loiNghiepVu("Giá trị tham số không được để trống.");
        }
        if (gioiHan == null || gioiHan.isBlank()) {
            return;
        }
        String range = gioiHan.trim().replace("–", "-");
        String trimmedVal = giaTriMoi.trim();

        if (range.matches("^\\d+-\\d+$")) {
            String[] parts = range.split("-");
            try {
                long min = Long.parseLong(parts[0]);
                long max = Long.parseLong(parts[1]);
                long val = Long.parseLong(trimmedVal);
                if (val < min || val > max) {
                    throw NgoaiLeHeThong.loiNghiepVu("Giá trị tham số phải nằm trong khoảng " + min + " đến " + max + ".");
                }
            } catch (NumberFormatException ex) {
                throw NgoaiLeHeThong.loiNghiepVu("Giá trị tham số phải là số nguyên trong khoảng " + gioiHan + ".");
            }
            return;
        }

        if (range.matches("^\\d+\\.\\d+-\\d+\\.\\d+$")) {
            String[] parts = range.split("-");
            try {
                BigDecimal min = new BigDecimal(parts[0]);
                BigDecimal max = new BigDecimal(parts[1]);
                BigDecimal val = new BigDecimal(trimmedVal);
                if (val.compareTo(min) < 0 || val.compareTo(max) > 0) {
                    throw NgoaiLeHeThong.loiNghiepVu("Giá trị tham số phải nằm trong khoảng " + min + " đến " + max + ".");
                }
            } catch (NumberFormatException ex) {
                throw NgoaiLeHeThong.loiNghiepVu("Giá trị tham số phải là số thập phân trong khoảng " + gioiHan + ".");
            }
            return;
        }

        if (range.matches("^\\d{2}:\\d{2}-\\d{2}:\\d{2}$")) {
            String[] parts = range.split("-");
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
            try {
                LocalTime min = LocalTime.parse(parts[0], fmt);
                LocalTime max = LocalTime.parse(parts[1], fmt);
                LocalTime val = LocalTime.parse(trimmedVal, fmt);
                if (val.isBefore(min) || val.isAfter(max)) {
                    throw NgoaiLeHeThong.loiNghiepVu("Giờ cấu hình phải nằm trong khoảng " + parts[0] + " đến " + parts[1] + ".");
                }
            } catch (DateTimeParseException ex) {
                throw NgoaiLeHeThong.loiNghiepVu("Giá trị giờ phải đúng định dạng HH:mm trong khoảng " + gioiHan + ".");
            }
            return;
        }

        if (range.matches("^\\d+(,\\d+)+$")) {
            Set<Integer> allowed = Arrays.stream(range.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toSet());
            String[] rawTokens = trimmedVal.split(",");
            if (rawTokens.length == 0) {
                throw NgoaiLeHeThong.loiNghiepVu("Danh sách mốc giá trị không hợp lệ (" + gioiHan + ").");
            }
            for (String token : rawTokens) {
                try {
                    int num = Integer.parseInt(token.trim());
                    if (!allowed.contains(num)) {
                        throw NgoaiLeHeThong.loiNghiepVu("Các mốc chỉ được phép nằm trong tập " + gioiHan + ".");
                    }
                } catch (NumberFormatException ex) {
                    throw NgoaiLeHeThong.loiNghiepVu("Mốc cấu hình phải là danh sách số nguyên thuộc " + gioiHan + ".");
                }
            }
        }
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Ánh xạ thực thể NhatKy sang DTO phản hồi tra cứu nhật ký
     */
    private SysPhanHoiDto.NhatKyPhanHoi mapNhatKy(NhatKy n) {
        return new SysPhanHoiDto.NhatKyPhanHoi(
            n.getId(),
            n.getThoiDiem(),
            n.getTaiKhoan() != null ? n.getTaiKhoan().getTenDangNhap() : null,
            n.getTaiKhoan() != null && n.getTaiKhoan().getNhanVien() != null ? n.getTaiKhoan().getNhanVien().getHoTen() : null,
            n.getModule(),
            n.getThaoTac(),
            n.getDoiTuong(),
            n.getMaDoiTuong(),
            n.getGiaTriCu(),
            n.getGiaTriMoi(),
            n.getMayTram(),
            n.getKetQua()
        );
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Ánh xạ thực thể ThamSo sang DTO phản hồi cấu hình tham số
     */
    private SysPhanHoiDto.ThamSoPhanHoi mapThamSo(ThamSo t) {
        return new SysPhanHoiDto.ThamSoPhanHoi(
            t.getId(), t.getTen(), t.getGiaTri(), t.getGioiHan(),
            t.getNguoiCapNhatThamSo() != null ? t.getNguoiCapNhatThamSo().getHoTen() : null,
            t.getThoiGianSua(), t.getLyDoSua(), t.getPhienBan()
        );
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Ánh xạ thực thể DanhMucDungChung sang DTO phản hồi danh mục dùng chung
     */
    private SysPhanHoiDto.DanhMucDungChungPhanHoi mapDanhMuc(DanhMucDungChung d) {
        return new SysPhanHoiDto.DanhMucDungChungPhanHoi(
            d.getId(), d.getLoaiDanhMuc(), d.getMa(), d.getTen(),
            d.getDanhMucCha() != null ? d.getDanhMucCha().getId() : null,
            d.getNgayHieuLuc(), d.isDangDung()
        );
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Thoát ký tự ngoặc kép để xuất giá trị an toàn trong tệp CSV
     */
    private String csvEscape(String v) {
        String s = v == null ? "" : v.replace("\"", "\"\"");
        return "\"" + s + "\"";
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Đọc tham số số nguyên từ tblThamSo cho các module nghiệp vụ khác (NOI-SYS-EMR-01)
     */
    @Transactional(readOnly = true)
    public int layThamSoSoNguyen(String tenThamSo, int giaTriMacDinh) {
        return thamSoRepository.findByTen(tenThamSo)
            .map(t -> {
                try {
                    return Integer.parseInt(t.getGiaTri().trim());
                } catch (Exception e) {
                    return giaTriMacDinh;
                }
            }).orElse(giaTriMacDinh);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Đọc tham số số thập phân từ tblThamSo (ví dụ DO_TIN_CAY_AI_TOI_THIEU)
     */
    @Transactional(readOnly = true)
    public BigDecimal layThamSoSoThuc(String tenThamSo, BigDecimal giaTriMacDinh) {
        return thamSoRepository.findByTen(tenThamSo)
            .map(t -> {
                try {
                    return new BigDecimal(t.getGiaTri().trim());
                } catch (Exception e) {
                    return giaTriMacDinh;
                }
            }).orElse(giaTriMacDinh);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tra cứu nhật ký truy cập bệnh án (UC-EMR-35, DEV-002) cho BGĐ và QLHS
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<SysPhanHoiDto.NhatKyPhanHoi> traCuuNhatKyTruyCapEmr(
        UUID taiKhoanId, NhatKy.KetQua ketQua, OffsetDateTime tuLuc, OffsetDateTime denLuc,
        String maDoiTuong, int trang, int kichThuoc
    ) {
        kiemTraQuyenService.yeuCauQuyen("EMR-35", "NhatKyTruyCapEMR", maDoiTuong);
        String maDtFilter = maDoiTuong != null && !maDoiTuong.isBlank() ? maDoiTuong.trim() : null;
        Page<NhatKy> page = nhatKyRepository.timTheoBoLoc(
            "EMR", taiKhoanId, ketQua, tuLuc, denLuc, maDtFilter,
            PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 100))
        );
        return TrangPhanHoi.tuPage(page.map(this::mapNhatKy));
    }
}
