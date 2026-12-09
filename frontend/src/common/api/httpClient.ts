import { ApiPhanHoi } from '../types/api';

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Tiện ích gọi REST API chuẩn hóa cookie HttpOnly, CSRF Double-Submit và xử lý lỗi tiếng Việt
 */

export class ApiError extends Error {
  status: number;

  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

let unauthorizedHandler: (() => void) | null = null;

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Đăng ký callback xử lý khi phiên đăng nhập hết hạn (HTTP 401)
 */
export function registerUnauthorizedHandler(handler: (() => void) | null): void {
  unauthorizedHandler = handler;
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Đọc giá trị cookie theo tên từ trình duyệt
 */
function readCookie(name: string): string | null {
  const prefix = `${encodeURIComponent(name)}=`;
  const parts = document.cookie.split(';');
  for (const part of parts) {
    const trimmed = part.trim();
    if (trimmed.startsWith(prefix)) {
      return decodeURIComponent(trimmed.substring(prefix.length));
    }
  }
  return null;
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Bảo đảm có CSRF token hợp lệ trước khi gửi các yêu cầu thay đổi dữ liệu
 */
export async function ensureCsrfToken(): Promise<string> {
  const existing = readCookie('XSRF-TOKEN');
  if (existing) {
    return existing;
  }
  const res = await fetch('/api/sys/csrf', {
    method: 'GET',
    credentials: 'include',
  });
  if (res.ok) {
    const json = (await res.json()) as ApiPhanHoi<{ token: string }>;
    return readCookie('XSRF-TOKEN') ?? json.duLieu?.token ?? '';
  }
  return '';
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Gửi HTTP request kèm cookie phiên, CSRF token và bóc tách dữ liệu ApiPhanHoi
 */
export async function apiRequest<T>(
  url: string,
  options: RequestInit = {},
  suppressUnauthorizedCallback = false
): Promise<T> {
  const method = (options.method ?? 'GET').toUpperCase();
  const headers = new Headers(options.headers);

  if (options.body && !headers.has('Content-Type') && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
  }

  if (!['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method)) {
    const csrf = await ensureCsrfToken();
    if (csrf) {
      headers.set('X-XSRF-TOKEN', csrf);
    }
  }

  const response = await fetch(url, {
    ...options,
    method,
    headers,
    credentials: 'include',
  });

  if (response.status === 401 && !suppressUnauthorizedCallback && unauthorizedHandler) {
    unauthorizedHandler();
  }

  const contentType = response.headers.get('Content-Type') ?? '';
  if (!contentType.includes('application/json')) {
    if (!response.ok) {
      throw new ApiError(response.status, `Lỗi kết nối máy chủ (HTTP ${response.status}).`);
    }
    return undefined as T;
  }

  const payload = (await response.json()) as ApiPhanHoi<T>;
  if (!response.ok || !payload.thanhCong) {
    throw new ApiError(response.status, payload.thongBao || `Thao tác thất bại (HTTP ${response.status}).`);
  }
  return payload.duLieu;
}

/**
 * Người thực hiện: AI Agent hỗ trợ triển khai (chưa xác nhận thành viên chịu trách nhiệm chính thức)
 * Mục đích: Tải xuống tệp xuất dữ liệu (CSV/PDF) kèm cookie xác thực
 */
export async function downloadFile(url: string, fallbackFileName: string): Promise<void> {
  const response = await fetch(url, {
    method: 'GET',
    credentials: 'include',
  });
  if (response.status === 401 && unauthorizedHandler) {
    unauthorizedHandler();
    throw new ApiError(401, 'Phiên đăng nhập đã hết hạn.');
  }
  if (!response.ok) {
    const contentType = response.headers.get('Content-Type') ?? '';
    if (contentType.includes('application/json')) {
      const err = (await response.json()) as ApiPhanHoi<void>;
      throw new ApiError(response.status, err.thongBao || 'Không thể tải tệp.');
    }
    throw new ApiError(response.status, `Không thể tải tệp (HTTP ${response.status}).`);
  }

  const blob = await response.blob();
  const objectUrl = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = objectUrl;
  link.download = fallbackFileName;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(objectUrl);
}
