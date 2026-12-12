import { FormEvent, useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertTriangle,
  Bell,
  CheckCircle2,
  FlaskConical,
  Play,
  Send,
  Wrench,
  X,
} from "lucide-react";
import { useAuth } from "../../common/auth/AuthContext";
import {
  EmptyState,
  ErrorState,
  LoadingState,
  PaginationBar,
  StatusBadge,
  ToastBanner,
} from "../../common/components/StateViews";
import { TrangPhanHoi } from "../../common/types/api";
import { emrApi } from "./emrApi";
import {
  CanhBaoPhanHoi,
  ChiDinhClsPhanHoi,
  LoaiCanhBao,
  ThongBaoCanhBaoPhanHoi,
  TrangThaiCanhBao,
  TrangThaiChiDinh,
} from "./emrTypes";

/**
 * Người thực hiện:Trần Duy Hiếu
 * Mục đích: Màn hình xử lý cảnh báo nguy kịch CLS 30p / sinh hiệu 10p (UC-EMR-15, 25) và hàng đợi kỹ thuật viên CLS (UC-EMR-12, 13)
 */
export function ClsAlertsQueuePage() {
  const { hasAnyPerm, hasPerm } = useAuth();
  const canAlerts = hasAnyPerm(["EMR-15", "EMR-25"]);
  const canClsQueue = hasAnyPerm(["EMR-12", "EMR-13"]);

  const [tab, setTab] = useState<"alerts" | "clsQueue">(
    canAlerts ? "alerts" : "clsQueue",
  );
  const [alertLoai, setAlertLoai] = useState<LoaiCanhBao | "">("");
  const [alertStatus, setAlertStatus] = useState<TrangThaiCanhBao | "">("");
  const [alerts, setAlerts] = useState<CanhBaoPhanHoi[]>([]);
  const [thongBaoList, setThongBaoList] = useState<ThongBaoCanhBaoPhanHoi[]>(
    [],
  );

  const [clsStatus, setClsStatus] = useState<TrangThaiChiDinh | "">("");
  const [clsTrang, setClsTrang] = useState(0);
  const [clsData, setClsData] =
    useState<TrangPhanHoi<ChiDinhClsPhanHoi> | null>(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [toast, setToast] = useState<{
    type: "success" | "error";
    message: string;
  } | null>(null);

  // Alert handling modal (UC-EMR-15, 25)
  const [confirmAlert, setConfirmAlert] = useState<CanhBaoPhanHoi | null>(null);
  const [alertReason, setAlertReason] = useState("");
  const [daBaoBacSiTruc, setDaBaoBacSiTruc] = useState(true);

  // Result modal for KTV (UC-EMR-13)
  const [resultTarget, setResultTarget] = useState<ChiDinhClsPhanHoi | null>(
    null,
  );
  const [ketLuan, setKetLuan] = useState("");
  const [chiSoText, setChiSoText] = useState("WBC: 8.2 G/L, RBC: 4.5 T/L");
  const [nguonKq, setNguonKq] = useState<"LIS" | "NHAP_TAY">("LIS");
  const [ketQuaNguyKich, setKetQuaNguyKich] = useState(false);
  const [chiSoNguyKich, setChiSoNguyKich] = useState("");
  const [lyDoSua, setLyDoSua] = useState("");
  const [moPhongLoiLis, setMoPhongLoiLis] = useState(false);

  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      if (tab === "alerts" && canAlerts) {
        const [alertRes, notifRes] = await Promise.all([
          emrApi.danhSachCanhBao(alertLoai, alertStatus),
          emrApi.danhSachThongBaoCanhBao(),
        ]);
        setAlerts(alertRes);
        setThongBaoList(notifRes);
      } else if (tab === "clsQueue" && canClsQueue) {
        setClsData(await emrApi.hangDoiCls(clsStatus, clsTrang, 15));
      }
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Không thể tải dữ liệu CLS / Cảnh báo.",
      );
    } finally {
      setLoading(false);
    }
  }, [
    tab,
    canAlerts,
    canClsQueue,
    alertLoai,
    alertStatus,
    clsStatus,
    clsTrang,
  ]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const handleConfirmAlert = async (e: FormEvent) => {
    e.preventDefault();
    if (!confirmAlert || !alertReason.trim()) {
      setToast({
        type: "error",
        message: "Vui lòng nhập hướng xử trí lâm sàng.",
      });
      return;
    }
    setSubmitting(true);
    try {
      if (confirmAlert.loaiCanhBao === "KET_QUA") {
        await emrApi.xacNhanCanhBaoKetQua(confirmAlert.id, alertReason.trim());
      } else {
        await emrApi.xuLyCanhBaoSinhHieu(
          confirmAlert.id,
          alertReason.trim(),
          daBaoBacSiTruc,
        );
      }
      setConfirmAlert(null);
      setAlertReason("");
      setDaBaoBacSiTruc(true);
      setToast({
        type: "success",
        message: "Đã xác nhận / xử lý cảnh báo y khoa.",
      });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Xác nhận cảnh báo thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleMarkNotifRead = async (tbId: string) => {
    try {
      await emrApi.danhDauDaDocThongBao(tbId);
      setThongBaoList((prev) =>
        prev.map((t) => (t.id === tbId ? { ...t, daDoc: true } : t)),
      );
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Không thể cập nhật thông báo.",
      });
    }
  };

  const handleAdvanceCls = async (
    cd: ChiDinhClsPhanHoi,
    nextState: TrangThaiChiDinh,
  ) => {
    try {
      await emrApi.capNhatTienDoCls(cd.id, nextState);
      setToast({
        type: "success",
        message: `Đã cập nhật ${cd.maChiDinh} → ${nextState}.`,
      });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Cập nhật tiến độ thất bại.",
      });
    }
  };

  const handleFallbackCls = async (cd: ChiDinhClsPhanHoi) => {
    try {
      await emrApi.chuyenFallbackChiDinh(cd.id);
      setToast({
        type: "success",
        message: `Đã chuyển chỉ định ${cd.maChiDinh} sang nhập tay fallback.`,
      });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Kích hoạt fallback thất bại.",
      });
    }
  };

  const handleSubmitResult = async (e: FormEvent) => {
    e.preventDefault();
    if (!resultTarget || !ketLuan.trim()) {
      setToast({
        type: "error",
        message: "Vui lòng nhập kết luận cận lâm sàng.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.traKetQuaCls(resultTarget.id, {
        chiSo: { tomTatChiSo: chiSoText },
        ketLuan: ketLuan.trim(),
        nguon: nguonKq,
        ketQuaNguyKich,
        chiSoNguyKich: ketQuaNguyKich ? chiSoNguyKich.trim() : undefined,
        nguongNguyKich: ketQuaNguyKich
          ? "Ngưỡng nguy kịch phòng CLS"
          : undefined,
        lyDoSua:
          resultTarget.trangThai === "HOAN_THANH" ? lyDoSua.trim() : undefined,
        moPhongLoiKetNoi: moPhongLoiLis,
      });
      setResultTarget(null);
      setKetLuan("");
      setKetQuaNguyKich(false);
      setChiSoNguyKich("");
      setLyDoSua("");
      setMoPhongLoiLis(false);
      setToast({ type: "success", message: "Đã trả kết quả cận lâm sàng." });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Trả kết quả CLS thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const unreadCount = thongBaoList.filter((t) => !t.daDoc).length;

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Cảnh báo Y khoa & Hàng đợi Cận lâm sàng</h1>
          <p>
            Xác nhận cảnh báo CLS nguy kịch (hạn 30 phút · UC-EMR-15), sinh hiệu
            bất thường (hạn 10 phút · UC-EMR-25) và hàng đợi KTV (UC-EMR-12,
            13).
          </p>
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="tabs">
        {canAlerts && (
          <button
            type="button"
            className={`tab-btn ${tab === "alerts" ? "active" : ""}`}
            onClick={() => setTab("alerts")}
          >
            <AlertTriangle size={15} /> Cảnh báo nguy kịch & Sinh hiệu (
            {alerts.length})
            {unreadCount > 0 && (
              <StatusBadge
                label={`${unreadCount} thông báo quá hạn`}
                tone="danger"
              />
            )}
          </button>
        )}
        {canClsQueue && (
          <button
            type="button"
            className={`tab-btn ${tab === "clsQueue" ? "active" : ""}`}
            onClick={() => setTab("clsQueue")}
          >
            <FlaskConical size={15} /> Hàng đợi Kỹ thuật viên CLS
          </button>
        )}
      </div>

      {tab === "alerts" && canAlerts && (
        <div className="page-stack">
          {thongBaoList.length > 0 && (
            <div className="card" style={{ borderLeft: "4px solid #dc2626" }}>
              <div className="card-header">
                <h2>
                  <Bell size={17} /> Thông báo nhắc & Leo thang Quá hạn (
                  {unreadCount} chưa đọc)
                </h2>
              </div>
              <div className="page-stack" style={{ gap: 8 }}>
                {thongBaoList.slice(0, 6).map((tb) => (
                  <div
                    key={tb.id}
                    className="role-item"
                    style={{ background: tb.daDoc ? "#f8fafc" : "#fef2f2" }}
                  >
                    <div>
                      <StatusBadge
                        label={tb.loaiThongBao}
                        tone={tb.daDoc ? "neutral" : "danger"}
                      />{" "}
                      <strong>{tb.maLuotKham || ""}</strong> — {tb.noiDung}
                      <div className="muted-text" style={{ fontSize: 12 }}>
                        Gửi lúc:{" "}
                        {new Date(tb.thoiGianGui).toLocaleString("vi-VN")}
                      </div>
                    </div>
                    {!tb.daDoc && (
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => void handleMarkNotifRead(tb.id)}
                      >
                        Đánh dấu đã đọc
                      </button>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}

          <div className="card">
            <div className="toolbar">
              <select
                className="form-control toolbar-select"
                value={alertLoai}
                onChange={(e) =>
                  setAlertLoai(e.target.value as LoaiCanhBao | "")
                }
              >
                <option value="">Tất cả loại cảnh báo</option>
                <option value="KET_QUA">Kết quả CLS nguy kịch (30 phút)</option>
                <option value="SINH_HIEU">
                  Sinh hiệu bất thường (10 phút)
                </option>
              </select>
              <select
                className="form-control toolbar-select"
                value={alertStatus}
                onChange={(e) =>
                  setAlertStatus(e.target.value as TrangThaiCanhBao | "")
                }
              >
                <option value="">Tất cả trạng thái</option>
                <option value="CHO_XAC_NHAN">Chờ xác nhận</option>
                <option value="QUA_HAN">Quá hạn</option>
                <option value="DA_XAC_NHAN">Đã xác nhận</option>
              </select>
            </div>

            {loading ? (
              <LoadingState message="Đang tải danh sách cảnh báo..." />
            ) : error ? (
              <ErrorState message={error} onRetry={() => void loadData()} />
            ) : alerts.length === 0 ? (
              <EmptyState
                title="Không có cảnh báo nào"
                description="Không có cảnh báo vượt ngưỡng phù hợp bộ lọc."
              />
            ) : (
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Loại & Mức độ</th>
                      <th>Người bệnh / Lượt khám</th>
                      <th>Chỉ số vượt ngưỡng</th>
                      <th>Phát lúc / Hạn xử lý</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {alerts.map((cb) => (
                      <tr key={cb.id}>
                        <td>
                          <StatusBadge
                            label={
                              cb.loaiCanhBao === "KET_QUA"
                                ? "CLS Nguy kịch (30p)"
                                : "Sinh hiệu (10p)"
                            }
                            tone={
                              cb.mucDo === "NGUY_KICH" ? "danger" : "warning"
                            }
                          />
                        </td>
                        <td>
                          <strong>{cb.hoTenNguoiBenh}</strong>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            <Link to={`/emr/luot-kham/${cb.luotKhamId}`}>
                              {cb.maLuotKham}
                            </Link>{" "}
                            · {cb.tenKhoaPhong}
                          </div>
                        </td>
                        <td>
                          <strong>{cb.chiSoVuotNguong}</strong>
                          {cb.cachXuLy && (
                            <div
                              className="muted-text"
                              style={{ fontSize: 12 }}
                            >
                              Xử trí: {cb.cachXuLy}
                            </div>
                          )}
                        </td>
                        <td>
                          <div>
                            Phát:{" "}
                            {new Date(cb.thoiGianPhat).toLocaleString("vi-VN")}
                          </div>
                          <div
                            className={
                              cb.quaHan || cb.trangThai === "QUA_HAN"
                                ? "danger-text"
                                : "muted-text"
                            }
                            style={{ fontSize: 12 }}
                          >
                            Hạn:{" "}
                            {new Date(cb.hanXacNhan).toLocaleString("vi-VN")}{" "}
                            {cb.quaHan || cb.trangThai === "QUA_HAN"
                              ? "(Quá hạn!)"
                              : ""}
                          </div>
                        </td>
                        <td>
                          <StatusBadge
                            label={cb.trangThai}
                            tone={
                              cb.trangThai === "DA_XAC_NHAN"
                                ? "success"
                                : cb.trangThai === "QUA_HAN" || cb.quaHan
                                  ? "danger"
                                  : "warning"
                            }
                          />
                        </td>
                        <td>
                          {(cb.trangThai === "CHO_XAC_NHAN" ||
                            cb.trangThai === "QUA_HAN") && (
                            <button
                              type="button"
                              className="btn btn-primary btn-sm"
                              onClick={() => {
                                setConfirmAlert(cb);
                                setAlertReason("");
                                setDaBaoBacSiTruc(true);
                              }}
                            >
                              <CheckCircle2 size={14} />{" "}
                              {cb.loaiCanhBao === "KET_QUA"
                                ? "Xác nhận CLS"
                                : "Xử lý sinh hiệu"}
                            </button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}

      {tab === "clsQueue" && canClsQueue && (
        <div className="card">
          <div className="toolbar">
            <select
              className="form-control toolbar-select"
              value={clsStatus}
              onChange={(e) => {
                setClsStatus(e.target.value as TrangThaiChiDinh | "");
                setClsTrang(0);
              }}
            >
              <option value="">Hàng đợi đang hoạt động</option>
              <option value="DA_GUI">Đã gửi</option>
              <option value="DA_NHAN">Đã nhận</option>
              <option value="DANG_THUC_HIEN">Đang thực hiện</option>
              <option value="HOAN_THANH">Đã hoàn thành</option>
            </select>
          </div>

          {loading ? (
            <LoadingState message="Đang tải hàng đợi CLS..." />
          ) : error ? (
            <ErrorState message={error} onRetry={() => void loadData()} />
          ) : !clsData || clsData.danhSach.length === 0 ? (
            <EmptyState
              title="Chưa có chỉ định CLS trong hàng đợi"
              description="Khoa của bạn chưa có phiếu chỉ định phù hợp."
            />
          ) : (
            <>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Mã CĐ</th>
                      <th>Người bệnh</th>
                      <th>Dịch vụ CLS</th>
                      <th>Trạng thái LIS / PACS</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {clsData.danhSach.map((cd) => (
                      <tr key={cd.id}>
                        <td>
                          <code>{cd.maChiDinh}</code>
                        </td>
                        <td>
                          <strong>{cd.hoTenNguoiBenh}</strong>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {cd.maLuotKham}
                          </div>
                        </td>
                        <td>
                          <strong>{cd.tenDichVu}</strong>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            BS: {cd.tenBacSiChiDinh}
                          </div>
                        </td>
                        <td>
                          <StatusBadge
                            label={cd.trangThai}
                            tone={
                              cd.trangThai === "HOAN_THANH" ? "success" : "info"
                            }
                          />
                          <div
                            className={
                              cd.trangThaiKetNoiLisPacs.startsWith("Thất bại")
                                ? "danger-text"
                                : "muted-text"
                            }
                            style={{ fontSize: 12 }}
                          >
                            {cd.trangThaiKetNoiLisPacs}
                          </div>
                        </td>
                        <td>
                          <div className="row-actions">
                            {hasPerm("EMR-12") && cd.trangThai === "DA_GUI" && (
                              <button
                                type="button"
                                className="btn btn-secondary btn-sm"
                                onClick={() =>
                                  void handleAdvanceCls(cd, "DA_NHAN")
                                }
                              >
                                Tiếp nhận
                              </button>
                            )}
                            {hasPerm("EMR-12") &&
                              (cd.trangThai === "DA_GUI" ||
                                cd.trangThai === "DA_NHAN") && (
                                <button
                                  type="button"
                                  className="btn btn-secondary btn-sm"
                                  onClick={() =>
                                    void handleAdvanceCls(cd, "DANG_THUC_HIEN")
                                  }
                                >
                                  <Play size={14} /> Thực hiện
                                </button>
                              )}
                            {(hasPerm("EMR-12") || hasPerm("EMR-13")) &&
                              cd.trangThaiKetNoiLisPacs.startsWith(
                                "Thất bại",
                              ) && (
                                <button
                                  type="button"
                                  className="btn btn-secondary btn-sm"
                                  onClick={() => void handleFallbackCls(cd)}
                                >
                                  <Wrench size={14} /> Fallback nhập tay
                                </button>
                              )}
                            {hasPerm("EMR-13") && cd.trangThai !== "DA_HUY" && (
                              <button
                                type="button"
                                className="btn btn-primary btn-sm"
                                onClick={() => setResultTarget(cd)}
                              >
                                <Send size={14} />{" "}
                                {cd.trangThai === "HOAN_THANH"
                                  ? "Đính chính KQ"
                                  : "Trả kết quả"}
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <PaginationBar
                trang={clsData.trang}
                tongSoTrang={clsData.tongSoTrang}
                tongSoPhanTu={clsData.tongSoPhanTu}
                onPageChange={setClsTrang}
              />
            </>
          )}
        </div>
      )}

      {confirmAlert && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>
                {confirmAlert.loaiCanhBao === "KET_QUA"
                  ? "Xác nhận cảnh báo CLS nguy kịch (UC-EMR-15)"
                  : "Xử lý cảnh báo sinh hiệu (UC-EMR-25)"}
              </h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setConfirmAlert(null)}
              >
                <X size={18} />
              </button>
            </div>
            <form
              onSubmit={(e) => void handleConfirmAlert(e)}
              className="modal-body"
            >
              <p>
                Người bệnh <strong>{confirmAlert.hoTenNguoiBenh}</strong> — Chỉ
                số: <strong>{confirmAlert.chiSoVuotNguong}</strong>
              </p>
              <div className="form-group">
                <label className="form-label">
                  Hướng xử trí / đánh giá lâm sàng{" "}
                  <span className="required">*</span>
                </label>
                <textarea
                  className="form-control"
                  rows={3}
                  value={alertReason}
                  onChange={(e) => setAlertReason(e.target.value)}
                />
              </div>
              {confirmAlert.loaiCanhBao === "SINH_HIEU" && (
                <div className="form-group" style={{ marginTop: 10 }}>
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={daBaoBacSiTruc}
                      onChange={(e) => setDaBaoBacSiTruc(e.target.checked)}
                    />
                    <span>Đã báo bác sĩ trực ngay lập tức</span>
                  </label>
                </div>
              )}
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setConfirmAlert(null)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  Xác nhận xử trí
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {resultTarget && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Trả kết quả CLS — {resultTarget.maChiDinh}</h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setResultTarget(null)}
              >
                <X size={18} />
              </button>
            </div>
            <form
              onSubmit={(e) => void handleSubmitResult(e)}
              className="modal-body"
            >
              <div className="form-grid">
                <div className="form-group">
                  <label className="form-label">Nguồn kết quả</label>
                  <select
                    className="form-control"
                    value={nguonKq}
                    onChange={(e) =>
                      setNguonKq(e.target.value as "LIS" | "NHAP_TAY")
                    }
                  >
                    <option value="LIS">LIS mô phỏng</option>
                    <option value="NHAP_TAY">Nhập tay fallback</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Tóm tắt chỉ số</label>
                  <input
                    type="text"
                    className="form-control"
                    value={chiSoText}
                    onChange={(e) => setChiSoText(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Kết luận cận lâm sàng <span className="required">*</span>
                  </label>
                  <textarea
                    className="form-control"
                    rows={3}
                    value={ketLuan}
                    onChange={(e) => setKetLuan(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={ketQuaNguyKich}
                      onChange={(e) => setKetQuaNguyKich(e.target.checked)}
                    />
                    <span>
                      Đánh dấu kết quả NGUY KỊCH (Tự phát cảnh báo hạn 30 phút
                      UC-EMR-15)
                    </span>
                  </label>
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={moPhongLoiLis}
                      onChange={(e) => setMoPhongLoiLis(e.target.checked)}
                    />
                    <span>
                      Mô phỏng lỗi đồng bộ LIS (khi dùng nguồn LIS sẽ yêu cầu
                      chuyển Nhập tay fallback)
                    </span>
                  </label>
                </div>
                {ketQuaNguyKich && (
                  <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                    <label className="form-label">
                      Chỉ số nguy kịch cụ thể
                    </label>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="Ví dụ: PLT 35 G/L (< 50 G/L)"
                      value={chiSoNguyKich}
                      onChange={(e) => setChiSoNguyKich(e.target.value)}
                    />
                  </div>
                )}
                {resultTarget.trangThai === "HOAN_THANH" && (
                  <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                    <label className="form-label">
                      Lý do đính chính kết quả (tạo phiên bản mới){" "}
                      <span className="required">*</span>
                    </label>
                    <input
                      type="text"
                      className="form-control"
                      value={lyDoSua}
                      onChange={(e) => setLyDoSua(e.target.value)}
                    />
                  </div>
                )}
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setResultTarget(null)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  Lưu & Trả kết quả
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
