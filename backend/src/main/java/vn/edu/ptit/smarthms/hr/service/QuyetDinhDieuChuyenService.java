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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Người thực hiện: Trần Hoàng Nam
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
     * Người thực hiện: Trần Hoàng Nam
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
     * Người thực hiện: Trần Hoàng Nam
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

        if (yeuCau.ngayHieuLuc().isBefore(LocalDate.now(VN_ZONE))) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày hiệu lực quyết định không được ở quá khứ.");
        }
        kiemTraChuyenTrangThai(nv, yeuCau.loaiQuyetDinh());
        if (quyetDinhRepository.existsByNhanVienIdAndLoaiQuyetDinhAndTrangThaiIn(
                nv.getId(), yeuCau.loaiQuyetDinh(),
                List.of(QuyetDinhNhanSu.TrangThai.DU_THAO, QuyetDinhNhanSu.TrangThai.DA_DUYET))) {
            throw NgoaiLeHeThong.xungDot(
                "Nhân viên đã có quyết định cùng loại đang chờ duyệt hoặc chờ áp dụng, không soạn trùng.");
        }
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
            kiemTraKhoaDenDieuChuyen(nv, khoaMoi, viTriMoi);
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
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Sửa quyết định còn Dự thảo của chính người soạn, validate lại đầy đủ (UC-HR-14, BR-HR-07/08)
     */
    @Transactional
    public HrPhanHoiDto.QuyetDinhNhanSuPhanHoi suaQuyetDinhDuThao(UUID id, HrYeuCauDto.SoanQuyetDinhYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-14", "QuyetDinhNhanSu", id.toString());
        QuyetDinhNhanSu qd = quyetDinhRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy quyết định nhân sự."));
        kiemTraDuThaoCuaNguoiSoan(qd, user);
        String soQd = yeuCau.soQuyetDinh().trim().toUpperCase();
        if (quyetDinhRepository.existsBySoQuyetDinhAndIdNot(soQd, id)) {
            throw NgoaiLeHeThong.xungDot("Số quyết định '" + soQd + "' đã tồn tại.");
        }
        NhanVien nv = nhanVienRepository.findWithDetailsById(yeuCau.tblNhanVienId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        if (yeuCau.ngayHieuLuc().isBefore(LocalDate.now(VN_ZONE))) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày hiệu lực quyết định không được ở quá khứ.");
        }
        kiemTraChuyenTrangThai(nv, yeuCau.loaiQuyetDinh());
        if (quyetDinhRepository.existsByNhanVienIdAndLoaiQuyetDinhAndTrangThaiInAndIdNot(
                nv.getId(), yeuCau.loaiQuyetDinh(),
                List.of(QuyetDinhNhanSu.TrangThai.DU_THAO, QuyetDinhNhanSu.TrangThai.DA_DUYET), id)) {
            throw NgoaiLeHeThong.xungDot(
                "Nhân viên đã có quyết định cùng loại đang chờ duyệt hoặc chờ áp dụng, không soạn trùng.");
        }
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
            kiemTraKhoaDenDieuChuyen(nv, khoaMoi, viTriMoi);
        }
        String soQdCu = qd.getSoQuyetDinh();
        qd.setSoQuyetDinh(soQd);
        qd.setNhanVien(nv);
        qd.setLoaiQuyetDinh(yeuCau.loaiQuyetDinh());
        qd.setNgayHieuLuc(yeuCau.ngayHieuLuc());
        qd.setLyDo(yeuCau.lyDo().trim());
        qd.setKhoaMoi(khoaMoi);
        qd.setViTriMoi(viTriMoi);
        qd.setNguoiDuyet(null);
        qd.setLyDoThuHoi(null);
        qd = quyetDinhRepository.save(qd);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "QuyetDinhNhanSu", soQd,
            Map.of("soQuyetDinhCu", soQdCu, "trangThai", "DU_THAO"),
            Map.of("loai", qd.getLoaiQuyetDinh().name(), "nhanVien", nv.getMaNhanVien()));
        return mapQuyetDinh(qd);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xóa quyết định còn Dự thảo của chính người soạn (UC-HR-14, BR-HR-07)
     */
    @Transactional
    public void xoaQuyetDinhDuThao(UUID id) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-14", "QuyetDinhNhanSu", id.toString());
        QuyetDinhNhanSu qd = quyetDinhRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy quyết định nhân sự."));
        kiemTraDuThaoCuaNguoiSoan(qd, user);
        String soQd = qd.getSoQuyetDinh();
        quyetDinhRepository.delete(qd);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.XOA, "QuyetDinhNhanSu", soQd,
            Map.of("trangThai", "DU_THAO"), null);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Chặn sửa/xóa quyết định không còn Dự thảo hoặc không phải của người soạn (BR-HR-07)
     */
    private void kiemTraDuThaoCuaNguoiSoan(QuyetDinhNhanSu qd, HmsUserPrincipal user) {
        if (qd.getTrangThai() != QuyetDinhNhanSu.TrangThai.DU_THAO) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Chỉ sửa/xóa được quyết định đang ở trạng thái Dự thảo (BR-HR-07).");
        }
        if (!qd.getNguoiSoan().getId().equals(user.nhanVienId())) {
            throw NgoaiLeHeThong.khongCoQuyen("Chỉ người soạn mới được sửa/xóa dự thảo quyết định của mình.");
        }
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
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

        if (Boolean.TRUE.equals(yeuCau.traLai())) {
            // UC-HR-15: Trả lại kèm ý kiến để QLNS sửa tiếp; enum thiết kế không có trạng thái
            // trả lại nên giữ DU_THAO và lưu lý do trả lại vào lyDoThuHoi.
            if (yeuCau.lyDoThuHoi() == null || yeuCau.lyDoThuHoi().isBlank()) {
                throw NgoaiLeHeThong.loiNghiepVu("Phải nhập ý kiến khi trả lại quyết định nhân sự.");
            }
            qd.setLyDoThuHoi(yeuCau.lyDoThuHoi().trim());
            qd = quyetDinhRepository.save(qd);
            nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "QuyetDinhNhanSu", qd.getSoQuyetDinh(),
                Map.of("trangThai", "DU_THAO"), Map.of("trangThai", "DU_THAO", "traLai", qd.getLyDoThuHoi()));
            return mapQuyetDinh(qd);
        }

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

        kiemTraChuyenTrangThai(qd.getNhanVien(), qd.getLoaiQuyetDinh());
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
     * Người thực hiện: Trần Hoàng Nam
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
                && !qd.getNgayHieuLuc().isAfter(today)
                && chuyenTrangThaiHopLe(qd.getNhanVien(), qd.getLoaiQuyetDinh())) {
                apDungQuyetDinhDaDuyet(qd, null);
            }
        }
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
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
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi quyết định khen thưởng hoặc kỷ luật cho nhân viên (UC-HR-17)
     */
    @Transactional
    public HrPhanHoiDto.KhenThuongKyLuatPhanHoi ghiKhenThuongKyLuat(
        UUID nhanVienId, HrYeuCauDto.GhiKhenThuongKyLuatYeuCau yeuCau
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-17", "KhenThuongKyLuat", yeuCau.soQuyetDinh());
        NhanVien nv = nhanVienRepository.findById(nhanVienId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        if (khenThuongRepository.existsBySoQuyetDinh(yeuCau.soQuyetDinh().trim().toUpperCase())) {
            throw NgoaiLeHeThong.xungDot("Số quyết định khen thưởng/kỷ luật '" + yeuCau.soQuyetDinh().trim().toUpperCase() + "' đã tồn tại.");
        }

        KhenThuongKyLuat kt = new KhenThuongKyLuat();
        kt.setNhanVien(nv);
        kt.setLoai(yeuCau.loai());
        kt.setHinhThuc(yeuCau.hinhThuc().trim());
        kt.setSoQuyetDinh(yeuCau.soQuyetDinh().trim().toUpperCase());
        kt.setNgayQuyetDinh(yeuCau.ngayQuyetDinh());
        kt.setLyDo(yeuCau.lyDo().trim());
        kt.setFileScan(yeuCau.fileScan());
        kt.setTrangThai(KhenThuongKyLuat.TrangThai.CHO_DUYET);
        kt = khenThuongRepository.save(kt);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.THEM, "KhenThuongKyLuat", kt.getSoQuyetDinh(),
            null, Map.of("nhanVien", nv.getMaNhanVien(), "loai", kt.getLoai().name(), "trangThai", "CHO_DUYET"));
        return mapKhenThuongKyLuat(kt);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ban Giám đốc duyệt bốn mắt (V4) hoặc từ chối khen thưởng/kỷ luật đang Chờ duyệt, người duyệt đồng thời là người ký (UC-HR-17)
     */
    @Transactional
    public HrPhanHoiDto.KhenThuongKyLuatPhanHoi duyetKhenThuongKyLuat(
        UUID id, HrYeuCauDto.DuyetKhenThuongKyLuatYeuCau yeuCau
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-15", "KhenThuongKyLuat", id.toString());
        KhenThuongKyLuat kt = khenThuongRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy bản ghi khen thưởng/kỷ luật."));
        if (kt.getTrangThai() != KhenThuongKyLuat.TrangThai.CHO_DUYET) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Chỉ duyệt được khen thưởng/kỷ luật đang ở trạng thái Chờ duyệt; bản ghi này đã "
                    + (kt.getTrangThai() == KhenThuongKyLuat.TrangThai.DA_DUYET ? "được duyệt." : "bị từ chối."));
        }
        kiemTraQuyenService.kiemTraBonMat(kt.getNguoiTao(), "HR-15",
            "Người duyệt khen thưởng/kỷ luật phải khác người lập bản ghi (quy tắc bốn mắt V4).");
        NhanVien nguoiDuyet = nhanVienRepository.findById(user.nhanVienId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy thông tin người duyệt."));
        kt.setNguoiDuyet(nguoiDuyet);
        kt.setNgayDuyet(OffsetDateTime.now(VN_ZONE));
        if (Boolean.TRUE.equals(yeuCau.pheDuyet())) {
            kt.setTrangThai(KhenThuongKyLuat.TrangThai.DA_DUYET);
            kt.setNguoiKy(nguoiDuyet);
            kt.setLyDoTuChoi(null);
        } else {
            if (yeuCau.lyDoTuChoi() == null || yeuCau.lyDoTuChoi().isBlank()) {
                throw NgoaiLeHeThong.loiNghiepVu("Phải nhập lý do khi từ chối khen thưởng/kỷ luật.");
            }
            kt.setTrangThai(KhenThuongKyLuat.TrangThai.TU_CHOI);
            kt.setLyDoTuChoi(yeuCau.lyDoTuChoi().trim());
        }
        kt = khenThuongRepository.save(kt);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "KhenThuongKyLuat", kt.getSoQuyetDinh(),
            Map.of("trangThai", "CHO_DUYET"), Map.of("trangThai", kt.getTrangThai().name()));
        return mapKhenThuongKyLuat(kt);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ánh xạ bản ghi khen thưởng/kỷ luật sang DTO phản hồi kèm trạng thái duyệt (UC-HR-17)
     */
    private HrPhanHoiDto.KhenThuongKyLuatPhanHoi mapKhenThuongKyLuat(KhenThuongKyLuat kt) {
        return new HrPhanHoiDto.KhenThuongKyLuatPhanHoi(
            kt.getId(), kt.getLoai(), kt.getHinhThuc(), kt.getSoQuyetDinh(), kt.getNgayQuyetDinh(),
            kt.getLyDo(), kt.getNguoiKy() != null ? kt.getNguoiKy().getHoTen() : null, kt.getFileScan(),
            kt.getTrangThai(), kt.getNguoiDuyet() != null ? kt.getNguoiDuyet().getHoTen() : null,
            kt.getNgayDuyet(), kt.getLyDoTuChoi()
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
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
        kiemTraKhoaDenDieuChuyen(nv, khoaMoi, viTriMoi);
        if (yeuCau.ngayHieuLuc().isAfter(LocalDate.now(VN_ZONE))) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Điều chuyển hiệu lực tương lai phải soạn quyết định DIEU_CHUYEN chờ Ban Giám đốc duyệt (UC-HR-14/15), không áp dụng trực tiếp trước ngày hiệu lực.");
        }
        if (yeuCau.ngayHieuLuc().isBefore(LocalDate.now(VN_ZONE))) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày hiệu lực điều chuyển không được ở quá khứ.");
        }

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
     * Người thực hiện: Trần Hoàng Nam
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
                && g.getNhanVien().getTrangThai() != NhanVien.TrangThai.DA_NGHI_VIEC
                && (g.getNgayHetHan() == null || !g.getNgayHetHan().isBefore(today)))
            .map(g -> g.getNhanVien().getId())
            .distinct()
            .count();
        long sapHetHan90 = giayPhepRepository.timHetHanTruoc(today, today.plusDays(90), null, PageRequest.of(0, 1))
            .getTotalElements();

        Map<String, Long> byKhoa = new LinkedHashMap<>();
        Map<String, Long> byViTri = new LinkedHashMap<>();
        for (NhanVien n : all) {
            if (n.getTrangThai() != NhanVien.TrangThai.DA_NGHI_VIEC) {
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
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xuất báo cáo nhân lực dạng CSV UTF-8 theo khoa và vị trí (UC-HR-19)
     */
    @Transactional
    public byte[] xuatBaoCaoNhanLucCsv() {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-19", "BaoCaoNhanLuc", "EXPORT");
        StringBuilder sb = new StringBuilder("\uFEFF");
        List<String[]> cacDong = dongBaoCaoNhanLuc();
        for (int i = 0; i < cacDong.size(); i++) {
            String[] dong = cacDong.get(i);
            if (i == 0) {
                sb.append(dong[0]).append(',').append(dong[1]).append(',').append(dong[2]).append('\n');
            } else {
                sb.append(escapeCsv(dong[0])).append(",\"").append(escapeCsv(dong[1])).append("\",").append(dong[2]).append('\n');
            }
        }
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.XUAT, "BaoCaoNhanLuc", "CSV", null, null);
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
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


    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xuất báo cáo nhân lực dạng tệp XLSX thật (OOXML) cùng số liệu với bản CSV (UC-HR-19)
     */
    @Transactional
    public byte[] xuatBaoCaoNhanLucXlsx() {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-19", "BaoCaoNhanLuc", "EXPORT");
        byte[] xlsx = taoXlsx(dongBaoCaoNhanLuc());
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.XUAT, "BaoCaoNhanLuc", "XLSX", null, null);
        return xlsx;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Dựng các dòng báo cáo nhân lực dùng chung cho xuất CSV và XLSX (UC-HR-19)
     */
    private List<String[]> dongBaoCaoNhanLuc() {
        HrPhanHoiDto.BaoCaoNhanLucPhanHoi bc = baoCaoNhanLuc();
        List<String[]> dong = new java.util.ArrayList<>();
        dong.add(new String[]{"Nhóm", "Tên", "Số lượng"});
        dong.add(new String[]{"Tổng hợp", "Tổng nhân viên", String.valueOf(bc.tongNhanVien())});
        dong.add(new String[]{"Tổng hợp", "Đang làm việc", String.valueOf(bc.dangLamViec())});
        dong.add(new String[]{"Tổng hợp", "Tạm đình chỉ", String.valueOf(bc.tamDinhChi())});
        dong.add(new String[]{"Tổng hợp", "Đã nghỉ việc", String.valueOf(bc.daNghiViec())});
        dong.add(new String[]{"Tổng hợp", "Chờ nhận việc", String.valueOf(bc.choNhanViec())});
        dong.add(new String[]{"Tổng hợp", "Có giấy phép hợp lệ", String.valueOf(bc.soCoGiayPhepHopLe())});
        dong.add(new String[]{"Tổng hợp", "Giấy phép sắp hết hạn 90 ngày", String.valueOf(bc.soSapHetHan90Ngay())});
        for (var k : bc.theoKhoa()) {
            dong.add(new String[]{"Khoa phòng", k.ten(), String.valueOf(k.soLuong())});
        }
        for (var v : bc.theoViTri()) {
            dong.add(new String[]{"Vị trí", v.ten(), String.valueOf(v.soLuong())});
        }
        return dong;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Sinh tệp XLSX tối thiểu chuẩn OOXML bằng java.util.zip, không thêm thư viện ngoài (UC-HR-19)
     */
    private byte[] taoXlsx(List<String[]> dong) {
        StringBuilder sheet = new StringBuilder();
        sheet.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sheet.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        sheet.append("<sheetData>");
        for (int r = 0; r < dong.size(); r++) {
            sheet.append("<row r=\"").append(r + 1).append("\">");
            String[] cot = dong.get(r);
            for (int c = 0; c < cot.length; c++) {
                String o = String.valueOf((char) ('A' + c)) + (r + 1);
                if (c == 2 && r > 0) {
                    sheet.append("<c r=\"").append(o).append("\"><v>").append(cot[c]).append("</v></c>");
                } else {
                    sheet.append("<c r=\"").append(o).append("\" t=\"inlineStr\"><is><t>")
                        .append(escapeXml(cot[c])).append("</t></is></c>");
                }
            }
            sheet.append("</row>");
        }
        sheet.append("</sheetData></worksheet>");
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ZipOutputStream zip = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
                ghiZip(zip, "[Content_Types].xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                        + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                        + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                        + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                        + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                        + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                        + "</Types>");
                ghiZip(zip, "_rels/.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                        + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                        + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                        + "</Relationships>");
                ghiZip(zip, "xl/workbook.xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                        + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\""
                        + " xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                        + "<sheets><sheet name=\"Bao cao nhan luc\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>");
                ghiZip(zip, "xl/_rels/workbook.xml.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                        + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                        + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                        + "</Relationships>");
                ghiZip(zip, "xl/worksheets/sheet1.xml", sheet.toString());
            }
            return baos.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Không tạo được tệp XLSX báo cáo nhân lực.", e);
        }
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi một phần XML vào gói ZIP của tệp XLSX (UC-HR-19)
     */
    private void ghiZip(ZipOutputStream zip, String ten, String noiDung) throws IOException {
        zip.putNextEntry(new ZipEntry(ten));
        zip.write(noiDung.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Escape ký tự đặc biệt XML và khử ký tự mở đầu công thức trong ô XLSX (UC-HR-19)
     */
    private String escapeXml(String value) {
        String v = value == null ? "" : value;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&apos;");
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm tra loại quyết định có hợp lệ với trạng thái hiện tại của nhân viên (BR-HR-08)
     */
    private boolean chuyenTrangThaiHopLe(NhanVien nv, QuyetDinhNhanSu.LoaiQuyetDinh loai) {
        return switch (loai) {
            case TIEP_NHAN -> nv.getTrangThai() == NhanVien.TrangThai.CHO_NHAN_VIEC;
            case DINH_CHI -> nv.getTrangThai() == NhanVien.TrangThai.DANG_LAM_VIEC;
            case CHO_TRO_LAI -> nv.getTrangThai() == NhanVien.TrangThai.TAM_DINH_CHI;
            case NGHI_VIEC -> nv.getTrangThai() != NhanVien.TrangThai.DA_NGHI_VIEC;
            case DIEU_CHUYEN -> nv.getTrangThai() == NhanVien.TrangThai.DANG_LAM_VIEC;
        };
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Chặn quyết định không hợp lệ với trạng thái nhân viên, đã nghỉ việc là trạng thái cuối
     */
    private void kiemTraChuyenTrangThai(NhanVien nv, QuyetDinhNhanSu.LoaiQuyetDinh loai) {
        if (!chuyenTrangThaiHopLe(nv, loai)) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Không thể lập/duyệt quyết định " + loai + " cho nhân viên đang ở trạng thái "
                    + nv.getTrangThai() + " (BR-HR-08).");
        }
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm tra khoa/vị trí đích điều chuyển còn hoạt động và khác khoa hiện tại
     */
    private void kiemTraKhoaDenDieuChuyen(NhanVien nv, KhoaPhong khoaMoi, ViTriViecLam viTriMoi) {
        if (!khoaMoi.isDangHoatDong()) {
            throw NgoaiLeHeThong.loiNghiepVu("Khoa phòng đích đang ngừng hoạt động.");
        }
        if (!viTriMoi.isDangDung()) {
            throw NgoaiLeHeThong.loiNghiepVu("Vị trí việc làm đích đã ngừng sử dụng.");
        }
        if (nv.getKhoaPhong() != null && nv.getKhoaPhong().getId().equals(khoaMoi.getId())
            && nv.getViTriViecLam() != null && nv.getViTriViecLam().getId().equals(viTriMoi.getId())) {
            throw NgoaiLeHeThong.loiNghiepVu("Nhân viên đã thuộc khoa phòng và vị trí việc làm đích, không cần điều chuyển.");
        }
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Escape ô CSV và khử ký tự mở đầu công thức khi mở bằng Excel
     */
    private String escapeCsv(String value) {
        String v = value == null ? "" : value;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return v.replace("\"", "\"\"");
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Đóng quá trình công tác cũ và mở quá trình mới khi điều chuyển khoa/vị trí
     */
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

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Đăng ký đồng bộ sự kiện nhân sự sang SYS sau khi transaction HR commit
     */
    private void dangKyDongBoSuKienSauCommit(UUID suKienId, UUID actorTaiKhoanId) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                /**
                 * Người thực hiện: Trần Hoàng Nam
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

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ánh xạ quyết định nhân sự sang DTO phản hồi
     */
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
