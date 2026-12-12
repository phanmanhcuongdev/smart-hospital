package vn.edu.ptit.smarthms.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;
import vn.edu.ptit.smarthms.common.api.ApiPhanHoi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Bộ lọc xác thực cookie HttpOnly phiên đăng nhập và nạp SecurityContext cho mỗi request API
 */
@Component
public class SessionCookieAuthenticationFilter extends OncePerRequestFilter {

    @Value("${app.security.cookie-name:SMARTHMS_SESSION}")
    private String cookieName;

    private final PhienXacThucService phienXacThucService;
    private final ObjectMapper objectMapper;

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Khởi tạo SessionCookieAuthenticationFilter và tiêm các phụ thuộc cần thiết qua constructor injection
     */
    public SessionCookieAuthenticationFilter(PhienXacThucService phienXacThucService, ObjectMapper objectMapper) {
        this.phienXacThucService = phienXacThucService;
        this.objectMapper = objectMapper;
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Bỏ qua lọc xác thực cookie đối với các endpoint công khai và tài nguyên tĩnh
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/api/")
            || path.startsWith("/api/actuator/health")
            || path.equals("/api/sys/dang-nhap")
            || path.equals("/api/sys/lay-lai-mat-khau")
            || path.equals("/api/sys/csrf");
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Xác thực cookie phiên, chặn truy cập nếu bắt buộc đổi mật khẩu và nạp quyền vào SecurityContext
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {

        String token = extractCookie(request, cookieName);
        PhienXacThucService.KetQuaKiemTraPhien ketQua = phienXacThucService.xacThucCookie(token, request.getRequestURI());

        if (ketQua instanceof PhienXacThucService.KetQuaCanDoiMatKhau) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(objectMapper.writeValueAsString(
                ApiPhanHoi.loi("Bạn phải đổi mật khẩu lần đầu trước khi sử dụng chức năng này.")
            ));
            return;
        }

        if (ketQua instanceof PhienXacThucService.KetQuaHopLe(HmsUserPrincipal principal)) {
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            for (String r : principal.roleCodes()) {
                authorities.add(new SimpleGrantedAuthority(r));
            }
            for (String p : principal.permissions().keySet()) {
                authorities.add(new SimpleGrantedAuthority("PERM_" + p));
            }
            var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Người thực hiện: Phùng Xuân Nam
     * Mục đích: Trích xuất giá trị cookie phiên theo tên từ HttpServletRequest
     */
    private String extractCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }
}
