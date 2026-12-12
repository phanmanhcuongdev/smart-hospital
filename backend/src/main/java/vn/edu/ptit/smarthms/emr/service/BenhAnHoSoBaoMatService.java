package vn.edu.ptit.smarthms.emr.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.api.TrangPhanHoi;
import vn.edu.ptit.smarthms.common.audit.NhatKyHoatDongService;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.common.util.BaoMatHashUtil;
import vn.edu.ptit.smarthms.emr.api.dto.EmrPhanHoiDto;
import vn.edu.ptit.smarthms.emr.api.dto.EmrYeuCauDto;
import vn.edu.ptit.smarthms.emr.domain.BanBoSung;
import vn.edu.ptit.smarthms.emr.domain.BenhAn;
import vn.edu.ptit.smarthms.emr.domain.CanhBao;
import vn.edu.ptit.smarthms.emr.domain.LuotKham;
import vn.edu.ptit.smarthms.emr.domain.PhieuMuonBenhAn;
import vn.edu.ptit.smarthms.emr.domain.QuyenKhanCap;
import vn.edu.ptit.smarthms.emr.repository.BanBoSungRepository;
import vn.edu.ptit.smarthms.emr.repository.BenhAnRepository;
import vn.edu.ptit.smarthms.emr.repository.CanhBaoRepository;
import vn.edu.ptit.smarthms.emr.repository.ChanDoanRepository;
import vn.edu.ptit.smarthms.emr.repository.ChiDinhCLSRepository;
import vn.edu.ptit.smarthms.emr.repository.DonThuocRepository;
import vn.edu.ptit.smarthms.emr.repository.GiayChuyenTuyenRepository;
import vn.edu.ptit.smarthms.emr.repository.GiayRaVienRepository;
import vn.edu.ptit.smarthms.emr.repository.GoiYMaICDRepository;
import vn.edu.ptit.smarthms.emr.repository.HoiChanRepository;
import vn.edu.ptit.smarthms.emr.repository.KetQuaCLSRepository;
import vn.edu.ptit.smarthms.emr.repository.LanThucHienYLenhRepository;
import vn.edu.ptit.smarthms.emr.repository.LuotKhamRepository;
import vn.edu.ptit.smarthms.emr.repository.PhienBanBenhAnRepository;
import vn.edu.ptit.smarthms.emr.repository.PhieuChamSocRepository;
import vn.edu.ptit.smarthms.emr.repository.PhieuMuonBenhAnRepository;
import vn.edu.ptit.smarthms.emr.repository.QuyenKhanCapRepository;
import vn.edu.ptit.smarthms.emr.repository.SinhHieuRepository;
import vn.edu.ptit.smarthms.emr.repository.YLenhRepository;
import vn.edu.ptit.smarthms.emr.repository.YeuCauNhapVienRepository;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.service.NhanSuNenTangService;
import vn.edu.ptit.smarthms.sys.api.dto.SysPhanHoiDto;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.service.NhatKyThamSoDanhMucService;
import vn.edu.ptit.smarthms.sys.service.XacThucService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Dịch vụ tổng hợp chi tiết hồ sơ lượt khám và quản lý bệnh án (trình ký, duyệt/khóa V4, bổ sung, cho mượn, khẩn cấp T 4h, nhật ký truy cập) - UC-EMR-29..35
 */
