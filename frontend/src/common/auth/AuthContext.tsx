import { createContext, ReactNode, useCallback, useContext, useEffect, useState } from 'react';
import { registerUnauthorizedHandler } from '../api/httpClient';
import { sysApi } from '../../modules/sys/sysApi';
import { TaiKhoanPhanHoi } from '../../modules/sys/sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Context quản lý phiên đăng nhập, danh sách vai trò và kiểm tra mã quyền phía giao diện
 */

interface AuthContextValue {
  user: TaiKhoanPhanHoi | null;
  loading: boolean;
  hasPerm: (code: string) => boolean;
  hasAnyPerm: (codes: string[]) => boolean;
  hasRole: (roleCode: string) => boolean;
  login: (tenDangNhap: string, matKhau: string) => Promise<TaiKhoanPhanHoi>;
  logout: () => Promise<void>;
  refreshProfile: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Provider nạp trạng thái phiên từ cookie HttpOnly và đồng bộ đăng xuất toàn cục
 */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<TaiKhoanPhanHoi | null>(null);
  const [loading, setLoading] = useState(true);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Nạp lại thông tin tài khoản từ phiên cookie hiện tại
   */
  const refreshProfile = useCallback(async () => {
    try {
      const profile = await sysApi.xemCuaToi();
      setUser(profile.taiKhoan);
    } catch {
      setUser(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    registerUnauthorizedHandler(() => {
      setUser(null);
    });
    void refreshProfile();
    return () => registerUnauthorizedHandler(null);
  }, [refreshProfile]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Đăng nhập và lưu thông tin người dùng vào context
   */
  const login = useCallback(async (tenDangNhap: string, matKhau: string) => {
    const loggedIn = await sysApi.dangNhap(tenDangNhap, matKhau);
    setUser(loggedIn);
    return loggedIn;
  }, []);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Đăng xuất và xóa thông tin người dùng khỏi context
   */
  const logout = useCallback(async () => {
    try {
      await sysApi.dangXuat();
    } finally {
      setUser(null);
    }
  }, []);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra người dùng có mã quyền chỉ định
   */
  const hasPerm = useCallback(
    (code: string) => Boolean(user?.quyen.includes(code)),
    [user]
  );

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra người dùng có ít nhất một trong các mã quyền
   */
  const hasAnyPerm = useCallback(
    (codes: string[]) => codes.some((c) => Boolean(user?.quyen.includes(c))),
    [user]
  );

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra người dùng có vai trò chỉ định
   */
  const hasRole = useCallback(
    (roleCode: string) => Boolean(user?.vaiTro.includes(roleCode)),
    [user]
  );

  return (
    <AuthContext.Provider value={{ user, loading, hasPerm, hasAnyPerm, hasRole, login, logout, refreshProfile }}>
      {children}
    </AuthContext.Provider>
  );
}

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Hook truy cập nhanh thông tin người dùng và quyền hạn trong component
 */
export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth phải được sử dụng bên trong AuthProvider.');
  }
  return ctx;
}
