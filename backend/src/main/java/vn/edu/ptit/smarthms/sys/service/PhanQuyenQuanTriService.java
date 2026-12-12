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
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.service.NhanSuNenTangService;
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.api.dto.SysYeuCauDto;
import vn.edu.ptit.smarthms.sys.domain.GanVaiTro;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.domain.PhamViQuyen;
import vn.edu.ptit.smarthms.sys.domain.Quyen;
import vn.edu.ptit.smarthms.sys.domain.QuyenCuaVaiTro;
import vn.edu.ptit.smarthms.sys.domain.RaSoatQuyen;
import vn.edu.ptit.smarthms.sys.domain.TaiKhoan;
import vn.edu.ptit.smarthms.sys.domain.VaiTro;
import vn.edu.ptit.smarthms.sys.domain.YeuCauQuyen;
import vn.edu.ptit.smarthms.sys.repository.GanVaiTroRepository;
import vn.edu.ptit.smarthms.sys.repository.PhienDangNhapRepository;
import vn.edu.ptit.smarthms.sys.repository.QuyenCuaVaiTroRepository;
import vn.edu.ptit.smarthms.sys.repository.QuyenRepository;
import vn.edu.ptit.smarthms.sys.repository.RaSoatQuyenRepository;
import vn.edu.ptit.smarthms.sys.repository.TaiKhoanRepository;
import vn.edu.ptit.smarthms.sys.repository.VaiTroRepository;
import vn.edu.ptit.smarthms.sys.repository.YeuCauQuyenRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Dịch vụ quản lý vai trò, phân quyền, gán vai trò, đề nghị/duyệt quyền nhạy cảm và rà soát quyền (UC-SYS-06..10, 20)
 */
