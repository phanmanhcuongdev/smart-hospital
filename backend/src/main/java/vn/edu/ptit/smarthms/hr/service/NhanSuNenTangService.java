package vn.edu.ptit.smarthms.hr.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.smarthms.common.api.NgoaiLeHeThong;
import vn.edu.ptit.smarthms.common.security.HmsUserPrincipal;
import vn.edu.ptit.smarthms.common.security.KiemTraQuyenService;
import vn.edu.ptit.smarthms.common.util.ChuanHoaChuoi;
import vn.edu.ptit.smarthms.hr.domain.KhoaPhong;
import vn.edu.ptit.smarthms.hr.domain.NhanVien;
import vn.edu.ptit.smarthms.hr.repository.GiayPhepHanhNgheRepository;
import vn.edu.ptit.smarthms.hr.repository.KhoaPhongRepository;
import vn.edu.ptit.smarthms.hr.repository.NhanVienRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Dịch vụ nền tảng của HR phục vụ SYS và EMR giao tiếp đúng ranh giới tầng Service (NOI-HR-SYS-01, NOI-HR-EMR-01)
 */
@Service
@Transactional(readOnly = true)
public class NhanSuNenTangService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final NhanVienRepository nhanVienRepository;
    private final KhoaPhongRepository khoaPhongRepository;
    private final GiayPhepHanhNgheRepository giayPhepHanhNgheRepository;
    private final KiemTraQuyenService kiemTraQuyenService;

    public NhanSuNenTangService(
        NhanVienRepository nhanVienRepository,
        KhoaPhongRepository khoaPhongRepository,
        GiayPhepHanhNgheRepository giayPhepHanhNgheRepository,
        KiemTraQuyenService kiemTraQuyenService
    ) {
        this.nhanVienRepository = nhanVienRepository;
        this.khoaPhongRepository = khoaPhongRepository;
        this.giayPhepHanhNgheRepository = giayPhepHanhNgheRepository;
        this.kiemTraQuyenService = kiemTraQuyenService;
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tìm nhân viên theo UUID kèm thông tin khoa phòng và vị trí việc làm
     */
    public NhanVien timNhanVienTheoId(UUID id) {
        return nhanVienRepository.findWithDetailsById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy hồ sơ nhân viên."));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tìm khoa phòng theo UUID
     */
    public KhoaPhong timKhoaPhongTheoId(UUID id) {
        return khoaPhongRepository.findById(id)
            .orElseThrow(() -> NgoaiLeHeThong.khongTimThay("Không tìm thấy khoa phòng."));
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tra cứu nhân viên đang làm việc chưa có tài khoản phục vụ UC-SYS-05
     */
    public Page<NhanVien> timNhanVienChuaCoTaiKhoan(String tuKhoa, int trang, int kichThuoc) {
        int size = Math.min(Math.max(kichThuoc, 1), 50);
        return nhanVienRepository.timNhanVienChuaCoTaiKhoan(
            ChuanHoaChuoi.khongDau(tuKhoa),
            PageRequest.of(Math.max(trang, 0), size)
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tra cứu khoa phòng phục vụ các ô tìm kiếm có gợi ý liên module
     */
    public Page<KhoaPhong> traCuuKhoaPhong(String tuKhoa, KhoaPhong.LoaiKhoa loaiKhoa, boolean chiHoatDong, int trang, int kichThuoc) {
        int size = Math.min(Math.max(kichThuoc, 1), 50);
        return khoaPhongRepository.timKiem(
            ChuanHoaChuoi.khongDau(tuKhoa),
            loaiKhoa,
            chiHoatDong,
            PageRequest.of(Math.max(trang, 0), size)
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tra cứu nhân viên phục vụ autocomplete HR, SYS, EMR; chỉ khớp CCCD khi có phạm vi toàn viện HR-01 và chặn QTHT (BR-HR-12/15, PQ-04)
     */
    public Page<NhanVien> traCuuNhanVien(String tuKhoa, UUID khoaId, NhanVien.TrangThai trangThai, int trang, int kichThuoc) {
        HmsUserPrincipal user = kiemTraQuyenService.nguoiDungHienTai();
        if (user.roleCodes().contains("ROLE_QTHT")) {
            throw NgoaiLeHeThong.khongCoQuyen(
                "Quản trị hệ thống không truy cập dữ liệu nhân sự qua API tra cứu phụ trợ (PQ-04).");
        }
        boolean choPhepTimTheoCanCuoc = user.coPhamViToanVien("HR-01");
        int size = Math.min(Math.max(kichThuoc, 1), 50);
        return nhanVienRepository.timTheoBoLoc(
            ChuanHoaChuoi.khongDau(tuKhoa),
            khoaId,
            null,
            trangThai,
            choPhepTimTheoCanCuoc,
            PageRequest.of(Math.max(trang, 0), size)
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Tra cứu bác sĩ đủ điều kiện và lọc giấy phép trước khi phân trang cho EMR (B5)
     */
    public Page<NhanVien> traCuuBacSiDuDieuKien(String tuKhoa, UUID khoaId, LocalDate ngayKiemTra, int trang, int kichThuoc) {
        int size = Math.min(Math.max(kichThuoc, 1), 15);
        return nhanVienRepository.timBacSiDuDieuKien(
            ChuanHoaChuoi.khongDau(tuKhoa), khoaId, ngayKiemTra, PageRequest.of(Math.max(trang, 0), size)
        );
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm tra bác sĩ/nhân viên y tế còn đang làm việc và có giấy phép hành nghề hợp lệ (NOI-HR-EMR-01)
     */
    public void kiemTraDuDieuKienHanhNghe(UUID nhanVienId, String hanhDong) {
        NhanVien nv = timNhanVienTheoId(nhanVienId);
        if (nv.getTrangThai() != NhanVien.TrangThai.DANG_LAM_VIEC) {
            throw NgoaiLeHeThong.loiNghiepVu("Nhân viên không ở trạng thái đang làm việc, không thể " + hanhDong + ".");
        }
        LocalDate today = LocalDate.now(VN_ZONE);
        if (!giayPhepHanhNgheRepository.coGiayPhepHopLe(nhanVienId, today)) {
            throw NgoaiLeHeThong.loiNghiepVu("Nhân viên chưa có giấy phép hành nghề đã xác minh còn hiệu lực để " + hanhDong + ".");
        }
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Kiểm tra bác sĩ đúng vị trí, khoa và giấy phép còn hiệu lực trước khi mở lượt (B5)
     */
    public void kiemTraBacSiChoLuotKham(UUID bacSiId, UUID khoaId) {
        NhanVien bacSi = timNhanVienTheoId(bacSiId);
        String maViTri = bacSi.getViTriViecLam() != null ? bacSi.getViTriViecLam().getMaViTri() : null;
        if (!"BS".equals(maViTri) && !"BSCK".equals(maViTri)) {
            throw NgoaiLeHeThong.loiNghiepVu("Người phụ trách lượt khám phải có vị trí Bác sĩ hoặc Bác sĩ chuyên khoa.");
        }
        if (bacSi.getKhoaPhong() == null || !bacSi.getKhoaPhong().getId().equals(khoaId)) {
            throw NgoaiLeHeThong.loiNghiepVu("Bác sĩ phụ trách phải thuộc khoa/phòng của lượt khám.");
        }
        kiemTraDuDieuKienHanhNghe(bacSiId, "phụ trách lượt khám");
    }
}
