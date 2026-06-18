package com.vuhuukhanh.qlsp.service;

import com.vuhuukhanh.qlsp.dto.category.CategoryResponse;
import com.vuhuukhanh.qlsp.dto.product.ProductResponse;
import com.vuhuukhanh.qlsp.exception.AppException;
import com.vuhuukhanh.qlsp.exception.ErrorCode;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public byte[] exportCategories(List<CategoryResponse> categories) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Categories");
            writeHeader(workbook, sheet, "ID", "Ten", "Ma", "Mo ta", "Ngay tao", "Ngay sua", "Nguoi tao", "Nguoi sua");
            int rowIndex = 1;
            for (CategoryResponse category : categories) {
                Row row = sheet.createRow(rowIndex++);
                write(row, 0, category.getId());
                write(row, 1, category.getName());
                write(row, 2, category.getCategoryCode());
                write(row, 3, category.getDescription());
                write(row, 4, format(category.getCreatedDate()));
                write(row, 5, format(category.getModifiedDate()));
                write(row, 6, category.getCreatedBy());
                write(row, 7, category.getModifiedBy());
            }
            autoSize(sheet, 8);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new AppException(ErrorCode.EXPORT_FAILED, "categories");
        }
    }

    public byte[] exportProducts(List<ProductResponse> products) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Products");
            writeHeader(workbook, sheet, "ID", "Ten", "Ma", "Gia", "So luong", "Ngay tao", "Ngay sua", "Danh muc");
            int rowIndex = 1;
            for (ProductResponse product : products) {
                Row row = sheet.createRow(rowIndex++);
                write(row, 0, product.getId());
                write(row, 1, product.getName());
                write(row, 2, product.getProductCode());
                write(row, 3, product.getPrice());
                write(row, 4, product.getQuantity());
                write(row, 5, format(product.getCreatedDate()));
                write(row, 6, format(product.getModifiedDate()));
                write(row, 7, product.getCategories());
            }
            autoSize(sheet, 8);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new AppException(ErrorCode.EXPORT_FAILED, "products");
        }
    }

    private void writeHeader(Workbook workbook, Sheet sheet, String... headers) {
        Font font = workbook.createFont();
        font.setBold(true);
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        Row row = sheet.createRow(0);
        for (int index = 0; index < headers.length; index++) {
            Cell cell = row.createCell(index);
            cell.setCellValue(headers[index]);
            cell.setCellStyle(style);
        }
    }

    private void write(Row row, int index, Object value) {
        Cell cell = row.createCell(index);
        if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
        } else {
            cell.setCellValue(value == null ? "" : value.toString());
        }
    }

    private void autoSize(Sheet sheet, int columns) {
        for (int index = 0; index < columns; index++) {
            sheet.autoSizeColumn(index);
        }
    }

    private String format(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_FORMATTER);
    }
}
