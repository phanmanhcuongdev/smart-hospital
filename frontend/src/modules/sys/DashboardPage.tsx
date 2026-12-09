import { Link } from 'react-router-dom';
import {
  AlertTriangle,
  Archive,
  BarChart3,
  Building2,
  ClipboardCheck,
  Database,
  FileText,
  FlaskConical,
  KeyRound,
  RefreshCw,
  Repeat,
  Shield,
  Sliders,
  Stethoscope,
  Users,
} from 'lucide-react';
import { useAuth } from '../../common/auth/AuthContext';
import { StatusBadge } from '../../common/components/StateViews';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Trang tổng quan điều hướng nhanh theo đúng vai trò và quyền hiệu lực của người dùng
 */
export function DashboardPage() {
  const { user, hasAnyPerm } = useAuth();

  const shortcuts = [
    {
      to: '/emr/luot-kham',
      title: 'Khám bệnh & Hồ sơ Bệnh án',
      desc: 'Lượt khám ngoại trú, nội trú, sinh hiệu, ICD-10 tất định, CLS và đơn thuốc.',
      icon: <Stethoscope size={22} />,
      perms: ['EMR-01', 'EMR-02'],
    },
    {
      to: '/emr/cls-canh-bao',
      title: 'Cảnh báo Y khoa & Hàng đợi CLS',
      desc: 'Xử lý cảnh báo CLS nguy kịch 30p, sinh hiệu 10p và trả kết quả CLS.',
      icon: <FlaskConical size={22} />,
      perms: ['EMR-12', 'EMR-13', 'EMR-15', 'EMR-25'],
    },
    {
      to: '/emr/giao-ca',
      title: 'Giao ca Điều dưỡng',
      desc: 'Lập và xác nhận bàn giao ca Sáng / Chiều / Đêm tại khoa phòng.',
      icon: <Repeat size={22} />,
      perms: ['EMR-26'],
    },
    {
      to: '/emr/luu-tru-bao-mat',
      title: 'Lưu trữ Bệnh án & Mở khẩn cấp',
      desc: 'Trình ký, khóa bệnh án V4, cho mượn, mở khẩn cấp 4 giờ và nhật ký EMR.',
      icon: <Archive size={22} />,
      perms: ['EMR-29', 'EMR-30', 'EMR-33', 'EMR-34', 'EMR-35'],
    },
    {
      to: '/hr/nhan-vien',
      title: 'Hồ sơ nhân viên',
      desc: 'Tra cứu, cập nhật hồ sơ, hợp đồng, giấy phép, CME và điều chuyển nhân sự.',
      icon: <Users size={22} />,
      perms: ['HR-01', 'HR-02', 'HR-03', 'HR-05'],
    },
    {
      to: '/hr/to-chuc',
      title: 'Khoa phòng & Vị trí việc làm',
      desc: 'Quản lý cơ cấu tổ chức khoa phòng và định nghĩa vị trí việc làm.',
      icon: <Building2 size={22} />,
      perms: ['HR-07', 'HR-08', 'HR-09'],
    },
    {
      to: '/hr/giay-phep',
      title: 'Giấy phép & Cảnh báo hết hạn',
      desc: 'Xác minh/từ chối giấy phép hành nghề và theo dõi mốc 90 / 30 / 7 ngày.',
      icon: <AlertTriangle size={22} />,
      perms: ['HR-11', 'HR-12'],
    },
    {
      to: '/hr/quyet-dinh-bao-cao',
      title: 'Quyết định nhân sự & Nhân lực',
      desc: 'Soạn, phê duyệt bốn mắt V4 quyết định nhân sự và thống kê báo cáo CSV.',
      icon: <BarChart3 size={22} />,
      perms: ['HR-14', 'HR-15', 'HR-16', 'HR-19'],
    },
    {
      to: '/sys/tai-khoan',
      title: 'Tài khoản & Phân vai trò',
      desc: 'Tạo tài khoản từ hồ sơ HR, khóa/mở và gán vai trò theo khoa.',
      icon: <Users size={22} />,
      perms: ['SYS-05', 'SYS-08', 'SYS-11'],
    },
    {
      to: '/sys/vai-tro',
      title: 'Vai trò & Ma trận quyền',
      desc: 'Quản lý vai trò và phân quyền theo phạm vi R / K / V / V4 / T.',
      icon: <Shield size={22} />,
      perms: ['SYS-06', 'SYS-07'],
    },
    {
      to: '/sys/yeu-cau-quyen',
      title: 'Đề nghị & Duyệt quyền nhạy cảm',
      desc: 'Trưởng khoa đề nghị, Ban Giám đốc duyệt theo nguyên tắc bốn mắt V4.',
      icon: <KeyRound size={22} />,
      perms: ['SYS-09', 'SYS-10'],
    },
    {
      to: '/sys/su-kien-nhan-su',
      title: 'Đồng bộ sự kiện HR→SYS',
      desc: 'Theo dõi và xử lý thủ công sự kiện nhân sự gửi lỗi.',
      icon: <RefreshCw size={22} />,
      perms: ['SYS-12'],
    },
    {
      to: '/sys/ra-soat-quyen',
      title: 'Rà soát quyền định kỳ',
      desc: 'Kiểm tra tài khoản không hoạt động và thu hồi quyền nhạy cảm.',
      icon: <ClipboardCheck size={22} />,
      perms: ['SYS-20'],
    },
    {
      to: '/sys/nhat-ky',
      title: 'Nhật ký thao tác bất biến',
      desc: 'Tra cứu truy vết hành vi và xuất báo cáo CSV.',
      icon: <FileText size={22} />,
      perms: ['SYS-13'],
    },
    {
      to: '/sys/tham-so',
      title: 'Tham số hệ thống',
      desc: 'Cấu hình ngưỡng cảnh báo giấy phép, CLS, sinh hiệu và phiên.',
      icon: <Sliders size={22} />,
      perms: ['SYS-15'],
    },
    {
      to: '/sys/danh-muc',
      title: 'Danh mục dùng chung',
      desc: 'Quản lý danh mục dân tộc, nghề nghiệp, đơn vị hành chính, cơ sở KCB.',
      icon: <Database size={22} />,
      perms: ['SYS-16'],
    },
  ].filter((s) => hasAnyPerm(s.perms));

  return (
    <div className="page-stack">
      <div className="hero-banner">
        <div>
          <h1>Xin chào, {user?.hoTen}</h1>
          <p>
            Đơn vị công tác: <strong>{user?.tenKhoaPhong || 'Toàn viện'}</strong> · Tài khoản:{' '}
            <code>{user?.tenDangNhap}</code>
          </p>
        </div>
        <div className="role-chips">
          {user?.vaiTro.map((r) => (
            <StatusBadge key={r} label={r} tone="info" />
          ))}
        </div>
      </div>

      <section className="card">
        <div className="card-header">
          <h2>Chức năng khả dụng theo phân quyền của bạn</h2>
        </div>
        {shortcuts.length === 0 ? (
          <p className="muted-text">
            Bạn có thể xem thông tin tài khoản cá nhân, đổi mật khẩu và quản lý phiên tại mục Tài khoản của tôi.
          </p>
        ) : (
          <div className="card-grid">
            {shortcuts.map((item) => (
              <Link key={item.to} to={item.to} className="shortcut-card">
                <div className="shortcut-icon">{item.icon}</div>
                <h3>{item.title}</h3>
                <p>{item.desc}</p>
              </Link>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
