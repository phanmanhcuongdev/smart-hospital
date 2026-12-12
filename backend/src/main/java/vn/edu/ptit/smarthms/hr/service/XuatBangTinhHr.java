package vn.edu.ptit.smarthms.hr.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Người thực hiện: Trần Hoàng Nam
 * Mục đích: Tiện ích dựng tệp CSV/XLSX dùng chung cho xuất báo cáo nhân lực và danh sách nhân viên HR
 */
final class XuatBangTinhHr {

    private XuatBangTinhHr() {}

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Dựng CSV UTF-8 có BOM, bọc mọi ô trong dấu nháy kép và khử ký tự mở đầu công thức
     */
    static byte[] taoCsv(List<String[]> dong) {
        StringBuilder sb = new StringBuilder("\uFEFF");
        for (String[] cot : dong) {
            for (int c = 0; c < cot.length; c++) {
                if (c > 0) {
                    sb.append(',');
                }
                sb.append('"').append(escapeCsv(cot[c])).append('"');
            }
            sb.append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Sinh tệp XLSX tối thiểu chuẩn OOXML bằng java.util.zip, cột cotSo (nếu >= 0) ghi dạng số trừ dòng tiêu đề
     */
    static byte[] taoXlsx(List<String[]> dong, String tenSheet, int cotSo) {
        StringBuilder sheet = new StringBuilder();
        sheet.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sheet.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        sheet.append("<sheetData>");
        for (int r = 0; r < dong.size(); r++) {
            sheet.append("<row r=\"").append(r + 1).append("\">");
            String[] cot = dong.get(r);
            for (int c = 0; c < cot.length; c++) {
                String o = tenCot(c) + (r + 1);
                if (c == cotSo && r > 0) {
                    sheet.append("<c r=\"").append(o).append("\"><v>").append(cot[c]).append("</v></c>");
                } else {
                    sheet.append("<c r=\"").append(o).append("\" t=\"inlineStr\"><is><t>")
                        .append(escapeXml(cot[c])).append("</t></is></c>");
                }
            }
            sheet.append("</row>");
        }
        sheet.append("</sheetData></worksheet>");
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ZipOutputStream zip = new ZipOutputStream(baos, StandardCharsets.UTF_8)) {
                ghiZip(zip, "[Content_Types].xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                        + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                        + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                        + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                        + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                        + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                        + "</Types>");
                ghiZip(zip, "_rels/.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                        + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                        + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                        + "</Relationships>");
                ghiZip(zip, "xl/workbook.xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                        + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\""
                        + " xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                        + "<sheets><sheet name=\"" + escapeXml(tenSheet) + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>");
                ghiZip(zip, "xl/_rels/workbook.xml.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                        + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                        + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                        + "</Relationships>");
                ghiZip(zip, "xl/worksheets/sheet1.xml", sheet.toString());
            }
            return baos.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Không tạo được tệp XLSX xuất dữ liệu HR.", e);
        }
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Escape ô CSV và khử ký tự mở đầu công thức khi mở bằng Excel
     */
    static String escapeCsv(String value) {
        String v = value == null ? "" : value;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return v.replace("\"", "\"\"");
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Ghi một phần XML vào gói ZIP của tệp XLSX
     */
    private static void ghiZip(ZipOutputStream zip, String ten, String noiDung) throws IOException {
        zip.putNextEntry(new ZipEntry(ten));
        zip.write(noiDung.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Escape ký tự đặc biệt XML và khử ký tự mở đầu công thức trong ô XLSX
     */
    private static String escapeXml(String value) {
        String v = value == null ? "" : value;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&apos;");
    }

    /**
     * Người thực hiện: Trần Hoàng Nam
     * Mục đích: Đổi chỉ số cột 0-based thành tên cột Excel (A, B, ..., Z, AA, ...)
     */
    private static String tenCot(int chiSo) {
        StringBuilder sb = new StringBuilder();
        int n = chiSo;
        do {
            sb.insert(0, (char) ('A' + n % 26));
            n = n / 26 - 1;
        } while (n >= 0);
        return sb.toString();
    }
}
