package vn.edu.ptit.smarthms.hr.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.api.TrangPhanHoi;
import vn.edu.ptit.smarthms.common.audit.NhatKyHoatDongService;
import vn.edu.ptit.smarthms.common.domain.ThongBao;
import vn.edu.ptit.smarthms.common.repository.ThongBaoRepository;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.hr.api.dto.HrPhanHoiDto;
import vn.edu.ptit.smarthms.hr.api.dto.HrYeuCauDto;
import vn.edu.ptit.smarthms.hr.domain.DaoTaoLienTuc;
import vn.edu.ptit.smarthms.hr.domain.GiayPhepHanhNghe;
import vn.edu.ptit.smarthms.hr.domain.HopDongLaoDong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.repository.DaoTaoLienTucRepository;
import vn.edu.ptit.smarthms.hr.repository.GiayPhepHanhNgheRepository;
import vn.edu.ptit.smarthms.hr.repository.HopDongLaoDongRepository;
import vn.edu.ptit.smarthms.hr.repository.NhanVienRepository;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.repository.ThamSoRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Dịch vụ quản lý hợp đồng lao động, giấy phép hành nghề (TU_CHOI, mốc 90/30/7 ngày) và đào tạo CME (UC-HR-06, 10..13)
 */
@Service
public class GiayPhepDaoTaoService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final NhanVienRepository nhanVienRepository;
    private final HopDongLaoDongRepository hopDongRepository;
    private final GiayPhepHanhNgheRepository giayPhepRepository;
    private final DaoTaoLienTucRepository daoTaoRepository;
    private final ThamSoRepository thamSoRepository;
    private final ThongBaoRepository thongBaoRepository;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;

    public GiayPhepDaoTaoService(
        NhanVienRepository nhanVienRepository,
        HopDongLaoDongRepository hopDongRepository,
        GiayPhepHanhNgheRepository giayPhepRepository,
        DaoTaoLienTucRepository daoTaoRepository,
        ThamSoRepository thamSoRepository,
        ThongBaoRepository thongBaoRepository,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService
    ) {
        this.nhanVienRepository = nhanVienRepository;
        this.hopDongRepository = hopDongRepository;
        this.giayPhepRepository = giayPhepRepository;
        this.daoTaoRepository = daoTaoRepository;
        this.thamSoRepository = thamSoRepository;
        this.thongBaoRepository = thongBaoRepository;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Lưu hoặc gia hạn hợp đồng lao động cho nhân viên (UC-HR-06)
     */
    @Transactional
    public HrPhanHoiDto.HopDongPhanHoi luuHopDong(UUID nhanVienId, HrYeuCauDto.LuuHopDongYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-06", "HopDongLaoDong", yeuCau.soHopDong());
        NhanVien nv = nhanVienRepository.findWithDetailsByIdForUpdate(nhanVienId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        String soHd = yeuCau.soHopDong().trim().toUpperCase();
        if (hopDongRepository.existsBySoHopDong(soHd)) {
            throw NgoaiLeHeThong.xungDot("Số hợp đồng '" + soHd + "' đã tồn tại.");
        }
        if (yeuCau.denNgay() != null && !yeuCau.denNgay().isAfter(yeuCau.tuNgay())) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày kết thúc hợp đồng phải sau ngày bắt đầu hiệu lực.");
        }
        // Hợp đồng không xác định thời hạn: chặn mốc kiểm tra ở 9999-12-31 vì LocalDate.MAX tràn kiểu date của PostgreSQL
        LocalDate denNgayKiemTra = yeuCau.denNgay() != null ? yeuCau.denNgay() : LocalDate.of(9999, 12, 31);
        boolean chongHopDong = hopDongRepository
            .existsByNhanVienIdAndTrangThaiAndTuNgayLessThanEqualAndDenNgayGreaterThanEqual(
                nhanVienId, HopDongLaoDong.TrangThai.HIEU_LUC, denNgayKiemTra, yeuCau.tuNgay())
            || hopDongRepository.existsByNhanVienIdAndTrangThaiAndTuNgayLessThanEqualAndDenNgayIsNull(
                nhanVienId, HopDongLaoDong.TrangThai.HIEU_LUC, denNgayKiemTra);
        if (chongHopDong) {
            throw NgoaiLeHeThong.xungDot(
                "Nhân viên đã có hợp đồng đang hiệu lực chồng thời gian với hợp đồng mới (BR-HR-16). Hãy chấm dứt hoặc gia hạn hợp đồng hiện tại.");
        }
        List<HopDongLaoDong> hopDongCuaNhanVien = hopDongRepository.findByNhanVienIdOrderByTuNgayDesc(nhanVienId);
        HopDongLaoDong hopDongGoc = null;
        if (yeuCau.hopDongGocId() != null) {
            hopDongGoc = hopDongCuaNhanVien.stream().filter(h -> h.getId().equals(yeuCau.hopDongGocId()))
                .findFirst().orElseThrow(() -> NgoaiLeHeThong.loiNghiepVu(
                    "Hợp đồng gia hạn phải thuộc cùng nhân viên và nằm trong hồ sơ hợp đồng của nhân viên."));
            if (hopDongGoc.getTrangThai() != HopDongLaoDong.TrangThai.HIEU_LUC
                || hopDongGoc.getDenNgay() == null
                || !yeuCau.tuNgay().isAfter(hopDongGoc.getDenNgay())) {
                throw NgoaiLeHeThong.loiNghiepVu("Chỉ được gia hạn hợp đồng còn hiệu lực; ngày bắt đầu gia hạn không được trước ngày kết thúc hợp đồng gốc.");
            }
        }
        for (HopDongLaoDong hienTai : hopDongCuaNhanVien) {
            if (hienTai.getTrangThai() != HopDongLaoDong.TrangThai.HIEU_LUC
                || (hopDongGoc != null && hienTai.getId().equals(hopDongGoc.getId()))) continue;
            boolean overlap = (hienTai.getDenNgay() == null || !hienTai.getDenNgay().isBefore(yeuCau.tuNgay()))
                && (yeuCau.denNgay() == null || !yeuCau.denNgay().isBefore(hienTai.getTuNgay()));
            if (overlap) throw NgoaiLeHeThong.xungDot("Thời hạn hợp đồng bị chồng lấn với hợp đồng còn hiệu lực khác.");
        }

        HopDongLaoDong hd = new HopDongLaoDong();
        hd.setSoHopDong(soHd);
        hd.setNhanVien(nv);
        hd.setLoaiHopDong(yeuCau.loaiHopDong());
        hd.setNgayKy(yeuCau.ngayKy());
        hd.setTuNgay(yeuCau.tuNgay());
        hd.setDenNgay(yeuCau.denNgay());
        hd.setTrangThai(HopDongLaoDong.TrangThai.HIEU_LUC);
        hd.setFileScan(yeuCau.fileScan());
        hd.setHopDongGoc(hopDongGoc);
        hd = hopDongRepository.save(hd);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.THEM, "HopDongLaoDong", soHd,
            null, Map.of("nhanVien", nv.getMaNhanVien(), "loai", hd.getLoaiHopDong().name()));
        return mapHopDong(hd);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Chấm dứt hợp đồng lao động kèm lý do bắt buộc (UC-HR-06)
     */
    @Transactional
    public HrPhanHoiDto.HopDongPhanHoi chamDutHopDong(UUID hopDongId, HrYeuCauDto.ChamDutHopDongYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-06", "HopDongLaoDong", hopDongId.toString());
        HopDongLaoDong hd = hopDongRepository.findById(hopDongId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hợp đồng lao động."));
        if (hd.getTrangThai() == HopDongLaoDong.TrangThai.CHAM_DUT) {
            throw NgoaiLeHeThong.loiNghiepVu("Hợp đồng này đã được chấm dứt trước đó.");
        }
        hd.setTrangThai(HopDongLaoDong.TrangThai.CHAM_DUT);
        hd.setLyDoChamDut(yeuCau.lyDoChamDut().trim());
        hd = hopDongRepository.save(hd);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "HopDongLaoDong", hd.getSoHopDong(),
            Map.of("trangThai", "HIEU_LUC"), Map.of("trangThai", "CHAM_DUT", "lyDo", hd.getLyDoChamDut()));
        return mapHopDong(hd);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi nhận giấy phép hành nghề mới với trạng thái khởi tạo CHO_XAC_MINH (UC-HR-10, BR-HR-04)
     */
    @Transactional
    public HrPhanHoiDto.GiayPhepPhanHoi ghiGiayPhep(UUID nhanVienId, HrYeuCauDto.GhiGiayPhepYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-10", "GiayPhepHanhNghe", yeuCau.soGiayPhep());
        NhanVien nv = nhanVienRepository.findWithDetailsById(nhanVienId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        if (yeuCau.ngayCap().isAfter(LocalDate.now(VN_ZONE))) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày cấp giấy phép hành nghề không được ở tương lai.");
        }
        String soGp = yeuCau.soGiayPhep().trim().toUpperCase();
        if (giayPhepRepository.existsBySoGiayPhep(soGp)) {
            throw NgoaiLeHeThong.xungDot("Số giấy phép hành nghề '" + soGp + "' đã tồn tại.");
        }
        if (yeuCau.ngayHetHan() != null && !yeuCau.ngayHetHan().isAfter(yeuCau.ngayCap())) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày hết hạn phải sau ngày cấp giấy phép.");
        }

        GiayPhepHanhNghe gp = new GiayPhepHanhNghe();
        gp.setSoGiayPhep(soGp);
        gp.setNhanVien(nv);
        gp.setPhamViHanhNghe(yeuCau.phamViHanhNghe().trim());
        gp.setNoiCap(yeuCau.noiCap() != null ? yeuCau.noiCap().trim() : null);
        gp.setNgayCap(yeuCau.ngayCap());
        gp.setNgayHetHan(yeuCau.ngayHetHan());
        gp.setTrangThaiXacMinh(GiayPhepHanhNghe.TrangThaiXacMinh.CHO_XAC_MINH);
        gp.setFileScan(yeuCau.fileScan());
        gp = giayPhepRepository.save(gp);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.THEM, "GiayPhepHanhNghe", soGp,
            null, Map.of("nhanVien", nv.getMaNhanVien(), "trangThai", "CHO_XAC_MINH"));
        return mapGiayPhep(gp, LocalDate.now(VN_ZONE), List.of(7, 30, 90));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xác minh (DA_XAC_MINH), từ chối (TU_CHOI - DEV-001) hoặc thu hồi (THU_HOI) giấy phép hành nghề (UC-HR-11)
     */
    @Transactional
    public HrPhanHoiDto.GiayPhepPhanHoi xacMinhGiayPhep(UUID id, HrYeuCauDto.XacMinhGiayPhepYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-11", "GiayPhepHanhNghe", id.toString());
        GiayPhepHanhNghe gp = giayPhepRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy giấy phép hành nghề."));

        GiayPhepHanhNghe.TrangThaiXacMinh trangThaiCu = gp.getTrangThaiXacMinh();
        GiayPhepHanhNghe.TrangThaiXacMinh trangThaiMoi = yeuCau.trangThaiXacMinh();

        boolean chuyenHopLe = switch (trangThaiCu) {
            case CHO_XAC_MINH -> trangThaiMoi == GiayPhepHanhNghe.TrangThaiXacMinh.DA_XAC_MINH
                || trangThaiMoi == GiayPhepHanhNghe.TrangThaiXacMinh.TU_CHOI;
            case DA_XAC_MINH -> trangThaiMoi == GiayPhepHanhNghe.TrangThaiXacMinh.THU_HOI;
            case TU_CHOI, THU_HOI -> false;
        };
        if (!chuyenHopLe) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Không thể chuyển giấy phép từ " + trangThaiCu + " sang " + trangThaiMoi
                    + ". Chỉ xác minh/từ chối giấy phép đang chờ, và thu hồi giấy phép đã xác minh (UC-HR-11).");
        }
        if (trangThaiMoi == GiayPhepHanhNghe.TrangThaiXacMinh.DA_XAC_MINH
            && gp.getNgayHetHan() != null && gp.getNgayHetHan().isBefore(LocalDate.now(VN_ZONE))) {
            throw NgoaiLeHeThong.loiNghiepVu("Giấy phép đã hết hạn, không thể xác minh hiệu lực hành nghề.");
        }
        if ((trangThaiMoi == GiayPhepHanhNghe.TrangThaiXacMinh.TU_CHOI
            || trangThaiMoi == GiayPhepHanhNghe.TrangThaiXacMinh.THU_HOI)
            && (yeuCau.lyDo() == null || yeuCau.lyDo().isBlank())) {
            throw NgoaiLeHeThong.loiNghiepVu("Phải nhập lý do khi từ chối hoặc thu hồi giấy phép hành nghề.");
        }

        gp.setTrangThaiXacMinh(trangThaiMoi);
        gp.setLyDoThuHoi(trangThaiMoi == GiayPhepHanhNghe.TrangThaiXacMinh.DA_XAC_MINH
            ? null
            : yeuCau.lyDo().trim());
        gp = giayPhepRepository.save(gp);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.SUA, "GiayPhepHanhNghe", gp.getSoGiayPhep(),
            Map.of("trangThai", trangThaiCu.name()),
            Map.of("trangThai", trangThaiMoi.name(), "lyDo", gp.getLyDoThuHoi() != null ? gp.getLyDoThuHoi() : ""));
        return mapGiayPhep(gp, LocalDate.now(VN_ZONE), List.of(7, 30, 90));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Liệt kê giấy phép theo trạng thái cho phạm vi toàn viện; Trưởng khoa chỉ xem sắp hết hạn trong khoa (UC-HR-11, 12)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<HrPhanHoiDto.GiayPhepPhanHoi> danhSachTatCaGiayPhep(
        GiayPhepHanhNghe.TrangThaiXacMinh trangThai, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        String maQuyen = user.coQuyen("HR-11") ? "HR-11" : "HR-12";
        kiemTraQuyenService.yeuCauQuyen(maQuyen, "GiayPhepHanhNghe", null);
        LocalDate today = LocalDate.now(VN_ZONE);
        List<Integer> moc = docMocCanhBao();
        PageRequest pageable = PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50));
        if (!user.coPhamViToanVien(maQuyen)) {
            // UC-HR-12: Trưởng khoa chỉ xem giấy phép đã xác minh sắp hết hạn trong khoa của mình,
            // không xem mọi trạng thái qua API phụ trợ của tab xác minh HR-11.
            if (user.khoaPhongId() == null) {
                throw NgoaiLeHeThong.khongCoQuyen(
                    "Không xác định được khoa phụ trách để giới hạn phạm vi xem giấy phép sắp hết hạn.");
            }
            if (trangThai != null && trangThai != GiayPhepHanhNghe.TrangThaiXacMinh.DA_XAC_MINH) {
                return TrangPhanHoi.tuPage(Page.empty(pageable));
            }
            int maxMoc = moc.stream().mapToInt(Integer::intValue).max().orElse(90);
            Page<GiayPhepHanhNghe> page = giayPhepRepository.timHetHanTruoc(
                today, today.plusDays(maxMoc), user.khoaPhongId(), pageable
            );
            return TrangPhanHoi.tuPage(page.map(g -> mapGiayPhep(g, today, moc)));
        }
        Page<GiayPhepHanhNghe> page = giayPhepRepository.timTheoTrangThai(trangThai, null, pageable);
        return TrangPhanHoi.tuPage(page.map(g -> mapGiayPhep(g, today, moc)));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Xem danh sách giấy phép hành nghề sắp hết hạn theo các mốc cấu hình 90, 30, 7 ngày (UC-HR-12, BR-HR-05, DEV-003)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<HrPhanHoiDto.GiayPhepPhanHoi> giayPhepSapHetHan(
        Integer mocNgay, boolean chiSapHetHan, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-12", "GiayPhepHanhNghe", null);
        List<Integer> mocList = docMocCanhBao();
        int maxMoc = mocList.stream().mapToInt(Integer::intValue).max().orElse(90);
        if (mocNgay != null && !mocList.contains(mocNgay)) {
            throw NgoaiLeHeThong.loiNghiepVu(
                "Mốc cảnh báo phải thuộc cấu hình hệ thống " + mocList + " ngày (BR-HR-05).");
        }
        int effectiveMoc = mocNgay != null ? mocNgay : maxMoc;

        LocalDate today = LocalDate.now(VN_ZONE);
        LocalDate denNgay = today.plusDays(effectiveMoc);
        LocalDate tuNgay = chiSapHetHan ? today : null;
        UUID filterKhoa = user.coPhamViToanVien("HR-12") ? null : user.khoaPhongId();

        Page<GiayPhepHanhNghe> page = giayPhepRepository.timHetHanTruoc(
            tuNgay, denNgay, filterKhoa, PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50))
        );
        return TrangPhanHoi.tuPage(page.map(g -> mapGiayPhep(g, today, mocList)));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Lập lịch hằng ngày 06:00 Asia/Ho_Chi_Minh sinh thông báo giấy phép/hợp đồng sắp hết hạn (BUG-HR-20)
     */
    @Scheduled(cron = "0 0 6 * * *", zone = "Asia/Ho_Chi_Minh")
    @Transactional
    public void thongBaoHetHanHangNgay() {
        sinhThongBaoHetHan(LocalDate.now(VN_ZONE));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Sinh ThongBao cho giấy phép DA_XAC_MINH và hợp đồng HIEU_LUC sắp hết hạn trong mốc cấu hình, chống trùng theo đối tượng + người nhận + mốc; người nhận là chính nhân viên vì entity ThongBao chỉ gắn giấy phép/cảnh báo và nguoiNhan (hợp đồng ghi loại HOP_DONG, không gắn giấy phép, nội dung chứa số hợp đồng) (BUG-HR-20)
     */
    @Transactional
    public int sinhThongBaoHetHan(LocalDate ngayChay) {
        if (ngayChay == null) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày chạy sinh thông báo hết hạn không được để trống.");
        }
        List<Integer> mocList = docMocCanhBao();
        int maxMoc = mocList.stream().mapToInt(Integer::intValue).max().orElse(90);
        LocalDate denNgay = ngayChay.plusDays(maxMoc);
        OffsetDateTime thoiGianGui = OffsetDateTime.now(VN_ZONE);
        int soTaoMoi = 0;

        for (GiayPhepHanhNghe gp : giayPhepRepository
                .findByTrangThaiXacMinhAndNgayHetHanBetweenOrderByNgayHetHanAsc(
                    GiayPhepHanhNghe.TrangThaiXacMinh.DA_XAC_MINH, ngayChay, denNgay)) {
            long conLai = ChronoUnit.DAYS.between(ngayChay, gp.getNgayHetHan());
            Integer moc = mocApDung(conLai, mocList);
            if (moc == null || thongBaoRepository
                    .existsByGiayPhepHanhNgheIdAndNguoiNhanIdAndMocNgayAndLoaiThongBao(
                        gp.getId(), gp.getNhanVien().getId(), moc, "GIAY_PHEP")) {
                continue;
            }
            ThongBao tb = new ThongBao();
            tb.setGiayPhepHanhNghe(gp);
            tb.setMocNgay(moc);
            tb.setNguoiNhan(gp.getNhanVien());
            tb.setThoiGianGui(thoiGianGui);
            tb.setDaDoc(false);
            tb.setLoaiThongBao("GIAY_PHEP");
            tb.setNoiDung("Giấy phép hành nghề " + gp.getSoGiayPhep() + " của "
                + gp.getNhanVien().getHoTen() + " (" + gp.getNhanVien().getMaNhanVien()
                + ") sắp hết hạn ngày " + gp.getNgayHetHan() + " (mốc cảnh báo " + moc + " ngày).");
            thongBaoRepository.save(tb);
            soTaoMoi++;
        }

        for (HopDongLaoDong hd : hopDongRepository
                .findByTrangThaiAndDenNgayBetweenOrderByDenNgayAsc(
                    HopDongLaoDong.TrangThai.HIEU_LUC, ngayChay, denNgay)) {
            long conLai = ChronoUnit.DAYS.between(ngayChay, hd.getDenNgay());
            Integer moc = mocApDung(conLai, mocList);
            if (moc == null) {
                continue;
            }
            // Entity ThongBao không có cột hợp đồng: đối tượng xác định bằng nội dung cố định
            // (số hợp đồng + ngày hết hạn + mốc), không chứa số ngày còn lại để chống trùng ổn định.
            String noiDung = "Hợp đồng lao động " + hd.getSoHopDong() + " của "
                + hd.getNhanVien().getHoTen() + " (" + hd.getNhanVien().getMaNhanVien()
                + ") sắp hết hạn ngày " + hd.getDenNgay() + " (mốc cảnh báo " + moc + " ngày).";
            if (thongBaoRepository.existsByLoaiThongBaoAndNguoiNhanIdAndMocNgayAndNoiDung(
                    "HOP_DONG", hd.getNhanVien().getId(), moc, noiDung)) {
                continue;
            }
            ThongBao tb = new ThongBao();
            tb.setMocNgay(moc);
            tb.setNguoiNhan(hd.getNhanVien());
            tb.setThoiGianGui(thoiGianGui);
            tb.setDaDoc(false);
            tb.setLoaiThongBao("HOP_DONG");
            tb.setNoiDung(noiDung);
            thongBaoRepository.save(tb);
            soTaoMoi++;
        }
        return soTaoMoi;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Chọn mốc cảnh báo nhỏ nhất còn bao phủ số ngày còn lại, trả null khi ngoài mọi mốc cấu hình (BUG-HR-20)
     */
    private Integer mocApDung(long soNgayConLai, List<Integer> mocSorted) {
        if (soNgayConLai < 0) {
            return null;
        }
        for (int moc : mocSorted) {
            if (soNgayConLai <= moc) {
                return moc;
            }
        }
        return null;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi nhận khóa đào tạo liên tục và chứng chỉ CME của nhân viên (UC-HR-13)
     */
    @Transactional
    public HrPhanHoiDto.DaoTaoPhanHoi ghiDaoTao(UUID nhanVienId, HrYeuCauDto.GhiDaoTaoYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-13", "DaoTaoLienTuc", nhanVienId.toString());
        NhanVien nv = nhanVienRepository.findById(nhanVienId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
        if (yeuCau.denNgay() != null && yeuCau.denNgay().isBefore(yeuCau.tuNgay())) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày kết thúc khóa học không được nhỏ hơn ngày bắt đầu.");
        }

        DaoTaoLienTuc dt = taoDaoTao(nv, yeuCau.tenKhoaHoc(), yeuCau.donViToChuc(), yeuCau.tuNgay(),
            yeuCau.denNgay(), yeuCau.soTiet(), yeuCau.soChungChi(), yeuCau.fileScan());

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.THEM, "DaoTaoLienTuc", nv.getMaNhanVien(),
            null, Map.of("tenKhoaHoc", dt.getTenKhoaHoc(), "soTiet", dt.getSoTiet()));
        return mapDaoTao(dt);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi CME theo lớp cho nhiều nhân viên trong một transaction, validate từng học viên (tồn tại, không trùng) trước khi ghi, một người lỗi thì rollback toàn bộ (UC-HR-13, BUG-HR-21)
     */
    @Transactional
    public HrPhanHoiDto.DaoTaoTheoLopPhanHoi ghiDaoTaoTheoLop(HrYeuCauDto.GhiDaoTaoTheoLopYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("HR-13", "DaoTaoLienTuc", yeuCau.tenKhoaHoc());
        if (yeuCau.denNgay() != null && yeuCau.denNgay().isBefore(yeuCau.tuNgay())) {
            throw NgoaiLeHeThong.loiNghiepVu("Ngày kết thúc khóa học không được nhỏ hơn ngày bắt đầu.");
        }
        Set<UUID> daThay = new HashSet<>();
        List<NhanVien> hocVien = new ArrayList<>();
        for (HrYeuCauDto.HocVienCmeYeuCau hv : yeuCau.danhSachHocVien()) {
            if (!daThay.add(hv.nhanVienId())) {
                throw NgoaiLeHeThong.loiNghiepVu(
                    "Danh sách lớp CME bị trùng nhân viên " + hv.nhanVienId() + ", không ghi bản ghi nào.");
            }
            hocVien.add(nhanVienRepository.findById(hv.nhanVienId())
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay(
                    "Không tìm thấy hồ sơ nhân viên " + hv.nhanVienId() + " trong danh sách lớp CME, không ghi bản ghi nào.")));
        }

        List<HrPhanHoiDto.DaoTaoHocVienPhanHoi> ketQua = new ArrayList<>();
        for (int i = 0; i < hocVien.size(); i++) {
            NhanVien nv = hocVien.get(i);
            DaoTaoLienTuc dt = taoDaoTao(nv, yeuCau.tenKhoaHoc(), yeuCau.donViToChuc(), yeuCau.tuNgay(),
                yeuCau.denNgay(), yeuCau.soTiet(), yeuCau.danhSachHocVien().get(i).soChungChi(), yeuCau.fileScan());
            ketQua.add(new HrPhanHoiDto.DaoTaoHocVienPhanHoi(
                dt.getId(), nv.getId(), nv.getMaNhanVien(), nv.getHoTen(), dt.getSoTiet(), dt.getSoChungChi()));
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "HR", NhatKy.ThaoTac.THEM, "DaoTaoLienTuc",
            yeuCau.tenKhoaHoc().trim(), null,
            Map.of("soHocVien", ketQua.size(), "soTiet", yeuCau.soTiet()));
        return new HrPhanHoiDto.DaoTaoTheoLopPhanHoi(yeuCau.tenKhoaHoc().trim(), ketQua.size(), ketQua);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tạo và lưu một bản ghi đào tạo liên tục CME dùng chung cho ghi đơn lẻ và ghi theo lớp (UC-HR-13)
     */
    private DaoTaoLienTuc taoDaoTao(
        NhanVien nv, String tenKhoaHoc, String donViToChuc, LocalDate tuNgay, LocalDate denNgay,
        Integer soTiet, String soChungChi, String fileScan
    ) {
        DaoTaoLienTuc dt = new DaoTaoLienTuc();
        dt.setNhanVien(nv);
        dt.setTenKhoaHoc(tenKhoaHoc.trim());
        dt.setDonViToChuc(donViToChuc != null ? donViToChuc.trim() : null);
        dt.setTuNgay(tuNgay);
        dt.setDenNgay(denNgay);
        dt.setSoTiet(soTiet);
        dt.setSoChungChi(soChungChi != null && !soChungChi.isBlank() ? soChungChi.trim() : null);
        dt.setFileScan(fileScan);
        return daoTaoRepository.save(dt);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ánh xạ bản ghi đào tạo liên tục sang DTO phản hồi (UC-HR-13)
     */
    private HrPhanHoiDto.DaoTaoPhanHoi mapDaoTao(DaoTaoLienTuc dt) {
        return new HrPhanHoiDto.DaoTaoPhanHoi(
            dt.getId(), dt.getTenKhoaHoc(), dt.getDonViToChuc(), dt.getTuNgay(), dt.getDenNgay(),
            dt.getSoTiet(), dt.getSoChungChi(), dt.getFileScan()
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Đọc các mốc cảnh báo hết hạn giấy phép từ tham số hệ thống, mặc định 7/30/90 ngày
     */
    private List<Integer> docMocCanhBao() {
        return thamSoRepository.findByTen("CANH_BAO_GIAY_PHEP_MOC_NGAY")
            .map(t -> Arrays.stream(t.getGiaTri().split(","))
                .map(String::trim)
                .filter(s -> s.matches("^\\d+$"))
                .map(Integer::parseInt)
                .sorted()
                .toList())
            .filter(list -> !list.isEmpty())
            .orElse(List.of(7, 30, 90));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ánh xạ hợp đồng lao động sang DTO phản hồi
     */
    private HrPhanHoiDto.HopDongPhanHoi mapHopDong(HopDongLaoDong h) {
        return new HrPhanHoiDto.HopDongPhanHoi(
            h.getId(), h.getSoHopDong(), h.getLoaiHopDong(), h.getNgayKy(), h.getTuNgay(), h.getDenNgay(),
            h.getTrangThai(), h.getLyDoChamDut(), h.getHopDongGoc() != null ? h.getHopDongGoc().getId() : null, h.getFileScan()
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ánh xạ giấy phép hành nghề kèm số ngày còn lại và mức cảnh báo theo mốc cấu hình
     */
    private HrPhanHoiDto.GiayPhepPhanHoi mapGiayPhep(GiayPhepHanhNghe g, LocalDate today, List<Integer> mocSorted) {
        Long conLai = g.getNgayHetHan() != null ? ChronoUnit.DAYS.between(today, g.getNgayHetHan()) : null;
        String mucCanhBao = null;
        if (conLai != null && g.getTrangThaiXacMinh() == GiayPhepHanhNghe.TrangThaiXacMinh.DA_XAC_MINH) {
            if (conLai < 0) {
                mucCanhBao = "Đã hết hạn";
            } else {
                for (int m : mocSorted) {
                    if (conLai <= m) {
                        mucCanhBao = "Cảnh báo ≤ " + m + " ngày";
                        break;
                    }
                }
            }
        }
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
            mucCanhBao
        );
    }
}
