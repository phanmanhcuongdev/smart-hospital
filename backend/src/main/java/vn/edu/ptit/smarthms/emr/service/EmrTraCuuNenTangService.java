package vn.edu.ptit.smarthms.emr.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
import vn.edu.ptit.smarthms.emr.domain.BenhAn;
import vn.edu.ptit.smarthms.emr.domain.DanhMucICD10;
import vn.edu.ptit.smarthms.emr.domain.DiUng;
import vn.edu.ptit.smarthms.emr.domain.DichVu;
import vn.edu.ptit.smarthms.emr.domain.LuotKham;
import vn.edu.ptit.smarthms.emr.domain.NguoiBenh;
import vn.edu.ptit.smarthms.emr.domain.TheBHYT;
import vn.edu.ptit.smarthms.emr.domain.Thuoc;
import vn.edu.ptit.smarthms.emr.repository.BenhAnRepository;
import vn.edu.ptit.smarthms.emr.repository.DanhMucICD10Repository;
import vn.edu.ptit.smarthms.emr.repository.DiUngRepository;
import vn.edu.ptit.smarthms.emr.repository.DichVuRepository;
import vn.edu.ptit.smarthms.emr.repository.LoThuocRepository;
import vn.edu.ptit.smarthms.emr.repository.LuotKhamRepository;
import vn.edu.ptit.smarthms.emr.repository.NguoiBenhRepository;
import vn.edu.ptit.smarthms.emr.repository.TheBHYTRepository;
import vn.edu.ptit.smarthms.emr.repository.ThuocRepository;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.repository.GiayPhepHanhNgheRepository;
import vn.edu.ptit.smarthms.hr.service.NhanSuNenTangService;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Dịch vụ tra cứu tích hợp tối thiểu PAT/PHA/ICD-10/Dịch vụ và kiểm tra phạm vi truy cập chung cho toàn module EMR (DEV-005)
 */
