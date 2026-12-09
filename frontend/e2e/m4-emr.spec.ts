import { expect, test } from '@playwright/test';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử E2E trình duyệt thật Milestone 4 — Phân hệ EMR (MH-EMR-01..24: lượt khám, chi tiết hồ sơ, cảnh báo 30p/10p, hàng đợi CLS, lưu trữ & nhật ký EMR)
 */
test.describe('Milestone 4 — EMR UI E2E', () => {
  test('bs01 truy cập lượt khám, hồ sơ chi tiết, cảnh báo y khoa và lưu trữ bệnh án', async ({ page }) => {
    await page.goto('/dang-nhap');
    await page.locator('#tenDangNhap').fill('bs01');
    await page.locator('#matKhau').fill('SmartHMS@2026');
    await page.getByRole('button', { name: 'Đăng nhập' }).click();

    await expect(page.getByRole('heading', { name: /Xin chào,/ })).toBeVisible();
    const nav = page.getByRole('navigation');

    // 1. Danh sách lượt khám (MH-EMR-01)
    await nav.getByRole('link', { name: 'Khám bệnh & Bệnh án', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Khám bệnh & Lượt điều trị (EMR)' })).toBeVisible();
    await expect(page.locator('table tbody tr').first()).toBeVisible();

    // 2. Mở hồ sơ khám chi tiết
    await page.locator('table tbody tr').first().getByRole('link', { name: 'Hồ sơ khám' }).click();
    await expect(page.getByRole('heading', { name: /Sinh hiệu người bệnh/ })).toBeVisible();
    await page.getByRole('button', { name: /Cận lâm sàng/ }).click();
    await expect(page.getByRole('heading', { name: /Phiếu chỉ định & Kết quả CLS/ })).toBeVisible();
    await page.getByRole('button', { name: /Đơn thuốc/ }).click();
    await expect(page.getByRole('heading', { name: /Danh sách Đơn thuốc/ })).toBeVisible();
    await page.getByRole('button', { name: /Y lệnh & Chăm sóc/ }).click();
    await expect(page.getByRole('heading', { name: /Lịch thực hiện Y lệnh Điều dưỡng/ })).toBeVisible();

    // 3. Cảnh báo y khoa CLS 30p / Sinh hiệu 10p (UC-EMR-15, 25)
    await nav.getByRole('link', { name: 'Cảnh báo & Hàng đợi CLS', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Cảnh báo Y khoa & Hàng đợi Cận lâm sàng' })).toBeVisible();
  });

  test('ktv01 xem hàng đợi cận lâm sàng và không thấy menu Quản trị SYS', async ({ page }) => {
    await page.goto('/dang-nhap');
    await page.locator('#tenDangNhap').fill('ktv01');
    await page.locator('#matKhau').fill('SmartHMS@2026');
    await page.getByRole('button', { name: 'Đăng nhập' }).click();

    await expect(page.getByRole('heading', { name: /Xin chào,/ })).toBeVisible();
    const nav = page.getByRole('navigation');
    await expect(nav.getByRole('link', { name: 'Tài khoản & Phân vai trò', exact: true })).toHaveCount(0);

    await nav.getByRole('link', { name: 'Cảnh báo & Hàng đợi CLS', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Cảnh báo Y khoa & Hàng đợi Cận lâm sàng' })).toBeVisible();
  });

  test('qlhs01 truy cập Lưu trữ Bệnh án, Cho mượn và Nhật ký Truy cập EMR (UC-EMR-33, 35)', async ({ page }) => {
    await page.goto('/dang-nhap');
    await page.locator('#tenDangNhap').fill('qlhs01');
    await page.locator('#matKhau').fill('SmartHMS@2026');
    await page.getByRole('button', { name: 'Đăng nhập' }).click();

    await expect(page.getByRole('heading', { name: /Xin chào,/ })).toBeVisible();
    const nav = page.getByRole('navigation');

    await nav.getByRole('link', { name: 'Lưu trữ, Mượn & Khẩn cấp', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Lưu trữ Bệnh án & Truy cập Khẩn cấp' })).toBeVisible();
    await page.getByRole('button', { name: /Cho mượn bệnh án/ }).click();
    await expect(page.getByRole('button', { name: 'Đề nghị mượn bệnh án' })).toBeVisible();
    await page.getByRole('button', { name: /Nhật ký truy cập EMR/ }).click();
    await expect(page.locator('table tbody tr').first()).toBeVisible();
  });
});
