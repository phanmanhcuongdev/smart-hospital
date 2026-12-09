package vn.edu.ptit.smarthms.emr.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.audit.NhatKyHoatDongService;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.common.util.BaoMatHashUtil;
import vn.edu.ptit.smarthms.emr.api.dto.EmrPhanHoiDto;
import vn.edu.ptit.smarthms.emr.api.dto.EmrYeuCauDto;
import vn.edu.ptit.smarthms.emr.domain.BenhAn;
import vn.edu.ptit.smarthms.emr.domain.BienBanGiaoCa;
import vn.edu.ptit.smarthms.emr.domain.DongGiaoCa;
import vn.edu.ptit.smarthms.emr.domain.GiayChuyenTuyen;
import vn.edu.ptit.smarthms.emr.domain.GiayRaVien;
import vn.edu.ptit.smarthms.emr.domain.HoiChan;
import vn.edu.ptit.smarthms.emr.domain.LanThucHienYLenh;
import vn.edu.ptit.smarthms.emr.domain.LuotKham;
import vn.edu.ptit.smarthms.emr.domain.PhieuChamSoc;
import vn.edu.ptit.smarthms.emr.domain.Thuoc;
import vn.edu.ptit.smarthms.emr.domain.YLenh;
import vn.edu.ptit.smarthms.emr.domain.YeuCauNhapVien;
import vn.edu.ptit.smarthms.emr.repository.BenhAnRepository;
import vn.edu.ptit.smarthms.emr.repository.BienBanGiaoCaRepository;
import vn.edu.ptit.smarthms.emr.repository.DongGiaoCaRepository;
import vn.edu.ptit.smarthms.emr.repository.GiayChuyenTuyenRepository;
import vn.edu.ptit.smarthms.emr.repository.GiayRaVienRepository;
import vn.edu.ptit.smarthms.emr.repository.HoiChanRepository;
import vn.edu.ptit.smarthms.emr.repository.LanThucHienYLenhRepository;
import vn.edu.ptit.smarthms.emr.repository.LuotKhamRepository;
import vn.edu.ptit.smarthms.emr.repository.PhieuChamSocRepository;
import vn.edu.ptit.smarthms.emr.repository.ThuocRepository;
import vn.edu.ptit.smarthms.emr.repository.YLenhRepository;
import vn.edu.ptit.smarthms.emr.repository.YeuCauNhapVienRepository;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.service.NhanSuNenTangService;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.service.XacThucService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Dịch vụ điều trị nội trú, y lệnh, hội chẩn, chăm sóc, giao ca điều dưỡng, giấy ra viện và chuyển tuyến (UC-EMR-20..24, 26..28)
 */