@Service
@Transactional(readOnly = true)
public class EmrTraCuuNenTangService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final NguoiBenhRepository nguoiBenhRepository;
    private final TheBHYTRepository theBhytRepository;
    private final DiUngRepository diUngRepository;
    private final DanhMucICD10Repository icd10Repository;
    private final DichVuRepository dichVuRepository;
    private final ThuocRepository thuocRepository;
    private final LoThuocRepository loThuocRepository;
    private final LuotKhamRepository luotKhamRepository;
    private final BenhAnRepository benhAnRepository;
    private final NhanSuNenTangService nhanSuService;
    private final GiayPhepHanhNgheRepository giayPhepRepository;
    private final KiemTraQuyenService kiemTraQuyenService;
    private final NhatKyHoatDongService nhatKyService;

    public EmrTraCuuNenTangService(
        NguoiBenhRepository nguoiBenhRepository,
        TheBHYTRepository theBhytRepository,
        DiUngRepository diUngRepository,
        DanhMucICD10Repository icd10Repository,
        DichVuRepository dichVuRepository,
        ThuocRepository thuocRepository,
        LoThuocRepository loThuocRepository,
        LuotKhamRepository luotKhamRepository,
        BenhAnRepository benhAnRepository,
        NhanSuNenTangService nhanSuService,
        GiayPhepHanhNgheRepository giayPhepRepository,
        KiemTraQuyenService kiemTraQuyenService,
        NhatKyHoatDongService nhatKyService
    ) {
        this.nguoiBenhRepository = nguoiBenhRepository;
        this.theBhytRepository = theBhytRepository;
        this.diUngRepository = diUngRepository;
        this.icd10Repository = icd10Repository;
        this.dichVuRepository = dichVuRepository;
        this.thuocRepository = thuocRepository;
        this.loThuocRepository = loThuocRepository;
        this.luotKhamRepository = luotKhamRepository;
        this.benhAnRepository = benhAnRepository;
        this.nhanSuService = nhanSuService;
        this.giayPhepRepository = giayPhepRepository;
        this.kiemTraQuyenService = kiemTraQuyenService;
        this.nhatKyService = nhatKyService;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Kiểm tra lượt khám chưa hủy/kết thúc và bệnh án chưa khóa DA_KHOA trước khi ghi dữ liệu lâm sàng (RV-006)
     */
    public void kiemTraHoSoMoDeGhi(LuotKham lk) {
        if (lk.getTrangThai() == LuotKham.TrangThai.DA_HUY) {
            throw NgoaiLeHeThong.loiNghiepVu("Lượt khám đã hủy, không thể ghi hoặc sửa dữ liệu chuyên môn.");
        }
        if (lk.getTrangThai() == LuotKham.TrangThai.HOAN_THANH || lk.getTrangThai() == LuotKham.TrangThai.DA_RA_VIEN) {
            throw NgoaiLeHeThong.loiNghiepVu("Lượt khám đã hoàn tất hoặc ra viện, không thể ghi thêm dữ liệu lâm sàng.");
        }
        kiemTraBenhAnChuaKhoaVaChuaHuy(lk);
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Chặn thao tác ghi khi lượt khám đã hủy hoặc bệnh án đã khóa DA_KHOA (RV-006)
     */
    public void kiemTraBenhAnChuaKhoaVaChuaHuy(LuotKham lk) {
        if (lk.getTrangThai() == LuotKham.TrangThai.DA_HUY) {
            throw NgoaiLeHeThong.loiNghiepVu("Lượt khám đã hủy, không thể thao tác.");
        }
        benhAnRepository.findByLuotKhamId(lk.getId()).ifPresent(ba -> {
            if (ba.getTrangThai() == BenhAn.TrangThai.DA_KHOA) {
                throw NgoaiLeHeThong.loiNghiepVu(
                    "Bệnh án đã khóa theo Thông tư 13/2025. Vui lòng lập bản bổ sung (UC-EMR-31)."
                );
            }
        });
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu bác sĩ phụ trách tối thiểu cho màn hình mở lượt khám mà không cần quyền HR-01 (TD-ISS-03, RV-002)
     */
    public TrangPhanHoi<EmrPhanHoiDto.BacSiTraCuuPhanHoi> traCuuBacSiChoEmr(
        String tuKhoa, UUID khoaId, int trang, int kichThuoc
    ) {
        yeuCauQuyenEmrBatKy("NhanVienBacSi");
        LocalDate today = LocalDate.now(VN_ZONE);
        Page<NhanVien> page = nhanSuService.traCuuBacSiDuDieuKien(tuKhoa, khoaId, today, trang, kichThuoc);
        return TrangPhanHoi.tuPage(page.map(nv -> new EmrPhanHoiDto.BacSiTraCuuPhanHoi(
            nv.getId(),
            nv.getMaNhanVien(),
            nv.getHoTen(),
            nv.getKhoaPhong() != null ? nv.getKhoaPhong().getTenKhoa() : null,
            nv.getViTriViecLam() != null ? nv.getViTriViecLam().getTenViTri() : null,
            giayPhepRepository.coGiayPhepHopLe(nv.getId(), today)
        )));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu định danh lượt khám tối thiểu ngoài phạm vi để mở hồ sơ khẩn cấp T 4 giờ (UC-EMR-34, RV-004)
     */
    @Transactional
    public TrangPhanHoi<EmrPhanHoiDto.HoSoKhanCapTraCuuPhanHoi> timHoSoMoKhanCap(
        String tuKhoa, int trang, int kichThuoc
    ) {
        HmsUserPrincipal user = kiemTraQuyenService.yeuCauQuyen("EMR-34", "QuyenKhanCapTraCuu", tuKhoa);
        String kw = ChuanHoaChuoi.khongDau(tuKhoa);
        if (kw.length() < 2) {
            return new TrangPhanHoi<>(List.of(), 0, Math.min(Math.max(kichThuoc, 1), 10), 0, 0);
        }
        Specification<LuotKham> spec = (root, query, cb) -> {
            var nb = root.join("nguoiBenh");
            return cb.and(
                cb.notEqual(root.get("trangThai"), LuotKham.TrangThai.DA_HUY),
                cb.or(
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("maLuotKham"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, nb.get("maNguoiBenh"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, nb.get("hoTen"), kw)
                )
            );
        };
        Page<LuotKham> page = luotKhamRepository.findAll(
            spec,
            PageRequest.of(
                Math.max(trang, 0),
                Math.min(Math.max(kichThuoc, 1), 10),
                org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "thoiGianVao")
            )
        );
        nhatKyService.ghiThanhCong(user.taiKhoanId(), "EMR", NhatKy.ThaoTac.XEM, "TraCuuKhanCap",
            tuKhoa.trim(), null, Map.of("soKetQua", page.getNumberOfElements()));
        return TrangPhanHoi.tuPage(page.map(lk -> new EmrPhanHoiDto.HoSoKhanCapTraCuuPhanHoi(
            lk.getId(),
            lk.getMaLuotKham(),
            lk.getNguoiBenh().getMaNguoiBenh(),
            lk.getNguoiBenh().getHoTen(),
            lk.getKhoaPhong() != null ? lk.getKhoaPhong().getTenKhoa() : null,
            lk.getTrangThai(),
            lk.getThoiGianVao()
        )));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu định danh bệnh án toàn viện theo từ khóa để lập phiếu mượn (UC-EMR-33, RV-004)
     */
    @Transactional(readOnly = true)
    public TrangPhanHoi<EmrPhanHoiDto.BenhAnTraCuuMuonPhanHoi> traCuuBenhAnChoMuon(
        String tuKhoa, int trang, int kichThuoc
    ) {
        kiemTraQuyenService.yeuCauQuyen("EMR-33", "BenhAnTraCuuMuon", tuKhoa);
        String kw = ChuanHoaChuoi.khongDau(tuKhoa);
        if (kw.length() < 2) {
            return new TrangPhanHoi<>(List.of(), 0, Math.min(Math.max(kichThuoc, 1), 15), 0, 0);
        }
        Specification<BenhAn> spec = (root, query, cb) -> {
            var lk = root.join("luotKham");
            var nb = lk.join("nguoiBenh");
            return cb.or(
                cb.and(cb.equal(root.get("trangThai"), BenhAn.TrangThai.DA_KHOA), ChuanHoaChuoi.likeKhongDau(cb, root.get("maBenhAn"), kw)),
                cb.and(cb.equal(root.get("trangThai"), BenhAn.TrangThai.DA_KHOA), ChuanHoaChuoi.likeKhongDau(cb, lk.get("maLuotKham"), kw)),
                cb.and(cb.equal(root.get("trangThai"), BenhAn.TrangThai.DA_KHOA), ChuanHoaChuoi.likeKhongDau(cb, nb.get("maNguoiBenh"), kw)),
                cb.and(cb.equal(root.get("trangThai"), BenhAn.TrangThai.DA_KHOA), ChuanHoaChuoi.likeKhongDau(cb, nb.get("hoTen"), kw))
            );
        };
        Page<BenhAn> page = benhAnRepository.findAll(
            spec,
            PageRequest.of(
                Math.max(trang, 0),
                Math.min(Math.max(kichThuoc, 1), 15),
                org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "ngayTao")
            )
        );
        return TrangPhanHoi.tuPage(page.map(ba -> new EmrPhanHoiDto.BenhAnTraCuuMuonPhanHoi(
            ba.getId(),
            ba.getMaBenhAn(),
            ba.getLuotKham().getMaLuotKham(),
            ba.getLuotKham().getNguoiBenh().getMaNguoiBenh(),
            ba.getLuotKham().getNguoiBenh().getHoTen(),
            ba.getLuotKham().getKhoaPhong() != null ? ba.getLuotKham().getKhoaPhong().getTenKhoa() : null,
            ba.getTrangThai()
        )));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Xác nhận người dùng hiện tại có ít nhất một quyền nghiệp vụ thuộc EMR (chặn QTHT/nhóm ngoài EMR theo PQ-04)
     */
    public HmsUserPrincipal yeuCauQuyenEmrBatKy(String doiTuong) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        boolean coQuyenEmr = user.permissions().keySet().stream().anyMatch(k -> k.startsWith("EMR-"));
        if (!coQuyenEmr) {
            nhatKyService.ghiDocLap(user.taiKhoanId(), null, "EMR", NhatKy.ThaoTac.XEM, doiTuong, null,
                Map.of("lyDo", "Không có quyền thuộc phân hệ EMR"), NhatKy.KetQua.TU_CHOI);
            throw NgoaiLeHeThong.khongCoQuyen("Bạn không có quyền truy cập dữ liệu khám chữa bệnh EMR.");
        }
        return user;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tải lượt khám và kiểm tra đồng thời mã quyền + phạm vi R/K/V/V4/T chống IDOR
     */
    public LuotKham taiLuotKhamVaKiemTra(String maQuyen, UUID luotKhamId, String doiTuong) {
        LuotKham lk = luotKhamRepository.findWithDetailsById(luotKhamId)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy lượt khám."));
        kiemTraQuyenService.yeuCauQuyenVaPhamVi(
            maQuyen,
            lk.getKhoaPhong().getId(),
            lk.getBacSiPhuTrach().getId(),
            lk.getNguoiBenh().getId(),
            doiTuong,
            lk.getMaLuotKham()
        );
        return lk;
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tải lượt khám cho kỹ thuật viên cận lâm sàng theo khoa thực hiện chỉ định CLS (EMR-12, 13)
     */
    public HmsUserPrincipal kiemTraPhamViKhoaCls(String maQuyen, UUID khoaThucHienId, UUID bacSiChiDinhId,
                                                  UUID nguoiBenhId, String doiTuong, String maDoiTuong) {
        return kiemTraQuyenService.yeuCauQuyenVaPhamVi(
            maQuyen, khoaThucHienId, bacSiChiDinhId, nguoiBenhId, doiTuong, maDoiTuong
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu hồ sơ người bệnh từ PAT kèm BHYT và cảnh báo dị ứng phục vụ autocomplete (NOI-PAT-EMR-01)
     */
    public TrangPhanHoi<EmrPhanHoiDto.NguoiBenhTomTatPhanHoi> traCuuNguoiBenh(String tuKhoa, int trang, int kichThuoc) {
        yeuCauQuyenEmrBatKy("NguoiBenh");
        String kw = ChuanHoaChuoi.khongDau(tuKhoa);
        int pageSize = Math.min(Math.max(kichThuoc, 1), 10);
        if (kw.length() < 2) {
            return new TrangPhanHoi<>(List.of(), 0, pageSize, 0, 0);
        }
        Specification<NguoiBenh> spec = (root, query, cb) -> {
            return cb.and(
                cb.equal(root.get("trangThai"), NguoiBenh.TrangThai.HOAT_DONG),
                cb.or(
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("maNguoiBenh"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("hoTen"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("soDienThoai"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("soDinhDanh"), kw)
                )
            );
        };
        Page<NguoiBenh> page = nguoiBenhRepository.findAll(
            spec, PageRequest.of(Math.max(trang, 0), pageSize)
        );
        return TrangPhanHoi.tuPage(page.map(this::mapNguoiBenh));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh mục ICD-10 theo mã hoặc tên bệnh cho autocomplete chẩn đoán (UC-EMR-07)
     */
    public TrangPhanHoi<EmrPhanHoiDto.Icd10PhanHoi> traCuuIcd10(String tuKhoa, int trang, int kichThuoc) {
        yeuCauQuyenEmrBatKy("DanhMucICD10");
        String kw = ChuanHoaChuoi.khongDau(tuKhoa);
        Specification<DanhMucICD10> spec = (root, query, cb) -> {
            if (kw.isEmpty()) {
                return cb.isTrue(root.get("dangDung"));
            }
            return cb.and(
                cb.isTrue(root.get("dangDung")),
                cb.or(
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("maICD"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("tenBenh"), kw)
                )
            );
        };
        Page<DanhMucICD10> page = icd10Repository.findAll(
            spec, PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 30))
        );
        return TrangPhanHoi.tuPage(page.map(d -> new EmrPhanHoiDto.Icd10PhanHoi(
            d.getId(), d.getMaICD(), d.getTenBenh(), d.getChuong()
        )));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu danh mục dịch vụ kỹ thuật cận lâm sàng cho autocomplete (UC-EMR-10)
     */
    public TrangPhanHoi<EmrPhanHoiDto.DichVuPhanHoi> traCuuDichVuCls(
        String tuKhoa, DichVu.NhomDichVu nhomDichVu, int trang, int kichThuoc
    ) {
        yeuCauQuyenEmrBatKy("DichVu");
        String kw = ChuanHoaChuoi.khongDau(tuKhoa);
        Specification<DichVu> spec = (root, query, cb) -> {
            var preds = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            preds.add(cb.isTrue(root.get("dangDung")));
            if (nhomDichVu != null) {
                preds.add(cb.equal(root.get("nhomDichVu"), nhomDichVu));
            }
            if (!kw.isEmpty()) {
                preds.add(cb.or(
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("maDichVu"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("tenDichVu"), kw)
                ));
            }
            return cb.and(preds.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        Page<DichVu> page = dichVuRepository.findAll(
            spec, PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 30))
        );
        return TrangPhanHoi.tuPage(page.map(dv -> new EmrPhanHoiDto.DichVuPhanHoi(
            dv.getId(), dv.getMaDichVu(), dv.getTenDichVu(), dv.getNhomDichVu(), dv.isThuocDanhMucBHYT()
        )));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Tra cứu thuốc từ PHA kèm tồn kho dự kiến (fallback "Chưa rõ tồn") phục vụ kê đơn và y lệnh (NOI-PHA-EMR-01)
     */
    public TrangPhanHoi<EmrPhanHoiDto.ThuocTraCuuPhanHoi> traCuuThuoc(String tuKhoa, int trang, int kichThuoc) {
        yeuCauQuyenEmrBatKy("Thuoc");
        String kw = ChuanHoaChuoi.khongDau(tuKhoa);
        LocalDate today = LocalDate.now(VN_ZONE);
        Specification<Thuoc> spec = (root, query, cb) -> {
            if (kw.isEmpty()) {
                return cb.isTrue(root.get("dangDung"));
            }
            return cb.and(
                cb.isTrue(root.get("dangDung")),
                cb.or(
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("maThuoc"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("tenThuongMai"), kw),
                    ChuanHoaChuoi.likeKhongDau(cb, root.get("hoatChat"), kw)
                )
            );
        };
        Page<Thuoc> page = thuocRepository.findAll(
            spec, PageRequest.of(Math.max(trang, 0), Math.min(Math.max(kichThuoc, 1), 30))
        );
        return TrangPhanHoi.tuPage(page.map(t -> {
            Integer ton = null;
            String trangThaiTon = "Chưa rõ tồn";
            try {
                Integer raw = loThuocRepository.tongTonKhaDung(t.getId(), today);
                if (raw != null) {
                    ton = raw;
                    trangThaiTon = ton > 0 ? "Còn " + ton + " " + t.getDonViTinh() : "Hết tồn kho dự kiến";
                }
            } catch (Exception ignored) {
                // Fallback an toàn theo NOI-PHA-EMR-01: giữ ton = null ("Chưa rõ tồn"), không đánh đồng với tồn = 0
            }
            return new EmrPhanHoiDto.ThuocTraCuuPhanHoi(
                t.getId(), t.getMaThuoc(), t.getHoatChat(), t.getMaHoatChat(),
                t.getTenThuongMai(), t.getHamLuong(), t.getDonViTinh(), t.getDuongDung(),
                t.getNhomKiemSoat(), ton, trangThaiTon
            );
        }));
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ánh xạ người bệnh sang DTO tóm tắt kèm thẻ BHYT đang dùng và danh sách dị ứng
     */
    public EmrPhanHoiDto.NguoiBenhTomTatPhanHoi mapNguoiBenh(NguoiBenh nb) {
        List<TheBHYT> bhytList = theBhytRepository.findByNguoiBenhIdAndTrangThai(nb.getId(), TheBHYT.TrangThai.DANG_DUNG);
        TheBHYT the = bhytList.isEmpty() ? null : bhytList.get(0);
        List<String> diUngs = diUngRepository.findByNguoiBenhIdAndTrangThai(nb.getId(), DiUng.TrangThai.DANG_GHI_NHAN)
            .stream()
            .map(d -> d.getTacNhan() + " (" + d.getMucDo().name() + ")")
            .toList();
        return new EmrPhanHoiDto.NguoiBenhTomTatPhanHoi(
            nb.getId(),
            nb.getMaNguoiBenh(),
            nb.getHoTen(),
            nb.getNgaySinh(),
            nb.getGioiTinh(),
            ChuanHoaChuoi.cheCanCuoc(nb.getSoDinhDanh()),
            nb.getDiaChi(),
            nb.getSoDienThoai(),
            the != null ? the.getMaThe() : null,
            the != null ? the.getMucHuong() : null,
            diUngs
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Ánh xạ thực thể LuotKham sang DTO tóm tắt chuẩn thống nhất
     */
    public EmrPhanHoiDto.LuotKhamTomTatPhanHoi mapLuotKham(LuotKham lk) {
        return new EmrPhanHoiDto.LuotKhamTomTatPhanHoi(
            lk.getId(),
            lk.getMaLuotKham(),
            lk.getNguoiBenh().getId(),
            lk.getNguoiBenh().getMaNguoiBenh(),
            lk.getNguoiBenh().getHoTen(),
            lk.getNguoiBenh().getNgaySinh(),
            lk.getKhoaPhong().getId(),
            lk.getKhoaPhong().getTenKhoa(),
            lk.getBacSiPhuTrach().getId(),
            lk.getBacSiPhuTrach().getHoTen(),
            lk.getLoaiLuotKham(),
            lk.getLyDoDenKham(),
            lk.getThoiGianVao(),
            lk.getThoiGianKetThuc(),
            lk.getTrangThai(),
            lk.getKetLuan(),
            lk.getHenTaiKham(),
            lk.getPhienBan()
        );
    }

    /**
     * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
     * Mục đích: Sinh mã nghiệp vụ ngắn duy nhất theo tiền tố cho lượt khám, chỉ định, đơn thuốc, giấy tờ
     */
    public String taoMaNgan(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
