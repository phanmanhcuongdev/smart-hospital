package vn.edu.ptit.smarthms.sys.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.audit.NhatKyHoatDongService;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.api.dto.SysYeuCauDto;
import vn.edu.ptit.smarthms.sys.domain.GanVaiTro;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.domain.PhienDangNhap;
import vn.edu.ptit.smarthms.sys.domain.QuyenCuaVaiTro;
import vn.edu.ptit.smarthms.sys.domain.TaiKhoan;
import vn.edu.ptit.smarthms.sys.domain.YeuCauQuyen;
import vn.edu.ptit.smarthms.sys.repository.GanVaiTroRepository;
import vn.edu.ptit.smarthms.sys.repository.PhienDangNhapRepository;
import vn.edu.ptit.smarthms.sys.repository.QuyenCuaVaiTroRepository;
import vn.edu.ptit.smarthms.sys.repository.TaiKhoanRepository;
import vn.edu.ptit.smarthms.sys.repository.ThamSoRepository;
import vn.edu.ptit.smarthms.sys.repository.YeuCauQuyenRepository;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Dịch vụ xác thực, quản lý phiên đăng nhập, đổi và khôi phục mật khẩu (UC-SYS-01..04)
 */
@Service
public class XacThucService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final SecureRandom RANDOM = new SecureRandom();

    private record OtpMoPhong(String maOtp, OffsetDateTime hetHan) {}
    private final Map<String, OtpMoPhong> otpCache = new ConcurrentHashMap<>();

    @Value("${app.security.cookie-name:SMARTHMS_SESSION}")
    private String cookieName;

    @Value("${app.security.cookie-secure:false}")
    private boolean cookieSecure;

    @Value("${app.security.session-timeout-minutes:30}")
    private int defaultTimeoutMin;

    @Value("${app.security.demo-otp-preview:false}")
    private boolean demoOtpPreview;

    private final TaiKhoanRepository taiKhoanRepository;
    private final PhienDangNhapRepository phienRepository;
    private final GanVaiTroRepository ganVaiTroRepository;
    private final QuyenCuaVaiTroRepository quyenCuaVaiTroRepository;
    private final YeuCauQuyenRepository yeuCauQuyenRepository;
    private final ThamSoRepository thamSoRepository;
    private final PasswordEncoder passwordEncoder;
    private final NhatKyHoatDongService nhatKyService;
    private final KiemTraQuyenService kiemTraQuyenService;

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Khởi tạo XacThucService và tiêm các phụ thuộc cần thiết qua constructor injection
     */
    public XacThucService(
        TaiKhoanRepository taiKhoanRepository,
        PhienDangNhapRepository phienRepository,
        GanVaiTroRepository ganVaiTroRepository,
        QuyenCuaVaiTroRepository quyenCuaVaiTroRepository,
        YeuCauQuyenRepository yeuCauQuyenRepository,
        ThamSoRepository thamSoRepository,
        PasswordEncoder passwordEncoder,
        NhatKyHoatDongService nhatKyService,
        KiemTraQuyenService kiemTraQuyenService
    ) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.phienRepository = phienRepository;
        this.ganVaiTroRepository = ganVaiTroRepository;
        this.quyenCuaVaiTroRepository = quyenCuaVaiTroRepository;
        this.yeuCauQuyenRepository = yeuCauQuyenRepository;
        this.thamSoRepository = thamSoRepository;
        this.passwordEncoder = passwordEncoder;
        this.nhatKyService = nhatKyService;
        this.kiemTraQuyenService = kiemTraQuyenService;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Xác thực tài khoản, xử lý khóa tạm 5 lần sai, tạo phiên và cấp cookie HttpOnly (UC-SYS-01)
     */
    @Transactional(noRollbackFor = NgoaiLeHeThong.class)
    public SysPhanHoiDto.TaiKhoanPhanHoi dangNhap(
        SysYeuCauDto.DangNhapTaiKhoanYeuCau yeuCau,
        HttpServletRequest httpReq,
        HttpServletResponse httpRes
    ) {
        String tenDn = yeuCau.tenDangNhap().trim();
        TaiKhoan tk = taiKhoanRepository.findByTenDangNhap(tenDn)
            .orElseThrow(() -> {
                nhatKyService.ghiDocLap(null, null, "SYS", NhatKy.ThaoTac.DANG_NHAP, "TaiKhoan", tenDn,
                    Map.of("lyDo", "Tên đăng nhập không tồn tại"), NhatKy.KetQua.TU_CHOI);
                return NgoaiLeHeThong.chuaXacThuc("Tên đăng nhập hoặc mật khẩu không đúng.");
            });

        OffsetDateTime now = OffsetDateTime.now(VN_ZONE);

        if (tk.getTrangThai() == TaiKhoan.TrangThai.DA_KHOA
            || tk.getNhanVien().getTrangThai() != NhanVien.TrangThai.DANG_LAM_VIEC) {
            nhatKyService.ghiDocLap(tk.getId(), null, "SYS", NhatKy.ThaoTac.DANG_NHAP, "TaiKhoan", tenDn,
                Map.of("lyDo", "Tài khoản đã bị khóa hoặc nhân viên không còn làm việc"), NhatKy.KetQua.TU_CHOI);
            throw NgoaiLeHeThong.khongCoQuyen("Tài khoản đã bị khóa hoặc không còn hiệu lực công tác.");
        }

        if (tk.getTrangThai() == TaiKhoan.TrangThai.KHOA_TAM) {
            if (tk.getKhoaDen() != null && tk.getKhoaDen().isAfter(now)) {
                nhatKyService.ghiDocLap(tk.getId(), null, "SYS", NhatKy.ThaoTac.DANG_NHAP, "TaiKhoan", tenDn,
                    Map.of("lyDo", "Tài khoản đang bị khóa tạm thời"), NhatKy.KetQua.TU_CHOI);
                throw NgoaiLeHeThong.khongCoQuyen("Tài khoản đang tạm khóa do nhập sai mật khẩu nhiều lần. Vui lòng thử lại sau.");
            }
            tk.setTrangThai(TaiKhoan.TrangThai.HOAT_DONG);
            tk.setSoLanSai(0);
            tk.setKhoaDen(null);
        }

        if (!passwordEncoder.matches(yeuCau.matKhau(), tk.getMatKhauBam())) {
            int maxFail = layThamSoInt("SO_LAN_SAI_TOI_DA", 5);
            int lockMin = layThamSoInt("THOI_GIAN_KHOA_TAM_PHUT", 15);
            int soLan = (tk.getSoLanSai() == null ? 0 : tk.getSoLanSai()) + 1;
            tk.setSoLanSai(soLan);
            if (soLan >= maxFail) {
                tk.setTrangThai(TaiKhoan.TrangThai.KHOA_TAM);
                tk.setKhoaDen(now.plusMinutes(lockMin));
                tk.setLyDoKhoa("Nhập sai mật khẩu quá " + maxFail + " lần liên tiếp");
            }
            taiKhoanRepository.save(tk);
            nhatKyService.ghiDocLap(tk.getId(), null, "SYS", NhatKy.ThaoTac.DANG_NHAP, "TaiKhoan", tenDn,
                Map.of("lyDo", "Sai mật khẩu", "soLanSai", soLan), NhatKy.KetQua.TU_CHOI);
            if (soLan >= maxFail) {
                throw NgoaiLeHeThong.khongCoQuyen("Tài khoản bị khóa tạm " + lockMin + " phút do nhập sai quá số lần quy định.");
            }
            throw NgoaiLeHeThong.chuaXacThuc("Tên đăng nhập hoặc mật khẩu không đúng.");
        }

        tk.setSoLanSai(0);
        tk.setKhoaDen(null);
        tk.setLanDangNhapCuoi(now);
        taiKhoanRepository.save(tk);

        int timeoutMin = layThamSoInt("PHIEN_HET_HAN_PHUT", defaultTimeoutMin);
        String maPhien = UUID.randomUUID().toString() + "-" + UUID.randomUUID();
        PhienDangNhap phien = new PhienDangNhap();
        phien.setTaiKhoan(tk);
        phien.setMaPhien(maPhien);
        phien.setBatDau(now);
        phien.setHetHan(now.plusMinutes(timeoutMin));
        phien.setMayTram(layIp(httpReq));
        phien.setTrangThai(PhienDangNhap.TrangThai.DANG_MO);
        phien = phienRepository.save(phien);

        ResponseCookie cookie = ResponseCookie.from(cookieName, maPhien)
            .httpOnly(true)
            .secure(cookieSecure)
            .sameSite("Strict")
            .path("/")
            .maxAge(Duration.ofHours(8))
            .build();
        httpRes.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        nhatKyService.ghiThanhCong(tk.getId(), "SYS", NhatKy.ThaoTac.DANG_NHAP, "TaiKhoan", tenDn,
            null, Map.of("phienId", phien.getId().toString()));

        return taoTaiKhoanPhanHoi(tk, now.toLocalDate());
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Đăng xuất phiên hiện tại và xóa cookie phiên đăng nhập (UC-SYS-02)
     */
    @Transactional
    public void dangXuat(HttpServletResponse httpRes) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        phienRepository.findByMaPhien(user.maPhien()).ifPresent(p -> {
            p.setTrangThai(PhienDangNhap.TrangThai.DA_DANG_XUAT);
            phienRepository.save(p);
        });
        ResponseCookie expired = ResponseCookie.from(cookieName, "")
            .httpOnly(true)
            .secure(cookieSecure)
            .sameSite("Strict")
            .path("/")
            .maxAge(0)
            .build();
        httpRes.addHeader(HttpHeaders.SET_COOKIE, expired.toString());
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.DANG_XUAT, "TaiKhoan", user.tenDangNhap(), null, null);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Đổi mật khẩu cho người dùng đang đăng nhập và hủy các phiên khác (UC-SYS-02, BR-SYS-02)
     */
    @Transactional
    public SysPhanHoiDto.TaiKhoanPhanHoi doiMatKhau(SysYeuCauDto.DoiMatKhauTaiKhoanYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        TaiKhoan tk = taiKhoanRepository.findById(user.taiKhoanId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy tài khoản."));

        if (!passwordEncoder.matches(yeuCau.matKhauCu(), tk.getMatKhauBam())) {
            throw NgoaiLeHeThong.loiNghiepVu("Mật khẩu hiện tại không đúng.");
        }
        if (passwordEncoder.matches(yeuCau.matKhauMoi(), tk.getMatKhauBam())) {
            throw NgoaiLeHeThong.loiNghiepVu("Mật khẩu mới không được trùng mật khẩu hiện tại.");
        }
        kiemTraDoManhMatKhau(yeuCau.matKhauMoi());

        tk.setMatKhauBam(passwordEncoder.encode(yeuCau.matKhauMoi()));
        tk.setPhaiDoiMatKhau(false);
        taiKhoanRepository.save(tk);

        // Hủy các phiên khác trừ phiên hiện tại
        List<PhienDangNhap> sessions = phienRepository.findByTaiKhoanIdOrderByBatDauDesc(tk.getId());
        for (PhienDangNhap p : sessions) {
            if (p.getTrangThai() == PhienDangNhap.TrangThai.DANG_MO && !user.maPhien().equals(p.getMaPhien())) {
                p.setTrangThai(PhienDangNhap.TrangThai.BI_HUY);
                phienRepository.save(p);
            }
        }

        nhatKyService.ghiThanhCong(tk.getId(), "SYS", NhatKy.ThaoTac.SUA, "TaiKhoan", tk.getTenDangNhap(),
            null, Map.of("hanhDong", "Đổi mật khẩu"));

        return taoTaiKhoanPhanHoi(tk, LocalDate.now(VN_ZONE));
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Gửi mã OTP mô phỏng qua email/SĐT công vụ và đặt lại mật khẩu khi xác nhận đúng OTP (UC-SYS-03, BR-SYS-04)
     */
    @Transactional
    public SysPhanHoiDto.LayLaiMatKhauPhanHoi layLaiMatKhau(SysYeuCauDto.LayLaiMatKhauTaiKhoanYeuCau yeuCau) {
        String tenDn = yeuCau.tenDangNhap().trim();
        TaiKhoan tk = taiKhoanRepository.findByTenDangNhap(tenDn)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy tài khoản phù hợp."));

        NhanVien nv = tk.getNhanVien();
        if (tk.getTrangThai() == TaiKhoan.TrangThai.DA_KHOA || nv.getTrangThai() != NhanVien.TrangThai.DANG_LAM_VIEC) {
            throw NgoaiLeHeThong.khongCoQuyen("Tài khoản đã bị khóa hoặc không còn hiệu lực công tác.");
        }
        String kenh = nv.getEmail() != null && !nv.getEmail().isBlank() ? nv.getEmail() : nv.getSoDienThoai();
        if (kenh == null || kenh.isBlank()) {
            throw NgoaiLeHeThong.loiNghiepVu("Hồ sơ nhân sự chưa có email hoặc số điện thoại công vụ để nhận mã xác thực.");
        }

        OffsetDateTime now = OffsetDateTime.now(VN_ZONE);
        if (yeuCau.maOtp() == null || yeuCau.maOtp().isBlank()) {
            String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
            otpCache.put(tenDn, new OtpMoPhong(otp, now.plusMinutes(5)));
            nhatKyService.ghiThanhCong(tk.getId(), "SYS", NhatKy.ThaoTac.SUA, "TaiKhoan", tenDn,
                null, Map.of("hanhDong", "Yêu cầu OTP lấy lại mật khẩu (mô phỏng)"));
            return new SysPhanHoiDto.LayLaiMatKhauPhanHoi(
                "Đã gửi mã OTP mô phỏng",
                cheKenhLienLac(kenh),
                demoOtpPreview ? otp : null
            );
        }

        OtpMoPhong cached = otpCache.get(tenDn);
        if (cached == null || cached.hetHan().isBefore(now) || !cached.maOtp().equals(yeuCau.maOtp().trim())) {
            throw NgoaiLeHeThong.loiNghiepVu("Mã OTP không hợp lệ hoặc đã hết hạn.");
        }
        if (yeuCau.matKhauMoi() == null || yeuCau.matKhauMoi().isBlank()) {
            throw NgoaiLeHeThong.loiNghiepVu("Vui lòng nhập mật khẩu mới.");
        }
        kiemTraDoManhMatKhau(yeuCau.matKhauMoi());

        tk.setMatKhauBam(passwordEncoder.encode(yeuCau.matKhauMoi()));
        tk.setPhaiDoiMatKhau(false);
        tk.setSoLanSai(0);
        if (tk.getTrangThai() == TaiKhoan.TrangThai.KHOA_TAM) {
            tk.setTrangThai(TaiKhoan.TrangThai.HOAT_DONG);
            tk.setKhoaDen(null);
        }
        taiKhoanRepository.save(tk);
        otpCache.remove(tenDn);
        phienRepository.huyTatCaPhienDangMo(tk.getId());

        nhatKyService.ghiThanhCong(tk.getId(), "SYS", NhatKy.ThaoTac.SUA, "TaiKhoan", tenDn,
            null, Map.of("hanhDong", "Khôi phục mật khẩu qua OTP mô phỏng"));
        return new SysPhanHoiDto.LayLaiMatKhauPhanHoi("Đặt lại mật khẩu thành công", cheKenhLienLac(kenh), null);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy hồ sơ tài khoản, vai trò hiệu lực và danh sách phiên đăng nhập của người dùng hiện tại (UC-SYS-04)
     */
    @Transactional(readOnly = true)
    public SysPhanHoiDto.HoSoCaNhanPhanHoi xemCuaToi() {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        TaiKhoan tk = taiKhoanRepository.findById(user.taiKhoanId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy tài khoản."));
        LocalDate today = LocalDate.now(VN_ZONE);

        List<SysPhanHoiDto.GanVaiTroPhanHoi> vaiTroList = ganVaiTroRepository.timVaiTroHieuLuc(tk.getId(), today).stream()
            .map(g -> new SysPhanHoiDto.GanVaiTroPhanHoi(
                g.getId(),
                tk.getId(),
                tk.getTenDangNhap(),
                tk.getNhanVien().getHoTen(),
                g.getVaiTro().getId(),
                g.getVaiTro().getMaVaiTro(),
                g.getVaiTro().getTenVaiTro(),
                g.getKhoaApDung() != null ? g.getKhoaApDung().getId() : null,
                g.getKhoaApDung() != null ? g.getKhoaApDung().getTenKhoa() : null,
                g.getTuNgay(),
                g.getDenNgay(),
                g.getNguoiGan().getHoTen(),
                g.getTrangThai(),
                g.getLyDoThuHoi()
            )).toList();

        List<SysPhanHoiDto.PhienDangNhapPhanHoi> phienList = phienRepository.findByTaiKhoanIdOrderByBatDauDesc(tk.getId()).stream()
            .limit(20)
            .map(p -> new SysPhanHoiDto.PhienDangNhapPhanHoi(
                p.getId(),
                p.getBatDau(),
                p.getHetHan(),
                p.getMayTram(),
                p.getTrangThai(),
                user.maPhien().equals(p.getMaPhien())
            )).toList();

        SysPhanHoiDto.TaiKhoanPhanHoi dto = new SysPhanHoiDto.TaiKhoanPhanHoi(
            tk.getId(),
            tk.getNhanVien().getId(),
            tk.getNhanVien().getMaNhanVien(),
            tk.getNhanVien().getHoTen(),
            tk.getTenDangNhap(),
            tk.getTrangThai(),
            tk.isPhaiDoiMatKhau(),
            tk.getLanDangNhapCuoi(),
            tk.getLyDoKhoa(),
            user.khoaPhongId(),
            user.tenKhoaPhong(),
            user.roleCodes(),
            user.permissions().keySet(),
            tk.getPhienBan()
        );
        return new SysPhanHoiDto.HoSoCaNhanPhanHoi(dto, vaiTroList, phienList);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Cho phép người dùng tự đăng xuất một phiên lạ thuộc tài khoản của mình (UC-SYS-04)
     */
    @Transactional
    public void huyPhienCuaToi(UUID phienId) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        PhienDangNhap phien = phienRepository.findById(phienId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy phiên đăng nhập."));
        if (!phien.getTaiKhoan().getId().equals(user.taiKhoanId())) {
            throw NgoaiLeHeThong.khongCoQuyen("Không được hủy phiên của tài khoản khác.");
        }
        phien.setTrangThai(PhienDangNhap.TrangThai.BI_HUY);
        phienRepository.save(phien);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.SUA, "PhienDangNhap", phienId.toString(),
            null, Map.of("hanhDong", "Đăng xuất phiên từ xa"));
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra độ phức tạp mật khẩu theo cấu hình DO_DAI_MAT_KHAU_TOI_THIEU và BR-SYS-02
     */
    public void kiemTraDoManhMatKhau(String matKhau) {
        int minLen = layThamSoInt("DO_DAI_MAT_KHAU_TOI_THIEU", 8);
        if (matKhau == null || matKhau.length() < minLen) {
            throw NgoaiLeHeThong.loiNghiepVu("Mật khẩu phải có ít nhất " + minLen + " ký tự.");
        }
        boolean hasUpper = matKhau.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = matKhau.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = matKhau.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = matKhau.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch));
        if (!(hasUpper && hasLower && hasDigit && hasSpecial)) {
            throw NgoaiLeHeThong.loiNghiepVu("Mật khẩu phải bao gồm chữ hoa, chữ thường, chữ số và ký tự đặc biệt.");
        }
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Tổng hợp thông tin tài khoản, vai trò và quyền hiệu lực trả về cho giao diện sau đăng nhập/đổi mật khẩu
     */
    private SysPhanHoiDto.TaiKhoanPhanHoi taoTaiKhoanPhanHoi(TaiKhoan tk, LocalDate today) {
        List<GanVaiTro> activeGrants = ganVaiTroRepository.timVaiTroHieuLuc(tk.getId(), today);
        Set<String> roles = new HashSet<>();
        Set<String> perms = new HashSet<>(List.of("SYS-01", "SYS-02", "SYS-03", "SYS-04"));
        if (!activeGrants.isEmpty()) {
            List<UUID> roleIds = activeGrants.stream().map(g -> g.getVaiTro().getId()).toList();
            for (GanVaiTro g : activeGrants) {
                if (g.getVaiTro().isDangDung()) {
                    roles.add(g.getVaiTro().getMaVaiTro());
                }
            }
            for (QuyenCuaVaiTro qv : quyenCuaVaiTroRepository.findByVaiTroIdIn(roleIds)) {
                if (qv.getTrangThaiDuyet() == QuyenCuaVaiTro.TrangThaiDuyet.KHONG_CAN_DUYET
                    || qv.getTrangThaiDuyet() == QuyenCuaVaiTro.TrangThaiDuyet.DA_DUYET) {
                    if ("ROLE_QTHT".equals(qv.getVaiTro().getMaVaiTro()) && !"SYS".equals(qv.getQuyen().getModule())) {
                        continue;
                    }
                    perms.add(qv.getQuyen().getMaQuyen());
                }
            }
        }
        for (YeuCauQuyen yc : yeuCauQuyenRepository.timQuyenNhayCamConHan(tk.getId(), today)) {
            perms.add(yc.getQuyen().getMaQuyen());
        }
        NhanVien nv = tk.getNhanVien();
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
            perms,
            tk.getPhienBan()
        );
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Đọc giá trị tham số cấu hình kiểu số nguyên từ bảng tblThamSo kèm giá trị dự phòng
     */
    private int layThamSoInt(String ten, int fallback) {
        return thamSoRepository.findByTen(ten)
            .map(t -> {
                try {
                    return Integer.parseInt(t.getGiaTri().trim());
                } catch (Exception e) {
                    return fallback;
                }
            }).orElse(fallback);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Lấy địa chỉ IP client phục vụ lưu vết phiên đăng nhập
     */
    private String layIp(HttpServletRequest req) {
        String ip = req.getHeader("X-Real-IP");
        if (ip == null || ip.isBlank()) ip = req.getRemoteAddr();
        return ip;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Che bớt thông tin email hoặc số điện thoại khi phản hồi yêu cầu lấy lại mật khẩu
     */
    private String cheKenhLienLac(String kenh) {
        if (kenh.contains("@")) {
            int at = kenh.indexOf('@');
            return kenh.charAt(0) + "***" + kenh.substring(at);
        }
        return ChuanHoaChuoi.cheCanCuoc(kenh);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Xác thực lại mật khẩu người dùng phục vụ mô phỏng ký điện tử và mở hồ sơ khẩn cấp liên module (NOI-SYS-EMR-01)
     */
    @Transactional(readOnly = true)
    public void xacThucLaiMatKhau(UUID taiKhoanId, String matKhauXacNhan) {
        if (matKhauXacNhan == null || matKhauXacNhan.isBlank()) {
            throw NgoaiLeHeThong.loiNghiepVu("Vui lòng nhập mật khẩu để xác thực lại.");
        }
        TaiKhoan tk = taiKhoanRepository.findById(taiKhoanId)
            .orElseThrow(() -> NgoaiLeHeThong.chuaXacThuc("Không tìm thấy tài khoản hiện tại."));
        if (!passwordEncoder.matches(matKhauXacNhan, tk.getMatKhauBam())) {
            nhatKyService.ghiDocLap(taiKhoanId, null, "SYS", NhatKy.ThaoTac.SUA, "XacThucLai",
                taiKhoanId.toString(), Map.of("lyDo", "Sai mật khẩu xác thực lại"), NhatKy.KetQua.TU_CHOI);
            throw NgoaiLeHeThong.loiNghiepVu("Mật khẩu xác thực lại không chính xác.");
        }
    }
}
