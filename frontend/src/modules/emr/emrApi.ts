import { apiRequest } from "../../common/api/httpClient";
import { TrangPhanHoi } from "../../common/types/api";
import { NhatKyPhanHoi } from "../sys/sysTypes";
import {
  BacSiTraCuuPhanHoi,
  BanBoSungPhanHoi,
  BenhAnChiTietPhanHoi,
  BenhAnTraCuuMuonPhanHoi,
  BienBanGiaoCaPhanHoi,
  CanhBaoPhanHoi,
  CapChamSoc,
  CaTruc,
  ChanDoanPhanHoi,
  ChiDinhClsPhanHoi,
  DichVuPhanHoi,
  DonThuocPhanHoi,
  GiayChuyenTuyenPhanHoi,
  GiayRaVienPhanHoi,
  GoiYIcdPhanHoi,
  HoiChanPhanHoi,
  HoSoKhanCapTraCuuPhanHoi,
  Icd10PhanHoi,
  KetQuaClsPhanHoi,
  LanThucHienYLenhPhanHoi,
  LoaiCanhBao,
  LoaiChanDoan,
  LoaiChiDinh,
  LoaiLuotKham,
  LoaiYLenh,
  LuotKhamHoSoChiTietPhanHoi,
  LuotKhamTomTatPhanHoi,
  NguoiBenhTomTatPhanHoi,
  PhieuChamSocPhanHoi,
  PhieuMuonPhanHoi,
  PhienBanBenhAnPhanHoi,
  QuyenKhanCapPhanHoi,
  SinhHieuPhanHoi,
  ThongBaoCanhBaoPhanHoi,
  ThuocTraCuuPhanHoi,
  TrangThaiBenhAn,
  TrangThaiCanhBao,
  TrangThaiChiDinh,
  TrangThaiLuotKham,
  TrangThaiPhieuMuon,
  YLenhPhanHoi,
  YeuCauNhapVienPhanHoi,
} from "./emrTypes";

/**
 * Người thực hiện: Trần Duy Hiếu
 * Mục đích: Tầng gọi REST API của module EMR bao quát đủ 36 Use Case và các tra cứu tích hợp PAT/PHA/SYS
 */

function toQuery(
  params: Record<string, string | number | boolean | undefined | null>,
): string {
  const qs = new URLSearchParams();
  for (const [k, v] of Object.entries(params)) {
    if (v !== undefined && v !== null && v !== "") {
      qs.set(k, String(v));
    }
  }
  const s = qs.toString();
  return s ? `?${s}` : "";
}

