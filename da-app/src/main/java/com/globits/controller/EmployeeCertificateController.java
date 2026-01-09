package com.globits.controller;

import com.globits.dto.EmployeeCertificateDTO;
import com.globits.dto.ApiResponse;
import com.globits.service.EmployeeCertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employee-certificates")
public class EmployeeCertificateController {
    
    @Autowired
    private EmployeeCertificateService employeeCertificateService;

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeCertificateDTO>> addCertificateToEmployee(@RequestBody EmployeeCertificateDTO dto) {
        ApiResponse<EmployeeCertificateDTO> response = new ApiResponse<>();
        try {
            EmployeeCertificateDTO savedDto = employeeCertificateService.addCertificateToEmployee(dto);
            response.setData(savedDto);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.setErrorCode("400");
            response.setErrorMessage(e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
