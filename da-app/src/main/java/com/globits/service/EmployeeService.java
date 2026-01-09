package com.globits.service;

import com.globits.dto.EmployeeDTO;
import com.globits.dto.EmployeeSearchDTO;
import com.globits.dto.ApiResponse;
import com.globits.entity.Employee;
import com.globits.entity.Province;
import com.globits.entity.District;
import com.globits.entity.Commune;
import com.globits.repository.EmployeeRepository;
import com.globits.repository.ProvinceRepository;
import com.globits.repository.DistrictRepository;
import com.globits.repository.CommuneRepository;
import com.globits.validator.EmployeeValidator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.criteria.Predicate;

import java.util.stream.Collectors;

@Service
public class EmployeeService {
    
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ExcelExportService excelExportService;

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private DistrictRepository districtRepository;

    @Autowired
    private CommuneRepository communeRepository;

    @Autowired
    private EmployeeValidator employeeValidator;
    
    public List<EmployeeDTO> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();

        return employees.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    // tạo employee với validation
    @Transactional
    public ApiResponse<EmployeeDTO> createEmployee(EmployeeDTO employeeDTO) {
        // 1. Validate dữ liệu đầu vào
        String validationError = validateEmployee(employeeDTO, null, true);
        if (validationError != null) {
            ApiResponse<EmployeeDTO> response = new ApiResponse<>();
            response.setErrorCode("400");
            response.setErrorMessage(validationError);
            return response;
        }

        // 2. Nếu validate thành công, tiếp tục lưu
        Employee employee = convertToEntity(employeeDTO);
        
        // Gán các đối tượng quan hệ
        Province province = provinceRepository.findById(employeeDTO.getProvinceId()).orElse(null);
        District district = districtRepository.findById(employeeDTO.getDistrictId()).orElse(null);
        Commune commune = communeRepository.findById(employeeDTO.getCommuneId()).orElse(null);
        
        employee.setProvince(province);
        employee.setDistrict(district);
        employee.setCommune(commune);
        
        Employee savedEmployee = employeeRepository.save(employee);
        
        return new ApiResponse<>(convertToDto(savedEmployee));
    }

    // câp nhật employee với validation
    @Transactional
    public ApiResponse<EmployeeDTO> updateEmployee(Long id, EmployeeDTO employeeDTO) {
        // 1. Kiểm tra employee có tồn tại không
        Employee existingEmployee = employeeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        
        // 2. Validate dữ liệu đầu vào
        String validationError = validateEmployee(employeeDTO, id, false);
        if (validationError != null) {
            ApiResponse<EmployeeDTO> response = new ApiResponse<>();
            response.setErrorCode("400");
            response.setErrorMessage(validationError);
            return response;
        }
        
        // 3. Cập nhật thông tin cơ bản
        existingEmployee.setCode(employeeDTO.getCode());
        existingEmployee.setName(employeeDTO.getName());
        existingEmployee.setEmail(employeeDTO.getEmail());
        existingEmployee.setPhone(employeeDTO.getPhone());
        existingEmployee.setAge(employeeDTO.getAge());
        
        // 4. Cập nhật địa chỉ: chỉ thực hiện khi đủ cả 3 trường tỉnh/huyện/xã
        if (employeeDTO.getProvinceId() != null
                && employeeDTO.getDistrictId() != null
                && employeeDTO.getCommuneId() != null) {
            Province province = provinceRepository.findById(employeeDTO.getProvinceId()).orElse(null);
            District district = districtRepository.findById(employeeDTO.getDistrictId()).orElse(null);
            Commune commune = communeRepository.findById(employeeDTO.getCommuneId()).orElse(null);
            
            existingEmployee.setProvince(province);
            existingEmployee.setDistrict(district);
            existingEmployee.setCommune(commune);
        }
        
        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return new ApiResponse<>(convertToDto(updatedEmployee));
    }

