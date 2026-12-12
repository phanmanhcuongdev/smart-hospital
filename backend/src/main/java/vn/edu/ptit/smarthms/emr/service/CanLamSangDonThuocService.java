package vn.edu.ptit.smarthms.emr.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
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
import vn.edu.ptit.smarthms.common.util.BaoMatHashUtil;
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.emr.api.dto.EmrPhanHoiDto;
import vn.edu.ptit.smarthms.emr.api.dto.EmrYeuCauDto;
import vn.edu.ptit.smarthms.emr.domain.CanhBao;
import vn.edu.ptit.smarthms.emr.domain.ChiDinhCLS;
import vn.edu.ptit.smarthms.emr.domain.DiUng;
import vn.edu.ptit.smarthms.emr.domain.DichVu;
import vn.edu.ptit.smarthms.emr.domain.DonThuoc;
import vn.edu.ptit.smarthms.emr.domain.DongThuoc;
import vn.edu.ptit.smarthms.emr.domain.KetQuaCLS;
import vn.edu.ptit.smarthms.emr.domain.LuotKham;
import vn.edu.ptit.smarthms.emr.domain.Thuoc;
import vn.edu.ptit.smarthms.emr.repository.CanhBaoRepository;
import vn.edu.ptit.smarthms.emr.repository.ChiDinhCLSRepository;
import vn.edu.ptit.smarthms.emr.repository.DiUngRepository;
import vn.edu.ptit.smarthms.emr.repository.DichVuRepository;
import vn.edu.ptit.smarthms.emr.repository.DonThuocRepository;
import vn.edu.ptit.smarthms.emr.repository.DongThuocRepository;
import vn.edu.ptit.smarthms.emr.repository.KetQuaCLSRepository;
import vn.edu.ptit.smarthms.emr.repository.LoThuocRepository;
import vn.edu.ptit.smarthms.emr.repository.LuotKhamRepository;
import vn.edu.ptit.smarthms.emr.repository.ThuocRepository;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.service.NhanSuNenTangService;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.repository.GanVaiTroRepository;
import vn.edu.ptit.smarthms.sys.service.NhatKyThamSoDanhMucService;
import vn.edu.ptit.smarthms.sys.service.XacThucService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Dịch vụ cận lâm sàng, cảnh báo nguy kịch/sinh hiệu và đơn thuốc ngoại trú (UC-EMR-10..18, 25)
 */
