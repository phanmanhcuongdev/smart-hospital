package vn.edu.ptit.smarthms.hr.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.api.TrangPhanHoi;
import vn.edu.ptit.smarthms.common.audit.NhatKyHoatDongService;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.hr.api.dto.HrPhanHoiDto;
import vn.edu.ptit.smarthms.hr.api.dto.HrYeuCauDto;
import vn.edu.ptit.smarthms.hr.domain.GiayPhepHanhNghe;
import vn.edu.ptit.smarthms.hr.domain.KhenThuongKyLuat;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.LichSuTrangThai;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.domain.QuaTrinhCongTac;
import vn.edu.ptit.smarthms.hr.domain.QuyetDinhNhanSu;
import vn.edu.ptit.smarthms.hr.domain.SuKienNhanSu;
import vn.edu.ptit.smarthms.hr.domain.ViTriViecLam;
import vn.edu.ptit.smarthms.hr.repository.GiayPhepHanhNgheRepository;
import vn.edu.ptit.smarthms.hr.repository.KhenThuongKyLuatRepository;
import vn.edu.ptit.smarthms.hr.repository.KhoaPhongRepository;
import vn.edu.ptit.smarthms.hr.repository.LichSuTrangThaiRepository;
import vn.edu.ptit.smarthms.hr.repository.NhanVienRepository;
import vn.edu.ptit.smarthms.hr.repository.QuaTrinhCongTacRepository;
import vn.edu.ptit.smarthms.hr.repository.QuyetDinhNhanSuRepository;
import vn.edu.ptit.smarthms.hr.repository.SuKienNhanSuRepository;
import vn.edu.ptit.smarthms.hr.repository.ViTriViecLamRepository;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.service.QuanTriTaiKhoanService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Dịch vụ quyết định nhân sự (V4), khen thưởng/kỷ luật, điều chuyển, báo cáo và đồng bộ NOI-HR-SYS-01 (UC-HR-14..19)
 */
