package com.utc.smartapartment.ultils.Excel;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.function.BiConsumer;

public class BaseExport<T> {

    private final  XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private final  List<T> listData;
    private final String sheetName;
    private final String[] headers;
    private final BiConsumer<T, RowWriter> rowMapper;

    public BaseExport(List<T> data, String sheetName, String[] headers, BiConsumer<T, RowWriter> rowMapper) {
        this.listData = data;
        this.sheetName = sheetName;
        this.headers = headers;
        this.rowMapper = rowMapper;
        workbook = new XSSFWorkbook();
    }


    private void writeHeaderLine() {
        sheet = workbook.createSheet(sheetName != null && !sheetName.isBlank() ? sheetName : "Report_" + LocalDate.now());

        Row row = sheet.createRow(0);

        CellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);

        style.setFillForegroundColor(IndexedColors.GREY_80_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private void createCell(Row row, int columnCount, Object value, CellStyle style) {
        sheet.autoSizeColumn(columnCount);
        Cell cell = row.createCell(columnCount);
        if (value instanceof Integer) {
            cell.setCellValue((Integer) value);
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        }else {
            cell.setCellValue((String) value);
        }
        cell.setCellStyle(style);
    }

    private void writeDataLines() {
        int rowCount = 1;

        CellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);

        RowWriter writer = new RowWriter(sheet, style);
        if (listData != null) {
            for (T item : listData) {
                Row row = sheet.createRow(rowCount++);
                writer.setRow(row);
                rowMapper.accept(item, writer);
            }
        }

        for (int i = 0; i < headers.length; i++) {
            try {
                sheet.autoSizeColumn(i);
                int currentWidth = sheet.getColumnWidth(i);
                sheet.setColumnWidth(i, Math.min(256 * 60, currentWidth + 1024));
            } catch (Throwable ignored) {
                sheet.setColumnWidth(i, 20 * 256);
            }
        }
    }

    public void export(HttpServletResponse response, String fileName) throws IOException {
        writeHeaderLine();
        writeDataLines();

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + ".xlsx\"; filename*=UTF-8''" + encodedFileName + ".xlsx");
        
        try (ServletOutputStream outputStream = response.getOutputStream()) {
            workbook.write(outputStream);
            outputStream.flush();
        } finally {
            try {
                workbook.close();
            } catch (Exception ignored) {
            }
        }
    }

    public static class RowWriter {
        private final XSSFSheet sheet;
        private final CellStyle defaultStyle;
        private Row row;
        private int currentColumn = 0;
        public RowWriter(XSSFSheet sheet, CellStyle defaultStyle) {
            this.sheet = sheet;
            this.defaultStyle = defaultStyle;
        }
        public void setRow(Row row) {
            this.row = row;
            this.currentColumn = 0;
        }
        public void addCell(Object value) {
            Cell cell = row.createCell(currentColumn++);
            cell.setCellStyle(defaultStyle);
            if (value == null) {
                cell.setCellValue("");
            } else if (value instanceof Number) {
                cell.setCellValue(((Number) value).doubleValue());
            } else if (value instanceof Boolean) {
                cell.setCellValue((Boolean) value);
            } else if (value instanceof LocalDate) {
                cell.setCellValue(((LocalDate) value).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            } else if (value instanceof LocalDateTime) {
                cell.setCellValue(((LocalDateTime) value).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            } else {
                cell.setCellValue(value.toString());
            }
        }
    }

}
