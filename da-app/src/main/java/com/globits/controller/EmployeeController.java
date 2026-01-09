package com.globits.controller;

import java.io.IOException;
import java.util.List;
import java.io.InputStream;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globits.dto.EmployeeDTO;
import com.globits.dto.EmployeeSearchDTO;
import com.globits.dto.ApiResponse;
import com.globits.service.EmployeeService;
import com.globits.service.EmployeeImportService;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeImportService employeeImportService;

    @GetMapping
    public ResponseEntity<List<EmployeeDTO>> getAllEmployees() {
        List<EmployeeDTO> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeDTO>> createEmployee(@RequestBody EmployeeDTO employeeDTO) {
        ApiResponse<EmployeeDTO> response = employeeService.createEmployee(employeeDTO);
        if (response.getErrorCode() != null) {
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeDTO>> updateEmployee(@PathVariable Long id, @RequestBody EmployeeDTO employeeDTO) {
        try {
            ApiResponse<EmployeeDTO> response = employeeService.updateEmployee(id, employeeDTO);
            if (response.getErrorCode() != null) {
                return ResponseEntity.badRequest().body(response);
            }
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            ApiResponse<EmployeeDTO> response = new ApiResponse<>();
            response.setErrorCode("404");
            response.setErrorMessage("Employee not found with id: " + id);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/search")
    public ResponseEntity<List<EmployeeDTO>> searchEmployees(@RequestBody EmployeeSearchDTO searchDTO) {
        List<EmployeeDTO> employees = employeeService.searchEmployee(searchDTO);
        return ResponseEntity.ok(employees);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        try {
            employeeService.deleteEmployee(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/export")
    public void exportToExcel(HttpServletResponse response) throws IOException {
        // response headers
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=employees.xlsx");

        InputStream inputStream = employeeService.exportAllEmployees();

        IOUtils.copy(inputStream, response.getOutputStream());

        response.flushBuffer();
    }

    // Endpoint API để import danh sách nhân viên từ file Excel.
    // Nhận một file Excel qua @RequestParam.
    // Thực hiện kiểm tra định dạng file, sau đó gọi service để xử lý import.
    // Trả về lỗi nếu file không đúng định dạng hoặc có lỗi trong quá trình import.
    @PostMapping("/import")
    public ResponseEntity<ApiResponse<?>> importEmployees(@RequestParam("file") MultipartFile file) {
        // Kiểm tra xem file được gửi lên có phải là file Excel định dạng .xlsx không
        if (!"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(file.getContentType())) {
            ApiResponse<?> response = new ApiResponse<>();
            response.setErrorCode("400");
            response.setErrorMessage("Only Excel (.xlsx) files are accepted"); // Reject non-Excel
            return ResponseEntity.badRequest().body(response);
        }

        // Gọi service để thực hiện logic import chính
        ApiResponse<?> response = employeeImportService.importEmployeesFromExcel(file);
        
        // Nếu service trả về lỗi, chuyển lỗi đó về cho client
        if (response.getErrorCode() != null) {
            return ResponseEntity.badRequest().body(response);
        }
        // Nếu thành công, trả về kết quả thành công
        return ResponseEntity.ok(response);
    }
    
}
