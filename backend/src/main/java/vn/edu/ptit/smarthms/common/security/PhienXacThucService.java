package vn.edu.ptit.smarthms.common.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.smarthms.emr.repository.QuyenKhanCapRepository;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.sys.domain.GanVaiTro;
import vn.edu.ptit.smarthms.sys.domain.PhamViQuyen;
import vn.edu.ptit.smarthms.sys.domain.PhienDangNhap;
import vn.edu.ptit.smarthms.sys.domain.QuyenCuaVaiTro;
import vn.edu.ptit.smarthms.sys.domain.TaiKhoan;
import vn.edu.ptit.smarthms.sys.domain.YeuCauQuyen;
import vn.edu.ptit.smarthms.sys.repository.GanVaiTroRepository;
import vn.edu.ptit.smarthms.sys.repository.PhienDangNhapRepository;
import vn.edu.ptit.smarthms.sys.repository.QuyenCuaVaiTroRepository;
import vn.edu.ptit.smarthms.sys.repository.ThamSoRepository;
import vn.edu.ptit.smarthms.sys.repository.YeuCauQuyenRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Tải, gia hạn và nạp thông tin quyền phiên đăng nhập trong transaction ngắn tách khỏi Servlet Filter
 */
@Service
public class PhienXacThucService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Value("${app.security.session-timeout-minutes:30}")
    private int defaultSessionTimeoutMinutes;

    private final PhienDangNhapRepository phienRepository;
    private final GanVaiTroRepository ganVaiTroRepository;
    private final QuyenCuaVaiTroRepository quyenCuaVaiTroRepository;
    private final YeuCauQuyenRepository yeuCauQuyenRepository;
    private final ThamSoRepository thamSoRepository;
    private final QuyenKhanCapRepository quyenKhanCapRepository;

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Khởi tạo PhienXacThucService và tiêm các phụ thuộc cần thiết qua constructor injection
     */
    public PhienXacThucService(
        PhienDangNhapRepository phienRepository,
        GanVaiTroRepository ganVaiTroRepository,
        QuyenCuaVaiTroRepository quyenCuaVaiTroRepository,
        YeuCauQuyenRepository yeuCauQuyenRepository,
        ThamSoRepository thamSoRepository,
        QuyenKhanCapRepository quyenKhanCapRepository
    ) {
        this.phienRepository = phienRepository;
        this.ganVaiTroRepository = ganVaiTroRepository;
        this.quyenCuaVaiTroRepository = quyenCuaVaiTroRepository;
        this.yeuCauQuyenRepository = yeuCauQuyenRepository;
        this.thamSoRepository = thamSoRepository;
        this.quyenKhanCapRepository = quyenKhanCapRepository;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kết quả kiểm tra phiên đăng nhập theo cookie trước khi thực thi controller
     */
    public sealed interface KetQuaKiemTraPhien permits KetQuaKhongHopLe, KetQuaCanDoiMatKhau, KetQuaHopLe {}

    public record KetQuaKhongHopLe() implements KetQuaKiemTraPhien {}

    public record KetQuaCanDoiMatKhau() implements KetQuaKiemTraPhien {}

    public record KetQuaHopLe(HmsUserPrincipal principal) implements KetQuaKiemTraPhien {}

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra cookie phiên đăng nhập, gia hạn phiên và tổng hợp quyền R/K/V/V4/T
     */
    @Transactional
    public KetQuaKiemTraPhien xacThucCookie(String token, String requestUri) {
        if (token == null || token.isBlank()) {
            return new KetQuaKhongHopLe();
        }

        Optional<PhienDangNhap> optPhien = phienRepository.findByMaPhien(token);
        if (optPhien.isEmpty()) {
            return new KetQuaKhongHopLe();
        }

        PhienDangNhap phien = optPhien.get();
        OffsetDateTime now = OffsetDateTime.now(VN_ZONE);

        if (phien.getTrangThai() != PhienDangNhap.TrangThai.DANG_MO) {
            return new KetQuaKhongHopLe();
        }
        if (phien.getHetHan().isBefore(now)) {
            phien.setTrangThai(PhienDangNhap.TrangThai.HET_HAN);
            phienRepository.save(phien);
            return new KetQuaKhongHopLe();
        }

        TaiKhoan tk = phien.getTaiKhoan();
        NhanVien nv = tk.getNhanVien();
        if (tk.getTrangThai() != TaiKhoan.TrangThai.HOAT_DONG || nv.getTrangThai() != NhanVien.TrangThai.DANG_LAM_VIEC) {
            phien.setTrangThai(PhienDangNhap.TrangThai.BI_HUY);
            phienRepository.save(phien);
            return new KetQuaKhongHopLe();
        }

        if (tk.isPhaiDoiMatKhau() && !duocPhepKhiCanDoiMatKhau(requestUri)) {
            return new KetQuaCanDoiMatKhau();
        }

        int timeoutMin = thamSoRepository.findByTen("PHIEN_HET_HAN_PHUT")
            .map(t -> parsePositiveInt(t.getGiaTri(), defaultSessionTimeoutMinutes))
            .orElse(defaultSessionTimeoutMinutes);
        OffsetDateTime hetHanMoi = now.plusMinutes(timeoutMin);
        if (phien.getHetHan().isBefore(hetHanMoi.minusSeconds(30))) {
            phienRepository.giaHanPhien(phien.getId(), hetHanMoi, now);
        }

        LocalDate today = now.toLocalDate();
        List<GanVaiTro> activeGrants = ganVaiTroRepository.timVaiTroHieuLuc(tk.getId(), today);
        Set<String> roleCodes = new HashSet<>();
        Map<String, List<HmsUserPrincipal.QuyenHieuLuc>> permissions = new HashMap<>();

        if (!activeGrants.isEmpty()) {
            List<UUID> roleIds = activeGrants.stream().map(g -> g.getVaiTro().getId()).toList();
            List<QuyenCuaVaiTro> rolePerms = quyenCuaVaiTroRepository.findByVaiTroIdIn(roleIds);
            Map<UUID, List<QuyenCuaVaiTro>> byRole = new HashMap<>();
            for (QuyenCuaVaiTro qv : rolePerms) {
                if (qv.getTrangThaiDuyet() == QuyenCuaVaiTro.TrangThaiDuyet.KHONG_CAN_DUYET
                    || qv.getTrangThaiDuyet() == QuyenCuaVaiTro.TrangThaiDuyet.DA_DUYET) {
                    byRole.computeIfAbsent(qv.getVaiTro().getId(), k -> new ArrayList<>()).add(qv);
                }
            }
            for (GanVaiTro g : activeGrants) {
                if (!g.getVaiTro().isDangDung()) continue;
                String maVaiTro = g.getVaiTro().getMaVaiTro();
                roleCodes.add(maVaiTro);
                UUID grantKhoaId = g.getKhoaApDung() != null ? g.getKhoaApDung().getId() : null;
                for (QuyenCuaVaiTro qv : byRole.getOrDefault(g.getVaiTro().getId(), List.of())) {
                    // PQ-04 safeguard: ROLE_QTHT only carries SYS permissions
                    if ("ROLE_QTHT".equals(maVaiTro) && !"SYS".equals(qv.getQuyen().getModule())) {
                        continue;
                    }
                    permissions.computeIfAbsent(qv.getQuyen().getMaQuyen(), k -> new ArrayList<>())
                        .add(new HmsUserPrincipal.QuyenHieuLuc(qv.getPhamVi(), grantKhoaId));
                }
            }
        }

        List<YeuCauQuyen> approvedSensitive = yeuCauQuyenRepository.timQuyenNhayCamConHan(tk.getId(), today);
        UUID empKhoaId = nv.getKhoaPhong() != null ? nv.getKhoaPhong().getId() : null;
        boolean laQtht = roleCodes.contains("ROLE_QTHT");
        for (YeuCauQuyen yc : approvedSensitive) {
            if (laQtht && !"SYS".equals(yc.getQuyen().getModule())) {
                continue;
            }
            permissions.computeIfAbsent(yc.getQuyen().getMaQuyen(), k -> new ArrayList<>())
                .add(new HmsUserPrincipal.QuyenHieuLuc(yc.getPhamVi(), empKhoaId));
        }

        for (String ndQuyen : List.of("SYS-01", "SYS-02", "SYS-03", "SYS-04")) {
            permissions.computeIfAbsent(ndQuyen, k -> new ArrayList<>())
                .add(new HmsUserPrincipal.QuyenHieuLuc(PhamViQuyen.R, empKhoaId));
        }

        Set<UUID> emergencyPatientIds = quyenKhanCapRepository.timNguoiBenhKhanCapConHan(nv.getId(), now);

        HmsUserPrincipal principal = new HmsUserPrincipal(
            tk.getId(),
            nv.getId(),
            tk.getTenDangNhap(),
            nv.getHoTen(),
            empKhoaId,
            nv.getKhoaPhong() != null ? nv.getKhoaPhong().getTenKhoa() : null,
            phien.getMaPhien(),
            tk.isPhaiDoiMatKhau(),
            Set.copyOf(roleCodes),
            permissions,
            emergencyPatientIds
        );
        return new KetQuaHopLe(principal);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Kiểm tra URI được phép gọi khi tài khoản đang ở trạng thái bắt buộc đổi mật khẩu lần đầu
     */
    private boolean duocPhepKhiCanDoiMatKhau(String uri) {
        return uri.equals("/api/sys/tai-khoan/doi-mat-khau")
            || uri.equals("/api/sys/tai-khoan/cua-toi")
            || uri.equals("/api/sys/dang-xuat");
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Chuyển đổi tham số chuỗi sang số nguyên dương với giá trị mặc định an toàn
     */
    private int parsePositiveInt(String val, int fallback) {
        try {
            int n = Integer.parseInt(val.trim());
            return n > 0 ? n : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }
}
