package vn.edu.ptit.smarthms.common.audit;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vn.edu.ptit.smarthms.hr.domain.SuKienNhanSu;
import vn.edu.ptit.smarthms.sys.domain.NhatKy;
import vn.edu.ptit.smarthms.sys.domain.TaiKhoan;
import vn.edu.ptit.smarthms.sys.repository.NhatKyRepository;
import vn.edu.ptit.smarthms.sys.repository.TaiKhoanRepository;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Dịch vụ ghi nhật ký bất biến vào tblNhatKy dùng chung cho toàn hệ thống (BR-SYS-10, UC-SYS-13)
 */
@Service
public class NhatKyHoatDongService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final NhatKyRepository nhatKyRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Khởi tạo NhatKyHoatDongService và tiêm các phụ thuộc cần thiết qua constructor injection
     */
    public NhatKyHoatDongService(NhatKyRepository nhatKyRepository, TaiKhoanRepository taiKhoanRepository) {
        this.nhatKyRepository = nhatKyRepository;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Ghi nhật ký thao tác thành công trong transaction hiện hành
     */
    @Transactional
    public void ghiThanhCong(UUID taiKhoanId, String module, NhatKy.ThaoTac thaoTac, String doiTuong, String maDoiTuong,
                             Map<String, Object> giaTriCu, Map<String, Object> giaTriMoi) {
        luuNhatKy(taiKhoanId, null, module, thaoTac, doiTuong, maDoiTuong, giaTriCu, giaTriMoi, NhatKy.KetQua.THANH_CONG);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Ghi nhật ký thao tác thành công gắn liên kết sự kiện nhân sự trong cùng transaction
     */
    @Transactional
    public void ghiThanhCongVoiSuKien(UUID taiKhoanId, SuKienNhanSu suKien, String module, NhatKy.ThaoTac thaoTac,
                                      String doiTuong, String maDoiTuong, Map<String, Object> giaTriCu,
                                      Map<String, Object> giaTriMoi) {
        luuNhatKy(taiKhoanId, suKien, module, thaoTac, doiTuong, maDoiTuong, giaTriCu, giaTriMoi, NhatKy.KetQua.THANH_CONG);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Ghi nhật ký từ chối truy cập hoặc lỗi bằng transaction độc lập REQUIRES_NEW để không mất dấu vết khi rollback
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ghiDocLap(UUID taiKhoanId, SuKienNhanSu suKien, String module, NhatKy.ThaoTac thaoTac,
                          String doiTuong, String maDoiTuong, Map<String, Object> giaTriMoi, NhatKy.KetQua ketQua) {
        luuNhatKy(taiKhoanId, suKien, module, thaoTac, doiTuong, maDoiTuong, null, giaTriMoi, ketQua);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Khởi tạo đối tượng NhatKy và lưu vào bảng tblNhatKy (chỉ thêm mới)
     */
    private void luuNhatKy(UUID taiKhoanId, SuKienNhanSu suKien, String module, NhatKy.ThaoTac thaoTac,
                           String doiTuong, String maDoiTuong, Map<String, Object> giaTriCu,
                           Map<String, Object> giaTriMoi, NhatKy.KetQua ketQua) {
        NhatKy nk = new NhatKy();
        nk.setThoiDiem(OffsetDateTime.now(VN_ZONE));
        if (taiKhoanId != null) {
            TaiKhoan tkRef = taiKhoanRepository.getReferenceById(taiKhoanId);
            nk.setTaiKhoan(tkRef);
        }
        nk.setSuKienNhanSu(suKien);
        nk.setModule(module);
        nk.setThaoTac(thaoTac);
        nk.setDoiTuong(doiTuong);
        nk.setMaDoiTuong(maDoiTuong != null && maDoiTuong.length() > 50 ? maDoiTuong.substring(0, 50) : maDoiTuong);
        nk.setGiaTriCu(giaTriCu);
        nk.setGiaTriMoi(giaTriMoi);
        nk.setMayTram(layDiaChiMayTram());
        nk.setKetQua(ketQua);
        nhatKyRepository.save(nk);
    }

    private String layDiaChiMayTram() {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            HttpServletRequest req = servletAttrs.getRequest();
            String ip = req.getHeader("X-Real-IP");
            if (ip == null || ip.isBlank()) {
                ip = req.getRemoteAddr();
            }
            return ip != null && ip.length() > 100 ? ip.substring(0, 100) : ip;
        }
        return "internal";
    }
}
