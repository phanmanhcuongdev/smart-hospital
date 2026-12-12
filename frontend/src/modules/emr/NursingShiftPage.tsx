import { FormEvent, useCallback, useEffect, useState } from "react";
import { CheckCircle2, Plus, Repeat, Trash2, X } from "lucide-react";
import { useAuth } from "../../common/auth/AuthContext";
import { SearchableAutocomplete } from "../../common/components/SearchableAutocomplete";
import {
  EmptyState,
  ErrorState,
  LoadingState,
  StatusBadge,
  ToastBanner,
} from "../../common/components/StateViews";
import { sysApi } from "../sys/sysApi";
import { KhoaPhongTraCuuPhanHoi } from "../sys/sysTypes";
import { emrApi } from "./emrApi";
import {
  BienBanGiaoCaPhanHoi,
  CaTruc,
  LuotKhamTomTatPhanHoi,
} from "./emrTypes";

interface DongGiaoCaDraft {
  luotKham: LuotKhamTomTatPhanHoi;
  tinhTrang: string;
  luuY: string;
  canHoiLai: boolean;
}

/**
 * Người thực hiện:Trần Duy Hiếu
 * Mục đích: Màn hình giao ca điều dưỡng theo khoa phòng hỗ trợ nhiều người bệnh trong ca (MH-EMR-17; UC-EMR-26)
 */
