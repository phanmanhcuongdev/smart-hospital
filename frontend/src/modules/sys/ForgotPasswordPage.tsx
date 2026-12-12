import { FormEvent, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ArrowLeft, KeyRound, MailCheck } from 'lucide-react';
import { sysApi } from './sysApi';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình lấy lại mật khẩu qua OTP mô phỏng nội bộ (MH-SYS-03, UC-SYS-03)
 */
export function ForgotPasswordPage() {
  const navigate = useNavigate();
  const [step, setStep] = useState<'request' | 'confirm'>('request');
  const [tenDangNhap, setTenDangNhap] = useState('');
  const [maOtp, setMaOtp] = useState('');
  const [matKhauMoi, setMatKhauMoi] = useState('');
  const [previewOtp, setPreviewOtp] = useState<string | null>(null);
  const [kenhNhan, setKenhNhan] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gửi yêu cầu cấp mã OTP lấy lại mật khẩu
   */
  const handleRequestOtp = async (e: FormEvent) => {
    e.preventDefault();
    if (!tenDangNhap.trim()) {
      setError('Vui lòng nhập tên đăng nhập.');
      return;
    }
    setSubmitting(true);
    setError('');
    try {
      const res = await sysApi.layLaiMatKhau(tenDangNhap.trim());
      setKenhNhan(res.kenhNhan);
      setPreviewOtp(res.maOtpMoPhong);
      setMessage(`Đã gửi mã OTP mô phỏng tới ${res.kenhNhan}.`);
      setStep('confirm');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể gửi mã OTP.');
    } finally {
      setSubmitting(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra mật khẩu mới và đặt lại mật khẩu bằng mã OTP
   */
  const handleReset = async (e: FormEvent) => {
    e.preventDefault();
    if (!maOtp.trim() || !matKhauMoi) {
      setError('Vui lòng nhập mã OTP và mật khẩu mới.');
      return;
    }
    setSubmitting(true);
    setError('');
    try {
      await sysApi.layLaiMatKhau(tenDangNhap.trim(), maOtp.trim(), matKhauMoi);
      navigate('/dang-nhap');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể đặt lại mật khẩu.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-layout">
      <div className="auth-card">
        <div className="auth-header">
          <div className="brand-mark brand-mark-lg">
            <KeyRound size={24} />
          </div>
          <h1>Khôi phục mật khẩu</h1>
          <p>Xác thực danh tính qua OTP nội bộ (mô phỏng kênh Email/SMS)</p>
        </div>

        {error && <div className="alert alert-danger">{error}</div>}
        {message && (
          <div className="alert alert-info">
            <MailCheck size={16} />
            <div>
              <div>{message}</div>
              {previewOtp && (
                <div className="mt-1">
                  Mã OTP mô phỏng (môi trường demo): <strong>{previewOtp}</strong>
                </div>
              )}
            </div>
          </div>
        )}

        {step === 'request' ? (
          <form onSubmit={(e) => void handleRequestOtp(e)} className="auth-form">
            <div className="form-group">
              <label className="form-label">
                Tên đăng nhập <span className="required">*</span>
              </label>
              <input
                type="text"
                className="form-control"
                value={tenDangNhap}
                placeholder="Nhập tên đăng nhập tài khoản"
                disabled={submitting}
                onChange={(e) => setTenDangNhap(e.target.value)}
              />
            </div>
            <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
              {submitting ? 'Đang gửi OTP...' : 'Nhận mã xác thực OTP'}
            </button>
          </form>
        ) : (
          <form onSubmit={(e) => void handleReset(e)} className="auth-form">
            <p className="muted-text">Tài khoản: <strong>{tenDangNhap}</strong> ({kenhNhan})</p>
            <div className="form-group">
              <label className="form-label">
                Mã OTP (6 chữ số) <span className="required">*</span>
              </label>
              <input
                type="text"
                className="form-control"
                value={maOtp}
                placeholder="Nhập mã OTP"
                disabled={submitting}
                onChange={(e) => setMaOtp(e.target.value)}
              />
            </div>
            <div className="form-group">
              <label className="form-label">
                Mật khẩu mới <span className="required">*</span>
              </label>
              <input
                type="password"
                className="form-control"
                value={matKhauMoi}
                placeholder="Ít nhất 8 ký tự gồm hoa, thường, số, ký tự đặc biệt"
                disabled={submitting}
                onChange={(e) => setMatKhauMoi(e.target.value)}
              />
            </div>
            <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
              {submitting ? 'Đang xử lý...' : 'Xác nhận đặt lại mật khẩu'}
            </button>
          </form>
        )}

        <div className="auth-links">
          <Link to="/dang-nhap" className="inline-link">
            <ArrowLeft size={14} />
            <span>Quay lại đăng nhập</span>
          </Link>
        </div>
      </div>
    </div>
  );
}
