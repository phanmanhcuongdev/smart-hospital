import { FormEvent, useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import {
  Activity,
  AlertTriangle,
  ArrowLeft,
  BedDouble,
  CheckCircle2,
  ClipboardPlus,
  FileCheck2,
  FlaskConical,
  History,
  Lock,
  Pill,
  Plus,
  Sparkles,
  Stethoscope,
  Trash2,
  Users,
  X,
} from "lucide-react";
import { useAuth } from "../../common/auth/AuthContext";
import { ConfirmModal } from "../../common/components/ConfirmModal";
import { SearchableAutocomplete } from "../../common/components/SearchableAutocomplete";
import {
  ErrorState,
  LoadingState,
  StatusBadge,
  ToastBanner,
} from "../../common/components/StateViews";
import { sysApi } from "../sys/sysApi";
import {
  DanhMucDungChungPhanHoi,
  KhoaPhongTraCuuPhanHoi,
} from "../sys/sysTypes";
import { emrApi } from "./emrApi";
import {
  CapChamSoc,
  DichVuPhanHoi,
  Icd10PhanHoi,
  LoaiChanDoan,
  LoaiChiDinh,
  LoaiYLenh,
  LuotKhamHoSoChiTietPhanHoi,
  LuotKhamTomTatPhanHoi,
  ThuocTraCuuPhanHoi,
} from "./emrTypes";

interface DongThuocDraft {
  thuoc: ThuocTraCuuPhanHoi;
  lieuMoiLan: string;
  soLanMoiNgay: number;
  soNgay: number;
  cachDung: string;
  soLuong: number;
  lyDoGiuDiUng: string;
}

/**
 * Người thực hiện:Trần Duy Hiếu
 * Mục đích: Màn hình hồ sơ khám & điều trị hợp nhất theo tab (Sinh hiệu, Bệnh sử, Lịch sử, ICD-10 & AI, CLS, Đơn thuốc, Nội trú/Y lệnh/Hội chẩn, Bệnh án V4 & Ra viện/Chuyển tuyến)
 */
export function EncounterDetailPage() {
  const { id } = useParams<{ id: string }>();
  const { user, hasPerm } = useAuth();

  const [data, setData] = useState<LuotKhamHoSoChiTietPhanHoi | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [tab, setTab] = useState<
    "exam" | "cls" | "rx" | "inpatient" | "record"
  >("exam");
  const [toast, setToast] = useState<{
    type: "success" | "error";
    message: string;
  } | null>(null);
  const [submitting, setSubmitting] = useState(false);

  // Vitals form (UC-EMR-04, 05)
  const [mach, setMach] = useState("");
  const [nhietDo, setNhietDo] = useState("");
  const [hatt, setHatt] = useState("");
  const [hattr, setHattr] = useState("");
  const [nhipTho, setNhipTho] = useState("");
  const [spO2, setSpO2] = useState("");
  const [canNang, setCanNang] = useState("");
  const [chieuCao, setChieuCao] = useState("");
  const [nguonSinhHieu, setNguonSinhHieu] = useState<"NHAP_TAY" | "THIET_BI">(
    "NHAP_TAY",
  );
  const [thayTheShId, setThayTheShId] = useState("");
  const [lyDoNhapLaiSh, setLyDoNhapLaiSh] = useState("");

  // Exam & Anamnesis (UC-EMR-06) + History (UC-EMR-09)
  const [lyDoVaoVien, setLyDoVaoVien] = useState("");
  const [benhSu, setBenhSu] = useState("");
  const [tienSuBanThan, setTienSuBanThan] = useState("");
  const [tienSuGiaDinh, setTienSuGiaDinh] = useState("");
  const [khamToanThan, setKhamToanThan] = useState("");
  const [khamBoPhan, setKhamBoPhan] = useState("");
  const [tomTatLamSang, setTomTatLamSang] = useState("");
  const [extraHistory, setExtraHistory] = useState<
    LuotKhamTomTatPhanHoi[] | null
  >(null);

  // Diagnosis & AI ICD-10 (UC-EMR-07, 08, 36)
  const [selectedIcd, setSelectedIcd] = useState<Icd10PhanHoi | null>(null);
  const [loaiChanDoan, setLoaiChanDoan] = useState<LoaiChanDoan>("CHINH");
  const [ghiChuCd, setGhiChuCd] = useState("");

  // CLS Order (UC-EMR-10)
  const [selectedDv, setSelectedDv] = useState<DichVuPhanHoi | null>(null);
  const [selectedKhoaCls, setSelectedKhoaCls] =
    useState<KhoaPhongTraCuuPhanHoi | null>(null);
  const [loaiCls, setLoaiCls] = useState<LoaiChiDinh>("XET_NGHIEM");
  const [moPhongLoiCls, setMoPhongLoiCls] = useState(false);

  // Prescription (UC-EMR-16, 17, 18)
  const [selectedThuoc, setSelectedThuoc] = useState<ThuocTraCuuPhanHoi | null>(
    null,
  );
  const [lieuMoiLan, setLieuMoiLan] = useState("1 viên");
  const [soLanMoiNgay, setSoLanMoiNgay] = useState("2");
  const [soNgay, setSoNgay] = useState("5");
  const [cachDung, setCachDung] = useState("Uống sau ăn");
  const [soLuongThuoc, setSoLuongThuoc] = useState("10");
  const [lyDoDiUng, setLyDoDiUng] = useState("");
  const [rxDraftRows, setRxDraftRows] = useState<DongThuocDraft[]>([]);

  // Inpatient Order (UC-EMR-21), Consultation (UC-EMR-22), Care Note (UC-EMR-24)
  const [loaiYLenh, setLoaiYLenh] = useState<LoaiYLenh>("THUOC");
  const [thuocYLenh, setThuocYLenh] = useState<ThuocTraCuuPhanHoi | null>(null);
  const [noiDungYLenh, setNoiDungYLenh] = useState("");
  const [tanSuatYLenh, setTanSuatYLenh] = useState("2 lần/ngày");
  const [dienBienYLenh, setDienBienYLenh] = useState("");
  const [soLanDuKien, setSoLanDuKien] = useState("3");
  const [khoangCachGio, setKhoangCachGio] = useState("6");
  const [kyNgayYLenh, setKyNgayYLenh] = useState(true);

  const [lyDoHoiChan, setLyDoHoiChan] = useState("");
  const [thanhPhanHc, setThanhPhanHc] = useState("");
  const [ketLuanHc, setKetLuanHc] = useState("");
  const [huongXuTriHc, setHuongXuTriHc] = useState("");
  const [kyHoiChanNgay, setKyHoiChanNgay] = useState(false);

  const [capChamSoc, setCapChamSoc] = useState<CapChamSoc>("CAP_2");
  const [nhanDinhCs, setNhanDinhCs] = useState("");
  const [canThiepCs, setCanThiepCs] = useState("");
  const [danhGiaCs, setDanhGiaCs] = useState("");

  // Discharge Paper (UC-EMR-27) & Referral (UC-EMR-28)
  const [ngayRaVien, setNgayRaVien] = useState(() =>
    new Date().toISOString().slice(0, 10),
  );
  const [chanDoanRaVien, setChanDoanRaVien] = useState("");
  const [tomTatBenhAnRv, setTomTatBenhAnRv] = useState("");
  const [phuongPhapDieuTriRv, setPhuongPhapDieuTriRv] = useState("");
  const [loiDanRv, setLoiDanRv] = useState("");
  const [kyGiayRaVienNgay, setKyGiayRaVienNgay] = useState(false);
  const [matKhauRv, setMatKhauRv] = useState("");

  const [coSoChuyenDen, setCoSoChuyenDen] =
    useState<DanhMucDungChungPhanHoi | null>(null);
  const [noiChuyenDenText, setNoiChuyenDenText] = useState("");
  const [lyDoChuyen, setLyDoChuyen] = useState("");
  const [tinhTrangKhiChuyen, setTinhTrangKhiChuyen] = useState("");
  const [phuongTienChuyen, setPhuongTienChuyen] = useState("Xe cấp cứu");
  const [trinhDuyetCtNgay, setTrinhDuyetCtNgay] = useState(true);

  // Modals: Close outpatient, Admission, Reauth Sign/Issue/Return, Supplement, Reject/Skip
  const [closeOpen, setCloseOpen] = useState(false);
  const [ketLuanClose, setKetLuanClose] = useState("");
  const [henTaiKham, setHenTaiKham] = useState("");
  const [admitOpen, setAdmitOpen] = useState(false);
  const [khoaNoiTru, setKhoaNoiTru] = useState<KhoaPhongTraCuuPhanHoi | null>(
    null,
  );
  const [mucDoNhapVien, setMucDoNhapVien] = useState<
    "THUONG" | "UU_TIEN" | "CAP_CUU"
  >("UU_TIEN");
  const [chanDoanNhapVien, setChanDoanNhapVien] = useState("");

  const [reauthModal, setReauthModal] = useState<{
    mode: "ISSUE_RX" | "SUBMIT_BA" | "LOCK_BA" | "RETURN_BA";
    targetId: string;
    phienBan?: number | null;
  } | null>(null);
  const [reauthPass, setReauthPass] = useState("");
  const [returnReasonBa, setReturnReasonBa] = useState("");
  const [moPhongLoiRx, setMoPhongLoiRx] = useState(false);
  const [dungFallbackRx, setDungFallbackRx] = useState(false);

  const [suppOpen, setSuppOpen] = useState(false);
  const [suppContent, setSuppContent] = useState("");
  const [suppReason, setSuppReason] = useState("");

  const [reasonModal, setReasonModal] = useState<{
    type: "CLS" | "RX" | "SKIP_YLENH" | "REJECT_SUPP";
    id: string;
    label: string;
  } | null>(null);

  const loadDetail = useCallback(async () => {
    if (!id) return;
    setLoading(true);
    setError("");
    try {
      const res = await emrApi.chiTietLuotKham(id);
      setData(res);
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Không thể tải hồ sơ lượt khám.",
      );
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    void loadDetail();
  }, [loadDetail]);

  const searchIcd = useCallback(
    async (q: string) => (await emrApi.traCuuIcd10(q, 0, 15)).danhSach,
    [],
  );
  const searchDv = useCallback(
    async (q: string) => (await emrApi.traCuuDichVu(q, 0, 10)).danhSach,
    [],
  );
  const searchThuoc = useCallback(
    async (q: string) => (await emrApi.traCuuThuoc(q, 0, 10)).danhSach,
    [],
  );
  const searchKhoa = useCallback(
    async (q: string) => (await sysApi.traCuuKhoaPhong(q, 0, 10)).danhSach,
    [],
  );
  const searchCoSoKcb = useCallback(
    async (q: string) =>
      (
        await sysApi.timDanhMuc({
          loaiDanhMuc: "CO_SO_KCB",
          tuKhoa: q,
          chiDangDung: true,
          trang: 0,
          kichThuoc: 10,
        })
      ).danhSach,
    [],
  );

  const handleSaveVitals = async (e: FormEvent) => {
    e.preventDefault();
    if (!id) return;
    if (thayTheShId && !lyDoNhapLaiSh.trim()) {
      setToast({
        type: "error",
        message: "Vui lòng nhập lý do khi thay thế bản ghi sinh hiệu cũ.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.ghiSinhHieu(id, {
        mach: mach ? Number(mach) : undefined,
        nhietDo: nhietDo ? Number(nhietDo) : undefined,
        huyetApTamThu: hatt ? Number(hatt) : undefined,
        huyetApTamTruong: hattr ? Number(hattr) : undefined,
        nhipTho: nhipTho ? Number(nhipTho) : undefined,
        spO2: spO2 ? Number(spO2) : undefined,
        canNang: canNang ? Number(canNang) : undefined,
        chieuCao: chieuCao ? Number(chieuCao) : undefined,
        nguon: nguonSinhHieu,
        thayTheSinhHieuId: thayTheShId || undefined,
        lyDoNhapLai: thayTheShId ? lyDoNhapLaiSh.trim() : undefined,
      });
      setMach("");
      setNhietDo("");
      setHatt("");
      setHattr("");
      setNhipTho("");
      setSpO2("");
      setCanNang("");
      setChieuCao("");
      setThayTheShId("");
      setLyDoNhapLaiSh("");
      setToast({ type: "success", message: "Đã ghi nhận sinh hiệu." });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Ghi sinh hiệu thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleSaveExam = async (e: FormEvent) => {
    e.preventDefault();
    if (!id || !benhSu.trim()) {
      setToast({ type: "error", message: "Vui lòng nhập nội dung bệnh sử." });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.luuBenhSu(id, {
        lyDoVaoVien: lyDoVaoVien.trim() || undefined,
        benhSu: benhSu.trim(),
        tienSuBanThan: tienSuBanThan.trim() || undefined,
        tienSuGiaDinh: tienSuGiaDinh.trim() || undefined,
        khamToanThan: khamToanThan.trim() || undefined,
        khamBoPhan: khamBoPhan.trim() || undefined,
        tomTatLamSang: tomTatLamSang.trim() || undefined,
      });
      setToast({
        type: "success",
        message: "Đã lưu phiên bản bệnh sử & khám bệnh mới.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Lưu bệnh sử thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleLoadFullHistory = async () => {
    if (!data?.nguoiBenh.id) return;
    try {
      const list = await emrApi.lichSuKhamNguoiBenh(data.nguoiBenh.id);
      setExtraHistory(list);
      setToast({
        type: "success",
        message: `Đã tải ${list.length} lượt khám lịch sử theo phạm vi quyền.`,
      });
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Không thể tải lịch sử khám.",
      });
    }
  };

  const handleAiSuggestIcd = async () => {
    if (!id) return;
    const text =
      benhSu.trim() ||
      tomTatLamSang.trim() ||
      data?.luotKham.lyDoDenKham ||
      "Sốt cao, ho, khó thở";
    setSubmitting(true);
    try {
      const res = await emrApi.goiYIcd(id, text);
      if (res.length === 0) {
        setToast({
          type: "error",
          message:
            "Chưa có mã ICD-10 nào đạt ngưỡng tin cậy tối thiểu cho bệnh sử này.",
        });
      } else {
        setToast({
          type: "success",
          message: `Đã tạo ${res.length} gợi ý ICD-10 tất định từ bệnh sử.`,
        });
      }
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Gợi ý ICD-10 thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handlePickAiIcd = async (gyId: string) => {
    setSubmitting(true);
    try {
      await emrApi.chonGoiYIcd(gyId);
      setToast({
        type: "success",
        message: "Đã thêm mã ICD-10 gợi ý vào danh sách chẩn đoán sơ bộ.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Chọn gợi ý thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleAddDiagnosis = async (e: FormEvent) => {
    e.preventDefault();
    if (!id || !selectedIcd) {
      setToast({ type: "error", message: "Vui lòng chọn mã ICD-10." });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.ghiChanDoan(id, {
        icd10Id: selectedIcd.id,
        loaiChanDoan,
        ghiChu: ghiChuCd.trim() || undefined,
      });
      setSelectedIcd(null);
      setGhiChuCd("");
      setToast({ type: "success", message: "Đã ghi chẩn đoán sơ bộ." });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Ghi chẩn đoán thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleOrderCls = async (e: FormEvent) => {
    e.preventDefault();
    if (!id || !selectedDv || !selectedKhoaCls) {
      setToast({
        type: "error",
        message: "Vui lòng chọn dịch vụ và khoa thực hiện CLS.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.taoChiDinhCls(id, {
        dichVuId: selectedDv.id,
        khoaThucHienId: selectedKhoaCls.id,
        loaiChiDinh: loaiCls,
        guiNgay: true,
        moPhongLoiKetNoi: moPhongLoiCls,
      });
      setSelectedDv(null);
      setSelectedKhoaCls(null);
      setMoPhongLoiCls(false);
      setToast({
        type: "success",
        message: moPhongLoiCls
          ? "Đã tạo chỉ định CLS ở trạng thái lỗi kết nối LIS/PACS (cần fallback nhập tay)."
          : "Đã tạo và gửi chỉ định cận lâm sàng.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Tạo chỉ định CLS thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleClsFallback = async (chiDinhId: string) => {
    try {
      await emrApi.chuyenFallbackChiDinh(chiDinhId);
      setToast({
        type: "success",
        message: "Đã chuyển chỉ định CLS sang nhập tay fallback.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Kích hoạt fallback thất bại.",
      });
    }
  };

  const handleAddRxRow = () => {
    if (!selectedThuoc) {
      setToast({
        type: "error",
        message: "Vui lòng chọn thuốc trước khi thêm dòng.",
      });
      return;
    }
    setRxDraftRows((prev) => [
      ...prev,
      {
        thuoc: selectedThuoc,
        lieuMoiLan,
        soLanMoiNgay: Number(soLanMoiNgay) || 1,
        soNgay: Number(soNgay) || 1,
        cachDung,
        soLuong: Number(soLuongThuoc) || 1,
        lyDoGiuDiUng: lyDoDiUng.trim(),
      },
    ]);
    setSelectedThuoc(null);
    setLyDoDiUng("");
  };

  const handleCreateRx = async (e: FormEvent) => {
    e.preventDefault();
    if (!id) return;
    const items =
      rxDraftRows.length > 0
        ? rxDraftRows.map((r) => ({
            thuocId: r.thuoc.id,
            lieuMoiLan: r.lieuMoiLan,
            soLanMoiNgay: r.soLanMoiNgay,
            soNgay: r.soNgay,
            cachDung: r.cachDung,
            soLuong: r.soLuong,
            lyDoGiuDiUng: r.lyDoGiuDiUng || undefined,
          }))
        : selectedThuoc
          ? [
              {
                thuocId: selectedThuoc.id,
                lieuMoiLan,
                soLanMoiNgay: Number(soLanMoiNgay) || 1,
                soNgay: Number(soNgay) || 1,
                cachDung,
                soLuong: Number(soLuongThuoc) || 1,
                lyDoGiuDiUng: lyDoDiUng.trim() || undefined,
              },
            ]
          : [];
    if (items.length === 0) {
      setToast({
        type: "error",
        message: "Vui lòng chọn ít nhất 1 thuốc kê đơn.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.lapDonThuoc(id, items);
      setRxDraftRows([]);
      setSelectedThuoc(null);
      setLyDoDiUng("");
      setToast({
        type: "success",
        message: `Đã tạo đơn thuốc ngoại trú nháp (${items.length} thuốc).`,
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Lập đơn thuốc thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleCreateYLenh = async (e: FormEvent) => {
    e.preventDefault();
    if (!id || !noiDungYLenh.trim()) {
      setToast({ type: "error", message: "Vui lòng nhập nội dung y lệnh." });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.raYLenh(id, {
        loaiYLenh,
        thuocId: loaiYLenh === "THUOC" ? thuocYLenh?.id : undefined,
        noiDung: noiDungYLenh.trim(),
        tanSuat: tanSuatYLenh.trim(),
        dienBien: dienBienYLenh.trim() || undefined,
        soLanDuKien: Number(soLanDuKien) || 1,
        khoangCachGio: Number(khoangCachGio) || 6,
        kyNgay: kyNgayYLenh,
      });
      setThuocYLenh(null);
      setNoiDungYLenh("");
      setDienBienYLenh("");
      setToast({
        type: "success",
        message: "Đã ra y lệnh và sinh lịch thực hiện theo giờ.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Ra y lệnh thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleCreateHoiChan = async (e: FormEvent) => {
    e.preventDefault();
    if (!id || !lyDoHoiChan.trim()) {
      setToast({ type: "error", message: "Vui lòng nhập lý do hội chẩn." });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.taoHoiChan(id, {
        lyDoHoiChan: lyDoHoiChan.trim(),
        thanhPhan: thanhPhanHc.trim() || undefined,
        ketLuan: ketLuanHc.trim() || undefined,
        huongXuTri: huongXuTriHc.trim() || undefined,
        kyKetLuan: kyHoiChanNgay,
      });
      setLyDoHoiChan("");
      setThanhPhanHc("");
      setKetLuanHc("");
      setHuongXuTriHc("");
      setKyHoiChanNgay(false);
      setToast({
        type: "success",
        message: kyHoiChanNgay
          ? "Đã lập và ký biên bản hội chẩn."
          : "Đã đề nghị hội chẩn.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Tạo hội chẩn thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleCreateCareNote = async (e: FormEvent) => {
    e.preventDefault();
    if (!id || !nhanDinhCs.trim() || !canThiepCs.trim() || !danhGiaCs.trim()) {
      setToast({
        type: "error",
        message: "Vui lòng nhập đủ nhận định, can thiệp và đánh giá.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.ghiPhieuChamSoc(id, {
        capChamSoc,
        nhanDinh: nhanDinhCs.trim(),
        canThiep: canThiepCs.trim(),
        danhGia: danhGiaCs.trim(),
      });
      setNhanDinhCs("");
      setCanThiepCs("");
      setDanhGiaCs("");
      setToast({
        type: "success",
        message: "Đã ghi phiếu chăm sóc điều dưỡng.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Ghi phiếu chăm sóc thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleSaveDischargePaper = async (e: FormEvent) => {
    e.preventDefault();
    if (
      !id ||
      !chanDoanRaVien.trim() ||
      !tomTatBenhAnRv.trim() ||
      !phuongPhapDieuTriRv.trim()
    ) {
      setToast({
        type: "error",
        message:
          "Vui lòng nhập chẩn đoán, tóm tắt bệnh án và phương pháp điều trị ra viện.",
      });
      return;
    }
    if (kyGiayRaVienNgay && !matKhauRv.trim()) {
      setToast({
        type: "error",
        message:
          "Vui lòng nhập mật khẩu xác nhận khi ký phát hành giấy ra viện.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.lapGiayRaVien(id, {
        ngayRaVien: ngayRaVien || undefined,
        chanDoanRaVien: chanDoanRaVien.trim(),
        tomTatBenhAn: tomTatBenhAnRv.trim(),
        phuongPhapDieuTri: phuongPhapDieuTriRv.trim(),
        loiDan: loiDanRv.trim() || undefined,
        kyPhatHanh: kyGiayRaVienNgay,
        matKhauXacNhan: kyGiayRaVienNgay ? matKhauRv : undefined,
      });
      setMatKhauRv("");
      setToast({
        type: "success",
        message: kyGiayRaVienNgay
          ? "Đã ký phát hành Giấy ra viện."
          : "Đã lưu Giấy ra viện nháp.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Lưu giấy ra viện thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleSaveReferral = async (e: FormEvent) => {
    e.preventDefault();
    const targetHospital = coSoChuyenDen
      ? `${coSoChuyenDen.ma} - ${coSoChuyenDen.ten}`
      : noiChuyenDenText.trim();
    if (!id || !targetHospital || !lyDoChuyen.trim()) {
      setToast({
        type: "error",
        message:
          "Vui lòng chọn/nhập cơ sở KCB chuyển đến và lý do chuyển tuyến.",
      });
      return;
    }
    setSubmitting(true);
    try {
      await emrApi.lapGiayChuyenTuyen(id, {
        noiChuyenDen: targetHospital,
        lyDoChuyen: lyDoChuyen.trim(),
        tinhTrangKhiChuyen: tinhTrangKhiChuyen.trim() || undefined,
        phuongTien: phuongTienChuyen.trim() || undefined,
        trinhDuyetNgay: trinhDuyetCtNgay,
      });
      setCoSoChuyenDen(null);
      setNoiChuyenDenText("");
      setLyDoChuyen("");
      setTinhTrangKhiChuyen("");
      setToast({ type: "success", message: "Đã tạo giấy chuyển tuyến." });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error
            ? err.message
            : "Tạo giấy chuyển tuyến thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleApproveReferral = async (ctId: string, pheDuyet: boolean) => {
    try {
      await emrApi.duyetGiayChuyenTuyen(ctId, pheDuyet);
      setToast({
        type: "success",
        message: pheDuyet
          ? "Đã phê duyệt V4 giấy chuyển tuyến."
          : "Đã hủy giấy chuyển tuyến.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error
            ? err.message
            : "Xử lý giấy chuyển tuyến thất bại.",
      });
    }
  };

  const handleReauthSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!reauthModal || !reauthPass.trim()) return;
    if (reauthModal.mode === "RETURN_BA" && !returnReasonBa.trim()) {
      setToast({
        type: "error",
        message: "Vui lòng nhập ý kiến yêu cầu chỉnh sửa.",
      });
      return;
    }
    setSubmitting(true);
    try {
      if (reauthModal.mode === "ISSUE_RX") {
        await emrApi.phatHanhDonThuoc(reauthModal.targetId, reauthPass, {
          moPhongLoiLienThong: moPhongLoiRx,
          dungFallbackThuCong: dungFallbackRx,
        });
        setToast({
          type: "success",
          message:
            moPhongLoiRx && !dungFallbackRx
              ? "Ký thành công nhưng liên thông Đơn thuốc QG bị lỗi (THAT_BAI). Hãy phát hành lại với Fallback thủ công."
              : "Đã ký phát hành đơn thuốc.",
        });
      } else if (reauthModal.mode === "SUBMIT_BA") {
        await emrApi.trinhKyBenhAn(
          reauthModal.targetId,
          reauthPass,
          reauthModal.phienBan ?? undefined,
        );
        setToast({ type: "success", message: "Đã trình ký bệnh án." });
      } else if (reauthModal.mode === "RETURN_BA") {
        await emrApi.duyetKhoaBenhAn(
          reauthModal.targetId,
          false,
          reauthPass,
          returnReasonBa.trim(),
          reauthModal.phienBan ?? undefined,
        );
        setToast({
          type: "success",
          message: "Đã trả lại bệnh án về trạng thái Nháp.",
        });
      } else {
        await emrApi.duyetKhoaBenhAn(
          reauthModal.targetId,
          true,
          reauthPass,
          undefined,
          reauthModal.phienBan ?? undefined,
        );
        setToast({ type: "success", message: "Đã duyệt và khóa bệnh án." });
      }
      setReauthModal(null);
      setReauthPass("");
      setReturnReasonBa("");
      setMoPhongLoiRx(false);
      setDungFallbackRx(false);
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Xác thực chữ ký thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleConfirmReasonAction = async (reason: string) => {
    if (!reasonModal) return;
    setSubmitting(true);
    try {
      if (reasonModal.type === "CLS") {
        await emrApi.huyChiDinhCls(reasonModal.id, reason);
      } else if (reasonModal.type === "RX") {
        await emrApi.huyDonThuoc(reasonModal.id, reason);
      } else if (reasonModal.type === "SKIP_YLENH") {
        await emrApi.xacNhanYLenh(reasonModal.id, false, reason);
      } else {
        await emrApi.xacNhanBanBoSung(reasonModal.id, false, reason);
      }
      setReasonModal(null);
      setToast({ type: "success", message: "Đã cập nhật thành công." });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message: err instanceof Error ? err.message : "Thao tác thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleCloseEncounter = async (e: FormEvent) => {
    e.preventDefault();
    if (!id || !ketLuanClose.trim()) return;
    setSubmitting(true);
    try {
      await emrApi.ketThucLuotKham(id, {
        ketLuan: ketLuanClose.trim(),
        henTaiKham: henTaiKham || undefined,
      });
      setCloseOpen(false);
      setHenTaiKham("");
      setToast({
        type: "success",
        message: "Đã kết thúc lượt khám ngoại trú.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Kết thúc lượt khám thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleAdmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!id || !khoaNoiTru || !chanDoanNhapVien.trim()) return;
    setSubmitting(true);
    try {
      await emrApi.chiDinhNhapVien(id, {
        khoaNoiTruId: khoaNoiTru.id,
        mucDo: mucDoNhapVien,
        chanDoanSoBo: chanDoanNhapVien.trim(),
      });
      setAdmitOpen(false);
      setToast({
        type: "success",
        message: "Đã tạo yêu cầu nhập viện (Chờ tiếp nhận ADM tối thiểu).",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Chỉ định nhập viện thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleReceiveAdmission = async (ycId: string) => {
    try {
      await emrApi.tiepNhanNhapVien(ycId);
      setToast({
        type: "success",
        message: "Đã tiếp nhận vào điều trị nội trú (NOI-ADM-EMR-01).",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Tiếp nhận nội trú thất bại.",
      });
    }
  };

  const handleAddSupplement = async (e: FormEvent) => {
    e.preventDefault();
    if (!data?.benhAn || !suppContent.trim() || !suppReason.trim()) return;
    setSubmitting(true);
    try {
      await emrApi.lapBanBoSung(
        data.benhAn.id,
        suppContent.trim(),
        suppReason.trim(),
      );
      setSuppOpen(false);
      setSuppContent("");
      setSuppReason("");
      setToast({
        type: "success",
        message: "Đã lập bản bổ sung bệnh án chờ xác nhận V4.",
      });
      await loadDetail();
    } catch (err) {
      setToast({
        type: "error",
        message:
          err instanceof Error ? err.message : "Lập bản bổ sung thất bại.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  if (loading)
    return <LoadingState message="Đang tải hồ sơ bệnh án lượt khám..." />;
  if (error || !data)
    return (
      <ErrorState
        message={error || "Không tìm thấy lượt khám."}
        onRetry={() => void loadDetail()}
      />
    );

  const { luotKham: lk, nguoiBenh: nb, benhAn: ba } = data;
  const isLocked = ba?.trangThai === "DA_KHOA";
  const displayedHistory = extraHistory ?? data.lichSuKhamTruoc;

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <Link
            to="/emr/luot-kham"
            className="btn btn-ghost btn-sm"
            style={{ marginBottom: 8 }}
          >
            <ArrowLeft size={15} /> Quay lại danh sách lượt khám
          </Link>
          <h1>
            {nb.hoTen} <span className="muted-text">({lk.maLuotKham})</span>
          </h1>
          <p className="muted-text">
            Mã NB: <code>{nb.maNguoiBenh}</code> · NS: {nb.ngaySinh} · Khoa:{" "}
            <strong>{lk.tenKhoaPhong}</strong> · BS:{" "}
            <strong>{lk.tenBacSiPhuTrach}</strong>
          </p>
        </div>
        <div className="inline-actions">
          <StatusBadge
            label={lk.trangThai}
            tone={
              lk.trangThai === "HOAN_THANH" || lk.trangThai === "DA_RA_VIEN"
                ? "success"
                : "info"
            }
          />
          {hasPerm("EMR-20") &&
            lk.loaiLuotKham === "NGOAI_TRU" &&
            lk.trangThai !== "HOAN_THANH" &&
            !isLocked && (
              <button
                type="button"
                className="btn btn-secondary btn-sm"
                onClick={() => setAdmitOpen(true)}
              >
                <BedDouble size={14} /> Chỉ định nhập viện
              </button>
            )}
          {hasPerm("EMR-19") &&
            lk.loaiLuotKham === "NGOAI_TRU" &&
            lk.trangThai !== "HOAN_THANH" &&
            !isLocked && (
              <button
                type="button"
                className="btn btn-primary btn-sm"
                onClick={() => setCloseOpen(true)}
              >
                <CheckCircle2 size={14} /> Kết thúc lượt khám
              </button>
            )}
        </div>
      </div>

      {nb.canhBaoDiUng.length > 0 && (
        <div
          className="card"
          style={{ borderLeft: "4px solid #dc2626", background: "#fef2f2" }}
        >
          <strong className="danger-text">
            <AlertTriangle size={16} /> CẢNH BÁO DỊ ỨNG (PAT):{" "}
            {nb.canhBaoDiUng.join(" · ")}
          </strong>
        </div>
      )}

      {data.canhBao.some((c) => c.trangThai !== "DA_XAC_NHAN") && (
        <div
          className="card"
          style={{ borderLeft: "4px solid #d97706", background: "#fffbeb" }}
        >
          <div className="card-header">
            <strong style={{ color: "#b45309" }}>
              <AlertTriangle size={16} /> Có{" "}
              {data.canhBao.filter((c) => c.trangThai !== "DA_XAC_NHAN").length}{" "}
              cảnh báo sinh hiệu / CLS chưa xử lý
            </strong>
            <Link to="/emr/canh-bao" className="btn btn-secondary btn-sm">
              Mở hàng đợi cảnh báo
            </Link>
          </div>
        </div>
      )}

      <ToastBanner toast={toast} onClose={() => setToast(null)} />

      <div className="tabs">
        <button
          type="button"
          className={`tab-btn ${tab === "exam" ? "active" : ""}`}
          onClick={() => setTab("exam")}
        >
          <Stethoscope size={15} /> Sinh hiệu, Khám & Chẩn đoán
        </button>
        <button
          type="button"
          className={`tab-btn ${tab === "cls" ? "active" : ""}`}
          onClick={() => setTab("cls")}
        >
          <FlaskConical size={15} /> Cận lâm sàng ({data.chiDinhCls.length})
        </button>
        <button
          type="button"
          className={`tab-btn ${tab === "rx" ? "active" : ""}`}
          onClick={() => setTab("rx")}
        >
          <Pill size={15} /> Đơn thuốc ({data.donThuoc.length})
        </button>
        <button
          type="button"
          className={`tab-btn ${tab === "inpatient" ? "active" : ""}`}
          onClick={() => setTab("inpatient")}
        >
          <ClipboardPlus size={15} /> Y lệnh & Chăm sóc · Hội chẩn (
          {data.yLenh.length + data.hoiChan.length})
        </button>
        <button
          type="button"
          className={`tab-btn ${tab === "record" ? "active" : ""}`}
          onClick={() => setTab("record")}
        >
          <FileCheck2 size={15} /> Bệnh án ({ba?.trangThai || "NHAP"})
        </button>
      </div>

      {tab === "exam" && (
        <div className="page-stack">
          <div className="card">
            <div className="card-header">
              <h2>
                <Activity size={18} /> Sinh hiệu người bệnh (UC-EMR-04, 05)
              </h2>
            </div>
            {hasPerm("EMR-04") && !isLocked && (
              <form
                onSubmit={(e) => void handleSaveVitals(e)}
                className="form-grid"
                style={{
                  gridTemplateColumns: "repeat(4, minmax(0, 1fr))",
                  marginBottom: 16,
                }}
              >
                <input
                  type="number"
                  className="form-control"
                  placeholder="Mạch (l/ph)"
                  value={mach}
                  onChange={(e) => setMach(e.target.value)}
                />
                <input
                  type="number"
                  step="0.1"
                  className="form-control"
                  placeholder="Nhiệt độ (°C)"
                  value={nhietDo}
                  onChange={(e) => setNhietDo(e.target.value)}
                />
                <input
                  type="number"
                  className="form-control"
                  placeholder="HATT (mmHg)"
                  value={hatt}
                  onChange={(e) => setHatt(e.target.value)}
                />
                <input
                  type="number"
                  className="form-control"
                  placeholder="HATTr (mmHg)"
                  value={hattr}
                  onChange={(e) => setHattr(e.target.value)}
                />
                <input
                  type="number"
                  className="form-control"
                  placeholder="Nhịp thở (l/ph)"
                  value={nhipTho}
                  onChange={(e) => setNhipTho(e.target.value)}
                />
                <input
                  type="number"
                  className="form-control"
                  placeholder="SpO2 (%)"
                  value={spO2}
                  onChange={(e) => setSpO2(e.target.value)}
                />
                <input
                  type="number"
                  step="0.1"
                  className="form-control"
                  placeholder="Cân nặng (kg)"
                  value={canNang}
                  onChange={(e) => setCanNang(e.target.value)}
                />
                <input
                  type="number"
                  step="0.1"
                  className="form-control"
                  placeholder="Chiều cao (cm)"
                  value={chieuCao}
                  onChange={(e) => setChieuCao(e.target.value)}
                />
                <select
                  className="form-control"
                  value={nguonSinhHieu}
                  onChange={(e) =>
                    setNguonSinhHieu(e.target.value as "NHAP_TAY" | "THIET_BI")
                  }
                >
                  <option value="NHAP_TAY">Nguồn: Nhập tay</option>
                  <option value="THIET_BI">Nguồn: Thiết bị IoT mô phỏng</option>
                </select>
                {data.sinhHieu.some((s) => s.hopLe) && (
                  <select
                    className="form-control"
                    value={thayTheShId}
                    onChange={(e) => setThayTheShId(e.target.value)}
                  >
                    <option value="">Đo mới (không thay thế)</option>
                    {data.sinhHieu
                      .filter((s) => s.hopLe)
                      .map((s) => (
                        <option key={s.id} value={s.id}>
                          Thay thế bản ghi lúc{" "}
                          {new Date(s.thoiGianDo).toLocaleTimeString("vi-VN")}
                        </option>
                      ))}
                  </select>
                )}
                {thayTheShId && (
                  <input
                    type="text"
                    className="form-control"
                    placeholder="Lý do nhập lại *"
                    value={lyDoNhapLaiSh}
                    onChange={(e) => setLyDoNhapLaiSh(e.target.value)}
                  />
                )}
                <button
                  type="submit"
                  className="btn btn-primary btn-sm"
                  disabled={submitting}
                >
                  Ghi sinh hiệu
                </button>
              </form>
            )}
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Thời gian</th>
                    <th>Mạch / NT</th>
                    <th>Nhiệt độ / SpO2</th>
                    <th>Huyết áp</th>
                    <th>CN / CC</th>
                    <th>Người đo / Hợp lệ</th>
                  </tr>
                </thead>
                <tbody>
                  {data.sinhHieu.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="muted-text">
                        Chưa có dữ liệu sinh hiệu.
                      </td>
                    </tr>
                  ) : (
                    data.sinhHieu.map((s) => (
                      <tr
                        key={s.id}
                        style={s.hopLe ? undefined : { opacity: 0.65 }}
                      >
                        <td>
                          {new Date(s.thoiGianDo).toLocaleString("vi-VN")}
                        </td>
                        <td>
                          {s.mach ?? "-"} / {s.nhipTho ?? "-"}
                        </td>
                        <td>
                          {s.nhietDo ?? "-"}°C / {s.spO2 ?? "-"}%
                        </td>
                        <td>
                          {s.huyetApTamThu && s.huyetApTamTruong
                            ? `${s.huyetApTamThu}/${s.huyetApTamTruong}`
                            : "-"}
                        </td>
                        <td>
                          {s.canNang ?? "-"}kg / {s.chieuCao ?? "-"}cm
                        </td>
                        <td>
                          <div>
                            {s.tenNguoiDo || "-"} ({s.nguon})
                          </div>
                          {!s.hopLe && (
                            <div
                              className="danger-text"
                              style={{ fontSize: 12 }}
                            >
                              Đã thay thế: {s.lyDoNhapLai || "Nhập lại"}
                            </div>
                          )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>

          {hasPerm("EMR-06") && !isLocked && (
            <div className="card">
              <div className="card-header">
                <h2>Bệnh sử & Khám lâm sàng (UC-EMR-06)</h2>
              </div>
              <form
                onSubmit={(e) => void handleSaveExam(e)}
                className="form-grid"
              >
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">Lý do vào viện</label>
                  <input
                    type="text"
                    className="form-control"
                    value={lyDoVaoVien}
                    onChange={(e) => setLyDoVaoVien(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Bệnh sử <span className="required">*</span>
                  </label>
                  <textarea
                    className="form-control"
                    rows={3}
                    value={benhSu}
                    onChange={(e) => setBenhSu(e.target.value)}
                    placeholder="Mô tả diễn biến triệu chứng: sốt, ho, đau ngực..."
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Tiền sử bản thân</label>
                  <input
                    type="text"
                    className="form-control"
                    value={tienSuBanThan}
                    onChange={(e) => setTienSuBanThan(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Tiền sử gia đình</label>
                  <input
                    type="text"
                    className="form-control"
                    value={tienSuGiaDinh}
                    onChange={(e) => setTienSuGiaDinh(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Khám toàn thân</label>
                  <input
                    type="text"
                    className="form-control"
                    value={khamToanThan}
                    onChange={(e) => setKhamToanThan(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Khám bộ phận</label>
                  <input
                    type="text"
                    className="form-control"
                    value={khamBoPhan}
                    onChange={(e) => setKhamBoPhan(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">Tóm tắt lâm sàng</label>
                  <textarea
                    className="form-control"
                    rows={2}
                    value={tomTatLamSang}
                    onChange={(e) => setTomTatLamSang(e.target.value)}
                  />
                </div>
                <div
                  className="inline-actions"
                  style={{ gridColumn: "1 / -1" }}
                >
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting}
                  >
                    Lưu phiên bản khám mới
                  </button>
                  {hasPerm("EMR-36") && (
                    <button
                      type="button"
                      className="btn btn-secondary"
                      disabled={submitting}
                      onClick={() => void handleAiSuggestIcd()}
                    >
                      <Sparkles size={15} /> Gợi ý mã ICD-10 tất định
                      (UC-EMR-36)
                    </button>
                  )}
                </div>
              </form>
            </div>
          )}

          {data.goiYIcd.length > 0 && (
            <div className="card">
              <div className="card-header">
                <h2>
                  <Sparkles size={18} /> Kết quả Gợi ý ICD-10 tất định (Bác sĩ
                  bắt buộc xác nhận)
                </h2>
              </div>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Mã ICD</th>
                      <th>Tên bệnh</th>
                      <th>Độ tin cậy</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.goiYIcd.map((g) => {
                      const pct =
                        g.mucTinCay <= 1
                          ? Math.round(g.mucTinCay * 100)
                          : Math.round(g.mucTinCay);
                      return (
                        <tr key={g.id}>
                          <td>
                            <code>{g.maICD}</code>
                          </td>
                          <td>{g.tenBenh}</td>
                          <td>{pct}%</td>
                          <td>
                            <StatusBadge
                              label={g.duocChon ? "Đã chọn" : "Gợi ý"}
                              tone={g.duocChon ? "success" : "info"}
                            />
                          </td>
                          <td>
                            {hasPerm("EMR-07") && !isLocked && !g.duocChon && (
                              <button
                                type="button"
                                className="btn btn-primary btn-sm"
                                onClick={() => void handlePickAiIcd(g.id)}
                              >
                                Chọn vào chẩn đoán
                              </button>
                            )}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          <div className="card">
            <div className="card-header">
              <h2>Chẩn đoán ICD-10 (UC-EMR-07, 08)</h2>
            </div>
            {hasPerm("EMR-07") && !isLocked && (
              <form
                onSubmit={(e) => void handleAddDiagnosis(e)}
                className="form-grid"
                style={{ marginBottom: 16 }}
              >
                <SearchableAutocomplete
                  label="Mã bệnh ICD-10"
                  required
                  minChars={2}
                  maxResults={15}
                  value={selectedIcd}
                  onChange={setSelectedIcd}
                  onSearch={searchIcd}
                  getKey={(i) => i.id}
                  getLabel={(i) => `${i.maICD} - ${i.tenBenh}`}
                  renderOption={(i) => (
                    <div>
                      <code>{i.maICD}</code> · <strong>{i.tenBenh}</strong>
                    </div>
                  )}
                />
                <div className="form-group">
                  <label className="form-label">Loại chẩn đoán</label>
                  <select
                    className="form-control"
                    value={loaiChanDoan}
                    onChange={(e) =>
                      setLoaiChanDoan(e.target.value as LoaiChanDoan)
                    }
                  >
                    <option value="CHINH">Chẩn đoán chính</option>
                    <option value="KEM_THEO">Bệnh kèm theo</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Ghi chú</label>
                  <input
                    type="text"
                    className="form-control"
                    value={ghiChuCd}
                    onChange={(e) => setGhiChuCd(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ alignSelf: "end" }}>
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting}
                  >
                    Thêm chẩn đoán
                  </button>
                </div>
              </form>
            )}
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Mã ICD</th>
                    <th>Tên bệnh</th>
                    <th>Loại</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.chanDoan.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="muted-text">
                        Chưa có chẩn đoán nào.
                      </td>
                    </tr>
                  ) : (
                    data.chanDoan.map((cd) => (
                      <tr key={cd.id}>
                        <td>
                          <code>{cd.maICD}</code>
                        </td>
                        <td>{cd.tenBenh}</td>
                        <td>{cd.loaiChanDoan}</td>
                        <td>
                          <StatusBadge
                            label={cd.trangThai}
                            tone={
                              cd.trangThai === "XAC_DINH"
                                ? "success"
                                : "warning"
                            }
                          />
                        </td>
                        <td>
                          {hasPerm("EMR-08") &&
                            !isLocked &&
                            cd.trangThai === "SO_BO" && (
                              <button
                                type="button"
                                className="btn btn-primary btn-sm"
                                onClick={() =>
                                  void emrApi
                                    .xacNhanChanDoan(cd.id)
                                    .then(loadDetail)
                                }
                              >
                                Xác nhận chính thức
                              </button>
                            )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h2>
                <History size={18} /> Lịch sử lượt khám trước (UC-EMR-09)
              </h2>
              {hasPerm("EMR-09") && (
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={() => void handleLoadFullHistory()}
                >
                  Làm mới lịch sử theo phạm vi R/K/V/T
                </button>
              )}
            </div>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Mã lượt</th>
                    <th>Thời gian</th>
                    <th>Khoa / Bác sĩ</th>
                    <th>Kết luận</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  {displayedHistory.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="muted-text">
                        Chưa có lượt khám trước trong phạm vi được phép xem.
                      </td>
                    </tr>
                  ) : (
                    displayedHistory.map((h) => (
                      <tr key={h.id}>
                        <td>
                          <Link to={`/emr/luot-kham/${h.id}`}>
                            <code>{h.maLuotKham}</code>
                          </Link>
                        </td>
                        <td>
                          {new Date(h.thoiGianVao).toLocaleString("vi-VN")}
                        </td>
                        <td>
                          {h.tenKhoaPhong} · {h.tenBacSiPhuTrach}
                        </td>
                        <td>{h.ketLuan || h.lyDoDenKham || "-"}</td>
                        <td>
                          <StatusBadge label={h.trangThai} tone="neutral" />
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {tab === "cls" && (
        <div className="page-stack">
          {hasPerm("EMR-10") && !isLocked && (
            <div className="card">
              <div className="card-header">
                <h2>Tạo chỉ định Cận lâm sàng (UC-EMR-10)</h2>
              </div>
              <form
                onSubmit={(e) => void handleOrderCls(e)}
                className="form-grid"
              >
                <SearchableAutocomplete
                  label="Dịch vụ kỹ thuật CLS"
                  required
                  minChars={2}
                  value={selectedDv}
                  onChange={setSelectedDv}
                  onSearch={searchDv}
                  getKey={(d) => d.id}
                  getLabel={(d) => `${d.maDichVu} - ${d.tenDichVu}`}
                  renderOption={(d) => (
                    <div>
                      <code>{d.maDichVu}</code> · {d.tenDichVu} ({d.nhomDichVu})
                    </div>
                  )}
                />
                <SearchableAutocomplete
                  label="Khoa thực hiện CLS"
                  required
                  value={selectedKhoaCls}
                  onChange={setSelectedKhoaCls}
                  onSearch={searchKhoa}
                  getKey={(k) => k.id}
                  getLabel={(k) => k.tenKhoa}
                  renderOption={(k) => (
                    <div>
                      <strong>{k.tenKhoa}</strong> ({k.maKhoa})
                    </div>
                  )}
                />
                <div className="form-group">
                  <label className="form-label">Loại chỉ định</label>
                  <select
                    className="form-control"
                    value={loaiCls}
                    onChange={(e) => setLoaiCls(e.target.value as LoaiChiDinh)}
                  >
                    <option value="XET_NGHIEM">Xét nghiệm</option>
                    <option value="CHAN_DOAN_HINH_ANH">
                      Chẩn đoán hình ảnh
                    </option>
                    <option value="THAM_DO_CHUC_NANG">Thăm dò chức năng</option>
                  </select>
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={moPhongLoiCls}
                      onChange={(e) => setMoPhongLoiCls(e.target.checked)}
                    />
                    <span>
                      Mô phỏng mất kết nối LIS/PACS (sinh trạng thái THAT_BAI &
                      kích hoạt fallback nhập tay)
                    </span>
                  </label>
                </div>
                <div className="form-group" style={{ alignSelf: "end" }}>
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting}
                  >
                    Tạo & Gửi chỉ định
                  </button>
                </div>
              </form>
            </div>
          )}

          <div className="card">
            <div className="card-header">
              <h2>Phiếu chỉ định & Kết quả CLS (UC-EMR-11, 14)</h2>
            </div>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Mã CĐ</th>
                    <th>Dịch vụ</th>
                    <th>Khoa thực hiện</th>
                    <th>Trạng thái LIS/PACS</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.chiDinhCls.map((c) => (
                    <tr key={c.id}>
                      <td>
                        <code>{c.maChiDinh}</code>
                      </td>
                      <td>{c.tenDichVu}</td>
                      <td>{c.tenKhoaThucHien}</td>
                      <td>
                        <StatusBadge
                          label={c.trangThai}
                          tone={
                            c.trangThai === "HOAN_THANH"
                              ? "success"
                              : c.trangThai === "DA_HUY"
                                ? "danger"
                                : "info"
                          }
                        />
                        <div
                          className={
                            c.trangThaiKetNoiLisPacs.startsWith("Thất bại")
                              ? "danger-text"
                              : "muted-text"
                          }
                          style={{ fontSize: 12 }}
                        >
                          {c.trangThaiKetNoiLisPacs}
                        </div>
                      </td>
                      <td>
                        <div className="row-actions">
                          {hasPerm("EMR-10") &&
                            c.trangThaiKetNoiLisPacs.startsWith("Thất bại") && (
                              <button
                                type="button"
                                className="btn btn-secondary btn-sm"
                                onClick={() => void handleClsFallback(c.id)}
                              >
                                Fallback nhập tay
                              </button>
                            )}
                          {hasPerm("EMR-11") &&
                            !isLocked &&
                            (c.trangThai === "NHAP" ||
                              c.trangThai === "DA_GUI") && (
                              <button
                                type="button"
                                className="btn btn-ghost btn-sm danger-text"
                                onClick={() =>
                                  setReasonModal({
                                    type: "CLS",
                                    id: c.id,
                                    label: c.maChiDinh,
                                  })
                                }
                              >
                                Hủy chỉ định
                              </button>
                            )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {data.ketQuaCls.length > 0 && (
              <div style={{ marginTop: 16 }}>
                <h3>Kết quả đã trả ({data.ketQuaCls.length})</h3>
                {data.ketQuaCls.map((kq) => (
                  <div key={kq.id} className="card" style={{ marginTop: 8 }}>
                    <strong>
                      {kq.tenDichVu} (Phiên bản {kq.soPhienBan})
                    </strong>{" "}
                    ·{" "}
                    <StatusBadge
                      label={kq.daDoc ? "Đã đọc" : "Mới"}
                      tone={kq.daDoc ? "neutral" : "warning"}
                    />
                    {kq.chiSo && (
                      <div className="muted-text" style={{ fontSize: 12 }}>
                        Chỉ số:{" "}
                        {Object.entries(kq.chiSo)
                          .map(([k, v]) => `${k}: ${String(v)}`)
                          .join(" · ")}
                      </div>
                    )}
                    <div>Kết luận: {kq.ketLuan}</div>
                    {kq.lyDoSua && (
                      <div className="muted-text" style={{ fontSize: 12 }}>
                        Đính chính: {kq.lyDoSua}
                      </div>
                    )}
                    <div className="muted-text" style={{ fontSize: 12 }}>
                      {kq.trangThaiKetNoiLis} ({kq.nguon}) · KTV:{" "}
                      {kq.tenKyThuatVien || "-"}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {tab === "rx" && (
        <div className="page-stack">
          {hasPerm("EMR-16") && !isLocked && (
            <div className="card">
              <div className="card-header">
                <h2>
                  Lập đơn thuốc ngoại trú (UC-EMR-16 · Kiểm tra dị ứng PAT & Tồn
                  kho PHA)
                </h2>
              </div>
              <form
                onSubmit={(e) => void handleCreateRx(e)}
                className="form-grid"
              >
                <SearchableAutocomplete
                  label="Thuốc"
                  required={rxDraftRows.length === 0}
                  minChars={2}
                  value={selectedThuoc}
                  onChange={setSelectedThuoc}
                  onSearch={searchThuoc}
                  getKey={(t) => t.id}
                  getLabel={(t) =>
                    `${t.tenThuongMai} (${t.hoatChat} ${t.hamLuong})`
                  }
                  renderOption={(t) => (
                    <div>
                      <strong>{t.tenThuongMai}</strong> ({t.hoatChat}{" "}
                      {t.hamLuong}) ·{" "}
                      {t.tonKhoKhaDung === null ? (
                        <span className="muted-text">{t.trangThaiTonKho}</span>
                      ) : t.tonKhoKhaDung <= 0 ? (
                        <span className="danger-text">
                          Tồn: 0 · {t.trangThaiTonKho}
                        </span>
                      ) : (
                        <span className="muted-text">
                          Tồn: {t.tonKhoKhaDung} · {t.trangThaiTonKho}
                        </span>
                      )}
                    </div>
                  )}
                />
                <div className="form-group">
                  <label className="form-label">Liều mỗi lần</label>
                  <input
                    type="text"
                    className="form-control"
                    value={lieuMoiLan}
                    onChange={(e) => setLieuMoiLan(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Số lần/ngày</label>
                  <input
                    type="number"
                    className="form-control"
                    value={soLanMoiNgay}
                    onChange={(e) => setSoLanMoiNgay(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Số ngày</label>
                  <input
                    type="number"
                    className="form-control"
                    value={soNgay}
                    onChange={(e) => setSoNgay(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Tổng số lượng</label>
                  <input
                    type="number"
                    className="form-control"
                    value={soLuongThuoc}
                    onChange={(e) => setSoLuongThuoc(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Cách dùng</label>
                  <input
                    type="text"
                    className="form-control"
                    value={cachDung}
                    onChange={(e) => setCachDung(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Lý do lâm sàng nếu trùng hoạt chất dị ứng (bắt buộc khi có
                    cảnh báo dị ứng)
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    value={lyDoDiUng}
                    onChange={(e) => setLyDoDiUng(e.target.value)}
                  />
                </div>
                <div
                  className="inline-actions"
                  style={{ gridColumn: "1 / -1" }}
                >
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={handleAddRxRow}
                  >
                    <Plus size={14} /> Thêm dòng thuốc ({rxDraftRows.length})
                  </button>
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting}
                  >
                    Lưu đơn thuốc nháp
                  </button>
                </div>
                {rxDraftRows.length > 0 && (
                  <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                    <div className="role-list">
                      {rxDraftRows.map((r, idx) => (
                        <div key={`${r.thuoc.id}-${idx}`} className="role-item">
                          <div>
                            <strong>{r.thuoc.tenThuongMai}</strong> ·{" "}
                            {r.lieuMoiLan} × {r.soLanMoiNgay}/ngày × {r.soNgay}{" "}
                            ngày · SL: {r.soLuong}
                          </div>
                          <button
                            type="button"
                            className="btn btn-ghost btn-sm danger-text"
                            onClick={() =>
                              setRxDraftRows((prev) =>
                                prev.filter((_, i) => i !== idx),
                              )
                            }
                          >
                            <Trash2 size={14} />
                          </button>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </form>
            </div>
          )}

          <div className="card">
            <div className="card-header">
              <h2>Danh sách Đơn thuốc (UC-EMR-17, 18)</h2>
            </div>
            {data.donThuoc.map((don) => (
              <div key={don.id} className="card" style={{ marginBottom: 12 }}>
                <div className="card-header">
                  <div>
                    <code>{don.maDon}</code> ·{" "}
                    <StatusBadge
                      label={don.trangThai}
                      tone={
                        don.trangThai === "DA_PHAT_HANH"
                          ? "success"
                          : don.trangThai === "DA_HUY"
                            ? "danger"
                            : "warning"
                      }
                    />
                    <div
                      className={
                        don.trangThaiLienThongQuocGia.startsWith("Thất bại")
                          ? "danger-text"
                          : "muted-text"
                      }
                      style={{ fontSize: 12 }}
                    >
                      Liên thông Đơn thuốc QG: {don.trangThaiLienThongQuocGia}
                    </div>
                    {don.hashNoiDung && (
                      <div className="muted-text" style={{ fontSize: 11 }}>
                        SHA-256: <code>{don.hashNoiDung.slice(0, 16)}…</code>
                      </div>
                    )}
                  </div>
                  <div className="row-actions">
                    {hasPerm("EMR-17") &&
                      !isLocked &&
                      don.trangThai === "NHAP" && (
                        <button
                          type="button"
                          className="btn btn-primary btn-sm"
                          onClick={() =>
                            setReauthModal({
                              mode: "ISSUE_RX",
                              targetId: don.id,
                            })
                          }
                        >
                          Ký & Phát hành
                        </button>
                      )}
                    {hasPerm("EMR-18") &&
                      !isLocked &&
                      don.trangThai !== "DA_CAP_PHAT" &&
                      don.trangThai !== "DA_HUY" && (
                        <button
                          type="button"
                          className="btn btn-ghost btn-sm danger-text"
                          onClick={() =>
                            setReasonModal({
                              type: "RX",
                              id: don.id,
                              label: don.maDon,
                            })
                          }
                        >
                          Hủy đơn
                        </button>
                      )}
                  </div>
                </div>
                {don.danhSachThuoc.map((dt) => (
                  <div key={dt.id} style={{ fontSize: 13 }}>
                    • <strong>{dt.tenThuongMai}</strong> ({dt.hoatChat}{" "}
                    {dt.hamLuong}): {dt.lieuMoiLan} × {dt.soLanMoiNgay} lần/ngày
                    × {dt.soNgay} ngày — SL: {dt.soLuong} {dt.donViTinh}
                  </div>
                ))}
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === "inpatient" && (
        <div className="page-stack">
          {data.yeuCauNhapVien.length > 0 && (
            <div className="card">
              <div className="card-header">
                <h2>
                  <BedDouble size={18} /> Yêu cầu Nhập viện & Điểm nối ADM
                  (UC-EMR-20)
                </h2>
              </div>
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Khoa tiếp nhận</th>
                      <th>Mức độ</th>
                      <th>Chẩn đoán sơ bộ</th>
                      <th>Trạng thái / ADM</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.yeuCauNhapVien.map((yc) => (
                      <tr key={yc.id}>
                        <td>{yc.tenKhoaPhong}</td>
                        <td>
                          <StatusBadge label={yc.mucDo} tone="info" />
                        </td>
                        <td>{yc.chanDoanSoBo}</td>
                        <td>
                          <StatusBadge
                            label={yc.trangThai}
                            tone={
                              yc.trangThai === "DA_TIEP_NHAN"
                                ? "success"
                                : "warning"
                            }
                          />
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {yc.trangThaiDongBoAdm}
                          </div>
                        </td>
                        <td>
                          {hasPerm("EMR-20") &&
                            !isLocked &&
                            yc.trangThai === "CHO_TIEP_NHAN" && (
                              <button
                                type="button"
                                className="btn btn-primary btn-sm"
                                onClick={() =>
                                  void handleReceiveAdmission(yc.id)
                                }
                              >
                                Tiếp nhận vào khoa nội trú
                              </button>
                            )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {hasPerm("EMR-21") && !isLocked && (
            <div className="card">
              <div className="card-header">
                <h2>Ra Y lệnh Điều trị Nội trú (UC-EMR-21)</h2>
              </div>
              <form
                onSubmit={(e) => void handleCreateYLenh(e)}
                className="form-grid"
              >
                <div className="form-group">
                  <label className="form-label">Loại y lệnh</label>
                  <select
                    className="form-control"
                    value={loaiYLenh}
                    onChange={(e) => setLoaiYLenh(e.target.value as LoaiYLenh)}
                  >
                    <option value="THUOC">Thuốc</option>
                    <option value="CHAM_SOC">Chăm sóc</option>
                    <option value="THEO_DOI">Theo dõi</option>
                  </select>
                </div>
                {loaiYLenh === "THUOC" && (
                  <SearchableAutocomplete
                    label="Thuốc (tùy chọn gắn danh mục PHA)"
                    minChars={2}
                    value={thuocYLenh}
                    onChange={setThuocYLenh}
                    onSearch={searchThuoc}
                    getKey={(t) => t.id}
                    getLabel={(t) => `${t.tenThuongMai} (${t.hoatChat})`}
                    renderOption={(t) => (
                      <div>
                        <strong>{t.tenThuongMai}</strong> ·{" "}
                        {t.tonKhoKhaDung === null
                          ? t.trangThaiTonKho
                          : `Tồn: ${t.tonKhoKhaDung}`}
                      </div>
                    )}
                  />
                )}
                <div className="form-group">
                  <label className="form-label">Tần suất</label>
                  <input
                    type="text"
                    className="form-control"
                    value={tanSuatYLenh}
                    onChange={(e) => setTanSuatYLenh(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">
                    Số lần dự kiến / Khoảng cách (giờ)
                  </label>
                  <div className="row-actions">
                    <input
                      type="number"
                      className="form-control"
                      value={soLanDuKien}
                      onChange={(e) => setSoLanDuKien(e.target.value)}
                    />
                    <input
                      type="number"
                      className="form-control"
                      value={khoangCachGio}
                      onChange={(e) => setKhoangCachGio(e.target.value)}
                    />
                  </div>
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Nội dung y lệnh <span className="required">*</span>
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    value={noiDungYLenh}
                    onChange={(e) => setNoiDungYLenh(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">Diễn biến lâm sàng</label>
                  <input
                    type="text"
                    className="form-control"
                    value={dienBienYLenh}
                    onChange={(e) => setDienBienYLenh(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={kyNgayYLenh}
                      onChange={(e) => setKyNgayYLenh(e.target.checked)}
                    />
                    <span>Ký y lệnh ngay & sinh lịch thực hiện</span>
                  </label>
                </div>
                <div className="form-group">
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting}
                  >
                    Lưu y lệnh nội trú
                  </button>
                </div>
              </form>
            </div>
          )}

          <div className="card">
            <div className="card-header">
              <h2>Lịch thực hiện Y lệnh Điều dưỡng (UC-EMR-23)</h2>
            </div>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Giờ dự kiến</th>
                    <th>Nội dung y lệnh</th>
                    <th>Kết quả / Lý do</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.lichThucHienYLenh.map((l) => (
                    <tr key={l.id}>
                      <td>{new Date(l.gioDuKien).toLocaleString("vi-VN")}</td>
                      <td>{l.noiDungYLenh}</td>
                      <td>
                        <StatusBadge
                          label={l.ketQua}
                          tone={
                            l.ketQua === "DA_LAM"
                              ? "success"
                              : l.ketQua === "KHONG_LAM"
                                ? "danger"
                                : "warning"
                          }
                        />
                        {l.lyDoKhongThucHien && (
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            Lý do: {l.lyDoKhongThucHien}
                          </div>
                        )}
                      </td>
                      <td>
                        {hasPerm("EMR-23") &&
                          !isLocked &&
                          l.ketQua === "CHUA_LAM" && (
                            <div className="row-actions">
                              <button
                                type="button"
                                className="btn btn-primary btn-sm"
                                onClick={() =>
                                  void emrApi
                                    .xacNhanYLenh(l.id, true)
                                    .then(loadDetail)
                                }
                              >
                                Đã làm
                              </button>
                              <button
                                type="button"
                                className="btn btn-ghost btn-sm danger-text"
                                onClick={() =>
                                  setReasonModal({
                                    type: "SKIP_YLENH",
                                    id: l.id,
                                    label: l.noiDungYLenh,
                                  })
                                }
                              >
                                Không làm
                              </button>
                            </div>
                          )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h2>
                <Users size={18} /> Hội chẩn Ca bệnh khó (UC-EMR-22)
              </h2>
            </div>
            {hasPerm("EMR-22") && !isLocked && (
              <form
                onSubmit={(e) => void handleCreateHoiChan(e)}
                className="form-grid"
                style={{ marginBottom: 16 }}
              >
                <div className="form-group">
                  <label className="form-label">
                    Lý do hội chẩn <span className="required">*</span>
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    value={lyDoHoiChan}
                    onChange={(e) => setLyDoHoiChan(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Thành phần tham dự</label>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="BS điều trị, Trưởng khoa..."
                    value={thanhPhanHc}
                    onChange={(e) => setThanhPhanHc(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Kết luận hội chẩn</label>
                  <input
                    type="text"
                    className="form-control"
                    value={ketLuanHc}
                    onChange={(e) => setKetLuanHc(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Hướng xử trí tiếp theo</label>
                  <input
                    type="text"
                    className="form-control"
                    value={huongXuTriHc}
                    onChange={(e) => setHuongXuTriHc(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={kyHoiChanNgay}
                      onChange={(e) => setKyHoiChanNgay(e.target.checked)}
                    />
                    <span>
                      Ký kết luận hội chẩn (kiểm tra CCHN bác sĩ chủ trì)
                    </span>
                  </label>
                </div>
                <div className="form-group">
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting}
                  >
                    Lưu biên bản hội chẩn
                  </button>
                </div>
              </form>
            )}
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Lý do & Thành phần</th>
                    <th>Kết luận & Hướng xử trí</th>
                    <th>Chủ trì / Hash</th>
                    <th>Trạng thái</th>
                  </tr>
                </thead>
                <tbody>
                  {data.hoiChan.length === 0 ? (
                    <tr>
                      <td colSpan={4} className="muted-text">
                        Chưa có biên bản hội chẩn.
                      </td>
                    </tr>
                  ) : (
                    data.hoiChan.map((hc) => (
                      <tr key={hc.id}>
                        <td>
                          <strong>{hc.lyDoHoiChan}</strong>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {hc.thanhPhan || "-"}
                          </div>
                        </td>
                        <td>
                          <div>{hc.ketLuan || "-"}</div>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {hc.huongXuTri || "-"}
                          </div>
                        </td>
                        <td>
                          <div>Đề nghị: {hc.tenNguoiDeNghi}</div>
                          {hc.tenNguoiChuTri && (
                            <div
                              className="muted-text"
                              style={{ fontSize: 12 }}
                            >
                              Chủ trì: {hc.tenNguoiChuTri}
                            </div>
                          )}
                          {hc.hashNoiDung && (
                            <div
                              className="muted-text"
                              style={{ fontSize: 11 }}
                            >
                              <code>{hc.hashNoiDung.slice(0, 12)}…</code>
                            </div>
                          )}
                        </td>
                        <td>
                          <StatusBadge
                            label={hc.trangThai}
                            tone={
                              hc.trangThai === "DA_KY" ? "success" : "warning"
                            }
                          />
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h2>Phiếu Chăm sóc Điều dưỡng — TT 32/2023 (UC-EMR-24)</h2>
            </div>
            {hasPerm("EMR-24") && !isLocked && (
              <form
                onSubmit={(e) => void handleCreateCareNote(e)}
                className="form-grid"
                style={{ marginBottom: 16 }}
              >
                <div className="form-group">
                  <label className="form-label">Cấp chăm sóc</label>
                  <select
                    className="form-control"
                    value={capChamSoc}
                    onChange={(e) =>
                      setCapChamSoc(e.target.value as CapChamSoc)
                    }
                  >
                    <option value="CAP_1">Cấp I (Chăm sóc đặc biệt)</option>
                    <option value="CAP_2">
                      Cấp II (Chăm sóc toàn diện bán phần)
                    </option>
                    <option value="CAP_3">Cấp III (Hỗ trợ tối thiểu)</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Nhận định *</label>
                  <input
                    type="text"
                    className="form-control"
                    value={nhanDinhCs}
                    onChange={(e) => setNhanDinhCs(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Can thiệp *</label>
                  <input
                    type="text"
                    className="form-control"
                    value={canThiepCs}
                    onChange={(e) => setCanThiepCs(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Đánh giá *</label>
                  <input
                    type="text"
                    className="form-control"
                    value={danhGiaCs}
                    onChange={(e) => setDanhGiaCs(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting}
                  >
                    Lưu phiếu chăm sóc
                  </button>
                </div>
              </form>
            )}
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Thời gian / Cấp</th>
                    <th>Nhận định</th>
                    <th>Can thiệp</th>
                    <th>Đánh giá</th>
                    <th>Điều dưỡng</th>
                  </tr>
                </thead>
                <tbody>
                  {data.phieuChamSoc.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="muted-text">
                        Chưa có phiếu chăm sóc.
                      </td>
                    </tr>
                  ) : (
                    data.phieuChamSoc.map((p) => (
                      <tr key={p.id}>
                        <td>
                          <div>
                            {new Date(p.thoiGian).toLocaleString("vi-VN")}
                          </div>
                          <StatusBadge label={p.capChamSoc} tone="info" />
                        </td>
                        <td>{p.nhanDinh || "-"}</td>
                        <td>{p.canThiep || "-"}</td>
                        <td>{p.danhGia || "-"}</td>
                        <td>{p.tenNguoiGhi}</td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {tab === "record" && ba && (
        <div className="page-stack">
          <div className="card">
            <div className="card-header">
              <div>
                <h2>
                  Bệnh án điện tử <code>{ba.maBenhAn}</code> (UC-EMR-29..32)
                </h2>
                <div className="muted-text">
                  Người lập: {ba.tenNguoiLap} · Người duyệt:{" "}
                  {ba.tenNguoiDuyet || "Chưa duyệt"}
                </div>
                {ba.yKienTraLai && (
                  <div className="danger-text">
                    Ý kiến trả lại: {ba.yKienTraLai}
                  </div>
                )}
                {ba.hashNoiDung && (
                  <div className="muted-text" style={{ fontSize: 12 }}>
                    Toàn vẹn SHA-256: <code>{ba.hashNoiDung}</code>
                  </div>
                )}
              </div>
              <div className="row-actions">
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
                {hasPerm("EMR-29") && ba.trangThai === "NHAP" && (
                  <button
                    type="button"
                    className="btn btn-primary btn-sm"
                    onClick={() =>
                      setReauthModal({
                        mode: "SUBMIT_BA",
                        targetId: ba.id,
                        phienBan: ba.phienBanKhoa,
                      })
                    }
                  >
                    Trình ký bệnh án
                  </button>
                )}
                {hasPerm("EMR-30") && ba.trangThai === "CHO_DUYET" && (
                  <>
                    <button
                      type="button"
                      className="btn btn-primary btn-sm"
                      disabled={user?.nhanVienId === ba.nguoiLapId}
                      onClick={() =>
                        setReauthModal({
                          mode: "LOCK_BA",
                          targetId: ba.id,
                          phienBan: ba.phienBanKhoa,
                        })
                      }
                    >
                      <Lock size={14} /> Duyệt & Khóa V4
                    </button>
                    <button
                      type="button"
                      className="btn btn-secondary btn-sm danger-text"
                      disabled={user?.nhanVienId === ba.nguoiLapId}
                      onClick={() =>
                        setReauthModal({
                          mode: "RETURN_BA",
                          targetId: ba.id,
                          phienBan: ba.phienBanKhoa,
                        })
                      }
                    >
                      Trả lại sửa
                    </button>
                  </>
                )}
                {hasPerm("EMR-31") && ba.trangThai === "DA_KHOA" && (
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    onClick={() => setSuppOpen(true)}
                  >
                    <Plus size={14} /> Lập bản bổ sung (TT 13/2025)
                  </button>
                )}
              </div>
            </div>
            <h3>Phiên bản bệnh án ({ba.phienBan.length})</h3>
            {ba.phienBan.map((pb) => (
              <div key={pb.id} className="card" style={{ marginTop: 8 }}>
                <strong>Phiên bản {pb.soPhienBan}</strong> · {pb.tenNguoiLuu} ·{" "}
                {new Date(pb.thoiGianLuu).toLocaleString("vi-VN")}
                <div
                  className="form-grid"
                  style={{ marginTop: 6, fontSize: 13 }}
                >
                  {Object.entries(pb.noiDung).map(([k, v]) => (
                    <div key={k}>
                      <strong>{k}:</strong> {String(v)}
                    </div>
                  ))}
                </div>
              </div>
            ))}
            {ba.banBoSung.length > 0 && (
              <div style={{ marginTop: 16 }}>
                <h3>Bản bổ sung sau khóa ({ba.banBoSung.length})</h3>
                {ba.banBoSung.map((bbs) => (
                  <div key={bbs.id} className="card" style={{ marginTop: 8 }}>
                    <div className="card-header">
                      <div>
                        <strong>{bbs.tenNguoiLap}</strong> ·{" "}
                        <StatusBadge
                          label={bbs.trangThai}
                          tone={
                            bbs.trangThai === "DA_XAC_NHAN"
                              ? "success"
                              : bbs.trangThai === "TU_CHOI"
                                ? "danger"
                                : "warning"
                          }
                        />
                        <div>
                          {bbs.noiDung} — <em>Lý do: {bbs.lyDo}</em>
                        </div>
                        {bbs.lyDoTuChoi && (
                          <div className="danger-text" style={{ fontSize: 12 }}>
                            Lý do từ chối: {bbs.lyDoTuChoi}
                          </div>
                        )}
                      </div>
                      {hasPerm("EMR-32") &&
                        bbs.trangThai === "CHO_XAC_NHAN" &&
                        user?.nhanVienId !== bbs.nguoiLapId && (
                          <div className="row-actions">
                            <button
                              type="button"
                              className="btn btn-primary btn-sm"
                              onClick={() =>
                                void emrApi
                                  .xacNhanBanBoSung(bbs.id, true)
                                  .then(loadDetail)
                              }
                            >
                              Xác nhận V4
                            </button>
                            <button
                              type="button"
                              className="btn btn-ghost btn-sm danger-text"
                              onClick={() =>
                                setReasonModal({
                                  type: "REJECT_SUPP",
                                  id: bbs.id,
                                  label: bbs.noiDung,
                                })
                              }
                            >
                              Từ chối V4
                            </button>
                          </div>
                        )}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="card">
            <div className="card-header">
              <h2>Giấy ra viện & Tóm tắt Bệnh án (UC-EMR-27)</h2>
            </div>
            {data.giayRaVien && (
              <div
                className="card"
                style={{ marginBottom: 14, background: "#f8fafc" }}
              >
                <div className="card-header">
                  <div>
                    <code>{data.giayRaVien.soGiay}</code> · Ngày ra viện:{" "}
                    <strong>{data.giayRaVien.ngayRaVien}</strong> ·{" "}
                    <StatusBadge
                      label={data.giayRaVien.trangThai}
                      tone={
                        data.giayRaVien.trangThai === "DA_KY"
                          ? "success"
                          : "warning"
                      }
                    />
                  </div>
                  <span className="muted-text">
                    Người ký: {data.giayRaVien.tenNguoiKy || "Chưa ký"}
                  </span>
                </div>
                <div>
                  <strong>Chẩn đoán ra viện:</strong>{" "}
                  {data.giayRaVien.chanDoanRaVien}
                </div>
                <div>
                  <strong>Tóm tắt bệnh án:</strong>{" "}
                  {data.giayRaVien.tomTatBenhAn}
                </div>
                <div>
                  <strong>Phương pháp điều trị:</strong>{" "}
                  {data.giayRaVien.phuongPhapDieuTri}
                </div>
                {data.giayRaVien.loiDan && (
                  <div>
                    <strong>Lời dặn:</strong> {data.giayRaVien.loiDan}
                  </div>
                )}
                {data.giayRaVien.hashNoiDung && (
                  <div className="muted-text" style={{ fontSize: 11 }}>
                    SHA-256: <code>{data.giayRaVien.hashNoiDung}</code>
                  </div>
                )}
              </div>
            )}
            {hasPerm("EMR-27") &&
              !isLocked &&
              data.giayRaVien?.trangThai !== "DA_KY" && (
                <form
                  onSubmit={(e) => void handleSaveDischargePaper(e)}
                  className="form-grid"
                >
                  <div className="form-group">
                    <label className="form-label">Ngày ra viện</label>
                    <input
                      type="date"
                      className="form-control"
                      value={ngayRaVien}
                      onChange={(e) => setNgayRaVien(e.target.value)}
                    />
                  </div>
                  <div className="form-group">
                    <label className="form-label">
                      Chẩn đoán ra viện <span className="required">*</span>
                    </label>
                    <input
                      type="text"
                      className="form-control"
                      value={chanDoanRaVien}
                      onChange={(e) => setChanDoanRaVien(e.target.value)}
                    />
                  </div>
                  <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                    <label className="form-label">
                      Tóm tắt quá trình bệnh lý & diễn biến{" "}
                      <span className="required">*</span>
                    </label>
                    <textarea
                      className="form-control"
                      rows={2}
                      value={tomTatBenhAnRv}
                      onChange={(e) => setTomTatBenhAnRv(e.target.value)}
                    />
                  </div>
                  <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                    <label className="form-label">
                      Phương pháp điều trị <span className="required">*</span>
                    </label>
                    <textarea
                      className="form-control"
                      rows={2}
                      value={phuongPhapDieuTriRv}
                      onChange={(e) => setPhuongPhapDieuTriRv(e.target.value)}
                    />
                  </div>
                  <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                    <label className="form-label">Lời dặn của thầy thuốc</label>
                    <input
                      type="text"
                      className="form-control"
                      value={loiDanRv}
                      onChange={(e) => setLoiDanRv(e.target.value)}
                    />
                  </div>
                  <div className="form-group">
                    <label className="inline-check">
                      <input
                        type="checkbox"
                        checked={kyGiayRaVienNgay}
                        onChange={(e) => setKyGiayRaVienNgay(e.target.checked)}
                      />
                      <span>Ký & Phát hành ngay (yêu cầu nhập mật khẩu)</span>
                    </label>
                  </div>
                  {kyGiayRaVienNgay && (
                    <div className="form-group">
                      <label className="form-label">
                        Mật khẩu xác nhận ký <span className="required">*</span>
                      </label>
                      <input
                        type="password"
                        className="form-control"
                        value={matKhauRv}
                        onChange={(e) => setMatKhauRv(e.target.value)}
                      />
                    </div>
                  )}
                  <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                    <button
                      type="submit"
                      className="btn btn-primary"
                      disabled={submitting}
                    >
                      Lưu Giấy ra viện
                    </button>
                  </div>
                </form>
              )}
          </div>

          <div className="card">
            <div className="card-header">
              <h2>Giấy chuyển tuyến Cơ sở KCB (UC-EMR-28)</h2>
            </div>
            {hasPerm("EMR-28") && !isLocked && (
              <form
                onSubmit={(e) => void handleSaveReferral(e)}
                className="form-grid"
                style={{ marginBottom: 16 }}
              >
                <SearchableAutocomplete
                  label="Chọn Cơ sở KCB từ danh mục dùng chung (SYS-16)"
                  minChars={2}
                  value={coSoChuyenDen}
                  onChange={setCoSoChuyenDen}
                  onSearch={searchCoSoKcb}
                  getKey={(c) => c.id}
                  getLabel={(c) => `${c.ma} - ${c.ten}`}
                  renderOption={(c) => (
                    <div>
                      <code>{c.ma}</code> · <strong>{c.ten}</strong>
                    </div>
                  )}
                />
                <div className="form-group">
                  <label className="form-label">
                    Hoặc nhập tên cơ sở KCB chuyển đến
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    value={noiChuyenDenText}
                    disabled={Boolean(coSoChuyenDen)}
                    onChange={(e) => setNoiChuyenDenText(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">
                    Lý do chuyển tuyến <span className="required">*</span>
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    value={lyDoChuyen}
                    onChange={(e) => setLyDoChuyen(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">
                    Tình trạng khi chuyển / Phương tiện
                  </label>
                  <div className="row-actions">
                    <input
                      type="text"
                      className="form-control"
                      placeholder="Tình trạng"
                      value={tinhTrangKhiChuyen}
                      onChange={(e) => setTinhTrangKhiChuyen(e.target.value)}
                    />
                    <input
                      type="text"
                      className="form-control"
                      placeholder="Phương tiện"
                      value={phuongTienChuyen}
                      onChange={(e) => setPhuongTienChuyen(e.target.value)}
                    />
                  </div>
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={trinhDuyetCtNgay}
                      onChange={(e) => setTrinhDuyetCtNgay(e.target.checked)}
                    />
                    <span>Trình duyệt V4 ngay sau khi lập</span>
                  </label>
                </div>
                <div className="form-group">
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting}
                  >
                    Tạo Giấy chuyển tuyến
                  </button>
                </div>
              </form>
            )}
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Số giấy / Cơ sở đến</th>
                    <th>Lý do & Tình trạng</th>
                    <th>Người lập / Duyệt</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.giayChuyenTuyen.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="muted-text">
                        Chưa có giấy chuyển tuyến.
                      </td>
                    </tr>
                  ) : (
                    data.giayChuyenTuyen.map((g) => (
                      <tr key={g.id}>
                        <td>
                          <code>{g.soGiay}</code>
                          <div>
                            <strong>{g.noiChuyenDen}</strong>
                          </div>
                          {g.hashNoiDung && (
                            <div
                              className="muted-text"
                              style={{ fontSize: 11 }}
                            >
                              <code>{g.hashNoiDung.slice(0, 12)}…</code>
                            </div>
                          )}
                        </td>
                        <td>
                          <div>{g.lyDoChuyen}</div>
                          <div className="muted-text" style={{ fontSize: 12 }}>
                            {g.tinhTrangKhiChuyen || "-"} ({g.phuongTien || "-"}
                            )
                          </div>
                        </td>
                        <td>
                          <div>Lập: {g.tenNguoiLap}</div>
                          {g.tenNguoiDuyet && (
                            <div className="muted-text">
                              Duyệt: {g.tenNguoiDuyet}
                            </div>
                          )}
                        </td>
                        <td>
                          <StatusBadge
                            label={g.trangThai}
                            tone={
                              g.trangThai === "DA_DUYET"
                                ? "success"
                                : g.trangThai === "CHO_DUYET"
                                  ? "warning"
                                  : "danger"
                            }
                          />
                        </td>
                        <td>
                          {hasPerm("EMR-28") &&
                            !isLocked &&
                            g.trangThai === "CHO_DUYET" &&
                            user?.nhanVienId !== g.nguoiLapId && (
                              <div className="row-actions">
                                <button
                                  type="button"
                                  className="btn btn-primary btn-sm"
                                  onClick={() =>
                                    void handleApproveReferral(g.id, true)
                                  }
                                >
                                  Duyệt V4
                                </button>
                                <button
                                  type="button"
                                  className="btn btn-ghost btn-sm danger-text"
                                  onClick={() =>
                                    void handleApproveReferral(g.id, false)
                                  }
                                >
                                  Từ chối
                                </button>
                              </div>
                            )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {reauthModal && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>
                {reauthModal.mode === "RETURN_BA"
                  ? "Trả lại bệnh án yêu cầu sửa"
                  : "Xác thực lại chữ ký điện tử"}
              </h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setReauthModal(null)}
              >
                <X size={18} />
              </button>
            </div>
            <form
              onSubmit={(e) => void handleReauthSubmit(e)}
              className="modal-body"
            >
              {reauthModal.mode === "RETURN_BA" && (
                <div className="form-group">
                  <label className="form-label">
                    Ý kiến yêu cầu bổ sung <span className="required">*</span>
                  </label>
                  <textarea
                    className="form-control"
                    rows={2}
                    value={returnReasonBa}
                    onChange={(e) => setReturnReasonBa(e.target.value)}
                  />
                </div>
              )}
              {reauthModal.mode === "ISSUE_RX" && (
                <div
                  className="page-stack"
                  style={{ gap: 8, marginBottom: 12 }}
                >
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={moPhongLoiRx}
                      onChange={(e) => setMoPhongLoiRx(e.target.checked)}
                    />
                    <span>Mô phỏng lỗi liên thông Đơn thuốc Quốc gia</span>
                  </label>
                  <label className="inline-check">
                    <input
                      type="checkbox"
                      checked={dungFallbackRx}
                      onChange={(e) => setDungFallbackRx(e.target.checked)}
                    />
                    <span>Dùng quy trình in / phát hành thủ công fallback</span>
                  </label>
                </div>
              )}
              <div className="form-group">
                <label className="form-label">
                  Nhập lại mật khẩu đăng nhập để ký{" "}
                  <span className="required">*</span>
                </label>
                <input
                  type="password"
                  className="form-control"
                  value={reauthPass}
                  onChange={(e) => setReauthPass(e.target.value)}
                />
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setReauthModal(null)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className={
                    reauthModal.mode === "RETURN_BA"
                      ? "btn btn-danger"
                      : "btn btn-primary"
                  }
                  disabled={submitting}
                >
                  {reauthModal.mode === "RETURN_BA"
                    ? "Xác nhận trả lại"
                    : "Xác nhận ký"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {closeOpen && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Kết thúc lượt khám ngoại trú (UC-EMR-19)</h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setCloseOpen(false)}
              >
                <X size={18} />
              </button>
            </div>
            <form
              onSubmit={(e) => void handleCloseEncounter(e)}
              className="modal-body"
            >
              <div className="form-group">
                <label className="form-label">
                  Kết luận khám bệnh <span className="required">*</span>
                </label>
                <textarea
                  className="form-control"
                  rows={3}
                  value={ketLuanClose}
                  onChange={(e) => setKetLuanClose(e.target.value)}
                />
              </div>
              <div className="form-group">
                <label className="form-label">Hẹn tái khám</label>
                <input
                  type="date"
                  className="form-control"
                  value={henTaiKham}
                  onChange={(e) => setHenTaiKham(e.target.value)}
                />
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setCloseOpen(false)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  Hoàn tất lượt khám
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {admitOpen && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Chỉ định nhập viện (UC-EMR-20)</h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setAdmitOpen(false)}
              >
                <X size={18} />
              </button>
            </div>
            <form onSubmit={(e) => void handleAdmit(e)} className="modal-body">
              <div className="form-grid">
                <div className="form-group">
                  <SearchableAutocomplete
                    label="Khoa tiếp nhận nội trú"
                    required
                    value={khoaNoiTru}
                    onChange={setKhoaNoiTru}
                    onSearch={searchKhoa}
                    getKey={(k) => k.id}
                    getLabel={(k) => k.tenKhoa}
                    renderOption={(k) => <div>{k.tenKhoa}</div>}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Mức độ nhập viện</label>
                  <select
                    className="form-control"
                    value={mucDoNhapVien}
                    onChange={(e) =>
                      setMucDoNhapVien(
                        e.target.value as "THUONG" | "UU_TIEN" | "CAP_CUU",
                      )
                    }
                  >
                    <option value="THUONG">Thường</option>
                    <option value="UU_TIEN">Ưu tiên</option>
                    <option value="CAP_CUU">Cấp cứu</option>
                  </select>
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Chẩn đoán sơ bộ nhập viện{" "}
                    <span className="required">*</span>
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    value={chanDoanNhapVien}
                    onChange={(e) => setChanDoanNhapVien(e.target.value)}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setAdmitOpen(false)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  Xác nhận nhập viện
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {suppOpen && (
        <div className="modal-overlay" role="dialog" aria-modal="true">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Lập bản bổ sung sau khóa (UC-EMR-31)</h3>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setSuppOpen(false)}
              >
                <X size={18} />
              </button>
            </div>
            <form
              onSubmit={(e) => void handleAddSupplement(e)}
              className="modal-body"
            >
              <div className="form-grid">
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Nội dung bổ sung <span className="required">*</span>
                  </label>
                  <textarea
                    className="form-control"
                    rows={3}
                    value={suppContent}
                    onChange={(e) => setSuppContent(e.target.value)}
                  />
                </div>
                <div className="form-group" style={{ gridColumn: "1 / -1" }}>
                  <label className="form-label">
                    Lý do bổ sung <span className="required">*</span>
                  </label>
                  <input
                    type="text"
                    className="form-control"
                    value={suppReason}
                    onChange={(e) => setSuppReason(e.target.value)}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setSuppOpen(false)}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={submitting}
                >
                  Gửi bản bổ sung
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <ConfirmModal
        open={!!reasonModal}
        title="Nhập lý do xác nhận"
        description={
          <span>
            Thao tác cho: <strong>{reasonModal?.label}</strong>
          </span>
        }
        confirmLabel="Xác nhận"
        danger
        requireReason
        submitting={submitting}
        onConfirm={(r) => void handleConfirmReasonAction(r)}
        onCancel={() => setReasonModal(null)}
      />
    </div>
  );
}