export const emrApi = {
  traCuuNguoiBenh(
    tuKhoa = "",
    trang = 0,
    kichThuoc = 10,
  ): Promise<TrangPhanHoi<NguoiBenhTomTatPhanHoi>> {
    return apiRequest(
      `/api/emr/nguoi-benh${toQuery({ tuKhoa, trang, kichThuoc })}`,
    );
  },

  traCuuBacSi(
    tuKhoa = "",
    khoaId?: string,
    trang = 0,
    kichThuoc = 10,
  ): Promise<TrangPhanHoi<BacSiTraCuuPhanHoi>> {
    return apiRequest(
      `/api/emr/bac-si${toQuery({ tuKhoa, khoaId, trang, kichThuoc })}`,
    );
  },

  traCuuIcd10(
    tuKhoa = "",
    trang = 0,
    kichThuoc = 15,
  ): Promise<TrangPhanHoi<Icd10PhanHoi>> {
    return apiRequest(`/api/emr/icd10${toQuery({ tuKhoa, trang, kichThuoc })}`);
  },

  traCuuDichVu(
    tuKhoa = "",
    trang = 0,
    kichThuoc = 10,
  ): Promise<TrangPhanHoi<DichVuPhanHoi>> {
    return apiRequest(
      `/api/emr/dich-vu${toQuery({ tuKhoa, trang, kichThuoc })}`,
    );
  },

  traCuuThuoc(
    tuKhoa = "",
    trang = 0,
    kichThuoc = 10,
  ): Promise<TrangPhanHoi<ThuocTraCuuPhanHoi>> {
    return apiRequest(`/api/emr/thuoc${toQuery({ tuKhoa, trang, kichThuoc })}`);
  },

  danhSachLuotKham(params: {
    tuKhoa?: string;
    khoaId?: string;
    loai?: LoaiLuotKham | "";
    trangThai?: TrangThaiLuotKham | "";
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<LuotKhamTomTatPhanHoi>> {
    return apiRequest(`/api/emr/luot-kham${toQuery(params)}`);
  },

  moLuotKham(payload: {
    nguoiBenhId: string;
    khoaPhongId: string;
    bacSiPhuTrachId: string;
    loaiLuotKham: LoaiLuotKham;
    lyDoDenKham: string;
    moPhongLoiBhytVneId?: boolean;
  }): Promise<LuotKhamTomTatPhanHoi> {
    return apiRequest("/api/emr/luot-kham", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  lichSuKhamNguoiBenh(nguoiBenhId: string): Promise<LuotKhamTomTatPhanHoi[]> {
    return apiRequest(`/api/emr/nguoi-benh/${nguoiBenhId}/lich-su`);
  },

  chiTietLuotKham(id: string): Promise<LuotKhamHoSoChiTietPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${id}`);
  },

  capNhatTrangThaiLuotKham(
    id: string,
    trangThaiMoi: TrangThaiLuotKham,
    lyDoHuy?: string,
    phienBan?: number,
  ): Promise<LuotKhamTomTatPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${id}/trang-thai`, {
      method: "PATCH",
      body: JSON.stringify({ trangThaiMoi, lyDoHuy, phienBan }),
    });
  },

  ghiSinhHieu(
    luotKhamId: string,
    payload: {
      mach?: number;
      nhietDo?: number;
      huyetApTamThu?: number;
      huyetApTamTruong?: number;
      nhipTho?: number;
      spO2?: number;
      canNang?: number;
      chieuCao?: number;
      nguon?: "NHAP_TAY" | "THIET_BI";
      thayTheSinhHieuId?: string;
      lyDoNhapLai?: string;
    },
  ): Promise<SinhHieuPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/sinh-hieu`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  luuBenhSu(
    luotKhamId: string,
    payload: {
      lyDoVaoVien?: string;
      benhSu: string;
      tienSuBanThan?: string;
      tienSuGiaDinh?: string;
      khamToanThan?: string;
      khamBoPhan?: string;
      tomTatLamSang?: string;
    },
  ): Promise<PhienBanBenhAnPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/benh-su`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  ghiChanDoan(
    luotKhamId: string,
    payload: { icd10Id: string; loaiChanDoan: LoaiChanDoan; ghiChu?: string },
  ): Promise<ChanDoanPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/chan-doan`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  xacNhanChanDoan(chanDoanId: string): Promise<ChanDoanPhanHoi> {
    return apiRequest(`/api/emr/chan-doan/${chanDoanId}/xac-nhan`, {
      method: "POST",
    });
  },

  goiYIcd(
    luotKhamId: string,
    vanBanLamSang: string,
  ): Promise<GoiYIcdPhanHoi[]> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/goi-y-icd`, {
      method: "POST",
      body: JSON.stringify({ vanBanLamSang }),
    });
  },

  chonGoiYIcd(goiYId: string): Promise<ChanDoanPhanHoi> {
    return apiRequest(`/api/emr/goi-y-icd/${goiYId}/chon`, { method: "POST" });
  },

  ketThucLuotKham(
    luotKhamId: string,
    payload: { ketLuan: string; henTaiKham?: string },
  ): Promise<LuotKhamTomTatPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/ket-thuc`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  taoChiDinhCls(
    luotKhamId: string,
    payload: {
      dichVuId: string;
      khoaThucHienId: string;
      loaiChiDinh: LoaiChiDinh;
      guiNgay: boolean;
      moPhongLoiKetNoi?: boolean;
    },
  ): Promise<ChiDinhClsPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/chi-dinh-cls`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  chuyenFallbackChiDinh(chiDinhId: string): Promise<ChiDinhClsPhanHoi> {
    return apiRequest(`/api/emr/chi-dinh/${chiDinhId}/fallback`, {
      method: "POST",
    });
  },

  huyChiDinhCls(
    chiDinhId: string,
    lyDoHuy: string,
  ): Promise<ChiDinhClsPhanHoi> {
    return apiRequest(`/api/emr/chi-dinh/${chiDinhId}/huy`, {
      method: "POST",
      body: JSON.stringify({ lyDoHuy }),
    });
  },

  hangDoiCls(
    trangThai?: TrangThaiChiDinh | "",
    trang = 0,
    kichThuoc = 15,
  ): Promise<TrangPhanHoi<ChiDinhClsPhanHoi>> {
    return apiRequest(
      `/api/emr/chi-dinh/hang-doi${toQuery({ trangThai, trang, kichThuoc })}`,
    );
  },

  capNhatTienDoCls(
    chiDinhId: string,
    trangThaiMoi: TrangThaiChiDinh,
  ): Promise<ChiDinhClsPhanHoi> {
    return apiRequest(`/api/emr/chi-dinh/${chiDinhId}/tien-do`, {
      method: "PATCH",
      body: JSON.stringify({ trangThaiMoi }),
    });
  },

  traKetQuaCls(
    chiDinhId: string,
    payload: {
      chiSo?: Record<string, unknown>;
      ketLuan: string;
      nguon?: "NHAP_TAY" | "LIS";
      ketQuaNguyKich: boolean;
      chiSoNguyKich?: string;
      nguongNguyKich?: string;
      lyDoSua?: string;
      moPhongLoiKetNoi?: boolean;
    },
  ): Promise<KetQuaClsPhanHoi> {
    return apiRequest(`/api/emr/chi-dinh/${chiDinhId}/ket-qua`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  xemKetQuaCls(luotKhamId: string): Promise<KetQuaClsPhanHoi[]> {
    return apiRequest(
      `/api/emr/luot-kham/${luotKhamId}/ket-qua?danhDauDaDoc=true`,
    );
  },

  danhSachCanhBao(
    loai?: LoaiCanhBao | "",
    trangThai?: TrangThaiCanhBao | "",
  ): Promise<CanhBaoPhanHoi[]> {
    return apiRequest(`/api/emr/canh-bao${toQuery({ loai, trangThai })}`);
  },

  danhSachThongBaoCanhBao(): Promise<ThongBaoCanhBaoPhanHoi[]> {
    return apiRequest("/api/emr/canh-bao/thong-bao");
  },

  danhDauDaDocThongBao(id: string): Promise<ThongBaoCanhBaoPhanHoi> {
    return apiRequest(`/api/emr/canh-bao/thong-bao/${id}/da-doc`, {
      method: "POST",
    });
  },

  xacNhanCanhBaoKetQua(
    canhBaoId: string,
    huongXuTriKetQua: string,
  ): Promise<CanhBaoPhanHoi> {
    return apiRequest(`/api/emr/canh-bao/${canhBaoId}/xac-nhan`, {
      method: "POST",
      body: JSON.stringify({ huongXuTriKetQua }),
    });
  },

  xuLyCanhBaoSinhHieu(
    canhBaoId: string,
    cachXuLySinhHieu: string,
    daBaoBacSiTruc = true,
  ): Promise<CanhBaoPhanHoi> {
    return apiRequest(`/api/emr/canh-bao/${canhBaoId}/xu-ly`, {
      method: "POST",
      body: JSON.stringify({ cachXuLySinhHieu, daBaoBacSiTruc }),
    });
  },

  lapDonThuoc(
    luotKhamId: string,
    danhSachThuoc: Array<{
      thuocId: string;
      lieuMoiLan: string;
      soLanMoiNgay: number;
      soNgay: number;
      cachDung: string;
      soLuong: number;
      lyDoGiuDiUng?: string;
    }>,
  ): Promise<DonThuocPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/don-thuoc`, {
      method: "POST",
      body: JSON.stringify({ danhSachThuoc }),
    });
  },

  phatHanhDonThuoc(
    donThuocId: string,
    matKhauXacNhan: string,
    options?: { moPhongLoiLienThong?: boolean; dungFallbackThuCong?: boolean },
  ): Promise<DonThuocPhanHoi> {
    return apiRequest(`/api/emr/don-thuoc/${donThuocId}/phat-hanh`, {
      method: "POST",
      body: JSON.stringify({
        matKhauXacNhan,
        moPhongLoiLienThong: options?.moPhongLoiLienThong,
        dungFallbackThuCong: options?.dungFallbackThuCong,
      }),
    });
  },

  huyDonThuoc(donThuocId: string, lyDoHuy: string): Promise<DonThuocPhanHoi> {
    return apiRequest(`/api/emr/don-thuoc/${donThuocId}/huy`, {
      method: "POST",
      body: JSON.stringify({ lyDoHuy }),
    });
  },

  chiDinhNhapVien(
    luotKhamId: string,
    payload: {
      khoaNoiTruId: string;
      mucDo: "THUONG" | "UU_TIEN" | "CAP_CUU";
      chanDoanSoBo: string;
    },
  ): Promise<YeuCauNhapVienPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/nhap-vien`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  tiepNhanNhapVien(yeuCauId: string): Promise<YeuCauNhapVienPhanHoi> {
    return apiRequest(`/api/emr/nhap-vien/${yeuCauId}/tiep-nhan`, {
      method: "POST",
    });
  },

  raYLenh(
    luotKhamId: string,
    payload: {
      loaiYLenh: LoaiYLenh;
      thuocId?: string;
      noiDung: string;
      tanSuat: string;
      dienBien?: string;
      soLanDuKien: number;
      khoangCachGio: number;
      kyNgay: boolean;
    },
  ): Promise<YLenhPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/y-lenh`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  xacNhanYLenh(
    lanThucHienId: string,
    daThucHien: boolean,
    lyDoKhongThucHien?: string,
  ): Promise<LanThucHienYLenhPhanHoi> {
    return apiRequest(`/api/emr/lan-thuc-hien/${lanThucHienId}/xac-nhan`, {
      method: "POST",
      body: JSON.stringify({ daThucHien, lyDoKhongThucHien }),
    });
  },

  taoHoiChan(
    luotKhamId: string,
    payload: {
      lyDoHoiChan: string;
      thanhPhan?: string;
      ketLuan?: string;
      huongXuTri?: string;
      kyKetLuan: boolean;
    },
  ): Promise<HoiChanPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/hoi-chan`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  ghiPhieuChamSoc(
    luotKhamId: string,
    payload: {
      capChamSoc: CapChamSoc;
      nhanDinh: string;
      canThiep: string;
      danhGia: string;
    },
  ): Promise<PhieuChamSocPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/phieu-cham-soc`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  danhSachGiaoCa(khoaId?: string): Promise<BienBanGiaoCaPhanHoi[]> {
    return apiRequest(`/api/emr/giao-ca${toQuery({ khoaId })}`);
  },

  lapGiaoCa(payload: {
    khoaPhongId: string;
    caTruc: CaTruc;
    ngay?: string;
    guiBanGiao: boolean;
    danhSachNguoiBenh: Array<{
      luotKhamId: string;
      tinhTrang?: string;
      luuY?: string;
      canHoiLai: boolean;
    }>;
  }): Promise<BienBanGiaoCaPhanHoi> {
    return apiRequest("/api/emr/giao-ca", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  nhanGiaoCa(id: string): Promise<BienBanGiaoCaPhanHoi> {
    return apiRequest(`/api/emr/giao-ca/${id}/nhan`, { method: "POST" });
  },

  lapGiayRaVien(
    luotKhamId: string,
    payload: {
      ngayRaVien?: string;
      chanDoanRaVien: string;
      tomTatBenhAn: string;
      phuongPhapDieuTri: string;
      loiDan?: string;
      kyPhatHanh: boolean;
      matKhauXacNhan?: string;
    },
  ): Promise<GiayRaVienPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/giay-ra-vien`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  lapGiayChuyenTuyen(
    luotKhamId: string,
    payload: {
      noiChuyenDen: string;
      lyDoChuyen: string;
      tinhTrangKhiChuyen?: string;
      phuongTien?: string;
      trinhDuyetNgay: boolean;
    },
  ): Promise<GiayChuyenTuyenPhanHoi> {
    return apiRequest(`/api/emr/luot-kham/${luotKhamId}/giay-chuyen-tuyen`, {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  duyetGiayChuyenTuyen(
    id: string,
    pheDuyet = true,
  ): Promise<GiayChuyenTuyenPhanHoi> {
    return apiRequest(
      `/api/emr/giay-chuyen-tuyen/${id}/duyet?pheDuyet=${pheDuyet}`,
      { method: "POST" },
    );
  },

  danhSachBenhAn(
    trangThai?: TrangThaiBenhAn | "",
    trang = 0,
    kichThuoc = 12,
  ): Promise<TrangPhanHoi<BenhAnChiTietPhanHoi>> {
    return apiRequest(
      `/api/emr/benh-an${toQuery({ trangThai, trang, kichThuoc })}`,
    );
  },

  trinhKyBenhAn(
    benhAnId: string,
    matKhauXacNhan: string,
    phienBan?: number,
  ): Promise<BenhAnChiTietPhanHoi> {
    return apiRequest(`/api/emr/benh-an/${benhAnId}/trinh-ky`, {
      method: "POST",
      body: JSON.stringify({ pheDuyet: true, matKhauXacNhan, phienBan }),
    });
  },

  duyetKhoaBenhAn(
    benhAnId: string,
    pheDuyet: boolean,
    matKhauXacNhan: string,
    yKienTraLai?: string,
    phienBan?: number,
  ): Promise<BenhAnChiTietPhanHoi> {
    return apiRequest(`/api/emr/benh-an/${benhAnId}/khoa`, {
      method: "POST",
      body: JSON.stringify({ pheDuyet, yKienTraLai, matKhauXacNhan, phienBan }),
    });
  },

  lapBanBoSung(
    benhAnId: string,
    noiDung: string,
    lyDo: string,
  ): Promise<BanBoSungPhanHoi> {
    return apiRequest(`/api/emr/benh-an/${benhAnId}/ban-bo-sung`, {
      method: "POST",
      body: JSON.stringify({ noiDung, lyDo }),
    });
  },

  xacNhanBanBoSung(
    banBoSungId: string,
    pheDuyet: boolean,
    lyDoTuChoi?: string,
  ): Promise<BanBoSungPhanHoi> {
    return apiRequest(`/api/emr/ban-bo-sung/${banBoSungId}/xac-nhan`, {
      method: "POST",
      body: JSON.stringify({ pheDuyet, lyDoTuChoi }),
    });
  },

  danhSachPhieuMuon(
    trangThai?: TrangThaiPhieuMuon | "",
    trang = 0,
    kichThuoc = 12,
  ): Promise<TrangPhanHoi<PhieuMuonPhanHoi>> {
    return apiRequest(
      `/api/emr/phieu-muon${toQuery({ trangThai, trang, kichThuoc })}`,
    );
  },

  taoPhieuMuon(
    benhAnId: string,
    lyDoMuon: string,
    hanTraDeNghi?: string,
  ): Promise<PhieuMuonPhanHoi> {
    return apiRequest("/api/emr/phieu-muon", {
      method: "POST",
      body: JSON.stringify({ benhAnId, lyDoMuon, hanTraDeNghi }),
    });
  },

  xuLyPhieuMuon(
    id: string,
    trangThaiMoi: TrangThaiPhieuMuon,
    hanTra?: string,
    lyDoTuChoi?: string,
  ): Promise<PhieuMuonPhanHoi> {
    return apiRequest(
      `/api/emr/phieu-muon/${id}/xu-ly${toQuery({ trangThaiMoi, hanTra, lyDoTuChoi })}`,
      { method: "POST" },
    );
  },

  deNghiGiaHanPhieuMuon(
    id: string,
    hanTraMoi: string,
    lyDo: string,
  ): Promise<PhieuMuonPhanHoi> {
    return apiRequest(`/api/emr/phieu-muon/${id}/gia-han`, {
      method: "POST",
      body: JSON.stringify({ hanTraMoi, lyDo }),
    });
  },

  xuLyGiaHanPhieuMuon(
    id: string,
    pheDuyet: boolean,
    lyDoTuChoi?: string,
  ): Promise<PhieuMuonPhanHoi> {
    return apiRequest(
      `/api/emr/phieu-muon/${id}/gia-han/xu-ly${toQuery({ pheDuyet, lyDoTuChoi })}`,
      { method: "POST" },
    );
  },

  danhSachKhanCap(): Promise<QuyenKhanCapPhanHoi[]> {
    return apiRequest("/api/emr/quyen-khan-cap");
  },

  timHoSoKhanCap(
    tuKhoa: string,
    trang = 0,
    kichThuoc = 10,
  ): Promise<TrangPhanHoi<HoSoKhanCapTraCuuPhanHoi>> {
    return apiRequest(
      `/api/emr/quyen-khan-cap/tim-ho-so${toQuery({ tuKhoa, trang, kichThuoc })}`,
    );
  },

  traCuuBenhAnMuon(
    tuKhoa = "",
    trang = 0,
    kichThuoc = 10,
  ): Promise<TrangPhanHoi<BenhAnTraCuuMuonPhanHoi>> {
    return apiRequest(
      `/api/emr/benh-an/tra-cuu-muon${toQuery({ tuKhoa, trang, kichThuoc })}`,
    );
  },

  moHoSoKhanCap(
    luotKhamId: string,
    lyDo: string,
    matKhauXacNhan: string,
  ): Promise<QuyenKhanCapPhanHoi> {
    return apiRequest("/api/emr/quyen-khan-cap", {
      method: "POST",
      body: JSON.stringify({ luotKhamId, lyDo, matKhauXacNhan }),
    });
  },

  hauKiemKhanCap(id: string): Promise<QuyenKhanCapPhanHoi> {
    return apiRequest(`/api/emr/quyen-khan-cap/${id}/hau-kiem`, {
      method: "POST",
    });
  },

  nhatKyTruyCapEmr(params: {
    maDoiTuong?: string;
    trang?: number;
    kichThuoc?: number;
  }): Promise<TrangPhanHoi<NhatKyPhanHoi>> {
    return apiRequest(`/api/emr/nhat-ky-truy-cap${toQuery(params)}`);
  },
};
