import { expect, test } from '@playwright/test';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử E2E trình duyệt thật Milestone 2 (đăng nhập cookie HttpOnly/CSRF, menu theo vai trò, tra cứu SYS)
 */
test.describe('Milestone 2 — Auth & SYS UI E2E', () => {
  test('qtht01 đăng nhập, điều hướng các màn hình quản trị SYS và đăng xuất', async ({ page, context }) => {
    await page.goto('/dang-nhap');
    await expect(page.getByRole('heading', { name: 'SmartHMS V2' })).toBeVisible();

    await page.locator('#tenDangNhap').fill('qtht01');
    await page.locator('#matKhau').fill('SmartHMS@2026');
    await page.getByRole('button', { name: 'Đăng nhập' }).click();

    await expect(page.getByRole('heading', { name: /Xin chào,/ })).toBeVisible();

    // Kiểm tra cookie phiên HttpOnly và CSRF
    const cookies = await context.cookies();
    const sessionCookie = cookies.find((c) => c.name === 'SMARTHMS_SESSION');
    expect(sessionCookie).toBeDefined();
    expect(sessionCookie?.httpOnly).toBe(true);

    const nav = page.getByRole('navigation');
    // QTHT không thấy mục Nhật ký thao tác (chỉ BGĐ)
    await expect(nav.getByRole('link', { name: 'Nhật ký thao tác', exact: true })).toHaveCount(0);

    // Mở Tài khoản & Phân vai trò
    await nav.getByRole('link', { name: 'Tài khoản & Phân vai trò', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Quản lý Tài khoản & Gán Vai trò' })).toBeVisible();
    await expect(page.locator('table tbody tr').first()).toBeVisible();

    // Mở Vai trò & Ma trận quyền
    await nav.getByRole('link', { name: 'Vai trò & Ma trận quyền', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Vai trò & Ma trận Phân quyền' })).toBeVisible();

    // Mở Tham số hệ thống và kiểm tra đủ 3 tham số chuẩn V3
    await nav.getByRole('link', { name: 'Tham số hệ thống', exact: true }).click();
    await expect(page.getByText('CANH_BAO_GIAY_PHEP_MOC_NGAY')).toBeVisible();
    await expect(page.getByText('HAN_XAC_NHAN_CANH_BAO_CLS_PHUT')).toBeVisible();
    await expect(page.getByText('HAN_XAC_NHAN_CANH_BAO_SINH_HIEU_PHUT')).toBeVisible();

    // Mở Danh mục dùng chung và tìm kiếm tiếng Việt không dấu
    await nav.getByRole('link', { name: 'Danh mục dùng chung', exact: true }).click();
    await page.getByPlaceholder(/Tìm mã hoặc tên/).fill('quang manh');
    await expect(page.getByText('Bệnh viện Quang Mạnh')).toBeVisible();

    // Đăng xuất
    await page.getByRole('button', { name: 'Đăng xuất' }).click();
    await expect(page).toHaveURL(/\/dang-nhap/);
  });

  test('bgd01 đăng nhập, tra cứu nhật ký thao tác và màn hình duyệt quyền nhạy cảm', async ({ page }) => {
    await page.goto('/dang-nhap');
    await page.locator('#tenDangNhap').fill('bgd01');
    await page.locator('#matKhau').fill('SmartHMS@2026');
    await page.getByRole('button', { name: 'Đăng nhập' }).click();

    await expect(page.getByRole('heading', { name: /Xin chào,/ })).toBeVisible();

    const nav = page.getByRole('navigation');
    // BGĐ thấy Nhật ký thao tác và Đề nghị quyền nhạy cảm
    await nav.getByRole('link', { name: 'Nhật ký thao tác', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Nhật ký Thao tác Hệ thống' })).toBeVisible();
    await expect(page.locator('table tbody tr').first()).toBeVisible();

    await nav.getByRole('link', { name: 'Đề nghị quyền nhạy cảm', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Đề nghị & Duyệt Quyền Nhạy cảm' })).toBeVisible();
  });
});
