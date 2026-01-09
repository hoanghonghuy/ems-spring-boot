package com.globits.service;

import com.globits.dto.ApiResponse;
import com.globits.dto.EmployeeDTO;
import com.globits.entity.Commune;
import com.globits.entity.District;
import com.globits.entity.Province;
import com.globits.repository.CommuneRepository;
import com.globits.repository.DistrictRepository;
import com.globits.repository.ProvinceRepository;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class EmployeeImportService {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private DistrictRepository districtRepository;

    @Autowired
    private CommuneRepository communeRepository;

    // Import danh sách nhân viên từ file Excel với transaction rollback.
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> importEmployeesFromExcel(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream();
             XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            XSSFSheet sheet = workbook.getSheetAt(0); // Lấy sheet đầu tiên trong Excel

            List<EmployeeDTO> employeesToCreate = new ArrayList<>();
            Iterator<Row> rowIterator = sheet.iterator();

            // Bỏ qua dòng tiêu đề
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }

            int rowNumber = 1; // Bắt đầu đếm từ dòng dữ liệu đầu tiên
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                rowNumber++; // Tăng số dòng để báo lỗi chính xác

                EmployeeDTO dto = new EmployeeDTO();

                // Đọc dữ liệu từ các cột trong file Excel và gán vào EmployeeDTO
                dto.setCode(getCellValueAsString(row.getCell(0)));
                dto.setName(getCellValueAsString(row.getCell(1)));
                dto.setEmail(getCellValueAsString(row.getCell(2)));
                dto.setPhone(getCellValueAsString(row.getCell(3)));

                // Xử lý trường tuổi
                String ageStr = getCellValueAsString(row.getCell(4));
                if (ageStr != null && !ageStr.isEmpty()) {
                    try {
                        dto.setAge(Integer.parseInt(ageStr));
                    } catch (NumberFormatException e) {
                        return createErrorResponse("Row " + rowNumber + ": Invalid age.");
                    }
                }

                // Lấy mã của Tỉnh, Huyện, Xã từ file Excel
                String provinceCode = getCellValueAsString(row.getCell(5));
                String districtCode = getCellValueAsString(row.getCell(6));
                String communeCode = getCellValueAsString(row.getCell(7));

                // Chuyển mã Tỉnh thành ID
                Province province = provinceRepository.findByCode(provinceCode).orElse(null);
                if (province == null) {
                    return createErrorResponse("Row " + rowNumber + ": Province code '" + provinceCode + "' does not exist.");
                }
                dto.setProvinceId(province.getId());

                // Chuyển mã Huyện thành ID
                District district = districtRepository.findByCode(districtCode).orElse(null);
                if (district == null) {
                    return createErrorResponse("Row " + rowNumber + ": District code '" + districtCode + "' does not exist.");
                }
                dto.setDistrictId(district.getId());

                // Chuyển mã Xã thành ID
                Commune commune = communeRepository.findByCode(communeCode).orElse(null);
                if (commune == null) {
                    return createErrorResponse("Row " + rowNumber + ": Commune code '" + communeCode + "' does not exist.");
                }
                dto.setCommuneId(commune.getId());

                // Kiểm tra mối quan hệ logic giữa Tỉnh, Huyện, Xã
                if (district.getProvince() == null || !district.getProvince().getId().equals(province.getId())) {
                    return createErrorResponse("Row " + rowNumber + ": District '" + districtCode + "' does not belong to province '" + provinceCode + "'.");
                }
                if (commune.getDistrict() == null || !commune.getDistrict().getId().equals(district.getId())) {
                    return createErrorResponse("Row " + rowNumber + ": Commune '" + communeCode + "' does not belong to district '" + districtCode + "'.");
                }

                // Validate dữ liệu nhân viên
                String validationError = employeeService.validateEmployeeForImport(dto);
                if (validationError != null) {
                    return createErrorResponse("Row " + rowNumber + ": " + validationError);
                }

                // Kiểm tra trùng lặp trong cùng file (code/email) trước khi thêm vào batch
                boolean duplicateCodeInBatch = employeesToCreate.stream()
                        .anyMatch(e -> e.getCode() != null && e.getCode().equals(dto.getCode()));
                if (duplicateCodeInBatch) {
                    return createErrorResponse("Row " + rowNumber + ": Employee code is duplicated within the import file.");
                }
                boolean duplicateEmailInBatch = employeesToCreate.stream()
                        .anyMatch(e -> e.getEmail() != null && e.getEmail().equals(dto.getEmail()));
                if (duplicateEmailInBatch) {
                    return createErrorResponse("Row " + rowNumber + ": Employee email is duplicated within the import file.");
                }

                // Nếu dòng này hợp lệ, thêm vào danh sách chờ để lưu
                employeesToCreate.add(dto);
            }

            // Lưu tất cả nhân viên vào database (kiểm tra errorCode sau mỗi lần lưu)
            for (EmployeeDTO dto : employeesToCreate) {
                ApiResponse<EmployeeDTO> saveResult = employeeService.createEmployee(dto);
                if (saveResult.getErrorCode() != null) {
                    return createErrorResponse("Failed to save employee with code " + dto.getCode() + ": " + saveResult.getErrorMessage());
                }
            }

            // Trả về thông báo thành công
            ApiResponse<String> response = new ApiResponse<>();
            response.setData("Successfully imported " + employeesToCreate.size() + " employees.");
            return response;

        } catch (Exception e) {
            // Trigger rollback
            throw new RuntimeException("Error processing Excel file: " + e.getMessage());
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            return cell.getStringCellValue().trim();
        } catch (Exception e1) {
            try {
                double num = cell.getNumericCellValue();
                if (num == Math.floor(num)) {
                    return String.valueOf((long) num);
                } else {
                    return String.valueOf(num);
                }
            } catch (Exception e2) {
                try {
                    return String.valueOf(cell.getBooleanCellValue());
                } catch (Exception e3) {
                    return null;
                }
            }
        }
    }

    private ApiResponse<?> createErrorResponse(String message) {
        ApiResponse<?> response = new ApiResponse<>();
        response.setErrorCode("400");
        response.setErrorMessage(message);
        return response;
    }
}
