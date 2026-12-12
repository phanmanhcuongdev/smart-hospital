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
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.emr.api.dto.EmrPhanHoiDto;
import vn.edu.ptit.smarthms.emr.api.dto.EmrYeuCauDto;
import vn.edu.ptit.smarthms.emr.domain.BenhAn;
import vn.edu.ptit.smarthms.emr.domain.CanhBao;
import vn.edu.ptit.smarthms.emr.domain.ChanDoan;
import vn.edu.ptit.smarthms.emr.domain.ChiDinhCLS;
import vn.edu.ptit.smarthms.emr.domain.DanhMucICD10;
import vn.edu.ptit.smarthms.emr.domain.GoiYMaICD;
import vn.edu.ptit.smarthms.emr.domain.LuotKham;
import vn.edu.ptit.smarthms.emr.domain.NguoiBenh;
import vn.edu.ptit.smarthms.emr.domain.PhienBanBenhAn;
import vn.edu.ptit.smarthms.emr.domain.SinhHieu;
import vn.edu.ptit.smarthms.emr.repository.BenhAnRepository;
import vn.edu.ptit.smarthms.emr.repository.CanhBaoRepository;
import vn.edu.ptit.smarthms.emr.repository.ChanDoanRepository;
import vn.edu.ptit.smarthms.emr.repository.ChiDinhCLSRepository;
import vn.edu.ptit.smarthms.emr.repository.DanhMucICD10Repository;
import vn.edu.ptit.smarthms.emr.repository.GoiYMaICDRepository;
import vn.edu.ptit.smarthms.emr.repository.LuotKhamRepository;
import vn.edu.ptit.smarthms.emr.repository.NguoiBenhRepository;
import vn.edu.ptit.smarthms.emr.repository.PhienBanBenhAnRepository;
import vn.edu.ptit.smarthms.emr.repository.SinhHieuRepository;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.service.NhanSuNenTangService;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.service.NhatKyThamSoDanhMucService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Dịch vụ khám bệnh, sinh hiệu, bệnh sử, chẩn đoán, kết thúc ngoại trú và gợi ý ICD-10 tất định (UC-EMR-01..09, 19, 36)
 */
