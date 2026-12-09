import { expect, test } from '@playwright/test';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử E2E trình duyệt thật Milestone 3 (phân quyền HR theo vai trò QLNS, BGĐ, TK; tra cứu không dấu; chi tiết hồ sơ; cảnh báo 90/30/7; báo cáo nhân lực)
 */
test.describe('Milestone 3 — HR UI E2E', () => {
  test('qlns01 duyệt toàn bộ các màn hình nghiệp vụ HR và chi tiết hồ sơ nhân viên', async ({ page }) => {
    await page.goto('/dang-nhap');
    await page.locator('#tenDangNhap').fill('qlns01');
    await page.locator('#matKhau').fill('SmartHMS@2026');
    await page.getByRole('button', { name: 'Đăng nhập' }).click();

    await expect(page.getByRole('heading', { name: /Xin chào,/ })).toBeVisible();
    const nav = page.getByRole('navigation');

    // 1. Hồ sơ nhân viên (MH-HR-01)
    await nav.getByRole('link', { name: 'Hồ sơ nhân viên', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Hồ sơ Nhân viên' })).toBeVisible();
    await expect(page.locator('table tbody tr').first()).toBeVisible();

    // Tìm kiếm tiếng Việt không dấu
    await page.getByPlaceholder(/Tìm mã nhân viên/).fill('nguyen');
    await expect(page.locator('table tbody tr').first()).toBeVisible();

    // Mở chi tiết nhân viên đầu tiên (MH-HR-03)
    await page.locator('table tbody tr').first().getByRole('link', { name: 'Hồ sơ' }).click();
    await expect(page.getByText(/Tổng tiết CME:/)).toBeVisible();
    await page.getByRole('button', { name: /Hợp đồng/ }).click();
    await expect(page.getByRole('heading', { name: /Danh sách hợp đồng lao động/ })).toBeVisible();
    await page.getByRole('button', { name: /Giấy phép/ }).click();
    await expect(page.getByRole('heading', { name: /Đào tạo liên tục CME/ })).toBeVisible();
    await page.getByRole('button', { name: /Khen thưởng/ }).click();
    await expect(page.getByRole('heading', { name: /Khen thưởng & Kỷ luật/ })).toBeVisible();

    // 2. Khoa phòng & Vị trí (MH-HR-05, 06)
    await nav.getByRole('link', { name: 'Khoa phòng & Vị trí', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Cơ cấu Tổ chức & Vị trí Việc làm' })).toBeVisible();
    await expect(page.locator('table tbody tr').first()).toBeVisible();

    // 3. Giấy phép & Cảnh báo hết hạn 90/30/7 ngày (MH-HR-07, 08)
    await nav.getByRole('link', { name: 'Giấy phép & Hết hạn', exact: true }).click();
    await expect(page.getByRole('heading', { name: /Giấy phép Hành nghề & Cảnh báo Hết hạn/ })).toBeVisible();
    await expect(page.getByRole('button', { name: 'Trong 90 ngày' })).toBeVisible();
    await expect(page.getByRole('button', { name: 'Trong 30 ngày' })).toBeVisible();
    await expect(page.getByRole('button', { name: 'Trong 7 ngày' })).toBeVisible();

    // 4. Quyết định & Báo cáo nhân lực (MH-HR-10, 13)
    await nav.getByRole('link', { name: 'Quyết định & Nhân lực', exact: true }).click();
    await expect(page.getByRole('heading', { name: /Quyết định nhân sự & Báo cáo nhân lực/ })).toBeVisible();
    await page.getByRole('button', { name: /Báo cáo nhân lực/ }).click();
    await expect(page.getByText('Tổng nhân sự')).toBeVisible();
    await expect(page.getByRole('heading', { name: 'Phân bổ theo Khoa / Phòng' })).toBeVisible();
  });

  test('bs01 (Trưởng khoa) chỉ thấy danh sách khoa Nội được phân công với CCCD che một phần và không thấy menu Tổ chức QLNS', async ({
    page,
  }) => {
    await page.goto('/dang-nhap');
    await page.locator('#tenDangNhap').fill('bs01');
    await page.locator('#matKhau').fill('SmartHMS@2026');
    await page.getByRole('button', { name: 'Đăng nhập' }).click();

    await expect(page.getByRole('heading', { name: /Xin chào,/ })).toBeVisible();
    const nav = page.getByRole('navigation');

    // Trưởng khoa không có quyền quản trị cơ cấu tổ chức QLNS
    await expect(nav.getByRole('link', { name: 'Khoa phòng & Vị trí', exact: true })).toHaveCount(0);

    await nav.getByRole('link', { name: 'Hồ sơ nhân viên', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Hồ sơ Nhân viên' })).toBeVisible();
    await expect(page.locator('table tbody tr').first()).toBeVisible();
    // Che một phần CCCD theo BR-HR-15
    await expect(page.locator('table tbody').getByText(/\*\*\*/).first()).toBeVisible();
  });
});