    private String validateEmployee(EmployeeDTO dto, Long id, boolean isCreate) {
        return employeeValidator.validateEmployee(dto, id, isCreate);
    }

    // Validation cho import Excel (luôn coi là tạo mới)
    public String validateEmployeeForImport(EmployeeDTO dto) {
        return validateEmployee(dto, null, true);
    }

    // Chuyển DTO sang Entity
    private Employee convertToEntity(EmployeeDTO dto) {
        Employee entity = new Employee();
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setEmail(dto.getEmail());
        entity.setPhone(dto.getPhone());
        entity.setAge(dto.getAge());
        // Các trường quan hệ Tỉnh/Huyện/Xã sẽ được gán sau trong phương thức createEmployee
        return entity;
    }

    // Chuyển Entity sang DTO
    private EmployeeDTO convertToDto(Employee employee) {
        if (employee == null) {
            return null;
        }
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setCode(employee.getCode());
        dto.setName(employee.getName());
        dto.setEmail(employee.getEmail());
        dto.setPhone(employee.getPhone());
        dto.setAge(employee.getAge());
        
        // Gán thông tin Tỉnh, Huyện, Xã nếu có (để hiển thị cho client)
        if (employee.getProvince() != null) {
            dto.setProvinceId(employee.getProvince().getId());
            dto.setProvinceName(employee.getProvince().getName());
        }
        if (employee.getDistrict() != null) {
            dto.setDistrictId(employee.getDistrict().getId());
            dto.setDistrictName(employee.getDistrict().getName());
        }
        if (employee.getCommune() != null) {
            dto.setCommuneId(employee.getCommune().getId());
            dto.setCommuneName(employee.getCommune().getName());
        }
        return dto;
    }

    // Phương thức tìm kiếm nhân viên theo các tiêu chí.
    public List<EmployeeDTO> searchEmployee(EmployeeSearchDTO searchDTO) {
        Specification<Employee> spec = (root, query, criteriaBuilder) -> {
            // Danh sách các điều kiện tìm kiếm
            List<Predicate> predicates = new ArrayList<>();

            // Kiểm tra và thêm điều kiện tìm kiếm theo tên (tìm kiếm gần đúng)
            if (StringUtils.hasText(searchDTO.getName())) {
                predicates.add(criteriaBuilder.like(root.get("name"), "%" + searchDTO.getName() + "%"));
            }

            // Kiểm tra và thêm điều kiện tìm kiếm theo mã (tìm kiếm chính xác)
            if (StringUtils.hasText(searchDTO.getCode())) {
                predicates.add(criteriaBuilder.equal(root.get("code"), searchDTO.getCode()));
            }

            // Kiểm tra và thêm điều kiện tìm kiếm theo email (tìm kiếm gần đúng)
            if (StringUtils.hasText(searchDTO.getEmail())) {
                predicates.add(criteriaBuilder.like(root.get("email"), "%" + searchDTO.getEmail() + "%"));
            }
            
            // Kết hợp tất cả các điều kiện tìm kiếm với toán tử AND
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        List<Employee> employees = employeeRepository.findAll(spec);

        return employees.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    // Phương thức xóa một nhân viên theo ID.
    @Transactional // Đảm bảo việc xóa là một transaction (nếu lỗi sẽ rollback)
    public void deleteEmployee(Long id) {
        // Kiểm tra xem nhân viên có tồn tại không trước khi xóa
        if (!employeeRepository.existsById(id)) {
            throw new RuntimeException("Employee not found with id: " + id); // Ném lỗi nếu không tìm thấy
        }

        employeeRepository.deleteById(id); // Thực hiện xóa
    }

    // Phương thức xuất tất cả nhân viên ra file Excel.
    public ByteArrayInputStream exportAllEmployees() throws IOException {
        List<EmployeeDTO> employees = this.getAllEmployees(); // Lấy tất cả nhân viên
        return excelExportService.exportEmployeesToExcel(employees); // Gọi service để tạo file Excel
    }
}