@Service
public class KhamBenhChanDoanService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private static final Map<String, List<String>> ICD_KEYWORD_MAP = Map.ofEntries(
        Map.entry("J06", List.of("sot", "ho", "viem hong", "viem duong ho hap", "so mui")),
        Map.entry("J18", List.of("viem phoi", "kho tho", "ran am", "sot cao", "ho dam")),
        Map.entry("I10", List.of("tang huyet ap", "huyet ap cao", "chong mat", "nhuc dau")),
        Map.entry("E11", List.of("dai thao duong", "duong huyet", "tieu duong", "khat nuoc")),
        Map.entry("K29", List.of("dau da day", "viem da day", "thuong vi", "o chua", "buon non")),
        Map.entry("J45", List.of("hen", "kho khe", "con kho tho")),
        Map.entry("I25", List.of("dau nguc", "mach vanh", "thieu mau co tim")),
        Map.entry("N39", List.of("tieu buot", "tieu rat", "nhiem khuan tiet nieu")),
        Map.entry("A09", List.of("tieu chay", "dau bung", "di ngoai")),
        Map.entry("R50", List.of("sot", "than nhiet cao"))
    );

    private final LuotKhamRepository luotKhamRepository;
    private final NguoiBenhRepository nguoiBenhRepository;
    private final SinhHieuRepository sinhHieuRepository;
    private final CanhBaoRepository canhBaoRepository;
    private final ChanDoanRepository chanDoanRepository;
    private final ChiDinhCLSRepository chiDinhCLSRepository;
    private final DanhMucICD10Repository icd10Repository;
    private final GoiYMaICDRepository goiYIcdRepository;
    private final BenhAnRepository benhAnRepository;
    private final PhienBanBenhAnRepository phienBanBenhAnRepository;
    private final EmrTraCuuNenTangService traCuuService;
    private final NhanSuNenTangService nhanSuService;
    private final NhatKyThamSoDanhMucService thamSoService;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;
    private final Clock clock;

    public KhamBenhChanDoanService(
        LuotKhamRepository luotKhamRepository,
        NguoiBenhRepository nguoiBenhRepository,
        SinhHieuRepository sinhHieuRepository,
        CanhBaoRepository canhBaoRepository,
        ChanDoanRepository chanDoanRepository,
        ChiDinhCLSRepository chiDinhCLSRepository,
        DanhMucICD10Repository icd10Repository,
        GoiYMaICDRepository goiYIcdRepository,
        BenhAnRepository benhAnRepository,
        PhienBanBenhAnRepository phienBanBenhAnRepository,
        EmrTraCuuNenTangService traCuuService,
        NhanSuNenTangService nhanSuService,
        NhatKyThamSoDanhMucService thamSoService,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService,
        Clock clock
    ) {
        this.luotKhamRepository = luotKhamRepository;
        this.nguoiBenhRepository = nguoiBenhRepository;
        this.sinhHieuRepository = sinhHieuRepository;
        this.canhBaoRepository = canhBaoRepository;
        this.chanDoanRepository = chanDoanRepository;
        this.chiDinhCLSRepository = chiDinhCLSRepository;
        this.icd10Repository = icd10Repository;
        this.goiYIcdRepository = goiYIcdRepository;
        this.benhAnRepository = benhAnRepository;
        this.phienBanBenhAnRepository = phienBanBenhAnRepository;
        this.traCuuService = traCuuService;
        this.nhanSuService = nhanSuService;
        this.thamSoService = thamSoService;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
        this.clock = clock;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lọc danh sách lượt khám theo đúng phạm vi R/K/V/T của người dùng (UC-EMR-01)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<EmrPhanHoiDto.LuotKhamTomTatPhanHoi> danhSachLuotKham(
        String tuKhoa, UUID khoaId, LuotKham.LoaiLuotKham loai, LuotKham.TrangThai trangThai, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-01", "LuotKham", null);
        String kw = ChuanHoaChuoi.khongDau(tuKhoa);
        boolean toanVien = user.coPhamViToanVien("EMR-01");
        boolean theoKhoa = !toanVien && user.coPhamViKhoa("EMR-01", user.khoaPhongId());

        Specification<LuotKham> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> preds = new ArrayList<>();
            if (!toanVien) {
                if (theoKhoa && user.khoaPhongId() != null) {
                    preds.add(cb.equal(root.get("khoaPhong").get("id"), user.khoaPhongId()));
                } else {
                    preds.add(cb.equal(root.get("bacSiPhuTrach").get("id"), user.nhanVienId()));
                }
            } else if (khoaId != null) {
                preds.add(cb.equal(root.get("khoaPhong").get("id"), khoaId));
            }
            if (loai != null) {
                preds.add(cb.equal(root.get("loaiLuotKham"), loai));
            }
            if (trangThai != null) {
                preds.add(cb.equal(root.get("trangThai"), trangThai));
            }
            if (!kw.isEmpty()) {
                var nb = root.join("nguoiBenh");
                preds.add(cb.or(
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("maLuotKham"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, nb.get("maNguoiBenh"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, nb.get("hoTen"), kw)
                ));
            }
            return cb.and(preds.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };

        Page<LuotKham> page = luotKhamRepository.findAll(
            spec,
            PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50), Sort.by(Sort.Direction.DESC, "thoiGianVao"))
        );
        return TrangPhanHoi.tuPage(page.map(traCuuService::mapLuotKham));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Mở lượt khám mới kèm kiểm tra điều kiện hành nghề BS và khởi tạo bệnh án dự thảo (UC-EMR-02, NOI-HR-EMR-01)
     */
    @Transactional
    public EmrPhanHoiDto.LuotKhamTomTatPhanHoi moLuotKham(EmrYeuCauDto.MoLuotKhamYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-02", "LuotKham", null);
        NguoiBenh nb = nguoiBenhRepository.findByIdForUpdate(yeuCau.nguoiBenhId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ người bệnh."));
        if (nb.getTrangThai() != NguoiBenh.TrangThai.HOAT_DONG) {
            throw NgoaiLeHeThong.loiNghiepVu("Hồ sơ người bệnh không ở trạng thái hoạt động.");
        }
        KhoaPhong khoa = nhanSuService.timKhoaPhongTheoId(yeuCau.khoaPhongId());
        if (!khoa.isDangHoatDong()) {
            throw NgoaiLeHeThong.loiNghiepVu("Khoa/Phòng đã ngừng hoạt động.");
        }
        if (luotKhamRepository.existsByNguoiBenhIdAndKhoaPhongIdAndTrangThaiIn(
            nb.getId(), khoa.getId(), List.of(LuotKham.TrangThai.CHO_KHAM, LuotKham.TrangThai.DANG_KHAM,
                LuotKham.TrangThai.CHO_CLS, LuotKham.TrangThai.DA_CHAN_DOAN,
                LuotKham.TrangThai.DANG_DIEU_TRI, LuotKham.TrangThai.VANG))) {
            throw NgoaiLeHeThong.xungDot("Người bệnh đã có lượt khám chưa kết thúc tại khoa/phòng này.");
        }
        nhanSuService.kiemTraBacSiChoLuotKham(yeuCau.bacSiPhuTrachId(), khoa.getId());
        NhanVien bacSi = nhanSuService.timNhanVienTheoId(yeuCau.bacSiPhuTrachId());
        NhanVien nguoiLap = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        OffsetDateTime now = OffsetDateTime.now(clock);
        LuotKham lk = new LuotKham();
        lk.setMaLuotKham(traCuuService.taoMaNgan("LK"));
        lk.setNguoiBenh(nb);
        lk.setKhoaPhong(khoa);
        lk.setBacSiPhuTrach(bacSi);
        lk.setLoaiLuotKham(yeuCau.loaiLuotKham());
        lk.setLyDoDenKham(yeuCau.lyDoDenKham().trim());
        lk.setThoiGianVao(now);
        lk.setTrangThai(yeuCau.loaiLuotKham() == LuotKham.LoaiLuotKham.NOI_TRU
            ? LuotKham.TrangThai.DANG_DIEU_TRI
            : LuotKham.TrangThai.CHO_KHAM);
        lk = luotKhamRepository.save(lk);

        BenhAn ba = new BenhAn();
        ba.setMaBenhAn(traCuuService.taoMaNgan("BA"));
        ba.setLuotKham(lk);
        ba.setTrangThai(BenhAn.TrangThai.NHAP);
        ba.setNguoiLap(bacSi);
        benhAnRepository.save(ba);

        String bhytStatus = Boolean.TRUE.equals(yeuCau.moPhongLoiBhytVneId())
            ? "THAT_BAI_NHAP_TAY_FALLBACK"
            : "DA_NHAN_MO_PHONG";
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "LuotKham",
            lk.getMaLuotKham(), null, Map.of("nguoiBenh", nb.getMaNguoiBenh(), "nguoiMo", nguoiLap.getMaNhanVien(), "bhytVneId", bhytStatus));
        return traCuuService.mapLuotKham(lk);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Cập nhật trạng thái lượt khám (gọi vào khám, vắng, hủy kèm lý do) - UC-EMR-03
     */
    @Transactional
    public EmrPhanHoiDto.LuotKhamTomTatPhanHoi capNhatTrangThai(UUID luotKhamId, EmrYeuCauDto.CapNhatTrangThaiLuotKhamYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-03", luotKhamId, "LuotKham");
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        if (yeuCau.phienBan() != null && !yeuCau.phienBan().equals(lk.getPhienBan())) {
            throw NgoaiLeHeThong.xungDot("Lượt khám đã được cập nhật bởi người dùng khác. Vui lòng tải lại trang.");
        }
        if (yeuCau.trangThaiMoi() == LuotKham.TrangThai.DA_HUY) {
            if (yeuCau.lyDoHuy() == null || yeuCau.lyDoHuy().isBlank()) {
                throw NgoaiLeHeThong.loiNghiepVu("Bắt buộc nhập lý do khi hủy lượt khám.");
            }
            lk.setLyDoHuy(yeuCau.lyDoHuy().trim());
        }
        LuotKham.TrangThai cu = lk.getTrangThai();
        lk.setTrangThai(yeuCau.trangThaiMoi());
        lk = luotKhamRepository.save(lk);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "LuotKham",
            lk.getMaLuotKham(), Map.of("trangThai", cu.name()), Map.of("trangThai", lk.getTrangThai().name()));
        return traCuuService.mapLuotKham(lk);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ghi sinh hiệu và tự phát cảnh báo sinh hiệu bất thường (hạn 10 phút UC-EMR-25) - UC-EMR-04
     */
    @Transactional
    public EmrPhanHoiDto.SinhHieuPhanHoi ghiSinhHieu(UUID luotKhamId, EmrYeuCauDto.GhiSinhHieuYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-04", luotKhamId, "SinhHieu");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        kiemTraNguongSinhLySinhHieu(yeuCau);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        NhanVien nguoiDo = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        OffsetDateTime now = OffsetDateTime.now(clock);

        if (yeuCau.thayTheSinhHieuId() != null) {
            SinhHieu cu = sinhHieuRepository.findById(yeuCau.thayTheSinhHieuId())
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lần đo sinh hiệu cần nhập lại."));
            if (!cu.getLuotKham().getId().equals(luotKhamId)) {
                throw NgoaiLeHeThong.loiNghiepVu("Bản ghi sinh hiệu không thuộc lượt khám này.");
            }
            if (yeuCau.lyDoNhapLai() == null || yeuCau.lyDoNhapLai().isBlank()) {
                throw NgoaiLeHeThong.loiNghiepVu("Vui lòng nhập lý do nhập lại sinh hiệu.");
            }
            cu.setHopLe(false);
            cu.setLyDoNhapLai(yeuCau.lyDoNhapLai().trim());
            sinhHieuRepository.save(cu);
        }

        SinhHieu sh = new SinhHieu();
        sh.setLuotKham(lk);
        sh.setThoiGianDo(now);
        sh.setMach(yeuCau.mach());
        sh.setNhietDo(yeuCau.nhietDo());
        sh.setHuyetApTamThu(yeuCau.huyetApTamThu());
        sh.setHuyetApTamTruong(yeuCau.huyetApTamTruong());
        sh.setNhipTho(yeuCau.nhipTho());
        sh.setSpO2(yeuCau.spO2());
        sh.setCanNang(yeuCau.canNang());
        sh.setChieuCao(yeuCau.chieuCao());
        sh.setNguoiDo(nguoiDo);
        sh.setNguon(yeuCau.nguon() != null ? yeuCau.nguon() : SinhHieu.Nguon.NHAP_TAY);
        sh.setHopLe(true);
        sh = sinhHieuRepository.save(sh);

        phatCanhBaoSinhHieuNeuBatThuong(lk, sh, now);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "SinhHieu",
            lk.getMaLuotKham(), null, Map.of("nguon", sh.getNguon().name()));
        return mapSinhHieu(sh);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem diễn biến sinh hiệu theo thời gian đo (UC-EMR-05)
     */
    @Transactional(readOnly = true)
    public List<EmrPhanHoiDto.SinhHieuPhanHoi> xemDienBienSinhHieu(UUID luotKhamId) {
        traCuuService.taiLuotKhamVaKiemTra("EMR-05", luotKhamId, "SinhHieu");
        return sinhHieuRepository.findByLuotKhamIdOrderByThoiGianDoDesc(luotKhamId)
            .stream().map(this::mapSinhHieu).toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lưu bệnh sử và kết quả khám thành phiên bản mới trong tblPhienBanBenhAn (UC-EMR-06)
     */
    @Transactional
    public EmrPhanHoiDto.PhienBanBenhAnPhanHoi luuBenhSuKham(UUID luotKhamId, EmrYeuCauDto.LuuBenhSuKhamYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-06", luotKhamId, "BenhAn");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        NhanVien nguoiLuu = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        BenhAn ba = layHoacTaoBenhAn(lk, nguoiLuu);
        if (ba.getTrangThai() == BenhAn.TrangThai.DA_KHOA) {
            throw NgoaiLeHeThong.loiNghiepVu("Bệnh án đã khóa theo Thông tư 13/2025. Vui lòng lập bản bổ sung (UC-EMR-31).");
        }

        if (lk.getTrangThai() == LuotKham.TrangThai.CHO_KHAM) {
            lk.setTrangThai(LuotKham.TrangThai.DANG_KHAM);
            luotKhamRepository.save(lk);
        }

        int nextVer = phienBanBenhAnRepository.countByBenhAnId(ba.getId()) + 1;
        Map<String, Object> noiDung = new LinkedHashMap<>();
        noiDung.put("lyDoVaoVien", yeuCau.lyDoVaoVien() != null ? yeuCau.lyDoVaoVien() : lk.getLyDoDenKham());
        noiDung.put("benhSu", yeuCau.benhSu().trim());
        noiDung.put("tienSuBanThan", yeuCau.tienSuBanThan());
        noiDung.put("tienSuGiaDinh", yeuCau.tienSuGiaDinh());
        noiDung.put("khamToanThan", yeuCau.khamToanThan());
        noiDung.put("khamBoPhan", yeuCau.khamBoPhan());
        noiDung.put("tomTatLamSang", yeuCau.tomTatLamSang());

        PhienBanBenhAn pb = new PhienBanBenhAn();
        pb.setBenhAn(ba);
        pb.setSoPhienBan(nextVer);
        pb.setNoiDung(noiDung);
        pb.setNguoiLuu(nguoiLuu);
        pb.setThoiGianLuu(OffsetDateTime.now(VN_ZONE));
        pb = phienBanBenhAnRepository.save(pb);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "BenhAn",
            ba.getMaBenhAn(), null, Map.of("phienBan", nextVer));
        return new EmrPhanHoiDto.PhienBanBenhAnPhanHoi(
            pb.getId(), pb.getSoPhienBan(), pb.getNoiDung(), nguoiLuu.getHoTen(), pb.getThoiGianLuu()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ghi chẩn đoán gắn mã ICD-10 ở trạng thái Sơ bộ (UC-EMR-07)
     */
    @Transactional
    public EmrPhanHoiDto.ChanDoanPhanHoi ghiChanDoan(UUID luotKhamId, EmrYeuCauDto.GhiChanDoanYeuCau yeuCau) {
        traCuuService.taiLuotKhamVaKiemTra("EMR-07", luotKhamId, "ChanDoan");
        LuotKham lk = luotKhamRepository.findWithDetailsByIdForUpdate(luotKhamId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lượt khám."));
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "ghi chẩn đoán ICD-10");
        DanhMucICD10 icd = icd10Repository.findById(yeuCau.icd10Id())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy mã ICD-10."));
        if (yeuCau.loaiChanDoan() == ChanDoan.LoaiChanDoan.CHINH
            && chanDoanRepository.existsByLuotKhamIdAndLoaiChanDoanAndTrangThaiNot(
                lk.getId(), ChanDoan.LoaiChanDoan.CHINH, ChanDoan.TrangThai.DA_HUY)) {
            throw NgoaiLeHeThong.xungDot(
                "Lượt khám đã có chẩn đoán chính còn hiệu lực. Hãy hủy chẩn đoán cũ theo luồng hợp lệ trước khi ghi chẩn đoán chính mới."
            );
        }
        NhanVien bacSi = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        ChanDoan cd = new ChanDoan();
        cd.setLuotKham(lk);
        cd.setIcd10(icd);
        cd.setLoaiChanDoan(yeuCau.loaiChanDoan());
        cd.setTrangThai(ChanDoan.TrangThai.SO_BO);
        cd.setGhiChu(yeuCau.ghiChu());
        cd.setThoiGianGhi(OffsetDateTime.now(VN_ZONE));
        cd.setBacSi(bacSi);
        cd = chanDoanRepository.save(cd);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "ChanDoan",
            lk.getMaLuotKham(), null, Map.of("maICD", icd.getMaICD(), "loai", yeuCau.loaiChanDoan().name()));
        return mapChanDoan(cd);
    }

    @Transactional
    public EmrPhanHoiDto.ChanDoanPhanHoi huyChanDoan(UUID chanDoanId, EmrYeuCauDto.HuyChanDoanYeuCau yeuCau) {
        ChanDoan cd = chanDoanRepository.findById(chanDoanId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy chẩn đoán."));
        UUID luotKhamId = cd.getLuotKham().getId();
        traCuuService.taiLuotKhamVaKiemTra("EMR-07", luotKhamId, "ChanDoan");
        LuotKham lk = luotKhamRepository.findWithDetailsByIdForUpdate(luotKhamId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lượt khám."));
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "hủy chẩn đoán");
        if (cd.getLoaiChanDoan() != ChanDoan.LoaiChanDoan.CHINH) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ được đổi chẩn đoán chính bằng luồng hủy có lưu lý do.");
        }
        if (cd.getTrangThai() == ChanDoan.TrangThai.DA_HUY) {
            throw NgoaiLeHeThong.xungDot("Chẩn đoán đã được hủy trước đó.");
        }
        ChanDoan.TrangThai oldStatus = cd.getTrangThai();
        cd.setTrangThai(ChanDoan.TrangThai.DA_HUY);
        String oldNote = cd.getGhiChu() == null ? "" : cd.getGhiChu().trim();
        cd.setGhiChu((oldNote.isBlank() ? "" : oldNote + "\n") + "Lý do hủy: " + yeuCau.lyDo().trim());
        cd = chanDoanRepository.save(cd);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "ChanDoan",
            lk.getMaLuotKham(), Map.of("trangThai", oldStatus.name()), Map.of("trangThai", "DA_HUY", "lyDo", yeuCau.lyDo().trim()));
        return mapChanDoan(cd);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận chẩn đoán chính thức và cập nhật trạng thái lượt khám (UC-EMR-08, NOI-HR-EMR-01)
     */
    @Transactional
    public EmrPhanHoiDto.ChanDoanPhanHoi xacNhanChanDoan(UUID chanDoanId) {
        ChanDoan cd = chanDoanRepository.findById(chanDoanId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy chẩn đoán."));
        UUID luotKhamId = cd.getLuotKham().getId();
        traCuuService.taiLuotKhamVaKiemTra("EMR-08", luotKhamId, "ChanDoan");
        LuotKham lk = luotKhamRepository.findWithDetailsByIdForUpdate(luotKhamId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lượt khám."));
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "xác nhận chẩn đoán");

        if (cd.getLoaiChanDoan() == ChanDoan.LoaiChanDoan.CHINH
            && chanDoanRepository.existsByLuotKhamIdAndLoaiChanDoanAndTrangThaiNotAndIdNot(
                lk.getId(), ChanDoan.LoaiChanDoan.CHINH, ChanDoan.TrangThai.DA_HUY, cd.getId())) {
            throw NgoaiLeHeThong.xungDot(
                "Lượt khám đã có chẩn đoán chính khác còn hiệu lực. Hãy xử lý chẩn đoán chính hiện tại trước."
            );
        }

        cd.setTrangThai(ChanDoan.TrangThai.XAC_DINH);
        cd = chanDoanRepository.save(cd);
        if (lk.getTrangThai() == LuotKham.TrangThai.DANG_KHAM || lk.getTrangThai() == LuotKham.TrangThai.CHO_CLS) {
            lk.setTrangThai(LuotKham.TrangThai.DA_CHAN_DOAN);
            luotKhamRepository.save(lk);
        }
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "ChanDoan",
            lk.getMaLuotKham(), null, Map.of("maICD", cd.getIcd10().getMaICD(), "trangThai", "XAC_DINH"));
        return mapChanDoan(cd);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem lịch sử khám của người bệnh kèm kiểm tra phạm vi R/K/V/T và ghi dấu vết xem hồ sơ (UC-EMR-09)
     */
    @Transactional
    public List<EmrPhanHoiDto.LuotKhamTomTatPhanHoi> xemLichSuKhamNguoiBenh(UUID nguoiBenhId) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-09", "LichSuKham", nguoiBenhId.toString());
        List<LuotKham> list = luotKhamRepository.findByNguoiBenhIdOrderByThoiGianVaoDesc(nguoiBenhId);
        List<LuotKham> filtered = list.stream().filter(lk ->
            user.coPhamViToanVien("EMR-09")
                || user.coPhamViKhoa("EMR-09", lk.getKhoaPhong().getId())
                || (user.coPhamViRieng("EMR-09") && user.nhanVienId().equals(lk.getBacSiPhuTrach().getId()))
                || user.coQuyenKhanCap("EMR-09", nguoiBenhId)
        ).toList();
        if (!list.isEmpty() && filtered.isEmpty()) {
            throw NgoaiLeHeThong.khongCoQuyen("Bạn không được phép xem lịch sử khám ngoài phạm vi phụ trách hoặc chưa mở hồ sơ khẩn cấp.");
        }
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.XEM, "HoSoNguoiBenh",
            nguoiBenhId.toString(), null, Map.of("soLuot", filtered.size()));
        return filtered.stream().map(traCuuService::mapLuotKham).toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kết thúc lượt khám ngoại trú sau khi đã có chẩn đoán và đồng bộ adapter BIL/APT tối thiểu (UC-EMR-19)
     */
    @Transactional
    public EmrPhanHoiDto.LuotKhamTomTatPhanHoi ketThucLuotKham(UUID luotKhamId, EmrYeuCauDto.KetThucLuotKhamYeuCau yeuCau) {
        traCuuService.taiLuotKhamVaKiemTra("EMR-19", luotKhamId, "LuotKham");
        LuotKham lk = luotKhamRepository.findWithDetailsByIdForUpdate(luotKhamId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lượt khám."));
        if (lk.getTrangThai() == LuotKham.TrangThai.HOAN_THANH) {
            return traCuuService.mapLuotKham(lk);
        }
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        if (lk.getLoaiLuotKham() != LuotKham.LoaiLuotKham.NGOAI_TRU) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ lượt khám ngoại trú mới kết thúc theo UC-EMR-19.");
        }
        boolean hasPrimaryDx = chanDoanRepository.existsByLuotKhamIdAndLoaiChanDoanAndTrangThai(
            luotKhamId, ChanDoan.LoaiChanDoan.CHINH, ChanDoan.TrangThai.XAC_DINH
        );
        if (!hasPrimaryDx) {
            throw NgoaiLeHeThong.loiNghiepVu("Cần có ít nhất 1 chẩn đoán chính ở trạng thái Đã xác định (XAC_DINH) trước khi kết thúc lượt khám.");
        }
        lk.setKetLuan(yeuCau.ketLuan().trim());
        lk.setHenTaiKham(yeuCau.henTaiKham());
        lk.setThoiGianKetThuc(OffsetDateTime.now(VN_ZONE));
        lk.setTrangThai(LuotKham.TrangThai.HOAN_THANH);
        if ("CHUA_TAO".equals(lk.getBilTrangThaiDongBo())) {
            Map<String, Object> bil = new LinkedHashMap<>();
            bil.put("eventId", lk.getId() + ":BIL"); bil.put("luotKhamId", lk.getId().toString());
            bil.put("maLuotKham", lk.getMaLuotKham()); bil.put("nguoiBenhId", lk.getNguoiBenh().getId().toString());
            bil.put("khoaPhongId", lk.getKhoaPhong().getId().toString()); bil.put("ketLuan", lk.getKetLuan());
            bil.put("thoiGianKetThuc", lk.getThoiGianKetThuc().toString());
            List<Map<String, Object>> dichVuHoanThanh = chiDinhCLSRepository.findByLuotKhamIdOrderByNgayTaoDesc(luotKhamId).stream()
                .filter(cd -> cd.getTrangThai() == ChiDinhCLS.TrangThai.HOAN_THANH)
                .map(cd -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("chiDinhId", cd.getId().toString()); item.put("maChiDinh", cd.getMaChiDinh());
                    item.put("maDichVu", cd.getDichVu().getMaDichVu()); item.put("tenDichVu", cd.getDichVu().getTenDichVu());
                    item.put("nhomDichVu", cd.getDichVu().getNhomDichVu().name());
                    item.put("khoaThucHienId", cd.getKhoaThucHien().getId().toString());
                    return item;
                }).toList();
            bil.put("dichVuHoanThanh", dichVuHoanThanh);
            lk.setBilPayload(bil); lk.setBilTrangThaiDongBo("CHO_GUI");
        }
        if ("CHUA_TAO".equals(lk.getAptTrangThaiDongBo())) {
            Map<String, Object> apt = new LinkedHashMap<>();
            apt.put("eventId", lk.getId() + ":APT"); apt.put("luotKhamId", lk.getId().toString());
            apt.put("maLuotKham", lk.getMaLuotKham()); apt.put("nguoiBenhId", lk.getNguoiBenh().getId().toString());
            apt.put("ngayHenTaiKham", lk.getHenTaiKham() != null ? lk.getHenTaiKham().toString() : null);
            apt.put("khoaPhongId", lk.getKhoaPhong().getId().toString());
            lk.setAptPayload(apt); lk.setAptTrangThaiDongBo("CHO_GUI");
        }
        lk = luotKhamRepository.save(lk);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "LuotKham",
            lk.getMaLuotKham(), null, Map.of("trangThai", "HOAN_THANH", "bil", lk.getBilTrangThaiDongBo(), "apt", lk.getAptTrangThaiDongBo()));
        return traCuuService.mapLuotKham(lk);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Gợi ý mã ICD-10 tất định bằng luật/từ khóa từ bệnh sử lâm sàng (UC-EMR-36, TD-ISS-05)
     */
    @Transactional
    public List<EmrPhanHoiDto.GoiYIcdPhanHoi> goiYIcd10(UUID luotKhamId, EmrYeuCauDto.GoiYIcdYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-36", luotKhamId, "GoiYMaICD");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        String normText = ChuanHoaChuoi.khongDau(yeuCau.vanBanLamSang());
        if (normText == null) {
            normText = "";
        }

        double minConfidence = thamSoService.layThamSoSoThuc("DO_TIN_CAY_AI_TOI_THIEU", BigDecimal.valueOf(0.70))
            .doubleValue();

        List<DanhMucICD10> allIcd = icd10Repository.findByDangDungTrue();
        List<ScoredIcd> scored = new ArrayList<>();
        for (DanhMucICD10 icd : allIcd) {
            double score = tinhDiemIcdTatDinh(normText, icd);
            if (score >= minConfidence) {
                scored.add(new ScoredIcd(icd, Math.min(0.98, score)));
            }
        }
        scored.sort(Comparator.comparingDouble(ScoredIcd::score).reversed()
            .thenComparing(s -> s.icd().getMaICD()));

        List<GoiYMaICD> saved = new ArrayList<>();
        OffsetDateTime now = OffsetDateTime.now(clock);
        for (int i = 0; i < Math.min(5, scored.size()); i++) {
            ScoredIcd item = scored.get(i);
            GoiYMaICD gy = new GoiYMaICD();
            gy.setLuotKham(lk);
            gy.setIcd10(item.icd());
            gy.setThuTu(i + 1);
            gy.setMucTinCay(BigDecimal.valueOf(item.score()).setScale(2, RoundingMode.HALF_UP));
            gy.setDuocChon(false);
            gy.setThoiGian(now);
            saved.add(goiYIcdRepository.save(gy));
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "GoiYMaICD",
            lk.getMaLuotKham(), null, Map.of("soGoiY", saved.size(), "nguong", minConfidence, "cheDo", "TAT_DINH_MO_PHONG"));

        return saved.stream().map(g -> new EmrPhanHoiDto.GoiYIcdPhanHoi(
            g.getId(), g.getIcd10().getId(), g.getIcd10().getMaICD(), g.getIcd10().getTenBenh(),
            g.getThuTu(), g.getMucTinCay(), g.isDuocChon(),
            "Gợi ý tất định từ luật từ khóa lâm sàng — Bác sĩ bắt buộc tự xác nhận trước khi dùng"
        )).toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đánh dấu bác sĩ đã chọn gợi ý ICD-10 từ UC-EMR-36 và chuyển sang chẩn đoán sơ bộ
     */
    @Transactional
    public EmrPhanHoiDto.ChanDoanPhanHoi chonGoiYIcd10(UUID goiYId) {
        GoiYMaICD gy = goiYIcdRepository.findById(goiYId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy gợi ý mã ICD-10."));
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-07", gy.getLuotKham().getId(), "GoiYMaICD");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        NhanVien bacSi = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        gy.setDuocChon(true);
        gy.setNguoiXacNhan(bacSi);
        goiYIcdRepository.save(gy);

        return ghiChanDoan(lk.getId(), new EmrYeuCauDto.GhiChanDoanYeuCau(
            gy.getIcd10().getId(), ChanDoan.LoaiChanDoan.CHINH, "Chọn từ gợi ý ICD-10 tất định (UC-EMR-36)"
        ));
    }

    private double tinhDiemIcdTatDinh(String normText, DanhMucICD10 icd) {
        if (normText.isBlank()) {
            return 0.0;
        }
        int kwHits = 0;
        int tokenHits = 0;
        String code = icd.getMaICD() != null ? icd.getMaICD().toUpperCase() : "";
        for (Map.Entry<String, List<String>> entry : ICD_KEYWORD_MAP.entrySet()) {
            if (code.startsWith(entry.getKey())) {
                for (String kw : entry.getValue()) {
                    if (normText.contains(kw)) {
                        kwHits++;
                    }
                }
            }
        }
        String normName = ChuanHoaChuoi.khongDau(icd.getTenBenh());
        if (normName != null) {
            for (String token : normName.split("\\s+")) {
                if (token.length() >= 4 && normText.contains(token)) {
                    tokenHits++;
                }
            }
        }
        if (kwHits == 0 && tokenHits < 2) {
            return 0.0;
        }
        return Math.min(0.98, 0.45 + kwHits * 0.25 + tokenHits * 0.12);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Từ chối số đo ngoài khoảng sinh lý trước khi lưu/thay thế nhưng vẫn để cảnh báo cho số bất thường hợp lý (B3)
     */
    private void kiemTraNguongSinhLySinhHieu(EmrYeuCauDto.GhiSinhHieuYeuCau y) {
        if (y.mach() != null && (y.mach() < 25 || y.mach() > 250)) {
            throw NgoaiLeHeThong.loiNghiepVu("Mạch phải nằm trong khoảng đo sinh lý 25–250 lần/phút.");
        }
        if (y.nhietDo() != null && (y.nhietDo().compareTo(BigDecimal.valueOf(25)) < 0
            || y.nhietDo().compareTo(BigDecimal.valueOf(45)) > 0)) {
            throw NgoaiLeHeThong.loiNghiepVu("Nhiệt độ phải nằm trong khoảng đo sinh lý 25–45 °C.");
        }
        if ((y.huyetApTamThu() == null) != (y.huyetApTamTruong() == null)) {
            throw NgoaiLeHeThong.loiNghiepVu("Phải nhập đồng thời huyết áp tâm thu và tâm trương.");
        }
        if (y.huyetApTamThu() != null && (y.huyetApTamThu() < 40 || y.huyetApTamThu() > 300
            || y.huyetApTamTruong() < 20 || y.huyetApTamTruong() > 200
            || y.huyetApTamThu() <= y.huyetApTamTruong())) {
            throw NgoaiLeHeThong.loiNghiepVu("Huyết áp phải trong khoảng đo sinh lý và tâm thu phải lớn hơn tâm trương.");
        }
        if (y.nhipTho() != null && (y.nhipTho() < 4 || y.nhipTho() > 80)) {
            throw NgoaiLeHeThong.loiNghiepVu("Nhịp thở phải nằm trong khoảng đo sinh lý 4–80 lần/phút.");
        }
        if (y.spO2() != null && (y.spO2() < 50 || y.spO2() > 100)) {
            throw NgoaiLeHeThong.loiNghiepVu("SpO₂ phải nằm trong khoảng đo được 50–100%.");
        }
        if (y.canNang() != null && (y.canNang().compareTo(BigDecimal.valueOf(0.2)) < 0
            || y.canNang().compareTo(BigDecimal.valueOf(500)) > 0)) {
            throw NgoaiLeHeThong.loiNghiepVu("Cân nặng phải nằm trong khoảng đo sinh lý 0,2–500 kg.");
        }
        if (y.chieuCao() != null && (y.chieuCao().compareTo(BigDecimal.valueOf(20)) < 0
            || y.chieuCao().compareTo(BigDecimal.valueOf(250)) > 0)) {
            throw NgoaiLeHeThong.loiNghiepVu("Chiều cao phải nằm trong khoảng đo sinh lý 20–250 cm.");
        }
    }

    private void phatCanhBaoSinhHieuNeuBatThuong(LuotKham lk, SinhHieu sh, OffsetDateTime now) {
        List<String> anomalies = new ArrayList<>();
        boolean critical = false;
        if (sh.getNhietDo() != null && (sh.getNhietDo().doubleValue() >= 39.0 || sh.getNhietDo().doubleValue() < 35.0)) {
            anomalies.add("Nhiệt độ " + sh.getNhietDo() + "°C");
            if (sh.getNhietDo().doubleValue() >= 40.0 || sh.getNhietDo().doubleValue() < 34.5) critical = true;
        }
        if (sh.getSpO2() != null && sh.getSpO2() < 92) {
            anomalies.add("SpO2 " + sh.getSpO2() + "%");
            if (sh.getSpO2() < 88) critical = true;
        }
        if (sh.getHuyetApTamThu() != null && (sh.getHuyetApTamThu() >= 180 || sh.getHuyetApTamThu() < 90)) {
            anomalies.add("HA tâm thu " + sh.getHuyetApTamThu() + " mmHg");
            critical = true;
        }
        if (sh.getMach() != null && (sh.getMach() >= 130 || sh.getMach() < 45)) {
            anomalies.add("Mạch " + sh.getMach() + " l/ph");
            if (sh.getMach() >= 145 || sh.getMach() < 40) critical = true;
        }
        if (sh.getNhipTho() != null && (sh.getNhipTho() >= 30 || sh.getNhipTho() < 10)) {
            anomalies.add("Nhịp thở " + sh.getNhipTho() + " l/ph");
        }
        if (anomalies.isEmpty()) return;

        CanhBao cb = new CanhBao();
        cb.setLuotKham(lk);
        cb.setLoaiCanhBao(CanhBao.LoaiCanhBao.SINH_HIEU);
        cb.setMucDo(critical ? CanhBao.MucDo.NGUY_KICH : CanhBao.MucDo.CAO);
        cb.setChiSoVuotNguong(String.join("; ", anomalies));
        cb.setNguongCanhBao("Nhiệt độ 35–38.9°C, SpO2 ≥ 92%, HATT 90–179, Mạch 45–129");
        cb.setThoiGianPhat(now);
        cb.setTrangThai(CanhBao.TrangThai.CHO_XAC_NHAN);
        cb.setSinhHieu(sh);
        cb.setCanBacSi(true);
        canhBaoRepository.save(cb);
    }

    private BenhAn layHoacTaoBenhAn(LuotKham lk, NhanVien nguoiLap) {
        return benhAnRepository.findByLuotKhamId(lk.getId()).orElseGet(() -> {
            BenhAn ba = new BenhAn();
            ba.setMaBenhAn(traCuuService.taoMaNgan("BA"));
            ba.setLuotKham(lk);
            ba.setTrangThai(BenhAn.TrangThai.NHAP);
            ba.setNguoiLap(nguoiLap);
            return benhAnRepository.save(ba);
        });
    }

    private EmrPhanHoiDto.SinhHieuPhanHoi mapSinhHieu(SinhHieu s) {
        return new EmrPhanHoiDto.SinhHieuPhanHoi(
            s.getId(), s.getThoiGianDo(), s.getMach(), s.getNhietDo(),
            s.getHuyetApTamThu(), s.getHuyetApTamTruong(), s.getNhipTho(), s.getSpO2(),
            s.getCanNang(), s.getChieuCao(),
            s.getNguoiDo() != null ? s.getNguoiDo().getHoTen() : null,
            s.getNguon(), s.isHopLe(), s.getLyDoNhapLai()
        );
    }

    private EmrPhanHoiDto.ChanDoanPhanHoi mapChanDoan(ChanDoan c) {
        return new EmrPhanHoiDto.ChanDoanPhanHoi(
            c.getId(), c.getIcd10().getId(), c.getIcd10().getMaICD(), c.getIcd10().getTenBenh(),
            c.getLoaiChanDoan(), c.getTrangThai(), c.getGhiChu(), c.getThoiGianGhi(),
            c.getBacSi().getHoTen()
        );
    }

    private record ScoredIcd(DanhMucICD10 icd, double score) {}
}
