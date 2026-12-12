import { FormEvent, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Activity, ChevronDown, ChevronUp, Lock, LogIn, User } from 'lucide-react';
import { useAuth } from '../../common/auth/AuthContext';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình đăng nhập hệ thống SmartHMS V2 qua cookie HttpOnly và CSRF (MH-SYS-01, UC-SYS-01)
 */

const DEMO_HINTS = [
  { user: 'qtht01', role: 'Quản trị hệ thống (SYS)' },
  { user: 'bgd01', role: 'Ban Giám đốc (Duyệt V4, Nhật ký)' },
  { user: 'qlns01', role: 'Quản lý nhân sự (HR)' },
  { user: 'lt01', role: 'Lễ tân tiếp đón (EMR-02, 03)' },
  { user: 'qlhs01', role: 'Quản lý hồ sơ bệnh án (EMR-32, 33, 35)' },
  { user: 'bs01', role: 'Trưởng khoa & BS Khoa Khám bệnh (EMR + SYS-09)' },
  { user: 'bs02', role: 'Bác sĩ Khoa Khám bệnh (EMR)' },
  { user: 'dd01', role: 'Điều dưỡng Khoa Khám bệnh (EMR)' },
  { user: 'ktv01', role: 'Kỹ thuật viên CLS (EMR)' },
];

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Component trang đăng nhập hệ thống SmartHMS V2 qua cookie HttpOnly và CSRF
 */
export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [tenDangNhap, setTenDangNhap] = useState('');
  const [matKhau, setMatKhau] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [showDemo, setShowDemo] = useState(false);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra dữ liệu, đăng nhập và điều hướng theo yêu cầu đổi mật khẩu lần đầu
   */
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!tenDangNhap.trim() || !matKhau) {
      setError('Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.');
      return;
    }
    setSubmitting(true);
    setError('');
    try {
      const account = await login(tenDangNhap.trim(), matKhau);
      if (account.phaiDoiMatKhau) {
        navigate('/tai-khoan/cua-toi');
      } else {
        navigate('/');
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Đăng nhập thất bại.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-layout">
      <div className="auth-card">
        <div className="auth-header">
          <div className="brand-mark brand-mark-lg">
            <Activity size={26} />
          </div>
          <h1>SmartHMS V2</h1>
          <p>Bệnh viện Đa khoa Quang Mạnh — Đăng nhập hệ thống</p>
        </div>

        <form onSubmit={(e) => void handleSubmit(e)} className="auth-form">
          {error && (
            <div className="alert alert-danger" role="alert">
              {error}
            </div>
          )}

          <div className="form-group">
            <label htmlFor="tenDangNhap" className="form-label">
              Tên đăng nhập <span className="required">*</span>
            </label>
            <div className="input-icon-wrap">
              <User size={16} className="input-icon" />
              <input
                id="tenDangNhap"
                name="tenDangNhap"
                type="text"
                autoComplete="username"
                className="form-control input-with-icon"
                placeholder="Ví dụ: qtht01, bs01, bgd01..."
                value={tenDangNhap}
                disabled={submitting}
                onChange={(e) => setTenDangNhap(e.target.value)}
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="matKhau" className="form-label">
              Mật khẩu <span className="required">*</span>
            </label>
            <div className="input-icon-wrap">
              <Lock size={16} className="input-icon" />
              <input
                id="matKhau"
                name="matKhau"
                type="password"
                autoComplete="current-password"
                className="form-control input-with-icon"
                placeholder="Nhập mật khẩu"
                value={matKhau}
                disabled={submitting}
                onChange={(e) => setMatKhau(e.target.value)}
              />
            </div>
          </div>

          <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
            <LogIn size={17} />
            <span>{submitting ? 'Đang xác thực...' : 'Đăng nhập'}</span>
          </button>

          <div className="auth-links">
            <Link to="/lay-lai-mat-khau">Quên mật khẩu / Lấy lại mật khẩu</Link>
          </div>
        </form>

        <div className="demo-hints">
          <button
            type="button"
            className="btn btn-ghost btn-sm btn-block"
            onClick={() => setShowDemo((v) => !v)}
          >
            <span>Danh sách tài khoản mẫu môi trường Demo</span>
            {showDemo ? <ChevronUp size={15} /> : <ChevronDown size={15} />}
          </button>
          {showDemo && (
            <div className="demo-list">
              <p className="demo-note">
                Mật khẩu mặc định tài khoản mẫu: <code>SmartHMS@2026</code>
              </p>
              {DEMO_HINTS.map((item) => (
                <button
                  key={item.user}
                  type="button"
                  className="demo-row"
                  onClick={() => {
                    setTenDangNhap(item.user);
                    setMatKhau('SmartHMS@2026');
                  }}
                >
                  <strong>{item.user}</strong>
                  <span>{item.role}</span>
                </button>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
