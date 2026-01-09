package com.globits.repository;

import com.globits.entity.Employee;
import com.globits.entity.CertificateType;
import com.globits.entity.Province;
import com.globits.entity.EmployeeCertificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface EmployeeCertificateRepository extends JpaRepository<EmployeeCertificate, Long> {
    
    // kiểm tra xem nhân viên đã có văn bằng loại này, do tỉnh này cấp và còn hiệu lực hay chưa.
    // Trả về `true` nếu tồn tại, `false` nếu không.
    boolean existsByEmployeeAndCertificateTypeAndProvinceAndExpirationDateAfter(
        Employee employee, CertificateType type, Province province, LocalDate date);
        
    // đếm số lượng văn bằng loại này của nhân viên mà vẫn còn hiệu lực. dùng để kiểm tra giới hạn.
    long countByEmployeeAndCertificateTypeAndExpirationDateAfter(
        Employee employee, CertificateType type, LocalDate date);
}
