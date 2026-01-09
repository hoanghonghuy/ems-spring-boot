package com.globits.service;

import com.globits.dto.EmployeeDTO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ExcelExportService {

    public static final String[] HEADERS = {"STT", "Mã", "Tên", "Email", "Phone", "Age"};
    public static final String SHEET_NAME = "Employees";

    // Xuất danh sách nhân viên ra file Excel
    public ByteArrayInputStream exportEmployeesToExcel(List<EmployeeDTO> employees) throws IOException {
        // 1. Tạo một Workbook mới
        try (XSSFWorkbook workbook = new XSSFWorkbook(); 
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            // 2. Tạo một Sheet
            XSSFSheet sheet = workbook.createSheet(SHEET_NAME);

            // 3. Tạo hàng tiêu đề (Header Row)
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
            }

            // 4. Tạo các hàng dữ liệu (Data Rows)
            int rowIndex = 1;
            for (EmployeeDTO employee : employees) {
                Row dataRow = sheet.createRow(rowIndex++);

                dataRow.createCell(0).setCellValue(rowIndex - 1); // STT
                dataRow.createCell(1).setCellValue(employee.getCode()); // Mã
                dataRow.createCell(2).setCellValue(employee.getName()); // Tên
                dataRow.createCell(3).setCellValue(employee.getEmail()); // Email
                dataRow.createCell(4).setCellValue(employee.getPhone()); // Phone
                dataRow.createCell(5).setCellValue(employee.getAge() != null ? employee.getAge() : 0); // Age
            }

            // 5. Ghi workbook vào ByteArrayOutputStream
            workbook.write(out);

            // 6. Trả về một ByteArrayInputStream từ nội dung của ByteArrayOutputStream
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}