import { createContext, ReactNode, useCallback, useContext, useEffect, useState } from 'react';
import { registerUnauthorizedHandler } from '../api/httpClient';
import { sysApi } from '../../modules/sys/sysApi';
import { TaiKhoanPhanHoi } from '../../modules/sys/sysTypes';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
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
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Provider nạp trạng thái phiên từ cookie HttpOnly và đồng bộ đăng xuất toàn cục
 */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<TaiKhoanPhanHoi | null>(null);
  const [loading, setLoading] = useState(true);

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

  const login = useCallback(async (tenDangNhap: string, matKhau: string) => {
    const loggedIn = await sysApi.dangNhap(tenDangNhap, matKhau);
    setUser(loggedIn);
    return loggedIn;
  }, []);

  const logout = useCallback(async () => {
    try {
      await sysApi.dangXuat();
    } finally {
      setUser(null);
    }
  }, []);

  const hasPerm = useCallback(
    (code: string) => Boolean(user?.quyen.includes(code)),
    [user]
  );

  const hasAnyPerm = useCallback(
    (codes: string[]) => codes.some((c) => Boolean(user?.quyen.includes(c))),
    [user]
  );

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
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Hook truy cập nhanh thông tin người dùng và quyền hạn trong component
 */
export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth phải được sử dụng bên trong AuthProvider.');
  }
  return ctx;
}
