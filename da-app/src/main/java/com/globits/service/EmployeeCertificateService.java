package com.globits.service;

import com.globits.dto.EmployeeCertificateDTO;
import com.globits.entity.Employee;
import com.globits.entity.CertificateType;
import com.globits.entity.Province;
import com.globits.entity.EmployeeCertificate;
import com.globits.repository.EmployeeCertificateRepository;
import com.globits.repository.EmployeeRepository;
import com.globits.repository.CertificateTypeRepository;
import com.globits.repository.ProvinceRepository;
import com.globits.validator.EmployeeCertificateValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class EmployeeCertificateService {

    @Autowired
    private EmployeeCertificateRepository ecRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CertificateTypeRepository certificateTypeRepository;

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private EmployeeCertificateValidator employeeCertificateValidator;

    // thêm văn bằng cho nhân viên
    // được bọc trong giao dịch (transaction) để đảm bảo tính toàn vẹn dữ liệu.
    @Transactional
    public EmployeeCertificateDTO addCertificateToEmployee(EmployeeCertificateDTO dto) {
        // validate dữ liệu đầu vào
        employeeCertificateValidator.validateForCreate(dto);

        // kiểm tra sự tồn tại của các đối tượng liên quan (nhân viên, loại văn bằng, tỉnh cấp)
        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + dto.getEmployeeId()));
        
        CertificateType certType = certificateTypeRepository.findById(dto.getCertificateTypeId())
                .orElseThrow(() -> new RuntimeException("Certificate type not found with id: " + dto.getCertificateTypeId()));
        
        Province province = provinceRepository.findById(dto.getProvinceId())
                .orElseThrow(() -> new RuntimeException("Province not found with id: " + dto.getProvinceId()));

        // thực hiện các kiểm tra nghiệp vụ (Business Validations)
        // kiểm tra xem nhân viên đã có văn bằng cùng loại do cùng tỉnh cấp và còn hiệu lực hay chưa.
        boolean isDuplicate = ecRepository.existsByEmployeeAndCertificateTypeAndProvinceAndExpirationDateAfter(
            employee, certType, province, LocalDate.now() // So sánh với ngày hiện tại
        );
        if (isDuplicate) {
            throw new RuntimeException("Employee already has an active certificate of this type issued by the same province.");
        }

        // kiểm tra xem nhân viên có quá 3 văn bằng cùng loại và còn hiệu lực hay không.
        long count = ecRepository.countByEmployeeAndCertificateTypeAndExpirationDateAfter(
            employee, certType, LocalDate.now() // đếm các văn bằng còn hiệu lực
        );
        if (count >= 3) {
            throw new RuntimeException("Employee already has 3 active certificates of this type.");
        }

        // nếu tất cả các kiểm tra nghiệp vụ đều hợp lệ, tiến hành tạo và lưu đối tượng EmployeeCertificate mới
        EmployeeCertificate newCert = new EmployeeCertificate();
        newCert.setEmployee(employee);
        newCert.setCertificateType(certType);
        newCert.setProvince(province);
        newCert.setIssueDate(dto.getIssueDate());
        newCert.setExpirationDate(dto.getExpirationDate());
        
        EmployeeCertificate savedCert = ecRepository.save(newCert); // lưu vào cơ sở dữ liệu
        return convertToDto(savedCert); // chuyển đổi sang DTO và trả về cho client
    }

    private EmployeeCertificateDTO convertToDto(EmployeeCertificate cert) {
        if (cert == null) {
            return null;
        }
        EmployeeCertificateDTO dto = new EmployeeCertificateDTO();
        dto.setId(cert.getId());
        dto.setEmployeeId(cert.getEmployee().getId());
        dto.setCertificateTypeId(cert.getCertificateType().getId());
        dto.setProvinceId(cert.getProvince().getId());
        dto.setIssueDate(cert.getIssueDate());
        dto.setExpirationDate(cert.getExpirationDate());
        
        // lấy và gán thêm tên loại văn bằng và tên tỉnh để tiện hiển thị ở phía client
        dto.setCertificateTypeName(cert.getCertificateType().getName());
        dto.setProvinceName(cert.getProvince().getName());
        
        return dto;
    }
}


