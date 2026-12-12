import { expect, type Page, test } from '@playwright/test';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Kiểm thử E2E nghiệp vụ thực tế đa vai trò (nhập form, autocomplete >=2 ký tự, submit, reload persistence, chuyển trạng thái và kiểm tra từ chối) trên môi trường cô lập
 */

async function loginAs(page: Page, username: string) {
  await page.goto('/dang-nhap');
  await page.locator('#tenDangNhap').fill(username);
  await page.locator('#matKhau').fill('SmartHMS@2026');
  await page.getByRole('button', { name: 'Đăng nhập' }).click();
  await expect(page.getByRole('heading', { name: /Xin chào,/ })).toBeVisible();
}

async function logout(page: Page) {
  await page.getByRole('button', { name: 'Đăng xuất' }).click();
  await expect(page).toHaveURL(/\/dang-nhap/);
}

async function pickAutocomplete(
  scope: ReturnType<Page['locator']>,
  labelText: string,
  query: string,
  optionPattern?: RegExp
) {
  const group = scope.locator('.form-group', { hasText: labelText }).first();
  const input = group.locator('input');
  await input.click();
  if (query) {
    await input.fill(query);
  }
  const opt = optionPattern
    ? group.locator('.autocomplete-option', { hasText: optionPattern }).first()
    : group.locator('.autocomplete-option').first();
  await expect(opt).toBeVisible({ timeout: 10_000 });
  await opt.click();
}

test.describe.configure({ mode: 'serial' });

