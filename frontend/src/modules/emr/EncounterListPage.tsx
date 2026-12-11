import { FormEvent, useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Eye, Plus, Search, Stethoscope, UserX, X } from "lucide-react";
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
import { sysApi } from "../sys/sysApi";
import { KhoaPhongTraCuuPhanHoi } from "../sys/sysTypes";
import { emrApi } from "./emrApi";
import {
  BacSiTraCuuPhanHoi,
  LoaiLuotKham,
  LuotKhamTomTatPhanHoi,
  NguoiBenhTomTatPhanHoi,
  TrangThaiLuotKham,
} from "./emrTypes";

/**
 * Người thực hiện:Trần Duy Hiếu
 * Mục đích: Màn hình danh sách lượt khám theo phạm vi R/K/V và mở lượt khám mới cho người bệnh (MH-EMR-01, 02; UC-EMR-01..03)
 */
export function EncounterListPage() {
  const { hasPerm } = useAuth();
  const canViewList = hasPerm("EMR-01");
  const [tuKhoa, setTuKhoa] = useState("");
  const [loai, setLoai] = useState<LoaiLuotKham | "">("");
  const [trangThai, setTrangThai] = useState<TrangThaiLuotKham | "">("");
  const [trang, setTrang] = useState(0);
  const [data, setData] = useState<TrangPhanHoi<LuotKhamTomTatPhanHoi> | null>(
    null,
  );
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [toast, setToast] = useState<{
    type: "success" | "error";
    message: string;
  } | null>(null);

  // Open encounter modal
  const [openModal, setOpenModal] = useState(false);
  const [selectedNb, setSelectedNb] = useState<NguoiBenhTomTatPhanHoi | null>(
    null,
  );
  const [selectedKhoa, setSelectedKhoa] =
    useState<KhoaPhongTraCuuPhanHoi | null>(null);
  const [selectedBacSi, setSelectedBacSi] = useState<BacSiTraCuuPhanHoi | null>(
    null,
  );
  const [loaiMoi, setLoaiMoi] = useState<LoaiLuotKham>("NGOAI_TRU");
  const [lyDoDenKham, setLyDoDenKham] = useState("");
  const [moPhongLoiBhytVneId, setMoPhongLoiBhytVneId] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  // Cancel confirm
  const [cancelTarget, setCancelTarget] =
    useState<LuotKhamTomTatPhanHoi | null>(null);

  const loadList = useCallback(async () => {
    if (!canViewList) {
      setLoading(false);
      return;
    }
    setLoading(true);
    setError("");
    try {
      setData(
        await emrApi.danhSachLuotKham({
          tuKhoa: tuKhoa.trim(),
          loai,
          trangThai,
          trang,
          kichThuoc: 12,
        }),
      );
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Không thể tải danh sách lượt khám.",
      );
    } finally {
      setLoading(false);
    }
  }, [canViewList, tuKhoa, loai, trangThai, trang]);

  useEffect(() => {
    void loadList();
  }, [loadList]);

  const searchNguoiBenh = useCallback(async (q: string) => {
    const res = await emrApi.traCuuNguoiBenh(q, 0, 10);
    return res.danhSach;
  }, []);

  const searchKhoa = useCallback(async (q: string) => {
    const res = await sysApi.traCuuKhoaPhong(q, 0, 10);
    return res.danhSach;
  }, []);

  const searchBacSi = useCallback(
    async (q: string) => {
      const res = await emrApi.traCuuBacSi(q, selectedKhoa?.id, 0, 10);
      return res.danhSach;
    },
    [selectedKhoa?.id],
  );

  const handleOpenSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!selectedNb || !selectedKhoa || !selectedBacSi || !lyDoDenKham.trim()) {
      setToast({
        type: "error",
        message: "Vui lòng chọn đủ người bệnh, khoa, bác sĩ và lý do đến khám.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.moLuotKham({
        nguoiBenhId: selectedNb.id,
        khoaPhongId: selectedKhoa.id,
        bacSiPhuTrachId: selectedBacSi.id,
        loaiLuotKham: loaiMoi,
        lyDoDenKham: lyDoDenKham.trim(),
        moPhongLoiBhytVneId,
      });
      setOpenModal(false);
      setSelectedNb(null);
      setSelectedKhoa(null);
      setSelectedBacSi(null);
      setLyDoDenKham("");
      setMoPhongLoiBhytVneId(false);
      setToast({
        type: "success",
        message: moPhongLoiBhytVneId
          ? "Đã mở lượt khám mới bằng quy trình fallback tiếp đón (BHYT/VNeID mô phỏng gián đoạn)."
          : "Đã mở lượt khám mới thành công.",
      });
      await loadList();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Mở lượt khám thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleTransitionStatus = async (
    lk: LuotKhamTomTatPhanHoi,
    nextState: TrangThaiLuotKham,
    label: string,
  ) => {
    try {
      await emrApi.capNhatTrangThaiLuotKham(
        lk.id,
        nextState,
        undefined,
        lk.phienBan,
      );
      setToast({
        type: "success",
        message: `${label} cho người bệnh ${lk.hoTenNguoiBenh}.`,
      });
      await loadList();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Cập nhật trạng thái thất bại.",
      });
    }
  };

  const handleCancelConfirm = async (reason: string) => {
    if (!cancelTarget) return;
    setSubmitting(true);
    try {
      await emrApi.capNhatTrangThaiLuotKham(
        cancelTarget.id,
        "DA_HUY",
        reason,
        cancelTarget.phienBan,
      );
      setCancelTarget(null);
      setToast({ type: "success", message: "Đã hủy lượt khám." });
      await loadList();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Hủy lượt khám thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const statusTone = (st: TrangThaiLuotKham) => {
    if (st === "HOAN_THANH" || st === "DA_RA_VIEN") return "success";
    if (st === "DANG_KHAM" || st === "DANG_DIEU_TRI" || st === "DA_CHAN_DOAN")
      return "info";
    if (st === "CHO_KHAM" || st === "CHO_CLS" || st === "VANG")
      return "warning";
    return "danger";
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Khám bệnh & Lượt điều trị (EMR)</h1>
          <p>
            Quản lý tiếp đón, khám ngoại trú, điều trị nội trú và hồ sơ bệnh án
            theo phạm vi quyền R / K / V / T
          </p>
        </div>
        {hasPerm("EMR-02") && (
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setOpenModal(true)}
          >
            <Plus size={16} />
            <span>Mở lượt khám mới</span>
          </button>
        )}
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      {!canViewList ? (
        <div className="card">
          <EmptyState
            title="Không có quyền xem danh sách lượt khám (EMR-01)"
            description="Tài khoản của bạn chỉ được cấp quyền thao tác tiếp đón hoặc chức năng chuyên biệt."
          />
        </div>
      ) : (
        <div className="card">
          <div className="toolbar">
            <div className="input-icon-wrap toolbar-search">
              <Search size={16} className="input-icon" />
              <input
                type="text"
                className="form-control input-with-icon"
                placeholder="Tìm mã lượt khám, mã người bệnh, họ tên..."
                value={tuKhoa}
                onChange={(e) => {
                  setTuKhoa(e.target.value);
                  setTrang(0);
                }}
              />
            </div>
            <select
              className="form-control toolbar-select"
              value={loai}
              onChange={(e) => {
                setLoai(e.target.value as LoaiLuotKham | "");
                setTrang(0);
              }}
            >
              <option value="">Tất cả loại lượt</option>
              <option value="NGOAI_TRU">Ngoại trú</option>
              <option value="NOI_TRU">Nội trú</option>
            </select>
            <select
              className="form-control toolbar-select"
              value={trangThai}
              onChange={(e) => {
                setTrangThai(e.target.value as TrangThaiLuotKham | "");
                setTrang(0);
              }}
            >
              <option value="">Tất cả trạng thái</option>
              <option value="CHO_KHAM">Chờ khám</option>
              <option value="DANG_KHAM">Đang khám</option>
              <option value="CHO_CLS">Chờ CLS</option>
              <option value="DA_CHAN_DOAN">Đã chẩn đoán</option>
              <option value="DANG_DIEU_TRI">Đang điều trị nội trú</option>
              <option value="HOAN_THANH">Hoàn thành ngoại trú</option>
              <option value="DA_RA_VIEN">Đã ra viện</option>
              <option value="VANG">Vắng mặt</option>
              <option value="DA_HUY">Đã hủy</option>
            </select>
          </div>

          {loading ? (
            <LoadingState message="Đang tải danh sách lượt khám..." />
          ) : error ? (
            <ErrorState message={error} onRetry={() => void loadList()} />
          ) : !data || data.danhSach.length === 0 ? (
            <EmptyState
              title="Chưa có lượt khám phù hợp"
              description="Hãy kiểm tra bộ lọc hoặc mở lượt khám mới."
            />
          ) : (
            <>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Mã lượt</th>
                      <th>Người bệnh</th>
                      <th>Khoa / Bác sĩ phụ trách</th>
                      <th>Loại / Thời gian vào</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.danhSach.map((lk) => (
                      <tr key={lk.id}>
                        <td>
                          <code>{lk.maLuotKham}</code>
                        </td>
                        <td>
                          <strong>{lk.hoTenNguoiBenh}</strong>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {lk.maNguoiBenh} · NS: {lk.ngaySinhNguoiBenh}
                          </div>
                        </td>
                        <td>
                          <div>{lk.tenKhoaPhong}</div>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {lk.tenBacSiPhuTrach}
                          </div>
                        </td>
                        <td>
                          <StatusBadge
                            label={
                              lk.loaiLuotKham === "NOI_TRU"
                                ? "Nội trú"
                                : "Ngoại trú"
                            }
                            tone="neutral"
                          />
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {new Date(lk.thoiGianVao).toLocaleString("vi-VN")}
                          </div>
                        </td>
                        <td>
                          <StatusBadge
                            label={lk.trangThai}
                            tone={statusTone(lk.trangThai)}
                          />
                        </td>
                        <td>
                          <div className="row-actions">
                            <Link
                              to={`/emr/luot-kham/${lk.id}`}
                              className="btn btn-primary btn-sm"
                            >
                              <Eye size={14} />
                              <span>Hồ sơ khám</span>
                            </Link>
                            {hasPerm("EMR-03") &&
                              (lk.trangThai === "CHO_KHAM" ||
                                lk.trangThai === "VANG") && (
                                <button
                                  type="button"
                                  className="btn btn-secondary btn-sm"
                                  onClick={() =>
                                    void handleTransitionStatus(
                                      lk,
                                      "DANG_KHAM",
                                      "Đã gọi vào phòng khám",
                                    )
                                  }
                                >
                                  <Stethoscope size={14} /> Gọi khám
                                </button>
                              )}
                            {hasPerm("EMR-03") &&
                              lk.trangThai === "CHO_KHAM" && (
                                <button
                                  type="button"
                                  className="btn btn-secondary btn-sm"
                                  onClick={() =>
                                    void handleTransitionStatus(
                                      lk,
                                      "VANG",
                                      "Đã đánh dấu vắng",
                                    )
                                  }
                                >
                                  <UserX size={14} /> Vắng
                                </button>
                              )}
                            {hasPerm("EMR-03") &&
                              (lk.trangThai === "CHO_KHAM" ||
                                lk.trangThai === "DANG_KHAM" ||
                                lk.trangThai === "VANG") && (
                                <button
                                  type="button"
                                  className="btn btn-ghost btn-sm danger-text"
                                  onClick={() => setCancelTarget(lk)}
                                >
                                  Hủy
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
                trang={data.trang}
                tongSoTrang={data.tongSoTrang}
                tongSoPhanTu={data.tongSoPhanTu}
                onPageChange={setTrang}
              />
            </>
          )}
        </div>
      )}

      {openModal && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Mở lượt khám mới (UC-EMR-02)</h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setOpenModal(false)}
              >
                <X size={18} />
              </button>
            </div>
            <form
              onSubmit={(e) => void handleOpenSubmit(e)}
              className="modal-body"
            >
              <div className="form-grid">
                <SearchableAutocomplete
                  label="Người bệnh (PAT)"
                  required
                  minChars={2}
                  maxResults={10}
                  value={selectedNb}
                  onChange={setSelectedNb}
                  onSearch={searchNguoiBenh}
                  getKey={(nb) => nb.id}
                  getLabel={(nb) => `${nb.hoTen} (${nb.maNguoiBenh})`}
                  renderOption={(nb) => (
                    <div>
                      <strong>{nb.hoTen}</strong> ({nb.maNguoiBenh}) ·{" "}
                      {nb.soDienThoai}
                      {nb.canhBaoDiUng.length > 0 && (
                        <div className="danger-text" style={{ fontSize: 12 }}>
                          Dị ứng: {nb.canhBaoDiUng.join(", ")}
                        </div>
                      )}
                    </div>
                  )}
                />
                <div className="form-group">
                  <label className="form-label">Loại lượt khám</label>
                  <select
                    className="form-control"
                    value={loaiMoi}
                    onChange={(e) => setLoaiMoi(e.target.value as LoaiLuotKham)}
                  >
                    <option value="NGOAI_TRU">Ngoại trú</option>
                    <option value="NOI_TRU">Nội trú</option>
                  </select>
                </div>
                <SearchableAutocomplete
                  label="Khoa / Phòng tiếp nhận"
                  required
                  value={selectedKhoa}
                  onChange={(k) => {
                    setSelectedKhoa(k);
                    setSelectedBacSi(null);
                  }}
                  onSearch={searchKhoa}
                  getKey={(k) => k.id}
                  getLabel={(k) => k.tenKhoa}
                  renderOption={(k) => (
                    <div>
                      <strong>{k.tenKhoa}</strong> ({k.maKhoa})
                    </div>
                  )}
                />
                <SearchableAutocomplete
                  label="Bác sĩ phụ trách (Kiểm tra CCHN)"
                  required
                  maxResults={10}
                  value={selectedBacSi}
                  onChange={setSelectedBacSi}
                  onSearch={searchBacSi}
                  getKey={(bs) => bs.id}
                  getLabel={(bs) => `${bs.hoTen} (${bs.maNhanVien})`}
                  renderOption={(bs) => (
                    <div>
                      <strong>{bs.hoTen}</strong> ({bs.maNhanVien}) ·{" "}
                      <span
                        className={
                          bs.coGiayPhepHopLe ? "muted-text" : "danger-text"
                        }
                      >
                        {bs.coGiayPhepHopLe ? "CCHN hợp lệ" : "Chưa đủ GPHN"}
                      </span>
                      <div className="muted-text" style={{ fontSize: 12 }}>
                        {bs.tenKhoaPhong || "-"}
                      </div>
                    </div>
                  )}
                />
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Lý do đến khám <span className="required">*</span>
                  </label>
                  <textarea
                    className="form-control"
                    rows={3}
                    value={lyDoDenKham}
                    onChange={(e) => setLyDoDenKham(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={moPhongLoiBhytVneId}
                      onChange={(e) => setMoPhongLoiBhytVneId(e.target.checked)}
                    />
                    <span>
                      Mô phỏng gián đoạn cổng BHXH / VNeID (tiếp nhận fallback
                      thủ công)
                    </span>
                  </label>
                </div>
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setOpenModal(false)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  Mở lượt khám
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmModal
        open={!!cancelTarget}
        title="Hủy lượt khám (UC-EMR-03)"
        description={
          <span>
            Xác nhận hủy lượt khám <strong>{cancelTarget?.maLuotKham}</strong>{" "}
            của <strong>{cancelTarget?.hoTenNguoiBenh}</strong>?
          </span>
        }
        confirmLabel="Xác nhận hủy"
        danger
        requireReason
        reasonLabel="Lý do hủy lượt khám"
        submitting={submitting}
        onConfirm={(r) => void handleCancelConfirm(r)}
        onCancel={() => setCancelTarget(null)}
      />
    </div>
  );
}
