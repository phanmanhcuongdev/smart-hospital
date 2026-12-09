import { defineConfig } from '@playwright/test';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Cấu hình kiểm thử trình duyệt thật Playwright E2E trên http://127.0.0.1:8080
 */
export default defineConfig({
  testDir: './e2e',
  timeout: 30_000,
  fullyParallel: false,
  retries: 0,
  reporter: 'list',
  use: {
    baseURL: process.env.E2E_BASE_URL || 'http://127.0.0.1:8080',
    channel: 'chrome',
    headless: true,
    viewport: { width: 1440, height: 900 },
  },
});
