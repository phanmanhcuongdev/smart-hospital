import { ReactNode, useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import {
  Activity,
  AlertTriangle,
  Archive,
  BarChart3,
  Building2,
  ClipboardCheck,
  Database,
  FileText,
  FlaskConical,
  KeyRound,
  LayoutDashboard,
  LogOut,
  Menu,
  RefreshCw,
  Repeat,
  Shield,
  Sliders,
  Stethoscope,
  UserCheck,
  Users,
  X,
} from 'lucide-react';
import { useAuth } from '../auth/AuthContext';
import { StatusBadge } from './StateViews';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Khung giao diện chính SmartHMS V2 với thanh điều hướng động theo mã quyền người dùng
 */

interface NavItem {
  to: string;
  label: string;
  icon: ReactNode;
  perms?: string[];
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Khung giao diện chính SmartHMS V2 hiển thị menu động theo quyền thực tế của người dùng
 */
export function AppShell({ children }: { children: ReactNode }) {
  const { user, logout, hasAnyPerm } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const sysItems: NavItem[] = [
    { to: '/tai-khoan/cua-toi', label: 'Tài khoản của tôi', icon: <UserCheck size={17} /> },
    { to: '/sys/tai-khoan', label: 'Tài khoản & Phân vai trò', icon: <Users size={17} />, perms: ['SYS-05', 'SYS-08', 'SYS-11'] },
    { to: '/sys/vai-tro', label: 'Vai trò & Ma trận quyền', icon: <Shield size={17} />, perms: ['SYS-06', 'SYS-07'] },
    { to: '/sys/yeu-cau-quyen', label: 'Đề nghị quyền nhạy cảm', icon: <KeyRound size={17} />, perms: ['SYS-09', 'SYS-10'] },
    { to: '/sys/su-kien-nhan-su', label: 'Đồng bộ sự kiện HR→SYS', icon: <RefreshCw size={17} />, perms: ['SYS-12'] },
    { to: '/sys/ra-soat-quyen', label: 'Rà soát quyền định kỳ', icon: <ClipboardCheck size={17} />, perms: ['SYS-20'] },
    { to: '/sys/nhat-ky', label: 'Nhật ký thao tác', icon: <FileText size={17} />, perms: ['SYS-13'] },
    { to: '/sys/tham-so', label: 'Tham số hệ thống', icon: <Sliders size={17} />, perms: ['SYS-15'] },
    { to: '/sys/danh-muc', label: 'Danh mục dùng chung', icon: <Database size={17} />, perms: ['SYS-16'] },
  ];

  const emrItems: NavItem[] = [
    { to: '/emr/luot-kham', label: 'Khám bệnh & Bệnh án', icon: <Stethoscope size={17} />, perms: ['EMR-01', 'EMR-02'] },
    { to: '/emr/cls-canh-bao', label: 'Cảnh báo & Hàng đợi CLS', icon: <FlaskConical size={17} />, perms: ['EMR-12', 'EMR-13', 'EMR-15', 'EMR-25'] },
    { to: '/emr/giao-ca', label: 'Giao ca điều dưỡng', icon: <Repeat size={17} />, perms: ['EMR-26'] },
    { to: '/emr/luu-tru-bao-mat', label: 'Lưu trữ, Mượn & Khẩn cấp', icon: <Archive size={17} />, perms: ['EMR-29', 'EMR-30', 'EMR-33', 'EMR-34', 'EMR-35'] },
  ];

  const hrItems: NavItem[] = [
    { to: '/hr/nhan-vien', label: 'Hồ sơ nhân viên', icon: <Users size={17} />, perms: ['HR-01', 'HR-02', 'HR-03', 'HR-05'] },
    { to: '/hr/to-chuc', label: 'Khoa phòng & Vị trí', icon: <Building2 size={17} />, perms: ['HR-07', 'HR-08', 'HR-09'] },
    { to: '/hr/giay-phep', label: 'Giấy phép & Hết hạn', icon: <AlertTriangle size={17} />, perms: ['HR-11', 'HR-12'] },
    { to: '/hr/quyet-dinh-bao-cao', label: 'Quyết định & Nhân lực', icon: <BarChart3 size={17} />, perms: ['HR-14', 'HR-15', 'HR-16', 'HR-19'] },
  ];

  const visibleEmrItems = emrItems.filter((item) => !item.perms || hasAnyPerm(item.perms));
  const visibleHrItems = hrItems.filter((item) => !item.perms || hasAnyPerm(item.perms));
  const visibleSysItems = sysItems.filter((item) => !item.perms || hasAnyPerm(item.perms));

  const handleLogout = async () => {
    await logout();
    navigate('/dang-nhap');
  };

  return (
    <div className="app-layout">
      <aside className={`sidebar ${sidebarOpen ? 'sidebar-open' : ''}`}>
        <div className="sidebar-brand">
          <div className="brand-mark">
            <Activity size={20} />
          </div>
          <div>
            <div className="brand-title">SmartHMS V2</div>
            <div className="brand-sub">Bệnh viện Quang Mạnh</div>
          </div>
          <button
            type="button"
            className="icon-btn mobile-only"
            onClick={() => setSidebarOpen(false)}
            aria-label="Đóng menu"
          >
            <X size={18} />
          </button>
        </div>

        <nav className="sidebar-nav" aria-label="Điều hướng chính">
          <NavLink
            to="/"
            end
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            onClick={() => setSidebarOpen(false)}
          >
            <LayoutDashboard size={17} />
            <span>Tổng quan công việc</span>
          </NavLink>

          {visibleEmrItems.length > 0 && (
            <>
              <div className="nav-section-title">Khám chữa bệnh & Bệnh án (EMR)</div>
              {visibleEmrItems.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                  onClick={() => setSidebarOpen(false)}
                >
                  {item.icon}
                  <span>{item.label}</span>
                </NavLink>
              ))}
            </>
          )}

          {visibleHrItems.length > 0 && (
            <>
              <div className="nav-section-title">Quản lý Nhân sự (HR)</div>
              {visibleHrItems.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                  onClick={() => setSidebarOpen(false)}
                >
                  {item.icon}
                  <span>{item.label}</span>
                </NavLink>
              ))}
            </>
          )}

          <div className="nav-section-title">Quản trị & Bảo mật (SYS)</div>
          {visibleSysItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
              onClick={() => setSidebarOpen(false)}
            >
              {item.icon}
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <div className="user-summary">
            <div className="user-name">{user?.hoTen}</div>
            <div className="user-meta">
              {user?.tenDangNhap} · {user?.tenKhoaPhong || 'Toàn viện'}
            </div>
            <div className="role-chips">
              {user?.vaiTro.map((r) => (
                <StatusBadge key={r} label={r.replace('ROLE_', '')} tone="info" />
              ))}
            </div>
          </div>
        </div>
      </aside>

      <div className="main-wrapper">
        <header className="topbar">
          <div className="topbar-left">
            <button
              type="button"
              className="icon-btn mobile-only"
              onClick={() => setSidebarOpen(true)}
              aria-label="Mở menu"
            >
              <Menu size={20} />
            </button>
            <span className="topbar-hospital">Hệ thống Quản lý Bệnh viện Thông minh · Phạm vi EMR · HR · SYS</span>
          </div>
          <div className="topbar-right">
            <Link to="/tai-khoan/cua-toi" className="btn btn-ghost btn-sm">
              <UserCheck size={15} />
              <span>{user?.hoTen}</span>
            </Link>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => void handleLogout()}>
              <LogOut size={15} />
              <span>Đăng xuất</span>
            </button>
          </div>
        </header>

        {user?.phaiDoiMatKhau && (
          <div className="force-password-banner">
            Tài khoản của bạn đang ở trạng thái bắt buộc đổi mật khẩu lần đầu. Vui lòng hoàn tất đổi mật khẩu trước khi thao tác nghiệp vụ khác.
          </div>
        )}

        <main className="main-content">{children}</main>
      </div>
    </div>
  );
}