test.describe('Remediation E2E — Multi-role Functional & Security Flows', () => {
  test('B11/C1/B13. lt01 nhận conflict lượt trùng; autocomplete bệnh nhân giới hạn 10 và danh sách cần EMR-01', async ({ page }) => {
    await loginAs(page, 'lt01');
    const nav = page.getByRole('navigation');
    await nav.getByRole('link', { name: 'Khám bệnh & Bệnh án', exact: true }).click();
    await page.getByRole('button', { name: 'Mở lượt khám mới' }).click();
    const modal = page.locator('.modal-card');
    const nbGroup = modal.locator('.form-group', { hasText: 'Người bệnh (PAT)' }).first();
    const nbInput = nbGroup.locator('input');
    await nbInput.click();
    const searchResponse = page.waitForResponse((res) => {
      const url = new URL(res.url());
      return url.pathname === '/api/emr/nguoi-benh' && url.searchParams.get('tuKhoa') === 'nguyễn';
    });
    await nbInput.fill('nguyễn');
    const response = await searchResponse;
    expect(response.status()).toBe(200);
    const searchJson = await response.json();
    const expectedOptions = Math.min(searchJson.duLieu.danhSach.length, 10);
    await expect(nbGroup.locator('.autocomplete-option')).toHaveCount(expectedOptions);

    const openVisit = async (reason: string) => {
      await pickAutocomplete(modal, 'Người bệnh (PAT)', 'NB-2026-000006', /NB-2026-000006/);
      await pickAutocomplete(modal, 'Khoa / Phòng tiếp nhận', 'Khám', /Khám bệnh/i);
      await pickAutocomplete(modal, 'Bác sĩ phụ trách', 'NV0003', /CCHN hợp lệ/);
      await modal.locator('textarea').fill(reason);
      await modal.getByRole('button', { name: 'Mở lượt khám', exact: true }).click();
    };
    await openVisit(`B11/C1 lần đầu ${Date.now()}`);
    await expect(page.getByText(/Đã mở lượt khám mới thành công/)).toBeVisible();
    await page.getByRole('button', { name: 'Mở lượt khám mới' }).click();
    await openVisit(`B11/C1 request trùng ${Date.now()}`);
    await expect(page.getByText(/đã có lượt khám chưa kết thúc/i)).toBeVisible();
    await page.reload();
    await expect(page.getByText(/Không có quyền xem danh sách lượt khám \(EMR-01\)/)).toBeVisible();
  });

  test('1. lt01 mở lượt khám với autocomplete NB/BS (không 403) và dd01 chuyển trạng thái Vắng/Gọi khám bền vững sau reload (RV-002, RV-005, RV-015)', async ({
    page,
  }) => {
    const unexpectedErrors: string[] = [];
    page.on('response', (res) => {
      if (res.url().includes('/api/') && (res.status() >= 500 || res.status() === 403)) {
        unexpectedErrors.push(`${res.status()} ${res.url()}`);
      }
    });

    await loginAs(page, 'lt01');
    const nav = page.getByRole('navigation');
    await nav.getByRole('link', { name: 'Khám bệnh & Bệnh án', exact: true }).click();
    await expect(page.getByRole('heading', { name: 'Khám bệnh & Lượt điều trị (EMR)' })).toBeVisible();

    const uniqueReason = `E2E Ho sốt kéo dài ${Date.now() % 100000}`;
    await page.getByRole('button', { name: 'Mở lượt khám mới' }).click();
    const modal = page.locator('.modal-card');

    // Autocomplete người bệnh bắt buộc >= 2 ký tự (RV-015)
    const nbInput = modal.locator('.form-group', { hasText: 'Người bệnh (PAT)' }).locator('input');
    await nbInput.click();
    await expect(modal.getByText('Nhập tối thiểu 2 ký tự')).toBeVisible();
    await pickAutocomplete(modal, 'Người bệnh (PAT)', 'NB-2026-000007');
    await pickAutocomplete(modal, 'Khoa / Phòng tiếp nhận', 'Khám', /Khám bệnh/i);
    await pickAutocomplete(modal, 'Bác sĩ phụ trách', 'NV0003', /CCHN hợp lệ/);

    await modal.locator('textarea').fill(uniqueReason);
    await modal.getByRole('button', { name: 'Mở lượt khám', exact: true }).click();
    await expect(page.getByText(/Đã mở lượt khám mới thành công/)).toBeVisible();
    expect(unexpectedErrors).toEqual([]);

    // lt01 không có EMR-01 nên reload vẫn thấy thông báo đúng phạm vi
    await page.reload();
    await expect(page.getByText(/Không có quyền xem danh sách lượt khám/)).toBeVisible();
    await logout(page);

    // dd01 (EMR-01, EMR-03) thấy lượt mới sau reload và chuyển CHO_KHAM -> VANG -> DANG_KHAM (UC-EMR-03)
    await loginAs(page, 'dd01');
    await nav.getByRole('link', { name: 'Khám bệnh & Bệnh án', exact: true }).click();
    const receptionistEncounter = page.locator('table tbody tr', { hasText: 'NB-2026-000007' });
    const rowChoKham = receptionistEncounter.filter({ hasText: 'CHO_KHAM' }).first();
    await expect(rowChoKham).toBeVisible();
    await page.reload();
    await expect(receptionistEncounter.filter({ hasText: 'CHO_KHAM' }).first()).toBeVisible();

    await receptionistEncounter.filter({ hasText: 'CHO_KHAM' }).first().getByRole('button', { name: /Vắng/ }).click();
    await expect(page.getByText(/Đã đánh dấu vắng/)).toBeVisible();

    const rowVang = receptionistEncounter.filter({ hasText: 'VANG' }).first();
    await rowVang.getByRole('button', { name: /Gọi khám/ }).click();
    await expect(page.getByText(/Đã gọi vào phòng khám/)).toBeVisible();

    await logout(page);
  });

  test('2. dd01 ghi sinh hiệu bất thường, xử lý cảnh báo sinh hiệu qua modal (không hardcode) & lập giao ca nhiều NB (RV-005)', async ({
    page,
  }) => {
    await loginAs(page, 'dd01');
    const nav = page.getByRole('navigation');
    await nav.getByRole('link', { name: 'Khám bệnh & Bệnh án', exact: true }).click();
    await page.locator('table tbody tr', { hasText: 'DANG_KHAM' }).first().getByRole('link', { name: 'Hồ sơ khám' }).click();

    await expect(page.getByRole('heading', { name: /Sinh hiệu người bệnh/ })).toBeVisible();
    await page.getByPlaceholder('Mạch (l/ph)').fill('138');
    await page.getByPlaceholder('Nhiệt độ (°C)').fill('39.4');
    await page.getByPlaceholder('SpO2 (%)').fill('90');
    await page.getByRole('button', { name: 'Ghi sinh hiệu' }).click();
    await expect(page.getByText('Đã ghi nhận sinh hiệu.')).toBeVisible();

    await page.reload();
    await expect(page.locator('table tbody').first().getByText('138')).toBeVisible();

    // Mở Cảnh báo & Hàng đợi CLS -> xử lý cảnh báo sinh hiệu qua modal checkbox
    await nav.getByRole('link', { name: 'Cảnh báo & Hàng đợi CLS', exact: true }).click();
    const shBtn = page.getByRole('button', { name: /Xử lý sinh hiệu/ }).first();
    await expect(shBtn).toBeVisible();
    await shBtn.click();
    const alertModal = page.locator('.modal-card');
    await expect(alertModal.getByText('Đã báo bác sĩ trực ngay lập tức')).toBeVisible();
    await alertModal.locator('textarea').fill('Đã cho thở oxy gọng kính 3L/p và báo BS trực');
    await alertModal.getByRole('button', { name: 'Xác nhận xử trí' }).click();
    await expect(page.getByText(/Đã xác nhận \/ xử lý cảnh báo/)).toBeVisible();

    // Lập giao ca điều dưỡng (UC-EMR-26) nhiều người bệnh + reload
    await nav.getByRole('link', { name: 'Giao ca điều dưỡng', exact: true }).click();
    await page.getByRole('button', { name: 'Lập biên bản giao ca' }).click();
    const shiftModal = page.locator('.modal-card');
    await pickAutocomplete(shiftModal, 'Lượt khám người bệnh bàn giao', 'LK-');
    await shiftModal.getByRole('button', { name: /Thêm người bệnh vào biên bản/ }).click();
    await shiftModal.getByRole('button', { name: 'Gửi biên bản giao ca' }).click();
    await expect(page.getByText(/Đã lập và gửi biên bản giao ca điều dưỡng/)).toBeVisible();
    await page.reload();
    await expect(page.locator('table tbody tr').first()).toBeVisible();

    await logout(page);
  });

  test('3. qlns01 cấp CCHN cho bs02; bs01 đề nghị SYS-09 (không 403); bs02 khám, AI ICD-10, đơn thuốc fallback, hội chẩn UC-EMR-22, ra viện UC-EMR-27, chuyển tuyến UC-EMR-28 & tìm khẩn cấp; bs01 duyệt V4 (RV-001, RV-003, RV-004, RV-007, RV-013)', async ({
    page,
  }) => {
    test.setTimeout(60_000);
    const errors403Or500: string[] = [];
    page.on('response', (res) => {
      if (res.url().includes('/api/') && (res.status() >= 500 || res.status() === 403)) {
        errors403Or500.push(`${res.status()} ${res.url()}`);
      }
    });

    const nav = page.getByRole('navigation');

    // Bước A: qlns01 cấp & xác minh GPHN cho bs02 (NV0004) qua UI (UC-HR-10, 11)
    await loginAs(page, 'qlns01');
    await nav.getByRole('link', { name: 'Hồ sơ nhân viên', exact: true }).click();
    await page.getByPlaceholder(/Tìm mã nhân viên/).fill('NV0004');
    await expect(page.locator('table tbody tr', { hasText: 'NV0004' })).toBeVisible();
    await page.locator('table tbody tr', { hasText: 'NV0004' }).getByRole('link', { name: 'Hồ sơ' }).click();
    await page.getByRole('button', { name: /Giấy phép/ }).click();
    await page.getByRole('button', { name: 'Ghi giấy phép mới' }).click();
    const gpModal = page.locator('.modal-card');
    await gpModal.locator('.form-group', { hasText: 'Số giấy phép' }).locator('input').fill(`9099/HNO-E2E-${Date.now() % 1000}`);
    await gpModal.locator('.form-group', { hasText: 'Phạm vi hành nghề' }).locator('input').fill('Khám chữa bệnh Nội khoa');
    await gpModal.locator('.form-group', { hasText: 'Ngày hết hạn' }).locator('input').fill('2029-12-31');
    await gpModal.getByRole('button', { name: 'Lưu giấy phép' }).click();
    await expect(page.getByText(/Đã ghi giấy phép hành nghề/)).toBeVisible();
    await page.locator('table tbody tr', { hasText: 'CHO_XAC_MINH' }).first().getByRole('button', { name: /Xác minh/ }).click();
    await page.locator('.modal-card').getByRole('button', { name: 'Xác minh' }).click();
    await expect(page.getByText('DA_XAC_MINH').first()).toBeVisible();
    await logout(page);

    // Bước B: lt01 mở lượt khám mới cho bs02 (NV0004), sau đó bs02 tự gọi vào khám (EMR-03)
    await loginAs(page, 'lt01');
    await nav.getByRole('link', { name: 'Khám bệnh & Bệnh án', exact: true }).click();
    await page.getByRole('button', { name: 'Mở lượt khám mới' }).click();
    const openModal = page.locator('.modal-card');
    // NB-2026-000007 được ca lễ tân trước đó mở lượt; dùng NB-000008 để fixture không va chạm theo thứ tự suite.
    await pickAutocomplete(openModal, 'Người bệnh (PAT)', 'NB-2026-000008');
    await pickAutocomplete(openModal, 'Khoa / Phòng tiếp nhận', 'Khám', /Khám bệnh/i);
    await pickAutocomplete(openModal, 'Bác sĩ phụ trách', 'NV0004', /CCHN hợp lệ/);
    const bs02Reason = `E2E BS02 ${Date.now() % 100000}`;
    await openModal.locator('textarea').fill(bs02Reason);
    const [openRes] = await Promise.all([
      page.waitForResponse((r) => r.url().endsWith('/api/emr/luot-kham') && r.request().method() === 'POST'),
      openModal.getByRole('button', { name: 'Mở lượt khám', exact: true }).click(),
    ]);
    const openJson = await openRes.json();
    const createdMaLuot = openJson?.duLieu?.maLuotKham as string;
    expect(createdMaLuot).toBeTruthy();
    await expect(page.getByText(/Đã mở lượt khám mới thành công/)).toBeVisible();
    await logout(page);

    // Bước C: bs01 vào Đề nghị quyền nhạy cảm (UC-SYS-09) không bị lỗi 403 /api/sys/tai-khoan (RV-003)
    await loginAs(page, 'bs01');
    await nav.getByRole('link', { name: 'Đề nghị quyền nhạy cảm', exact: true }).click();
    await page.getByRole('button', { name: 'Tạo đề nghị quyền' }).click();
    const sysModal = page.locator('.modal-card');
    await pickAutocomplete(sysModal, 'Tài khoản nhân viên trong khoa', 'bs02', /bs02/);
    await sysModal.locator('textarea').fill('E2E Đề nghị quyền hội chẩn khoa');
    await sysModal.getByRole('button', { name: 'Gửi đề nghị' }).click();
    await expect(page.getByText(/Đã gửi đề nghị cấp quyền nhạy cảm/)).toBeVisible();
    await page.reload();
    await expect(page.getByText('E2E Đề nghị quyền hội chẩn khoa').first()).toBeVisible();
    await logout(page);

    // Bước D: bs02 gọi khám lượt CHO_KHAM vừa mở, AI ICD-10 (RV-013), kê đơn fallback QG (RV-007), Hội chẩn (UC-EMR-22), Ra viện (UC-EMR-27), Chuyển tuyến (UC-EMR-28)
    await loginAs(page, 'bs02');
    await nav.getByRole('link', { name: 'Khám bệnh & Bệnh án', exact: true }).click();
    await page.getByPlaceholder(/Tìm mã lượt/).fill(createdMaLuot);
    const bs02Row = page.locator('table tbody tr', { hasText: createdMaLuot }).first();
    await expect(bs02Row).toBeVisible();
    await bs02Row.getByRole('button', { name: /Gọi khám/ }).click();
    await expect(page.getByText(/Đã gọi vào phòng khám/)).toBeVisible();
    await bs02Row.getByRole('link', { name: 'Hồ sơ khám' }).click();

    await page.getByPlaceholder(/Mô tả diễn biến triệu chứng/).fill('Sốt cao, ho khạc đờm, viêm phổi ran ẩm');
    await page.getByRole('button', { name: 'Lưu phiên bản khám mới' }).click();
    await expect(page.getByText(/Đã lưu phiên bản bệnh sử/)).toBeVisible();

    await page.getByRole('button', { name: /Gợi ý mã ICD-10 tất định/ }).click();
    await expect(page.getByText(/Kết quả Gợi ý ICD-10 tất định/)).toBeVisible();
    await expect(page.locator('table tbody tr td', { hasText: /[5-9][0-9]%|100%/ }).first()).toBeVisible();
    await page.getByRole('button', { name: 'Chọn vào chẩn đoán' }).first().click();
    await expect(page.getByText(/Đã thêm mã ICD-10 gợi ý/)).toBeVisible();
    await page.getByRole('button', { name: 'Xác nhận chính thức' }).first().click();

    // Tab Đơn thuốc -> kê thuốc & mô phỏng lỗi QG + fallback (RV-007)
    await page.getByRole('button', { name: /Đơn thuốc/ }).click();
    const rxCard = page.locator('.card', { hasText: 'Lập đơn thuốc ngoại trú' });
    await pickAutocomplete(rxCard, 'Thuốc', 'Para', /Paracetamol|Panadol/i);
    await page.getByRole('button', { name: 'Lưu đơn thuốc nháp' }).click();
    await expect(page.getByText(/Đã tạo đơn thuốc ngoại trú nháp/)).toBeVisible();

    await page.getByRole('button', { name: 'Ký & Phát hành' }).first().click();
    const rxReauthModal = page.locator('.modal-card');
    await rxReauthModal.getByText('Mô phỏng lỗi liên thông Đơn thuốc Quốc gia').click();
    await rxReauthModal.locator('input[type="password"]').fill('SmartHMS@2026');
    await rxReauthModal.getByRole('button', { name: 'Xác nhận ký' }).click();
    await expect(page.getByText(/THAT_BAI|Thất bại/).first()).toBeVisible();

    await page.getByRole('button', { name: 'Ký & Phát hành' }).first().click();
    const rxReauthModal2 = page.locator('.modal-card');
    await rxReauthModal2.getByText('Dùng quy trình in / phát hành thủ công fallback').click();
    await rxReauthModal2.locator('input[type="password"]').fill('SmartHMS@2026');
    await rxReauthModal2.getByRole('button', { name: 'Xác nhận ký' }).click();
    await expect(page.getByText(/DA_PHAT_HANH/).first()).toBeVisible();

    // Tab Y lệnh & Chăm sóc · Hội chẩn (UC-EMR-22)
    await page.getByRole('button', { name: /Y lệnh & Chăm sóc/ }).click();
    const hcCard = page.locator('.card', { hasText: 'Hội chẩn Ca bệnh khó (UC-EMR-22)' });
    await hcCard.locator('.form-group', { hasText: 'Lý do hội chẩn' }).first().locator('input[type="text"]').fill('E2E Hội chẩn viêm phổi nặng');
    await hcCard.locator('.form-group', { hasText: 'Kết luận hội chẩn' }).first().locator('input[type="text"]').fill('Tiếp tục kháng sinh theo phác đồ');
    await hcCard.getByRole('button', { name: 'Lưu biên bản hội chẩn' }).click();
    await expect(page.getByText('E2E Hội chẩn viêm phổi nặng')).toBeVisible();

    // Tab Bệnh án -> Giấy ra viện (UC-EMR-27) & Giấy chuyển tuyến (UC-EMR-28)
    await page.getByRole('button', { name: /Bệnh án/ }).click();
    const rvCard = page.locator('.card', { hasText: 'Giấy ra viện & Tóm tắt Bệnh án (UC-EMR-27)' });
    await rvCard.locator('.form-group', { hasText: 'Chẩn đoán ra viện' }).locator('input').fill('Viêm phổi ổn định (E2E)');
    await rvCard.locator('.form-group', { hasText: 'Tóm tắt quá trình' }).locator('textarea').fill('Diễn biến lâm sàng cải thiện sau điều trị');
    await rvCard.locator('.form-group', { hasText: 'Phương pháp điều trị' }).locator('textarea').fill('Kháng sinh đường uống và hạ sốt');
    await rvCard.getByRole('button', { name: 'Lưu Giấy ra viện' }).click();
    await expect(page.getByText('Viêm phổi ổn định (E2E)')).toBeVisible();

    const ctCard = page.locator('.card', { hasText: 'Giấy chuyển tuyến Cơ sở KCB (UC-EMR-28)' });
    await ctCard.locator('.form-group', { hasText: 'Hoặc nhập tên cơ sở KCB' }).locator('input').fill('Bệnh viện E2E Tuyến trên');
    await ctCard.locator('.form-group', { hasText: 'Lý do chuyển tuyến' }).locator('input').fill('E2E Theo dõi chuyên sâu');
    const trinhDuyetCb = ctCard.getByLabel('Trình duyệt V4 ngay sau khi lập');
    if (!(await trinhDuyetCb.isChecked())) {
      await trinhDuyetCb.check();
    }
    await ctCard.getByRole('button', { name: 'Tạo Giấy chuyển tuyến' }).click();
    await expect(page.getByText('Bệnh viện E2E Tuyến trên')).toBeVisible();

    // NRV-004: Người lập (bs02) không thấy nút Duyệt V4 / Từ chối trên Giấy chuyển tuyến của chính mình
    const bs02GctRow = ctCard.locator('table tbody tr', { hasText: 'Bệnh viện E2E Tuyến trên' }).first();
    await expect(bs02GctRow.getByRole('button', { name: 'Duyệt V4' })).toHaveCount(0);
    await expect(bs02GctRow.getByRole('button', { name: 'Từ chối' })).toHaveCount(0);

    await page.reload();
    await page.getByRole('button', { name: /Bệnh án/ }).click();
    await expect(page.getByText('Bệnh viện E2E Tuyến trên')).toBeVisible();

    // bs02 mở modal Khẩn cấp T (4h) tìm được hồ sơ qua /api/emr/quyen-khan-cap/tim-ho-so (RV-004)
    const encounterUrl = page.url();
    await nav.getByRole('link', { name: 'Lưu trữ, Mượn & Khẩn cấp', exact: true }).click();
    await page.getByRole('button', { name: /Mở khẩn cấp T \(4h\)/ }).click();
    await page.getByRole('button', { name: /Mở khẩn cấp 4 giờ/ }).click();
    const emgModal = page.locator('.modal-card');
    await pickAutocomplete(emgModal, 'Tìm lượt khám người bệnh', 'LK-');
    await emgModal.getByRole('button', { name: 'Hủy' }).click();
    await logout(page);

    // Bước E: bs01 (Trưởng khoa K, khác người lập) duyệt V4 Giấy chuyển tuyến (UC-EMR-28)
    await loginAs(page, 'bs01');
    await page.goto(encounterUrl);
    await page.getByRole('button', { name: /Bệnh án/ }).click();
    const gctRow = page.locator('table tbody tr', { hasText: 'Bệnh viện E2E Tuyến trên' }).first();
    await gctRow.getByRole('button', { name: 'Duyệt V4' }).click();
    await expect(gctRow.getByText('DA_DUYET')).toBeVisible();

    expect(errors403Or500).toEqual([]);
    await logout(page);
  });

  test('4. qlns01 sửa nhân viên giữ địa chỉ & khóa đổi khoa (RV-010), lọc giấy phép sắp hết hạn (RV-017), chặn thu hồi QĐ đã áp dụng (RV-012); qtht01 bị chặn route EMR (PQ-04)', async ({
    page,
  }) => {
    await loginAs(page, 'qlns01');
    const nav = page.getByRole('navigation');
    await nav.getByRole('link', { name: 'Hồ sơ nhân viên', exact: true }).click();
    // NRV-004: Kiểm tra click nút Sửa nhân viên trên viewport hẹp (800x700) và nút Đăng xuất không bị che
    await page.setViewportSize({ width: 800, height: 700 });
    await page.locator('table tbody tr').first().getByRole('button', { name: /Sửa hồ sơ/ }).click();
    const hrModal = page.locator('.modal-card');
    await expect(hrModal.getByText(/Đổi khoa\/phòng phải lập Quyết định điều chuyển/)).toBeVisible();
    const savedDiaChi = await hrModal.locator('.form-group', { hasText: 'Địa chỉ' }).locator('input').inputValue();
    const phoneInput = hrModal.locator('.form-group', { hasText: 'Số điện thoại' }).locator('input');
    await phoneInput.fill('0912345678');
    await hrModal.getByRole('button', { name: 'Lưu hồ sơ' }).click();
    await expect(page.getByText(/Cập nhật hồ sơ nhân viên thành công/)).toBeVisible();
    await page.reload();
    await page.locator('table tbody tr').first().getByRole('link', { name: 'Hồ sơ' }).click();
    await expect(page.getByText('0912345678').first()).toBeVisible();
    if (savedDiaChi.trim()) {
      await expect(page.getByText(savedDiaChi.trim()).first()).toBeVisible();
    }

    // Kiểm tra bộ lọc Giấy phép & Hết hạn (RV-017) và nút Đăng xuất ở viewport hẹp (NRV-004)
    await page.setViewportSize({ width: 1280, height: 720 });
    await nav.getByRole('link', { name: 'Giấy phép & Hết hạn', exact: true }).click();
    await expect(page.getByRole('button', { name: 'Trong 90 ngày' })).toBeVisible();
    await expect(page.getByText('Chỉ hiển thị sắp hết hạn (ẩn đã quá hạn cũ)')).toBeVisible();

    // Kiểm tra QĐ đã áp dụng không hiển thị nút thu hồi trực tiếp (RV-012)
    await nav.getByRole('link', { name: 'Quyết định & Nhân lực', exact: true }).click();
    const appliedRows = page.locator('table tbody tr', { hasText: 'DA_AP_DUNG' });
    if ((await appliedRows.count()) > 0) {
      await expect(appliedRows.first().getByRole('button', { name: /Thu hồi/ })).toHaveCount(0);
    }
    await page.setViewportSize({ width: 800, height: 700 });
    await logout(page);
    await page.setViewportSize({ width: 1280, height: 720 });

    await loginAs(page, 'qtht01');
    await page.goto('/emr/luot-kham');
    await expect(page.getByText('Bạn không có quyền truy cập chức năng này.')).toBeVisible();
  });
});
