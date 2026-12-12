import { ReactNode } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './common/auth/AuthContext';
import { AppShell } from './common/components/AppShell';
import { ErrorState, LoadingState } from './common/components/StateViews';
import { AccountManagementPage } from './modules/sys/AccountManagementPage';
import { ClsAlertsQueuePage } from './modules/emr/ClsAlertsQueuePage';
import { EncounterDetailPage } from './modules/emr/EncounterDetailPage';
import { EncounterListPage } from './modules/emr/EncounterListPage';
import { MedicalRecordsArchivePage } from './modules/emr/MedicalRecordsArchivePage';
import { NursingShiftPage } from './modules/emr/NursingShiftPage';
import { EmployeeDetailPage } from './modules/hr/EmployeeDetailPage';
import { EmployeeListPage } from './modules/hr/EmployeeListPage';
import { HrDecisionsReportPage } from './modules/hr/HrDecisionsReportPage';
import { LicenseAlertsPage } from './modules/hr/LicenseAlertsPage';
import { OrganizationPage } from './modules/hr/OrganizationPage';
import { AuditLogPage } from './modules/sys/AuditLogPage';
import { DashboardPage } from './modules/sys/DashboardPage';
import { ForgotPasswordPage } from './modules/sys/ForgotPasswordPage';
import { HrEventsSyncPage } from './modules/sys/HrEventsSyncPage';
import { LoginPage } from './modules/sys/LoginPage';
import { MyAccountPage } from './modules/sys/MyAccountPage';
import { PermissionReviewPage } from './modules/sys/PermissionReviewPage';
import { RolePermissionPage } from './modules/sys/RolePermissionPage';
import { SensitivePermissionPage } from './modules/sys/SensitivePermissionPage';
import { SharedCatalogPage } from './modules/sys/SharedCatalogPage';
import { SystemParamsPage } from './modules/sys/SystemParamsPage';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Định tuyến bảo mật theo phiên đăng nhập và mã quyền người dùng SmartHMS V2
 */

function ProtectedRoute({
  children,
  perms,
  allowPasswordChangeOnly = false,
}: {
  children: ReactNode;
  perms?: string[];
  allowPasswordChangeOnly?: boolean;
}) {
  const { user, loading, hasAnyPerm } = useAuth();

  if (loading) {
    return (
      <div className="auth-layout">
        <LoadingState message="Đang kiểm tra phiên đăng nhập..." />
      </div>
    );
  }
  if (!user) {
    return <Navigate to="/dang-nhap" replace />;
  }
  if (user.phaiDoiMatKhau && !allowPasswordChangeOnly) {
    return <Navigate to="/tai-khoan/cua-toi" replace />;
  }
  if (perms && !hasAnyPerm(perms)) {
    return (
      <AppShell>
        <ErrorState message="Bạn không có quyền truy cập chức năng này." />
      </AppShell>
    );
  }
  return <AppShell>{children}</AppShell>;
}

function PublicOnlyRoute({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth();
  if (loading) {
    return (
      <div className="auth-layout">
        <LoadingState message="Đang khởi tạo..." />
      </div>
    );
  }
  if (user) {
    return <Navigate to={user.phaiDoiMatKhau ? '/tai-khoan/cua-toi' : '/'} replace />;
  }
  return <>{children}</>;
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Thành phần gốc định tuyến toàn bộ ứng dụng React SmartHMS V2
 */
export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route
            path="/dang-nhap"
            element={
              <PublicOnlyRoute>
                <LoginPage />
              </PublicOnlyRoute>
            }
          />
          <Route
            path="/lay-lai-mat-khau"
            element={
              <PublicOnlyRoute>
                <ForgotPasswordPage />
              </PublicOnlyRoute>
            }
          />

          <Route
            path="/"
            element={
              <ProtectedRoute>
                <DashboardPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/tai-khoan/cua-toi"
            element={
              <ProtectedRoute allowPasswordChangeOnly>
                <MyAccountPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/sys/tai-khoan"
            element={
              <ProtectedRoute perms={['SYS-05', 'SYS-08', 'SYS-11']}>
                <AccountManagementPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/sys/vai-tro"
            element={
              <ProtectedRoute perms={['SYS-06', 'SYS-07']}>
                <RolePermissionPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/sys/yeu-cau-quyen"
            element={
              <ProtectedRoute perms={['SYS-09', 'SYS-10']}>
                <SensitivePermissionPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/sys/su-kien-nhan-su"
            element={
              <ProtectedRoute perms={['SYS-12']}>
                <HrEventsSyncPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/sys/ra-soat-quyen"
            element={
              <ProtectedRoute perms={['SYS-20']}>
                <PermissionReviewPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/sys/nhat-ky"
            element={
              <ProtectedRoute perms={['SYS-13']}>
                <AuditLogPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/sys/tham-so"
            element={
              <ProtectedRoute perms={['SYS-15']}>
                <SystemParamsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/sys/danh-muc"
            element={
              <ProtectedRoute perms={['SYS-16']}>
                <SharedCatalogPage />
              </ProtectedRoute>
            }
          />

          <Route
            path="/emr/luot-kham"
            element={
              <ProtectedRoute perms={['EMR-01', 'EMR-02']}>
                <EncounterListPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/emr/luot-kham/:id"
            element={
              <ProtectedRoute perms={['EMR-01', 'EMR-34', 'EMR-33']}>
                <EncounterDetailPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/emr/cls-canh-bao"
            element={
              <ProtectedRoute perms={['EMR-12', 'EMR-13', 'EMR-15', 'EMR-25']}>
                <ClsAlertsQueuePage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/emr/giao-ca"
            element={
              <ProtectedRoute perms={['EMR-26']}>
                <NursingShiftPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/emr/luu-tru-bao-mat"
            element={
              <ProtectedRoute perms={['EMR-29', 'EMR-30', 'EMR-33', 'EMR-34', 'EMR-35']}>
                <MedicalRecordsArchivePage />
              </ProtectedRoute>
            }
          />

          <Route
            path="/hr/nhan-vien"
            element={
              <ProtectedRoute perms={['HR-01', 'HR-02', 'HR-03', 'HR-05']}>
                <EmployeeListPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/hr/nhan-vien/:id"
            element={
              <ProtectedRoute perms={['HR-05']}>
                <EmployeeDetailPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/hr/to-chuc"
            element={
              <ProtectedRoute perms={['HR-07', 'HR-08', 'HR-09']}>
                <OrganizationPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/hr/giay-phep"
            element={
              <ProtectedRoute perms={['HR-11', 'HR-12']}>
                <LicenseAlertsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/hr/quyet-dinh-bao-cao"
            element={
              <ProtectedRoute perms={['HR-14', 'HR-15', 'HR-16', 'HR-19']}>
                <HrDecisionsReportPage />
              </ProtectedRoute>
            }
          />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
