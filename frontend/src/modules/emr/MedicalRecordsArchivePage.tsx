import { FormEvent, useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  Archive,
  BookOpenCheck,
  CheckCircle2,
  FileKey2,
  Lock,
  Plus,
  ShieldAlert,
  X,
} from "lucide-react";
import { useAuth } from "../../common/auth/AuthContext";
import { ConfirmModal } from "../../common/components/ConfirmModal";
import { SearchableAutocomplete } from "../../common/components/SearchableAutocomplete";
import {
  EmptyState,
  ErrorState,
  LoadingState,
  PaginationBar,
  StatusBadge,
  ToastBanner,
} from "../../common/components/StateViews";
import { TrangPhanHoi } from "../../common/types/api";
import { NhatKyPhanHoi } from "../sys/sysTypes";
import { emrApi } from "./emrApi";
import {
  BenhAnChiTietPhanHoi,
  BenhAnTraCuuMuonPhanHoi,
  HoSoKhanCapTraCuuPhanHoi,
  PhieuMuonPhanHoi,
  QuyenKhanCapPhanHoi,
  TrangThaiBenhAn,
} from "./emrTypes";

/**
 * Người thực hiện: Trần Duy Hiếu
 * Mục đích: Màn hình quản lý bệnh án điện tử (trình ký/khóa V4), cho mượn hồ sơ, mở khẩn cấp 4 giờ phạm vi T và nhật ký truy cập (MH-EMR-20..24; UC-EMR-29..35)
 */