export function NursingShiftPage() {
  const { user, hasPerm } = useAuth();
  const [list, setList] = useState<BienBanGiaoCaPhanHoi[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [toast, setToast] = useState<{
    type: "success" | "error";
    message: string;
  } | null>(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [khoa, setKhoa] = useState<KhoaPhongTraCuuPhanHoi | null>(null);
  const [caTruc, setCaTruc] = useState<CaTruc>("CHIEU");
  const [luotKham, setLuotKham] = useState<LuotKhamTomTatPhanHoi | null>(null);
  const [tinhTrang, setTinhTrang] = useState("");
  const [luuY, setLuuY] = useState("");
  const [canHoiLai, setCanHoiLai] = useState(false);
  const [draftRows, setDraftRows] = useState<DongGiaoCaDraft[]>([]);
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      setList(await emrApi.danhSachGiaoCa());
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Không thể tải danh sách biên bản giao ca.",
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  const searchKhoa = useCallback(async (q: string) => {
    const res = await sysApi.traCuuKhoaPhong(q, 0, 10);
    return res.danhSach;
  }, []);

  const targetKhoaId = khoa?.id || user?.khoaPhongId || undefined;

  const searchLuotKham = useCallback(
    async (q: string) => {
      const res = await emrApi.danhSachLuotKham({
        tuKhoa: q,
        khoaId: targetKhoaId,
        trang: 0,
        kichThuoc: 10,
      });
      return res.danhSach;
    },
    [targetKhoaId],
  );

  const handleAddRow = () => {
    if (!luotKham) {
      setToast({
        type: "error",
        message:
          "Vui lòng chọn lượt khám người bệnh trước khi thêm vào biên bản.",
      });
      return;
    }
    if (draftRows.some((r) => r.luotKham.id === luotKham.id)) {
      setToast({
        type: "error",
        message: "Người bệnh này đã có trong danh sách giao ca.",
      });
      return;
    }
    setDraftRows((prev) => [...prev, { luotKham, tinhTrang, luuY, canHoiLai }]);
    setLuotKham(null);
    setTinhTrang("");
    setLuuY("");
    setCanHoiLai(false);
  };

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault();
    const targetKhoaId = khoa?.id || user?.khoaPhongId;
    const rows: DongGiaoCaDraft[] = [...draftRows];
    if (luotKham && !rows.some((r) => r.luotKham.id === luotKham.id)) {
      rows.push({ luotKham, tinhTrang, luuY, canHoiLai });
    }
    if (!targetKhoaId || rows.length === 0) {
      setToast({
        type: "error",
        message:
          "Vui lòng chọn khoa phòng và ít nhất 1 lượt khám người bệnh cần bàn giao.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.lapGiaoCa({
        khoaPhongId: targetKhoaId,
        caTruc,
        guiBanGiao: true,
        danhSachNguoiBenh: rows.map((r) => ({
          luotKhamId: r.luotKham.id,
          tinhTrang: r.tinhTrang.trim() || undefined,
          luuY: r.luuY.trim() || undefined,
          canHoiLai: r.canHoiLai,
        })),
      });
      setModalOpen(false);
      setDraftRows([]);
      setLuotKham(null);
      setTinhTrang("");
      setLuuY("");
      setCanHoiLai(false);
      setToast({
        type: "success",
        message: `Đã lập và gửi biên bản giao ca điều dưỡng (${rows.length} người bệnh).`,
      });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Lập biên bản giao ca thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleReceive = async (id: string) => {
    try {
      await emrApi.nhanGiaoCa(id);
      setToast({ type: "success", message: "Đã xác nhận nhận ca điều dưỡng." });
      await loadData();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Xác nhận nhận ca thất bại.",
      });
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Giao ca Điều dưỡng (UC-EMR-26)</h1>
          <p>
            Lập và xác nhận bàn giao nhiều người bệnh theo ca Sáng / Chiều / Đêm
            tại khoa phòng.
          </p>
        </div>
        {hasPerm("EMR-26") && (
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setModalOpen(true)}
          >
            <Plus size={16} />
            <span>Lập biên bản giao ca</span>
          </button>
        )}
      </div>

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="card">
        {loading ? (
          <LoadingState message="Đang tải danh sách giao ca..." />
        ) : error ? (
          <ErrorState message={error} onRetry={() => void loadData()} />
        ) : list.length === 0 ? (
          <EmptyState
            title="Chưa có biên bản giao ca nào"
            description="Nhấn Lập biên bản giao ca để tạo bàn giao cho ca tiếp theo."
          />
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Ngày / Ca trực</th>
                  <th>Khoa phòng</th>
                  <th>Người giao / Nhận</th>
                  <th>Lưu ý người bệnh</th>
                  <th>Trạng thái</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {list.map((bb) => (
                  <tr key={bb.id}>
                    <td>
                      <strong>{bb.ngay}</strong>
                      <div className="muted-text" style={{ fontSize: 12 }}>
                        Ca {bb.caTruc}
                      </div>
                    </td>
                    <td>{bb.tenKhoaPhong}</td>
                    <td>
                      <div>Giao: {bb.tenNguoiGiao}</div>
                      {bb.tenNguoiNhan && (
                        <div className="muted-text">
                          Nhận: {bb.tenNguoiNhan}
                        </div>
                      )}
                    </td>
                    <td>
                      {bb.danhSachNguoiBenh.length === 0 ? (
                        <span className="muted-text">Không có ghi chú</span>
                      ) : (
                        bb.danhSachNguoiBenh.map((d) => (
                          <div
                            key={d.id}
                            style={{ fontSize: 12, marginBottom: 4 }}
                          >
                            <strong>{d.hoTenNguoiBenh}</strong> ({d.maLuotKham}
                            ): {d.tinhTrang || "-"} · <em>{d.luuY || "-"}</em>
                            {d.canHoiLai && (
                              <StatusBadge
                                label="Cần hỏi lại BS"
                                tone="warning"
                              />
                            )}
                          </div>
                        ))
                      )}
                    </td>
                    <td>
                      <StatusBadge
                        label={bb.trangThai}
                        tone={
                          bb.trangThai === "DA_NHAN"
                            ? "success"
                            : bb.trangThai === "CHO_NHAN"
                              ? "warning"
                              : "neutral"
                        }
                      />
                    </td>
                    <td>
                      {hasPerm("EMR-26") && bb.trangThai === "CHO_NHAN" && (
                        <button
                          type="button"
                          className="btn btn-primary btn-sm"
                          onClick={() => void handleReceive(bb.id)}
                        >
                          <CheckCircle2 size={14} /> Nhận ca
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

      {modalOpen && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card modal-lg">
            <div className="modal-header">
              <h3>
                <Repeat size={17} /> Lập biên bản giao ca điều dưỡng
              </h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setModalOpen(false)}
              >
                <X size={18} />
              </button>
            </div>
            <form onSubmit={(e) => void handleCreate(e)} className="modal-body">
              <div className="form-grid">
                <SearchableAutocomplete
                  label="Khoa / Phòng (mặc định khoa của bạn)"
                  value={khoa}
                  onChange={setKhoa}
                  onSearch={searchKhoa}
                  getKey={(k) => k.id}
                  getLabel={(k) => k.tenKhoa}
                  placeholder={user?.tenKhoaPhong || "Tìm khoa phòng..."}
                  renderOption={(k) => (
                    <div>
                      <strong>{k.tenKhoa}</strong> ({k.maKhoa})
                    </div>
                  )}
                />
                <div className="form-group">
                  <label className="form-label">Ca trực</label>
                  <select
                    className="form-control"
                    value={caTruc}
                    onChange={(e) => setCaTruc(e.target.value as CaTruc)}
                  >
                    <option value="SANG">Ca Sáng</option>
                    <option value="CHIEU">Ca Chiều</option>
                    <option value="DEM">Ca Đêm</option>
                  </select>
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <SearchableAutocomplete
                    label="Lượt khám người bệnh bàn giao"
                    minChars={2}
                    maxResults={10}
                    value={luotKham}
                    onChange={setLuotKham}
                    onSearch={searchLuotKham}
                    getKey={(l) => l.id}
                    getLabel={(l) => `${l.maLuotKham} - ${l.hoTenNguoiBenh}`}
                    renderOption={(l) => (
                      <div>
                        <strong>{l.hoTenNguoiBenh}</strong> ({l.maLuotKham}) ·{" "}
                        {l.tenKhoaPhong}
                      </div>
                    )}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Tình trạng hiện tại</label>
                  <input
                    type="text"
                    className="form-control"
                    value={tinhTrang}
                    onChange={(e) => setTinhTrang(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">
                    Lưu ý theo dõi cho ca sau
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    value={luuY}
                    onChange={(e) => setLuuY(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <div
                    className="row-actions"
                    style={{ justifyContent: "space-between" }}
                  >
                    <label className="inline-check">
                      <input
                        type="checkbox"
                        checked={canHoiLai}
                        onChange={(e) => setCanHoiLai(e.target.checked)}
                      />
                      <span>Cần bác sĩ trực đánh giá / hỏi lại ngay</span>
                    </label>
                    <button
                      type="button"
                      className="btn btn-secondary btn-sm"
                      onClick={handleAddRow}
                    >
                      <Plus size={14} /> Thêm người bệnh vào biên bản (
                      {draftRows.length})
                    </button>
                  </div>
                </div>
                {draftRows.length > 0 && (
                  <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                    <div className="role-list">
                      {draftRows.map((r, idx) => (
                        <div key={r.luotKham.id} className="role-item">
                          <div>
                            <strong>{r.luotKham.hoTenNguoiBenh}</strong> (
                            {r.luotKham.maLuotKham}) · {r.tinhTrang || "-"} ·{" "}
                            <em>{r.luuY || "-"}</em>
                          </div>
                          <button
                            type="button"
                            className="icon-btn text-danger"
                            onClick={() =>
                              setDraftRows((prev) =>
                                prev.filter((_, i) => i !== idx),
                              )
                            }
                            aria-label="Xóa dòng"
                          >
                            <Trash2 size={14} />
                          </button>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setModalOpen(false)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  Gửi biên bản giao ca
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
