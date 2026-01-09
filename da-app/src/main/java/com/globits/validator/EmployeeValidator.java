package com.globits.validator;

import com.globits.dto.EmployeeDTO;
import com.globits.repository.EmployeeRepository;
import com.globits.repository.ProvinceRepository;
import com.globits.repository.DistrictRepository;
import com.globits.repository.CommuneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class EmployeeValidator {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private DistrictRepository districtRepository;

    @Autowired
    private CommuneRepository communeRepository;

    public String validateEmployee(EmployeeDTO dto, Long id, boolean isCreate) {
        // Tên bắt buộc
        if (!StringUtils.hasText(dto.getName())) {
            return "Employee name must not be empty.";
        }
        
        // Code
        if (!StringUtils.hasText(dto.getCode())) {
            return "Employee code must not be empty.";
        }
        if (dto.getCode().contains(" ")) {
            return "Employee code must not contain spaces.";
        }
        if (dto.getCode().length() < 6 || dto.getCode().length() > 10) {
            return "Employee code length must be between 6 and 10 characters.";
        }
        // Kiểm tra trùng code
        if (id == null) {
            // Tạo mới: kiểm tra code tồn tại
            if (employeeRepository.existsByCode(dto.getCode())) {
                return "Employee code already exists.";
            }
        } else {
            // Cập nhật: kiểm tra code tồn tại cho id khác
            if (employeeRepository.existsByCodeAndIdNot(dto.getCode(), id)) {
                return "Employee code already exists.";
            }
        }
        
        // Email
        if (!StringUtils.hasText(dto.getEmail())) {
            return "Email must not be empty.";
        }
        if (!dto.getEmail().matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            return "Email format is invalid.";
        }
        // Kiểm tra trùng email
        if (id == null) {
            // Tạo mới: kiểm tra email tồn tại
            if (employeeRepository.existsByEmail(dto.getEmail())) {
                return "Email already exists.";
            }
        } else {
            // Cập nhật: kiểm tra email tồn tại cho id khác
            if (employeeRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
                return "Email already exists.";
            }
        }

        // Số điện thoại
        if (!StringUtils.hasText(dto.getPhone())) {
            return "Phone number must not be empty.";
        }
        if (!dto.getPhone().matches("\\d+")) {
            return "Phone number must contain digits only.";
        }
        if (dto.getPhone().length() > 11) {
            return "Phone number cannot be longer than 11 digits.";
        }

        // Tuổi
        if (dto.getAge() != null && dto.getAge() < 0) {
            return "Age cannot be negative.";
        }
        
        // Khi tạo mới, bắt buộc phải có 3 trường
        if (isCreate) {
            if (dto.getProvinceId() == null || dto.getDistrictId() == null || dto.getCommuneId() == null) {
                return "Province/District/Commune is required when creating a new employee.";
            }
        }
        
        // Khi sửa địa chỉ: chỉ chấp nhận nếu cả 3 trường đều được gửi lên, thiếu bất kỳ trường nào thì báo lỗi.
        boolean hasProvince = dto.getProvinceId() != null;
        boolean hasDistrict = dto.getDistrictId() != null;
        boolean hasCommune = dto.getCommuneId() != null;
        
        if (hasProvince || hasDistrict || hasCommune) {
            if (!(hasProvince && hasDistrict && hasCommune)) {
                return "When updating address, Province, District, and Commune must all be provided.";
            }
            
            // Kiểm tra sự tồn tại của các ID
            com.globits.entity.Province province = provinceRepository.findById(dto.getProvinceId()).orElse(null);
            if (province == null) return "Province not found.";

            com.globits.entity.District district = districtRepository.findById(dto.getDistrictId()).orElse(null);
            if (district == null) return "District not found.";

            com.globits.entity.Commune commune = communeRepository.findById(dto.getCommuneId()).orElse(null);
            if (commune == null) return "Commune not found.";

            // Kiểm tra quan hệ logic
            // Huyện phải thuộc Tỉnh
            if (district.getProvince() == null || !district.getProvince().getId().equals(province.getId())) {
                return "Selected district does not belong to the selected province.";
            }

            // Xã phải thuộc Huyện
            if (commune.getDistrict() == null || !commune.getDistrict().getId().equals(district.getId())) {
                return "Selected commune does not belong to the selected district.";
            }
        }
        
        return null;
    }
}