export function MedicalRecordsArchivePage() {
  const { user, hasAnyPerm, hasPerm } = useAuth();
  const canRecords = hasAnyPerm([
    "EMR-29",
    "EMR-30",
    "EMR-31",
    "EMR-32",
    "EMR-33",
  ]);
  const canLoan = hasPerm("EMR-33");
  const canEmergency = hasAnyPerm(["EMR-34", "EMR-35"]);
  const canAudit = hasPerm("EMR-35");

  const initialTab = canRecords
    ? "records"
    : canLoan
      ? "loans"
      : canEmergency
        ? "emergency"
        : "audit";
  const [tab, setTab] = useState<"records" | "loans" | "emergency" | "audit">(
    initialTab,
  );

  const [recordStatus, setRecordStatus] = useState<TrangThaiBenhAn | "">("");
  const [recordTrang, setRecordTrang] = useState(0);
  const [records, setRecords] =
    useState<TrangPhanHoi<BenhAnChiTietPhanHoi> | null>(null);

  const [loanTrang, setLoanTrang] = useState(0);
  const [loans, setLoans] = useState<TrangPhanHoi<PhieuMuonPhanHoi> | null>(
    null,
  );
  const [loanOpen, setLoanOpen] = useState(false);
  const [selectedBa, setSelectedBa] = useState<BenhAnTraCuuMuonPhanHoi | null>(
    null,
  );
  const [lyDoMuon, setLyDoMuon] = useState("");
  const [hanTraDeNghi, setHanTraDeNghi] = useState("");

  const [emergencies, setEmergencies] = useState<QuyenKhanCapPhanHoi[]>([]);
  const [emgOpen, setEmgOpen] = useState(false);
  const [emgLk, setEmgLk] = useState<HoSoKhanCapTraCuuPhanHoi | null>(null);
  const [emgLyDo, setEmgLyDo] = useState("");
  const [emgPass, setEmgPass] = useState("");

  const [auditTrang, setAuditTrang] = useState(0);
  const [auditData, setAuditData] =
    useState<TrangPhanHoi<NhatKyPhanHoi> | null>(null);

  const [signModal, setSignModal] = useState<{
    ba: BenhAnChiTietPhanHoi;
    action: "SUBMIT" | "LOCK" | "RETURN";
  } | null>(null);
  const [signPass, setSignPass] = useState("");
  const [signReturnReason, setSignReturnReason] = useState("");

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [toast, setToast] = useState<{
    type: "success" | "error";
    message: string;
  } | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      if (tab === "records" && canRecords) {
        setRecords(await emrApi.danhSachBenhAn(recordStatus, recordTrang, 12));
      } else if (tab === "loans" && canLoan) {
        setLoans(await emrApi.danhSachPhieuMuon("", loanTrang, 12));
      } else if (tab === "emergency" && canEmergency) {
        setEmergencies(await emrApi.danhSachKhanCap());
      } else if (tab === "audit" && canAudit) {
        setAuditData(
          await emrApi.nhatKyTruyCapEmr({ trang: auditTrang, kichThuoc: 20 }),
        );
      }
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Không thể tải dữ liệu lưu trữ bệnh án.",
      );
    } finally {
      setLoading(false);
    }
  }, [
    tab,
    canRecords,
    canLoan,
    canEmergency,
    canAudit,
    recordStatus,
    recordTrang,
    loanTrang,
    auditTrang,
  ]);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const searchBenhAn = useCallback(async (q: string) => {
    const res = await emrApi.traCuuBenhAnMuon(q, 0, 10);
    return res.danhSach;
  }, []);

  const searchLuotKham = useCallback(async (q: string) => {
    const res = await emrApi.timHoSoKhanCap(q, 0, 10);
    return res.danhSach;
  }, []);

  const handleSignOrLock = async (e: FormEvent) => {
    e.preventDefault();
    if (!signModal || !signPass.trim()) {
      setToast({
        type: "error",
        message: "Vui lòng nhập mật khẩu xác thực lại chữ ký điện tử.",
      });
      return;
    }
    if (signModal.action === "RETURN" && !signReturnReason.trim()) {
      setToast({
        type: "error",
        message: "Vui lòng nhập ý kiến yêu cầu bổ sung khi trả lại bệnh án.",
      });
      return;
    }
    setSubmitting(true);
    try {
      const phienBan = signModal.ba.phienBanKhoa ?? undefined;
      if (signModal.action === "SUBMIT") {
        await emrApi.trinhKyBenhAn(signModal.ba.id, signPass, phienBan);
        setToast({
          type: "success",
          message: `Đã trình ký bệnh án ${signModal.ba.maBenhAn}.`,
        });
      } else if (signModal.action === "RETURN") {
        await emrApi.duyetKhoaBenhAn(
          signModal.ba.id,
          false,
          signPass,
          signReturnReason.trim(),
          phienBan,
        );
        setToast({
          type: "success",
          message: `Đã trả lại bệnh án ${signModal.ba.maBenhAn} để bác sĩ chỉnh sửa.`,
        });
      } else {
        await emrApi.duyetKhoaBenhAn(
          signModal.ba.id,
          true,
          signPass,
          undefined,
          phienBan,
        );
        setToast({
          type: "success",
          message: `Đã duyệt và khóa bệnh án ${signModal.ba.maBenhAn} theo nguyên tắc V4.`,
        });
      }
      setSignModal(null);
      setSignPass("");
      setSignReturnReason("");
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error
            ? err.message
            : "Thao tác ký/khóa bệnh án thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleCreateLoan = async (e: FormEvent) => {
    e.preventDefault();
    if (!selectedBa || !lyDoMuon.trim()) {
      setToast({
        type: "error",
        message: "Vui lòng chọn bệnh án và nhập lý do mượn.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.taoPhieuMuon(
        selectedBa.benhAnId,
        lyDoMuon.trim(),
        hanTraDeNghi || undefined,
      );
      setLoanOpen(false);
      setSelectedBa(null);
      setLyDoMuon("");
      setHanTraDeNghi("");
      setToast({
        type: "success",
        message: "Đã tạo đề nghị mượn hồ sơ bệnh án.",
      });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Tạo phiếu mượn thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleProcessLoan = async (
    id: string,
    nextState: "DANG_MUON" | "TU_CHOI" | "DA_THU_HOI",
  ) => {
    try {
      const hanTra =
        nextState === "DANG_MUON"
          ? window.prompt(
              "Chọn hạn trả (YYYY-MM-DD):",
              new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 10),
            ) || undefined
          : undefined;
      const lyDoTuChoi =
        nextState === "TU_CHOI"
          ? window.prompt("Nhập lý do từ chối:") || undefined
          : undefined;
      if (nextState === "DANG_MUON" && !hanTra) return;
      if (nextState === "TU_CHOI" && !lyDoTuChoi?.trim()) return;
      await emrApi.xuLyPhieuMuon(id, nextState, hanTra, lyDoTuChoi);
      setToast({
        type: "success",
        message: "Đã cập nhật trạng thái phiếu mượn bệnh án.",
      });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Cập nhật phiếu mượn thất bại.",
      });
    }
  };

  const handleEmergencySubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!emgLk || emgLyDo.trim().length < 10 || !emgPass.trim()) {
      setToast({
        type: "error",
        message:
          "Vui lòng chọn lượt khám, nhập lý do từ 10 ký tự và mật khẩu xác thực.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.moHoSoKhanCap(emgLk.luotKhamId, emgLyDo.trim(), emgPass);
      setEmgOpen(false);
      setEmgLk(null);
      setEmgLyDo("");
      setEmgPass("");
      setToast({
        type: "success",
        message: "Đã mở quyền xem hồ sơ khẩn cấp phạm vi T (hiệu lực 4 giờ).",
      });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Mở hồ sơ khẩn cấp thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handlePostAudit = async (id: string) => {
    try {
      await emrApi.hauKiemKhanCap(id);
      setToast({
        type: "success",
        message: "Đã đánh dấu hậu kiểm lượt mở hồ sơ khẩn cấp.",
      });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Hậu kiểm thất bại.",
      });
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Lưu trữ Bệnh án & Truy cập Khẩn cấp</h1>
          <p>
            Trình ký, duyệt/khóa bệnh án V4 (UC-EMR-29..32), cho mượn hồ sơ
            (UC-EMR-33), mở khẩn cấp phạm vi T 4 giờ (UC-EMR-34) và nhật ký truy
            cập (UC-EMR-35).
          </p>
        </div>
        <div className="inline-actions">
          {tab === "loans" && canLoan && (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setLoanOpen(true)}
            >
              <Plus size={16} /> Đề nghị mượn bệnh án
            </button>
          )}
          {tab === "emergency" && hasPerm("EMR-34") && (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setEmgOpen(true)}
            >
              <ShieldAlert size={16} /> Mở khẩn cấp 4 giờ (Phạm vi T)
            </button>
          )}
        </div>
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="tabs">
        {canRecords && (
          <button
            type="button"
            className={`tab-btn ${tab === "records" ? "active" : ""}`}
            onClick={() => setTab("records")}
          >
            <Archive size={15} /> Bệnh án điện tử
          </button>
        )}
        {canLoan && (
          <button
            type="button"
            className={`tab-btn ${tab === "loans" ? "active" : ""}`}
            onClick={() => setTab("loans")}
          >
            <BookOpenCheck size={15} /> Cho mượn bệnh án
          </button>
        )}
        {canEmergency && (
          <button
            type="button"
            className={`tab-btn ${tab === "emergency" ? "active" : ""}`}
            onClick={() => setTab("emergency")}
          >
            <ShieldAlert size={15} /> Mở khẩn cấp T (4h)
          </button>
        )}
        {canAudit && (
          <button
            type="button"
            className={`tab-btn ${tab === "audit" ? "active" : ""}`}
            onClick={() => setTab("audit")}
          >
            <FileKey2 size={15} /> Nhật ký truy cập EMR
          </button>
        )}
      </div>

      {tab === "records" && canRecords && (
        <div className="card">
          <div className="toolbar">
            <select
              className="form-control toolbar-select"
              value={recordStatus}
              onChange={(e) => {
                setRecordStatus(e.target.value as TrangThaiBenhAn | "");
                setRecordTrang(0);
              }}
            >
              <option value="">Tất cả trạng thái bệnh án</option>
              <option value="NHAP">Nháp</option>
              <option value="CHO_DUYET">Chờ duyệt</option>
              <option value="DA_KHOA">Đã khóa (TT 13/2025)</option>
            </select>
          </div>
          {loading ? (
            <LoadingState />
          ) : error ? (
            <ErrorState message={error} onRetry={() => void loadData()} />
          ) : !records || records.danhSach.length === 0 ? (
            <EmptyState />
          ) : (
            <>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Mã BA / Lượt</th>
                      <th>Người bệnh / Khoa</th>
                      <th>Người lập / Duyệt</th>
                      <th>Phiên bản / Toàn vẹn</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {records.danhSach.map((ba) => (
                      <tr key={ba.id}>
                        <td>
                          <code>{ba.maBenhAn}</code>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            <Link to={`/emr/luot-kham/${ba.luotKhamId}`}>
                              {ba.maLuotKham}
                            </Link>
                          </div>
                        </td>
                        <td>
                          <strong>{ba.hoTenNguoiBenh}</strong>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {ba.tenKhoaPhong}
                          </div>
                        </td>
                        <td>
                          <div>Lập: {ba.tenNguoiLap}</div>
                          {ba.tenNguoiDuyet && (
                            <div className="muted-text">
                              Duyệt: {ba.tenNguoiDuyet}
                            </div>
                          )}
                          {ba.yKienTraLai && (
                            <div
                              className="danger-text"
                              style={{ fontSize: 12 }}
                            >
                              Trả lại: {ba.yKienTraLai}
                            </div>
                          )}
                        </td>
                        <td>
                          <div>
                            {ba.phienBan.length} phiên bản ·{" "}
                            {ba.banBoSung.length} bổ sung
                          </div>
                          {ba.hashNoiDung && (
                            <div
                              className="muted-text"
                              style={{ fontSize: 11 }}
                            >
                              SHA-256:{" "}
                              <code>{ba.hashNoiDung.slice(0, 12)}...</code>
                            </div>
                          )}
                        </td>
                        <td>
                          <StatusBadge
                            label={ba.trangThai}
                            tone={
                              ba.trangThai === "DA_KHOA"
                                ? "success"
                                : ba.trangThai === "CHO_DUYET"
                                  ? "warning"
                                  : "neutral"
                            }
                          />
                        </td>
                        <td>
                          <div className="row-actions">
                            <Link
                              to={`/emr/luot-kham/${ba.luotKhamId}`}
                              className="btn btn-secondary btn-sm"
                            >
                              Xem chi tiết
                            </Link>
                            {hasPerm("EMR-29") && ba.trangThai === "NHAP" && (
                              <button
                                type="button"
                                className="btn btn-primary btn-sm"
                                onClick={() =>
                                  setSignModal({ ba, action: "SUBMIT" })
                                }
                              >
                                Trình ký
                              </button>
                            )}
                            {hasPerm("EMR-30") &&
                              ba.trangThai === "CHO_DUYET" && (
                                <>
                                  <button
                                    type="button"
                                    className="btn btn-primary btn-sm"
                                    disabled={
                                      user?.nhanVienId === ba.nguoiLapId
                                    }
                                    title={
                                      user?.nhanVienId === ba.nguoiLapId
                                        ? "Nguyên tắc V4: người lập không thể tự duyệt khóa"
                                        : undefined
                                    }
                                    onClick={() =>
                                      setSignModal({ ba, action: "LOCK" })
                                    }
                                  >
                                    <Lock size={14} /> Duyệt & Khóa V4
                                  </button>
                                  <button
                                    type="button"
                                    className="btn btn-secondary btn-sm danger-text"
                                    disabled={
                                      user?.nhanVienId === ba.nguoiLapId
                                    }
                                    onClick={() =>
                                      setSignModal({ ba, action: "RETURN" })
                                    }
                                  >
                                    Trả lại sửa
                                  </button>
                                </>
                              )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <PaginationBar
                trang={records.trang}
                tongSoTrang={records.tongSoTrang}
                tongSoPhanTu={records.tongSoPhanTu}
                onPageChange={setRecordTrang}
              />
            </>
          )}
        </div>
      )}

      {tab === "loans" && canLoan && (
        <div className="card">
          {loading ? (
            <LoadingState />
          ) : error ? (
            <ErrorState message={error} onRetry={() => void loadData()} />
          ) : !loans || loans.danhSach.length === 0 ? (
            <EmptyState title="Chưa có phiếu mượn bệnh án" />
          ) : (
            <>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Mã BA / Người bệnh</th>
                      <th>Người mượn & Lý do</th>
                      <th>Hạn trả / Ngày trả</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {loans.danhSach.map((pm) => (
                      <tr key={pm.id}>
                        <td>
                          <code>{pm.maBenhAn}</code>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {pm.hoTenNguoiBenh}
                          </div>
                        </td>
                        <td>
                          <strong>{pm.tenNguoiMuon}</strong>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {pm.lyDoMuon}
                          </div>
                        </td>
                        <td>
                          <div>Hạn: {pm.hanTra || "-"}</div>
                          {pm.ngayTra && (
                            <div
                              className="muted-text"
                              style={{ fontSize: 12 }}
                            >
                              Đã trả: {pm.ngayTra}
                            </div>
                          )}
                          {pm.quaHanTra && (
                            <StatusBadge label="Quá hạn trả" tone="danger" />
                          )}
                          {pm.lyDoTuChoi && (
                            <div
                              className="muted-text"
                              style={{ fontSize: 12 }}
                            >
                              Lý do từ chối: {pm.lyDoTuChoi}
                            </div>
                          )}
                        </td>
                        <td>
                          <StatusBadge
                            label={pm.trangThai}
                            tone={
                              pm.trangThai === "DANG_MUON"
                                ? "info"
                                : pm.trangThai === "DA_THU_HOI"
                                  ? "success"
                                  : pm.trangThai === "CHO_DUYET"
                                    ? "warning"
                                    : "danger"
                            }
                          />
                        </td>
                        <td>
                          <div className="row-actions">
                            {pm.trangThai === "CHO_DUYET" &&
                              user?.nhanVienId !== pm.nguoiMuonId && (
                                <>
                                  <button
                                    type="button"
                                    className="btn btn-primary btn-sm"
                                    onClick={() =>
                                      void handleProcessLoan(pm.id, "DANG_MUON")
                                    }
                                  >
                                    Cho mượn V4
                                  </button>
                                  <button
                                    type="button"
                                    className="btn btn-secondary btn-sm danger-text"
                                    onClick={() =>
                                      void handleProcessLoan(pm.id, "TU_CHOI")
                                    }
                                  >
                                    Từ chối
                                  </button>
                                </>
                              )}
                            {pm.trangThai === "DANG_MUON" && (
                              <>
                                {user?.nhanVienId === pm.nguoiMuonId && (
                                  <button
                                    type="button"
                                    className="btn btn-secondary btn-sm"
                                    onClick={() => {
                                      const hanTraMoi = window.prompt(
                                        "Hạn trả mới (YYYY-MM-DD):",
                                      );
                                      if (!hanTraMoi) return;
                                      const lyDo =
                                        window.prompt("Lý do gia hạn:");
                                      if (!lyDo?.trim()) return;
                                      void emrApi
                                        .deNghiGiaHanPhieuMuon(
                                          pm.id,
                                          hanTraMoi,
                                          lyDo.trim(),
                                        )
                                        .then(loadData);
                                    }}
                                  >
                                    Đề nghị gia hạn
                                  </button>
                                )}
                                {pm.trangThaiGiaHan === "CHO_DUYET" &&
                                  user?.nhanVienId !== pm.nguoiMuonId && (
                                    <>
                                      <button
                                        type="button"
                                        className="btn btn-primary btn-sm"
                                        onClick={() =>
                                          void emrApi
                                            .xuLyGiaHanPhieuMuon(pm.id, true)
                                            .then(loadData)
                                        }
                                      >
                                        Duyệt gia hạn
                                      </button>
                                      <button
                                        type="button"
                                        className="btn btn-secondary btn-sm"
                                        onClick={() => {
                                          const reason = window.prompt(
                                            "Lý do từ chối gia hạn:",
                                          );
                                          if (reason?.trim())
                                            void emrApi
                                              .xuLyGiaHanPhieuMuon(
                                                pm.id,
                                                false,
                                                reason.trim(),
                                              )
                                              .then(loadData);
                                        }}
                                      >
                                        Từ chối gia hạn
                                      </button>
                                    </>
                                  )}
                                <button
                                  type="button"
                                  className="btn btn-secondary btn-sm"
                                  onClick={() =>
                                    void handleProcessLoan(pm.id, "DA_THU_HOI")
                                  }
                                >
                                  Thu hồi
                                </button>
                              </>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <PaginationBar
                trang={loans.trang}
                tongSoTrang={loans.tongSoTrang}
                tongSoPhanTu={loans.tongSoPhanTu}
                onPageChange={setLoanTrang}
              />
            </>
          )}
        </div>
      )}

      {tab === "emergency" && canEmergency && (
        <div className="card">
          {loading ? (
            <LoadingState />
          ) : error ? (
            <ErrorState message={error} onRetry={() => void loadData()} />
          ) : emergencies.length === 0 ? (
            <EmptyState title="Chưa có lượt mở hồ sơ khẩn cấp nào" />
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Lượt khám / Người bệnh</th>
                    <th>Bác sĩ & Lý do</th>
                    <th>Hiệu lực 4 giờ (Phạm vi T)</th>
                    <th>Hậu kiểm</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {emergencies.map((q) => (
                    <tr key={q.id}>
                      <td>
                        <Link to={`/emr/luot-kham/${q.luotKhamId}`}>
                          <code>{q.maLuotKham}</code>
                        </Link>
                        <div>
                          <strong>{q.hoTenNguoiBenh}</strong>
                        </div>
                      </td>
                      <td>
                        <strong>{q.tenBacSi}</strong>
                        <div className="muted-text" style={{ fontSize: 12 }}>
                          {q.lyDo}
                        </div>
                      </td>
                      <td>
                        <StatusBadge
                          label={q.conHieuLuc ? "Đang hiệu lực (T)" : "Hết hạn"}
                          tone={q.conHieuLuc ? "warning" : "neutral"}
                        />
                        <div className="muted-text" style={{ fontSize: 12 }}>
                          Hết hạn:{" "}
                          {new Date(q.thoiGianHetHan).toLocaleString("vi-VN")}
                        </div>
                      </td>
                      <td>
                        <StatusBadge
                          label={q.daHauKiem ? "Đã hậu kiểm" : "Chờ hậu kiểm"}
                          tone={q.daHauKiem ? "success" : "warning"}
                        />
                      </td>
                      <td>
                        {hasPerm("EMR-35") && !q.daHauKiem && (
                          <button
                            type="button"
                            className="btn btn-primary btn-sm"
                            onClick={() => void handlePostAudit(q.id)}
                          >
                            <CheckCircle2 size={14} /> Đánh dấu hậu kiểm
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
      )}

      {tab === "audit" && canAudit && (
        <div className="card">
          {loading ? (
            <LoadingState />
          ) : error ? (
            <ErrorState message={error} onRetry={() => void loadData()} />
          ) : !auditData || auditData.danhSach.length === 0 ? (
            <EmptyState />
          ) : (
            <>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Thời điểm</th>
                      <th>Tài khoản</th>
                      <th>Thao tác & Đối tượng</th>
                      <th>Mã đối tượng</th>
                      <th>Kết quả</th>
                    </tr>
                  </thead>
                  <tbody>
                    {auditData.danhSach.map((nk) => (
                      <tr key={nk.id}>
                        <td>{new Date(nk.thoiDiem).toLocaleString("vi-VN")}</td>
                        <td>
                          <code>{nk.tenDangNhap || "-"}</code>
                        </td>
                        <td>
                          {nk.thaoTac} · {nk.doiTuong}
                        </td>
                        <td>
                          <code>{nk.maDoiTuong || "-"}</code>
                        </td>
                        <td>
                          <StatusBadge
                            label={nk.ketQua}
                            tone={
                              nk.ketQua === "THANH_CONG" ? "success" : "danger"
                            }
                          />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <PaginationBar
                trang={auditData.trang}
                tongSoTrang={auditData.tongSoTrang}
                tongSoPhanTu={auditData.tongSoPhanTu}
                onPageChange={setAuditTrang}
              />
            </>
          )}
        </div>
      )}

      {signModal && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>
                {signModal.action === "SUBMIT"
                  ? "Trình ký bệnh án (UC-EMR-29)"
                  : signModal.action === "RETURN"
                    ? "Trả lại bệnh án yêu cầu bổ sung (UC-EMR-30)"
                    : "Duyệt & Khóa bệnh án V4 (UC-EMR-30)"}
              </h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setSignModal(null)}
              >
                <X size={18} />
              </button>
            </div>
            <form
              onSubmit={(e) => void handleSignOrLock(e)}
              className="modal-body"
            >
              <p>
                Xác thực lại mật khẩu cho bệnh án{" "}
                <strong>{signModal.ba.maBenhAn}</strong>:
              </p>
              {signModal.action === "RETURN" && (
                <div className="form-group">
                  <label className="form-label">
                    Ý kiến yêu cầu sửa / bổ sung{" "}
                    <span className="required">*</span>
                  </label>
                  <textarea
                    className="form-control"
                    rows={2}
                    value={signReturnReason}
                    onChange={(e) => setSignReturnReason(e.target.value)}
                  />
                </div>
              )}
              <div className="form-group">
                <label className="form-label">
                  Mật khẩu xác nhận <span className="required">*</span>
                </label>
                <input
                  type="password"
                  className="form-control"
                  value={signPass}
                  onChange={(e) => setSignPass(e.target.value)}
                />
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setSignModal(null)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className={
                    signModal.action === "RETURN"
                      ? "btn btn-danger"
                      : "btn btn-primary"
                  }
                  disabled={submitting}
                >
                  {signModal.action === "RETURN"
                    ? "Trả lại bệnh án"
                    : "Xác nhận ký số"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {loanOpen && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Đề nghị mượn hồ sơ bệnh án (UC-EMR-33)</h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setLoanOpen(false)}
              >
                <X size={18} />
              </button>
            </div>
            <form
              onSubmit={(e) => void handleCreateLoan(e)}
              className="modal-body"
            >
              <div className="form-grid">
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <SearchableAutocomplete
                    label="Bệnh án cần mượn"
                    required
                    minChars={2}
                    maxResults={10}
                    value={selectedBa}
                    onChange={setSelectedBa}
                    onSearch={searchBenhAn}
                    getKey={(b) => b.benhAnId}
                    getLabel={(b) =>
                      `${b.maBenhAn} - ${b.hoTenNguoiBenh} (${b.maNguoiBenh})`
                    }
                    renderOption={(b) => (
                      <div>
                        <strong>{b.maBenhAn}</strong> · {b.hoTenNguoiBenh} (
                        {b.maNguoiBenh})
                        <div className="muted-text" style={{ fontSize: 12 }}>
                          {b.maLuotKham} · {b.tenKhoaPhong}
                        </div>
                      </div>
                    )}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">Hạn trả đề nghị</label>
                  <input
                    type="date"
                    className="form-control"
                    value={hanTraDeNghi}
                    onChange={(e) => setHanTraDeNghi(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Lý do mượn hồ sơ <span className="required">*</span>
                  </label>
                  <textarea
                    className="form-control"
                    rows={3}
                    value={lyDoMuon}
                    onChange={(e) => setLyDoMuon(e.target.value)}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setLoanOpen(false)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  Gửi đề nghị mượn
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {emgOpen && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Mở hồ sơ khẩn cấp 4 giờ — Phạm vi T (UC-EMR-34)</h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setEmgOpen(false)}
              >
                <X size={18} />
              </button>
            </div>
            <form
              onSubmit={(e) => void handleEmergencySubmit(e)}
              className="modal-body"
            >
              <div className="form-grid">
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <SearchableAutocomplete
                    label="Tìm lượt khám người bệnh (nhập mã lượt / mã NB / họ tên)"
                    required
                    minChars={2}
                    maxResults={10}
                    value={emgLk}
                    onChange={setEmgLk}
                    onSearch={searchLuotKham}
                    getKey={(l) => l.luotKhamId}
                    getLabel={(l) =>
                      `${l.maLuotKham} - ${l.hoTenNguoiBenh} (${l.maNguoiBenh})`
                    }
                    renderOption={(l) => (
                      <div>
                        <strong>{l.hoTenNguoiBenh}</strong> ({l.maNguoiBenh}) ·{" "}
                        <code>{l.maLuotKham}</code>
                        <div className="muted-text" style={{ fontSize: 12 }}>
                          {l.tenKhoaPhong} · {l.trangThai}
                        </div>
                      </div>
                    )}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Lý do mở khẩn cấp (≥ 10 ký tự){" "}
                    <span className="required">*</span>
                  </label>
                  <textarea
                    className="form-control"
                    rows={3}
                    value={emgLyDo}
                    onChange={(e) => setEmgLyDo(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Mật khẩu xác thực lại <span className="required">*</span>
                  </label>
                  <input
                    type="password"
                    className="form-control"
                    value={emgPass}
                    onChange={(e) => setEmgPass(e.target.value)}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setEmgOpen(false)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  Cấp quyền tạm 4 giờ
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmModal
        open={false}
        title=""
        description=""
        onConfirm={() => {}}
        onCancel={() => {}}
      />
    </div>
  );
}
