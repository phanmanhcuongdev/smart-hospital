import { useCallback, useEffect, useState } from 'react';
import { AlertTriangle, CheckCircle, ShieldAlert, XCircle } from 'lucide-react';
import { useAuth } from '../../common/auth/AuthContext';
import { ConfirmModal } from '../../common/components/ConfirmModal';
import {
  EmptyState,
  ErrorState,
  LoadingState,
  PaginationBar,
  StatusBadge,
  ToastBanner,
} from '../../common/components/StateViews';
import { TrangPhanHoi } from '../../common/types/api';
import { hrApi } from './hrApi';
import { GiayPhepPhanHoi, TrangThaiGiayPhep } from './hrTypes';
import { nhanMucCanhBao, nhanTrangThaiGiayPhep } from './hrLabels';

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Màn hình xác minh/từ chối/thu hồi giấy phép hành nghề (TU_CHOI - DEV-001) và cảnh báo hết hạn 90/30/7 ngày (MH-HR-07, 08; UC-HR-11, 12)
 */
export function LicenseAlertsPage() {
  const { hasPerm } = useAuth();
  const [tab, setTab] = useState<'expiring' | 'verify'>('expiring');
  const [mocNgay, setMocNgay] = useState<number>(90);
  const [chiSapHetHan, setChiSapHetHan] = useState<boolean>(true);
  const [expData, setExpData] = useState<TrangPhanHoi<GiayPhepPhanHoi> | null>(null);
  const [trang, setTrang] = useState(0);

  const [statusFilter, setStatusFilter] = useState<TrangThaiGiayPhep | ''>('CHO_XAC_MINH');
  const [verifyData, setVerifyData] = useState<TrangPhanHoi<GiayPhepPhanHoi> | null>(null);
  const [verifyTrang, setVerifyTrang] = useState(0);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const [actionTarget, setActionTarget] = useState<{ gp: GiayPhepPhanHoi; status: TrangThaiGiayPhep } | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      if (tab === 'expiring') {
        setExpData(await hrApi.giayPhepSapHetHan(mocNgay, trang, 15, chiSapHetHan));
      } else {
        setVerifyData(await hrApi.danhSachGiayPhep(statusFilter, verifyTrang, 15));
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tải danh sách giấy phép hành nghề.');
    } finally {
      setLoading(false);
    }
  }, [tab, mocNgay, trang, chiSapHetHan, statusFilter, verifyTrang]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const handleVerifyAction = async (reason: string) => {
    if (!actionTarget) return;
    setSubmitting(true);
    try {
      await hrApi.xacMinhGiayPhep(actionTarget.gp.id, actionTarget.status, reason || undefined);
      setActionTarget(null);
      setToast({ type: 'success', message: 'Cập nhật trạng thái giấy phép hành nghề thành công.' });
      await loadData();
    } catch (err) {
      setToast({ type: 'error', message: err instanceof Error ? err.message : 'Thao tác thất bại.' });
    } finally {
      setSubmitting(false);
    }
  };

  const toneFor = (st: TrangThaiGiayPhep) =>
    st === 'DA_XAC_MINH' ? 'success' : st === 'CHO_XAC_MINH' ? 'warning' : 'danger';

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Giấy phép Hành nghề & Cảnh báo Hết hạn</h1>
          <p>Theo dõi mốc cảnh báo 90 / 30 / 7 ngày và xác minh / từ chối / thu hồi giấy phép hành nghề</p>
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="row-actions">
        <button
          type="button"
          className={`btn ${tab === 'expiring' ? 'btn-primary' : 'btn-secondary'}`}
          onClick={() => setTab('expiring')}
        >
          <AlertTriangle size={16} />
          <span>Sắp hết hạn (UC-HR-12)</span>
        </button>
        {hasPerm('HR-11') && (
          <button
            type="button"
            className={`btn ${tab === 'verify' ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setTab('verify')}
          >
            <ShieldAlert size={16} />
            <span>Xác minh & Thu hồi (UC-HR-11)</span>
          </button>
        )}
      </div>

      <div className="card">
        <div className="toolbar">
          {tab === 'expiring' ? (
            <div className="row-actions" style={{ flexWrap: 'wrap' }}>
              {[90, 30, 7].map((m) => (
                <button
                  key={m}
                  type="button"
                  className={`btn btn-sm ${mocNgay === m ? 'btn-primary' : 'btn-secondary'}`}
                  onClick={() => {
                    setMocNgay(m);
                    setTrang(0);
                  }}
                >
                  Trong {m} ngày
                </button>
              ))}
              <label className="checkbox-inline" style={{ marginLeft: '0.5rem' }}>
                <input
                  type="checkbox"
                  checked={chiSapHetHan}
                  onChange={(e) => {
                    setChiSapHetHan(e.target.checked);
                    setTrang(0);
                  }}
                />
                <span>Chỉ hiển thị sắp hết hạn (ẩn đã quá hạn cũ)</span>
              </label>
            </div>
          ) : (
            <select
              className="form-control toolbar-select"
              value={statusFilter}
              onChange={(e) => {
                setStatusFilter(e.target.value as TrangThaiGiayPhep | '');
                setVerifyTrang(0);
              }}
            >
              <option value="">Tất cả trạng thái</option>
              <option value="CHO_XAC_MINH">Chờ xác minh</option>
              <option value="DA_XAC_MINH">Đã xác minh</option>
              <option value="TU_CHOI">Bị từ chối</option>
              <option value="THU_HOI">Đã thu hồi</option>
            </select>
          )}
        </div>

        {loading && <LoadingState />}
        {!loading && error && <ErrorState message={error} onRetry={() => void loadData()} />}

        {!loading && !error && tab === 'expiring' && expData && (
          expData.danhSach.length === 0 ? (
            <EmptyState title="Không có giấy phép sắp hết hạn trong mốc này" />
          ) : (
            <>
              <div className="table-wrap">
                <table className="table">
                  <thead>
                    <tr>
                      <th>Số giấy phép</th>
                      <th>Nhân viên & Khoa</th>
                      <th>Phạm vi hành nghề</th>
                      <th>Ngày hết hạn</th>
                      <th>Cảnh báo</th>
                    </tr>
                  </thead>
                  <tbody>
                    {expData.danhSach.map((gp) => (
                      <tr key={gp.id}>
                        <td>
                        <code>{gp.soGiayPhep}</code>
                        {gp.fileScan && <div className="muted-text">Scan: {gp.fileScan}</div>}
                      </td>
                        <td>
                          <strong>{gp.hoTenNhanVien}</strong> ({gp.maNhanVien})
                          <div className="muted-text">{gp.tenKhoaPhong || '—'}</div>
                        </td>
                        <td>{gp.phamViHanhNghe}</td>
                        <td>{gp.ngayHetHan}</td>
                        <td>
                          <StatusBadge
                            label={nhanMucCanhBao(gp.mucCanhBao, gp.soNgayConLai)}
                            tone={(gp.soNgayConLai ?? 99) <= 7 ? 'danger' : (gp.soNgayConLai ?? 99) <= 30 ? 'warning' : 'info'}
                          />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <PaginationBar
                trang={expData.trang}
                tongSoTrang={expData.tongSoTrang}
                tongSoPhanTu={expData.tongSoPhanTu}
                onPageChange={setTrang}
              />
            </>
          )
        )}

        {!loading && !error && tab === 'verify' && verifyData && (
          verifyData.danhSach.length === 0 ? (
            <EmptyState />
          ) : (
            <>
              <div className="table-wrap">
                <table className="table">
                  <thead>
                    <tr>
                      <th>Số giấy phép</th>
                      <th>Nhân viên</th>
                      <th>Phạm vi & Nơi cấp</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {verifyData.danhSach.map((gp) => (
                    <tr key={gp.id}>
                      <td><code>{gp.soGiayPhep}</code></td>
                      <td>
                        <strong>{gp.hoTenNhanVien}</strong> ({gp.maNhanVien})
                        <div className="muted-text">{gp.tenKhoaPhong || '—'}</div>
                      </td>
                      <td>
                        <div>{gp.phamViHanhNghe}</div>
                        <div className="muted-text">{gp.noiCap || '—'} · Cấp {gp.ngayCap}</div>
                      </td>
                      <td>
                        <StatusBadge label={nhanTrangThaiGiayPhep(gp.trangThaiXacMinh)} tone={toneFor(gp.trangThaiXacMinh)} />
                        {gp.lyDoThuHoi && <div className="muted-text text-danger mt-1">{gp.lyDoThuHoi}</div>}
                      </td>
                      <td>
                        {hasPerm('HR-11') ? (
                          <div className="row-actions">
                            {gp.trangThaiXacMinh === 'CHO_XAC_MINH' && (
                              <button
                                type="button"
                                className="btn btn-primary btn-sm"
                                onClick={() => setActionTarget({ gp, status: 'DA_XAC_MINH' })}
                              >
                                <CheckCircle size={14} />
                                <span>Xác minh</span>
                              </button>
                            )}
                            {gp.trangThaiXacMinh === 'CHO_XAC_MINH' && (
                              <button
                                type="button"
                                className="btn btn-danger btn-sm"
                                onClick={() => setActionTarget({ gp, status: 'TU_CHOI' })}
                              >
                                <XCircle size={14} />
                                <span>Từ chối</span>
                              </button>
                            )}
                            {gp.trangThaiXacMinh === 'DA_XAC_MINH' && (
                              <button
                                type="button"
                                className="btn btn-danger btn-sm"
                                onClick={() => setActionTarget({ gp, status: 'THU_HOI' })}
                              >
                                <span>Thu hồi</span>
                              </button>
                            )}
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
              trang={verifyData.trang}
              tongSoTrang={verifyData.tongSoTrang}
              tongSoPhanTu={verifyData.tongSoPhanTu}
              onPageChange={setVerifyTrang}
            />
            </>
          )
        )}
      </div>

      <ConfirmModal
        open={Boolean(actionTarget)}
        title={
          actionTarget?.status === 'DA_XAC_MINH'
            ? 'Xác minh giấy phép hành nghề'
            : actionTarget?.status === 'TU_CHOI'
              ? 'Từ chối xác minh giấy phép'
              : 'Thu hồi giấy phép hành nghề'
        }
        description={`Xác nhận chuyển trạng thái giấy phép ${actionTarget?.gp.soGiayPhep} của ${actionTarget?.gp.hoTenNhanVien}.`}
        confirmLabel="Xác nhận"
        danger={actionTarget?.status !== 'DA_XAC_MINH'}
        requireReason={actionTarget?.status !== 'DA_XAC_MINH'}
        reasonLabel="Lý do từ chối / thu hồi"
        submitting={submitting}
        onConfirm={(reason) => void handleVerifyAction(reason)}
        onCancel={() => setActionTarget(null)}
      />
    </div>
  );
}