@Service
public class NoiTruDieuTriService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final LuotKhamRepository luotKhamRepository;
    private final YeuCauNhapVienRepository nhapVienRepository;
    private final BenhAnRepository benhAnRepository;
    private final YLenhRepository yLenhRepository;
    private final LanThucHienYLenhRepository lanThucHienRepository;
    private final HoiChanRepository hoiChanRepository;
    private final PhieuChamSocRepository phieuChamSocRepository;
    private final BienBanGiaoCaRepository giaoCaRepository;
    private final DongGiaoCaRepository dongGiaoCaRepository;
    private final GiayRaVienRepository giayRaVienRepository;
    private final GiayChuyenTuyenRepository giayChuyenTuyenRepository;
    private final ThuocRepository thuocRepository;
    private final EmrTraCuuNenTangService traCuuService;
    private final NhanSuNenTangService nhanSuService;
    private final XacThucService xacThucService;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;
    private final Clock clock;

    public NoiTruDieuTriService(
        LuotKhamRepository luotKhamRepository,
        YeuCauNhapVienRepository nhapVienRepository,
        BenhAnRepository benhAnRepository,
        YLenhRepository yLenhRepository,
        LanThucHienYLenhRepository lanThucHienRepository,
        HoiChanRepository hoiChanRepository,
        PhieuChamSocRepository phieuChamSocRepository,
        BienBanGiaoCaRepository giaoCaRepository,
        DongGiaoCaRepository dongGiaoCaRepository,
        GiayRaVienRepository giayRaVienRepository,
        GiayChuyenTuyenRepository giayChuyenTuyenRepository,
        ThuocRepository thuocRepository,
        EmrTraCuuNenTangService traCuuService,
        NhanSuNenTangService nhanSuService,
        XacThucService xacThucService,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService,
        Clock clock
    ) {
        this.luotKhamRepository = luotKhamRepository;
        this.nhapVienRepository = nhapVienRepository;
        this.benhAnRepository = benhAnRepository;
        this.yLenhRepository = yLenhRepository;
        this.lanThucHienRepository = lanThucHienRepository;
        this.hoiChanRepository = hoiChanRepository;
        this.phieuChamSocRepository = phieuChamSocRepository;
        this.giaoCaRepository = giaoCaRepository;
        this.dongGiaoCaRepository = dongGiaoCaRepository;
        this.giayRaVienRepository = giayRaVienRepository;
        this.giayChuyenTuyenRepository = giayChuyenTuyenRepository;
        this.thuocRepository = thuocRepository;
        this.traCuuService = traCuuService;
        this.nhanSuService = nhanSuService;
        this.xacThucService = xacThucService;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
        this.clock = clock;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Chỉ định nhập viện, tạo yêu cầu chờ tiếp nhận ở ADM tối thiểu (UC-EMR-20, NOI-EMR-ADM-01, RV-014)
     */
    @Transactional
    public EmrPhanHoiDto.YeuCauNhapVienPhanHoi chiDinhNhapVien(UUID luotKhamId, EmrYeuCauDto.ChiDinhNhapVienYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-20", luotKhamId, "YeuCauNhapVien");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        KhoaPhong khoaNoiTru = nhanSuService.timKhoaPhongTheoId(yeuCau.khoaNoiTruId());
        if (!khoaNoiTru.isDangHoatDong()) {
            throw NgoaiLeHeThong.loiNghiepVu("Khoa nội trú đích đã ngừng hoạt động.");
        }
        OffsetDateTime now = OffsetDateTime.now(clock);

        YeuCauNhapVien yc = new YeuCauNhapVien();
        yc.setLuotKham(lk);
        yc.setKhoaPhong(khoaNoiTru);
        yc.setMucDo(yeuCau.mucDo());
        yc.setChanDoanSoBo(yeuCau.chanDoanSoBo().trim());
        yc.setTrangThai(YeuCauNhapVien.TrangThai.CHO_TIEP_NHAN);
        yc.setThoiGianChiDinh(now);
        yc = nhapVienRepository.save(yc);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "YeuCauNhapVien",
            lk.getMaLuotKham(), null, Map.of("khoaNhan", khoaNoiTru.getMaKhoa(), "mucDo", yc.getMucDo().name(), "trangThai", "CHO_TIEP_NHAN"));
        return new EmrPhanHoiDto.YeuCauNhapVienPhanHoi(
            yc.getId(), khoaNoiTru.getTenKhoa(), yc.getMucDo(), yc.getChanDoanSoBo(),
            yc.getTrangThai(), yc.getThoiGianChiDinh(), "Đang chờ tiếp nhận tại hàng đợi ADM tối thiểu"
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận tiếp nhận nhập viện tối thiểu từ hàng đợi ADM (NOI-ADM-EMR-01) để đóng lượt ngoại trú và mở đợt nội trú
     */
    @Transactional
    public EmrPhanHoiDto.YeuCauNhapVienPhanHoi tiepNhanNhapVienMoPhong(UUID yeuCauId) {
        YeuCauNhapVien yc = nhapVienRepository.findById(yeuCauId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy yêu cầu nhập viện."));
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-20", yc.getLuotKham().getId(), "YeuCauNhapVien");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        if (yc.getTrangThai() != YeuCauNhapVien.TrangThai.CHO_TIEP_NHAN && yc.getTrangThai() != YeuCauNhapVien.TrangThai.DA_GIU_GIUONG) {
            throw NgoaiLeHeThong.loiNghiepVu("Yêu cầu nhập viện đã được tiếp nhận hoặc đã hủy.");
        }
        OffsetDateTime now = OffsetDateTime.now(clock);
        KhoaPhong khoaNoiTru = yc.getKhoaPhong();

        yc.setTrangThai(YeuCauNhapVien.TrangThai.DA_TIEP_NHAN);
        yc = nhapVienRepository.save(yc);

        if (lk.getLoaiLuotKham() == LuotKham.LoaiLuotKham.NGOAI_TRU) {
            lk.setKetLuan("Đã tiếp nhận nhập viện khoa " + khoaNoiTru.getTenKhoa());
            lk.setTrangThai(LuotKham.TrangThai.HOAN_THANH);
            lk.setThoiGianKetThuc(now);
            luotKhamRepository.save(lk);

            LuotKham noiTru = new LuotKham();
            noiTru.setMaLuotKham(traCuuService.taoMaNgan("NT"));
            noiTru.setNguoiBenh(lk.getNguoiBenh());
            noiTru.setKhoaPhong(khoaNoiTru);
            noiTru.setBacSiPhuTrach(lk.getBacSiPhuTrach());
            noiTru.setLuotKhamGoc(lk);
            noiTru.setLoaiLuotKham(LuotKham.LoaiLuotKham.NOI_TRU);
            noiTru.setLyDoDenKham(yc.getChanDoanSoBo());
            noiTru.setThoiGianVao(now);
            noiTru.setTrangThai(LuotKham.TrangThai.DANG_DIEU_TRI);
            noiTru = luotKhamRepository.save(noiTru);

            BenhAn ba = new BenhAn();
            ba.setMaBenhAn(traCuuService.taoMaNgan("BA"));
            ba.setLuotKham(noiTru);
            ba.setTrangThai(BenhAn.TrangThai.NHAP);
            ba.setNguoiLap(lk.getBacSiPhuTrach());
            benhAnRepository.save(ba);
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "YeuCauNhapVien",
            lk.getMaLuotKham(), null, Map.of("trangThai", "DA_TIEP_NHAN", "khoaNhan", khoaNoiTru.getMaKhoa()));
        return new EmrPhanHoiDto.YeuCauNhapVienPhanHoi(
            yc.getId(), khoaNoiTru.getTenKhoa(), yc.getMucDo(), yc.getChanDoanSoBo(),
            yc.getTrangThai(), yc.getThoiGianChiDinh(), "Đã tiếp nhận nội trú (ADM mô phỏng)"
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Bác sĩ ra y lệnh nội trú kèm kiểm tra CCHN và tự sinh lịch thực hiện theo giờ (UC-EMR-21, NOI-HR-EMR-01)
     */
    @Transactional
    public EmrPhanHoiDto.YLenhPhanHoi raYLenh(UUID luotKhamId, EmrYeuCauDto.RaYLenhYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-21", luotKhamId, "YLenh");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "ra y lệnh nội trú");
        NhanVien bacSi = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        Thuoc thuoc = yeuCau.thuocId() != null
            ? thuocRepository.findById(yeuCau.thuocId())
                .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy thuốc cho y lệnh."))
            : null;

        OffsetDateTime now = OffsetDateTime.now(VN_ZONE);
        YLenh yl = new YLenh();
        yl.setLuotKham(lk);
        yl.setLoaiYLenh(yeuCau.loaiYLenh());
        yl.setThuoc(thuoc);
        yl.setNoiDung(yeuCau.noiDung().trim());
        yl.setTanSuat(yeuCau.tanSuat().trim());
        yl.setDienBien(yeuCau.dienBien());
        boolean kyNgay = Boolean.TRUE.equals(yeuCau.kyNgay());
        yl.setTrangThai(kyNgay ? YLenh.TrangThai.DA_KY : YLenh.TrangThai.NHAP);
        yl.setThoiGianKy(kyNgay ? now : null);
        yl.setBacSi(bacSi);
        yl = yLenhRepository.save(yl);

        for (int i = 0; i < Math.min(yeuCau.soLanDuKien(), 12); i++) {
            LanThucHienYLenh lan = new LanThucHienYLenh();
            lan.setyLenh(yl);
            lan.setGioDuKien(now.plusHours((long) i * yeuCau.khoangCachGio()));
            lan.setKetQua(LanThucHienYLenh.KetQua.CHUA_LAM);
            lanThucHienRepository.save(lan);
        }

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "YLenh",
            lk.getMaLuotKham(), null, Map.of("loai", yl.getLoaiYLenh().name(), "soLan", yeuCau.soLanDuKien()));
        return new EmrPhanHoiDto.YLenhPhanHoi(
            yl.getId(), yl.getLoaiYLenh(), thuoc != null ? thuoc.getTenThuongMai() : null,
            yl.getNoiDung(), yl.getTanSuat(), yl.getDienBien(), yl.getTrangThai(),
            yl.getThoiGianKy(), bacSi.getHoTen(), yl.getLyDoNgung()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ghi nhận hoặc ký kết luận hội chẩn ca bệnh khó (UC-EMR-22)
     */
    @Transactional
    public EmrPhanHoiDto.HoiChanPhanHoi taoHoiChan(UUID luotKhamId, EmrYeuCauDto.HoiChanYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-22", luotKhamId, "HoiChan");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        NhanVien nv = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        OffsetDateTime now = OffsetDateTime.now(clock);

        HoiChan hc = new HoiChan();
        hc.setLuotKham(lk);
        hc.setLyDoHoiChan(yeuCau.lyDoHoiChan().trim());
        hc.setThoiGian(now);
        hc.setThanhPhan(yeuCau.thanhPhan());
        hc.setKetLuan(yeuCau.ketLuan());
        hc.setHuongXuTri(yeuCau.huongXuTri());
        hc.setNguoiDeNghi(nv);
        String hash = null;
        if (Boolean.TRUE.equals(yeuCau.kyKetLuan())) {
            nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "ký kết luận hội chẩn");
            hash = BaoMatHashUtil.sha256Hex(lk.getId() + "|" + hc.getLyDoHoiChan() + "|" + hc.getKetLuan() + "|" + hc.getHuongXuTri());
            hc.setNguoiChuTri(nv);
            hc.setTrangThai(HoiChan.TrangThai.DA_KY);
            hc.setHashNoiDung(hash);
        } else {
            hc.setTrangThai(HoiChan.TrangThai.DE_NGHI);
        }
        hc = hoiChanRepository.save(hc);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "HoiChan",
            lk.getMaLuotKham(), null, Map.of("trangThai", hc.getTrangThai().name(), "hashNoiDung", hash != null ? hash : ""));
        return new EmrPhanHoiDto.HoiChanPhanHoi(
            hc.getId(), hc.getLyDoHoiChan(), hc.getThoiGian(), hc.getThanhPhan(), hc.getKetLuan(),
            hc.getHuongXuTri(), nv.getHoTen(), hc.getNguoiChuTri() != null ? hc.getNguoiChuTri().getHoTen() : null,
            hc.getTrangThai(), hc.getHashNoiDung()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Điều dưỡng xác nhận thực hiện y lệnh theo giờ (UC-EMR-23)
     */
    @Transactional
    public EmrPhanHoiDto.LanThucHienYLenhPhanHoi xacNhanThucHienYLenh(
        UUID lanThucHienId, EmrYeuCauDto.XacNhanYLenhYeuCau yeuCau
    ) {
        LanThucHienYLenh lan = lanThucHienRepository.findWithDetailsById(lanThucHienId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lịch thực hiện y lệnh."));
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-23", lan.getyLenh().getLuotKham().getId(), "LanThucHienYLenh");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        NhanVien dieuDuong = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        boolean daThucHien = Boolean.TRUE.equals(yeuCau.daThucHien());
        if (!daThucHien && (yeuCau.lyDoKhongThucHien() == null || yeuCau.lyDoKhongThucHien().isBlank())) {
            throw NgoaiLeHeThong.loiNghiepVu("Phải nhập lý do khi không thực hiện y lệnh.");
        }
        lan.setGioThucHien(OffsetDateTime.now(VN_ZONE));
        lan.setNguoiThucHien(dieuDuong);
        lan.setKetQua(daThucHien ? LanThucHienYLenh.KetQua.DA_LAM : LanThucHienYLenh.KetQua.KHONG_LAM);
        lan.setLyDoKhongThucHien(yeuCau.lyDoKhongThucHien());
        lan = lanThucHienRepository.save(lan);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "LanThucHienYLenh",
            lk.getMaLuotKham(), null, Map.of("ketQua", lan.getKetQua().name()));
        return new EmrPhanHoiDto.LanThucHienYLenhPhanHoi(
            lan.getId(), lan.getyLenh().getId(), lan.getyLenh().getNoiDung(),
            lan.getGioDuKien(), lan.getGioThucHien(), dieuDuong.getHoTen(), lan.getKetQua(),
            lan.getLyDoKhongThucHien()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Điều dưỡng ghi phiếu chăm sóc người bệnh theo cấp chăm sóc (UC-EMR-24)
     */
    @Transactional
    public EmrPhanHoiDto.PhieuChamSocPhanHoi ghiPhieuChamSoc(UUID luotKhamId, EmrYeuCauDto.GhiPhieuChamSocYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-24", luotKhamId, "PhieuChamSoc");
        traCuuService.kiemTraHoSoMoDeGhi(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        NhanVien dieuDuong = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        PhieuChamSoc pcs = new PhieuChamSoc();
        pcs.setLuotKham(lk);
        pcs.setThoiGian(OffsetDateTime.now(VN_ZONE));
        pcs.setCapChamSoc(yeuCau.capChamSoc());
        pcs.setNhanDinh(yeuCau.nhanDinh().trim());
        pcs.setCanThiep(yeuCau.canThiep().trim());
        pcs.setDanhGia(yeuCau.danhGia().trim());
        pcs.setNguoiGhi(dieuDuong);
        pcs = phieuChamSocRepository.save(pcs);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "PhieuChamSoc",
            lk.getMaLuotKham(), null, Map.of("capChamSoc", pcs.getCapChamSoc().name()));
        return new EmrPhanHoiDto.PhieuChamSocPhanHoi(
            pcs.getId(), pcs.getThoiGian(), pcs.getCapChamSoc(),
            pcs.getNhanDinh(), pcs.getCanThiep(), pcs.getDanhGia(), dieuDuong.getHoTen()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Liệt kê biên bản giao ca điều dưỡng theo phạm vi khoa (UC-EMR-26)
     */
    @Transactional(readOnly = true)
    public List<EmrPhanHoiDto.BienBanGiaoCaPhanHoi> danhSachGiaoCa(UUID khoaId) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-26", "BienBanGiaoCa", null);
        UUID targetKhoa = user.coPhamViToanVien("EMR-26") ? khoaId : user.khoaPhongId();
        List<BienBanGiaoCa> list = targetKhoa != null
            ? giaoCaRepository.findByKhoaPhongIdOrderByNgayDesc(targetKhoa)
            : giaoCaRepository.findAllByOrderByNgayDesc();
        return list.stream().map(this::mapGiaoCa).toList();
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập biên bản giao ca điều dưỡng theo khoa và ca trực (UC-EMR-26)
     */
    @Transactional
    public EmrPhanHoiDto.BienBanGiaoCaPhanHoi lapGiaoCa(EmrYeuCauDto.LapGiaoCaYeuCau yeuCau) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyenVaPhamVi(
            "EMR-26", yeuCau.khoaPhongId(), userNhanVienIdSafe(), null, "BienBanGiaoCa", null
        );
        KhoaPhong khoa = nhanSuService.timKhoaPhongTheoId(yeuCau.khoaPhongId());
        NhanVien nguoiGiao = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        // Kiểm tra toàn bộ danh sách lượt khám thuộc đúng khoa phòng trước khi ghi giao ca (NRV-002)
        List<LuotKham> validatedEncounters = new ArrayList<>();
        if (yeuCau.danhSachNguoiBenh() != null) {
            for (EmrYeuCauDto.DongGiaoCaYeuCau dong : yeuCau.danhSachNguoiBenh()) {
                LuotKham lk = luotKhamRepository.findWithDetailsById(dong.luotKhamId())
                    .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lượt khám trong giao ca."));
                if (!lk.getKhoaPhong().getId().equals(khoa.getId())) {
                    nhatKyService.ghiDocLap(user.taiKhoanId(), null, "EMR", NhatKy.ThaoTac.THEM, "BienBanGiaoCa",
                        lk.getMaLuotKham(), Map.of("khoaGiaoCa", khoa.getMaKhoa(), "khoaLuotKham", lk.getKhoaPhong().getMaKhoa()), NhatKy.KetQua.TU_CHOI);
                    throw NgoaiLeHeThong.khongCoQuyen(
                        "Lượt khám " + lk.getMaLuotKham() + " thuộc khoa " + lk.getKhoaPhong().getTenKhoa()
                            + ", không thuộc khoa lập biên bản giao ca (" + khoa.getTenKhoa() + ")."
                    );
                }
                if (lk.getTrangThai() == LuotKham.TrangThai.DA_HUY) {
                    throw NgoaiLeHeThong.loiNghiepVu("Không thể đưa lượt khám đã hủy (" + lk.getMaLuotKham() + ") vào biên bản giao ca.");
                }
                validatedEncounters.add(lk);
            }
        }

        BienBanGiaoCa bb = new BienBanGiaoCa();
        bb.setKhoaPhong(khoa);
        bb.setCaTruc(yeuCau.caTruc());
        bb.setNgay(yeuCau.ngay() != null ? yeuCau.ngay() : LocalDate.now(VN_ZONE));
        bb.setNguoiGiao(nguoiGiao);
        bb.setTrangThai(Boolean.TRUE.equals(yeuCau.guiBanGiao()) ? BienBanGiaoCa.TrangThai.CHO_NHAN : BienBanGiaoCa.TrangThai.NHAP);
        bb = giaoCaRepository.save(bb);

        if (yeuCau.danhSachNguoiBenh() != null) {
            for (int i = 0; i < yeuCau.danhSachNguoiBenh().size(); i++) {
                EmrYeuCauDto.DongGiaoCaYeuCau dong = yeuCau.danhSachNguoiBenh().get(i);
                LuotKham lk = validatedEncounters.get(i);
                DongGiaoCa d = new DongGiaoCa();
                d.setBienBanGiaoCa(bb);
                d.setLuotKham(lk);
                d.setTinhTrang(dong.tinhTrang());
                d.setLuuY(dong.luuY());
                d.setCanHoiLai(Boolean.TRUE.equals(dong.canHoiLai()));
                dongGiaoCaRepository.save(d);
            }
        }
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "BienBanGiaoCa",
            bb.getId().toString(), null, Map.of("caTruc", bb.getCaTruc().name(), "trangThai", bb.getTrangThai().name()));
        return mapGiaoCa(bb);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận nhận ca từ biên bản giao ca điều dưỡng (UC-EMR-26)
     */
    @Transactional
    public EmrPhanHoiDto.BienBanGiaoCaPhanHoi nhanGiaoCa(UUID bienBanId) {
        BienBanGiaoCa bb = giaoCaRepository.findWithDetailsById(bienBanId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy biên bản giao ca."));
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyenVaPhamVi(
            "EMR-26", bb.getKhoaPhong().getId(), userNhanVienIdSafe(), null, "BienBanGiaoCa", bienBanId.toString()
        );
        if (bb.getNguoiGiao().getId().equals(user.nhanVienId())) {
            throw NgoaiLeHeThong.loiNghiepVu("Điều dưỡng nhận ca phải khác điều dưỡng giao ca.");
        }
        NhanVien nguoiNhan = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        bb.setNguoiNhan(nguoiNhan);
        bb.setThoiGianNhan(OffsetDateTime.now(VN_ZONE));
        bb.setTrangThai(BienBanGiaoCa.TrangThai.DA_NHAN);
        bb = giaoCaRepository.save(bb);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "BienBanGiaoCa",
            bb.getId().toString(), null, Map.of("trangThai", "DA_NHAN"));
        return mapGiaoCa(bb);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập và ký giấy ra viện kèm tóm tắt bệnh án theo Thông tư 32/2023/TT-BYT (UC-EMR-27)
     */
    @Transactional
    public EmrPhanHoiDto.GiayRaVienPhanHoi lapGiayRaVien(UUID luotKhamId, EmrYeuCauDto.LapGiayRaVienYeuCau yeuCau) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-27", luotKhamId, "GiayRaVien");
        traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();

        GiayRaVien grv = giayRaVienRepository.findByLuotKhamId(luotKhamId).orElseGet(() -> {
            GiayRaVien n = new GiayRaVien();
            n.setSoGiay(traCuuService.taoMaNgan("GRV"));
            n.setLuotKham(lk);
            return n;
        });
        if (grv.getTrangThai() == GiayRaVien.TrangThai.DA_KY) {
            throw NgoaiLeHeThong.loiNghiepVu("Giấy ra viện đã ký phát hành.");
        }
        grv.setNgayRaVien(yeuCau.ngayRaVien() != null ? yeuCau.ngayRaVien() : LocalDate.now(clock));
        grv.setChanDoanRaVien(yeuCau.chanDoanRaVien().trim());
        grv.setTomTatBenhAn(yeuCau.tomTatBenhAn().trim());
        grv.setPhuongPhapDieuTri(yeuCau.phuongPhapDieuTri().trim());
        grv.setLoiDan(yeuCau.loiDan());

        String hash = null;
        if (Boolean.TRUE.equals(yeuCau.kyPhatHanh())) {
            nhanSuService.kiemTraDuDieuKienHanhNghe(user.nhanVienId(), "ký phát hành giấy ra viện");
            xacThucService.xacThucLaiMatKhau(user.taiKhoanId(), yeuCau.matKhauXacNhan());
            hash = BaoMatHashUtil.sha256Hex(grv.getSoGiay() + "|" + lk.getId() + "|" + grv.getChanDoanRaVien() + "|" + grv.getTomTatBenhAn());
            grv.setNguoiKy(nhanSuService.timNhanVienTheoId(user.nhanVienId()));
            grv.setTrangThai(GiayRaVien.TrangThai.DA_KY);
            grv.setHashNoiDung(hash);
            lk.setTrangThai(LuotKham.TrangThai.DA_RA_VIEN);
            lk.setThoiGianKetThuc(OffsetDateTime.now(clock));
            lk.setKetLuan(yeuCau.chanDoanRaVien().trim());
            luotKhamRepository.save(lk);
        } else {
            grv.setTrangThai(GiayRaVien.TrangThai.NHAP);
        }
        grv = giayRaVienRepository.save(grv);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "GiayRaVien",
            grv.getSoGiay(), null, Map.of("trangThai", grv.getTrangThai().name(), "hashNoiDung", hash != null ? hash : ""));
        return new EmrPhanHoiDto.GiayRaVienPhanHoi(
            grv.getId(), grv.getSoGiay(), grv.getNgayRaVien(), grv.getChanDoanRaVien(),
            grv.getTomTatBenhAn(), grv.getPhuongPhapDieuTri(), grv.getLoiDan(),
            grv.getNguoiKy() != null ? grv.getNguoiKy().getHoTen() : null, grv.getTrangThai(), grv.getHashNoiDung()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Lập giấy chuyển tuyến tới cơ sở KCB tuyến trên/khác (UC-EMR-28)
     */
    @Transactional
    public EmrPhanHoiDto.GiayChuyenTuyenPhanHoi lapGiayChuyenTuyen(
        UUID luotKhamId, EmrYeuCauDto.LapGiayChuyenTuyenYeuCau yeuCau
    ) {
        LuotKham lk = traCuuService.taiLuotKhamVaKiemTra("EMR-28", luotKhamId, "GiayChuyenTuyen");
        traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(lk);
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        NhanVien nguoiLap = nhanSuService.timNhanVienTheoId(user.nhanVienId());

        GiayChuyenTuyen gct = new GiayChuyenTuyen();
        gct.setSoGiay(traCuuService.taoMaNgan("GCT"));
        gct.setLuotKham(lk);
        gct.setNoiChuyenDen(yeuCau.noiChuyenDen().trim());
        gct.setLyDoChuyen(yeuCau.lyDoChuyen().trim());
        gct.setTinhTrangKhiChuyen(yeuCau.tinhTrangKhiChuyen());
        gct.setPhuongTien(yeuCau.phuongTien());
        gct.setNguoiLap(nguoiLap);
        gct.setTrangThai(Boolean.TRUE.equals(yeuCau.trinhDuyetNgay()) ? GiayChuyenTuyen.TrangThai.CHO_DUYET : GiayChuyenTuyen.TrangThai.NHAP);
        gct = giayChuyenTuyenRepository.save(gct);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.THEM, "GiayChuyenTuyen",
            gct.getSoGiay(), null, Map.of("noiChuyenDen", gct.getNoiChuyenDen(), "trangThai", gct.getTrangThai().name()));
        return mapGiayChuyenTuyen(gct);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Trưởng khoa duyệt giấy chuyển tuyến theo nguyên tắc bốn mắt V4 kèm SHA-256 (UC-EMR-28)
     */
    @Transactional
    public EmrPhanHoiDto.GiayChuyenTuyenPhanHoi duyetGiayChuyenTuyen(UUID giayId, boolean pheDuyet) {
        GiayChuyenTuyen gct = giayChuyenTuyenRepository.findWithDetailsById(giayId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy giấy chuyển tuyến."));
        LuotKham lk = gct.getLuotKham();
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyenVaPhamVi(
            "EMR-28", lk.getKhoaPhong().getId(), lk.getBacSiPhuTrach().getId(),
            lk.getNguoiBenh().getId(), "GiayChuyenTuyen", gct.getSoGiay()
        );
        traCuuService.kiemTraBenhAnChuaKhoaVaChuaHuy(lk);
        if (gct.getTrangThai() != GiayChuyenTuyen.TrangThai.CHO_DUYET) {
            throw NgoaiLeHeThong.loiNghiepVu("Chỉ giấy chuyển tuyến ở trạng thái Chờ duyệt mới được phê duyệt hoặc hủy.");
        }
        kiemTraQuyenService.kiemTraBonMat(
            gct.getNguoiLap().getId(), "EMR-28", "Người duyệt giấy chuyển tuyến phải khác bác sĩ lập."
        );
        NhanVien nguoiDuyet = nhanSuService.timNhanVienTheoId(user.nhanVienId());
        gct.setNguoiDuyet(nguoiDuyet);
        gct.setTrangThai(pheDuyet ? GiayChuyenTuyen.TrangThai.DA_DUYET : GiayChuyenTuyen.TrangThai.DA_HUY);
        String hash = null;
        if (pheDuyet) {
            hash = BaoMatHashUtil.sha256Hex(gct.getSoGiay() + "|" + lk.getId() + "|" + gct.getNoiChuyenDen() + "|" + gct.getLyDoChuyen());
            gct.setHashNoiDung(hash);
        }
        gct = giayChuyenTuyenRepository.save(gct);

        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.SUA, "GiayChuyenTuyen",
            gct.getSoGiay(), null, Map.of("trangThai", gct.getTrangThai().name(), "hashNoiDung", hash != null ? hash : ""));
        return mapGiayChuyenTuyen(gct);
    }

    private UUID userNhanVienIdSafe() {
        return kiemTraQuyenService.nguoiDungHienTai().nhanVienId();
    }

    private EmrPhanHoiDto.BienBanGiaoCaPhanHoi mapGiaoCa(BienBanGiaoCa bb) {
        List<EmrPhanHoiDto.DongGiaoCaPhanHoi> rows = dongGiaoCaRepository.findByBienBanGiaoCaId(bb.getId())
            .stream().map(d -> new EmrPhanHoiDto.DongGiaoCaPhanHoi(
                d.getId(), d.getLuotKham().getId(), d.getLuotKham().getMaLuotKham(),
                d.getLuotKham().getNguoiBenh().getHoTen(), d.getTinhTrang(), d.getLuuY(), d.isCanHoiLai()
            )).toList();
        return new EmrPhanHoiDto.BienBanGiaoCaPhanHoi(
            bb.getId(), bb.getKhoaPhong().getId(), bb.getKhoaPhong().getTenKhoa(),
            bb.getCaTruc(), bb.getNgay(), bb.getNguoiGiao().getHoTen(),
            bb.getNguoiNhan() != null ? bb.getNguoiNhan().getHoTen() : null,
            bb.getTrangThai(), bb.getThoiGianNhan(), rows
        );
    }

    private EmrPhanHoiDto.GiayChuyenTuyenPhanHoi mapGiayChuyenTuyen(GiayChuyenTuyen g) {
        return new EmrPhanHoiDto.GiayChuyenTuyenPhanHoi(
            g.getId(), g.getSoGiay(), g.getNoiChuyenDen(), g.getLyDoChuyen(),
            g.getTinhTrangKhiChuyen(), g.getPhuongTien(), g.getNguoiLap().getId(), g.getNguoiLap().getHoTen(),
            g.getNguoiDuyet() != null ? g.getNguoiDuyet().getHoTen() : null, g.getTrangThai(),
            g.getHashNoiDung()
        );
    }
}