@Service
public class QuyetDinhDieuChuyenService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final QuyetDinhNhanSuRepository quyetDinhRepository;
    private final NhanVienRepository nhanVienRepository;
    private final KhoaPhongRepository khoaPhongRepository;
    private final ViTriViecLamRepository viTriRepository;
    private final QuaTrinhCongTacRepository quaTrinhCongTacRepository;
    private final LichSuTrangThaiRepository lichSuTrangThaiRepository;
    private final KhenThuongKyLuatRepository khenThuongRepository;
    private final GiayPhepHanhNgheRepository giayPhepRepository;
    private final SuKienNhanSuRepository suKienRepository;
    private final QuanTriTaiKhoanService quanTriTaiKhoanService;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;

    public QuyetDinhDieuChuyenService(
        QuyetDinhNhanSuRepository quyetDinhRepository,
        NhanVienRepository nhanVienRepository,
        KhoaPhongRepository khoaPhongRepository,
        ViTriViecLamRepository viTriRepository,
        QuaTrinhCongTacRepository quaTrinhCongTacRepository,
        LichSuTrangThaiRepository lichSuTrangThaiRepository,
        KhenThuongKyLuatRepository khenThuongRepository,
        GiayPhepHanhNgheRepository giayPhepRepository,
        SuKienNhanSuRepository suKienRepository,
        QuanTriTaiKhoanService quanTriTaiKhoanService,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService
    ) {
        this.quyetDinhRepository = quyetDinhRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.khoaPhongRepository = khoaPhongRepository;
        this.viTriRepository = viTriRepository;
        this.quaTrinhCongTacRepository = quaTrinhCongTacRepository;
        this.lichSuTrangThaiRepository = lichSuTrangThaiRepository;
        this.khenThuongRepository = khenThuongRepository;
        this.giayPhepRepository = giayPhepRepository;
        this.suKienRepository = suKienRepository;
        this.quanTriTaiKhoanService = quanTriTaiKhoanService;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê và lọc quyết định nhân sự có phân trang (API phụ trợ UC-HR-14..16)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<HrPhanHoiDto.QuyetDinhNhanSuPhanHoi> danhSachQuyetDinh(
        QuyetDinhNhanSu.TrangThai trangThai,
        QuyetDinhNhanSu.LoaiQuyetDinh loaiQuyetDinh,
        UUID nhanVienId,
        int trang,
        int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        if (!user.coQuyen("HR-14") && !user.coQuyen("HR-15") && !user.coQuyen("HR-16")) {
            throw NgoaiLeHeThong.khongCoQuyen("Bạn không có quyền xem danh sách quyết định nhân sự.");
        }
        Page<QuyetDinhNhanSu> page = quyetDinhRepository.timTheoBoLoc(
            trangThai, loaiQuyetDinh, nhanVienId,
            PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50))
        );
        return TrangPhanHoi.tuPage(page.map(this::mapQuyetDinh));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Soạn thảo quyết định nhân sự chờ Ban Giám đốc phê duyệt (UC-HR-14, BR-HR-07)
     */
    @Transactional
    public HrPhanHoiDto.QuyetDinhNhanSuPhanHoi soanQuyetDinh(HrYeuCauDto.SoanQuyetDinhYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-14", "QuyetDinhNhanSu", yeuCau.soQuyetDinh());
        String soQd = yeuCau.soQuyetDinh().trim().toUpperCase();
        if (quyetDinhRepository.existsBySoQuyetDinh(soQd)) {
            throw NgoaiLeHeThong.xungDot("Số quyết định '" + soQd + "' đã tồn tại.");
        }
        NhanVien nv = nhanVienRepository.findWithDetailsById(yeuCau.tblNhanVienId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        NhanVien nguoiSoan = nhanVienRepository.findById(user.nhanVienId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy thông tin người soạn."));

        KhoaPhong khoaMoi = null;
        ViTriViecLam viTriMoi = null;
        if (yeuCau.loaiQuyetDinh() == QuyetDinhNhanSu.LoaiQuyetDinh.DIEU_CHUYEN) {
            if (yeuCau.khoaMoiId() == null || yeuCau.viTriMoiId() == null) {
                throw NgoaiLeHeThong.loiNghiepVu("Quyết định điều chuyển phải chỉ định khoa phòng mới và vị trí việc làm mới.");
            }
            khoaMoi = khoaPhongRepository.findById(yeuCau.khoaMoiId())
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy khoa phòng mới."));
            viTriMoi = viTriRepository.findById(yeuCau.viTriMoiId())
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy vị trí việc làm mới."));
        }

        QuyetDinhNhanSu qd = new QuyetDinhNhanSu();
        qd.setSoQuyetDinh(soQd);
        qd.setNhanVien(nv);
        qd.setLoaiQuyetDinh(yeuCau.loaiQuyetDinh());
        qd.setNgayHieuLuc(yeuCau.ngayHieuLuc());
        qd.setLyDo(yeuCau.lyDo().trim());
        qd.setKhoaMoi(khoaMoi);
        qd.setViTriMoi(viTriMoi);
        qd.setTrangThai(QuyetDinhNhanSu.TrangThai.DU_THAO);
        qd.setNguoiSoan(nguoiSoan);
        qd.setDaApDung(false);
        qd = quyetDinhRepository.save(qd);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.THEM, "QuyetDinhNhanSu", soQd,
            null, Map.of("loai", qd.getLoaiQuyetDinh().name(), "nhanVien", nv.getMaNhanVien()));
        return mapQuyetDinh(qd);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ban Giám đốc duyệt bốn mắt (V4) quyết định nhân sự, cập nhật trạng thái và phát sự kiện NOI-HR-SYS-01 (UC-HR-15)
     */
    @Transactional
    public HrPhanHoiDto.QuyetDinhNhanSuPhanHoi duyetQuyetDinh(UUID id, HrYeuCauDto.DuyetQuyetDinhYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-15", "QuyetDinhNhanSu", id.toString());
        QuyetDinhNhanSu qd = quyetDinhRepository.findByIdForUpdate(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy quyết định nhân sự."));

        if (qd.getTrangThai() != QuyetDinhNhanSu.TrangThai.DU_THAO) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ có thể duyệt quyết định đang ở trạng thái Dự thảo.");
        }

        kiemTraQuyenService.kiemTraBonMat(qd.getNguoiSoan().getId(), "HR-15",
            "Người duyệt quyết định nhân sự phải khác người soạn thảo (quy tắc bốn mắt V4).");

        NhanVien nguoiDuyet = nhanVienRepository.findById(user.nhanVienId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy thông tin người duyệt."));
        qd.setNguoiDuyet(nguoiDuyet);

        if (!Boolean.TRUE.equals(yeuCau.pheDuyet())) {
            if (yeuCau.lyDoThuHoi() == null || yeuCau.lyDoThuHoi().isBlank()) {
                throw NgoaiLeHeThong.loiNghiepVu("Phải nhập lý do khi từ chối duyệt quyết định nhân sự.");
            }
            qd.setTrangThai(QuyetDinhNhanSu.TrangThai.DA_THU_HOI);
            qd.setLyDoThuHoi(yeuCau.lyDoThuHoi().trim());
            qd = quyetDinhRepository.save(qd);
            nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "QuyetDinhNhanSu", qd.getSoQuyetDinh(),
                Map.of("trangThai", "DU_THAO"), Map.of("trangThai", "DA_THU_HOI", "lyDo", qd.getLyDoThuHoi()));
            return mapQuyetDinh(qd);
        }

        qd.setTrangThai(QuyetDinhNhanSu.TrangThai.DA_DUYET);
        qd = quyetDinhRepository.save(qd);
        boolean denHan = !qd.getNgayHieuLuc().isAfter(LocalDate.now(VN_ZONE));
        if (denHan) {
            apDungQuyetDinhDaDuyet(qd, user.taiKhoanId());
        }
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "QuyetDinhNhanSu", qd.getSoQuyetDinh(),
            Map.of("trangThai", "DU_THAO"), Map.of("trangThai", qd.getTrangThai().name(),
                "daApDung", qd.isDaApDung(), "loai", qd.getLoaiQuyetDinh().name()));
        return mapQuyetDinh(qd);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Áp dụng các quyết định đã duyệt đến hạn theo ngày Việt Nam và chạy bù sau thời gian ngừng dịch vụ (B1)
     */
    @Scheduled(fixedDelay = 60_000, initialDelay = 10_000)
    @Transactional
    public void apDungQuyetDinhDenHan() {
        LocalDate today = LocalDate.now(VN_ZONE);
        List<QuyetDinhNhanSu> denHan = quyetDinhRepository.timQuyetDinhDenHanKhoa(
            QuyetDinhNhanSu.TrangThai.DA_DUYET, today
        );
        for (QuyetDinhNhanSu qd : denHan) {
            if (qd.getTrangThai() == QuyetDinhNhanSu.TrangThai.DA_DUYET && !qd.isDaApDung()
                && !qd.getNgayHieuLuc().isAfter(today)) {
                apDungQuyetDinhDaDuyet(qd, null);
            }
        }
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Thu hồi quyết định nhân sự kèm lý do (UC-HR-16)
     */
    @Transactional
    public HrPhanHoiDto.QuyetDinhNhanSuPhanHoi thuHoiQuyetDinh(UUID id, HrYeuCauDto.ThuHoiQuyetDinhYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-16", "QuyetDinhNhanSu", id.toString());
        QuyetDinhNhanSu qd = quyetDinhRepository.findByIdForUpdate(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy quyết định nhân sự."));
        if (qd.getTrangThai() == QuyetDinhNhanSu.TrangThai.DA_THU_HOI) {
            throw NgoaiLeHeThong.loiNghiepVu("Quyết định này đã được thu hồi trước đó.");
        }
        kiemTraQuyenService.kiemTraBonMat(qd.getNguoiSoan().getId(), "HR-16",
            "Người thu hồi quyết định nhân sự phải khác người soạn thảo (quy tắc bốn mắt V4).");
        if (qd.isDaApDung() || qd.getTrangThai() == QuyetDinhNhanSu.TrangThai.DA_AP_DUNG) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Quyết định đã áp dụng vào hồ sơ nhân sự, không thể thu hồi trực tiếp. Vui lòng lập quyết định mới (Cho trở lại làm việc / Điều chuyển) để giữ lịch sử và đồng bộ tài khoản."
            );
        }
        String cu = qd.getTrangThai().name();
        qd.setTrangThai(QuyetDinhNhanSu.TrangThai.DA_THU_HOI);
        qd.setLyDoThuHoi(yeuCau.lyDoThuHoi().trim());
        qd = quyetDinhRepository.save(qd);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "QuyetDinhNhanSu", qd.getSoQuyetDinh(),
            Map.of("trangThai", cu), Map.of("trangThai", "DA_THU_HOI", "lyDo", qd.getLyDoThuHoi()));
        return mapQuyetDinh(qd);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ghi quyết định khen thưởng hoặc kỷ luật cho nhân viên (UC-HR-17)
     */
    @Transactional
    public HrPhanHoiDto.KhenThuongKyLuatPhanHoi ghiKhenThuongKyLuat(
        UUID nhanVienId, HrYeuCauDto.GhiKhenThuongKyLuatYeuCau yeuCau
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-17", "KhenThuongKyLuat", yeuCau.soQuyetDinh());
        NhanVien nv = nhanVienRepository.findById(nhanVienId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        NhanVien nguoiKy = nhanVienRepository.findById(user.nhanVienId()).orElse(null);

        KhenThuongKyLuat kt = new KhenThuongKyLuat();
        kt.setNhanVien(nv);
        kt.setLoai(yeuCau.loai());
        kt.setHinhThuc(yeuCau.hinhThuc().trim());
        kt.setSoQuyetDinh(yeuCau.soQuyetDinh().trim().toUpperCase());
        kt.setNgayQuyetDinh(yeuCau.ngayQuyetDinh());
        kt.setLyDo(yeuCau.lyDo().trim());
        kt.setNguoiKy(nguoiKy);
        kt.setFileScan(yeuCau.fileScan());
        kt = khenThuongRepository.save(kt);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.THEM, "KhenThuongKyLuat", kt.getSoQuyetDinh(),
            null, Map.of("nhanVien", nv.getMaNhanVien(), "loai", kt.getLoai().name()));
        return new HrPhanHoiDto.KhenThuongKyLuatPhanHoi(
            kt.getId(), kt.getLoai(), kt.getHinhThuc(), kt.getSoQuyetDinh(), kt.getNgayQuyetDinh(),
            kt.getLyDo(), nguoiKy != null ? nguoiKy.getHoTen() : null, kt.getFileScan()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Điều chuyển công tác nhân viên sang khoa/vị trí mới và phát sự kiện DIEU_CHUYEN sang SYS (UC-HR-18, NOI-HR-SYS-01)
     */
    @Transactional
    public HrPhanHoiDto.QuaTrinhCongTacPhanHoi dieuChuyenNhanVien(
        UUID nhanVienId, HrYeuCauDto.DieuChuyenNhanVienYeuCau yeuCau
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-18", "NhanVien", nhanVienId.toString());
        NhanVien nv = nhanVienRepository.findWithDetailsById(nhanVienId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        if (nv.getTrangThai() != NhanVien.TrangThai.DANG_LAM_VIEC) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ được điều chuyển nhân viên đang ở trạng thái Đang làm việc.");
        }

        KhoaPhong khoaMoi = khoaPhongRepository.findById(yeuCau.khoaMoiId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy khoa phòng mới."));
        if (!khoaMoi.isDangHoatDong()) {
            throw NgoaiLeHeThong.loiNghiepVu("Khoa phòng đích đang ngừng hoạt động.");
        }
        ViTriViecLam viTriMoi = viTriRepository.findById(yeuCau.viTriMoiId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy vị trí việc làm mới."));

        String soQuyetDinh = yeuCau.soQuyetDinh() == null || yeuCau.soQuyetDinh().isBlank()
            ? "HR18-" + UUID.randomUUID().toString().substring(0, 12)
            : yeuCau.soQuyetDinh().trim().toUpperCase();
        if (quyetDinhRepository.existsBySoQuyetDinh(soQuyetDinh)) {
            throw NgoaiLeHeThong.xungDot("Số quyết định '" + soQuyetDinh + "' đã tồn tại.");
        }

        NhanVien nguoiYeuCau = nhanVienRepository.findById(user.nhanVienId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy thông tin người thực hiện điều chuyển."));
        QuyetDinhNhanSu qd = new QuyetDinhNhanSu();
        qd.setSoQuyetDinh(soQuyetDinh);
        qd.setNhanVien(nv);
        qd.setLoaiQuyetDinh(QuyetDinhNhanSu.LoaiQuyetDinh.DIEU_CHUYEN);
        qd.setNgayHieuLuc(yeuCau.ngayHieuLuc());
        qd.setLyDo(yeuCau.lyDo().trim());
        qd.setKhoaMoi(khoaMoi);
        qd.setViTriMoi(viTriMoi);
        qd.setNguoiSoan(nguoiYeuCau);
        qd.setNguoiDuyet(nguoiYeuCau);
        qd.setTrangThai(QuyetDinhNhanSu.TrangThai.DA_DUYET);
        qd.setDaApDung(false);
        qd = quyetDinhRepository.save(qd);

        QuaTrinhCongTac qtMoi = null;
        boolean denHan = !yeuCau.ngayHieuLuc().isAfter(LocalDate.now(VN_ZONE));
        if (denHan) {
            qtMoi = apDungQuyetDinhDaDuyet(qd, user.taiKhoanId());
        }
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "NhanVien", nv.getMaNhanVien(),
            Map.of("trangThai", "DANG_LAM_VIEC"),
            Map.of("soQuyetDinh", soQuyetDinh, "khoaMoi", khoaMoi.getMaKhoa(),
                "viTriMoi", viTriMoi.getMaViTri(), "daApDung", denHan));

        return new HrPhanHoiDto.QuaTrinhCongTacPhanHoi(
            qtMoi != null ? qtMoi.getId() : qd.getId(), khoaMoi.getId(), khoaMoi.getTenKhoa(),
            viTriMoi.getId(), viTriMoi.getTenViTri(), yeuCau.ngayHieuLuc(),
            qtMoi != null ? qtMoi.getDenNgay() : null, soQuyetDinh, denHan
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tổng hợp báo cáo nhân lực bệnh viện theo khoa, vị trí, trạng thái và giấy phép (UC-HR-19)
     */
    @Transactional(readOnly = true)
    public HrPhanHoiDto.BaoCaoNhanLucPhanHoi baoCaoNhanLuc() {
        kiemTraQuyenService.yeuCauQuyen("HR-19", "BaoCaoNhanLuc", null);
        List<NhanVien> all = nhanVienRepository.findAll();
        long dangLam = all.stream().filter(n -> n.getTrangThai() == NhanVien.TrangThai.DANG_LAM_VIEC).count();
        long tamDinhChi = all.stream().filter(n -> n.getTrangThai() == NhanVien.TrangThai.TAM_DINH_CHI).count();
        long daNghi = all.stream().filter(n -> n.getTrangThai() == NhanVien.TrangThai.DA_NGHI_VIEC).count();
        long choNhan = all.stream().filter(n -> n.getTrangThai() == NhanVien.TrangThai.CHO_NHAN_VIEC).count();

        LocalDate today = LocalDate.now(VN_ZONE);
        List<GiayPhepHanhNghe> allGp = giayPhepRepository.findAll();
        long coGpHopLe = allGp.stream()
            .filter(g -> g.getTrangThaiXacMinh() == GiayPhepHanhNghe.TrangThaiXacMinh.DA_XAC_MINH
                && (g.getNgayHetHan() == null || !g.getNgayHetHan().isBefore(today)))
            .map(g -> g.getNhanVien().getId())
            .distinct()
            .count();
        long sapHetHan90 = giayPhepRepository.timHetHanTruoc(today.plusDays(90), null, PageRequest.of(0, 1))
            .getTotalElements();

        Map<String, Long> byKhoa = new LinkedHashMap<>();
        Map<String, Long> byViTri = new LinkedHashMap<>();
        for (NhanVien n : all) {
            if (n.getTrangThai() == NhanVien.TrangThai.DANG_LAM_VIEC) {
                String kName = n.getKhoaPhong() != null ? n.getKhoaPhong().getTenKhoa() : "Chưa phân khoa";
                String vName = n.getViTriViecLam() != null ? n.getViTriViecLam().getTenViTri() : "Chưa gắn vị trí";
                byKhoa.merge(kName, 1L, Long::sum);
                byViTri.merge(vName, 1L, Long::sum);
            }
        }

        List<HrPhanHoiDto.NhomThongKe> theoKhoa = byKhoa.entrySet().stream()
            .map(e -> new HrPhanHoiDto.NhomThongKe(e.getKey(), e.getValue()))
            .sorted((a, b) -> Long.compare(b.soLuong(), a.soLuong()))
            .toList();
        List<HrPhanHoiDto.NhomThongKe> theoViTri = byViTri.entrySet().stream()
            .map(e -> new HrPhanHoiDto.NhomThongKe(e.getKey(), e.getValue()))
            .sorted((a, b) -> Long.compare(b.soLuong(), a.soLuong()))
            .toList();

        return new HrPhanHoiDto.BaoCaoNhanLucPhanHoi(
            all.size(), dangLam, tamDinhChi, daNghi, choNhan, coGpHopLe, sapHetHan90, theoKhoa, theoViTri
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xuất báo cáo nhân lực dạng CSV UTF-8 theo khoa và vị trí (UC-HR-19)
     */
    @Transactional
    public byte[] xuatBaoCaoNhanLucCsv() {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-19", "BaoCaoNhanLuc", "EXPORT");
        HrPhanHoiDto.BaoCaoNhanLucPhanHoi bc = baoCaoNhanLuc();
        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("Nhom,Ten,SoLuong\n");
        sb.append("TongHop,TongNhanVien,").append(bc.tongNhanVien()).append('\n');
        sb.append("TongHop,DangLamViec,").append(bc.dangLamViec()).append('\n');
        sb.append("TongHop,TamDinhChi,").append(bc.tamDinhChi()).append('\n');
        sb.append("TongHop,DaNghiViec,").append(bc.daNghiViec()).append('\n');
        for (var k : bc.theoKhoa()) {
            sb.append("KhoaPhong,\"").append(k.ten().replace("\"", "\"\"")).append("\",").append(k.soLuong()).append('\n');
        }
        for (var v : bc.theoViTri()) {
            sb.append("ViTri,\"").append(v.ten().replace("\"", "\"\"")).append("\",").append(v.soLuong()).append('\n');
        }
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.XUAT, "BaoCaoNhanLuc", "CSV", null, null);
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Áp dụng đúng một lần quyết định đã duyệt đến ngày hiệu lực và tạo sự kiện HR→SYS sau commit (B1, HR-18)
     */
    private QuaTrinhCongTac apDungQuyetDinhDaDuyet(QuyetDinhNhanSu qd, UUID actorTaiKhoanId) {
        LocalDate today = LocalDate.now(VN_ZONE);
        if (qd.getTrangThai() != QuyetDinhNhanSu.TrangThai.DA_DUYET || qd.isDaApDung()
            || qd.getNgayHieuLuc().isAfter(today)) {
            return null;
        }

        NhanVien nv = qd.getNhanVien();
        NhanVien.TrangThai trangThaiCu = nv.getTrangThai();
        UUID khoaCuId = nv.getKhoaPhong() != null ? nv.getKhoaPhong().getId() : null;
        QuaTrinhCongTac qtMoi = null;
        switch (qd.getLoaiQuyetDinh()) {
            case TIEP_NHAN, CHO_TRO_LAI -> nv.setTrangThai(NhanVien.TrangThai.DANG_LAM_VIEC);
            case DINH_CHI -> nv.setTrangThai(NhanVien.TrangThai.TAM_DINH_CHI);
            case NGHI_VIEC -> nv.setTrangThai(NhanVien.TrangThai.DA_NGHI_VIEC);
            case DIEU_CHUYEN -> {
                if (qd.getKhoaMoi() == null || qd.getViTriMoi() == null) {
                    throw NgoaiLeHeThong.loiNghiepVu("Quyết định điều chuyển thiếu khoa hoặc vị trí đích.");
                }
                qtMoi = capNhatQuaTrinhDieuChuyen(nv, qd.getKhoaMoi(), qd.getViTriMoi(), qd.getNgayHieuLuc(), qd);
            }
        }
        nhanVienRepository.save(nv);

        if (trangThaiCu != nv.getTrangThai()) {
            LichSuTrangThai ls = new LichSuTrangThai();
            ls.setNhanVien(nv);
            ls.setQuyetDinhNhanSu(qd);
            ls.setTrangThaiCu(trangThaiCu.name());
            ls.setTrangThaiMoi(nv.getTrangThai().name());
            ls.setThoiDiem(OffsetDateTime.now(VN_ZONE));
            lichSuTrangThaiRepository.save(ls);
        }

        qd.setTrangThai(QuyetDinhNhanSu.TrangThai.DA_AP_DUNG);
        qd.setDaApDung(true);
        quyetDinhRepository.save(qd);

        Map<String, Object> noiDung = new LinkedHashMap<>();
        noiDung.put("soQuyetDinh", qd.getSoQuyetDinh());
        if (khoaCuId != null) noiDung.put("khoaCuId", khoaCuId.toString());
        if (qd.getKhoaMoi() != null) noiDung.put("khoaMoiId", qd.getKhoaMoi().getId().toString());
        if (qd.getViTriMoi() != null) noiDung.put("viTriMoiId", qd.getViTriMoi().getId().toString());

        SuKienNhanSu sk = new SuKienNhanSu();
        sk.setNhanVien(nv);
        sk.setQuyetDinhNhanSu(qd);
        sk.setLoaiSuKien(SuKienNhanSu.LoaiSuKien.valueOf(qd.getLoaiQuyetDinh().name()));
        sk.setNgayHieuLuc(qd.getNgayHieuLuc());
        sk.setNoiDung(noiDung);
        sk.setTrangThaiGui(SuKienNhanSu.TrangThaiGui.CHO_GUI);
        sk.setSoLanThu(0);
        Map<String, Object> schPayload = new LinkedHashMap<>();
        schPayload.put("eventId", qd.getId() + ":SCH");
        schPayload.put("nhanVienId", nv.getId().toString());
        schPayload.put("loaiSuKien", qd.getLoaiQuyetDinh().name());
        schPayload.put("ngayHieuLuc", qd.getNgayHieuLuc().toString());
        schPayload.put("khoaMoiId", qd.getKhoaMoi() != null ? qd.getKhoaMoi().getId().toString() : null);
        schPayload.put("viTriMoiId", qd.getViTriMoi() != null ? qd.getViTriMoi().getId().toString() : null);
        sk.setSchNoiDung(schPayload);
        sk.setSchTrangThaiGui("CHO_GUI");
        sk.setSchSoLanThu(0);
        sk = suKienRepository.save(sk);
        dangKyDongBoSuKienSauCommit(sk.getId(), actorTaiKhoanId);
        return qtMoi;
    }

    private QuaTrinhCongTac capNhatQuaTrinhDieuChuyen(
        NhanVien nv, KhoaPhong khoaMoi, ViTriViecLam viTriMoi, LocalDate ngayHieuLuc, QuyetDinhNhanSu qd
    ) {
        quaTrinhCongTacRepository.findFirstByNhanVienIdAndDenNgayIsNullOrderByTuNgayDesc(nv.getId())
            .ifPresent(oldQt -> {
                oldQt.setDenNgay(ngayHieuLuc.isAfter(oldQt.getTuNgay()) ? ngayHieuLuc.minusDays(1) : ngayHieuLuc);
                quaTrinhCongTacRepository.save(oldQt);
            });

        nv.setKhoaPhong(khoaMoi);
        nv.setViTriViecLam(viTriMoi);

        QuaTrinhCongTac qtMoi = new QuaTrinhCongTac();
        qtMoi.setNhanVien(nv);
        qtMoi.setKhoaPhong(khoaMoi);
        qtMoi.setViTriViecLam(viTriMoi);
        qtMoi.setTuNgay(ngayHieuLuc);
        qtMoi.setQuyetDinhNhanSu(qd);
        return quaTrinhCongTacRepository.save(qtMoi);
    }

    private void dangKyDongBoSuKienSauCommit(UUID suKienId, UUID actorTaiKhoanId) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                /**
                 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
                 * Mục đích: Kích hoạt đồng bộ sự kiện nhân sự sang SYS sau khi transaction HR đã commit thành công
                 */
                @Override
                public void afterCommit() {
                    quanTriTaiKhoanService.xuLySuKienTuDongTheoId(suKienId, actorTaiKhoanId);
                }
            });
        } else {
            quanTriTaiKhoanService.xuLySuKienTuDongTheoId(suKienId, actorTaiKhoanId);
        }
    }

    private HrPhanHoiDto.QuyetDinhNhanSuPhanHoi mapQuyetDinh(QuyetDinhNhanSu q) {
        return new HrPhanHoiDto.QuyetDinhNhanSuPhanHoi(
            q.getId(),
            q.getSoQuyetDinh(),
            q.getNhanVien().getId(),
            q.getNhanVien().getMaNhanVien(),
            q.getNhanVien().getHoTen(),
            q.getLoaiQuyetDinh(),
            q.getNgayHieuLuc(),
            q.getLyDo(),
            q.getKhoaMoi() != null ? q.getKhoaMoi().getId() : null,
            q.getKhoaMoi() != null ? q.getKhoaMoi().getTenKhoa() : null,
            q.getViTriMoi() != null ? q.getViTriMoi().getId() : null,
            q.getViTriMoi() != null ? q.getViTriMoi().getTenViTri() : null,
            q.getTrangThai(),
            q.getNguoiSoan().getId(),
            q.getNguoiSoan().getHoTen(),
            q.getNguoiDuyet() != null ? q.getNguoiDuyet().getHoTen() : null,
            q.getLyDoThuHoi(),
            q.isDaApDung(),
            q.getNgayTao()
        );
    }
}
