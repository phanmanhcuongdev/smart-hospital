package vn.edu.ptit.smarthms.hr.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.api.TrangPhanHoi;
import vn.edu.ptit.smarthms.common.audit.NhatKyHoatDongService;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.hr.api.dto.HrPhanHoiDto;
import vn.edu.ptit.smarthms.hr.api.dto.HrYeuCauDto;
import vn.edu.ptit.smarthms.hr.domain.DaoTaoLienTuc;
import vn.edu.ptit.smarthms.hr.domain.GiayPhepHanhNghe;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.domain.QuaTrinhCongTac;
import vn.edu.ptit.smarthms.hr.domain.QuyetDinhNhanSu;
import vn.edu.ptit.smarthms.hr.domain.ViTriViecLam;
import vn.edu.ptit.smarthms.hr.repository.DaoTaoLienTucRepository;
import vn.edu.ptit.smarthms.hr.repository.GiayPhepHanhNgheRepository;
import vn.edu.ptit.smarthms.hr.repository.HopDongLaoDongRepository;
import vn.edu.ptit.smarthms.hr.repository.KhenThuongKyLuatRepository;
import vn.edu.ptit.smarthms.hr.repository.KhoaPhongRepository;
import vn.edu.ptit.smarthms.hr.repository.LichSuTrangThaiRepository;
import vn.edu.ptit.smarthms.hr.repository.NhanVienRepository;
import vn.edu.ptit.smarthms.hr.repository.QuaTrinhCongTacRepository;
import vn.edu.ptit.smarthms.hr.repository.QuyetDinhNhanSuRepository;
import vn.edu.ptit.smarthms.hr.repository.ViTriViecLamRepository;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.repository.TaiKhoanRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Dịch vụ quản lý tổ chức (khoa phòng, vị trí) và hồ sơ nhân viên (UC-HR-01..05, 07..09)
 */