@Service
public class CanLamSangDonThuocService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final ChiDinhCLSRepository chiDinhRepository;
    private final KetQuaCLSRepository ketQuaRepository;
    private final CanhBaoRepository canhBaoRepository;
    private final DonThuocRepository donThuocRepository;
    private final DongThuocRepository dongThuocRepository;
    private final DichVuRepository dichVuRepository;
    private final ThuocRepository thuocRepository;
    private final LoThuocRepository loThuocRepository;
    private final DiUngRepository diUngRepository;
    private final LuotKhamRepository luotKhamRepository;
    private final ThongBaoRepository thongBaoRepository;
    private final GanVaiTroRepository ganVaiTroRepository;
    private final EmrTraCuuNenTangService traCuuService;
    private final NhanSuNenTangService nhanSuService;
    private final NhatKyThamSoDanhMucService thamSoService;
    private final XacThucService xacThucService;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;
    private final Clock clock;

    public CanLamSangDonThuocService(
        ChiDinhCLSRepository chiDinhRepository,
        KetQuaCLSRepository ketQuaRepository,
        CanhBaoRepository canhBaoRepository,
        DonThuocRepository donThuocRepository,
        DongThuocRepository dongThuocRepository,
        DichVuRepository dichVuRepository,
        ThuocRepository thuocRepository,
        LoThuocRepository loThuocRepository,
        DiUngRepository diUngRepository,
        LuotKhamRepository luotKhamRepository,
        ThongBaoRepository thongBaoRepository,
        GanVaiTroRepository ganVaiTroRepository,
        EmrTraCuuNenTangService traCuuService,
        NhanSuNenTangService nhanSuService,
        NhatKyThamSoDanhMucService thamSoService,
        XacThucService xacThucService,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService,
        Clock clock
    ) {
        this.chiDinhRepository = chiDinhRepository;
        this.ketQuaRepository = ketQuaRepository;
        this.canhBaoRepository = canhBaoRepository;
        this.donThuocRepository = donThuocRepository;
        this.dongThuocRepository = dongThuocRepository;
        this.dichVuRepository = dichVuRepository;
        this.thuocRepository = thuocRepository;
        this.loThuocRepository = loThuocRepository;
        this.diUngRepository = diUngRepository;
        this.luotKhamRepository = luotKhamRepository;
        this.thongBaoRepository = thongBaoRepository;
        this.ganVaiTroRepository = ganVaiTroRepository;
        this.traCuuService = traCuuService;
        this.nhanSuService = nhanSuService;
        this.thamSoService = thamSoService;
        this.xacThucService = xacThucService;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
        this.clock = clock;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tạo chỉ định cận lâm sàng cho lượt khám và đồng bộ adapter mô phỏng LIS/PACS (UC-EMR-10)
     */
    @Transactional
    public EmrPhanHoiDto.ChiDinhClsPhanHoi taoChiDinh(UUID luotKhamId, EmrYeuCauDto.TaoChiDinhClsYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-10", luotKhamId, "ChiDinhCLS");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "tạo chỉ định cận lâm sàng");

        DichVu dv = dichVuRepository.findById(yeuCau.dichVuId())
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy dịch vụ kỹ thuật."));
        KhoaPhong khoaCls = nhanSuService.timKhoaPhongTheoId(yeuCau.khoaThucHienId());
        NhanVien bacSi = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        boolean loiKetNoi = Boolean.TRUE.equals(yeuCau.moPhongLoiKetNoi());
        OffsetDateTime now = OffsetDateTime.now(clock);
        ChiDinhCLS cd = new ChiDinhCLS();
        cd.setMaChiDinh(traCuuService.taoMaNgan("CLS"));
        cd.setLuotKham(lk);
        cd.setDichVu(dv);
        cd.setKhoaThucHien(khoaCls);
        cd.setLoaiChiDinh(yeuCau.loaiChiDinh());
        cd.setBacSiChiDinh(bacSi);
        if (loiKetNoi) {
            cd.setTrangThai(ChiDinhCLS.TrangThai.NHAP);
            cd.setTrangThaiLienThong("THAT_BAI");
        } else if (Boolean.TRUE.equals(yeuCau.guiNgay())) {
            cd.setTrangThai(ChiDinhCLS.TrangThai.DA_GUI);
            cd.setThoiGianGui(now);
            cd.setTrangThaiLienThong("DANG_CHO_XU_LY");
            if (lk.getTrangThai() == LuotKham.TrangThai.DANG_KHAM || lk.getTrangThai() == LuotKham.TrangThai.CHO_KHAM) {
                lk.setTrangThai(LuotKham.TrangThai.CHO_CLS);
                luotKhamRepository.save(lk);
            }
        } else {
            cd.setTrangThai(ChiDinhCLS.TrangThai.NHAP);
            cd.setTrangThaiLienThong("CHUA_KET_NOI");
        }
        cd = chiDinhRepository.save(cd);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "ChiDinhCLS",
            cd.getMaChiDinh(), null, Map.of("dichVu", dv.getMaDichVu(), "trangThai", cd.getTrangThai().name(), "lienThong", cd.getTrangThaiLienThong()));
        return mapChiDinh(cd);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Chuyển chỉ định CLS gặp lỗi kết nối LIS/PACS sang luồng tiếp nhận/nhập tay fallback (UC-EMR-10, TD-ISS-05)
     */
    @Transactional
    public EmrPhanHoiDto.ChiDinhClsPhanHoi chuyenFallbackChiDinh(UUID chiDinhId) {
        ChiDinhCLS cd = chiDinhRepository.findWithDetailsById(chiDinhId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy chỉ định CLS."));
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-10", cd.getLuotKham().getId(), "ChiDinhCLS");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();

        if (cd.getTrangThai() == ChiDinhCLS.TrangThai.DA_HUY || cd.getTrangThai() == ChiDinhCLS.TrangThai.HOAN_THANH) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ định đã hoàn thành hoặc bị hủy, không thể kích hoạt fallback.");
        }
        cd.setTrangThai(ChiDinhCLS.TrangThai.DA_GUI);
        cd.setThoiGianGui(OffsetDateTime.now(clock));
        cd.setTrangThaiLienThong("NHAP_TAY_FALLBACK");
        cd = chiDinhRepository.save(cd);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "ChiDinhCLS",
            cd.getMaChiDinh(), null, Map.of("hanhDong", "KichHoatFallbackLisPacs"));
        return mapChiDinh(cd);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Hủy chỉ định cận lâm sàng khi chưa thực hiện kèm lý do bắt buộc (UC-EMR-11)
     */
    @Transactional
    public EmrPhanHoiDto.ChiDinhClsPhanHoi huyChiDinh(UUID chiDinhId, EmrYeuCauDto.HuyChiDinhClsYeuCau yeuCau) {
        ChiDinhCLS cd = chiDinhRepository.findWithDetailsById(chiDinhId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy chỉ định CLS."));
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-11", cd.getLuotKham().getId(), "ChiDinhCLS");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();

        if (cd.getTrangThai() == ChiDinhCLS.TrangThai.DANG_THUC_HIEN || cd.getTrangThai() == ChiDinhCLS.TrangThai.HOAN_THANH) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ định đang thực hiện hoặc đã hoàn thành, không thể hủy.");
        }
        cd.setTrangThai(ChiDinhCLS.TrangThai.DA_HUY);
        cd.setLyDoHuy(yeuCau.lyDoHuy().trim());
        cd = chiDinhRepository.save(cd);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "ChiDinhCLS",
            cd.getMaChiDinh(), null, Map.of("trangThai", "DA_HUY", "lyDo", cd.getLyDoHuy()));
        return mapChiDinh(cd);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê hàng đợi chỉ định CLS thuộc khoa thực hiện của kỹ thuật viên (API phụ trợ UC-EMR-12, 13)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<EmrPhanHoiDto.ChiDinhClsPhanHoi> danhSachHangDoiCls(
        ChiDinhCLS.TrangThai trangThai, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-12", "ChiDinhCLS", null);
        boolean toanVien = user.coPhamViToanVien("EMR-12");
        Specification<ChiDinhCLS> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> preds = new ArrayList<>();
            if (!toanVien && user.khoaPhongId() != null) {
                preds.add(cb.equal(root.get("khoaThucHien").get("id"), user.khoaPhongId()));
            }
            if (trangThai != null) {
                preds.add(cb.equal(root.get("trangThai"), trangThai));
            } else {
                preds.add(root.get("trangThai").in(
                    ChiDinhCLS.TrangThai.DA_GUI, ChiDinhCLS.TrangThai.DA_NHAN,
                    ChiDinhCLS.TrangThai.DANG_THUC_HIEN, ChiDinhCLS.TrangThai.HOAN_THANH
                ));
            }
            return cb.and(preds.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        Page<ChiDinhCLS> page = chiDinhRepository.findAll(
            spec, PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 50), Sort.by(Sort.Direction.DESC, "ngayTao"))
        );
        return TrangPhanHoi.tuPage(page.map(this::mapChiDinh));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kỹ thuật viên cập nhật tiến độ tiếp nhận và thực hiện CLS (UC-EMR-12)
     */
    @Transactional
    public EmrPhanHoiDto.ChiDinhClsPhanHoi capNhatTienDoCls(UUID chiDinhId, EmrYeuCauDto.CapNhatTienDoClsYeuCau yeuCau) {
        ChiDinhCLS cd = chiDinhRepository.findWithDetailsById(chiDinhId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy chỉ định CLS."));
        HmsUserPrincipal user = traCuuService.kiemTraPhamViKhoaCls(
            "EMR-12", cd.getKhoaThucHien().getId(), cd.getBacSiChiDinh().getId(),
            cd.getLuotKham().getNguoiBenh().getId(), "ChiDinhCLS", cd.getMaChiDinh()
        );
        traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(cd.getLuotKham());
        ChiDinhCLS.TrangThai trangThaiHienTai = cd.getTrangThai();
        ChiDinhCLS.TrangThai trangThaiMoi = yeuCau.trangThaiMoi();
        if (trangThaiHienTai == ChiDinhCLS.TrangThai.DA_HUY) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ định đã bị hủy, không thể cập nhật tiến độ.");
        }
        if (trangThaiHienTai == ChiDinhCLS.TrangThai.HOAN_THANH) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ định đã hoàn thành, không thể chuyển ngược hoặc sửa tiến độ.");
        }
        if (trangThaiHienTai == ChiDinhCLS.TrangThai.NHAP) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ định ở trạng thái Nháp chưa được gửi sang khoa Cận lâm sàng.");
        }
        if (trangThaiMoi != ChiDinhCLS.TrangThai.DA_NHAN && trangThaiMoi != ChiDinhCLS.TrangThai.DANG_THUC_HIEN) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ được cập nhật tiến độ sang Đã nhận hoặc Đang thực hiện.");
        }
        if (trangThaiHienTai == ChiDinhCLS.TrangThai.DA_NHAN && trangThaiMoi != ChiDinhCLS.TrangThai.DANG_THUC_HIEN) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ định Đã nhận chỉ được chuyển tiếp sang Đang thực hiện.");
        }
        if (trangThaiHienTai == ChiDinhCLS.TrangThai.DANG_THUC_HIEN) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ định đang thực hiện, vui lòng hoàn tất qua chức năng Trả kết quả CLS (UC-EMR-13).");
        }
        cd.setTrangThai(trangThaiMoi);
        cd = chiDinhRepository.save(cd);
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "ChiDinhCLS",
            cd.getMaChiDinh(), Map.of("trangThai", trangThaiHienTai.name()), Map.of("trangThai", cd.getTrangThai().name()));
        return mapChiDinh(cd);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Trả kết quả cận lâm sàng (hỗ trợ LIS mô phỏng + nhập tay fallback, đính chính tạo phiên bản mới và tự phát cảnh báo nguy kịch UC-EMR-15) - UC-EMR-13
     */
    @Transactional
    public EmrPhanHoiDto.KetQuaClsPhanHoi traKetQuaCls(UUID chiDinhId, EmrYeuCauDto.TraKetQuaClsYeuCau yeuCau) {
        ChiDinhCLS cd = chiDinhRepository.findWithDetailsById(chiDinhId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy chỉ định CLS."));
        HmsUserPrincipal user = traCuuService.kiemTraPhamViKhoaCls(
            "EMR-13", cd.getKhoaThucHien().getId(), cd.getBacSiChiDinh().getId(),
            cd.getLuotKham().getNguoiBenh().getId(), "KetQuaCLS", cd.getMaChiDinh()
        );
        traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(cd.getLuotKham());
        nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "trả kết quả cận lâm sàng");
        if (cd.getTrangThai() == ChiDinhCLS.TrangThai.DA_HUY) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ định đã hủy, không thể trả kết quả.");
        }

        List<KetQuaCLS> currentValid = ketQuaRepository.findByChiDinhCLSIdAndTrangThaiOrderBySoPhienBanDesc(
            chiDinhId, KetQuaCLS.TrangThai.HIEU_LUC
        );
        if (!currentValid.isEmpty()) {
            if (yeuCau.lyDoSua() == null || yeuCau.lyDoSua().isBlank()) {
                throw NgoaiLeHeThong.loiNghiepVu("Đã có kết quả trước đó. Vui lòng nhập lý do đính chính để tạo phiên bản mới.");
            }
            for (KetQuaCLS oldKq : currentValid) {
                oldKq.setTrangThai(KetQuaCLS.TrangThai.DA_THAY_THE);
                ketQuaRepository.save(oldKq);
            }
        }

        NhanVien ktv = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        int nextVer = ketQuaRepository.countByChiDinhCLSId(chiDinhId) + 1;
        OffsetDateTime now = OffsetDateTime.now(clock);

        KetQuaCLS kq = new KetQuaCLS();
        kq.setChiDinhCLS(cd);
        kq.setSoPhienBan(nextVer);
        kq.setChiSo(yeuCau.chiSo());
        kq.setKetLuan(yeuCau.ketLuan().trim());
        kq.setFileDinhKem(yeuCau.fileDinhKem());
        kq.setTrangThai(KetQuaCLS.TrangThai.HIEU_LUC);
        kq.setLyDoSua(yeuCau.lyDoSua());
        kq.setThoiGianTra(now);
        kq.setKyThuatVien(ktv);
        kq.setNguon(yeuCau.nguon() != null ? yeuCau.nguon() : KetQuaCLS.Nguon.NHAP_TAY);
        kq.setDaDoc(false);
        kq = ketQuaRepository.save(kq);

        cd.setTrangThai(ChiDinhCLS.TrangThai.HOAN_THANH);
        cd.setTrangThaiLienThong(kq.getNguon() == KetQuaCLS.Nguon.LIS ? "DA_NHAN_MO_PHONG" : "NHAP_TAY_FALLBACK");
        chiDinhRepository.save(cd);

        boolean nguyKich = Boolean.TRUE.equals(yeuCau.ketQuaNguyKich());
        if (nguyKich) {
            CanhBao cb = new CanhBao();
            cb.setLuotKham(cd.getLuotKham());
            cb.setLoaiCanhBao(CanhBao.LoaiCanhBao.KET_QUA);
            cb.setMucDo(CanhBao.MucDo.NGUY_KICH);
            cb.setChiSoVuotNguong(
                yeuCau.chiSoNguyKich() != null && !yeuCau.chiSoNguyKich().isBlank()
                    ? yeuCau.chiSoNguyKich().trim()
                    : "Kết quả CLS nguy kịch (" + cd.getDichVu().getTenDichVu() + ")"
            );
            cb.setNguongNguyKich(yeuCau.nguongNguyKich() != null ? yeuCau.nguongNguyKich() : "Ngưỡng nguy kịch CLS");
            cb.setThoiGianPhat(now);
            cb.setTrangThai(CanhBao.TrangThai.CHO_XAC_NHAN);
            cb.setKetQuaCLS(kq);
            cb.setCanBacSi(true);
            canhBaoRepository.save(cb);
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "KetQuaCLS",
            cd.getMaChiDinh(), null, Map.of("phienBan", nextVer, "nguyKich", nguyKich));
        return mapKetQua(kq);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xem danh sách kết quả CLS của lượt khám và đánh dấu đã đọc (UC-EMR-14)
     */
    @Transactional
    public List<EmrPhanHoiDto.KetQuaClsPhanHoi> xemVaDanhDauDaDocKetQua(UUID luotKhamId, boolean danhDauDaDoc) {
        traCuuService.taiLuotKhamVaKiemTra("EMR-14", luotKhamId, "KetQuaCLS");
        List<KetQuaCLS> list = ketQuaRepository.findByLuotKhamIdOrderByThoiGianTraDesc(luotKhamId);
        if (danhDauDaDoc) {
            for (KetQuaCLS kq : list) {
                if (!kq.isDaDoc() && kq.getTrangThai() == KetQuaCLS.TrangThai.HIEU_LUC) {
                    kq.setDaDoc(true);
                    ketQuaRepository.save(kq);
                }
            }
        }
        return list.stream().map(this::mapKetQua).toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tự động phát hiện cảnh báo quá hạn (30p CLS / 10p sinh hiệu), chuyển QUA_HAN và gửi thông báo chống trùng lặp (UC-EMR-15, 25)
     */
    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public int kiemTraVaPhatCanhBaoQuaHan() {
        int clsMin = thamSoService.layThamSoSoNguyen("HAN_XAC_NHAN_CANH_BAO_CLS_PHUT", 30);
        int shMin = thamSoService.layThamSoSoNguyen("HAN_XAC_NHAN_CANH_BAO_SINH_HIEU_PHUT", 10);
        OffsetDateTime now = OffsetDateTime.now(clock);
        LocalDate today = now.toLocalDate();

        List<CanhBao> openAlerts = canhBaoRepository.findByTrangThaiInOrderByThoiGianPhatAsc(
            List.of(CanhBao.TrangThai.CHO_XAC_NHAN, CanhBao.TrangThai.QUA_HAN)
        );
        int escalatedCount = 0;
        for (CanhBao cb : openAlerts) {
            int hanPhut = cb.getLoaiCanhBao() == CanhBao.LoaiCanhBao.KET_QUA ? clsMin : shMin;
            OffsetDateTime deadline = cb.getThoiGianPhat().plusMinutes(hanPhut);
            if (!now.isAfter(deadline)) {
                continue;
            }
            if (cb.getTrangThai() == CanhBao.TrangThai.CHO_XAC_NHAN) {
                cb.setTrangThai(CanhBao.TrangThai.QUA_HAN);
                cb.setThoiGianQuaHan(now);
            }
            if (!cb.isDaGuiThongBaoQuaHan()) {
                LuotKham lk = cb.getLuotKham();
                UUID khoaId = lk.getKhoaPhong().getId();
                Map<UUID, NhanVien> recipients = new LinkedHashMap<>();
                if (cb.getLoaiCanhBao() == CanhBao.LoaiCanhBao.KET_QUA) {
                    ganVaiTroRepository.timNhanVienTheoVaiTroVaKhoa("ROLE_TK", khoaId, today)
                        .forEach(nv -> recipients.put(nv.getId(), nv));
                } else {
                    ganVaiTroRepository.timNhanVienTheoVaiTroVaKhoa("ROLE_BS", khoaId, today)
                        .forEach(nv -> recipients.put(nv.getId(), nv));
                }
                if (recipients.isEmpty() && lk.getBacSiPhuTrach() != null) {
                    recipients.put(lk.getBacSiPhuTrach().getId(), lk.getBacSiPhuTrach());
                } else if (cb.getLoaiCanhBao() == CanhBao.LoaiCanhBao.SINH_HIEU && lk.getBacSiPhuTrach() != null) {
                    recipients.put(lk.getBacSiPhuTrach().getId(), lk.getBacSiPhuTrach());
                }

                String loaiTb = cb.getLoaiCanhBao() == CanhBao.LoaiCanhBao.KET_QUA
                    ? "CANH_BAO_CLS_QUA_HAN"
                    : "CANH_BAO_SH_QUA_HAN";
                String noiDung = (cb.getLoaiCanhBao() == CanhBao.LoaiCanhBao.KET_QUA
                    ? "Cảnh báo CLS nguy kịch quá hạn " + hanPhut + " phút"
                    : "Cảnh báo sinh hiệu bất thường quá hạn " + hanPhut + " phút")
                    + " — " + lk.getMaLuotKham() + " (" + lk.getNguoiBenh().getHoTen() + "): " + cb.getChiSoVuotNguong();

                for (NhanVien recipient : recipients.values()) {
                    if (!thongBaoRepository.existsByCanhBaoIdAndNguoiNhanId(cb.getId(), recipient.getId())) {
                        ThongBao tb = new ThongBao();
                        tb.setCanhBao(cb);
                        tb.setMocNgay(hanPhut);
                        tb.setNguoiNhan(recipient);
                        tb.setThoiGianGui(now);
                        tb.setDaDoc(false);
                        tb.setLoaiThongBao(loaiTb);
                        tb.setNoiDung(noiDung);
                        thongBaoRepository.save(tb);
                    }
                }
                cb.setDaGuiThongBaoQuaHan(true);
                escalatedCount++;
                nhatKyService.ghiThanhCong(null, "EMR", NhatKy.ThaoTac.SUA, "CanhBaoQuaHan",
                    lk.getMaLuotKham(), null, Map.of("canhBaoId", cb.getId().toString(), "loai", loaiTb, "soNguoiNhan", recipients.size()));
            }
            canhBaoRepository.save(cb);
        }
        return escalatedCount;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê thông báo cảnh báo quá hạn dành cho Trưởng khoa / Bác sĩ trực hiện tại (UC-EMR-15, 25)
     */
    @Transactional
    public List<EmrPhanHoiDto.ThongBaoCanhBaoPhanHoi> danhSachThongBaoCanhBao() {
        HmsUserPrincipal user = traCuuService.yeuCauQuyenEmrBatKy("ThongBaoCanhBao");
        kiemTraVaPhatCanhBaoQuaHan();
        return thongBaoRepository.findByNguoiNhanIdAndLoaiThongBaoOrderByThoiGianGuiDesc(user.nhanVienId(), "CANH_BAO_CLS_QUA_HAN")
            .stream()
            .collect(java.util.stream.Collectors.collectingAndThen(
                java.util.stream.Collectors.toCollection(() -> new ArrayList<>(
                    thongBaoRepository.findByNguoiNhanIdAndLoaiThongBaoOrderByThoiGianGuiDesc(user.nhanVienId(), "CANH_BAO_SH_QUA_HAN")
                )),
                list -> list.stream()
                    .sorted((a, b) -> b.getThoiGianGui().compareTo(a.getThoiGianGui()))
                    .map(tb -> new EmrPhanHoiDto.ThongBaoCanhBaoPhanHoi(
                        tb.getId(),
                        tb.getCanhBao() != null ? tb.getCanhBao().getId() : null,
                        tb.getCanhBao() != null ? tb.getCanhBao().getLuotKham().getMaLuotKham() : null,
                        tb.getLoaiThongBao(),
                        tb.getNoiDung(),
                        tb.getThoiGianGui(),
                        tb.isDaDoc()
                    )).toList()
            ));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Đánh dấu đã đọc thông báo cảnh báo quá hạn (UC-EMR-15, 25)
     */
    @Transactional
    public EmrPhanHoiDto.ThongBaoCanhBaoPhanHoi danhDauDaDocThongBao(UUID thongBaoId) {
        HmsUserPrincipal user = traCuuService.yeuCauQuyenEmrBatKy("ThongBaoCanhBao");
        ThongBao tb = thongBaoRepository.findById(thongBaoId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy thông báo cảnh báo."));
        if (!tb.getNguoiNhan().getId().equals(user.nhanVienId())) {
            throw NgoaiLeHeThong.khongCoQuyen("Bạn không thể xác nhận đọc thông báo của người khác.");
        }
        tb.setDaDoc(true);
        tb = thongBaoRepository.save(tb);
        return new EmrPhanHoiDto.ThongBaoCanhBaoPhanHoi(
            tb.getId(),
            tb.getCanhBao() != null ? tb.getCanhBao().getId() : null,
            tb.getCanhBao() != null ? tb.getCanhBao().getLuotKham().getMaLuotKham() : null,
            tb.getLoaiThongBao(), tb.getNoiDung(), tb.getThoiGianGui(), tb.isDaDoc()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu cảnh báo y khoa trong phạm vi phụ trách với hạn 30 phút (CLS) và 10 phút (sinh hiệu) từ tblThamSo (UC-EMR-15, 25)
     */
    @Transactional
    public List<EmrPhanHoiDto.CanhBaoPhanHoi> danhSachCanhBao(CanhBao.LoaiCanhBao loai, CanhBao.TrangThai trangThai) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        boolean has15 = user.coQuyen("EMR-15");
        boolean has25 = user.coQuyen("EMR-25");
        if (!has15 && !has25) {
            throw NgoaiLeHeThong.khongCoQuyen("Bạn không có quyền theo dõi cảnh báo lâm sàng (EMR-15 / EMR-25).");
        }
        kiemTraVaPhatCanhBaoQuaHan();
        int clsMin = thamSoService.layThamSoSoNguyen("HAN_XAC_NHAN_CANH_BAO_CLS_PHUT", 30);
        int shMin = thamSoService.layThamSoSoNguyen("HAN_XAC_NHAN_CANH_BAO_SINH_HIEU_PHUT", 10);

        Specification<CanhBao> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> preds = new ArrayList<>();
            if (loai != null) preds.add(cb.equal(root.get("loaiCanhBao"), loai));
            if (trangThai != null) {
                if (trangThai == CanhBao.TrangThai.CHO_XAC_NHAN) {
                    preds.add(root.get("trangThai").in(CanhBao.TrangThai.CHO_XAC_NHAN, CanhBao.TrangThai.QUA_HAN));
                } else {
                    preds.add(cb.equal(root.get("trangThai"), trangThai));
                }
            }
            return cb.and(preds.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        List<CanhBao> all = canhBaoRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "thoiGianPhat"));
        return all.stream()
            .filter(cb -> {
                String code = cb.getLoaiCanhBao() == CanhBao.LoaiCanhBao.KET_QUA ? "EMR-15" : "EMR-25";
                if (!user.coQuyen(code)) return false;
                LuotKham lk = cb.getLuotKham();
                return user.coPhamViToanVien(code)
                    || user.coPhamViKhoa(code, lk.getKhoaPhong().getId())
                    || (user.coPhamViRieng(code) && user.nhanVienId().equals(lk.getBacSiPhuTrach().getId()));
            })
            .map(cb -> mapCanhBao(cb, cb.getLoaiCanhBao() == CanhBao.LoaiCanhBao.KET_QUA ? clsMin : shMin))
            .toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận cảnh báo kết quả CLS nguy kịch (hạn 30 phút, DTO riêng DEV-002) - UC-EMR-15
     */
    @Transactional
    public EmrPhanHoiDto.CanhBaoPhanHoi xacNhanCanhBaoKetQua(UUID canhBaoId, EmrYeuCauDto.XacNhanCanhBaoKetQuaYeuCau yeuCau) {
        CanhBao cb = canhBaoRepository.findWithDetailsById(canhBaoId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy cảnh báo."));
        if (cb.getLoaiCanhBao() != CanhBao.LoaiCanhBao.KET_QUA) {
            throw NgoaiLeHeThong.loiNghiepVu("Endpoint này chỉ áp dụng cho cảnh báo kết quả cận lâm sàng (UC-EMR-15).");
        }
        if (cb.getTrangThai() == CanhBao.TrangThai.DA_XAC_NHAN) {
            throw NgoaiLeHeThong.loiNghiepVu("Cảnh báo này đã được xác nhận trước đó.");
        }
        traCuuService.taiLuotKhamVaKiemTra("EMR-15", cb.getLuotKham().getId(), "CanhBao");
        traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(cb.getLuotKham());
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        NhanVien nguoiXacNhan = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        int clsMin = thamSoService.layThamSoSoNguyen("HAN_XAC_NHAN_CANH_BAO_CLS_PHUT", 30);
        OffsetDateTime now = OffsetDateTime.now(clock);
        boolean overdue = cb.getTrangThai() == CanhBao.TrangThai.QUA_HAN
            || now.isAfter(cb.getThoiGianPhat().plusMinutes(clsMin));

        cb.setTrangThai(CanhBao.TrangThai.DA_XAC_NHAN);
        cb.setNguoiXacNhan(nguoiXacNhan);
        cb.setThoiGianXacNhan(now);
        cb.setCachXuLy(yeuCau.huongXuTriKetQua().trim()
            + (overdue ? " [Xác nhận sau hạn " + clsMin + " phút]" : ""));
        cb = canhBaoRepository.save(cb);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "CanhBaoCLS",
            cb.getId().toString(), null, Map.of("quaHan", overdue, "hanPhut", clsMin));
        return mapCanhBao(cb, clsMin);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xử lý cảnh báo sinh hiệu bất thường (hạn 10 phút) - UC-EMR-25
     */
    @Transactional
    public EmrPhanHoiDto.CanhBaoPhanHoi xuLyCanhBaoSinhHieu(UUID canhBaoId, EmrYeuCauDto.XuLyCanhBaoSinhHieuYeuCau yeuCau) {
        CanhBao cb = canhBaoRepository.findWithDetailsById(canhBaoId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy cảnh báo."));
        if (cb.getLoaiCanhBao() != CanhBao.LoaiCanhBao.SINH_HIEU) {
            throw NgoaiLeHeThong.loiNghiepVu("Endpoint này chỉ áp dụng cho cảnh báo sinh hiệu bất thường (UC-EMR-25).");
        }
        if (cb.getTrangThai() == CanhBao.TrangThai.DA_XAC_NHAN) {
            throw NgoaiLeHeThong.loiNghiepVu("Cảnh báo này đã được xử lý trước đó.");
        }
        traCuuService.taiLuotKhamVaKiemTra("EMR-25", cb.getLuotKham().getId(), "CanhBao");
        traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(cb.getLuotKham());
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        NhanVien nguoiXuLy = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        int shMin = thamSoService.layThamSoSoNguyen("HAN_XAC_NHAN_CANH_BAO_SINH_HIEU_PHUT", 10);
        OffsetDateTime now = OffsetDateTime.now(clock);
        boolean overdue = cb.getTrangThai() == CanhBao.TrangThai.QUA_HAN
            || now.isAfter(cb.getThoiGianPhat().plusMinutes(shMin));

        boolean daBaoBs = Boolean.TRUE.equals(yeuCau.daBaoBacSiTruc());
        cb.setTrangThai(CanhBao.TrangThai.DA_XAC_NHAN);
        cb.setNguoiXacNhan(nguoiXuLy);
        cb.setThoiGianXacNhan(now);
        cb.setCachXuLy(yeuCau.cachXuLySinhHieu().trim()
            + (daBaoBs ? " [Đã báo BS trực]" : "")
            + (overdue ? " [Quá hạn " + shMin + " phút]" : ""));
        cb = canhBaoRepository.save(cb);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "CanhBaoSinhHieu",
            cb.getId().toString(), null, Map.of("quaHan", overdue, "hanPhut", shMin, "daBaoBs", daBaoBs));
        return mapCanhBao(cb, shMin);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập đơn thuốc ngoại trú kèm kiểm tra dị ứng người bệnh (NOI-PAT-EMR-01) và cảnh báo tồn kho (NOI-PHA-EMR-01) - UC-EMR-16
     */
    @Transactional
    public EmrPhanHoiDto.DonThuocPhanHoi lapDonThuoc(UUID luotKhamId, EmrYeuCauDto.LapDonThuocYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-16", luotKhamId, "DonThuoc");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        LocalDate today = LocalDate.now(clock);

        List<DiUng> diUngs = diUngRepository.findByNguoiBenhIdAndTrangThai(
            lk.getNguoiBenh().getId(), DiUng.TrangThai.DANG_GHI_NHAN
        );

        DonThuoc don = new DonThuoc();
        don.setMaDon(traCuuService.taoMaNgan("DT"));
        don.setLuotKham(lk);
        don.setTrangThai(DonThuoc.TrangThai.NHAP);
        don.setTrangThaiLienThong("CHUA_KET_NOI");
        don = donThuocRepository.save(don);

        List<EmrPhanHoiDto.DongThuocPhanHoi> savedRows = new ArrayList<>();
        List<String> tonKhoAuditNotes = new ArrayList<>();
        for (EmrYeuCauDto.DongThuocYeuCau item : yeuCau.danhSachThuoc()) {
            Thuoc thuoc = thuocRepository.findById(item.thuocId())
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy thuốc trong danh mục."));

            String trangThaiTon = "CHUA_RO_TON";
            try {
                Integer ton = loThuocRepository.tongTonKhaDung(thuoc.getId(), today);
                if (ton != null && ton > 0) {
                    if (item.soLuong() > ton) {
                        throw NgoaiLeHeThong.loiNghiepVu(
                            "Số lượng kê (" + item.soLuong() + " " + thuoc.getDonViTinh() + ") vượt tồn kho khả dụng ("
                                + ton + ") của thuốc " + thuoc.getTenThuongMai() + "."
                        );
                    }
                    trangThaiTon = "CON_TON:" + ton;
                } else if (ton != null) {
                    // Phân biệt rõ với "Chưa rõ tồn" (NOI-PHA-EMR-01): vẫn cho bác sĩ kê ngoại trú theo UC-EMR-16 nhưng ghi dấu hết tồn dự kiến
                    trangThaiTon = "HET_TON_KHO_DU_KIEN:0";
                }
            } catch (NgoaiLeHeThong ex) {
                throw ex;
            } catch (Exception ignored) {
                // Fallback NOI-PHA-EMR-01: không xác định được tồn kho -> giữ CHUA_RO_TON và cho phép bác sĩ kê đơn
            }
            tonKhoAuditNotes.add(thuoc.getMaThuoc() + "=" + trangThaiTon);

            boolean trungDiUng = kiemTraTrungDiUng(thuoc, diUngs);
            if (trungDiUng && (item.lyDoGiuDiUng() == null || item.lyDoGiuDiUng().isBlank())) {
                throw NgoaiLeHeThong.loiNghiepVu(
                    "Cảnh báo dị ứng thuốc (" + thuoc.getTenThuongMai() + " / " + thuoc.getHoatChat()
                        + "): Bắt buộc nhập lý do lâm sàng giữ thuốc dị ứng."
                );
            }

            DongThuoc dt = new DongThuoc();
            dt.setDonThuoc(don);
            dt.setThuoc(thuoc);
            dt.setLieuMoiLan(item.lieuMoiLan().trim());
            dt.setSoLanMoiNgay(item.soLanMoiNgay());
            dt.setSoNgay(item.soNgay());
            dt.setCachDung(item.cachDung().trim());
            dt.setSoLuong(item.soLuong());
            dt.setLyDoGiuDiUng(item.lyDoGiuDiUng());
            dt = dongThuocRepository.save(dt);

            savedRows.add(new EmrPhanHoiDto.DongThuocPhanHoi(
                dt.getId(), thuoc.getId(), thuoc.getMaThuoc(), thuoc.getTenThuongMai(),
                thuoc.getHoatChat(), thuoc.getHamLuong(), thuoc.getDonViTinh(),
                dt.getLieuMoiLan(), dt.getSoLanMoiNgay(), dt.getSoNgay(), dt.getCachDung(),
                dt.getSoLuong(), dt.getLyDoGiuDiUng()
            ));
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "DonThuoc",
            don.getMaDon(), null, Map.of("soDongThuoc", savedRows.size(), "tonKho", String.join(";", tonKhoAuditNotes)));
        return new EmrPhanHoiDto.DonThuocPhanHoi(
            don.getId(), don.getMaDon(), don.getTrangThai(), null, null, null,
            "Chưa kết nối Đơn thuốc QG (Nháp)", savedRows, null
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Phát hành đơn thuốc với kiểm tra CCHN, SHA-256 hash nội dung và hỗ trợ fallback khi Đơn thuốc QG lỗi (UC-EMR-17, TD-ISS-05)
     */
    @Transactional
    public EmrPhanHoiDto.DonThuocPhanHoi phatHanhDonThuoc(UUID donThuocId, EmrYeuCauDto.PhatHanhDonThuocYeuCau yeuCau) {
        DonThuoc don = donThuocRepository.findWithDetailsById(donThuocId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy đơn thuốc."));
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-17", don.getLuotKham().getId(), "DonThuoc");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "phát hành đơn thuốc");
        xacThucService.xacThucLaiMatKhau(user.taiKhoanId(), yeuCau.matKhauXacNhan());

        if (don.getTrangThai() != DonThuoc.TrangThai.NHAP) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ đơn thuốc ở trạng thái Nháp mới được phát hành.");
        }

        if (Boolean.TRUE.equals(yeuCau.moPhongLoiLienThong()) && !Boolean.TRUE.equals(yeuCau.dungFallbackThuCong())) {
            don.setTrangThaiLienThong("THAT_BAI");
            don = donThuocRepository.save(don);
            nhatKyService.ghiDocLap(user.taiKhoanId(), null, "EMR", NhatKy.ThaoTac.SUA, "DonThuoc",
                don.getMaDon(), Map.of("lienThongQG", "THAT_BAI"), NhatKy.KetQua.LOI);
            return mapDonThuoc(don);
        }

        List<DongThuoc> rows = dongThuocRepository.findByDonThuocIdOrderByNgayTaoAscIdAsc(don.getId());
        StringBuilder raw = new StringBuilder(don.getMaDon()).append('|').append(lk.getId()).append('|').append(user.nhanVienId());
        rows.forEach(r -> raw.append(';').append(r.getThuoc().getMaThuoc()).append(':').append(r.getSoLuong()).append(':').append(r.getLieuMoiLan()));
        String contentHash = BaoMatHashUtil.sha256Hex(raw.toString());

        NhanVien nguoiKy = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        String mode = Boolean.TRUE.equals(yeuCau.dungFallbackThuCong()) ? "NHAP_TAY_FALLBACK" : "DA_NHAN_MO_PHONG";
        don.setTrangThai(DonThuoc.TrangThai.DA_PHAT_HANH);
        don.setNguoiKy(nguoiKy);
        don.setThoiGianPhatHanh(OffsetDateTime.now(clock));
        don.setHashNoiDung(contentHash);
        don.setTrangThaiLienThong(mode);
        don = donThuocRepository.save(don);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "DonThuoc",
            don.getMaDon(), null, Map.of("trangThai", "DA_PHAT_HANH", "donThuocQG", mode, "hashNoiDung", contentHash));
        return mapDonThuoc(don);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Hủy đơn thuốc mềm kèm lý do bắt buộc (UC-EMR-18)
     */
    @Transactional
    public EmrPhanHoiDto.DonThuocPhanHoi huyDonThuoc(UUID donThuocId, EmrYeuCauDto.HuyDonThuocYeuCau yeuCau) {
        DonThuoc don = donThuocRepository.findWithDetailsById(donThuocId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy đơn thuốc."));
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-18", don.getLuotKham().getId(), "DonThuoc");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        if (don.getTrangThai() == DonThuoc.TrangThai.DA_CAP_PHAT) {
            throw NgoaiLeHeThong.loiNghiepVu("Đơn thuốc đã cấp phát tại quầy Dược, không thể hủy tại EMR.");
        }
        don.setTrangThai(DonThuoc.TrangThai.DA_HUY);
        don.setLyDoHuy(yeuCau.lyDoHuy().trim());
        don = donThuocRepository.save(don);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "DonThuoc",
            don.getMaDon(), null, Map.of("trangThai", "DA_HUY", "lyDo", don.getLyDoHuy()));
        return mapDonThuoc(don);
    }

    private boolean kiemTraTrungDiUng(Thuoc thuoc, List<DiUng> diUngs) {
        if (diUngs == null || diUngs.isEmpty()) return false;
        String hoatChat = ChuanHoaChuoi.khongDau(thuoc.getHoatChat());
        String tenTM = ChuanHoaChuoi.khongDau(thuoc.getTenThuongMai());
        for (DiUng du : diUngs) {
            if (thuoc.getMaHoatChat() != null && du.getMaHoatChat() != null
                && thuoc.getMaHoatChat().equalsIgnoreCase(du.getMaHoatChat())) {
                return true;
            }
            String tacNhan = ChuanHoaChuoi.khongDau(du.getTacNhan());
            if (tacNhan != null && !tacNhan.isBlank()) {
                if ((hoatChat != null && (hoatChat.contains(tacNhan) || tacNhan.contains(hoatChat)))
                    || (tenTM != null && (tenTM.contains(tacNhan) || tacNhan.contains(tenTM)))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ánh xạ thực thể ChiDinhCLS sang DTO phản hồi kèm trạng thái mô phỏng LIS/PACS
     */
    public EmrPhanHoiDto.ChiDinhClsPhanHoi mapChiDinh(ChiDinhCLS c) {
        String lisStatus;
        if ("THAT_BAI".equals(c.getTrangThaiLienThong())) {
            lisStatus = "Thất bại — Lỗi kết nối LIS/PACS mô phỏng (Cần kích hoạt fallback thủ công)";
        } else if ("NHAP_TAY_FALLBACK".equals(c.getTrangThaiLienThong())) {
            lisStatus = "Nhập tay fallback — Hoàn tất qua luồng thủ công";
        } else {
            lisStatus = switch (c.getTrangThai()) {
                case NHAP -> "Chưa kết nối LIS/PACS (Nháp)";
                case DA_GUI, DA_NHAN -> "Đang chờ xử lý (Hàng đợi LIS/PACS mô phỏng)";
                case DANG_THUC_HIEN -> "Đang thực hiện tại khoa CLS";
                case HOAN_THANH -> "Đã nhận kết quả mô phỏng";
                case DA_HUY -> "Đã hủy chỉ định";
            };
        }
        return new EmrPhanHoiDto.ChiDinhClsPhanHoi(
            c.getId(), c.getMaChiDinh(), c.getLuotKham().getId(), c.getLuotKham().getMaLuotKham(),
            c.getLuotKham().getNguoiBenh().getHoTen(), c.getDichVu().getId(), c.getDichVu().getMaDichVu(),
            c.getDichVu().getTenDichVu(), c.getKhoaThucHien().getId(), c.getKhoaThucHien().getTenKhoa(),
            c.getLoaiChiDinh(), c.getTrangThai(), c.getLyDoHuy(), c.getThoiGianGui(),
            c.getBacSiChiDinh().getHoTen(), lisStatus
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ánh xạ thực thể KetQuaCLS sang DTO phản hồi kèm nguồn LIS hoặc nhập tay fallback
     */
    public EmrPhanHoiDto.KetQuaClsPhanHoi mapKetQua(KetQuaCLS k) {
        return new EmrPhanHoiDto.KetQuaClsPhanHoi(
            k.getId(), k.getChiDinhCLS().getId(), k.getChiDinhCLS().getMaChiDinh(),
            k.getChiDinhCLS().getDichVu().getTenDichVu(), k.getSoPhienBan(),
            k.getChiSo(), k.getKetLuan(), k.getFileDinhKem(), k.getTrangThai(), k.getLyDoSua(),
            k.getThoiGianTra(), k.getKyThuatVien() != null ? k.getKyThuatVien().getHoTen() : null,
            k.getNguon(), k.isDaDoc(),
            k.getNguon() == KetQuaCLS.Nguon.LIS ? "Đã nhận kết quả mô phỏng từ LIS" : "Nhập tay fallback"
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ánh xạ cảnh báo y khoa sang DTO kèm mốc quá hạn 30 phút (CLS) hoặc 10 phút (sinh hiệu)
     */
    public EmrPhanHoiDto.CanhBaoPhanHoi mapCanhBao(CanhBao cb, int hanPhut) {
        OffsetDateTime han = cb.getThoiGianPhat().plusMinutes(hanPhut);
        boolean quaHan = cb.getTrangThai() == CanhBao.TrangThai.QUA_HAN
            || (cb.getTrangThai() == CanhBao.TrangThai.CHO_XAC_NHAN && OffsetDateTime.now(clock).isAfter(han));
        return new EmrPhanHoiDto.CanhBaoPhanHoi(
            cb.getId(), cb.getLuotKham().getId(), cb.getLuotKham().getMaLuotKham(),
            cb.getLuotKham().getNguoiBenh().getHoTen(), cb.getLuotKham().getKhoaPhong().getTenKhoa(),
            cb.getLoaiCanhBao(), cb.getMucDo(), cb.getChiSoVuotNguong(), cb.getNguongCanhBao(),
            cb.getNguongNguyKich(), cb.getThoiGianPhat(), han, quaHan, cb.getTrangThai(),
            cb.getNguoiXacNhan() != null ? cb.getNguoiXacNhan().getHoTen() : null,
            cb.getCachXuLy(), cb.getThoiGianXacNhan(), cb.getCanBacSi()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ánh xạ thực thể DonThuoc sang DTO phản hồi kèm danh sách dòng thuốc và trạng thái Đơn thuốc QG
     */
    public EmrPhanHoiDto.DonThuocPhanHoi mapDonThuoc(DonThuoc d) {
        List<EmrPhanHoiDto.DongThuocPhanHoi> rows = dongThuocRepository.findByDonThuocIdOrderByNgayTaoAscIdAsc(d.getId())
            .stream().map(dt -> new EmrPhanHoiDto.DongThuocPhanHoi(
                dt.getId(), dt.getThuoc().getId(), dt.getThuoc().getMaThuoc(), dt.getThuoc().getTenThuongMai(),
                dt.getThuoc().getHoatChat(), dt.getThuoc().getHamLuong(), dt.getThuoc().getDonViTinh(),
                dt.getLieuMoiLan(), dt.getSoLanMoiNgay(), dt.getSoNgay(), dt.getCachDung(),
                dt.getSoLuong(), dt.getLyDoGiuDiUng()
            )).toList();
        String adapterStatus;
        if ("THAT_BAI".equals(d.getTrangThaiLienThong())) {
            adapterStatus = "Thất bại — Liên thông Đơn thuốc QG lỗi (Có thể chọn phát hành fallback thủ công)";
        } else if ("NHAP_TAY_FALLBACK".equals(d.getTrangThaiLienThong())) {
            adapterStatus = "Đã phát hành qua fallback thủ công";
        } else {
            adapterStatus = switch (d.getTrangThai()) {
                case NHAP -> "Chưa kết nối Đơn thuốc QG (Nháp)";
                case DA_PHAT_HANH -> "Đã nhận kết quả mô phỏng (Đơn thuốc QG)";
                case DA_CAP_PHAT -> "Đã cấp phát tại khoa Dược";
                case DA_HUY -> "Đã hủy đơn";
            };
        }
        return new EmrPhanHoiDto.DonThuocPhanHoi(
            d.getId(), d.getMaDon(), d.getTrangThai(), d.getThoiGianPhatHanh(),
            d.getNguoiKy() != null ? d.getNguoiKy().getHoTen() : null,
            d.getLyDoHuy(), adapterStatus, rows, d.getHashNoiDung()
        );
    }
}