@Service
public class BenhAnHoSoBaoMatService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final LuotKhamRepository luotKhamRepository;
    private final SinhHieuRepository sinhHieuRepository;
    private final ChanDoanRepository chanDoanRepository;
    private final GoiYMaICDRepository goiYIcdRepository;
    private final ChiDinhCLSRepository chiDinhRepository;
    private final KetQuaCLSRepository ketQuaRepository;
    private final CanhBaoRepository canhBaoRepository;
    private final DonThuocRepository donThuocRepository;
    private final YLenhRepository yLenhRepository;
    private final LanThucHienYLenhRepository lanThucHienRepository;
    private final HoiChanRepository hoiChanRepository;
    private final PhieuChamSocRepository phieuChamSocRepository;
    private final YeuCauNhapVienRepository nhapVienRepository;
    private final GiayRaVienRepository giayRaVienRepository;
    private final GiayChuyenTuyenRepository giayChuyenTuyenRepository;
    private final BenhAnRepository benhAnRepository;
    private final PhienBanBenhAnRepository phienBanRepository;
    private final BanBoSungRepository banBoSungRepository;
    private final PhieuMuonBenhAnRepository phieuMuonRepository;
    private final QuyenKhanCapRepository quyenKhanCapRepository;
    private final CanLamSangDonThuocService clsDonThuocService;
    private final EmrTraCuuNenTangService traCuuService;
    private final NhanSuNenTangService nhanSuService;
    private final NhatKyThamSoDanhMucService sysThamSoNhatKyService;
    private final XacThucService xacThucService;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;
    private final Clock clock;

    public BenhAnHoSoBaoMatService(
        LuotKhamRepository luotKhamRepository,
        SinhHieuRepository sinhHieuRepository,
        ChanDoanRepository chanDoanRepository,
        GoiYMaICDRepository goiYIcdRepository,
        ChiDinhCLSRepository chiDinhRepository,
        KetQuaCLSRepository ketQuaRepository,
        CanhBaoRepository canhBaoRepository,
        DonThuocRepository donThuocRepository,
        YLenhRepository yLenhRepository,
        LanThucHienYLenhRepository lanThucHienRepository,
        HoiChanRepository hoiChanRepository,
        PhieuChamSocRepository phieuChamSocRepository,
        YeuCauNhapVienRepository nhapVienRepository,
        GiayRaVienRepository giayRaVienRepository,
        GiayChuyenTuyenRepository giayChuyenTuyenRepository,
        BenhAnRepository benhAnRepository,
        PhienBanBenhAnRepository phienBanRepository,
        BanBoSungRepository banBoSungRepository,
        PhieuMuonBenhAnRepository phieuMuonRepository,
        QuyenKhanCapRepository quyenKhanCapRepository,
        CanLamSangDonThuocService clsDonThuocService,
        EmrTraCuuNenTangService traCuuService,
        NhanSuNenTangService nhanSuService,
        NhatKyThamSoDanhMucService sysThamSoNhatKyService,
        XacThucService xacThucService,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService,
        Clock clock
    ) {
        this.luotKhamRepository = luotKhamRepository;
        this.sinhHieuRepository = sinhHieuRepository;
        this.chanDoanRepository = chanDoanRepository;
        this.goiYIcdRepository = goiYIcdRepository;
        this.chiDinhRepository = chiDinhRepository;
        this.ketQuaRepository = ketQuaRepository;
        this.canhBaoRepository = canhBaoRepository;
        this.donThuocRepository = donThuocRepository;
        this.yLenhRepository = yLenhRepository;
        this.lanThucHienRepository = lanThucHienRepository;
        this.hoiChanRepository = hoiChanRepository;
        this.phieuChamSocRepository = phieuChamSocRepository;
        this.nhapVienRepository = nhapVienRepository;
        this.giayRaVienRepository = giayRaVienRepository;
        this.giayChuyenTuyenRepository = giayChuyenTuyenRepository;
        this.benhAnRepository = benhAnRepository;
        this.phienBanRepository = phienBanRepository;
        this.banBoSungRepository = banBoSungRepository;
        this.phieuMuonRepository = phieuMuonRepository;
        this.quyenKhanCapRepository = quyenKhanCapRepository;
        this.clsDonThuocService = clsDonThuocService;
        this.traCuuService = traCuuService;
        this.nhanSuService = nhanSuService;
        this.sysThamSoNhatKyService = sysThamSoNhatKyService;
        this.xacThucService = xacThucService;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
        this.clock = clock;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tải toàn bộ hồ sơ chi tiết của một lượt khám kèm kiểm tra phạm vi R/K/V/T và ghi dấu vết xem hồ sơ (API phụ trợ UC-EMR-01, 09, 34)
     */
    @Transactional
    public EmrPhanHoiDto.LuotKhamHoSoChiTietPhanHoi chiTietHoSoLuotKham(UUID luotKhamId) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        LuotKham lk = luotKhamRepository.findWithDetailsById(luotKhamId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lượt khám."));
        boolean quyenTrucTiep = user.coQuyen("EMR-01") && (
            user.coPhamViToanVien("EMR-01") || user.coPhamViKhoa("EMR-01", lk.getKhoaPhong().getId())
                || (user.coPhamViRieng("EMR-01") && user.nhanVienId().equals(lk.getBacSiPhuTrach().getId()))
                || user.coQuyenKhanCap("EMR-01", lk.getNguoiBenh().getId()));
        LocalDate today = LocalDate.now(VN_ZONE);
        boolean quyenMuon = !quyenTrucTiep && user.coQuyen("EMR-33") && user.nhanVienId() != null
            && phieuMuonRepository.existsByBenhAnLuotKhamIdAndNguoiMuonIdAndTrangThaiAndNgayMuonLessThanEqualAndHanTraGreaterThanEqual(
                luotKhamId, user.nhanVienId(), PhieuMuonBenhAn.TrangThai.DANG_MUON, today, today);
        if (!quyenTrucTiep && !quyenMuon) {
            kiemTraQuyenService.yeuCauQuyenVaPhamVi("EMR-01", lk.getKhoaPhong().getId(), lk.getBacSiPhuTrach().getId(),
                lk.getNguoiBenh().getId(), "HoSoLuotKham", lk.getMaLuotKham());
        }
        if (quyenTrucTiep) {
            kiemTraQuyenService.yeuCauQuyenVaPhamVi("EMR-01", lk.getKhoaPhong().getId(), lk.getBacSiPhuTrach().getId(),
                lk.getNguoiBenh().getId(), "HoSoLuotKham", lk.getMaLuotKham());
        }
        boolean moKhanCap = user.coQuyenKhanCap("EMR-01", lk.getNguoiBenh().getId());
        if (!quyenMuon) clsDonThuocService.kiemTraVaPhatCanhBaoQuaHan();

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.XEM, "HoSoLuotKham",
            lk.getMaLuotKham(), null, Map.of("moKhanCapT", moKhanCap));

        int clsMin = sysThamSoNhatKyService.layThamSoSoNguyen("HAN_XAC_NHAN_CANH_BAO_CLS_PHUT", 30);
        int shMin = sysThamSoNhatKyService.layThamSoSoNguyen("HAN_XAC_NHAN_CANH_BAO_SINH_HIEU_PHUT", 10);

        var shList = sinhHieuRepository.findByLuotKhamIdOrderByThoiGianDoDesc(luotKhamId).stream()
            .map(s -> new EmrPhanHoiDto.SinhHieuPhanHoi(
                s.getId(), s.getThoiGianDo(), s.getMach(), s.getNhietDo(), s.getHuyetApTamThu(),
                s.getHuyetApTamTruong(), s.getNhipTho(), s.getSpO2(), s.getCanNang(), s.getChieuCao(),
                s.getNguoiDo() != null ? s.getNguoiDo().getHoTen() : null, s.getNguon(), s.isHopLe(), s.getLyDoNhapLai()
            )).toList();

        var cdList = chanDoanRepository.findByLuotKhamIdOrderByThoiGianGhiDesc(luotKhamId).stream()
            .map(c -> new EmrPhanHoiDto.ChanDoanPhanHoi(
                c.getId(), c.getIcd10().getId(), c.getIcd10().getMaICD(), c.getIcd10().getTenBenh(),
                c.getLoaiChanDoan(), c.getTrangThai(), c.getGhiChu(), c.getThoiGianGhi(), c.getBacSi().getHoTen()
            )).toList();

        var gyList = goiYIcdRepository.findByLuotKhamIdOrderByThuTuAsc(luotKhamId).stream()
            .map(g -> new EmrPhanHoiDto.GoiYIcdPhanHoi(
                g.getId(), g.getIcd10().getId(), g.getIcd10().getMaICD(), g.getIcd10().getTenBenh(),
                g.getThuTu(), g.getMucTinCay(), g.isDuocChon(),
                "Gợi ý tất định từ luật từ khóa lâm sàng — Bác sĩ bắt buộc tự xác nhận trước khi dùng"
            )).toList();

        var clsList = chiDinhRepository.findByLuotKhamIdOrderByNgayTaoDesc(luotKhamId).stream()
            .map(clsDonThuocService::mapChiDinh).toList();

        var kqList = ketQuaRepository.findByLuotKhamIdOrderByThoiGianTraDesc(luotKhamId).stream()
            .map(clsDonThuocService::mapKetQua).toList();

        var cbList = canhBaoRepository.findByLuotKhamIdOrderByThoiGianPhatDesc(luotKhamId).stream()
            .map(cb -> clsDonThuocService.mapCanhBao(
                cb, cb.getLoaiCanhBao() == CanhBao.LoaiCanhBao.KET_QUA ? clsMin : shMin
            )).toList();

        var dtList = donThuocRepository.findByLuotKhamIdOrderByNgayTaoDesc(luotKhamId).stream()
            .map(clsDonThuocService::mapDonThuoc).toList();

        var ylList = yLenhRepository.findByLuotKhamIdOrderByNgayTaoDesc(luotKhamId).stream()
            .map(y -> new EmrPhanHoiDto.YLenhPhanHoi(
                y.getId(), y.getLoaiYLenh(), y.getThuoc() != null ? y.getThuoc().getTenThuongMai() : null,
                y.getNoiDung(), y.getTanSuat(), y.getDienBien(), y.getTrangThai(), y.getThoiGianKy(),
                y.getBacSi().getHoTen(), y.getLyDoNgung()
            )).toList();

        var lanList = lanThucHienRepository.findByLuotKhamIdOrderByGioDuKienAsc(luotKhamId).stream()
            .map(l -> new EmrPhanHoiDto.LanThucHienYLenhPhanHoi(
                l.getId(), l.getyLenh().getId(), l.getyLenh().getNoiDung(), l.getGioDuKien(), l.getGioThucHien(),
                l.getNguoiThucHien() != null ? l.getNguoiThucHien().getHoTen() : null,
                l.getKetQua(), l.getLyDoKhongThucHien()
            )).toList();

        var hcList = hoiChanRepository.findByLuotKhamIdOrderByNgayTaoDesc(luotKhamId).stream()
            .map(h -> new EmrPhanHoiDto.HoiChanPhanHoi(
                h.getId(), h.getLyDoHoiChan(), h.getThoiGian(), h.getThanhPhan(), h.getKetLuan(),
                h.getHuongXuTri(), h.getNguoiDeNghi().getHoTen(),
                h.getNguoiChuTri() != null ? h.getNguoiChuTri().getHoTen() : null, h.getTrangThai(),
                h.getHashNoiDung()
            )).toList();

        var pcsList = phieuChamSocRepository.findByLuotKhamIdOrderByThoiGianDesc(luotKhamId).stream()
            .map(p -> new EmrPhanHoiDto.PhieuChamSocPhanHoi(
                p.getId(), p.getThoiGian(), p.getCapChamSoc(), p.getNhanDinh(),
                p.getCanThiep(), p.getDanhGia(), p.getNguoiGhi().getHoTen()
            )).toList();

        var nvList = nhapVienRepository.findByLuotKhamIdOrderByThoiGianChiDinhDesc(luotKhamId).stream()
            .map(nv -> new EmrPhanHoiDto.YeuCauNhapVienPhanHoi(
                nv.getId(), nv.getKhoaPhong().getTenKhoa(), nv.getMucDo(), nv.getChanDoanSoBo(),
                nv.getTrangThai(), nv.getThoiGianChiDinh(), "Đã đồng bộ hàng đợi ADM tối thiểu"
            )).toList();

        EmrPhanHoiDto.GiayRaVienPhanHoi grv = giayRaVienRepository.findByLuotKhamId(luotKhamId)
            .map(g -> new EmrPhanHoiDto.GiayRaVienPhanHoi(
                g.getId(), g.getSoGiay(), g.getNgayRaVien(), g.getChanDoanRaVien(),
                g.getTomTatBenhAn(), g.getPhuongPhapDieuTri(), g.getLoiDan(),
                g.getNguoiKy() != null ? g.getNguoiKy().getHoTen() : null, g.getTrangThai(),
                g.getHashNoiDung()
            )).orElse(null);

        var gctList = giayChuyenTuyenRepository.findByLuotKhamIdOrderByNgayTaoDesc(luotKhamId).stream()
            .map(g -> new EmrPhanHoiDto.GiayChuyenTuyenPhanHoi(
                g.getId(), g.getSoGiay(), g.getNoiChuyenDen(), g.getLyDoChuyen(), g.getTinhTrangKhiChuyen(),
                g.getPhuongTien(), g.getNguoiLap().getId(), g.getNguoiLap().getHoTen(),
                g.getNguoiDuyet() != null ? g.getNguoiDuyet().getHoTen() : null, g.getTrangThai(),
                g.getHashNoiDung()
            )).toList();

        EmrPhanHoiDto.BenhAnChiTietPhanHoi benhAn = benhAnRepository.findByLuotKhamId(luotKhamId)
            .map(this::mapBenhAnChiTiet).orElse(null);

        UUID nbId = lk.getNguoiBenh().getId();
        var lichSuTruoc = user.coQuyen("EMR-09")
            ? luotKhamRepository.findByNguoiBenhIdOrderByThoiGianVaoDesc(nbId).stream()
                .filter(other -> !other.getId().equals(luotKhamId))
                .filter(other -> user.coPhamViToanVien("EMR-09")
                    || user.coPhamViKhoa("EMR-09", other.getKhoaPhong().getId())
                    || (user.coPhamViRieng("EMR-09") && user.nhanVienId().equals(other.getBacSiPhuTrach().getId()))
                    || user.coQuyenKhanCap("EMR-09", nbId))
                .map(traCuuService::mapLuotKham).toList()
            : List.<EmrPhanHoiDto.LuotKhamTomTatPhanHoi>of();

        return new EmrPhanHoiDto.LuotKhamHoSoChiTietPhanHoi(
            traCuuService.mapLuotKham(lk), traCuuService.mapNguoiBenh(lk.getNguoiBenh()),
            shList, cdList, gyList, clsList, kqList, cbList, dtList, ylList, lanList, hcList,
            pcsList, nvList, grv, gctList, benhAn, lichSuTruoc
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê bệnh án theo phạm vi K/V phục vụ ký duyệt, tra cứu mượn (UC-EMR-29..33)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<EmrPhanHoiDto.BenhAnChiTietPhanHoi> danhSachBenhAn(
        BenhAn.TrangThai trangThai, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        String code = user.coQuyen("EMR-33") ? "EMR-33" : (user.coQuyen("EMR-30") ? "EMR-30" : "EMR-29");
        kiemTraQuyenService.yeuCauQuyen(code, "BenhAn", null);
        boolean toanVien = user.coPhamViToanVien(code);

        Specification<BenhAn> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> preds = new java.util.ArrayList<>();
            if (!toanVien && user.khoaPhongId() != null) {
                if (user.coPhamViKhoa(code, user.khoaPhongId())) {
                    preds.add(cb.equal(root.get("luotKham").get("khoaPhong").get("id"), user.khoaPhongId()));
                } else {
                    preds.add(cb.equal(root.get("nguoiLap").get("id"), user.nhanVienId()));
                }
            }
            if (trangThai != null) {
                preds.add(cb.equal(root.get("trangThai"), trangThai));
            }
            return cb.and(preds.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        Page<BenhAn> page = benhAnRepository.findAll(
            spec, PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 30), Sort.by(Sort.Direction.DESC, "ngayTao"))
        );
        return TrangPhanHoi.tuPage(page.map(this::mapBenhAnChiTiet));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Bác sĩ trình ký bệnh án kèm kiểm tra CCHN và re-auth mô phỏng chữ ký số (UC-EMR-29)
     */
    @Transactional
    public EmrPhanHoiDto.BenhAnChiTietPhanHoi trinhKyBenhAn(UUID benhAnId, EmrYeuCauDto.KyDuyetBenhAnYeuCau yeuCau) {
        BenhAn ba = benhAnRepository.findWithDetailsById(benhAnId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy bệnh án."));
        traCuuService.taiLuotKhamVaKiemTra("EMR-29", ba.getLuotKham().getId(), "BenhAn");
        traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(ba.getLuotKham());
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "trình ký bệnh án");
        xacThucService.xacThucLaiMatKhau(user.taiKhoanId(), yeuCau.matKhauXacNhan());

        if (yeuCau.phienBan() != null && !yeuCau.phienBan().equals(ba.getPhienBan())) {
            throw NgoaiLeHeThong.xungDot("Bệnh án đã bị thay đổi bởi phiên khác. Vui lòng tải lại trước khi trình ký.");
        }
        if (ba.getTrangThai() != BenhAn.TrangThai.NHAP) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ bệnh án ở trạng thái Nháp mới được trình ký.");
        }
        if (phienBanRepository.countByBenhAnId(benhAnId) == 0) {
            throw NgoaiLeHeThong.loiNghiepVu("Cần lưu ít nhất một phiên bản bệnh sử / khám bệnh trước khi trình ký.");
        }
        String contentHash = tinhHashBenhAn(ba);
        ba.setTrangThai(BenhAn.TrangThai.CHO_DUYET);
        ba.setThoiGianTrinh(OffsetDateTime.now(clock));
        ba.setyKienTraLai(null);
        ba.setHashNoiDung(contentHash);
        ba = benhAnRepository.save(ba);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "BenhAn",
            ba.getMaBenhAn(), null, Map.of("trangThai", "CHO_DUYET", "kyDienTu", "DA_XAC_THUC_MO_PHONG", "hashNoiDung", contentHash));
        return mapBenhAnChiTiet(ba);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Trưởng khoa duyệt và khóa bệnh án theo nguyên tắc bốn mắt V4 (khác BS lập) + re-auth (UC-EMR-30)
     */
    @Transactional
    public EmrPhanHoiDto.BenhAnChiTietPhanHoi duyetKhoaBenhAn(UUID benhAnId, EmrYeuCauDto.KyDuyetBenhAnYeuCau yeuCau) {
        BenhAn ba = benhAnRepository.findWithDetailsById(benhAnId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy bệnh án."));
        traCuuService.taiLuotKhamVaKiemTra("EMR-30", ba.getLuotKham().getId(), "BenhAn");
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        kiemTraQuyenService.kiemTraBonMat(
            ba.getNguoiLap().getId(), "EMR-30", "Người duyệt và khóa bệnh án phải khác bác sĩ lập (V4)."
        );
        if (yeuCau.phienBan() != null && !yeuCau.phienBan().equals(ba.getPhienBan())) {
            throw NgoaiLeHeThong.xungDot("Bệnh án đã bị thay đổi bởi phiên khác. Vui lòng tải lại trước khi duyệt/trả.");
        }
        if (ba.getLuotKham().getTrangThai() == LuotKham.TrangThai.DA_HUY) {
            throw NgoaiLeHeThong.loiNghiepVu("Lượt khám đã hủy, không thể duyệt hoặc khóa bệnh án.");
        }
        if (ba.getTrangThai() != BenhAn.TrangThai.CHO_DUYET) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ bệnh án đang Chờ duyệt mới được phê duyệt hoặc trả lại.");
        }
        xacThucService.xacThucLaiMatKhau(user.taiKhoanId(), yeuCau.matKhauXacNhan());
        NhanVien truongKhoa = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        String contentHash = tinhHashBenhAn(ba);

        if (Boolean.TRUE.equals(yeuCau.pheDuyet())) {
            nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "duyệt và khóa bệnh án");
            ba.setTrangThai(BenhAn.TrangThai.DA_KHOA);
            ba.setNguoiDuyet(truongKhoa);
            ba.setThoiGianKhoa(OffsetDateTime.now(clock));
            ba.setHashNoiDung(contentHash);
        } else {
            if (yeuCau.yKienTraLai() == null || yeuCau.yKienTraLai().isBlank()) {
                throw NgoaiLeHeThong.loiNghiepVu("Vui lòng nhập ý kiến khi trả lại bệnh án.");
            }
            ba.setTrangThai(BenhAn.TrangThai.NHAP);
            ba.setyKienTraLai(yeuCau.yKienTraLai().trim());
        }
        ba = benhAnRepository.save(ba);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "BenhAn",
            ba.getMaBenhAn(), null, Map.of("trangThai", ba.getTrangThai().name(), "hashNoiDung", contentHash));
        return mapBenhAnChiTiet(ba);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập bản bổ sung sau khi bệnh án đã khóa, không sửa trực tiếp bản gốc theo Thông tư 13/2025 (UC-EMR-31)
     */
    @Transactional
    public EmrPhanHoiDto.BanBoSungPhanHoi lapBanBoSung(UUID benhAnId, EmrYeuCauDto.LapBanBoSungYeuCau yeuCau) {
        BenhAn ba = benhAnRepository.findWithDetailsById(benhAnId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy bệnh án."));
        traCuuService.taiLuotKhamVaKiemTra("EMR-31", ba.getLuotKham().getId(), "BanBoSung");
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        if (ba.getTrangThai() != BenhAn.TrangThai.DA_KHOA) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ lập bản bổ sung đối với bệnh án đã khóa.");
        }
        NhanVien nguoiLap = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        BanBoSung bbs = new BanBoSung();
        bbs.setBenhAn(ba);
        bbs.setNoiDung(yeuCau.noiDung().trim());
        bbs.setLyDo(yeuCau.lyDo().trim());
        bbs.setNguoiLap(nguoiLap);
        bbs.setTrangThai(BanBoSung.TrangThai.CHO_XAC_NHAN);
        bbs = banBoSungRepository.save(bbs);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "BanBoSung",
            ba.getMaBenhAn(), null, Map.of("trangThai", "CHO_XAC_NHAN"));
        return mapBanBoSung(bbs);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận hoặc từ chối bản bổ sung bệnh án theo nguyên tắc bốn mắt V4 (UC-EMR-32)
     */
    @Transactional
    public EmrPhanHoiDto.BanBoSungPhanHoi xacNhanBanBoSung(UUID banBoSungId, EmrYeuCauDto.XacNhanBanBoSungYeuCau yeuCau) {
        BanBoSung bbs = banBoSungRepository.findWithDetailsById(banBoSungId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy bản bổ sung."));
        LuotKham lk = bbs.getBenhAn().getLuotKham();
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyenVaPhamVi(
            "EMR-32", lk.getKhoaPhong().getId(), lk.getBacSiPhuTrach().getId(),
            lk.getNguoiBenh().getId(), "BanBoSung", bbs.getBenhAn().getMaBenhAn()
        );
        kiemTraQuyenService.kiemTraBonMat(
            bbs.getNguoiLap().getId(), "EMR-32", "Người xác nhận bản bổ sung phải khác người lập (V4)."
        );
        if (bbs.getTrangThai() != BanBoSung.TrangThai.CHO_XAC_NHAN) {
            throw NgoaiLeHeThong.loiNghiepVu("Bản bổ sung này đã được xử lý trước đó.");
        }
        NhanVien nguoiXacNhan = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        if (Boolean.TRUE.equals(yeuCau.pheDuyet())) {
            bbs.setTrangThai(BanBoSung.TrangThai.DA_XAC_NHAN);
        } else {
            if (yeuCau.lyDoTuChoi() == null || yeuCau.lyDoTuChoi().isBlank()) {
                throw NgoaiLeHeThong.loiNghiepVu("Vui lòng nhập lý do từ chối bản bổ sung.");
            }
            bbs.setTrangThai(BanBoSung.TrangThai.TU_CHOI);
            bbs.setLyDoTuChoi(yeuCau.lyDoTuChoi().trim());
        }
        bbs.setNguoiXacNhan(nguoiXacNhan);
        bbs.setThoiGianXacNhan(OffsetDateTime.now(VN_ZONE));
        bbs = banBoSungRepository.save(bbs);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "BanBoSung",
            bbs.getBenhAn().getMaBenhAn(), null, Map.of("trangThai", bbs.getTrangThai().name()));
        return mapBanBoSung(bbs);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê phiếu mượn bệnh án theo bộ lọc và phạm vi quyền R/K/V (UC-EMR-33)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<EmrPhanHoiDto.PhieuMuonPhanHoi> danhSachPhieuMuon(
        PhieuMuonBenhAn.TrangThai trangThai, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-33", "PhieuMuonBenhAn", null);
        boolean toanVien = user.coPhamViToanVien("EMR-33");
        Specification<PhieuMuonBenhAn> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> preds = new java.util.ArrayList<>();
            if (!toanVien) {
                if (user.coPhamViKhoa("EMR-33", user.khoaPhongId()) && user.khoaPhongId() != null) {
                    preds.add(cb.equal(root.get("benhAn").get("luotKham").get("khoaPhong").get("id"), user.khoaPhongId()));
                } else {
                    preds.add(cb.equal(root.get("nguoiMuon").get("id"), user.nhanVienId()));
                }
            }
            if (trangThai != null) {
                preds.add(cb.equal(root.get("trangThai"), trangThai));
            }
            return cb.and(preds.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        Page<PhieuMuonBenhAn> page = phieuMuonRepository.findAll(
            spec, PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 30), Sort.by(Sort.Direction.DESC, "ngayTao"))
        );
        return TrangPhanHoi.tuPage(page.map(this::mapPhieuMuon));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đề nghị mượn hồ sơ bệnh án có thời hạn (UC-EMR-33)
     */
    @Transactional
    public EmrPhanHoiDto.PhieuMuonPhanHoi taoPhieuMuon(EmrYeuCauDto.TaoPhieuMuonYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-33", "PhieuMuonBenhAn", null);
        BenhAn ba = benhAnRepository.findWithDetailsById(yeuCau.benhAnId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy bệnh án."));
        if (ba.getTrangThai() != BenhAn.TrangThai.DA_KHOA) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ được mượn bệnh án đã khóa.");
        }
        LuotKham luotKham = ba.getLuotKham();
        kiemTraQuyenService.yeuCauQuyenVaPhamVi("EMR-33", luotKham.getKhoaPhong().getId(),
            luotKham.getBacSiPhuTrach().getId(), luotKham.getNguoiBenh().getId(), "PhieuMuonBenhAn", ba.getMaBenhAn());
        NhanVien nguoiMuon = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        LocalDate today = LocalDate.now(VN_ZONE);
        LocalDate requestedDue = yeuCau.hanTraDeNghi() != null ? yeuCau.hanTraDeNghi() : today.plusDays(7);
        if (requestedDue.isBefore(today)) throw NgoaiLeHeThong.loiNghiepVu("Hạn trả đề nghị không được trước ngày hiện tại.");

        PhieuMuonBenhAn pm = new PhieuMuonBenhAn();
        pm.setBenhAn(ba);
        pm.setNguoiMuon(nguoiMuon);
        pm.setLyDoMuon(yeuCau.lyDoMuon().trim());
        pm.setHanTra(requestedDue);
        pm.setTrangThai(PhieuMuonBenhAn.TrangThai.CHO_DUYET);
        pm = phieuMuonRepository.save(pm);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "PhieuMuonBenhAn",
            ba.getMaBenhAn(), null, Map.of("trangThai", "CHO_DUYET"));
        return mapPhieuMuon(pm);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Duyệt, từ chối hoặc thu hồi phiếu mượn bệnh án theo nguyên tắc bốn mắt V4 (UC-EMR-33)
     */
    @Transactional
    public EmrPhanHoiDto.PhieuMuonPhanHoi xuLyPhieuMuon(UUID phieuMuonId, PhieuMuonBenhAn.TrangThai trangThaiMoi,
                                                        LocalDate hanTraDuocDuyet, String lyDoTuChoi) {
        PhieuMuonBenhAn pm = phieuMuonRepository.findWithDetailsByIdForUpdate(phieuMuonId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy phiếu mượn bệnh án."));
        LuotKham lk = pm.getBenhAn().getLuotKham();
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyenVaPhamVi(
            "EMR-33", lk.getKhoaPhong().getId(), lk.getBacSiPhuTrach().getId(),
            lk.getNguoiBenh().getId(), "PhieuMuonBenhAn", pm.getBenhAn().getMaBenhAn()
        );
        PhieuMuonBenhAn.TrangThai cu = pm.getTrangThai();
        LocalDate today = LocalDate.now(clock);
        if (cu == PhieuMuonBenhAn.TrangThai.CHO_DUYET) {
            if (trangThaiMoi == PhieuMuonBenhAn.TrangThai.DANG_MUON) {
                kiemTraQuyenService.kiemTraBonMat(
                    pm.getNguoiMuon().getId(), "EMR-33", "Người duyệt cho mượn phải khác người mượn."
                );
                pm.setNgayMuon(today);
                if (hanTraDuocDuyet == null || hanTraDuocDuyet.isBefore(today)) {
                    throw NgoaiLeHeThong.loiNghiepVu("Khi duyệt mượn phải chọn hạn trả từ ngày hiện tại trở đi.");
                }
                pm.setHanTra(hanTraDuocDuyet);
                pm.setNguoiDuyet(nhanSuService.timNhanVienTheoId(user.nhanVienId()));
            } else if (trangThaiMoi == PhieuMuonBenhAn.TrangThai.TU_CHOI) {
                if (lyDoTuChoi == null || lyDoTuChoi.isBlank()) throw NgoaiLeHeThong.loiNghiepVu("Phải nhập lý do từ chối phiếu mượn.");
                pm.setLyDoTuChoi(lyDoTuChoi.trim());
                pm.setNguoiDuyet(nhanSuService.timNhanVienTheoId(user.nhanVienId()));
            } else {
                throw NgoaiLeHeThong.loiNghiepVu("Phiếu Chờ duyệt chỉ có thể chuyển sang Đang mượn hoặc Từ chối.");
            }
        } else if (cu == PhieuMuonBenhAn.TrangThai.DANG_MUON) {
            if (trangThaiMoi != PhieuMuonBenhAn.TrangThai.DA_THU_HOI) {
                throw NgoaiLeHeThong.loiNghiepVu("Phiếu Đang mượn chỉ có thể chuyển sang Đã thu hồi.");
            }
            pm.setNgayTra(today);
        } else {
            throw NgoaiLeHeThong.loiNghiepVu("Phiếu mượn đã kết thúc ở trạng thái " + cu.name() + ", không thể chuyển đổi thêm.");
        }
        pm.setTrangThai(trangThaiMoi);
        pm = phieuMuonRepository.save(pm);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "PhieuMuonBenhAn",
            pm.getBenhAn().getMaBenhAn(), Map.of("trangThai", cu.name()), Map.of("trangThai", pm.getTrangThai().name(),
                "hanTra", pm.getHanTra() != null ? pm.getHanTra().toString() : "", "lyDoTuChoi", pm.getLyDoTuChoi() != null ? pm.getLyDoTuChoi() : ""));
        return mapPhieuMuon(pm);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ghi nhận đề nghị gia hạn của người đang mượn và lưu dấu vết nghiệp vụ (UC-EMR-33)
     */
    @Transactional
    public EmrPhanHoiDto.PhieuMuonPhanHoi deNghiGiaHanPhieuMuon(UUID id, EmrYeuCauDto.DeNghiGiaHanPhieuMuonYeuCau yeuCau) {
        PhieuMuonBenhAn pm = phieuMuonRepository.findWithDetailsByIdForUpdate(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy phiếu mượn bệnh án."));
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-33", "PhieuMuonBenhAn", pm.getBenhAn().getMaBenhAn());
        if (pm.getTrangThai() != PhieuMuonBenhAn.TrangThai.DANG_MUON || !pm.getNguoiMuon().getId().equals(user.nhanVienId()))
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ người đang mượn mới được đề nghị gia hạn phiếu còn hiệu lực.");
        if (pm.getHanTra() == null || pm.getHanTra().isBefore(LocalDate.now(VN_ZONE)))
            throw NgoaiLeHeThong.loiNghiepVu("Không thể gia hạn phiếu đã hết hạn.");
        if (!yeuCau.hanTraMoi().isAfter(pm.getHanTra())) throw NgoaiLeHeThong.loiNghiepVu("Hạn mới phải sau hạn trả hiện tại.");
        pm.setHanTraGiaHanDeNghi(yeuCau.hanTraMoi()); pm.setLyDoGiaHan(yeuCau.lyDo().trim()); pm.setTrangThaiGiaHan("CHO_DUYET");
        pm = phieuMuonRepository.save(pm);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "PhieuMuonGiaHan",
            pm.getBenhAn().getMaBenhAn(), null, Map.of("trangThai", "CHO_DUYET", "hanTraDeNghi", yeuCau.hanTraMoi().toString()));
        return mapPhieuMuon(pm);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý gia hạn phiếu mượn có kiểm tra bốn mắt và ghi nhật ký (UC-EMR-33)
     */
    @Transactional
    public EmrPhanHoiDto.PhieuMuonPhanHoi xuLyGiaHanPhieuMuon(UUID id, boolean pheDuyet, String lyDoTuChoi) {
        PhieuMuonBenhAn pm = phieuMuonRepository.findWithDetailsByIdForUpdate(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy phiếu mượn bệnh án."));
        LuotKham lk = pm.getBenhAn().getLuotKham();
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyenVaPhamVi("EMR-33", lk.getKhoaPhong().getId(),
            lk.getBacSiPhuTrach().getId(), lk.getNguoiBenh().getId(), "PhieuMuonBenhAn", pm.getBenhAn().getMaBenhAn());
        if (pm.getTrangThai() != PhieuMuonBenhAn.TrangThai.DANG_MUON || !"CHO_DUYET".equals(pm.getTrangThaiGiaHan()))
            throw NgoaiLeHeThong.loiNghiepVu("Không có đề nghị gia hạn đang chờ xử lý.");
        kiemTraQuyenService.kiemTraBonMat(pm.getNguoiMuon().getId(), "EMR-33", "Người duyệt gia hạn phải khác người mượn.");
        if (pheDuyet) pm.setHanTra(pm.getHanTraGiaHanDeNghi());
        else {
            if (lyDoTuChoi == null || lyDoTuChoi.isBlank()) throw NgoaiLeHeThong.loiNghiepVu("Phải nhập lý do từ chối gia hạn.");
            pm.setLyDoGiaHan(lyDoTuChoi.trim());
        }
        pm.setTrangThaiGiaHan(pheDuyet ? "DA_DUYET" : "TU_CHOI");
        pm = phieuMuonRepository.save(pm);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "PhieuMuonGiaHan",
            pm.getBenhAn().getMaBenhAn(), null, Map.of("trangThai", pm.getTrangThaiGiaHan(),
                "hanTra", pm.getHanTra() != null ? pm.getHanTra().toString() : "", "lyDo", pm.getLyDoGiaHan() != null ? pm.getLyDoGiaHan() : ""));
        return mapPhieuMuon(pm);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Mở hồ sơ khẩn cấp phạm vi tạm thời T trong 4 giờ kèm lý do >= 10 ký tự và re-auth (UC-EMR-34, DEV-004)
     */
    @Transactional
    public EmrPhanHoiDto.QuyenKhanCapPhanHoi moHoSoKhanCap(EmrYeuCauDto.MoKhanCapYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-34", "QuyenKhanCap", yeuCau.luotKhamId().toString());
        xacThucService.xacThucLaiMatKhau(user.taiKhoanId(), yeuCau.matKhauXacNhan());
        LuotKham lk = luotKhamRepository.findWithDetailsById(yeuCau.luotKhamId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lượt khám cần mở khẩn cấp."));
        NhanVien bacSi = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        int gio = sysThamSoNhatKyService.layThamSoSoNguyen("QUYEN_KHAN_CAP_GIO", 4);
        OffsetDateTime now = OffsetDateTime.now(VN_ZONE);

        QuyenKhanCap qkc = new QuyenKhanCap();
        qkc.setLuotKham(lk);
        qkc.setBacSi(bacSi);
        qkc.setLyDo(yeuCau.lyDo().trim());
        qkc.setThoiGianCap(now);
        qkc.setThoiGianHetHan(now.plusHours(gio));
        qkc.setDaHauKiem(false);
        qkc = quyenKhanCapRepository.save(qkc);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "QuyenKhanCap",
            lk.getMaLuotKham(), null, Map.of("phamVi", "T", "gioHieuLuc", gio, "lyDo", qkc.getLyDo()));
        return mapQuyenKhanCap(qkc, now);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê các lượt mở hồ sơ khẩn cấp phục vụ hậu kiểm (UC-EMR-34)
     */
    @Transactional(readOnly = true)
    public List<EmrPhanHoiDto.QuyenKhanCapPhanHoi> danhSachQuyenKhanCap() {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        if (!user.coQuyen("EMR-34") && !user.coQuyen("EMR-35")) {
            throw NgoaiLeHeThong.khongCoQuyen("Bạn không có quyền xem danh sách mở hồ sơ khẩn cấp.");
        }
        OffsetDateTime now = OffsetDateTime.now(VN_ZONE);
        return quyenKhanCapRepository.findAllByOrderByThoiGianCapDesc().stream()
            .filter(q -> user.coPhamViToanVien("EMR-35") || user.coPhamViKhoa("EMR-34", q.getLuotKham().getKhoaPhong().getId())
                || q.getBacSi().getId().equals(user.nhanVienId()))
            .map(q -> mapQuyenKhanCap(q, now))
            .toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Hậu kiểm lần mở hồ sơ khẩn cấp bởi Trưởng khoa hoặc BGĐ/QLHS (UC-EMR-34)
     */
    @Transactional
    public EmrPhanHoiDto.QuyenKhanCapPhanHoi hauKiemQuyenKhanCap(UUID quyenKhanCapId) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-35", "QuyenKhanCap", quyenKhanCapId.toString());
        QuyenKhanCap qkc = quyenKhanCapRepository.findById(quyenKhanCapId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lượt mở khẩn cấp."));
        qkc.setDaHauKiem(true);
        qkc.setNguoiHauKiem(nhanSuService.timNhanVienTheoId(user.nhanVienId()));
        qkc = quyenKhanCapRepository.save(qkc);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "QuyenKhanCap",
            qkc.getLuotKham().getMaLuotKham(), null, Map.of("daHauKiem", true));
        return mapQuyenKhanCap(qkc, OffsetDateTime.now(VN_ZONE));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu nhật ký truy cập bệnh án (UC-EMR-35, DEV-002, NOI-SYS-EMR-01)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<SysPhanHoiDto.NhatKyPhanHoi> xemNhatKyTruyCapEmr(
        UUID taiKhoanId, NhatKy.KetQua ketQua, OffsetDateTime tuLuc, OffsetDateTime denLuc,
        String maDoiTuong, int trang, int kichThuoc
    ) {
        return sysThamSoNhatKyService.traCuuNhatKyTruyCapEmr(
            taiKhoanId, ketQua, tuLuc, denLuc, maDoiTuong, trang, kichThuoc
        );
    }

    private EmrPhanHoiDto.BenhAnChiTietPhanHoi mapBenhAnChiTiet(BenhAn ba) {
        var versions = phienBanRepository.findByBenhAnIdOrderBySoPhienBanDesc(ba.getId()).stream()
            .map(pb -> new EmrPhanHoiDto.PhienBanBenhAnPhanHoi(
                pb.getId(), pb.getSoPhienBan(), pb.getNoiDung(), pb.getNguoiLuu().getHoTen(), pb.getThoiGianLuu()
            )).toList();
        var supplements = banBoSungRepository.findByBenhAnIdOrderByNgayTaoDesc(ba.getId()).stream()
            .map(this::mapBanBoSung).toList();
        return new EmrPhanHoiDto.BenhAnChiTietPhanHoi(
            ba.getId(), ba.getMaBenhAn(), ba.getLuotKham().getId(), ba.getLuotKham().getMaLuotKham(),
            ba.getLuotKham().getNguoiBenh().getHoTen(), ba.getLuotKham().getKhoaPhong().getTenKhoa(),
            ba.getTrangThai(), ba.getNguoiLap().getId(), ba.getNguoiLap().getHoTen(),
            ba.getNguoiDuyet() != null ? ba.getNguoiDuyet().getHoTen() : null,
            ba.getThoiGianTrinh(), ba.getThoiGianKhoa(), ba.getyKienTraLai(), versions, supplements,
            ba.getHashNoiDung(), ba.getPhienBan()
        );
    }

    private String tinhHashBenhAn(BenhAn ba) {
        StringBuilder sb = new StringBuilder();
        sb.append(ba.getMaBenhAn()).append('|').append(ba.getLuotKham().getId()).append('|');
        phienBanRepository.findByBenhAnIdOrderBySoPhienBanDesc(ba.getId()).forEach(pb ->
            sb.append(pb.getSoPhienBan()).append(':').append(pb.getNoiDung()).append(';')
        );
        chanDoanRepository.findByLuotKhamIdOrderByThoiGianGhiDesc(ba.getLuotKham().getId()).forEach(cd ->
            sb.append(cd.getIcd10().getMaICD()).append(':').append(cd.getTrangThai()).append(';')
        );
        return BaoMatHashUtil.sha256Hex(sb.toString());
    }

    private EmrPhanHoiDto.BanBoSungPhanHoi mapBanBoSung(BanBoSung b) {
        return new EmrPhanHoiDto.BanBoSungPhanHoi(
            b.getId(), b.getNoiDung(), b.getLyDo(), b.getNguoiLap().getId(), b.getNguoiLap().getHoTen(),
            b.getTrangThai(), b.getNguoiXacNhan() != null ? b.getNguoiXacNhan().getHoTen() : null,
            b.getThoiGianXacNhan(), b.getLyDoTuChoi()
        );
    }

    private EmrPhanHoiDto.PhieuMuonPhanHoi mapPhieuMuon(PhieuMuonBenhAn p) {
        LocalDate today = LocalDate.now(clock);
        boolean quaHan = p.getTrangThai() == PhieuMuonBenhAn.TrangThai.DANG_MUON
            && p.getHanTra() != null && today.isAfter(p.getHanTra());
        return new EmrPhanHoiDto.PhieuMuonPhanHoi(
            p.getId(), p.getBenhAn().getId(), p.getBenhAn().getMaBenhAn(),
            p.getBenhAn().getLuotKham().getNguoiBenh().getHoTen(),
            p.getNguoiMuon().getId(), p.getNguoiMuon().getHoTen(), p.getLyDoMuon(),
            p.getNgayMuon(), p.getHanTra(), p.getNgayTra(), quaHan, p.getTrangThai(),
            p.getNguoiDuyet() != null ? p.getNguoiDuyet().getHoTen() : null,
            p.getLyDoTuChoi(), p.getHanTraGiaHanDeNghi(), p.getLyDoGiaHan(), p.getTrangThaiGiaHan()
        );
    }

    private EmrPhanHoiDto.QuyenKhanCapPhanHoi mapQuyenKhanCap(QuyenKhanCap q, OffsetDateTime now) {
        return new EmrPhanHoiDto.QuyenKhanCapPhanHoi(
            q.getId(), q.getLuotKham().getId(), q.getLuotKham().getMaLuotKham(),
            q.getLuotKham().getNguoiBenh().getId(), q.getLuotKham().getNguoiBenh().getHoTen(),
            q.getBacSi().getHoTen(), q.getLyDo(), q.getThoiGianCap(), q.getThoiGianHetHan(),
            q.getThoiGianHetHan().isAfter(now), q.isDaHauKiem(),
            q.getNguoiHauKiem() != null ? q.getNguoiHauKiem().getHoTen() : null
        );
    }
}