@Service
public class HoSoNhanSuService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final NhanVienRepository nhanVienRepository;
    private final KhoaPhongRepository khoaPhongRepository;
    private final ViTriViecLamRepository viTriRepository;
    private final QuaTrinhCongTacRepository quaTrinhCongTacRepository;
    private final LichSuTrangThaiRepository lichSuTrangThaiRepository;
    private final HopDongLaoDongRepository hopDongRepository;
    private final GiayPhepHanhNgheRepository giayPhepRepository;
    private final DaoTaoLienTucRepository daoTaoRepository;
    private final KhenThuongKyLuatRepository khenThuongRepository;
    private final QuyetDinhNhanSuRepository quyetDinhRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final JdbcTemplate jdbcTemplate;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;

    public HoSoNhanSuService(
        NhanVienRepository nhanVienRepository,
        KhoaPhongRepository khoaPhongRepository,
        ViTriViecLamRepository viTriRepository,
        QuaTrinhCongTacRepository quaTrinhCongTacRepository,
        LichSuTrangThaiRepository lichSuTrangThaiRepository,
        HopDongLaoDongRepository hopDongRepository,
        GiayPhepHanhNgheRepository giayPhepRepository,
        DaoTaoLienTucRepository daoTaoRepository,
        KhenThuongKyLuatRepository khenThuongRepository,
        QuyetDinhNhanSuRepository quyetDinhRepository,
        TaiKhoanRepository taiKhoanRepository,
        JdbcTemplate jdbcTemplate,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService
    ) {
        this.nhanVienRepository = nhanVienRepository;
        this.khoaPhongRepository = khoaPhongRepository;
        this.viTriRepository = viTriRepository;
        this.quaTrinhCongTacRepository = quaTrinhCongTacRepository;
        this.lichSuTrangThaiRepository = lichSuTrangThaiRepository;
        this.hopDongRepository = hopDongRepository;
        this.giayPhepRepository = giayPhepRepository;
        this.daoTaoRepository = daoTaoRepository;
        this.khenThuongRepository = khenThuongRepository;
        this.quyetDinhRepository = quyetDinhRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tìm, lọc danh sách nhân viên có phân trang, ép phạm vi khoa và che CCCD với Trưởng khoa (UC-HR-01, BR-HR-12)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<HrPhanHoiDto.NhanVienTomTatPhanHoi> timDanhSachNhanVien(
        String tuKhoa, UUID khoaId, UUID viTriId, NhanVien.TrangThai trangThai, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-01", "NhanVien", null);
        boolean toanVien = user.coPhamViToanVien("HR-01");
        UUID effectiveKhoa = toanVien ? khoaId : user.khoaPhongId();
        boolean cheCanCuoc = !toanVien;

        Page<NhanVien> page = nhanVienRepository.timTheoBoLoc(
            ChuanHoaChuoi.khongDau(tuKhoa),
            effectiveKhoa,
            viTriId,
            trangThai,
            toanVien,
            PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50))
        );
        return TrangPhanHoi.tuPage(page.map(nv -> mapTomTat(nv, cheCanCuoc)));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xuất danh sách nhân viên theo bộ lọc hiện tại dạng CSV UTF-8, tôn trọng phạm vi Trưởng khoa và che CCCD như danh sách (UC-HR-01, BUG-HR-21)
     */
    @Transactional
    public byte[] xuatDanhSachNhanVienCsv(
        String tuKhoa, UUID khoaId, UUID viTriId, NhanVien.TrangThai trangThai
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-01", "NhanVien", "EXPORT");
        byte[] csv = XuatBangTinhHr.taoCsv(dongDanhSachNhanVien(user, tuKhoa, khoaId, viTriId, trangThai));
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.XUAT, "NhanVien", "CSV", null, null);
        return csv;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xuất danh sách nhân viên theo bộ lọc hiện tại dạng XLSX, tôn trọng phạm vi Trưởng khoa và che CCCD như danh sách (UC-HR-01, BUG-HR-21)
     */
    @Transactional
    public byte[] xuatDanhSachNhanVienXlsx(
        String tuKhoa, UUID khoaId, UUID viTriId, NhanVien.TrangThai trangThai
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-01", "NhanVien", "EXPORT");
        byte[] xlsx = XuatBangTinhHr.taoXlsx(
            dongDanhSachNhanVien(user, tuKhoa, khoaId, viTriId, trangThai), "Danh sach nhan vien", -1);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.XUAT, "NhanVien", "XLSX", null, null);
        return xlsx;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Dựng mọi dòng danh sách nhân viên theo bộ lọc, ép khoa của Trưởng khoa và che CCCD/email/SĐT khi không toàn viện, dùng chung cho CSV/XLSX (BUG-HR-21)
     */
    private List<String[]> dongDanhSachNhanVien(
        HmsUserPrincipal user, String tuKhoa, UUID khoaId, UUID viTriId, NhanVien.TrangThai trangThai
    ) {
        boolean toanVien = user.coPhamViToanVien("HR-01");
        UUID effectiveKhoa = toanVien ? khoaId : user.khoaPhongId();
        List<String[]> dong = new ArrayList<>();
        dong.add(new String[]{"Mã nhân viên", "Họ tên", "Ngày sinh", "Giới tính", "CCCD", "Email",
            "Số điện thoại", "Khoa phòng", "Vị trí việc làm", "Trạng thái"});
        int trang = 0;
        Page<NhanVien> page;
        do {
            page = nhanVienRepository.timTheoBoLoc(
                ChuanHoaChuoi.khongDau(tuKhoa), effectiveKhoa, viTriId, trangThai, toanVien,
                PageRequest.of(trang, 500));
            for (NhanVien nv : page.getContent()) {
                HrPhanHoiDto.NhanVienTomTatPhanHoi t = mapTomTat(nv, !toanVien);
                dong.add(new String[]{
                    t.maNhanVien(), t.hoTen(),
                    t.ngaySinh() != null ? t.ngaySinh().toString() : "",
                    t.gioiTinh() != null ? t.gioiTinh().name() : "",
                    t.soCanCuoc(), t.email(), t.soDienThoai(),
                    t.tenKhoaPhong(), t.tenViTriViecLam(),
                    t.trangThai() != null ? t.trangThai().name() : ""
                });
            }
            trang++;
        } while (page.hasNext());
        return dong;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Thêm hồ sơ nhân viên mới và tạo đồng thời bản ghi quá trình công tác ban đầu (UC-HR-02, BR-HR-01)
     */
    @Transactional
    public HrPhanHoiDto.NhanVienTomTatPhanHoi themNhanVien(HrYeuCauDto.LuuNhanVienYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-02", "NhanVien", yeuCau.maNhanVien());
        kiemTraNgaySinhKhongTuongLai(yeuCau.ngaySinh());
        String ma = yeuCau.maNhanVien().trim().toUpperCase();
        String cccd = yeuCau.soCanCuoc().trim();
        String email = yeuCau.email() != null && !yeuCau.email().isBlank() ? yeuCau.email().trim() : null;

        if (nhanVienRepository.existsByMaNhanVien(ma)) {
            throw NgoaiLeHeThong.xungDot("Mã nhân viên '" + ma + "' đã tồn tại.");
        }
        if (nhanVienRepository.existsBySoCanCuoc(cccd)) {
            throw NgoaiLeHeThong.xungDot("Số căn cước công dân đã tồn tại trên hệ thống.");
        }
        if (email != null && nhanVienRepository.existsByEmailIgnoreCase(email)) {
            throw NgoaiLeHeThong.xungDot("Email công vụ '" + email + "' đã được sử dụng.");
        }

        KhoaPhong khoa = khoaPhongRepository.findById(yeuCau.khoaPhongId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy khoa phòng."));
        if (!khoa.isDangHoatDong()) {
            throw NgoaiLeHeThong.loiNghiepVu("Không thể xếp nhân viên vào khoa phòng đã ngừng hoạt động.");
        }
        ViTriViecLam viTri = viTriRepository.findById(yeuCau.viTriViecLamId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy vị trí việc làm."));
        if (!viTri.isDangDung()) {
            throw NgoaiLeHeThong.loiNghiepVu("Vị trí việc làm đã ngừng sử dụng, không thể xếp nhân viên mới.");
        }
        if (yeuCau.ngaySinh().isAfter(LocalDate.now(VN_ZONE))) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày sinh không được ở tương lai.");
        }

        NhanVien nv = new NhanVien();
        nv.setMaNhanVien(ma);
        nv.setHoTen(yeuCau.hoTen().trim());
        nv.setNgaySinh(yeuCau.ngaySinh());
        nv.setGioiTinh(yeuCau.gioiTinh());
        nv.setSoCanCuoc(cccd);
        nv.setEmail(email);
        nv.setSoDienThoai(yeuCau.soDienThoai() != null ? yeuCau.soDienThoai().trim() : null);
        nv.setDiaChi(yeuCau.diaChi() != null ? yeuCau.diaChi().trim() : null);
        nv.setNgayVaoLam(yeuCau.ngayVaoLam() != null ? yeuCau.ngayVaoLam() : LocalDate.now(VN_ZONE));
        nv.setKhoaPhong(khoa);
        nv.setViTriViecLam(viTri);
        // BR-HR-08: hồ sơ mới luôn ở trạng thái Chờ nhận việc, client không tự đặt trạng thái.
        nv.setTrangThai(NhanVien.TrangThai.CHO_NHAN_VIEC);
        nv = nhanVienRepository.save(nv);

        QuaTrinhCongTac qt = new QuaTrinhCongTac();
        qt.setNhanVien(nv);
        qt.setKhoaPhong(khoa);
        qt.setViTriViecLam(viTri);
        qt.setTuNgay(nv.getNgayVaoLam());
        quaTrinhCongTacRepository.save(qt);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.THEM, "NhanVien", ma,
            null, Map.of("hoTen", nv.getHoTen(), "khoa", khoa.getMaKhoa()));
        return mapTomTat(nv, false);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Cập nhật hồ sơ nhân viên với kiểm tra khóa lạc quan phienBan (UC-HR-03)
     */
    @Transactional
    public HrPhanHoiDto.NhanVienTomTatPhanHoi suaNhanVien(UUID id, HrYeuCauDto.LuuNhanVienYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-03", "NhanVien", id.toString());
        kiemTraNgaySinhKhongTuongLai(yeuCau.ngaySinh());
        NhanVien nv = nhanVienRepository.findWithDetailsById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));

        if (nv.getTrangThai() == NhanVien.TrangThai.DA_NGHI_VIEC) {
            throw NgoaiLeHeThong.loiNghiepVu("Hồ sơ nhân viên đã nghỉ việc chỉ được xem, không sửa trực tiếp (BR-HR-08).");
        }
        if (yeuCau.phienBan() == null || !yeuCau.phienBan().equals(nv.getPhienBan())) {
            throw NgoaiLeHeThong.xungDot("Hồ sơ nhân viên đã được người khác cập nhật. Vui lòng tải lại trước khi lưu.");
        }

        String ma = yeuCau.maNhanVien().trim().toUpperCase();
        String cccd = yeuCau.soCanCuoc().trim();
        String email = yeuCau.email() != null && !yeuCau.email().isBlank() ? yeuCau.email().trim() : null;

        if (nhanVienRepository.existsByMaNhanVienAndIdNot(ma, id)) {
            throw NgoaiLeHeThong.xungDot("Mã nhân viên '" + ma + "' đã tồn tại.");
        }
        if (nhanVienRepository.existsBySoCanCuocAndIdNot(cccd, id)) {
            throw NgoaiLeHeThong.xungDot("Số căn cước công dân đã thuộc về nhân viên khác.");
        }
        if (email != null && nhanVienRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw NgoaiLeHeThong.xungDot("Email công vụ '" + email + "' đã được sử dụng.");
        }

        KhoaPhong khoa = khoaPhongRepository.findById(yeuCau.khoaPhongId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy khoa phòng."));
        if (nv.getKhoaPhong() != null && !nv.getKhoaPhong().getId().equals(khoa.getId())) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Không được thay đổi khoa phòng trực tiếp khi sửa hồ sơ (BR-HR-10). Vui lòng thực hiện qua chức năng Điều chuyển công tác (UC-HR-18)."
            );
        }
        ViTriViecLam viTri = viTriRepository.findById(yeuCau.viTriViecLamId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy vị trí việc làm."));
        if (!ma.equals(nv.getMaNhanVien())) {
            throw NgoaiLeHeThong.loiNghiepVu("Không được thay đổi mã nhân viên khi sửa hồ sơ (BR-HR-01).");
        }
        if (nv.getViTriViecLam() != null && !nv.getViTriViecLam().getId().equals(viTri.getId())) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Không được thay đổi vị trí việc làm trực tiếp khi sửa hồ sơ. Vui lòng thực hiện qua chức năng Điều chuyển công tác (UC-HR-18).");
        }
        if (yeuCau.ngaySinh().isAfter(LocalDate.now(VN_ZONE))) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày sinh không được ở tương lai.");
        }
        Map<String, Object> giaTriCu = Map.of(
            "hoTen", nv.getHoTen(),
            "soDienThoai", nv.getSoDienThoai() != null ? nv.getSoDienThoai() : "",
            "diaChi", nv.getDiaChi() != null ? nv.getDiaChi() : "");

        nv.setMaNhanVien(ma);
        nv.setHoTen(yeuCau.hoTen().trim());
        nv.setNgaySinh(yeuCau.ngaySinh());
        nv.setGioiTinh(yeuCau.gioiTinh());
        nv.setSoCanCuoc(cccd);
        nv.setEmail(email);
        nv.setSoDienThoai(yeuCau.soDienThoai() != null ? yeuCau.soDienThoai().trim() : null);
        if (yeuCau.diaChi() != null) {
            nv.setDiaChi(yeuCau.diaChi().trim());
        }
        if (yeuCau.ngayVaoLam() != null) {
            nv.setNgayVaoLam(yeuCau.ngayVaoLam());
        }
        nv.setViTriViecLam(viTri);
        nv = nhanVienRepository.save(nv);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "NhanVien", ma,
            giaTriCu, Map.of("hoTen", nv.getHoTen(), "khoa", khoa.getMaKhoa(),
                "soDienThoai", nv.getSoDienThoai() != null ? nv.getSoDienThoai() : "",
                "diaChi", nv.getDiaChi() != null ? nv.getDiaChi() : ""));
        return mapTomTat(nv, false);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Cung cấp dữ liệu gốc cho biểu mẫu sửa sau kiểm tra HR-03 và phạm vi, không dùng DTO đã che (B6)
     */
    @Transactional(readOnly = true)
    public HrPhanHoiDto.NhanVienChinhSuaPhanHoi xemDuLieuChinhSua(UUID id) {
        NhanVien nv = nhanVienRepository.findWithDetailsById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        UUID khoaId = nv.getKhoaPhong() != null ? nv.getKhoaPhong().getId() : null;
        kiemTraQuyenService.yeuCauQuyenVaPhamVi("HR-03", khoaId, nv.getId(), null, "NhanVienSua", nv.getMaNhanVien());
        return new HrPhanHoiDto.NhanVienChinhSuaPhanHoi(mapTomTat(nv, false), nv.getDiaChi(), nv.getNgayVaoLam());
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xóa hồ sơ nhân viên nhập nhầm khi chưa phát sinh tài khoản hoặc dữ liệu nghiệp vụ (UC-HR-04, BR-HR-02)
     */
    @Transactional
    public void xoaNhanVien(UUID id) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-04", "NhanVien", id.toString());
        NhanVien nv = nhanVienRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));

        if (nv.getTrangThai() != NhanVien.TrangThai.CHO_NHAN_VIEC) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Chỉ xóa được hồ sơ nhập nhầm đang ở trạng thái Chờ nhận việc (UC-HR-04, BR-HR-02).");
        }
        boolean daPhatSinh = taiKhoanRepository.existsByNhanVienId(id)
            || quyetDinhRepository.existsByNhanVienId(id)
            || giayPhepRepository.existsByNhanVienId(id)
            || hopDongRepository.existsByNhanVienId(id)
            || daoTaoRepository.existsByNhanVienId(id)
            || khenThuongRepository.existsByNhanVienId(id)
            || lichSuTrangThaiRepository.existsByNhanVienId(id)
            || quaTrinhCongTacRepository.findByNhanVienIdOrderByTuNgayDesc(id).size() > 1;

        Integer refSuKien = jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblSuKienNhanSu\" WHERE \"tblNhanVienId\" = ?", Integer.class, id);
        Integer refLuotKham = jdbcTemplate.queryForObject(
            "SELECT count(*) FROM smarthms.\"tblLuotKham\" WHERE \"bacSiPhuTrachId\" = ?", Integer.class, id);

        if (daPhatSinh || (refSuKien != null && refSuKien > 0) || (refLuotKham != null && refLuotKham > 0)) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Hồ sơ nhân viên đã phát sinh tài khoản, hợp đồng, giấy phép hoặc dữ liệu nghiệp vụ nên không thể xóa (BR-HR-02).");
        }

        try {
            List<QuaTrinhCongTac> initial = quaTrinhCongTacRepository.findByNhanVienIdOrderByTuNgayDesc(id);
            quaTrinhCongTacRepository.deleteAll(initial);
            quaTrinhCongTacRepository.flush();
            nhanVienRepository.delete(nv);
            nhanVienRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw NgoaiLeHeThong.loiNghiepVu("Hồ sơ nhân viên đã có liên kết dữ liệu ở phân hệ khác, không thể xóa.");
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.XOA, "NhanVien", nv.getMaNhanVien(),
            Map.of("hoTen", nv.getHoTen()), null);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xem hồ sơ chi tiết nhân viên gồm quá trình công tác, hợp đồng, giấy phép, đào tạo và kỷ luật (UC-HR-05, BR-HR-12)
     */
    @Transactional(readOnly = true)
    public HrPhanHoiDto.NhanVienChiTietPhanHoi xemChiTietNhanVien(UUID id) {
        NhanVien nv = nhanVienRepository.findWithDetailsById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        UUID khoaId = nv.getKhoaPhong() != null ? nv.getKhoaPhong().getId() : null;
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyenVaPhamVi(
            "HR-05", khoaId, nv.getId(), null, "NhanVien", nv.getMaNhanVien()
        );
        boolean cheCanCuoc = !user.coPhamViToanVien("HR-05");
        boolean chiDuocHoSoCoBan = !user.coPhamViToanVien("HR-05")
            && user.roleCodes().contains("ROLE_TK") && user.coPhamViKhoa("HR-05", khoaId);
        LocalDate today = LocalDate.now(VN_ZONE);

        var quaTrinh = quaTrinhCongTacRepository.findByNhanVienIdOrderByTuNgayDesc(id).stream()
            .map(q -> new HrPhanHoiDto.QuaTrinhCongTacPhanHoi(
                q.getId(), q.getKhoaPhong().getId(), q.getKhoaPhong().getTenKhoa(),
                q.getViTriViecLam().getId(), q.getViTriViecLam().getTenViTri(),
                q.getTuNgay(), q.getDenNgay(),
                q.getQuyetDinhNhanSu() != null ? q.getQuyetDinhNhanSu().getSoQuyetDinh() : null,
                true
            )).toList();

        var dieuChuyenChoApDung = quyetDinhRepository
            .findByNhanVienIdAndLoaiQuyetDinhAndTrangThaiAndDaApDungFalseOrderByNgayHieuLucAsc(
                id, QuyetDinhNhanSu.LoaiQuyetDinh.DIEU_CHUYEN, QuyetDinhNhanSu.TrangThai.DA_DUYET
            ).stream()
            .map(q -> new HrPhanHoiDto.QuaTrinhCongTacPhanHoi(
                q.getId(), q.getKhoaMoi().getId(), q.getKhoaMoi().getTenKhoa(),
                q.getViTriMoi().getId(), q.getViTriMoi().getTenViTri(),
                q.getNgayHieuLuc(), null, q.getSoQuyetDinh(), false
            )).toList();
        var quaTrinhCoChoApDung = new java.util.ArrayList<>(quaTrinh);
        quaTrinhCoChoApDung.addAll(dieuChuyenChoApDung);
        quaTrinhCoChoApDung.sort(java.util.Comparator.comparing(
            HrPhanHoiDto.QuaTrinhCongTacPhanHoi::tuNgay, java.util.Comparator.reverseOrder()
        ));

        var lichSu = lichSuTrangThaiRepository.findByNhanVienIdOrderByThoiDiemDesc(id).stream()
            .map(l -> new HrPhanHoiDto.LichSuTrangThaiPhanHoi(
                l.getId(), l.getTrangThaiCu(), l.getTrangThaiMoi(), l.getThoiDiem(),
                l.getQuyetDinhNhanSu() != null ? l.getQuyetDinhNhanSu().getSoQuyetDinh() : null
            )).toList();

        var hopDong = (chiDuocHoSoCoBan ? List.<vn.edu.ptit.smarthms.hr.domain.HopDongLaoDong>of()
            : hopDongRepository.findByNhanVienIdOrderByTuNgayDesc(id)).stream()
            .map(h -> new HrPhanHoiDto.HopDongPhanHoi(
                h.getId(), h.getSoHopDong(), h.getLoaiHopDong(), h.getNgayKy(), h.getTuNgay(), h.getDenNgay(),
                h.getTrangThai(), h.getLyDoChamDut(), h.getHopDongGoc() != null ? h.getHopDongGoc().getId() : null, h.getFileScan()
            )).toList();

        var giayPhep = (chiDuocHoSoCoBan ? List.<GiayPhepHanhNghe>of()
            : giayPhepRepository.findByNhanVienIdOrderByNgayCapDesc(id)).stream()
            .map(g -> mapGiayPhep(g, today))
            .toList();

        List<DaoTaoLienTuc> daoTaoEntities = chiDuocHoSoCoBan ? List.of()
            : daoTaoRepository.findByNhanVienIdOrderByTuNgayDesc(id);
        int tongTiet = daoTaoEntities.stream().mapToInt(d -> d.getSoTiet() == null ? 0 : d.getSoTiet()).sum();
        var daoTao = daoTaoEntities.stream()
            .map(d -> new HrPhanHoiDto.DaoTaoPhanHoi(
                d.getId(), d.getTenKhoaHoc(), d.getDonViToChuc(), d.getTuNgay(), d.getDenNgay(),
                d.getSoTiet(), d.getSoChungChi(), d.getFileScan()
            )).toList();

        var khenThuong = (chiDuocHoSoCoBan ? List.<vn.edu.ptit.smarthms.hr.domain.KhenThuongKyLuat>of()
            : khenThuongRepository.findByNhanVienIdOrderByNgayQuyetDinhDesc(id)).stream()
            .map(k -> new HrPhanHoiDto.KhenThuongKyLuatPhanHoi(
                k.getId(), k.getLoai(), k.getHinhThuc(), k.getSoQuyetDinh(), k.getNgayQuyetDinh(),
                k.getLyDo(), k.getNguoiKy() != null ? k.getNguoiKy().getHoTen() : null, k.getFileScan(),
                k.getTrangThai(), k.getNguoiDuyet() != null ? k.getNguoiDuyet().getHoTen() : null,
                k.getNgayDuyet(), k.getLyDoTuChoi()
            )).toList();

        if (cheCanCuoc) {
            // UC-HR-05/BR-HR-12: Trưởng khoa chỉ xem thông tin chung đã che và quá trình công tác.
            return new HrPhanHoiDto.NhanVienChiTietPhanHoi(
                mapTomTat(nv, true), null, nv.getNgayVaoLam(),
                quaTrinh, List.of(), List.of(), List.of(), List.of(), 0, List.of()
            );
        }
        return new HrPhanHoiDto.NhanVienChiTietPhanHoi(
            mapTomTat(nv, cheCanCuoc), chiDuocHoSoCoBan ? null : nv.getDiaChi(), nv.getNgayVaoLam(),
            chiDuocHoSoCoBan ? List.of() : quaTrinhCoChoApDung, chiDuocHoSoCoBan ? List.of() : lichSu,
            hopDong, giayPhep, daoTao, tongTiet, khenThuong
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tìm kiếm danh sách khoa phòng kèm số lượng nhân viên đang làm việc (API phụ trợ UC-HR-07, 08)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<HrPhanHoiDto.KhoaPhongPhanHoi> danhSachKhoaPhong(
        String tuKhoa, KhoaPhong.LoaiKhoa loaiKhoa, boolean chiHoatDong, int trang, int kichThuoc
    ) {
        yeuCauBatKyQuyenHr();
        Page<KhoaPhong> page = khoaPhongRepository.timKiem(
            ChuanHoaChuoi.khongDau(tuKhoa), loaiKhoa, chiHoatDong,
            PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50))
        );
        return TrangPhanHoi.tuPage(page.map(this::mapKhoaPhong));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Từ chối ngày sinh ở tương lai theo ngày Việt Nam, không áp đặt ngưỡng tuổi tối thiểu (B9)
     */
    private void kiemTraNgaySinhKhongTuongLai(LocalDate ngaySinh) {
        if (ngaySinh != null && ngaySinh.isAfter(LocalDate.now(VN_ZONE))) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày sinh không được ở tương lai.");
        }
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Thêm mới hoặc cập nhật thông tin khoa phòng (UC-HR-07, BR-HR-03)
     */
    @Transactional
    public HrPhanHoiDto.KhoaPhongPhanHoi luuKhoaPhong(HrYeuCauDto.LuuKhoaPhongYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-07", "KhoaPhong", yeuCau.maKhoa());
        String ma = yeuCau.maKhoa().trim().toUpperCase();
        KhoaPhong kp;
        if (yeuCau.id() == null) {
            if (khoaPhongRepository.existsByMaKhoa(ma)) {
                throw NgoaiLeHeThong.xungDot("Mã khoa phòng '" + ma + "' đã tồn tại.");
            }
            kp = new KhoaPhong();
        } else {
            kp = khoaPhongRepository.findById(yeuCau.id())
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy khoa phòng."));
            if (yeuCau.phienBan() != null && !yeuCau.phienBan().equals(kp.getPhienBan())) {
                throw NgoaiLeHeThong.xungDot("Khoa phòng đã được người dùng khác cập nhật. Vui lòng tải lại.");
            }
            if (khoaPhongRepository.existsByMaKhoaAndIdNot(ma, kp.getId())) {
                throw NgoaiLeHeThong.xungDot("Mã khoa phòng '" + ma + "' đã tồn tại.");
            }
        }
        if (yeuCau.id() != null && kp.isDangHoatDong() && Boolean.FALSE.equals(yeuCau.dangHoatDong())) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Ngừng hoạt động khoa phòng phải thực hiện qua chức năng Ngừng hoạt động để kiểm tra nhân viên còn thuộc khoa (UC-HR-08).");
        }
        kp.setMaKhoa(ma);
        kp.setTenKhoa(yeuCau.tenKhoa().trim());
        kp.setLoaiKhoa(yeuCau.loaiKhoa());
        kp.setDangHoatDong(yeuCau.id() == null
            ? yeuCau.dangHoatDong() == null || yeuCau.dangHoatDong()
            : yeuCau.dangHoatDong() == null ? kp.isDangHoatDong() : yeuCau.dangHoatDong());
        kp = khoaPhongRepository.save(kp);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "KhoaPhong", ma,
            null, Map.of("tenKhoa", kp.getTenKhoa(), "dangHoatDong", kp.isDangHoatDong()));
        return mapKhoaPhong(kp);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ngừng hoạt động khoa phòng sau khi kiểm tra không còn nhân viên đang làm việc (UC-HR-08, BR-HR-03)
     */
    @Transactional
    public HrPhanHoiDto.KhoaPhongPhanHoi ngungKhoaPhong(UUID id) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-08", "KhoaPhong", id.toString());
        KhoaPhong kp = khoaPhongRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy khoa phòng."));
        long activeCount = nhanVienRepository.countByKhoaPhongIdAndTrangThaiNot(id, NhanVien.TrangThai.DA_NGHI_VIEC);
        if (activeCount > 0) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Khoa phòng đang có " + activeCount + " nhân viên chưa nghỉ việc thuộc khoa, hãy điều chuyển trước khi ngừng hoạt động.");
        }
        kp.setDangHoatDong(false);
        kp = khoaPhongRepository.save(kp);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "KhoaPhong", kp.getMaKhoa(),
            Map.of("dangHoatDong", true), Map.of("dangHoatDong", false));
        return mapKhoaPhong(kp);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tìm kiếm danh mục vị trí việc làm có phân trang (API phụ trợ UC-HR-09)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<HrPhanHoiDto.ViTriViecLamPhanHoi> danhSachViTri(
        String tuKhoa, boolean chiDangDung, int trang, int kichThuoc
    ) {
        yeuCauBatKyQuyenHr();
        Page<ViTriViecLam> page = viTriRepository.timKiem(
            ChuanHoaChuoi.khongDau(tuKhoa), chiDangDung,
            PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50))
        );
        return TrangPhanHoi.tuPage(page.map(v -> new HrPhanHoiDto.ViTriViecLamPhanHoi(
            v.getId(), v.getMaViTri(), v.getTenViTri(), v.isCanGiayPhep(),
            v.getVaiTroMacDinh(), v.isDangDung(), v.getPhienBan()
        )));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Thêm mới hoặc cập nhật vị trí việc làm gắn cờ yêu cầu giấy phép (UC-HR-09, BR-HR-14)
     */
    @Transactional
    public HrPhanHoiDto.ViTriViecLamPhanHoi luuViTri(HrYeuCauDto.LuuViTriYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-09", "ViTriViecLam", yeuCau.maViTri());
        String ma = yeuCau.maViTri().trim().toUpperCase();
        ViTriViecLam vt;
        if (yeuCau.id() == null) {
            if (viTriRepository.existsByMaViTri(ma)) {
                throw NgoaiLeHeThong.xungDot("Mã vị trí '" + ma + "' đã tồn tại.");
            }
            vt = new ViTriViecLam();
        } else {
            vt = viTriRepository.findById(yeuCau.id())
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy vị trí việc làm."));
            if (yeuCau.phienBan() != null && !yeuCau.phienBan().equals(vt.getPhienBan())) {
                throw NgoaiLeHeThong.xungDot("Vị trí việc làm đã được người dùng khác cập nhật. Vui lòng tải lại.");
            }
            if (viTriRepository.existsByMaViTriAndIdNot(ma, vt.getId())) {
                throw NgoaiLeHeThong.xungDot("Mã vị trí '" + ma + "' đã tồn tại.");
            }
        }
        vt.setMaViTri(ma);
        vt.setTenViTri(yeuCau.tenViTri().trim());
        vt.setCanGiayPhep(Boolean.TRUE.equals(yeuCau.canGiayPhep()));
        vt.setVaiTroMacDinh(yeuCau.vaiTroMacDinh() != null && !yeuCau.vaiTroMacDinh().isBlank()
            ? yeuCau.vaiTroMacDinh().trim().toUpperCase() : null);
        vt.setDangDung(yeuCau.id() == null
            ? yeuCau.dangDung() == null || yeuCau.dangDung()
            : yeuCau.dangDung() == null ? vt.isDangDung() : yeuCau.dangDung());
        vt = viTriRepository.save(vt);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "ViTriViecLam", ma,
            null, Map.of("tenViTri", vt.getTenViTri(), "canGiayPhep", vt.isCanGiayPhep()));
        return new HrPhanHoiDto.ViTriViecLamPhanHoi(
            vt.getId(), vt.getMaViTri(), vt.getTenViTri(), vt.isCanGiayPhep(),
            vt.getVaiTroMacDinh(), vt.isDangDung(), vt.getPhienBan()
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm tra người dùng có ít nhất một mã quyền HR cho API danh mục phụ trợ khoa/vị trí
     */
    private void yeuCauBatKyQuyenHr() {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        for (int i = 1; i <= 19; i++) {
            if (user.coQuyen(String.format("HR-%02d", i))) {
                return;
            }
        }
        throw NgoaiLeHeThong.khongCoQuyen("Bạn không có quyền tra cứu danh mục nhân sự.");
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ánh xạ tóm tắt nhân viên, che CCCD/email/SĐT khi người xem không có phạm vi toàn viện (BR-HR-12)
     */
    private HrPhanHoiDto.NhanVienTomTatPhanHoi mapTomTat(NhanVien nv, boolean cheCanCuoc) {
        return new HrPhanHoiDto.NhanVienTomTatPhanHoi(
            nv.getId(),
            nv.getMaNhanVien(),
            nv.getHoTen(),
            nv.getNgaySinh(),
            nv.getGioiTinh(),
            cheCanCuoc ? ChuanHoaChuoi.cheCanCuoc(nv.getSoCanCuoc()) : nv.getSoCanCuoc(),
            cheCanCuoc && nv.getEmail() != null ? "***@***" : nv.getEmail(),
            cheCanCuoc && nv.getSoDienThoai() != null ? "***" : nv.getSoDienThoai(),
            nv.getKhoaPhong() != null ? nv.getKhoaPhong().getId() : null,
            nv.getKhoaPhong() != null ? nv.getKhoaPhong().getTenKhoa() : null,
            nv.getViTriViecLam() != null ? nv.getViTriViecLam().getId() : null,
            nv.getViTriViecLam() != null ? nv.getViTriViecLam().getTenViTri() : null,
            nv.getTrangThai(),
            nv.getPhienBan()
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ánh xạ khoa phòng kèm số nhân viên đang làm việc
     */
    private HrPhanHoiDto.KhoaPhongPhanHoi mapKhoaPhong(KhoaPhong kp) {
        long count = nhanVienRepository.countByKhoaPhongIdAndTrangThai(kp.getId(), NhanVien.TrangThai.DANG_LAM_VIEC);
        return new HrPhanHoiDto.KhoaPhongPhanHoi(
            kp.getId(), kp.getMaKhoa(), kp.getTenKhoa(), kp.getLoaiKhoa(), kp.isDangHoatDong(), count, kp.getPhienBan()
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ánh xạ giấy phép hành nghề kèm số ngày còn lại tới hạn
     */
    private HrPhanHoiDto.GiayPhepPhanHoi mapGiayPhep(GiayPhepHanhNghe g, LocalDate today) {
        Long conLai = g.getNgayHetHan() != null ? ChronoUnit.DAYS.between(today, g.getNgayHetHan()) : null;
        return new HrPhanHoiDto.GiayPhepPhanHoi(
            g.getId(),
            g.getNhanVien().getId(),
            g.getNhanVien().getMaNhanVien(),
            g.getNhanVien().getHoTen(),
            g.getNhanVien().getKhoaPhong() != null ? g.getNhanVien().getKhoaPhong().getTenKhoa() : null,
            g.getSoGiayPhep(),
            g.getPhamViHanhNghe(),
            g.getNoiCap(),
            g.getNgayCap(),
            g.getNgayHetHan(),
            g.getTrangThaiXacMinh(),
            g.getLyDoThuHoi(),
            g.getFileScan(),
            conLai,
            null
        );
    }
}
