package vn.edu.ptit.smarthms.sys.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.api.TrangPhanHoi;
import vn.edu.ptit.smarthms.common.audit.NhatKyHoatDongService;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.domain.SuKienNhanSu;
import vn.edu.ptit.smarthms.hr.repository.SuKienNhanSuRepository;
import vn.edu.ptit.smarthms.hr.service.NhanSuNenTangService;
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.api.dto.SysYeuCauDto;
import vn.edu.ptit.smarthms.sys.domain.GanVaiTro;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.domain.TaiKhoan;
import vn.edu.ptit.smarthms.sys.repository.GanVaiTroRepository;
import vn.edu.ptit.smarthms.sys.repository.PhienDangNhapRepository;
import vn.edu.ptit.smarthms.sys.repository.TaiKhoanRepository;
import vn.edu.ptit.smarthms.sys.repository.VaiTroRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Dịch vụ quản trị tài khoản từ hồ sơ nhân sự, khóa/mở tài khoản và xử lý sự kiện HR-SYS (UC-SYS-05, 11, 12)
 */
@Service
public class QuanTriTaiKhoanService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final TaiKhoanRepository taiKhoanRepository;
    private final PhienDangNhapRepository phienRepository;
    private final GanVaiTroRepository ganVaiTroRepository;
    private final VaiTroRepository vaiTroRepository;
    private final SuKienNhanSuRepository suKienRepository;
    private final NhanSuNenTangService nhanSuService;
    private final XacThucService xacThucService;
    private final PasswordEncoder passwordEncoder;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;
    private final TransactionTemplate requiresNewTxTemplate;

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Khởi tạo QuanTriTaiKhoanService và tiêm các phụ thuộc cần thiết qua constructor injection
     */
    public QuanTriTaiKhoanService(
        TaiKhoanRepository taiKhoanRepository,
        PhienDangNhapRepository phienRepository,
        GanVaiTroRepository ganVaiTroRepository,
        VaiTroRepository vaiTroRepository,
        SuKienNhanSuRepository suKienRepository,
        NhanSuNenTangService nhanSuService,
        XacThucService xacThucService,
        PasswordEncoder passwordEncoder,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService,
        PlatformTransactionManager transactionManager
    ) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.phienRepository = phienRepository;
        this.ganVaiTroRepository = ganVaiTroRepository;
        this.vaiTroRepository = vaiTroRepository;
        this.suKienRepository = suKienRepository;
        this.nhanSuService = nhanSuService;
        this.xacThucService = xacThucService;
        this.passwordEncoder = passwordEncoder;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
        this.requiresNewTxTemplate = new TransactionTemplate(transactionManager);
        this.requiresNewTxTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tìm kiếm danh sách tài khoản hệ thống có phân trang phía server (API phụ trợ UC-SYS-05/08/11)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<SysPhanHoiDto.TaiKhoanPhanHoi> danhSachTaiKhoan(
        String tuKhoa, TaiKhoan.TrangThai trangThai, int trang, int kichThuoc
    ) {
        kiemTraQuyenService.yeuCauQuyen("SYS-05", "TaiKhoan", null);
        Page<TaiKhoan> page = taiKhoanRepository.timKiem(
            ChuanHoaChuoi.khongDau(tuKhoa), trangThai, PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50))
        );
        LocalDate today = LocalDate.now(VN_ZONE);
        return TrangPhanHoi.tuPage(page.map(tk -> mapTaiKhoan(tk, today)));
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tra cứu nhân viên đang làm việc chưa có tài khoản phục vụ ô autocomplete UC-SYS-05
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<SysPhanHoiDto.NhanVienChuaTaiKhoanPhanHoi> timNhanVienChuaCoTaiKhoan(
        String tuKhoa, int trang, int kichThuoc
    ) {
        kiemTraQuyenService.yeuCauQuyen("SYS-05", "NhanVien", null);
        Page<NhanVien> page = nhanSuService.timNhanVienChuaCoTaiKhoan(tuKhoa, trang, kichThuoc);
        return TrangPhanHoi.tuPage(page.map(nv -> new SysPhanHoiDto.NhanVienChuaTaiKhoanPhanHoi(
            nv.getId(),
            nv.getMaNhanVien(),
            nv.getHoTen(),
            nv.getEmail(),
            nv.getKhoaPhong() != null ? nv.getKhoaPhong().getTenKhoa() : null,
            nv.getViTriViecLam() != null ? nv.getViTriViecLam().getTenViTri() : null,
            nv.getViTriViecLam() != null ? nv.getViTriViecLam().getVaiTroMacDinh() : null
        )));
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tạo tài khoản mới gắn 1-1 hồ sơ nhân viên đang làm việc (UC-SYS-05, BR-SYS-01)
     */
    @Transactional
    public SysPhanHoiDto.TaiKhoanPhanHoi taoTuHoSo(SysYeuCauDto.TaoTuHoSoTaiKhoanYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-05", "TaiKhoan", yeuCau.tenDangNhap());
        NhanVien nv = nhanSuService.timNhanVienTheoId(yeuCau.tblNhanVienId());

        if (nv.getTrangThai() != NhanVien.TrangThai.DANG_LAM_VIEC) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ được tạo tài khoản cho nhân viên ở trạng thái Đang làm việc.");
        }
        if (nv.getEmail() == null || nv.getEmail().isBlank()) {
            throw NgoaiLeHeThong.loiNghiepVu("Hồ sơ nhân viên chưa có email công vụ, yêu cầu Phòng Tổ chức cán bộ bổ sung trước.");
        }
        if (taiKhoanRepository.existsByNhanVienId(nv.getId())) {
            throw NgoaiLeHeThong.xungDot("Nhân viên này đã có tài khoản trên hệ thống.");
        }
        String username = yeuCau.tenDangNhap().trim();
        if (taiKhoanRepository.existsByTenDangNhap(username)) {
            throw NgoaiLeHeThong.xungDot("Tên đăng nhập '" + username + "' đã tồn tại.");
        }
        xacThucService.kiemTraDoManhMatKhau(yeuCau.matKhauTam());

        TaiKhoan tk = new TaiKhoan();
        tk.setNhanVien(nv);
        tk.setTenDangNhap(username);
        tk.setMatKhauBam(passwordEncoder.encode(yeuCau.matKhauTam()));
        tk.setTrangThai(TaiKhoan.TrangThai.HOAT_DONG);
        tk.setPhaiDoiMatKhau(true);
        tk.setSoLanSai(0);
        tk = taiKhoanRepository.save(tk);

        LocalDate today = LocalDate.now(VN_ZONE);
        // Gán vai trò mặc định theo vị trí việc làm nếu có và không phải ROLE_QTHT tự gán
        if (nv.getViTriViecLam() != null && nv.getViTriViecLam().getVaiTroMacDinh() != null) {
            String maVtMacDinh = nv.getViTriViecLam().getVaiTroMacDinh().trim();
            TaiKhoan savedTk = tk;
            vaiTroRepository.findByMaVaiTro(maVtMacDinh).ifPresent(vt -> {
                if (vt.isDangDung()) {
                    GanVaiTro gvt = new GanVaiTro();
                    gvt.setTaiKhoan(savedTk);
                    gvt.setVaiTro(vt);
                    gvt.setKhoaApDung(nv.getKhoaPhong());
                    gvt.setTuNgay(today);
                    gvt.setNguoiGan(nhanSuService.timNhanVienTheoId(user.nhanVienId()));
                    gvt.setTrangThai(GanVaiTro.TrangThai.HIEU_LUC);
                    ganVaiTroRepository.save(gvt);
                }
            });
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.THEM, "TaiKhoan", username,
            null, Map.of("nhanVienId", nv.getId().toString(), "maNhanVien", nv.getMaNhanVien()));
        return mapTaiKhoan(tk, today);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Khóa hoặc mở khóa tài khoản và hủy toàn bộ phiên đang mở khi khóa (UC-SYS-11)
     */
    @Transactional
    public SysPhanHoiDto.TaiKhoanPhanHoi khoaHoacMo(UUID id, SysYeuCauDto.KhoaHoacMoTaiKhoanYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-11", "TaiKhoan", id.toString());
        TaiKhoan tk = taiKhoanRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy tài khoản."));

        if (Boolean.TRUE.equals(yeuCau.khoa()) && tk.getId().equals(user.taiKhoanId())) {
            throw NgoaiLeHeThong.loiNghiepVu("Không thể tự khóa tài khoản đang đăng nhập.");
        }

        TaiKhoan.TrangThai cu = tk.getTrangThai();
        if (Boolean.TRUE.equals(yeuCau.khoa())) {
            tk.setTrangThai(TaiKhoan.TrangThai.DA_KHOA);
            tk.setLyDoKhoa(yeuCau.lyDo().trim());
            taiKhoanRepository.save(tk);
            phienRepository.huyTatCaPhienDangMo(tk.getId());
        } else {
            if (tk.getNhanVien().getTrangThai() != NhanVien.TrangThai.DANG_LAM_VIEC) {
                throw NgoaiLeHeThong.loiNghiepVu("Nhân viên không ở trạng thái Đang làm việc, không thể mở khóa tài khoản.");
            }
            tk.setTrangThai(TaiKhoan.TrangThai.HOAT_DONG);
            tk.setSoLanSai(0);
            tk.setKhoaDen(null);
            tk.setLyDoKhoa(null);
            taiKhoanRepository.save(tk);
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.SUA, "TaiKhoan", tk.getTenDangNhap(),
            Map.of("trangThai", cu.name()),
            Map.of("trangThai", tk.getTrangThai().name(), "lyDo", yeuCau.lyDo().trim()));
        return mapTaiKhoan(tk, LocalDate.now(VN_ZONE));
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Liệt kê các sự kiện nhân sự (bao gồm sự kiện gửi lỗi cần xử lý tay ở UC-SYS-12)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<SysPhanHoiDto.SuKienNhanSuPhanHoi> danhSachSuKienNhanSu(
        SuKienNhanSu.TrangThaiGui trangThaiGui, int trang, int kichThuoc
    ) {
        kiemTraQuyenService.yeuCauQuyen("SYS-12", "SuKienNhanSu", null);
        PageRequest pageable = PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50));
        Page<SuKienNhanSu> page = trangThaiGui == null
            ? suKienRepository.findAllByOrderByNgayTaoDesc(pageable)
            : suKienRepository.findByTrangThaiGuiOrderByNgayTaoDesc(trangThaiGui, pageable);
        return TrangPhanHoi.tuPage(page.map(this::mapSuKien));
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Áp dụng thủ công sự kiện nhân sự gửi lỗi vào tài khoản/phiên (UC-SYS-12, BR-SYS-08/09)
     */
    @Transactional
    public SysPhanHoiDto.SuKienNhanSuPhanHoi apDungSuKien(UUID suKienId, SysYeuCauDto.ApDungSuKienTaiKhoanYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-12", "SuKienNhanSu", suKienId.toString());
        SuKienNhanSu sk = suKienRepository.findById(suKienId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy sự kiện nhân sự."));
        if (sk.getTrangThaiGui() == SuKienNhanSu.TrangThaiGui.DA_GUI) {
            throw NgoaiLeHeThong.loiNghiepVu("Sự kiện nhân sự này đã được áp dụng trước đó.");
        }

        xuLySuKienNoiBo(sk, user.taiKhoanId(), yeuCau != null ? yeuCau.ghiChuXuLy() : "Xử lý thủ công từ SYS-12");
        return mapSuKien(sk);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Đồng bộ tự động sự kiện nhân sự từ HR sang SYS trong transaction REQUIRES_NEW độc lập (NOI-HR-SYS-01, UC-SYS-12)
     */
    public void xuLySuKienTuDong(SuKienNhanSu sk, UUID nguoiThucHienTaiKhoanId) {
        if (sk == null || sk.getId() == null) {
            return;
        }
        xuLySuKienTuDongTheoId(sk.getId(), nguoiThucHienTaiKhoanId);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Thực thi đồng bộ sự kiện nhân sự theo ID trong REQUIRES_NEW tách biệt, đảm bảo lỗi SYS chỉ đánh dấu LOI mà không rollback HR
     */
    public void xuLySuKienTuDongTheoId(UUID suKienId, UUID nguoiThucHienTaiKhoanId) {
        try {
            requiresNewTxTemplate.executeWithoutResult(status -> {
                SuKienNhanSu managedSk = suKienRepository.findById(suKienId)
                    .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy sự kiện nhân sự để đồng bộ."));
                xuLySuKienNoiBo(managedSk, nguoiThucHienTaiKhoanId, "Đồng bộ tự động từ HR");
            });
        } catch (Exception ex) {
            int lan = requiresNewTxTemplate.execute(status -> {
                SuKienNhanSu failedSk = suKienRepository.findById(suKienId).orElse(null);
                if (failedSk == null) {
                    return 1;
                }
                int nextAttempt = (failedSk.getSoLanThu() == null ? 0 : failedSk.getSoLanThu()) + 1;
                failedSk.setSoLanThu(nextAttempt);
                failedSk.setTrangThaiGui(SuKienNhanSu.TrangThaiGui.LOI);
                suKienRepository.save(failedSk);
                return nextAttempt;
            });
            nhatKyService.ghiDocLap(nguoiThucHienTaiKhoanId, null, "SYS", NhatKy.ThaoTac.SUA, "SuKienNhanSu",
                suKienId.toString(), Map.of("loi", String.valueOf(ex.getMessage()), "soLanThu", lan), NhatKy.KetQua.LOI);
        }
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Áp dụng sự kiện nhân sự vào tài khoản (khóa, mở lại, thu hồi vai trò khoa cũ, hủy phiên) và cập nhật trạng thái gửi, ghi nhật ký
     */
    private void xuLySuKienNoiBo(SuKienNhanSu sk, UUID actorTaiKhoanId, String ghiChu) {
        LocalDate today = LocalDate.now(VN_ZONE);
        boolean coDichNhan = taiKhoanRepository.findByNhanVienId(sk.getNhanVien().getId()).map(tk -> {
            switch (sk.getLoaiSuKien()) {
                case NGHI_VIEC, DINH_CHI -> {
                    tk.setTrangThai(TaiKhoan.TrangThai.DA_KHOA);
                    tk.setLyDoKhoa("Đồng bộ sự kiện nhân sự: " + sk.getLoaiSuKien().name());
                    taiKhoanRepository.save(tk);
                    phienRepository.huyTatCaPhienDangMo(tk.getId());
                }
                case CHO_TRO_LAI -> {
                    tk.setTrangThai(TaiKhoan.TrangThai.HOAT_DONG);
                    tk.setSoLanSai(0);
                    tk.setKhoaDen(null);
                    tk.setLyDoKhoa(null);
                    taiKhoanRepository.save(tk);
                }
                case DIEU_CHUYEN -> {
                    // Thu hồi vai trò gắn phạm vi khoa cũ theo BR-SYS-08
                    Object khoaCuObj = sk.getNoiDung() != null ? sk.getNoiDung().get("khoaCuId") : null;
                    UUID khoaCuId = khoaCuObj != null ? parseUuidSafe(khoaCuObj.toString()) : null;
                    List<GanVaiTro> active = ganVaiTroRepository.timVaiTroHieuLuc(tk.getId(), today);
                    for (GanVaiTro g : active) {
                        if (g.getKhoaApDung() != null && (khoaCuId == null || khoaCuId.equals(g.getKhoaApDung().getId()))) {
                            g.setTrangThai(GanVaiTro.TrangThai.DA_THU_HOI);
                            g.setLyDoThuHoi("Điều chuyển công tác (" + ghiChu + ")");
                            ganVaiTroRepository.save(g);
                        }
                    }
                    phienRepository.huyTatCaPhienDangMo(tk.getId());
                }
                case TIEP_NHAN -> {
                    // Đã sẵn sàng cho tạo tài khoản qua UC-SYS-05
                }
            }
            return true;
        }).orElse(false);

        // Chỉ xác nhận SYS đã nhận khi có tài khoản đích được xử lý; sự kiện tuyển mới chờ tạo tài khoản.
        if (coDichNhan) {
            sk.setTrangThaiGui(SuKienNhanSu.TrangThaiGui.DA_GUI);
            sk.setSoLanThu((sk.getSoLanThu() == null ? 0 : sk.getSoLanThu()) + 1);
        } else {
            sk.setTrangThaiGui(SuKienNhanSu.TrangThaiGui.CHO_GUI);
        }
        suKienRepository.save(sk);

        nhatKyService.ghiThanhCongVoiSuKien(actorTaiKhoanId, sk, "SYS", NhatKy.ThaoTac.SUA, "SuKienNhanSu",
            sk.getId().toString(), null, Map.of("loaiSuKien", sk.getLoaiSuKien().name(), "ghiChu", ghiChu == null ? "" : ghiChu));
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Chuyển thực thể tài khoản sang DTO phản hồi kèm danh sách vai trò đang hiệu lực
     */
    private SysPhanHoiDto.TaiKhoanPhanHoi mapTaiKhoan(TaiKhoan tk, LocalDate today) {
        NhanVien nv = tk.getNhanVien();
        Set<String> roles = ganVaiTroRepository.timVaiTroHieuLuc(tk.getId(), today).stream()
            .map(g -> g.getVaiTro().getMaVaiTro())
            .collect(Collectors.toSet());
        return new SysPhanHoiDto.TaiKhoanPhanHoi(
            tk.getId(),
            nv.getId(),
            nv.getMaNhanVien(),
            nv.getHoTen(),
            tk.getTenDangNhap(),
            tk.getTrangThai(),
            tk.isPhaiDoiMatKhau(),
            tk.getLanDangNhapCuoi(),
            tk.getLyDoKhoa(),
            nv.getKhoaPhong() != null ? nv.getKhoaPhong().getId() : null,
            nv.getKhoaPhong() != null ? nv.getKhoaPhong().getTenKhoa() : null,
            roles,
            Set.of(),
            tk.getPhienBan()
        );
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Chuyển thực thể sự kiện nhân sự sang DTO phản hồi
     */
    private SysPhanHoiDto.SuKienNhanSuPhanHoi mapSuKien(SuKienNhanSu sk) {
        return new SysPhanHoiDto.SuKienNhanSuPhanHoi(
            sk.getId(),
            sk.getNhanVien().getId(),
            sk.getNhanVien().getMaNhanVien(),
            sk.getNhanVien().getHoTen(),
            sk.getLoaiSuKien(),
            sk.getNgayHieuLuc(),
            sk.getNoiDung(),
            sk.getTrangThaiGui(),
            sk.getSoLanThu(),
            sk.getNgayTao()
        );
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Chuyển chuỗi sang UUID an toàn, trả về null khi dữ liệu không hợp lệ
     */
    private UUID parseUuidSafe(String raw) {
        try {
            return UUID.fromString(raw);
        } catch (Exception e) {
            return null;
        }
    }
}
