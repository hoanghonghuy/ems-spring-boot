package com.globits.validator;

import com.globits.dto.EmployeeCertificateDTO;
import com.globits.repository.EmployeeRepository;
import com.globits.repository.CertificateTypeRepository;
import com.globits.repository.ProvinceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EmployeeCertificateValidator {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CertificateTypeRepository certificateTypeRepository;

    @Autowired
    private ProvinceRepository provinceRepository;

    public void validateForCreate(EmployeeCertificateDTO dto) {
        if (dto.getEmployeeId() == null) {
            throw new RuntimeException("employeeId is required.");
        }
        if (dto.getCertificateTypeId() == null) {
            throw new RuntimeException("certificateTypeId is required.");
        }
        if (dto.getProvinceId() == null) {
            throw new RuntimeException("provinceId is required.");
        }
        if (dto.getIssueDate() == null) {
            throw new RuntimeException("IssueDate is required.");
        }
        if (dto.getExpirationDate() == null) {
            throw new RuntimeException("ExpirationDate is required.");
        }
        if (dto.getExpirationDate().isBefore(dto.getIssueDate())) {
            throw new RuntimeException("ExpirationDate must be after IssueDate.");
        }

        // kiểm tra sự tồn tại của các đối tượng liên quan (nhân viên, loại văn bằng, tỉnh cấp)
        employeeRepository.findById(dto.getEmployeeId())
            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + dto.getEmployeeId()));
        
        certificateTypeRepository.findById(dto.getCertificateTypeId())
            .orElseThrow(() -> new RuntimeException("Certificate type not found with id: " + dto.getCertificateTypeId()));
        
        provinceRepository.findById(dto.getProvinceId())
            .orElseThrow(() -> new RuntimeException("Province not found with id: " + dto.getProvinceId()));
    }
}