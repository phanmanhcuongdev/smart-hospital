import { FormEvent, useCallback, useEffect, useState } from 'react';
import { CheckCircle, Plus, X, XCircle } from 'lucide-react';
import { useAuth } from '../../common/auth/AuthContext';
import { ConfirmModal } from '../../common/components/ConfirmModal';
import { SearchableAutocomplete } from '../../common/components/SearchableAutocomplete';
import {
  EmptyState,
  ErrorState,
  LoadingState,
  PaginationBar,
  StatusBadge,
  ToastBanner,
} from '../../common/components/StateViews';
import { PhamViQuyen, TrangPhanHoi } from '../../common/types/api';
import { sysApi } from './sysApi';
import { QuyenPhanHoi, TaiKhoanPhanHoi, TrangThaiYeuCauQuyen, YeuCauQuyenPhanHoi } from './sysTypes';

/**
 * Người thực hiện: Phùng Xuân Nam
 * Mục đích: Màn hình đề nghị (Trưởng khoa) và duyệt bốn mắt (Ban Giám đốc) quyền nhạy cảm (MH-SYS-08; UC-SYS-09, 10)
 */
export function SensitivePermissionPage() {
  const { hasPerm } = useAuth();
  const [trangThai, setTrangThai] = useState<TrangThaiYeuCauQuyen | ''>('');
  const [trang, setTrang] = useState(0);
  const [data, setData] = useState<TrangPhanHoi<YeuCauQuyenPhanHoi> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  // Create request modal (UC-SYS-09)
  const [createOpen, setCreateOpen] = useState(false);
  const [perms, setPerms] = useState<QuyenPhanHoi[]>([]);
  const [targetAccount, setTargetAccount] = useState<TaiKhoanPhanHoi | null>(null);
  const [quyenId, setQuyenId] = useState('');
  const [phamVi, setPhamVi] = useState<PhamViQuyen>('T');
  const [thoiHan, setThoiHan] = useState(() => {
    const d = new Date();
    d.setDate(d.getDate() + 14);
    return d.toISOString().slice(0, 10);
  });
  const [lyDo, setLyDo] = useState('');
  const [submitting, setSubmitting] = useState(false);

  // Approve/Reject modal (UC-SYS-10)
  const [decisionTarget, setDecisionTarget] = useState<{ req: YeuCauQuyenPhanHoi; approve: boolean } | null>(null);
  const [deciding, setDeciding] = useState(false);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tải danh sách yêu cầu quyền nhạy cảm theo bộ lọc
   */
  const loadList = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await sysApi.danhSachYeuCauQuyen({ trangThai, trang, kichThuoc: 10 });
      setData(res);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh sách đề nghị quyền nhạy cảm.');
    } finally {
      setLoading(false);
    }
  }, [trangThai, trang]);

  useEffect(() => {
    void loadList();
  }, [loadList]);

  useEffect(() => {
    if (!hasPerm('SYS-09')) return;
    sysApi.danhSachQuyen().then((list) => {
      const sensitive = list.filter((p) => p.nhayCam);
      setPerms(sensitive);
      if (sensitive.length > 0) setQuyenId(sensitive[0].id);
    });
  }, [hasPerm]);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Tìm nhân sự có tài khoản cho ô gợi ý khi lập đề nghị
   */
  const searchAccounts = useCallback(async (kw: string) => {
    const res = await sysApi.traCuuNhanSuDeNghiQuyen(kw, 0, 10);
    return res.danhSach;
  }, []);

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Kiểm tra và gửi đề nghị cấp quyền nhạy cảm
   */
  const handleSubmitRequest = async (e: FormEvent) => {
    e.preventDefault();
    if (!targetAccount || !quyenId || !lyDo.trim()) {
      setToast({ type: 'error', message: 'Vui lòng điền đủ thông tin tài khoản, quyền nhạy cảm và lý do.' });
      return;
    }
    setSubmitting(true);
    try {
      await sysApi.deNghiQuyen({
        tblTaiKhoanId: targetAccount.id,
        tblQuyenId: quyenId,
        phamVi,
        thoiHan,
        lyDo: lyDo.trim(),
      });
      setCreateOpen(false);
      setTargetAccount(null);
      setLyDo('');
      setToast({ type: 'success', message: 'Đã gửi đề nghị cấp quyền nhạy cảm chờ Ban Giám đốc phê duyệt.' });
      await loadList();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể gửi đề nghị.' });
    } finally {
      setSubmitting(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Gửi quyết định phê duyệt hoặc từ chối yêu cầu quyền
   */
  const handleDecision = async (reason: string) => {
    if (!decisionTarget) return;
    setDeciding(true);
    try {
      await sysApi.duyetQuyen(decisionTarget.req.id, decisionTarget.approve, decisionTarget.approve ? undefined : reason);
      setDecisionTarget(null);
      setToast({
        type: 'success',
        message: decisionTarget.approve ? 'Đã phê duyệt quyền nhạy cảm.' : 'Đã từ chối đề nghị quyền nhạy cảm.',
      });
      await loadList();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Không thể xử lý đề nghị.' });
    } finally {
      setDeciding(false);
    }
  };

  /**
   * Người thực hiện: Phùng Xuân Nam
   * Mục đích: Chọn màu nhãn theo trạng thái yêu cầu quyền
   */
  const toneFor = (st: TrangThaiYeuCauQuyen) =>
    st === 'DA_DUYET' ? 'success' : st === 'CHO_DUYET' ? 'warning' : 'danger';

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Đề nghị & Duyệt Quyền Nhạy cảm</h1>
          <p>Trưởng khoa đề nghị theo phạm vi khoa · Ban Giám đốc phê duyệt bốn mắt (V4)</p>
        </div>
        {hasPerm('SYS-09') && (
          <button type="button" className="btn btn-primary" onClick={() => setCreateOpen(true)}>
            <Plus size={16} />
            <span>Tạo đề nghị quyền</span>
          </button>
        )}
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="card">
        <div className="toolbar">
          <select
            className="form-control toolbar-select"
            value={trangThai}
            onChange={(e) => {
              setTrangThai(e.target.value as TrangThaiYeuCauQuyen | '');
              setTrang(0);
            }}
          >
            <option value="">Tất cả trạng thái</option>
            <option value="CHO_DUYET">Chờ duyệt</option>
            <option value="DA_DUYET">Đã duyệt</option>
            <option value="TU_CHOI">Từ chối</option>
          </select>
        </div>

        {loading && <LoadingState />}
        {!loading && error && <ErrorState message={error} onRetry={() => void loadList()} />}
        {!loading && !error && data && data.danhSach.length === 0 && <EmptyState />}
        {!loading && !error && data && data.danhSach.length > 0 && (
          <>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Nhân viên nhận</th>
                    <th>Quyền nhạy cảm</th>
                    <th>Phạm vi & Thời hạn</th>
                    <th>Người đề nghị & Lý do</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.danhSach.map((item) => (
                    <tr key={item.id}>
                      <td>
                        <strong>{item.hoTenNhanVien}</strong>
                        <div className="muted-text"><code>{item.tenDangNhap}</code></div>
                      </td>
                      <td>
                        <code>{item.maQuyen}</code> — {item.tenQuyen}
                      </td>
                      <td>
                        <StatusBadge label={item.phamVi} tone="info" /> · Hạn {item.thoiHan}
                      </td>
                      <td>
                        <div><strong>{item.tenNguoiDeNghi}</strong></div>
                        <div className="muted-text">{item.lyDo}</div>
                      </td>
                      <td>
                        <StatusBadge label={item.trangThai} tone={toneFor(item.trangThai)} />
                        {item.tenNguoiDuyet && <div className="muted-text">Duyệt: {item.tenNguoiDuyet}</div>}
                        {item.lyDoTuChoi && <div className="muted-text text-danger">Lý do: {item.lyDoTuChoi}</div>}
                      </td>
                      <td>
                        {hasPerm('SYS-10') && item.trangThai === 'CHO_DUYET' ? (
                          <div className="row-actions">
                            <button
                              type="button"
                              className="btn btn-primary btn-sm"
                              onClick={() => setDecisionTarget({ req: item, approve: true })}
                            >
                              <CheckCircle size={14} />
                              <span>Duyệt</span>
                            </button>
                            <button
                              type="button"
                              className="btn btn-danger btn-sm"
                              onClick={() => setDecisionTarget({ req: item, approve: false })}
                            >
                              <XCircle size={14} />
                              <span>Từ chối</span>
                            </button>
                          </div>
                        ) : (
                          '—'
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <PaginationBar
              trang={data.trang}
              tongSoTrang={data.tongSoTrang}
              tongSoPhanTu={data.tongSoPhanTu}
              onPageChange={setTrang}
            />
          </>
        )}
      </div>

      {createOpen && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Đề nghị cấp quyền nhạy cảm (UC-SYS-09)</h3>
              <button type="button" className="icon-btn" onClick={() => setCreateOpen(false)} aria-label="Đóng">
                <X size={18} />
              </button>
            </div>
            <form onSubmit={(e) => void handleSubmitRequest(e)}>
              <div className="modal-body form-stack">
                <SearchableAutocomplete
                  label="Tài khoản nhân viên trong khoa"
                  required
                  minChars={2}
                  value={targetAccount}
                  onChange={setTargetAccount}
                  onSearch={searchAccounts}
                  getKey={(a) => a.id}
                  getLabel={(a) => `${a.hoTen} (${a.tenDangNhap} · ${a.tenKhoaPhong || 'N/A'})`}
                  renderOption={(a) => (
                    <div>
                      <strong>{a.hoTen}</strong> ({a.tenDangNhap})
                      <div className="muted-text">{a.maNhanVien} · {a.tenKhoaPhong || 'Toàn viện'}</div>
                    </div>
                  )}
                />
                <div className="form-group">
                  <label className="form-label">Mã quyền nhạy cảm <span className="required">*</span></label>
                  <select className="form-control" value={quyenId} onChange={(e) => setQuyenId(e.target.value)}>
                    {perms.map((p) => (
                      <option key={p.id} value={p.id}>
                        {p.maQuyen} — {p.tenQuyen}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="grid-2">
                  <div className="form-group">
                    <label className="form-label">Phạm vi</label>
                    <select className="form-control" value={phamVi} onChange={(e) => setPhamVi(e.target.value as PhamViQuyen)}>
                      <option value="T">T (Tạm thời)</option>
                      <option value="R">R (Riêng)</option>
                      <option value="K">K (Khoa)</option>
                      <option value="V">V (Toàn viện)</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Hiệu lực đến ngày</label>
                    <input type="date" className="form-control" value={thoiHan} onChange={(e) => setThoiHan(e.target.value)} />
                  </div>
                </div>
                <div className="form-group">
                  <label className="form-label">Lý do đề nghị <span className="required">*</span></label>
                  <textarea className="form-control" rows={3} value={lyDo} onChange={(e) => setLyDo(e.target.value)} />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setCreateOpen(false)}>Hủy</button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>
                  {submitting ? 'Đang gửi...' : 'Gửi đề nghị'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmModal
        open={Boolean(decisionTarget)}
        title={decisionTarget?.approve ? 'Phê duyệt quyền nhạy cảm (V4)' : 'Từ chối đề nghị quyền nhạy cảm'}
        description={`Xác nhận ${decisionTarget?.approve ? 'phê duyệt' : 'từ chối'} cấp quyền ${decisionTarget?.req.maQuyen} cho ${decisionTarget?.req.hoTenNhanVien}.`}
        confirmLabel={decisionTarget?.approve ? 'Phê duyệt' : 'Từ chối'}
        danger={!decisionTarget?.approve}
        requireReason={!decisionTarget?.approve}
        reasonLabel="Lý do từ chối"
        submitting={deciding}
        onConfirm={(reason) => void handleDecision(reason)}
        onCancel={() => setDecisionTarget(null)}
      />
    </div>
  );
}