@Service
public class PhanQuyenQuanTriService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final VaiTroRepository vaiTroRepository;
    private final QuyenRepository quyenRepository;
    private final QuyenCuaVaiTroRepository quyenCuaVaiTroRepository;
    private final GanVaiTroRepository ganVaiTroRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final YeuCauQuyenRepository yeuCauQuyenRepository;
    private final RaSoatQuyenRepository raSoatQuyenRepository;
    private final PhienDangNhapRepository phienRepository;
    private final NhanSuNenTangService nhanSuService;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;

    public PhanQuyenQuanTriService(
        VaiTroRepository vaiTroRepository,
        QuyenRepository quyenRepository,
        QuyenCuaVaiTroRepository quyenCuaVaiTroRepository,
        GanVaiTroRepository ganVaiTroRepository,
        TaiKhoanRepository taiKhoanRepository,
        YeuCauQuyenRepository yeuCauQuyenRepository,
        RaSoatQuyenRepository raSoatQuyenRepository,
        PhienDangNhapRepository phienRepository,
        NhanSuNenTangService nhanSuService,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService
    ) {
        this.vaiTroRepository = vaiTroRepository;
        this.quyenRepository = quyenRepository;
        this.quyenCuaVaiTroRepository = quyenCuaVaiTroRepository;
        this.ganVaiTroRepository = ganVaiTroRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.yeuCauQuyenRepository = yeuCauQuyenRepository;
        this.raSoatQuyenRepository = raSoatQuyenRepository;
        this.phienRepository = phienRepository;
        this.nhanSuService = nhanSuService;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê toàn bộ vai trò kèm số tài khoản đang được gán (UC-SYS-06)
     */
    @Transactional(readOnly = true)
    public List<SysPhanHoiDto.VaiTroPhanHoi> danhSachVaiTro() {
        kiemTraQuyenService.nguoiDungHienTai();
        return vaiTroRepository.findAll().stream()
            .map(v -> mapVaiTro(v))
            .toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Thêm hoặc sửa vai trò hệ thống, chặn ngừng dùng vai trò đang còn tài khoản (UC-SYS-06, BR-SYS-05)
     */
    @Transactional
    public SysPhanHoiDto.VaiTroPhanHoi luuVaiTro(SysYeuCauDto.LuuVaiTroYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-06", "VaiTro", yeuCau.maVaiTro());
        String ma = yeuCau.maVaiTro().trim().toUpperCase();
        VaiTro vt;
        if (yeuCau.id() == null) {
            if (vaiTroRepository.existsByMaVaiTro(ma)) {
                throw NgoaiLeHeThong.xungDot("Mã vai trò '" + ma + "' đã tồn tại.");
            }
            vt = new VaiTro();
        } else {
            vt = vaiTroRepository.findById(yeuCau.id())
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy vai trò."));
            if (yeuCau.phienBan() != null && !yeuCau.phienBan().equals(vt.getPhienBan())) {
                throw NgoaiLeHeThong.xungDot("Vai trò đã được cập nhật bởi phiên khác. Vui lòng tải lại.");
            }
            if (vaiTroRepository.existsByMaVaiTroAndIdNot(ma, vt.getId())) {
                throw NgoaiLeHeThong.xungDot("Mã vai trò '" + ma + "' đã tồn tại.");
            }
            if (Boolean.FALSE.equals(yeuCau.dangDung())) {
                long dangGan = ganVaiTroRepository.countByVaiTroIdAndTrangThai(vt.getId(), GanVaiTro.TrangThai.HIEU_LUC);
                if (dangGan > 0) {
                    throw NgoaiLeHeThong.loiNghiepVu("Vai trò đang có " + dangGan + " tài khoản sử dụng, hãy thu hồi hoặc chuyển vai trò trước.");
                }
            }
        }
        vt.setMaVaiTro(ma);
        vt.setTenVaiTro(yeuCau.tenVaiTro().trim());
        vt.setModule(yeuCau.module() != null && !yeuCau.module().isBlank() ? yeuCau.module().trim().toUpperCase() : null);
        vt.setDangDung(yeuCau.dangDung() == null || yeuCau.dangDung());
        vt = vaiTroRepository.save(vt);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.SUA, "VaiTro", vt.getMaVaiTro(),
            null, Map.of("tenVaiTro", vt.getTenVaiTro(), "dangDung", vt.isDangDung()));
        return mapVaiTro(vt);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê toàn bộ danh mục mã quyền phục vụ lưới phân quyền UC-SYS-07 và đề nghị quyền UC-SYS-09
     */
    @Transactional(readOnly = true)
    public List<SysPhanHoiDto.QuyenPhanHoi> danhSachQuyen() {
        kiemTraQuyenService.nguoiDungHienTai();
        return quyenRepository.findAllByOrderByMaQuyenAsc().stream()
            .map(q -> new SysPhanHoiDto.QuyenPhanHoi(q.getId(), q.getMaQuyen(), q.getTenQuyen(), q.getModule(), q.isNhayCam()))
            .toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem các quyền đã phân cho một vai trò cụ thể (API phụ trợ UC-SYS-07)
     */
    @Transactional(readOnly = true)
    public List<SysPhanHoiDto.QuyenCuaVaiTroPhanHoi> xemQuyenCuaVaiTro(UUID vaiTroId) {
        kiemTraQuyenService.yeuCauQuyen("SYS-07", "QuyenCuaVaiTro", vaiTroId.toString());
        return quyenCuaVaiTroRepository.findByVaiTroId(vaiTroId).stream()
            .map(this::mapQuyenCuaVaiTro)
            .toList();
    }

    private record QuyenPhamViKey(UUID quyenId, PhamViQuyen phamVi) {}

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cập nhật ma trận quyền cho vai trò theo chênh lệch, giữ nguyên dòng trùng cặp tblQuyenId/phamVi (UC-SYS-07, A2)
     */
    @Transactional
    public List<SysPhanHoiDto.QuyenCuaVaiTroPhanHoi> phanQuyen(UUID vaiTroId, SysYeuCauDto.PhanQuyenYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-07", "QuyenCuaVaiTro", vaiTroId.toString());
        VaiTro vt = vaiTroRepository.findById(vaiTroId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy vai trò."));

        List<QuyenCuaVaiTro> hienTai = quyenCuaVaiTroRepository.findByVaiTroId(vaiTroId);
        List<String> quyenCu = hienTai.stream()
            .map(qv -> qv.getQuyen().getMaQuyen() + ":" + qv.getPhamVi().name())
            .toList();

        Map<QuyenPhamViKey, SysYeuCauDto.PhanQuyenMucYeuCau> yeuCauTheoQuyenVaPhamVi = new LinkedHashMap<>();
        for (SysYeuCauDto.PhanQuyenMucYeuCau muc : yeuCau.danhSachQuyen()) {
            yeuCauTheoQuyenVaPhamVi.put(new QuyenPhamViKey(muc.tblQuyenId(), muc.phamVi()), muc);
        }

        Map<UUID, Quyen> quyenMap = new LinkedHashMap<>();
        for (UUID quyenId : yeuCauTheoQuyenVaPhamVi.keySet().stream()
            .map(QuyenPhamViKey::quyenId).distinct().toList()) {
            Quyen q = quyenRepository.findById(quyenId)
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy mã quyền."));
            // BR-SYS-07: Quản trị hệ thống không được cấp quyền nghiệp vụ ngoài SYS
            if ("ROLE_QTHT".equals(vt.getMaVaiTro()) && !"SYS".equals(q.getModule())) {
                throw NgoaiLeHeThong.khongCoQuyen("Không được phép cấp quyền nghiệp vụ module " + q.getModule() + " cho vai trò Quản trị hệ thống.");
            }
            quyenMap.put(quyenId, q);
        }

        Map<QuyenPhamViKey, List<QuyenCuaVaiTro>> hienTaiTheoKey = new LinkedHashMap<>();
        for (QuyenCuaVaiTro qv : hienTai) {
            QuyenPhamViKey key = new QuyenPhamViKey(qv.getQuyen().getId(), qv.getPhamVi());
            hienTaiTheoKey.computeIfAbsent(key, ignored -> new ArrayList<>()).add(qv);
        }

        List<QuyenCuaVaiTro> giuNguyen = new ArrayList<>();
        List<QuyenCuaVaiTro> canThem = new ArrayList<>();
        for (SysYeuCauDto.PhanQuyenMucYeuCau muc : yeuCauTheoQuyenVaPhamVi.values()) {
            QuyenPhamViKey key = new QuyenPhamViKey(muc.tblQuyenId(), muc.phamVi());
            List<QuyenCuaVaiTro> existing = hienTaiTheoKey.get(key);
            if (existing != null) {
                giuNguyen.addAll(existing);
            } else {
                Quyen q = quyenMap.get(muc.tblQuyenId());
                QuyenCuaVaiTro qv = new QuyenCuaVaiTro();
                qv.setVaiTro(vt);
                qv.setQuyen(q);
                qv.setPhamVi(muc.phamVi());
                qv.setTrangThaiDuyet(q.isNhayCam()
                    ? QuyenCuaVaiTro.TrangThaiDuyet.CHO_DUYET
                    : QuyenCuaVaiTro.TrangThaiDuyet.KHONG_CAN_DUYET);
                canThem.add(qv);
            }
        }

        List<QuyenCuaVaiTro> canXoa = hienTaiTheoKey.entrySet().stream()
            .filter(entry -> !yeuCauTheoQuyenVaPhamVi.containsKey(entry.getKey()))
            .flatMap(entry -> entry.getValue().stream())
            .toList();
        if (!canXoa.isEmpty()) {
            quyenCuaVaiTroRepository.deleteAll(canXoa);
            quyenCuaVaiTroRepository.flush();
        }
        List<QuyenCuaVaiTro> daThem = canThem.isEmpty() ? List.of() : quyenCuaVaiTroRepository.saveAll(canThem);

        List<QuyenCuaVaiTro> ketQua = new ArrayList<>(giuNguyen.size() + daThem.size());
        ketQua.addAll(giuNguyen);
        ketQua.addAll(daThem);

        List<String> quyenMoi = ketQua.stream()
            .map(qv -> qv.getQuyen().getMaQuyen() + ":" + qv.getPhamVi().name() + "(" + qv.getTrangThaiDuyet().name() + ")")
            .toList();
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.SUA, "QuyenCuaVaiTro", vt.getMaVaiTro(),
            Map.of("quyen", quyenCu), Map.of("quyen", quyenMoi));
        return ketQua.stream().map(this::mapQuyenCuaVaiTro).toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem danh sách vai trò đã gán cho một tài khoản (API phụ trợ UC-SYS-08)
     */
    @Transactional(readOnly = true)
    public List<SysPhanHoiDto.GanVaiTroPhanHoi> danhSachVaiTroCuaTaiKhoan(UUID taiKhoanId) {
        kiemTraQuyenService.yeuCauQuyen("SYS-08", "GanVaiTro", taiKhoanId.toString());
        return ganVaiTroRepository.findByTaiKhoanIdOrderByTuNgayDesc(taiKhoanId).stream()
            .map(this::mapGanVaiTro)
            .toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gán vai trò cho tài khoản, chặn tự gán cho chính mình (UC-SYS-08, BR-SYS-07)
     */
    @Transactional
    public SysPhanHoiDto.GanVaiTroPhanHoi ganVaiTro(UUID taiKhoanId, SysYeuCauDto.GanVaiTroYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-08", "GanVaiTro", taiKhoanId.toString());
        if (taiKhoanId.equals(user.taiKhoanId())) {
            throw NgoaiLeHeThong.khongCoQuyen("Quản trị hệ thống không được tự gán vai trò cho chính tài khoản của mình.");
        }
        TaiKhoan tk = taiKhoanRepository.findById(taiKhoanId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy tài khoản."));
        if (tk.getTrangThai() != TaiKhoan.TrangThai.HOAT_DONG) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ được gán vai trò cho tài khoản đang ở trạng thái Hoạt động.");
        }
        VaiTro vt = vaiTroRepository.findById(yeuCau.tblVaiTroId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy vai trò."));
        if (!vt.isDangDung()) {
            throw NgoaiLeHeThong.loiNghiepVu("Vai trò này đã ngừng sử dụng.");
        }
        if (yeuCau.denNgay() != null && yeuCau.denNgay().isBefore(yeuCau.tuNgay())) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày kết thúc không được nhỏ hơn ngày bắt đầu.");
        }

        // Kiểm tra vai trò có quyền nhạy cảm chưa duyệt ở mức role mà tài khoản chưa có đề nghị duyệt khớp đúng mã quyền và còn hạn
        LocalDate today = LocalDate.now(VN_ZONE);
        if (ganVaiTroRepository.timVaiTroHieuLuc(taiKhoanId, today).stream()
                .anyMatch(g -> "ROLE_QTHT".equals(g.getVaiTro().getMaVaiTro()))
            && !"SYS".equals(vt.getModule())) {
            throw NgoaiLeHeThong.khongCoQuyen("Không được phép gán vai trò nghiệp vụ ngoài SYS cho tài khoản Quản trị hệ thống.");
        }
        List<QuyenCuaVaiTro> rolePerms = quyenCuaVaiTroRepository.findByVaiTroId(vt.getId());
        for (QuyenCuaVaiTro qv : rolePerms) {
            if (qv.getTrangThaiDuyet() == QuyenCuaVaiTro.TrangThaiDuyet.CHO_DUYET
                && !yeuCauQuyenRepository.existsByTaiKhoanIdAndQuyenIdAndTrangThaiAndThoiHanGreaterThanEqual(
                    taiKhoanId, qv.getQuyen().getId(), YeuCauQuyen.TrangThai.DA_DUYET, today)) {
                throw NgoaiLeHeThong.loiNghiepVu(
                    "Vai trò có quyền nhạy cảm '" + qv.getQuyen().getMaQuyen() + "' đang chờ phê duyệt, chưa thể gán.");
            }
        }

        KhoaPhong khoa = yeuCau.khoaApDungId() != null ? nhanSuService.timKhoaPhongTheoId(yeuCau.khoaApDungId()) : null;
        NhanVien nguoiGan = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        GanVaiTro g = new GanVaiTro();
        g.setTaiKhoan(tk);
        g.setVaiTro(vt);
        g.setKhoaApDung(khoa);
        g.setTuNgay(yeuCau.tuNgay());
        g.setDenNgay(yeuCau.denNgay());
        g.setNguoiGan(nguoiGan);
        g.setTrangThai(GanVaiTro.TrangThai.HIEU_LUC);
        g = ganVaiTroRepository.save(g);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.THEM, "GanVaiTro", tk.getTenDangNhap(),
            null, Map.of("vaiTro", vt.getMaVaiTro(), "khoa", khoa != null ? khoa.getMaKhoa() : "TOAN_VIEN"));
        return mapGanVaiTro(g);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Thu hồi vai trò đang gán và hủy phiên đăng nhập hiện tại của tài khoản đó (UC-SYS-08)
     */
    @Transactional
    public SysPhanHoiDto.GanVaiTroPhanHoi thuHoiVaiTro(UUID ganVaiTroId, SysYeuCauDto.ThuHoiVaiTroYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-08", "GanVaiTro", ganVaiTroId.toString());
        GanVaiTro g = ganVaiTroRepository.findById(ganVaiTroId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy bản ghi gán vai trò."));
        g.setTrangThai(GanVaiTro.TrangThai.DA_THU_HOI);
        g.setLyDoThuHoi(yeuCau.lyDoThuHoi().trim());
        g = ganVaiTroRepository.save(g);
        phienRepository.huyTatCaPhienDangMo(g.getTaiKhoan().getId());

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.SUA, "GanVaiTro", g.getTaiKhoan().getTenDangNhap(),
            Map.of("trangThai", "HIEU_LUC"),
            Map.of("trangThai", "DA_THU_HOI", "vaiTro", g.getVaiTro().getMaVaiTro(), "lyDo", yeuCau.lyDoThuHoi().trim()));
        return mapGanVaiTro(g);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu tài khoản hoạt động thuộc phạm vi khoa của Trưởng khoa phục vụ đề nghị quyền nhạy cảm (UC-SYS-09, TD-ISS-03, RV-003)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<SysPhanHoiDto.TaiKhoanPhanHoi> traCuuNhanSuDeNghiQuyen(
        String tuKhoa, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-09", "YeuCauQuyenNhanSu", tuKhoa);
        UUID filterKhoa = user.coPhamViToanVien("SYS-09") ? null : user.khoaPhongId();
        Page<TaiKhoan> page = taiKhoanRepository.timKiemTheoKhoa(
            ChuanHoaChuoi.khongDau(tuKhoa),
            TaiKhoan.TrangThai.HOAT_DONG,
            filterKhoa,
            PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 15))
        );
        return TrangPhanHoi.tuPage(page.map(tk -> new SysPhanHoiDto.TaiKhoanPhanHoi(
            tk.getId(),
            tk.getNhanVien().getId(),
            tk.getNhanVien().getMaNhanVien(),
            tk.getNhanVien().getHoTen(),
            tk.getTenDangNhap(),
            tk.getTrangThai(),
            tk.isPhaiDoiMatKhau(),
            tk.getLanDangNhapCuoi(),
            null,
            tk.getNhanVien().getKhoaPhong() != null ? tk.getNhanVien().getKhoaPhong().getId() : null,
            tk.getNhanVien().getKhoaPhong() != null ? tk.getNhanVien().getKhoaPhong().getTenKhoa() : null,
            Set.of(),
            Set.of(),
            tk.getPhienBan()
        )));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh sách đề nghị quyền nhạy cảm theo phạm vi khoa/toàn viện (UC-SYS-09/10)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<SysPhanHoiDto.YeuCauQuyenPhanHoi> danhSachYeuCauQuyen(
        YeuCauQuyen.TrangThai trangThai, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        if (!user.coQuyen("SYS-09") && !user.coQuyen("SYS-10")) {
            throw NgoaiLeHeThong.khongCoQuyen("Bạn không có quyền xem đề nghị quyền nhạy cảm.");
        }
        UUID filterKhoa = (user.coPhamViToanVien("SYS-10") || user.coPhamViToanVien("SYS-09")) ? null : user.khoaPhongId();
        Page<YeuCauQuyen> page = yeuCauQuyenRepository.timTheoBoLoc(
            trangThai, filterKhoa, PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50))
        );
        return TrangPhanHoi.tuPage(page.map(this::mapYeuCauQuyen));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Trưởng khoa gửi đề nghị cấp quyền nhạy cảm cho nhân viên khoa mình (UC-SYS-09, BR-SYS-06)
     */
    @Transactional
    public SysPhanHoiDto.YeuCauQuyenPhanHoi deNghiQuyen(SysYeuCauDto.DeNghiQuyenYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-09", "YeuCauQuyen", null);
        TaiKhoan tk = taiKhoanRepository.findById(yeuCau.tblTaiKhoanId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy tài khoản."));
        if (tk.getTrangThai() != TaiKhoan.TrangThai.HOAT_DONG) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ được đề nghị quyền cho tài khoản đang hoạt động.");
        }
        // Kiểm tra phạm vi khoa của Trưởng khoa
        UUID khoaNhanVien = tk.getNhanVien().getKhoaPhong() != null ? tk.getNhanVien().getKhoaPhong().getId() : null;
        if (!user.coPhamViToanVien("SYS-09") && !user.coPhamViKhoa("SYS-09", khoaNhanVien)) {
            throw NgoaiLeHeThong.khongCoQuyen("Trưởng khoa chỉ được đề nghị quyền nhạy cảm cho nhân viên thuộc khoa mình.");
        }
        Quyen quyen = quyenRepository.findById(yeuCau.tblQuyenId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy mã quyền."));
        if (!quyen.isNhayCam()) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ quyền được đánh dấu nhạy cảm mới được gửi theo luồng đề nghị quyền SYS-09.");
        }

        LocalDate today = LocalDate.now(VN_ZONE);
        boolean nguoiNhanLaQtht = ganVaiTroRepository.timVaiTroHieuLuc(tk.getId(), today).stream()
            .anyMatch(g -> "ROLE_QTHT".equals(g.getVaiTro().getMaVaiTro()));
        if (nguoiNhanLaQtht && !"SYS".equals(quyen.getModule())) {
            throw NgoaiLeHeThong.khongCoQuyen("Không được phép đề nghị quyền nghiệp vụ ngoài SYS cho Quản trị hệ thống.");
        }
        if (!yeuCau.thoiHan().isAfter(today)) {
            throw NgoaiLeHeThong.loiNghiepVu("Thời hạn hiệu lực phải sau ngày hiện tại.");
        }
        if (yeuCauQuyenRepository.existsByTaiKhoanIdAndQuyenIdAndTrangThaiAndThoiHanGreaterThanEqual(
            tk.getId(), quyen.getId(), YeuCauQuyen.TrangThai.DA_DUYET, today)) {
            throw NgoaiLeHeThong.xungDot("Nhân viên đã có quyền nhạy cảm này còn hiệu lực.");
        }

        YeuCauQuyen yc = new YeuCauQuyen();
        yc.setTaiKhoan(tk);
        yc.setQuyen(quyen);
        yc.setPhamVi(yeuCau.phamVi());
        yc.setThoiHan(yeuCau.thoiHan());
        yc.setLyDo(yeuCau.lyDo().trim());
        yc.setNguoiDeNghi(nhanSuService.timNhanVienTheoId(user.nhanVienId()));
        yc.setTrangThai(YeuCauQuyen.TrangThai.CHO_DUYET);
        yc = yeuCauQuyenRepository.save(yc);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.THEM, "YeuCauQuyen", yc.getId().toString(),
            null, Map.of("taiKhoan", tk.getTenDangNhap(), "maQuyen", quyen.getMaQuyen()));
        return mapYeuCauQuyen(yc);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ban Giám đốc duyệt hoặc từ chối đề nghị quyền nhạy cảm theo nguyên tắc bốn mắt V4 (UC-SYS-10)
     */
    @Transactional
    public SysPhanHoiDto.YeuCauQuyenPhanHoi duyetQuyen(UUID id, SysYeuCauDto.DuyetQuyenYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-10", "YeuCauQuyen", id.toString());
        YeuCauQuyen yc = yeuCauQuyenRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy đề nghị cấp quyền."));
        if (yc.getTrangThai() != YeuCauQuyen.TrangThai.CHO_DUYET) {
            throw NgoaiLeHeThong.loiNghiepVu("Đề nghị này đã được xử lý trước đó.");
        }

        // Bắt buộc bốn mắt: người duyệt != người đề nghị và != chủ tài khoản nhận quyền
        kiemTraQuyenService.kiemTraBonMat(yc.getNguoiDeNghi().getId(), "SYS-10",
            "Người duyệt quyền nhạy cảm phải khác người đề nghị (quy tắc bốn mắt V4).");
        if (yc.getTaiKhoan().getNhanVien().getId().equals(user.nhanVienId())) {
            throw NgoaiLeHeThong.khongCoQuyen("Không được tự duyệt quyền nhạy cảm cho chính mình.");
        }

        yc.setNguoiDuyet(nhanSuService.timNhanVienTheoId(user.nhanVienId()));
        if (Boolean.TRUE.equals(yeuCau.pheDuyet())) {
            yc.setTrangThai(YeuCauQuyen.TrangThai.DA_DUYET);
        } else {
            if (yeuCau.lyDoTuChoi() == null || yeuCau.lyDoTuChoi().isBlank()) {
                throw NgoaiLeHeThong.loiNghiepVu("Phải nhập lý do khi từ chối đề nghị quyền nhạy cảm.");
            }
            yc.setTrangThai(YeuCauQuyen.TrangThai.TU_CHOI);
            yc.setLyDoTuChoi(yeuCau.lyDoTuChoi().trim());
        }
        yc = yeuCauQuyenRepository.save(yc);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.SUA, "YeuCauQuyen", yc.getId().toString(),
            Map.of("trangThai", "CHO_DUYET"),
            Map.of("trangThai", yc.getTrangThai().name(), "maQuyen", yc.getQuyen().getMaQuyen()));
        return mapYeuCauQuyen(yc);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lấy danh sách tài khoản lâu không đăng nhập và quyền nhạy cảm đang cấp để rà soát định kỳ (UC-SYS-20)
     */
    @Transactional(readOnly = true)
    public SysPhanHoiDto.DeXuatRaSoatPhanHoi layDeXuatRaSoat() {
        kiemTraQuyenService.yeuCauQuyen("SYS-20", "RaSoatQuyen", null);
        OffsetDateTime threshold = OffsetDateTime.now(VN_ZONE).minusDays(90);
        LocalDate today = LocalDate.now(VN_ZONE);

        List<SysPhanHoiDto.TaiKhoanPhanHoi> inactive = taiKhoanRepository.findAll().stream()
            .filter(tk -> tk.getTrangThai() == TaiKhoan.TrangThai.HOAT_DONG
                && (tk.getLanDangNhapCuoi() == null || tk.getLanDangNhapCuoi().isBefore(threshold)))
            .map(tk -> new SysPhanHoiDto.TaiKhoanPhanHoi(
                tk.getId(), tk.getNhanVien().getId(), tk.getNhanVien().getMaNhanVien(), tk.getNhanVien().getHoTen(),
                tk.getTenDangNhap(), tk.getTrangThai(), tk.isPhaiDoiMatKhau(), tk.getLanDangNhapCuoi(), tk.getLyDoKhoa(),
                null, null, Set.of(), Set.of(), tk.getPhienBan()
            )).toList();

        List<GanVaiTro> activeGrants = ganVaiTroRepository.findByTrangThaiOrderByTuNgayDesc(GanVaiTro.TrangThai.HIEU_LUC);
        List<SysPhanHoiDto.GanVaiTroPhanHoi> sensitiveGrants = activeGrants.stream()
            .filter(g -> g.getDenNgay() == null || !g.getDenNgay().isBefore(today))
            .map(this::mapGanVaiTro)
            .toList();

        return new SysPhanHoiDto.DeXuatRaSoatPhanHoi(inactive, sensitiveGrants);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lưu biên bản rà soát quyền định kỳ và thu hồi các gán vai trò được đánh dấu (UC-SYS-20, BR-SYS-16)
     */
    @Transactional
    public SysPhanHoiDto.RaSoatQuyenPhanHoi luuRaSoat(SysYeuCauDto.LuuRaSoatYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("SYS-20", "RaSoatQuyen", yeuCau.ky());
        NhanVien nguoiRaSoat = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        RaSoatQuyen rs = new RaSoatQuyen();
        rs.setKy(yeuCau.ky().trim());
        rs.setNguoiRaSoat(nguoiRaSoat);
        rs.setKetQua(yeuCau.ketQua().trim());
        rs.setThoiGian(OffsetDateTime.now(VN_ZONE));
        rs = raSoatQuyenRepository.save(rs);

        int countThuHoi = 0;
        if (yeuCau.danhSachGanVaiTroThuHoiIds() != null) {
            for (UUID gId : yeuCau.danhSachGanVaiTroThuHoiIds()) {
                GanVaiTro g = ganVaiTroRepository.findById(gId)
                    .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy bản ghi gán vai trò cần thu hồi."));
                g.setTrangThai(GanVaiTro.TrangThai.DA_THU_HOI);
                g.setRaSoatQuyen(rs);
                g.setLyDoThuHoi(yeuCau.lyDoThuHoi() != null && !yeuCau.lyDoThuHoi().isBlank()
                    ? yeuCau.lyDoThuHoi().trim()
                    : "Thu hồi theo kỳ rà soát quyền " + rs.getKy());
                ganVaiTroRepository.save(g);
                phienRepository.huyTatCaPhienDangMo(g.getTaiKhoan().getId());
                countThuHoi++;
            }
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "SYS", NhatKy.ThaoTac.THEM, "RaSoatQuyen", rs.getKy(),
            null, Map.of("ketQua", rs.getKetQua(), "soQuyenThuHoi", countThuHoi));
        return new SysPhanHoiDto.RaSoatQuyenPhanHoi(rs.getId(), rs.getKy(), nguoiRaSoat.getHoTen(), rs.getKetQua(), rs.getThoiGian());
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem lịch sử các kỳ rà soát quyền đã lưu (API phụ trợ UC-SYS-20)
     */
    @Transactional(readOnly = true)
    public List<SysPhanHoiDto.RaSoatQuyenPhanHoi> lichSuRaSoat() {
        kiemTraQuyenService.yeuCauQuyen("SYS-20", "RaSoatQuyen", null);
        return raSoatQuyenRepository.findAllByOrderByThoiGianDesc().stream()
            .map(r -> new SysPhanHoiDto.RaSoatQuyenPhanHoi(
                r.getId(), r.getKy(), r.getNguoiRaSoat().getHoTen(), r.getKetQua(), r.getThoiGian()
            )).toList();
    }

    private SysPhanHoiDto.VaiTroPhanHoi mapVaiTro(VaiTro v) {
        long count = ganVaiTroRepository.countByVaiTroIdAndTrangThai(v.getId(), GanVaiTro.TrangThai.HIEU_LUC);
        return new SysPhanHoiDto.VaiTroPhanHoi(
            v.getId(), v.getMaVaiTro(), v.getTenVaiTro(), v.getModule(), v.isDangDung(), count, v.getPhienBan()
        );
    }

    private SysPhanHoiDto.QuyenCuaVaiTroPhanHoi mapQuyenCuaVaiTro(QuyenCuaVaiTro qv) {
        return new SysPhanHoiDto.QuyenCuaVaiTroPhanHoi(
            qv.getId(), qv.getVaiTro().getId(), qv.getQuyen().getId(),
            qv.getQuyen().getMaQuyen(), qv.getQuyen().getTenQuyen(), qv.getQuyen().getModule(),
            qv.getQuyen().isNhayCam(), qv.getPhamVi(), qv.getTrangThaiDuyet()
        );
    }

    private SysPhanHoiDto.GanVaiTroPhanHoi mapGanVaiTro(GanVaiTro g) {
        return new SysPhanHoiDto.GanVaiTroPhanHoi(
            g.getId(), g.getTaiKhoan().getId(), g.getTaiKhoan().getTenDangNhap(), g.getTaiKhoan().getNhanVien().getHoTen(),
            g.getVaiTro().getId(), g.getVaiTro().getMaVaiTro(), g.getVaiTro().getTenVaiTro(),
            g.getKhoaApDung() != null ? g.getKhoaApDung().getId() : null,
            g.getKhoaApDung() != null ? g.getKhoaApDung().getTenKhoa() : null,
            g.getTuNgay(), g.getDenNgay(), g.getNguoiGan().getHoTen(), g.getTrangThai(), g.getLyDoThuHoi()
        );
    }

    private SysPhanHoiDto.YeuCauQuyenPhanHoi mapYeuCauQuyen(YeuCauQuyen yc) {
        return new SysPhanHoiDto.YeuCauQuyenPhanHoi(
            yc.getId(), yc.getTaiKhoan().getId(), yc.getTaiKhoan().getTenDangNhap(), yc.getTaiKhoan().getNhanVien().getHoTen(),
            yc.getQuyen().getId(), yc.getQuyen().getMaQuyen(), yc.getQuyen().getTenQuyen(),
            yc.getPhamVi(), yc.getThoiHan(), yc.getLyDo(),
            yc.getNguoiDeNghi().getId(), yc.getNguoiDeNghi().getHoTen(), yc.getTrangThai(),
            yc.getNguoiDuyet() != null ? yc.getNguoiDuyet().getHoTen() : null,
            yc.getLyDoTuChoi(), yc.getNgayTao()
        );
    }
}
